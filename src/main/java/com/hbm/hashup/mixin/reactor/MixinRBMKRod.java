package com.hbm.hashup.mixin.reactor;

import com.hbm.hashup.reactor.ReactorCommandState;
import com.hbm.hashup.reactor.ReactorStateHolder;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRod;

import api.hbm.redstoneoverradio.IRORInteractive;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** RBMK 燃料棒：把统一指令合并进它自己的指令表（实际处理在基类）。 */
@Mixin(value = TileEntityRBMKRod.class, remap = false)
public abstract class MixinRBMKRod implements IRORInteractive {

    @Unique
    private double hashup$lastHeat;

    @Unique
    private ReactorCommandState hashup$state() {
        return ((ReactorStateHolder) (Object) this).hashup$getState();
    }

    @Inject(method = "getFunctionInfo", at = @At("RETURN"), cancellable = true, require = 0)
    private void hashup$info(CallbackInfoReturnable<String[]> cir) {
        cir.setReturnValue(hashup$state().merge(cir.getReturnValue()));
    }

    @Inject(method = "func_145845_h", at = @At("TAIL"), require = 0)
    private void hashup$cool(CallbackInfo ci) {
        ReactorStateHolder holder = (ReactorStateHolder) (Object) this;
        double heat = holder.hashup$getHeat();
        if (heat > hashup$lastHeat) {
            double delta = heat - hashup$lastHeat;
            heat = hashup$lastHeat + delta * hashup$state().rateFactor();
        }
        if (heat > 0.0D) {
            heat = heat * hashup$state().coolingFactor();
        }
        holder.hashup$setHeat(heat);
        hashup$lastHeat = heat;
    }

    @Inject(method = "provideRORValue", at = @At("HEAD"), cancellable = true, require = 0)
    private void hashup$value(String name, CallbackInfoReturnable<String> cir) {
        String value = hashup$state().value(name);
        if (value != null) {
            cir.setReturnValue(value);
        }
    }
}
