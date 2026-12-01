package com.hbm.hashup.legacy.fusion;

import com.hbm.main.MainRegistry;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

/** 旧聚变堆的结构方块（加热器 / 导体 / 电机 / 磁约束中心 / 舱门），只是一块贴图。 */
public class BlockLegacyFusionPart extends Block {

    public BlockLegacyFusionPart(String name, String texture, float hardness) {
        super(Material.iron);
        this.setBlockName("hbmhashup." + name);
        this.setBlockTextureName("hbmhashup:" + texture);
        this.setHardness(hardness);
        this.setResistance(20.0F);
        this.setStepSound(Block.soundTypeMetal);
        this.setCreativeTab(tab());
    }

    public static CreativeTabs tab() {
        try {
            if (MainRegistry.machineTab != null) {
                return MainRegistry.machineTab;
            }
        } catch (Throwable ignored) {
            // HBM 未就绪时退回原版建筑页
        }
        return CreativeTabs.tabBlock;
    }
}
