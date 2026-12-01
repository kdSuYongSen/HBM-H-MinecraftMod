package com.hbm.hashup.gui;

import com.hbm.hashup.HashUP;
import com.kdsys.reactionindustry.config.RIOptions;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiOpenEvent;

/**
 * 在主菜单打开时接管 {@link GuiOpenEvent}，直接把主菜单替换成一次性的功能提示页。
 *
 * <p>比用 ClientTickEvent 轮询可靠：1.7.10 的 {@code Minecraft.displayGuiScreen(null)}
 * 会先构造 {@link GuiMainMenu} 再发事件，因此这里一定能拿到主菜单实例作为返回目标。
 * 「开始游戏」只在本次进程内不再弹出；勾选「不再提示」会写入 {@link RIOptions} 持久化。</p>
 */
@SideOnly(Side.CLIENT)
public final class StartupNoticeHandler {

    private boolean shownThisSession = false;

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (shownThisSession || RIOptions.noticeSkipped()) {
            return;
        }
        if (!(event.gui instanceof GuiMainMenu)) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld != null) {
            return;
        }

        shownThisSession = true;
        HashUP.LOG.info("[notice] showing HBM-HashUP notice on main menu");
        event.gui = new GuiHashUPNotice((GuiScreen) event.gui);
    }
}
