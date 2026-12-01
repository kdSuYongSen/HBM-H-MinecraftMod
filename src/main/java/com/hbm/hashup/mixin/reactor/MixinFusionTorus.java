package com.hbm.hashup.mixin.reactor;

import com.hbm.hashup.reactor.ReactorCommandState;
import com.hbm.tileentity.machine.fusion.TileEntityFusionTorus;

import api.hbm.redstoneoverradio.IRORInteractive;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 给聚变环补上统一的 5 条 RoR 指令（保留原有的 setrecipe）。 */
@Mixin(value = TileEntityFusionTorus.class, remap = false)
public abstract class MixinFusionTorus implements IRORInteractive {

    @Shadow
    public long plasmaEnergy;
    @Shadow
    public long klystronEnergy;

    @Unique
    private final ReactorCommandState hashup$state = new ReactorCommandState();

    @Unique
    private long hashup$lastHeat;

    @Inject(method = "getFunctionInfo", at = @At("RETURN"), cancellable = true, require = 0)
    private void hashup$info(CallbackInfoReturnable<String[]> cir) {
        cir.setReturnValue(hashup$state.merge(cir.getReturnValue()));
    }

    @Inject(method = "provideRORValue", at = @At("HEAD"), cancellable = true, require = 0)
    private void hashup$value(String name, CallbackInfoReturnable<String> cir) {
        String value = hashup$state.value(name);
        if (value != null) {
            cir.setReturnValue(value);
        }
    }

    @Inject(method = "runRORFunction", at = @At("HEAD"), cancellable = true, require = 0)
    private void hashup$command(String name, String[] params, CallbackInfoReturnable<String> cir) {
        String result = hashup$state.handle(name, params, new Runnable() {

            @Override
            public void run() {
                plasmaEnergy = 0L;
                klystronEnergy = 0L;
            }
        });
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method = "func_145845_h", at = @At("TAIL"), require = 0)
    private void hashup$cool(CallbackInfo ci) {
        // 燃料速率：按增量缩放本 tick 的热量增长
        if (plasmaEnergy > hashup$lastHeat) {
            long delta = plasmaEnergy - hashup$lastHeat;
            plasmaEnergy = hashup$lastHeat + (long) (delta * hashup$state.rateFactor());
        }
        // 热传导：额外散热
        if (plasmaEnergy > 0) {
            plasmaEnergy = (long) (plasmaEnergy * hashup$state.coolingFactor());
        }
        hashup$lastHeat = plasmaEnergy;
    }

    @Inject(method = "func_145839_a", at = @At("TAIL"), require = 0)
    private void hashup$read(NBTTagCompound nbt, CallbackInfo ci) {
        hashup$state.read(nbt);
    }

    @Inject(method = "func_145841_b", at = @At("TAIL"), require = 0)
    private void hashup$write(NBTTagCompound nbt, CallbackInfo ci) {
        hashup$state.write(nbt);
    }
}
