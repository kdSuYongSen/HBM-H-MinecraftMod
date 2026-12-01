package com.hbm.hashup.mixin.client;

import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 HBM 原版门机关「音效与动画不匹配 / 从头重播」。
 *
 * <p>{@code onChunkUnload()} 会 {@code stopSound()} 并把 audio 置空，但重新加载时
 * {@code readFromNBT()} 只恢复 state、不恢复循环音效；音效只能等下一次 state 真正
 * 变化时才由 {@code handleNewState} 从头启动，节拍与动画错位。</p>
 *
 * <p>这里在周期性状态同步包（state 未变化）到达时，若发现处于开/关动画态但循环音效
 * 缺失，就补启对应循环且不碰 animStartTime，避免动画跳变或音效重播。</p>
 *
 * <p>注入目标是 HBM 自有方法（不在 Minecraft 混淆表内），因此 {@code remap=false}；
 * 字段/方法引用均为 HBM 自身符号，reobf 阶段不受影响。</p>
 */
@Mixin(value = TileEntityDoorGeneric.class, remap = false)
public abstract class MixinDoorSound {

    @Shadow
    private AudioWrapper audio;

    @Inject(method = "handleNewState", at = @At("HEAD"))
    private void hbmhashup$restoreLoopSound(byte newState, CallbackInfo ci) {
        TileEntityDoorGeneric self = (TileEntityDoorGeneric) (Object) this;

        // 只在 state 未变化的周期性同步包里补音效；真正的状态切换交给原版，
        // 避免与 handleNewState 内的 startSound 重复造成从头重播。
        if (self.state != newState) return;
        if (newState != TileEntityDoorGeneric.STATE_OPENING && newState != TileEntityDoorGeneric.STATE_CLOSING) return;
        if (this.audio != null) return;

        DoorDecl door = self.getDoorType();
        if (door == null) return;

        String loop = newState == TileEntityDoorGeneric.STATE_OPENING
            ? door.getOpenSoundLoop()
            : door.getCloseSoundLoop();
        if (loop == null) return;

        this.audio = MainRegistry.proxy.getLoopedSound(
            loop, self.xCoord, self.yCoord, self.zCoord, self.getVolume(), 10.0F, 1.0F
        );
        this.audio.startSound();
    }
}
