package com.hbm.hashup.mixin.ror;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.hashup.ror.HashUPRorTerminal;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKTerminal;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/**
 * 控制台的「原版侧」接线：每 tick 把世界/坐标交给
 * {@link MixinRBMKTerminalControl}，读档存档时把目标、别名、收包开关一起存取。
 *
 * <p>
 * 这里只挂原版方法（{@code updateEntity} / {@code readFromNBT} / {@code writeToNBT}），
 * 用 MCP 名 + refmap，开发环境和生产环境都能命中；坐标/世界通过 {@code TileEntity} 的公有字段拿，
 * 不写 {@code @Shadow}，免得 refmap 缺项。
 * </p>
 */
@Mixin(value = TileEntityRBMKTerminal.class)
public abstract class MixinRBMKTerminal {

    @Inject(method = "updateEntity", at = @At("HEAD"), require = 0)
    private void hashup$rorTick(CallbackInfo ci) {
        TileEntity self = (TileEntity) (Object) this;
        ((HashUPRorTerminal) (Object) this).hashup$rorTick(self.getWorldObj(), self.xCoord, self.yCoord, self.zCoord);
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"), require = 0)
    private void hashup$rorRead(NBTTagCompound nbt, CallbackInfo ci) {
        ((HashUPRorTerminal) (Object) this).hashup$rorReadFromNBT(nbt);
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"), require = 0)
    private void hashup$rorWrite(NBTTagCompound nbt, CallbackInfo ci) {
        ((HashUPRorTerminal) (Object) this).hashup$rorWriteToNBT(nbt);
    }
}
