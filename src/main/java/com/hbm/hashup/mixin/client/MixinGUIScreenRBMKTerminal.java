package com.hbm.hashup.mixin.client;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.hashup.ror.RorTerminalView;
import com.hbm.inventory.gui.GUIScreenRBMKTerminal;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;

/**
 * 指令控制台 GUI 的提示面板。
 *
 * <p>
 * 原版这个界面只画了 6 行硬编码英文（chan/send/start/stop/clear），既没提寻址，也没提我们加的
 * target/recv/封套报文，玩家基本只能靠猜。这里整块换成「标题 + 频道/目标/收包状态 + 指令速查 +
 * 最近几条报文 + 输入行 + 底部提示」，文案走本模组的语言键（缺语言时自动回落 en_US）。
 * </p>
 *
 * <p>
 * 三处细节：
 * </p>
 * <ul>
 *   <li>原版在终端被拆掉时会自动关界面，所以终端无效时必须放行原版逻辑（不取消）；</li>
 *   <li>通过反射读 {@code lastTerminal} 再转成 {@link RorTerminalView}，避免编译期解析 HBM TE 的
 *       OpenComputers 继承链；</li>
 *   <li>输入框本身是 0×0 的隐形字段（原版靠方块表面的 TESR 显示正在输入的内容），这里顺手把它画出来。</li>
 * </ul>
 */
@Mixin(value = GUIScreenRBMKTerminal.class)
public abstract class MixinGUIScreenRBMKTerminal {

    @Shadow
    protected FontRenderer fontRendererObj;

    @Shadow
    protected GuiTextField line;

    @Shadow
    public int width;

    @Shadow
    public int height;

    /** 原版 GUI 里的静态引用，靠反射取，避免直接引用 HBM 的 TE 类型。 */
    @Unique
    private static TileEntity hashup$terminal() {
        try {
            Object value = GUIScreenRBMKTerminal.class.getField("lastTerminal")
                .get(null);
            return value instanceof TileEntity ? (TileEntity) value : null;
        } catch (Throwable t) {
            return null;
        }
    }

    @Inject(method = "drawScreen", at = @At("HEAD"), cancellable = true, require = 0)
    private void hashup$draw(int mouseX, int mouseY, float partial, CallbackInfo ci) {
        TileEntity terminal = hashup$terminal();
        if (terminal == null || terminal.isInvalid() || this.line == null) {
            return; // 交给原版：它会关掉界面并把焦点还给游戏
        }
        ci.cancel();

        RorTerminalView view = (RorTerminalView) (Object) terminal;
        int w = this.width * 2;
        int h = this.height * 2;

        GL11.glPushMatrix();
        GL11.glScaled(0.5D, 0.5D, 1.0D);
        hashup$panel(w, h);
        int x = 14;
        int y = 12;

        this.fontRendererObj.drawString("§a" + hashup$tr("hbmhashup.terminal.title"), x, y, 0xFFFFFF);
        y += 14;

        String channel = view.hashup$viewChannel();
        String status = "§7" + hashup$tr("hbmhashup.terminal.channel") + "§r "
            + (channel.isEmpty() ? "§8" + hashup$tr("hbmhashup.terminal.none") : "§f" + channel) + "  §7"
            + hashup$tr("hbmhashup.terminal.target") + "§r §f"
            + view.hashup$viewTarget() + "  §7"
            + hashup$tr("hbmhashup.terminal.recv") + "§r "
            + (view.hashup$viewRecv() ? "§a" + hashup$tr("hbmhashup.terminal.on") : "§c" + hashup$tr("hbmhashup.terminal.off"));
        this.fontRendererObj.drawString(status, x, y, 0xFFFFFF);
        y += 12;
        this.fontRendererObj.drawString("§8" + hashup$repeat("─", 120), x, y, 0xFFFFFF);
        y += 10;

        String[][] help = new String[][] {
            { "chan <name>", hashup$tr("hbmhashup.terminal.help.chan") },
            { "target <x,y,z>", hashup$tr("hbmhashup.terminal.help.target") },
            { "target <name> <x,y,z>", hashup$tr("hbmhashup.terminal.help.alias") },
            { "target <name> | *", hashup$tr("hbmhashup.terminal.help.wild") },
            { "send <cmd>", hashup$tr("hbmhashup.terminal.help.send") },
            { "start <cmd> | stop", hashup$tr("hbmhashup.terminal.help.repeat") },
            { "recv on|off", hashup$tr("hbmhashup.terminal.help.recv") },
            { "? [cmd]", hashup$tr("hbmhashup.terminal.help.help") },
            { "clear | horse | selfdestruct", hashup$tr("hbmhashup.terminal.help.misc") } };
        for (String[] row : help) {
            this.fontRendererObj.drawString("§e" + row[0] + " §8- §7" + row[1], x, y, 0xFFFFFF);
            y += 11;
        }

        y += 4;
        this.fontRendererObj.drawString("§8" + hashup$tr("hbmhashup.terminal.wire"), x, y, 0xFFFFFF);
        y += 14;

        // 最近 3 条报文（新的在上），GUI 打开时也能看到反馈
        String[] history = view.hashup$viewHistory();
        if (history != null) {
            int shown = 0;
            for (int i = 0; i < history.length && shown < 3; i++) {
                String entry = history[i];
                if (entry == null || entry.isEmpty()) {
                    continue;
                }
                String color = entry.startsWith(">>") ? "§a" : entry.startsWith("==") ? "§e" : "§8";
                this.fontRendererObj.drawString(color + hashup$trim(entry, 150), x, y, 0xFFFFFF);
                y += 10;
                shown++;
            }
        }

        // 输入行
        int inputY = h - 34;
        this.fontRendererObj.drawString("§a>", x, inputY, 0xFFFFFF);
        String text = this.line.getText();
        this.fontRendererObj.drawString("§f" + hashup$trim(text, 150) + "§a_", x + 10, inputY, 0xFFFFFF);
        this.fontRendererObj.drawString("§8" + hashup$tr("hbmhashup.terminal.hint"), x, h - 18, 0xFFFFFF);

        GL11.glPopMatrix();
    }

    /** 半透明底板 + 边框，避免文字直接压在草地上看不清。 */
    @Unique
    private static void hashup$panel(int w, int h) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(0.02F, 0.03F, 0.02F, 0.82F);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(4.0F, 4.0F);
        GL11.glVertex2f(4.0F, h - 4.0F);
        GL11.glVertex2f(w - 4.0F, h - 4.0F);
        GL11.glVertex2f(w - 4.0F, 4.0F);
        GL11.glEnd();

        GL11.glColor4f(0.2F, 0.6F, 0.3F, 0.9F);
        GL11.glLineWidth(1.0F);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        GL11.glVertex2f(4.0F, 4.0F);
        GL11.glVertex2f(4.0F, h - 4.0F);
        GL11.glVertex2f(w - 4.0F, h - 4.0F);
        GL11.glVertex2f(w - 4.0F, 4.0F);
        GL11.glEnd();

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    @Unique
    private static String hashup$repeat(String unit, int count) {
        StringBuilder sb = new StringBuilder(unit.length() * count);
        for (int i = 0; i < count; i++) {
            sb.append(unit);
        }
        return sb.toString();
    }

    @Unique
    private String hashup$trim(String text, int maxWidth) {
        String value = text == null ? "" : text;
        if (this.fontRendererObj.getStringWidth(value) <= maxWidth) {
            return value;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            if (this.fontRendererObj.getStringWidth(sb.toString() + value.charAt(i) + "...") > maxWidth) {
                break;
            }
            sb.append(value.charAt(i));
        }
        return sb + "...";
    }

    @Unique
    private static String hashup$tr(String key) {
        String value = StatCollector.translateToLocal(key);
        return value == null || value.isEmpty() ? key : value;
    }
}
