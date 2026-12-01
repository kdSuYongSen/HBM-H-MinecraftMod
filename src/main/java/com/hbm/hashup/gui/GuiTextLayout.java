package com.hbm.hashup.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import org.lwjgl.opengl.GL11;

/**
 * GUI 文本排版工具。
 *
 * <p>
 * 本 mod 的界面文案全部走语言文件，而各语言的长度差异极大：同一个「结构不完整」，
 * 中文只有 45px，德语 126px，法语 118px；启动提示页最长的那行在德语下更是达到 492px。
 * 1.7.10 的 {@link FontRenderer} 只会把文字照原样画出去，超出面板的部分会直接糊到屏幕上
 * （甚至糊到屏幕外看不见）。
 * </p>
 *
 * <p>
 * 这里提供三件事：
 * </p>
 * <ol>
 *   <li>{@link #fitScale}：算出把一组文本压进给定宽度所需的统一缩放系数，
 *       保证同一组文字大小一致（不会出现一行大一行小）；</li>
 *   <li>{@link #drawScaled}：按该系数绘制文字；缩得太狠时退化为截断加省略号，
 *       绝不越界；</li>
 *   <li>{@link #wrap}：按像素宽度折行（CJK 逐字断行，西文按空格断行），
 *       用于把一行超长的说明拆成多行。</li>
 * </ol>
 *
 * <p>
 * <b>缩放坐标的推导</b>（1.7.10 的矩阵顺序很容易搞反，这里写清楚）：
 * OpenGL 的 {@code glTranslatef} / {@code glScalef} 都是<b>右乘</b>当前矩阵，
 * 所以在「已经平移了 (guiLeft, guiTop)」的模型视图里再压入 {@code glScalef(s,s,1)}，
 * 最终变换是 {@code T(guiLeft,guiTop) · S(s,s)}，也就是
 * <b>先缩放、后平移</b>：模型空间的 x 会被放大 s 倍，再整体加上 guiLeft。
 * 因此若希望文字在面板局部坐标里以 {@code centerX} 为中心、顶边在 {@code y}，
 * 模型空间里应该传：
 * </p>
 * <pre>
 *   x = centerX / s - w / 2      // w 是字体量出来的原始宽度
 *   y = y / s
 * </pre>
 * <p>
 * 直接把 {@code centerX}、{@code y} 原样传下去，文字就会偏出去半个字宽、高度也错位。
 * 整个屏幕坐标系的界面（{@code GuiScreen}）没有这层平移，公式一样成立。
 * </p>
 */
public final class GuiTextLayout {

    /** 缩放下限：低于这个比例字就看不清了，改用截断。 */
    public static final float MIN_SCALE = 0.6F;

    /** 一行文字的高度（1.7.10 的 FONT_HEIGHT = 9）。 */
    public static final int LINE_HEIGHT = 9;

    /** 省略号「…」的宽度（4px，见 unicode 字形表）。 */
    private static final int ELLIPSIS_WIDTH = 4;

    private GuiTextLayout() {}

    /**
     * 求把 {@code lines} 里最宽的一行压进 {@code maxWidth} 所需的统一缩放系数。
     *
     * @param fr       字体渲染器
     * @param lines    待测量的文本行
     * @param maxWidth 允许的最大宽度（像素）
     * @return 缩放系数，范围 {@code [0, 1]}；全部放得下时返回 1
     */
    public static float fitScale(FontRenderer fr, List<String> lines, int maxWidth) {
        if (maxWidth <= 0) {
            return 1.0F;
        }
        float scale = 1.0F;
        for (String line : lines) {
            if (line == null || line.isEmpty()) {
                continue;
            }
            int w = fr.getStringWidth(line);
            if (w > 0) {
                scale = Math.min(scale, (float) maxWidth / w);
            }
        }
        return scale;
    }

    /**
     * 以 {@code centerX} 为中心绘制一行文字，超宽时按 {@code scale} 缩小。
     *
     * <p>缩放系数低于 {@link #MIN_SCALE} 时改为截断文本（尾部加省略号），
     * 保证无论语言多长都不会画出界。</p>
     *
     * @param maxWidth 允许的最大宽度（像素）；缩到 {@link #MIN_SCALE} 以下时按它截断
     * @param shadow   是否带阴影（{@code Gui.drawCenteredString} 带阴影，
     *                 聚变堆界面用的是不带阴影的 {@code drawString}）
     */
    public static void drawScaled(FontRenderer fr, String text, int centerX, int y, int color,
        float scale, boolean shadow, int maxWidth) {
        if (text == null || text.isEmpty()) {
            return;
        }
        int w = fr.getStringWidth(text);
        if (w <= 0) {
            return;
        }
        if (scale < MIN_SCALE) {
            // 缩到看不清了，宁可截断也不越界
            String trimmed = trim(fr, text, maxWidth);
            drawCentered(fr, trimmed, centerX, y, color, shadow);
            return;
        }
        if (scale >= 0.999F) {
            drawCentered(fr, text, centerX, y, color, shadow);
            return;
        }
        GL11.glPushMatrix();
        GL11.glScalef(scale, scale, 1.0F);
        // 见类注释：MODELVIEW 是「先缩放后平移」，所以要把目标坐标除以缩放系数。
        int x = (int) (centerX / scale - w / 2.0F);
        int yy = (int) (y / scale);
        if (shadow) {
            fr.drawStringWithShadow(text, x, yy, color);
        } else {
            fr.drawString(text, x, yy, color);
        }
        GL11.glPopMatrix();
    }

    /** 居中绘制一行文字（{@code shadow} 决定是否带阴影）。 */
    public static void drawCentered(FontRenderer fr, String text, int centerX, int y, int color, boolean shadow) {
        int x = centerX - fr.getStringWidth(text) / 2;
        if (shadow) {
            fr.drawStringWithShadow(text, x, y, color);
        } else {
            fr.drawString(text, x, y, color);
        }
    }

    /**
     * 把超出宽度的文本截断并加上省略号。
     *
     * <p>1.7.10 的 {@code trimStringToWidth} <b>不会</b>加省略号，而且它按「逐字累加宽度」
     * 判断，遇到 {@code §} 颜色码时容易算错宽度，所以这里自己实现：
     * 二分找出能放下的最长前缀，再补一个 {@code …}（该字符在 1.7.10 的 unicode 字体里存在，
     * 宽 4px）。</p>
     */    public static String trim(FontRenderer fr, String text, int maxWidth) {
        if (text == null || text.isEmpty() || maxWidth <= 0) {
            return "";
        }
        if (fr.getStringWidth(text) <= maxWidth) {
            return text;
        }
        if (maxWidth < ELLIPSIS_WIDTH) {
            // 连省略号都放不下，只能硬切
            return fr.trimStringToWidth(text, maxWidth);
        }
        int limit = maxWidth - ELLIPSIS_WIDTH;
        int lo = 0;
        int hi = text.length();
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (fr.getStringWidth(text.substring(0, mid)) <= limit) {
                lo = mid;
            } else {
                hi = mid - 1;
            }
        }
        // 别把 § 颜色码切成半个（那样渲染会乱）
        String prefix = text.substring(0, lo);
        if (prefix.endsWith("§")) {
            prefix = prefix.substring(0, prefix.length() - 1);
        }
        return prefix + "…";
    }

    /**
     * 按像素宽度折行。
     *
     * <p>CJK 没有词边界，逐字断行；西文按空格断行（行尾的空格丢掉）。
     * {@code §} 颜色码不会被拆开——它和后面的颜色字母算一个整体。</p>
     *
     * @return 折出来的行；{@code text} 为空时返回空列表
     */
    public static List<String> wrap(FontRenderer fr, String text, int maxWidth) {
        List<String> out = new ArrayList<String>();
        if (text == null || text.isEmpty() || maxWidth <= 0) {
            return out;
        }
        for (String paragraph : text.split("\n")) {
            if (paragraph.isEmpty()) {
                out.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            int i = 0;
            while (i < paragraph.length()) {
                // 颜色码（§ + 字母）必须跟着前面的字，不能被拆到下一行
                if (paragraph.charAt(i) == '§' && i + 1 < paragraph.length()) {
                    line.append(paragraph.charAt(i)).append(paragraph.charAt(i + 1));
                    i += 2;
                    continue;
                }
                // 找一个「词」：连续的西文/数字算一个词，CJK 逐字算
                int wordEnd = i + 1;
                if (!isCJK(paragraph.charAt(i))) {
                    while (wordEnd < paragraph.length() && !isCJK(paragraph.charAt(wordEnd))
                        && paragraph.charAt(wordEnd) != ' ') {
                        wordEnd++;
                    }
                }
                String word = paragraph.substring(i, wordEnd);
                i = wordEnd;
                // 行尾的空格丢掉
                if (i < paragraph.length() && paragraph.charAt(i) == ' ') {
                    i++;
                }
                appendWord(fr, out, line, word, maxWidth);
            }
            if (line.length() > 0) {
                out.add(line.toString());
            }
        }
        return out;
    }

    /**
     * 把一个词接到当前行；放不下就换行，词本身还超宽就硬切。
     */
    private static void appendWord(FontRenderer fr, List<String> out, StringBuilder line, String word, int maxWidth) {
        String remaining = word;
        while (true) {
            String candidate = line.toString() + remaining;
            if (fr.getStringWidth(candidate) <= maxWidth) {
                line.append(remaining);
                return;
            }
            if (line.length() > 0) {
                // 当前行放不下这个词 —— 收行，重新开始
                out.add(line.toString());
                line.setLength(0);
                continue;
            }
            // 空行也放不下这个词：硬切，找到能放下的最长前缀
            int cut = 0;
            while (cut < remaining.length()
                && fr.getStringWidth(remaining.substring(0, cut + 1)) <= maxWidth) {
                cut++;
            }
            if (cut == 0) {
                // 一个字符都放不下（maxWidth 极小），只能原样放上去
                line.append(remaining);
                return;
            }
            out.add(remaining.substring(0, cut));
            remaining = remaining.substring(cut);
        }
    }

    /** 是否是 CJK 字符（这类文字没有词边界，只能逐字断行）。 */
    private static boolean isCJK(char c) {
        return c >= 0x2E80;
    }
}
