package com.hbm.hashup.mixin.reactor;

import com.hbm.hashup.reactor.ReactorCommandState;
import com.hbm.tileentity.machine.TileEntityPWRController;

import api.hbm.redstoneoverradio.IRORInteractive;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 给 PWR 控制器补上统一的 5 条 RoR 指令（保留原有的 setrods / jettison）。 */
@Mixin(value = TileEntityPWRController.class, remap = false)
public abstract class MixinPWRController implements IRORInteractive {

    @Shadow
    public long coreHeat;
    @Shadow
    public int typeLoaded;
    @Shadow
    public int amountLoaded;
    @Shadow
    public double rodTarget;
    @Shadow
    public long coreHeatCapacity;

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
                coreHeat = 0;
                typeLoaded = -1;
                amountLoaded = 0;
                rodTarget = 0.0D;
            }
        });
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method = "meltDown", at = @At("HEAD"), cancellable = true, require = 0)
    private void hashup$gateMeltdown(CallbackInfo ci) {
        if (!hashup$state.meltdownEnabled) {
            coreHeat = (long) (coreHeatCapacity * 0.9D);
            ci.cancel();
        }
    }

    @Inject(method = "func_145845_h", at = @At("TAIL"), require = 0)
    private void hashup$cool(CallbackInfo ci) {
        // 燃料速率：按增量缩放本 tick 的热量增长
        if (coreHeat > hashup$lastHeat) {
            long delta = coreHeat - hashup$lastHeat;
            coreHeat = hashup$lastHeat + (long) (delta * hashup$state.rateFactor());
        }
        // 热传导：额外散热
        if (coreHeat > 0) {
            coreHeat = (long) (coreHeat * hashup$state.coolingFactor());
        }
        hashup$lastHeat = coreHeat;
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
