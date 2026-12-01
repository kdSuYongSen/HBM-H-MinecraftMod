// 手工编写（非反编译产物）：实体「是否有重力」的侧表。
//
// 上游用的是 HbmLivingProps 里新增的 atmosphere/gravity 字段（连带 NBT 与字节流同步）。
// 主分支的 HbmLivingProps 没有这两个字段，而它是 HBM 本体的 extprop 类，不能改；
// 复制整个类又要额外注册 extprop + 同步通道，成本远高于收益。
//
// 这里先用一张侧表实现同样的语义：有大气 → 有重力。
// 等 P4 大气系统移植完（EntityEffectHandler 的 setAtmosphere 调用点接上）再考虑换成完整 extprop。
package com.hbm.hashup.space.util;

import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import java.util.Map;
import java.util.WeakHashMap;

public final class SpaceLivingProps {

    /** 实体 → 是否有重力。用弱引用，实体卸载后自动回收。 */
    private static final Map<Entity, Boolean> GRAVITY = new WeakHashMap<>();

    private SpaceLivingProps() {}

    /** 对应上游 {@code HbmLivingProps.setAtmosphere}：有大气就有了重力。 */
    public static void setAtmosphere(EntityLivingBase entity, CBT_Atmosphere atmosphere) {
        if (entity == null) {
            return;
        }
        synchronized (GRAVITY) {
            GRAVITY.put(entity, atmosphere != null);
        }
    }

    /** 对应上游 {@code HbmLivingProps.hasGravity}。 */
    public static boolean hasGravity(EntityLivingBase entity) {
        if (entity == null) {
            return false;
        }
        synchronized (GRAVITY) {
            return Boolean.TRUE.equals(GRAVITY.get(entity));
        }
    }

    public static void clear(EntityLivingBase entity) {
        synchronized (GRAVITY) {
            GRAVITY.remove(entity);
        }
    }
}
