package com.hbm.hashup.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin 接入示例 —— 证明 HBM-HashUP 能改写 HBM 内部类。
 *
 * <p>注入点选的是 HBM 的矿物筛选机 {@code TileEntityMachineOreSlopper#updateEntity()}，
 * 因为它是普通 TileEntity，只在世界加载后才被 JVM 载入，绝不会影响启动阶段。
 *
 * <p>当前方法体为空，等于"零行为验证"：接入正确时游戏毫无变化，
 * 接入错误时该方块一被加载就会抛 {@code MixinApplyError}。要写真正的改动，在方法体里加逻辑即可。
 */
@Mixin(targets = "com.hbm.tileentity.machine.TileEntityMachineOreSlopper")
public class MixinOreSlopper {

    @Inject(method = "updateEntity", at = @At("HEAD"))
    private void hbmhashup$onUpdate(CallbackInfo ci) {
        // 示例：这里可以
        //   - 读 this 的字段（配合 accessor/invoker）
        //   - @Inject(..., cancellable = true) 后 ci.cancel() 拦掉原逻辑
        //   - 配合 @Redirect 改写某个调用的返回值
    }
}
