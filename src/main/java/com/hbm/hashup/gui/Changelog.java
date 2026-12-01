package com.hbm.hashup.gui;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import com.hbm.hashup.HashUP;

/**
 * 更新说明的文本源。
 *
 * <p>内容放在 {@code assets/hbmhashup/changelog/<语言>.txt}，按当前游戏语言取，
 * 取不到回退 {@code en_US}。格式极简，方便策划直接改文本：</p>
 *
 * <pre>
 *   # 一行以 # 开头   → 小节标题（亮色）
 *   - 一行以 - 开头   → 条目（前面画圆点）
 *   其它非空行        → 普通正文
 *   空行              → 段间距
 * </pre>
 *
 * <p>读一次就缓存：这个界面只在主菜单弹一次，没必要每次重建都读盘。</p>
 */
public final class Changelog {

    public enum Kind {
        HEADER,
        BULLET,
        TEXT
    }

    public static final class Line {

        public final Kind kind;
        public final String text;

        Line(Kind kind, String text) {
            this.kind = kind;
            this.text = text;
        }
    }

    private static List<Line> cache;

    private Changelog() {}

    public static void invalidate() {
        cache = null;
    }

    public static List<Line> lines() {
        if (cache != null) return cache;

        List<Line> result = new ArrayList<Line>();
        String lang = "en_US";
        try {
            lang = Minecraft.getMinecraft()
                .getLanguageManager()
                .getCurrentLanguage()
                .getLanguageCode();
        } catch (Throwable ignored) {
            // 语言管理器还没就绪时就用英文
        }

        String text = read(lang);
        if (text == null && !"en_US".equals(lang)) {
            text = read("en_US");
        }
        if (text != null) {
            for (String raw : text.split("\r?\n")) {
                String line = raw.trim();
                if (line.isEmpty()) {
                    result.add(new Line(Kind.TEXT, ""));
                } else if (line.startsWith("#")) {
                    result.add(new Line(Kind.HEADER, line.substring(1).trim()));
                } else if (line.startsWith("-")) {
                    result.add(new Line(Kind.BULLET, line.substring(1).trim()));
                } else {
                    result.add(new Line(Kind.TEXT, line));
                }
            }
        }

        cache = result;
        return result;
    }

    private static String read(String lang) {
        ResourceLocation location = new ResourceLocation("hbmhashup", "changelog/" + lang + ".txt");
        try {
            InputStream in = Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(location)
                .getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line)
                    .append('\n');
            }
            reader.close();
            return sb.toString();
        } catch (Exception e) {
            HashUP.LOG.debug("[notice] 读取 {} 失败: {}", location, e.toString());
            return null;
        }
    }
}
