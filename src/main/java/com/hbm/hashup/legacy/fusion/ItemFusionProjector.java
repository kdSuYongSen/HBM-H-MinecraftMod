package com.hbm.hashup.legacy.fusion;

import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/**
 * 聚变堆全息投影器（"3D 提示器"）。
 *
 * <ul>
 *   <li><b>右键控制器 / 舱门</b>：开/关整座反应堆的 3D 全息预览。全息图里已经摆对的方块是青色，
 *       缺失或摆错的格子会**闪红色**——就是照着 ICF 激光器那套 3D 报错的样子做的；</li>
 *   <li><b>潜行 + 右键</b>：一键建造。创造模式直接建；生存模式会检查背包里够不够，
 *       够了才按模板逐格放置并扣除材料，不够会列出缺什么、缺多少。</li>
 * </ul>
 *
 * <p>
 * 注意：1.7.10 的右键流程是「先问方块的 {@code onBlockActivated}，方块不管才轮到物品的
 * {@code onItemUse}」。控制器/舱门的右键本来就会开界面，所以投影器的逻辑必须由方块那边主动调用
 * {@link #useOnCore}，光靠 {@code onItemUse} 是永远走不到的（这也是上一版"点了没反应"的原因）。
 * </p>
 */
public class ItemFusionProjector extends Item {

    public ItemFusionProjector() {
        this.setMaxStackSize(1);
        this.setUnlocalizedName("hbmhashup.fusion_projector");
        this.setTextureName("hbmhashup:fusion_projector");
    }

    /** 兜底：万一某个方块把右键让出来了，也走同一套逻辑。 */
    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.getBlock(x, y, z) != FusionContent.core) {
            return false;
        }
        useOnCore(world, x, y, z, player, stack);
        return true;
    }

    /**
     * 对某个控制器执行投影器操作（开/关全息、或潜行时一键建造）。
     *
     * <p>方块侧（控制器、舱门）直接调它；客户端不做事，状态由服务端同步过来。</p>
     *
     * @return 是否真的作用在了一台聚变反应堆上
     */
    public static boolean useOnCore(World world, int x, int y, int z, EntityPlayer player, ItemStack stack) {
        if (player == null || stack == null || !(stack.getItem() instanceof ItemFusionProjector)) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }

        TileEntity te = world.getTileEntity(x, y, z);

        // ITER：结构核心上开全息 / 一键铺 368 格壳体
        if (te instanceof com.hbm.hashup.legacy.iter.TileEntityIterStruct) {
            return useOnIterStruct(
                world,
                x,
                y,
                z,
                player,
                (com.hbm.hashup.legacy.iter.TileEntityIterStruct) te);
        }

        if (!(te instanceof TileEntityLegacyFusion)) {
            return false;
        }
        TileEntityLegacyFusion fusion = (TileEntityLegacyFusion) te;

        if (player.isSneaking()) {
            hashup$report(player, FusionBuilder.build(world, x, y, z, player));
        } else {
            fusion.hologram = !fusion.hologram;
            fusion.markChanged();
            fusion.networkPackNT(64);
            say(
                player,
                StatCollector.translateToLocal(
                    fusion.hologram ? "hbmhashup.fusion.holoOn" : "hbmhashup.fusion.holoOff"));
        }
        return true;
    }

    /**
     * ITER 结构核心：右键开/关 15×15×5 壳体的全息预览，潜行 + 右键一键铺。
     *
     * <p>
     * 铺完之后不用额外确认——结构核心每 20 tick 自己校验一次，全就位了就会变成本体。
     * </p>
     */
    private static boolean useOnIterStruct(World world, int x, int y, int z, EntityPlayer player,
        com.hbm.hashup.legacy.iter.TileEntityIterStruct core) {
        if (player.isSneaking()) {
            com.hbm.hashup.legacy.iter.IterBuilder.Result result =
                com.hbm.hashup.legacy.iter.IterBuilder.build(world, x, y, z, player);
            hashup$report(player, result);

            // 只差「等核心自己校验」，所以这里多给一句，免得玩家以为没成功
            if (result.placed > 0) {
                say(player, StatCollector.translateToLocal("hbmhashup.iter.assembling"));
            }
        } else {
            core.toggleHologram();
            say(
                player,
                StatCollector.translateToLocal(
                    core.hologram ? "hbmhashup.fusion.holoOn" : "hbmhashup.fusion.holoOff"));
        }
        return true;
    }

    /** 建造结果 → 聊天栏（成功、阻塞、缺料三种情况）。 */
    private static void hashup$report(EntityPlayer player, FusionBuilder.Result result) {
        hashup$report(
            player,
            result.nothingToDo,
            result.missing,
            result.creative,
            result.placed,
            result.blocked);
    }

    /** ITER 的建造结果，字段含义和聚变堆那套完全一致。 */
    private static void hashup$report(EntityPlayer player, com.hbm.hashup.legacy.iter.IterBuilder.Result result) {
        hashup$report(
            player,
            result.nothingToDo,
            result.missing,
            result.creative,
            result.placed,
            result.blocked);
    }

    private static void hashup$report(EntityPlayer player, boolean nothingToDo, Map<Block, Integer> missing,
        boolean creative, int placed, int blocked) {
        if (nothingToDo) {
            say(player, StatCollector.translateToLocal("hbmhashup.fusion.buildComplete"));
            return;
        }

        if (!missing.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            int shown = 0;
            for (Map.Entry<Block, Integer> entry : missing.entrySet()) {
                if (shown >= 4) {
                    sb.append("...");
                    break;
                }
                if (shown > 0) {
                    sb.append(", ");
                }
                String name = new ItemStack(entry.getKey()).getDisplayName();
                sb.append(name)
                    .append(" x")
                    .append(entry.getValue());
                shown++;
            }
            say(
                player,
                StatCollector.translateToLocalFormatted("hbmhashup.fusion.buildMissing", sb.toString()));
            return;
        }

        String key = creative ? "hbmhashup.fusion.buildCreative" : "hbmhashup.fusion.buildOk";
        say(player, StatCollector.translateToLocalFormatted(key, placed, blocked));
    }

    public static void say(EntityPlayer player, String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        try {
            player.addChatMessage(new ChatComponentText(text));
        } catch (Throwable ignored) {
            // 假玩家 / 没有连接处理器的玩家没有聊天栏可写，静默跳过（不要因此崩掉右键逻辑）
        }
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        String desc = StatCollector.translateToLocal(this.getUnlocalizedName() + ".desc");
        if (desc != null && !desc.isEmpty() && !desc.equals(this.getUnlocalizedName() + ".desc")) {
            for (String line : desc.split("\\$")) {
                list.add(line);
            }
        } else {
            list.add(EnumChatFormatting.GRAY + "Right click core / hatch: toggle 3D hologram");
            list.add(EnumChatFormatting.GRAY + "Sneak + right click: build with your materials");
            list.add(EnumChatFormatting.GRAY + "Also works on the ITER structure core (15x15x5 shell)");
        }
    }
}
