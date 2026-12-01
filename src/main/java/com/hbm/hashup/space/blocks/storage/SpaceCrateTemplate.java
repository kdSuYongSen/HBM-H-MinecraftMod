// 手工编写（非反编译产物）：模板箱方块。
//
// 上游把 crate_template 也做成 BlockStorageCrate，靠 `this == ModBlocks.crate_template` 分支
// 创建 TE；那个判断在 HBM 本体里（不能改），所以这里单独派生一个方块，只负责返回正确的 TE。
package com.hbm.hashup.space.blocks.storage;

import com.hbm.blocks.generic.BlockStorageCrate;
import com.hbm.hashup.space.tileentity.machine.storage.TileEntityCrateTemplate;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class SpaceCrateTemplate extends BlockStorageCrate {

    public SpaceCrateTemplate(Material mat) {
        super(mat);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCrateTemplate();
    }
}
