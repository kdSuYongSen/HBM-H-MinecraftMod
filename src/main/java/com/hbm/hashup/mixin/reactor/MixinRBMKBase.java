package com.hbm.hashup.mixin.reactor;

import com.hbm.hashup.reactor.ReactorCommandState;
import com.hbm.hashup.reactor.ReactorStateHolder;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBase;

import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 给 RBMK 所有柱体补上统一的 5 条 RoR 指令（融毁/阈值/散热/燃料/停堆）。 */
@Mixin(value = TileEntityRBMKBase.class, remap = false)
public abstract class MixinRBMKBase implements IRORInteractive, IRORValueProvider, ReactorStateHolder {

    @Shadow
    public double heat;

    @Unique
    private final ReactorCommandState hashup$state = new ReactorCommandState();

    @Override
    public ReactorCommandState hashup$getState() {
        return hashup$state;
    }

    @Override
    public double hashup$getHeat() {
        return heat;
    }

    @Override
    public void hashup$setHeat(double value) {
        heat = value;
    }

    @Override
    public String[] getFunctionInfo() {
        return hashup$state.merge(new String[0]);
    }

    @Override
    public String provideRORValue(String name) {
        return hashup$state.value(name);
    }

    @Override
    public String runRORFunction(String name, String[] params) {
        return hashup$state.handle(name, params, new Runnable() {

            @Override
            public void run() {
                heat = 0.0D;
            }
        });
    }

    @Inject(method = "meltdown", at = @At("HEAD"), cancellable = true, require = 0)
    private void hashup$gateMeltdown(CallbackInfo ci) {
        if (!hashup$state.meltdownEnabled) {
            heat = 0.0D;
            ci.cancel();
        }
    }

    @Inject(method = "maxHeat", at = @At("RETURN"), cancellable = true, require = 0)
    private void hashup$threshold(CallbackInfoReturnable<Double> cir) {
        if (hashup$state.threshold > 0) {
            cir.setReturnValue((double) hashup$state.threshold);
        }
    }
}
