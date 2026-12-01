package com.hbm.hashup.ror;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RoR 报文封套：{@code [时间][目标机器][上一条指令]:"内容"}。
 *
 * <p>
 * 例：{@code [128400][冷凝泵@12,64,-3][setrods!40]:"setrods!55"}，其中
 * </p>
 * <ul>
 *   <li>{@code 时间}：发送方的 {@code world.getTotalWorldTime()}，用来排序/去重；</li>
 *   <li>{@code 目标机器}：{@code *}（广播）或 {@code x,y,z} 或 {@code 名称@x,y,z}；</li>
 *   <li>{@code 上一条指令}：同一目标上一次发过的原始指令（没有则 {@code -}），用来做上下文关联；</li>
 *   <li>{@code 内容}：真正的 RoR 载荷，如 {@code setrods!40}、{@code VAL:columnheat}。</li>
 * </ul>
 *
 * <p>
 * 内容里的 {@code "} 和 {@code \} 会转义，解析时还原，所以载荷本身可以包含引号。
 * 解析是宽松的：三段方括号里的内容都可以为空，冒号两边的空格也允许。
 * </p>
 */
public final class RorEnvelope {

    /** 目标机器的通配符：所有设备都算命中。 */
    public static final String WILDCARD = "*";

    private static final Pattern PATTERN = Pattern.compile(
        "^\\[([^\\]]*)\\]\\s*\\[([^\\]]*)\\]\\s*\\[([^\\]]*)\\]\\s*:\\s*\"(.*)\"$",
        Pattern.DOTALL);
    private static final Pattern COORDS = Pattern.compile("^-?\\d+\\s*,\\s*-?\\d+\\s*,\\s*-?\\d+$");

    public final long time;
    public final String target;
    public final String prev;
    public final String content;

    private RorEnvelope(long time, String target, String prev, String content) {
        this.time = time;
        this.target = target == null ? WILDCARD : target;
        this.prev = prev == null || prev.isEmpty() ? "-" : prev;
        this.content = content == null ? "" : content;
    }

    /** 组装一条报文。 */
    public static String format(long time, String target, String prev, String content) {
        String t = target == null || target.trim().isEmpty() ? WILDCARD : target.trim();
        String p = prev == null || prev.trim().isEmpty() ? "-" : prev.trim();
        return "[" + time + "][" + escapeField(t) + "][" + escapeField(p) + "]:\"" + escapeContent(content) + "\"";
    }

    /** 组装 {@code 名称@x,y,z} 形式的目标；没有名称时退化成纯坐标。 */
    public static String target(String label, int x, int y, int z) {
        String coords = x + "," + y + "," + z;
        return label == null || label.trim().isEmpty() ? coords : escapeField(label.trim()) + "@" + coords;
    }

    /** 解析失败返回 {@code null}（说明这是一条普通的裸报文，不是封套）。 */
    public static RorEnvelope tryParse(String raw) {
        if (raw == null || raw.length() < 8) {
            return null;
        }
        Matcher m = PATTERN.matcher(raw.trim());
        if (!m.matches()) {
            return null;
        }
        long time;
        try {
            String timeField = m.group(1).trim();
            time = timeField.isEmpty() ? -1L : Long.parseLong(timeField);
        } catch (NumberFormatException e) {
            time = -1L;
        }
        return new RorEnvelope(time, unescape(m.group(2)), unescape(m.group(3)), unescape(m.group(4)));
    }

    /** 目标是否是通配。 */
    public boolean isWildcard() {
        return WILDCARD.equals(target) || target.endsWith("@" + WILDCARD);
    }

    /** 目标坐标部分解析成 {@code [x,y,z]}，没有坐标则返回 {@code null}。 */
    public int[] coords() {
        String part = target;
        int at = part.lastIndexOf('@');
        if (at >= 0) {
            part = part.substring(at + 1);
        }
        part = part.trim();
        if (!COORDS.matcher(part).matches()) {
            return null;
        }
        String[] split = part.split(",");
        try {
            return new int[] { Integer.parseInt(split[0].trim()), Integer.parseInt(split[1].trim()),
                Integer.parseInt(split[2].trim()) };
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 这条报文是不是发给 {@code x,y,z} 这个方块的（通配永远算命中）。 */
    public boolean matches(int x, int y, int z) {
        if (isWildcard()) {
            return true;
        }
        int[] c = coords();
        return c != null && c[0] == x && c[1] == y && c[2] == z;
    }

    /** 规范化的显示文本（时间字段缺失时用 {@code -}）。 */
    public String display() {
        return "[" + (time < 0L ? "-" : Long.toString(time)) + "][" + target + "][" + prev + "]:\"" + content + "\"";
    }

    private static String escapeContent(String content) {
        if (content == null) {
            return "";
        }
        return content.replace("\\", "\\\\")
            .replace("\"", "\\\"");
    }

    private static String escapeField(String field) {
        return field.replace("]", " ");
    }

    private static String unescape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(i + 1);
                if (next == '"' || next == '\\') {
                    out.append(next);
                    i++;
                    continue;
                }
            }
            out.append(c);
        }
        return out.toString();
    }
}
