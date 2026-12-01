package com.hbm.hashup.satellite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.SatelliteBase;
import com.hbm.saveddata.satellites.SatelliteDeathRay;
import com.hbm.saveddata.satellites.SatelliteDetector;
import com.hbm.saveddata.satellites.SatelliteHorizons;
import com.hbm.saveddata.satellites.SatelliteMapper;
import com.hbm.saveddata.satellites.SatellitePrecisionLaser;
import com.hbm.saveddata.satellites.SatelliteRadar;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.saveddata.satellites.SatelliteScanner;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

/**
 * 把卫星的"测量结果"整理成一份给客户端的小报告。
 *
 * <p>
 * 当前版本的卫星数据只存在服务端（{@code SatelliteSavedData}），客户端除了物品 NBT 上的
 * {@code connected} 之外什么都拿不到，所以旧版那种「面板里看地图/玩家/矿藏」的能力就断了。
 * 这里在服务端按需采集一次，用 {@code SatDataPacket} 发回去：
 * </p>
 * <ul>
 *   <li>所有人都有的：类型、上次指令回执 {@code tx}、中心坐标、48×48 的地表缩略图（每格 8 格方块）；</li>
 *   <li>间谍卫星 {@link SatelliteMapper}：250 格内的玩家（名字 + 坐标）；</li>
 *   <li>深度扫描卫星 {@link SatelliteScanner}：64 格内的矿石统计（按方块名聚合）；</li>
 *   <li>雷达卫星 {@link SatelliteRadar}：先跑一次 {@code survey}，再列出接触实体；</li>
 *   <li>辐射/发射扫描卫星：先 {@code survey}，再列出事件（类型 + 坐标）。</li>
 * </ul>
 */
public final class SatDataCollector {

    /** 缩略图边长（格数）。 */
    public static final int MAP_CELLS = 96;
    /** 每格代表多少方块；96×4 = 384 格方块，覆盖范围和以前一样但细节翻了 4 倍。 */
    public static final int MAP_SCALE = 4;
    /** 地图缓存时间：地形不会每 2 秒变一次，别让同一个面板反复采样。 */
    private static final long MAP_TTL_MS = 10000L;
    private static final Map<String, CachedMap> MAP_CACHE = new HashMap<String, CachedMap>();
    private static final int MAX_ROWS = 12;

    private SatDataCollector() {}

    /** 采集失败（频率上没有卫星）返回 {@code null}。 */
    public static NBTTagCompound build(World world, int freq, EntityPlayer player) {
        SatelliteBase sat = SatelliteSavedData.getData(world)
            .getSatFromFreq(freq);
        if (sat == null) {
            return null;
        }

        int cx = sat.targetX;
        int cz = sat.targetZ;
        if (cx == 0 && cz == 0 && player != null) {
            cx = (int) Math.floor(player.posX);
            cz = (int) Math.floor(player.posZ);
        }

        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("type", sat.getType() == null ? "" : sat.getType());
        tag.setString("tx", sat.tx == null ? "" : sat.tx);
        tag.setInteger("cx", cx);
        tag.setInteger("cz", cz);
        tag.setInteger("cells", MAP_CELLS);
        tag.setInteger("scale", MAP_SCALE);
        tag.setByteArray("map", cachedMap(world, cx, cz));

        hashup$status(world, sat, tag);

        if (sat instanceof SatelliteMapper) {
            players(world, tag, cx, cz, SatelliteMapper.SPOT_PLAYER_MAX_RANGE);
        } else if (sat instanceof SatelliteScanner) {
            ores(world, tag, cx, cz);
        } else if (sat instanceof SatelliteRadar) {
            contacts(world, (SatelliteRadar) sat, tag);
        } else if (sat instanceof SatelliteRayScan) {
            rayEvents(world, (SatelliteRayScan) sat, tag);
        } else if (sat instanceof SatelliteDetector) {
            bursts(world, (SatelliteDetector) sat, tag);
        }
        return tag;
    }

    /**
     * 卫星当前能不能用：0 = 就绪，1 = 冷却中（{@code cool} 是剩余秒数），2 = 一次性已用完。
     *
     * <p>
     * 只有开火类卫星有冷却，其余一律就绪；{@code SatelliteHorizons.used} 是包内字段，
     * 只能反射读（它是一次性事件卫星）。
     * </p>
     */
    private static void hashup$status(World world, SatelliteBase sat, NBTTagCompound tag) {
        int status = 0;
        int cool = 0;
        long now = world.getTotalWorldTime();
        try {
            if (sat instanceof SatelliteDeathRay) {
                SatelliteDeathRay ray = (SatelliteDeathRay) sat;
                if (ray.lastShot > 0L) {
                    long remain = ray.lastShot + 6000L - now;
                    if (remain > 0L) {
                        status = 1;
                        cool = (int) Math.ceil(remain / 20.0D);
                    }
                }
            } else if (sat instanceof SatellitePrecisionLaser) {
                SatellitePrecisionLaser laser = (SatellitePrecisionLaser) sat;
                if (laser.lastShot > 0L) {
                    long remain = laser.lastShot + SatellitePrecisionLaser.CHARGE_TIME - now;
                    if (remain > 0L) {
                        status = 1;
                        cool = (int) Math.ceil(remain / 20.0D);
                    }
                }
            } else if (sat instanceof SatelliteHorizons) {
                java.lang.reflect.Field used = SatelliteHorizons.class.getDeclaredField("used");
                used.setAccessible(true);
                if (used.getBoolean(sat)) {
                    status = 2;
                }
            }
        } catch (Throwable ignored) {
            // 拿不到状态就当就绪，别把面板搞挂
        }
        tag.setInteger("status", status);
        tag.setInteger("cool", cool);
    }

    // ------------------------------------------------------------------ 地图

    private static final class CachedMap {

        byte[] data;
        long stamp;
    }

    private static byte[] cachedMap(World world, int cx, int cz) {
        String key = world.provider.dimensionId + ":" + cx + ":" + cz;
        long now = System.currentTimeMillis();
        CachedMap cached = MAP_CACHE.get(key);
        if (cached != null && now - cached.stamp < MAP_TTL_MS) {
            return cached.data;
        }
        if (MAP_CACHE.size() > 16) {
            MAP_CACHE.clear();
        }
        byte[] data = map(world, cx, cz);
        CachedMap entry = new CachedMap();
        entry.data = data;
        entry.stamp = now;
        MAP_CACHE.put(key, entry);
        return data;
    }

    private static byte[] map(World world, int cx, int cz) {
        byte[] out = new byte[MAP_CELLS * MAP_CELLS * 3];
        int half = MAP_CELLS / 2;

        for (int j = 0; j < MAP_CELLS; j++) {
            for (int i = 0; i < MAP_CELLS; i++) {
                int wx = cx + (i - half) * MAP_SCALE;
                int wz = cz + (j - half) * MAP_SCALE;
                int idx = (j * MAP_CELLS + i) * 3;

                if (!world.blockExists(wx, 64, wz)) {
                    out[idx] = 0x1E;
                    out[idx + 1] = 0x1E;
                    out[idx + 2] = 0x24;
                    continue;
                }

                int height = world.getHeightValue(wx, wz);
                int color = 0x6E8C5A;
                try {
                    Block block = world.getBlock(wx, Math.max(0, height - 1), wz);
                    if (block != null) {
                        color = block.getMaterial()
                            .getMaterialMapColor().colorValue;
                    }
                } catch (Throwable ignored) {
                    // 某些方块没有材质色，用默认草绿
                }

                // 按高度给一点明暗，避免整张图一个色块
                double shade = 0.55D + Math.min(0.45D, Math.max(0.0D, (height - 40) / 160.0D));
                out[idx] = shade((int) (((color >> 16) & 0xFF) * shade));
                out[idx + 1] = shade((int) (((color >> 8) & 0xFF) * shade));
                out[idx + 2] = shade((int) ((color & 0xFF) * shade));
            }
        }
        return out;
    }

    private static byte shade(int value) {
        return (byte) Math.max(0, Math.min(255, value));
    }

    // ------------------------------------------------------------------ 玩家（间谍/测绘）

    private static void players(World world, NBTTagCompound tag, int cx, int cz, int range) {
        List<EntityPlayer> found = new ArrayList<EntityPlayer>();
        final double limit = (double) range * range;
        // world.playerEntities 是「本维度」的玩家表（World 里声明，WorldServer 没有再遮一层），
        // 卫星存档本身就是按世界存的，所以这里不需要跨维度扫。
        for (Object o : world.playerEntities) {
            if (!(o instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer p = (EntityPlayer) o;
            double dx = p.posX - cx;
            double dz = p.posZ - cz;
            if (dx * dx + dz * dz <= limit) {
                found.add(p);
            }
        }
        Collections.sort(found, new Comparator<EntityPlayer>() {

            @Override
            public int compare(EntityPlayer a, EntityPlayer b) {
                double da = (a.posX - cx) * (a.posX - cx) + (a.posZ - cz) * (a.posZ - cz);
                double db = (b.posX - cx) * (b.posX - cx) + (b.posZ - cz) * (b.posZ - cz);
                return Double.compare(da, db);
            }
        });

        NBTTagList list = new NBTTagList();
        for (int i = 0; i < Math.min(MAX_ROWS, found.size()); i++) {
            EntityPlayer p = found.get(i);
            NBTTagCompound row = new NBTTagCompound();
            row.setString("name", p.getCommandSenderName());
            row.setInteger("x", (int) Math.floor(p.posX));
            row.setInteger("y", (int) Math.floor(p.posY));
            row.setInteger("z", (int) Math.floor(p.posZ));
            list.appendTag(row);
        }
        tag.setTag("players", list);
        tag.setInteger("total", found.size());
    }

    // ------------------------------------------------------------------ 矿藏（扫描）

    private static void ores(World world, NBTTagCompound tag, int cx, int cz) {
        Map<String, Integer> counts = new HashMap<String, Integer>();
        for (int dx = -32; dx <= 32; dx += 2) {
            for (int dz = -32; dz <= 32; dz += 2) {
                int wx = cx + dx;
                int wz = cz + dz;
                if (!world.blockExists(wx, 40, wz)) {
                    continue;
                }
                for (int y = 4; y <= 64; y += 4) {
                    Block block = world.getBlock(wx, y, wz);
                    if (block == null) {
                        continue;
                    }
                    String name = block.getUnlocalizedName();
                    if (name == null) {
                        continue;
                    }
                    String lower = name.toLowerCase(Locale.ROOT);
                    if (!lower.contains("ore")) {
                        continue;
                    }
                    Integer old = counts.get(name);
                    counts.put(name, old == null ? 1 : old + 1);
                }
            }
        }

        List<Map.Entry<String, Integer>> sorted = new ArrayList<Map.Entry<String, Integer>>(counts.entrySet());
        Collections.sort(sorted, new Comparator<Map.Entry<String, Integer>>() {

            @Override
            public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                return b.getValue() - a.getValue();
            }
        });

        NBTTagList list = new NBTTagList();
        int total = 0;
        for (Map.Entry<String, Integer> entry : sorted) {
            total += entry.getValue();
        }
        for (int i = 0; i < Math.min(MAX_ROWS, sorted.size()); i++) {
            NBTTagCompound row = new NBTTagCompound();
            row.setString("name", sorted.get(i).getKey());
            row.setInteger("count", sorted.get(i).getValue());
            list.appendTag(row);
        }
        tag.setTag("ores", list);
        tag.setInteger("total", total);
    }

    // ------------------------------------------------------------------ 雷达接触

    private static void contacts(World world, SatelliteRadar radar, NBTTagCompound tag) {
        int total = 0;
        NBTTagList list = new NBTTagList();
        try {
            radar.onCommandImpl(world, "survey");
            List<Entity> results = radar.filteredRadarResults;
            total = results == null ? 0 : results.size();
            for (int i = 0; i < (results == null ? 0 : Math.min(MAX_ROWS, results.size())); i++) {
                Entity entity = results.get(i);
                if (entity == null || entity.isDead) {
                    continue;
                }
                NBTTagCompound row = new NBTTagCompound();
                row.setString(
                    "name",
                    entity.getClass()
                        .getSimpleName()
                        .toLowerCase(Locale.ROOT));
                row.setInteger("x", (int) Math.floor(entity.posX));
                row.setInteger("y", (int) Math.floor(entity.posY));
                row.setInteger("z", (int) Math.floor(entity.posZ));
                list.appendTag(row);
            }
        } catch (Throwable ignored) {
            // 雷达扫描失败就当没有接触
        }
        tag.setTag("contacts", list);
        tag.setInteger("total", total);
    }

    // ------------------------------------------------------------------ 事件（辐射/发射扫描）

    private static void rayEvents(World world, SatelliteRayScan scan, NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        try {
            scan.onCommandImpl(world, "survey");
            for (int i = 0; i < Math.min(MAX_ROWS, scan.cachedResults.size()); i++) {
                SatelliteRayScan.RayEvent event = scan.cachedResults.get(i);
                if (event == null) {
                    continue;
                }
                NBTTagCompound row = new NBTTagCompound();
                row.setString("name", event.info == null ? "?" : event.info);
                row.setInteger("x", event.x);
                row.setInteger("z", event.z);
                list.appendTag(row);
            }
            tag.setInteger("total", scan.cachedResults.size());
        } catch (Throwable ignored) {
            tag.setInteger("total", 0);
        }
        tag.setTag("events", list);
    }

    private static void bursts(World world, SatelliteDetector detector, NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        try {
            detector.onCommandImpl(world, "survey");
            for (int i = 0; i < Math.min(MAX_ROWS, detector.cachedResults.size()); i++) {
                SatelliteDetector.RadiationBurst burst = detector.cachedResults.get(i);
                if (burst == null) {
                    continue;
                }
                NBTTagCompound row = new NBTTagCompound();
                row.setString("name", burst.intensity == null ? "?" : burst.intensity.name());
                row.setInteger("x", burst.x);
                row.setInteger("z", burst.z);
                list.appendTag(row);
            }
            tag.setInteger("total", detector.cachedResults.size());
        } catch (Throwable ignored) {
            tag.setInteger("total", 0);
        }
        tag.setTag("events", list);
    }
}
