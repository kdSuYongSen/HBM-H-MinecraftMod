package com.hbm.hashup.legacy;

import com.hbm.hashup.HashUP;
import com.hbm.main.MainRegistry;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 反应堆指令手册：右键打开说明书页面，介绍 VAL/FUN 指令。
 *
 * <p>放进 HBM 的工具（Control）分类；该分类不可用时退回原版工具页。</p>
 */
public class ItemLegacyManual extends Item {

    public ItemLegacyManual() {
        this.setUnlocalizedName("hbmhashup.legacy_manual");
        this.setTextureName("hbmhashup:legacy_manual");
        this.setMaxStackSize(1);
        this.setCreativeTab(tab());
    }

    private static CreativeTabs tab() {
        try {
            if (MainRegistry.controlTab != null) {
                return MainRegistry.controlTab;
            }
        } catch (Throwable ignored) {
            // HBM 未就绪时退回原版工具页
        }
        return CreativeTabs.tabTools;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) {
            HashUP.proxy.openManual();
        }
        return stack;
    }
}
