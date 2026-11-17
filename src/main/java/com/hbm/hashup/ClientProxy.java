package com.hbm.hashup;

import com.hbm.hashup.audio.AudioDeviceFixer;
import com.hbm.hashup.audio.AudioReloadGuiHandler;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);

        // 音频设备热插拔修复：只在客户端注册（AudioDeviceFixer 标注了 @SideOnly(CLIENT)）
        if (Config.audioFixEnabled) {
            FMLCommonHandler.instance()
                .bus()
                .register(new AudioDeviceFixer());
            // GuiScreenEvent 走 Forge 事件总线，不是 FML bus
            AudioReloadGuiHandler.register();
            HashUP.LOG.info("[audio] device hot-plug fixer + options-screen reload button registered");
        }
    }
}
