package com.hbm.hashup.legacy;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/**
 * 历史方块用的最小 Block 实现。
 *
 * <p>{@code Block(Material)} 构造器是 protected，必须继承后才能实例化；
 * 行为全部通过 setter 配置，不需要额外逻辑。</p>
 */
public class BlockLegacy extends Block {

    public BlockLegacy(Material material) {
        super(material);
    }
}
