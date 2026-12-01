package com.hbm.hashup.manual;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

/**
 * 给 HBM 手册正文做「按像素宽度断行」的预处理。
 *
 * <p>HBM 的 {@code GuiQMAW} 只在 <b>空格</b>、{@code [[}、{@code <br>} 处断行
 * （见 {@code GuiQMAW} 里对 {@code indexOf(" ")} 的依赖）。中文/日文没有空格，
 * 一整段会被当作单个 {@code QComponentText}，宽度远超 {@code maxLineLength}
 * （{@code xSize - 29}），结果直接溢出窗口右边界。</p>
 *
 * <p>本类在正文进入 {@code GuiQMAW} 解析前，按 {@link FontRenderer} 的实际字符宽度
 * 预先插入 {@code <br>}：</p>
 * <ul>
 *   <li>{@code <br>} 原样保留并重置行宽；</li>
 *   <li>{@code [[显示名|目标]]} 视为不可分割单元，按其显示名宽度占位；</li>
 *   <li>其余字符逐字累加宽度，超出即断行（对英文也安全：英文有空格，通常不会触发）。</li>
 * </ul>
 *
 * <p>只在客户端使用。</p>
 */
@SideOnly(Side.CLIENT)
public final class CjkWrapper {

    private CjkWrapper() {}

    /**
     * 自动取当前客户端的字体渲染器。由非 Mixin 类调用，保证 MC 成员名在混淆环境被正确重映射。
     *
     * @param text     已 compose 过的手册正文
     * @param maxWidth 允许的最大行宽（像素），HBM 中为 {@code xSize - 29}
     * @return 插入 {@code <br>} 后的文本
     */
    public static String wrap(String text, int maxWidth) {
        Minecraft mc = Minecraft.getMinecraft();
        return wrap(text, maxWidth, mc == null ? null : mc.fontRenderer);
    }

    /**
     * @param text     已 compose 过的手册正文（可含 {@code <br>}、{@code [[...]]}）
     * @param maxWidth 允许的最大行宽（像素），HBM 中为 {@code xSize - 29}
     * @param font     提供字符宽度的字体渲染器
     * @return 插入 {@code <br>} 后的文本
     */
    public static String wrap(String text, int maxWidth, FontRenderer font) {
        if (text == null || text.isEmpty() || font == null || maxWidth <= 0) {
            return text;
        }

        StringBuilder out = new StringBuilder(text.length() + text.length() / 12 + 16);
        int lineWidth = 0;
        int i = 0;
        int n = text.length();

        while (i < n) {
            // 显式换行
            if (text.startsWith("<br>", i)) {
                out.append("<br>");
                lineWidth = 0;
                i += 4;
                continue;
            }

            // 内链：整体不切断
            if (text.startsWith("[[", i)) {
                int end = text.indexOf("]]", i + 2);
                if (end != -1) {
                    String token = text.substring(i, end + 2);
                    String display = displayOf(token);
                    int w = font.getStringWidth(display);
                    if (lineWidth > 0 && lineWidth + w > maxWidth) {
                        out.append("<br>");
                        lineWidth = 0;
                    }
                    out.append(token);
                    lineWidth += w;
                    i = end + 2;
                    continue;
                }
            }

            char c = text.charAt(i);
            // 行首空格丢弃，避免换行后出现悬挂空格
            if (c == ' ' && lineWidth == 0) {
                i++;
                continue;
            }

            int w = font.getStringWidth(String.valueOf(c));
            if (lineWidth > 0 && lineWidth + w > maxWidth) {
                out.append("<br>");
                lineWidth = 0;
                if (c == ' ') {
                    i++;
                    continue;
                }
            }

            out.append(c);
            lineWidth += w;
            i++;
        }

        return out.toString();
    }

    /** 取 {@code [[显示名|目标]]} 中真正显示的文本（{@code |} 前）；无 {@code |} 时取整体。 */
    private static String displayOf(String token) {
        String inner = token.substring(2, token.length() - 2);
        int pipe = inner.indexOf('|');
        return pipe >= 0 ? inner.substring(0, pipe) : inner;
    }
}
