// 手工编写（非反编译产物）：把 HBM 里包内可见的 BlockSelector 复刻一份公开版本。
//
// 上游 com.hbm.world.gen.component.Component 里的 ConcreteBricks / LabTiles 是包内可见
// （static class），Space 的结构生成代码在自己的包里直接用它们 —— 那说明上游那份是 public。
// 主分支的这两个是 package-private，我们的结构代码在别的包访问不到，所以在这里复刻同样的
// 随机选块逻辑（比例与上游一致）。
package com.hbm.hashup.space.world.gen.component;

import com.hbm.blocks.ModBlocks;

import net.minecraft.world.gen.structure.StructureComponent.BlockSelector;

import java.util.Random;

public final class SpaceBlockSelectors {

    private SpaceBlockSelectors() {}

    /** 对应上游 {@code Component.ConcreteBricks}：混凝土砖的四种磨损状态。 */
    public static class ConcreteBricks extends BlockSelector {
        @Override
        public void selectBlocks(Random rand, int posX, int posY, int posZ, boolean notInterior) {
            float chance = rand.nextFloat();
            if (chance < 0.4F) {
                this.field_151562_a = ModBlocks.brick_concrete;
            } else if (chance < 0.7F) {
                this.field_151562_a = ModBlocks.brick_concrete_mossy;
            } else if (chance < 0.9F) {
                this.field_151562_a = ModBlocks.brick_concrete_cracked;
            } else {
                this.field_151562_a = ModBlocks.brick_concrete_broken;
            }
        }
    }

    /** 对应上游 {@code Component.LabTiles}：实验室瓷砖的三种状态。 */
    public static class LabTiles extends BlockSelector {
        @Override
        public void selectBlocks(Random rand, int posX, int posY, int posZ, boolean notInterior) {
            float chance = rand.nextFloat();
            if (chance < 0.5F) {
                this.field_151562_a = ModBlocks.tile_lab;
            } else if (chance < 0.9F) {
                this.field_151562_a = ModBlocks.tile_lab_cracked;
            } else {
                this.field_151562_a = ModBlocks.tile_lab_broken;
            }
        }
    }
}
