package com.hbm.hashup.mixin.stack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.hashup.stack.StackOptions;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagShort;

/**
 * 让存档里的堆叠数量不再受「一个字节」限制。
 *
 * <p>
 * 原版 {@code ItemStack.writeToNBT} 用 {@code setByte("Count", (byte) stackSize)}，
 * 数量超过 127 时 {@code (byte)} 截断会直接丢数据（300 变成 44）；
 * {@code readFromNBT} 对应的 {@code getByte("Count")} 也读不回来。
 * </p>
 *
 * <p>
 * 这里在写完之后把 Count 换成 short / int，读的时候再按类型读回来：
 * 数量 ≤ 127 时仍然保持原版的 byte 存法，老存档和没装本 mod 的服务端完全不受影响。
 * </p>
 */
@Mixin(ItemStack.class)
public class MixinItemStackNbt {

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void hbmhashup$writeCount(NBTTagCompound tag, CallbackInfoReturnable<NBTTagCompound> cir) {
        if (!StackOptions.enabled()) {
            return;
        }
        ItemStack self = (ItemStack) (Object) this;
        int count = self.stackSize;
        if (count <= StackOptions.VANILLA_MAX) {
            // 原版的一个字节够用，保持字节序兼容
            return;
        }
        if (count <= 32767) {
            tag.setShort("Count", (short) count);
        } else {
            tag.setInteger("Count", count);
        }
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void hbmhashup$readCount(NBTTagCompound tag, CallbackInfo ci) {
        if (!StackOptions.enabled()) {
            return;
        }
        NBTBase count = tag.getTag("Count");
        if (!(count instanceof NBTTagShort) && !(count instanceof NBTTagInt)) {
            // 原版的 byte，或根本没有 Count：交给原版逻辑
            return;
        }
        ItemStack self = (ItemStack) (Object) this;
        self.stackSize = Math.max(0, tag.getInteger("Count"));
    }
}
