package com.hbm.hashup.mixin.client;

import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.tileentity.TileEntityDoorGeneric;

/**
 * 修复 HBM 原版门机关「动画回弹」。
 *
 * <p>{@code writeToNBT} 用 {@code setLong("animStartTime", ...)} 保存毫秒时间戳，
 * 但 {@code readFromNBT} 误用 {@code getInteger("animStartTime")} 按 32 位整数读取。
 * 约 1.7e12 的毫秒值被截断成错误数字，客户端渲染时
 * {@code System.currentTimeMillis() - animStartTime} 变成巨大值或负值，
 * 门在区块加载 / 读档瞬间直接跳到终点或起点，看起来就是「弹回去」。</p>
 *
 * <p>这里在 readFromNBT 结束后用 getLong 重新读取正确值。</p>
 */
@Mixin(TileEntityDoorGeneric.class)
public abstract class MixinDoorAnimation {

    /** NBT 的 TAG_Long 类型号。 */
    private static final int NBT_TAG_LONG = 4;

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void hbmhashup$restoreAnimStartTime(NBTTagCompound tag, CallbackInfo ci) {
        if (tag.hasKey("animStartTime", NBT_TAG_LONG)) {
            ((TileEntityDoorGeneric) (Object) this).animStartTime = tag.getLong("animStartTime");
        }
    }
}
