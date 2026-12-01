// 手工编写（非反编译产物）：Space 在 MainRegistry 里新增的三个成就。
// 主分支没有这些成就，成员映射会把 MainRegistry.achDriveFail 之类指到这里。
package com.hbm.hashup.space.content;

import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.stats.Achievement;

/**
 * Space 新增的成就。
 *
 * <p>字段名对应上游 {@code com.hbm.main.MainRegistry} 里的同名静态字段。
 * 上游把成就挂在 HBM 自己的成就页上；本项目没有那套页面，这里注册成独立成就
 * （触发逻辑一致，只是不在成就列表里显示）。</p>
 */
public final class SpaceAchievements {

    /** 火箭发动失败（上游 {@code achievement.driveFail}）。 */
    public static final Achievement achDriveFail = new Achievement(
        "achievement.hbmSpaceDriveFail", "driveFail", 8, -3, new ItemStack(Items.iron_ingot), null).registerStat();

    /** 远地点发动机点火（上游 {@code achievement.FOEQ}）。 */
    public static final Achievement achFOEQ = new Achievement(
        "achievement.hbmSpaceFOEQ", "FOEQ", 5, 5, new ItemStack(Items.firework_charge), null)
        .initIndependentStat()
        .setSpecial()
        .registerStat();

    /** 消耗性旋转（上游 {@code rotConsum}）。 */
    public static final Achievement rotConsum = new Achievement(
        "achievement.hbmSpaceRotConsum", "rotConsum", 0, 0, new ItemStack(Items.rotten_flesh), null).registerStat();

    private SpaceAchievements() {}

    /** 供注册时机调用，触发类初始化。 */
    public static void register() {
        // 静态字段在类初始化时已完成 registerStat()
    }
}
