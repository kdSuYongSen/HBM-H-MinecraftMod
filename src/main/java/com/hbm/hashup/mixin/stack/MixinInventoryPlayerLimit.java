package com.hbm.hashup.mixin.stack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.hashup.stack.StackOptions;

import net.minecraft.entity.player.InventoryPlayer;

/**
 * 放开玩家背包每个格子的容量上限。
 *
 * <p>
 * 原版 {@code InventoryPlayer.getInventoryStackLimit()} 硬编码返回 64，
 * 并且在 {@code storeItemStack}（往背包里塞物品的入口）里用它做二次判断：
 * </p>
 * <pre>
 * this.mainInventory[i].stackSize &lt; this.mainInventory[i].getMaxStackSize()
 *     &amp;&amp; this.mainInventory[i].stackSize &lt; this.getInventoryStackLimit()
 * </pre>
 *
 * <p>只放开 {@code Item.getItemStackLimit} 的话，背包仍然会被这一行卡在 64，所以这里一起改掉。</p>
 */
@Mixin(InventoryPlayer.class)
public class MixinInventoryPlayerLimit {

    @Inject(method = "getInventoryStackLimit", at = @At("HEAD"), cancellable = true)
    private void hbmhashup$raiseInventoryLimit(CallbackInfoReturnable<Integer> cir) {
        if (!StackOptions.enabled()) {
            return;
        }
        cir.setReturnValue(StackOptions.limit());
    }
}
