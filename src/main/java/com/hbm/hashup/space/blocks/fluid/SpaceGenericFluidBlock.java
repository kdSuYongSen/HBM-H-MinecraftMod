// 手工编写（非反编译产物）：带 hbmhashup 域贴图的流体块。
//
// 本体 com.hbm.blocks.fluid.GenericFluidBlock 有两个限制：
//   1. registerBlockIcons 里把贴图名硬编码成 "hbm:" + stillName；
//   2. stillIcon / flowingIcon 是 **static** 字段，多个实例会互相覆盖。
//
// 本模组是外挂件，Space 的流体贴图在 hbmhashup 域，所以这里：
//   * 覆盖 registerBlockIcons / getIcon，改用实例字段；
//   * 域名写死 hbmhashup（构造参数仍传裸名，与上游调用点保持一致）。
package com.hbm.hashup.space.blocks.fluid;

import com.hbm.blocks.fluid.GenericFluidBlock;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraftforge.fluids.Fluid;

public class SpaceGenericFluidBlock extends GenericFluidBlock {

    private final String stillName;
    private final String flowingName;
    private IIcon stillIcon;
    private IIcon flowingIcon;

    public SpaceGenericFluidBlock(Fluid fluid, Material material, String still, String flowing) {
        super(fluid, material, still, flowing);
        this.stillName = still;
        this.flowingName = flowing;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.stillIcon = register.registerIcon("hbmhashup:" + this.stillName);
        this.flowingIcon = register.registerIcon("hbmhashup:" + this.flowingName);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return side != 0 && side != 1 ? this.flowingIcon : this.stillIcon;
    }
}
