package com.hbm.hashup.satellite;

import com.hbm.hashup.HashUP;
import com.hbm.hashup.client.GuiSatInterface;
import com.hbm.items.IItemControlReceiver;
import com.hbm.items.machine.ItemSatChip;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.SatelliteBase;
import com.hbm.tileentity.IGUIProvider;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * 卫星操作接口（Satellite Control Interface）。
 *
 * <p>
 * 1.0.27_X5768 重做卫星系统时，把这个物品连同旧面板一起删了（{@code ModItems} 里只剩
 * {@code sat_coord} 复用 {@code ItemSatInterface} 这个类），但语言键 {@code item.sat_interface.name}
 * 在 11 种语言里都还在。这里按原样把它补回来：
 * </p>
 * <ul>
 *   <li>继承 {@link ItemSatChip}，所以频率、右键打开面板、提示信息都和卫星 ID 芯片一套；</li>
 *   <li>{@code onUpdate} 每 tick 把"是否连上卫星"写进物品 NBT（服务端），供面板显示；</li>
 *   <li>面板里点网格 → {@code NBTItemControlPacket} → {@link #receiveControl} →
 *       {@link SatelliteBase#onCoordAction}，和旧版点地图开火的链路一致。</li>
 * </ul>
 */
public class ItemSatInterface extends ItemSatChip implements IGUIProvider, IItemControlReceiver {

    public ItemSatInterface() {
        // 复用 HBM 现成的 item.sat_interface.name（11 种语言都已翻译）
        this.setUnlocalizedName("sat_interface");
        this.setTextureName("hbmhashup:sat_interface");
        this.setMaxStackSize(1);
        this.setCreativeTab(tab());
    }

    private static CreativeTabs tab() {
        try {
            if (MainRegistry.missileTab != null) {
                return MainRegistry.missileTab;
            }
        } catch (Throwable ignored) {
            // HBM 未就绪时退回原版杂项页
        }
        return CreativeTabs.tabMisc;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) {
            player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
        }
        return stack;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (world.isRemote || !(entity instanceof EntityPlayerMP)) {
            return;
        }
        if (((EntityPlayerMP) entity).getHeldItem() != stack) {
            return;
        }
        SatelliteBase sat = SatelliteSavedData.getData(world)
            .getSatFromFreq(this.getFreq(stack));
        if (!stack.hasTagCompound()) {
            stack.stackTagCompound = new NBTTagCompound();
        }
        stack.stackTagCompound.setBoolean("connected", sat != null);
    }

    @Override
    public Container provideContainer(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Object provideGUI(int id, EntityPlayer player, World world, int x, int y, int z) {
        return new GuiSatInterface(player);
    }

    /** 面板里点地图 → 把这个坐标交给卫星（激光/轨道动作由各卫星自己实现）。 */
    @Override
    public void receiveControl(EntityPlayer player, ItemStack stack, NBTTagCompound data) {
        SatelliteBase sat = SatelliteSavedData.getData(player.worldObj)
            .getSatFromFreq(this.getFreq(stack));
        if (sat == null) {
            HashUP.LOG.debug("[sat] no satellite on freq {}", this.getFreq(stack));
            return;
        }
        sat.onCoordAction(player.worldObj, player, data.getInteger("x"), data.hasKey("y") ? data.getInteger("y") : -1,
            data.getInteger("z"));
    }
}
