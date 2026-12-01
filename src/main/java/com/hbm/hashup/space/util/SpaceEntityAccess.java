// 手工编写（非反编译产物）：访问 EntityLivingBase 的 protected 字段。
package com.hbm.hashup.space.util;

import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityMoveHelper;

import java.lang.reflect.Field;

public final class SpaceEntityAccess {

    private static Field isJumping;
    private static Field moveHelper;

    private SpaceEntityAccess() {}

    /** 对应上游直接读 {@code entity.isJumping}（Space 那份代码是靠 AT 访问的）。 */
    public static boolean isJumping(EntityLivingBase entity) {
        if (isJumping == null) {
            isJumping = ReflectionHelper.findField(EntityLivingBase.class, "isJumping", "field_70703_bu");
        }
        try {
            return isJumping.getBoolean(entity);
        } catch (IllegalAccessException e) {
            return false;
        }
    }

    /** 对应上游直接赋值 {@code this.moveHelper = ...}（该字段在主分支是 private）。 */
    public static void setMoveHelper(EntityLiving entity, EntityMoveHelper helper) {
        if (moveHelper == null) {
            moveHelper = ReflectionHelper.findField(EntityLiving.class, "moveHelper", "field_70765_h");
        }
        try {
            moveHelper.set(entity, helper);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("无法设置 EntityLiving.moveHelper", e);
        }
    }
}
