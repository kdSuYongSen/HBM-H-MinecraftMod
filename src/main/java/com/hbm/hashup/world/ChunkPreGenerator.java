package com.hbm.hashup.world;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

import com.hbm.hashup.HashUP;
import com.kdsys.reactionindustry.config.RIOptions;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.WorldEvent;

/**
 * 强制 / 提前生成区块。
 *
 * <p>
 * 和 {@link com.kdsys.reactionindustry.world.ChunkPreloader} 的区别：
 * 预加载器是「玩家走到哪，提前加载周围区块」（持续、按玩家位置）；本类是一次性任务：
 * 从世界出生点开始，由内向外把半径内所有区块**真正生成并写入存档**，
 * 生成完就停，不会常驻占用 tick。
 * </p>
 *
 * <p>
 * 触发方式：设置界面里的「预生成区块」开关。开启后进入世界即开始；
 * 中途关闭会立即停止；半径改动会以新半径重新排一次队（已存在的区块自动跳过）。
 * 每 tick 只生成 1 个区块，避免一次性卡死服务端。
 * </p>
 */
public class ChunkPreGenerator {

    /** 每 tick 生成数量。区块生成是重活，1 个已经能让服务端保持 20 TPS 左右。 */
    private static final int CHUNKS_PER_TICK = 1;
    /** 进度播报间隔（区块数）。 */
    private static final int ANNOUNCE_EVERY = 512;

    private final Map<Integer, Task> tasks = new HashMap<Integer, Task>();

    /** 供设置界面显示进度；单机时客户端与服务端同 JVM，可直接读。 */
    private static volatile int progressDone;
    private static volatile int progressTotal;
    private static volatile boolean running;

    public static String statusText() {
        if (!running) {
            return null;
        }
        return progressDone + "/" + progressTotal;
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (event.world instanceof WorldServer) {
            tasks.remove(((WorldServer) event.world).provider.dimensionId);
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != cpw.mods.fml.relauncher.Side.SERVER) {
            return;
        }
        if (!(event.world instanceof WorldServer)) {
            return;
        }
        WorldServer world = (WorldServer) event.world;
        int dimension = world.provider.dimensionId;

        // 只在主世界做，下界/末地预生成意义不大且体积翻倍
        if (dimension != 0 || !RIOptions.preGenerateChunks()) {
            if (tasks.remove(dimension) != null) {
                HashUP.LOG.info("[pregen] stopped (dim {}, enabled={})", dimension, RIOptions.preGenerateChunks());
                running = false;
            }
            return;
        }

        int radius = RIOptions.pregenRadius();
        Task task = tasks.get(dimension);
        if (task == null || task.radius != radius) {
            int centerX = world.getSpawnPoint().posX >> 4;
            int centerZ = world.getSpawnPoint().posZ >> 4;
            task = new Task(radius, centerX, centerZ);
            task.build();
            tasks.put(dimension, task);
            running = true;
            progressDone = 0;
            progressTotal = task.total;
            HashUP.LOG.info("[pregen] start: center=({}, {}), radius={} chunks, total~{}",
                centerX, centerZ, radius, task.total);
            broadcast(world, "§e[HashUP] §f开始预生成区块：半径 " + radius + " 区块，共约 " + task.total + " 个");
        }

        // 本会话已完成：什么都不做，等玩家关掉开关或改半径再重来
        if (task.finished) {
            return;
        }

        int processed = 0;
        while (processed < CHUNKS_PER_TICK && !task.queue.isEmpty()) {
            long packed = task.queue.poll();
            int chunkX = (int) (packed >> 32);
            int chunkZ = (int) packed;

            if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                try {
                    Chunk chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
                    // 标记为已修改，确保区块被卸载时会写进存档
                    if (chunk != null) {
                        chunk.setChunkModified();
                    }
                    task.generated++;
                } catch (Throwable t) {
                    HashUP.LOG.warn("[pregen] failed to generate chunk ({}, {})", chunkX, chunkZ, t);
                }
            }
            processed++;
            task.done++;
            progressDone = task.done;
        }

        if (task.done - task.lastAnnounced >= ANNOUNCE_EVERY && !task.queue.isEmpty()) {
            task.lastAnnounced = task.done;
            String msg = "§e[HashUP] §f预生成进度：" + task.done + "/" + task.total;
            broadcast(world, msg);
            HashUP.LOG.info("[pregen] progress {}/{}", task.done, task.total);
        }

        if (task.queue.isEmpty() && !task.finished) {
            task.finished = true;
            running = false;
            progressDone = task.total;
            String msg = "§a[HashUP] §f预生成完成：处理 " + task.total + " 个区块（新生成 " + task.generated + " 个，半径 "
                + radius + "）";
            broadcast(world, msg);
            HashUP.LOG.info("[pregen] finished: generated={}, total={}, radius={}", task.generated, task.total, radius);
            // 刻意保留 task：否则下一 tick 会重新建队列，形成「开始/完成」死循环。
            // 关闭开关或改半径时会被上面的逻辑清掉/重建。
        }
    }

    private static void broadcast(WorldServer world, String message) {
        for (Object obj : world.playerEntities) {
            if (obj instanceof EntityPlayerMP) {
                ((EntityPlayerMP) obj).addChatMessage(new ChatComponentText(message));
            }
        }
    }

    private static final class Task {

        private final int radius;
        private final int centerX;
        private final int centerZ;
        private final Deque<Long> queue = new ArrayDeque<Long>();

        private int total;
        private int done;
        private int generated;
        private int lastAnnounced;
        private boolean finished;

        private Task(int radius, int centerX, int centerZ) {
            this.radius = radius;
            this.centerX = centerX;
            this.centerZ = centerZ;
        }

        /** 由内向外按环排队：先近后远，玩家能在最早的时间看到周边成型。 */
        private void build() {
            for (int ring = 0; ring <= radius; ring++) {
                if (ring == 0) {
                    queue.add(pack(centerX, centerZ));
                    continue;
                }
                for (int dx = -ring; dx <= ring; dx++) {
                    queue.add(pack(centerX + dx, centerZ - ring));
                    queue.add(pack(centerX + dx, centerZ + ring));
                }
                for (int dz = -ring + 1; dz <= ring - 1; dz++) {
                    queue.add(pack(centerX - ring, centerZ + dz));
                    queue.add(pack(centerX + ring, centerZ + dz));
                }
            }
            this.total = (radius * 2 + 1) * (radius * 2 + 1);
        }

        private static long pack(int x, int z) {
            return ((long) x << 32) | (z & 0xFFFFFFFFL);
        }
    }
}
