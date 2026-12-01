package com.hbm.hashup.audio;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenOptionsSounds;

import com.hbm.hashup.Config;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * 在"音乐和声音"选项界面加一个手动重载按钮，作为自动检测失效时的兜底入口。
 *
 * <p>按钮只在该界面出现，点击后走 {@link AudioDeviceFixer#requestManualReload(String)}，
 * 与自动检测共用同一套防抖与无缝优先逻辑。
 */
@SideOnly(Side.CLIENT)
public final class AudioReloadGuiHandler {

    /** 避开原版 Done 按钮的 id 200。 */
    private static final int BUTTON_ID = 0x4A17;
    private static final String LABEL = "Reload Audio";

    /** 最近一次点击的按钮，重建结束后据此恢复文字。 */
    private static GuiButton lastButton;

    private AudioReloadGuiHandler() {}

    /** 重建完成（或失败）后恢复按钮文字，避免一直停在 "Reloading..."。 */
    static void notifyReloadFinished() {
        GuiButton button = lastButton;
        lastButton = null;
        if (button != null) {
            button.displayString = LABEL;
        }
    }

    /** 注册到 Forge 事件总线（GuiScreenEvent 由 MinecraftForge.EVENT_BUS 发布）。 */
    public static void register() {
        MinecraftForge.EVENT_BUS.register(new AudioReloadGuiHandler());
    }

    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!Config.audioFixEnabled) return;
        if (!(event.gui instanceof GuiScreenOptionsSounds)) return;

        // 垂直位置放在 Done 按钮上方一行，水平居中，避开其他控件
        GuiScreen screen = event.gui;
        int x = screen.width / 2 - 100;
        int y = screen.height / 6 + 144;

        List buttonList = event.buttonList;
        // 防重复：界面可能多次 init
        for (Object o : buttonList) {
            if (o instanceof GuiButton && ((GuiButton) o).id == BUTTON_ID) return;
        }
        lastButton = null;
        buttonList.add(new GuiButton(BUTTON_ID, x, y, 200, 20, LABEL));
    }

    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (event.button == null || event.button.id != BUTTON_ID) return;
        // 立即给出可见反馈；重建在主线程下一 tick 执行，这里只改按钮文字不会影响它
        lastButton = event.button;
        event.button.displayString = "§eReloading...";
        AudioDeviceFixer.requestManualReload("options screen button");
    }
}
