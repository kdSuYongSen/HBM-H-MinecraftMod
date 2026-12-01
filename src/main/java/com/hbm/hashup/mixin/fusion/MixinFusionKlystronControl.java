package com.hbm.hashup.mixin.fusion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.hashup.fusion.FusionKlystronTuning;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron;

import api.hbm.redstoneoverradio.IRORInteractive;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/**
 * 调速管目标值的两个「玩家入口」：GUI 输入框（{@code receiveControl}）与红石指令
 * {@code FUN:settarget}（{@code runRORFunction}）。
 *
 * <p>
 * 这两个方法都是 HBM 自己声明的，方法名不在混淆表里，所以这里用 {@code remap = false}：
 * 生成环境和开发环境用的名字完全一致，两边都能命中。
 * </p>
 */
@Mixin(value = TileEntityFusionKlystron.class, remap = false)
public abstract class MixinFusionKlystronControl {

    @Shadow
    public long outputTarget;

    /** GUI 输入框：原版在这里硬夹 0..1,000,000。 */
    @Inject(method = "receiveControl", at = @At("HEAD"), cancellable = true, require = 0)
    private void hashup$receiveControl(EntityPlayer player, NBTTagCompound data, CallbackInfo ci) {
        if (data.hasKey("amount")) {
            this.outputTarget = FusionKlystronTuning.clampTarget(data.getLong("amount"));
            ci.cancel();
        }
    }

    /** 红石指令 FUN:settarget：原版上限写死 1,000,000。 */
    @Inject(method = "runRORFunction", at = @At("HEAD"), cancellable = true, require = 0)
    private void hashup$rorSetTarget(String name, String[] params, CallbackInfoReturnable<String> cir) {
        if ("FUN:settarget".equals(name) && params != null && params.length == 1) {
            this.outputTarget = IRORInteractive.parseInt(params[0], 0, (int) FusionKlystronTuning.maxOutput());
            cir.setReturnValue(null);
        }
    }
}
