package com.hbm.hashup.light;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 记录当前有哪些玩家正拿着移动光源。
 *
 * <p>
 * 纯客户端：每个客户端自己扫一遍 {@code world.playerEntities}，
 * 看谁手里拿着 {@link ItemPortableLight}。别人的手持物是服务端通过
 * {@code S4PacketEntityEquipment} 同步过来的，所以远端玩家手里的灯也能被看见，
 * 不需要额外的网络包。
 * </p>
 *
 * <p>
 * 查询频率很高（每渲染一个方块都会问一次「这里有多少光照」），
 * 所以这里额外维护一个包围盒，远处的东西直接被挡掉。
 * </p>
 */
@SideOnly(Side.CLIENT)
public final class PortableLightTracker {

    /** 光源列表，元素是持有者的坐标。 */
    private static final List<LightSource> SOURCES = new ArrayList<LightSource>();

    /** 所有光源的包围盒，用来快速排除远处的方块。 */
    private static double minX;
    private static double minY;
    private static double minZ;
    private static double maxX;
    private static double maxY;
    private static double maxZ;

    /** 持有者身上光源的相对高度（比脚高一点，像提在手里）。 */
    private static final double HAND_HEIGHT = 1.2D;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        refresh();
    }

    private static void refresh() {
        SOURCES.clear();

        Minecraft mc = Minecraft.getMinecraft();
        World world = mc == null ? null : mc.theWorld;
        if (world == null) {
            return;
        }

        boolean first = true;
        for (EntityPlayer player : world.playerEntities) {
            ItemStack held = player.getHeldItem();
            if (held == null || !(held.getItem() instanceof ItemPortableLight)) {
                continue;
            }
            double x = player.posX;
            double y = player.posY + HAND_HEIGHT;
            double z = player.posZ;
            SOURCES.add(new LightSource(x, y, z));

            if (first) {
                minX = maxX = x;
                minY = maxY = y;
                minZ = maxZ = z;
                first = false;
            } else {
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                maxX = Math.max(maxX, x);
                maxY = Math.max(maxY, y);
                minZ = Math.min(minZ, z);
                maxZ = Math.max(maxZ, z);
            }
        }
    }

    /**
     * 查询某个坐标处的附加光照等级（0-15）。
     *
     * @return 没有光源时返回 0
     */
    public static int levelAt(double x, double y, double z) {
        if (SOURCES.isEmpty() || !LightOptions.enabled()) {
            return 0;
        }

        double radius = LightOptions.radius();
        // 包围盒快速排除：光源都在玩家身上，范围之外不可能有贡献
        if (x < minX - radius || x > maxX + radius || y < minY - radius || y > maxY + radius
            || z < minZ - radius || z > maxZ + radius) {
            return 0;
        }

        double radiusSq = radius * radius;
        int base = LightOptions.level();
        int best = 0;
        for (int i = 0; i < SOURCES.size(); i++) {
            LightSource source = SOURCES.get(i);
            double dx = x - source.x;
            double dy = y - source.y;
            double dz = z - source.z;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > radiusSq) {
                continue;
            }
            // 每远离一格暗一级，和原版火把的衰减一致
            int level = base - (int) Math.sqrt(distSq);
            if (level > best) {
                best = level;
            }
        }
        return best;
    }

    /** 当前登记的光源数量，调试用。 */
    public static int sourceCount() {
        return SOURCES.size();
    }

    private static final class LightSource {

        final double x;
        final double y;
        final double z;

        LightSource(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
