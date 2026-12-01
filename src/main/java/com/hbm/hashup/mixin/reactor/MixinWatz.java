package com.hbm.hashup.mixin.reactor;

import com.hbm.hashup.reactor.ReactorCommandState;
import com.hbm.tileentity.machine.TileEntityWatz;

import api.hbm.redstoneoverradio.IRORInteractive;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 给 Watz 反应堆补上统一的 5 条 RoR 指令。 */
@Mixin(value = TileEntityWatz.class, remap = false)
public abstract class MixinWatz implements IRORInteractive {

    @Shadow
    public int heat;

    @Unique
    private final ReactorCommandState hashup$state = new ReactorCommandState();

    @Unique
    private int hashup$lastHeat;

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

    @Override
    public String runRORFunction(String name, String[] params) {
        return hashup$state.handle(name, params, new Runnable() {

            @Override
            public void run() {
                heat = 0;
            }
        });
    }

    @Inject(method = "disassemble", at = @At("HEAD"), cancellable = true, require = 0)
    private void hashup$gateMeltdown(CallbackInfo ci) {
        if (!hashup$state.meltdownEnabled) {
            ci.cancel();
        }
    }

    @Inject(method = "func_145845_h", at = @At("TAIL"), require = 0)
    private void hashup$cool(CallbackInfo ci) {
        // 燃料速率：按增量缩放本 tick 的热量增长
        if (heat > hashup$lastHeat) {
            int delta = heat - hashup$lastHeat;
            heat = hashup$lastHeat + (int) (delta * hashup$state.rateFactor());
        }
        // 热传导：额外散热
        if (heat > 0) {
            heat = (int) (heat * hashup$state.coolingFactor());
        }
        hashup$lastHeat = heat;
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
