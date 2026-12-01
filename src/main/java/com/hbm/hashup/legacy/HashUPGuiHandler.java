package com.hbm.hashup.legacy;

import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.hbm.hashup.legacy.fusion.TileEntityLegacyFusion;

/**
 * 历史机器界面分发：服务端返回容器，客户端返回对应 GUI。
 */
public class HashUPGuiHandler implements IGuiHandler {

    public static final int GUI_LEGACY_MACHINE = 0;
    public static final int GUI_LEGACY_FUSION = 1;
    public static final int GUI_ITER = 2;
    public static final int GUI_ITER_PLASMA = 3;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == GUI_LEGACY_MACHINE && te instanceof TileEntityLegacyMachine) {
            return new ContainerLegacyMachine(player.inventory, (TileEntityLegacyMachine) te);
        }
        if (id == GUI_LEGACY_FUSION && te instanceof TileEntityLegacyFusion) {
            return new com.hbm.hashup.legacy.fusion.ContainerLegacyFusion(
                player.inventory,
                (TileEntityLegacyFusion) te);
        }
        if (id == GUI_ITER && te instanceof com.hbm.hashup.legacy.iter.TileEntityIter) {
            return new com.hbm.hashup.legacy.iter.ContainerIter(
                player.inventory,
                (com.hbm.hashup.legacy.iter.TileEntityIter) te);
        }
        if (id == GUI_ITER_PLASMA && te instanceof com.hbm.hashup.legacy.iter.TileEntityPlasmaHeater) {
            return new com.hbm.hashup.legacy.iter.ContainerPlasmaHeater(
                player.inventory,
                (com.hbm.hashup.legacy.iter.TileEntityPlasmaHeater) te);
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == GUI_LEGACY_MACHINE && te instanceof TileEntityLegacyMachine) {
            return new GuiLegacyMachine(new ContainerLegacyMachine(player.inventory, (TileEntityLegacyMachine) te));
        }
        if (id == GUI_LEGACY_FUSION && te instanceof TileEntityLegacyFusion) {
            return new com.hbm.hashup.legacy.fusion.GuiLegacyFusion(
                new com.hbm.hashup.legacy.fusion.ContainerLegacyFusion(
                    player.inventory,
                    (TileEntityLegacyFusion) te));
        }
        if (id == GUI_ITER && te instanceof com.hbm.hashup.legacy.iter.TileEntityIter) {
            return new com.hbm.hashup.legacy.iter.GuiIter(
                player.inventory,
                (com.hbm.hashup.legacy.iter.TileEntityIter) te);
        }
        if (id == GUI_ITER_PLASMA && te instanceof com.hbm.hashup.legacy.iter.TileEntityPlasmaHeater) {
            com.hbm.hashup.legacy.iter.TileEntityPlasmaHeater heater =
                (com.hbm.hashup.legacy.iter.TileEntityPlasmaHeater) te;
            return new com.hbm.hashup.legacy.iter.GuiPlasmaHeater(
                player.inventory,
                heater);
        }
        return null;
    }
}
