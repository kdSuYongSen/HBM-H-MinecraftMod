package com.hbm.hashup.stack;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.config.Configuration;

/**
 * 「物品无限堆叠」的配置。
 *
 * <p>
 * 1.7.10 原版把堆叠数量塞在一个字节里：
 * </p>
 * <ul>
 *   <li>{@code ItemStack.writeToNBT} → {@code setByte("Count", (byte) stackSize)}；</li>
 *   <li>{@code PacketBuffer.writeItemStackToBuffer} → {@code writeByte(stack.stackSize)}。</li>
 * </ul>
 *
 * <p>
 * 所以超过 127 的堆叠在存档与物品同步时都会溢出（300 变成 44）。
 * 本 mod 同时扩展了这两处（见 {@code MixinItemStackNbt} 与 {@code MixinPacketBufferItems}），
 * 因此上限可以一路开到 {@link #HARD_MAX}。
 * </p>
 */
public final class StackOptions {

    /** 原版单字节能表示的最大正数，超过就溢出。 */
    public static final int VANILLA_MAX = 127;

    /**
     * 本 mod 允许的最大单堆数量。
     *
     * <p>网络层用「1 位标记 + 7 位高位 + 16 位低位」编码，理论上能到 8388607，
     * 这里保守取 32767，一是够用，二是和很多模组习惯的 short 上限对齐。</p>
     */
    public static final int HARD_MAX = 32767;

    /** 功能总开关。 */
    private static boolean enabled = true;

    /** 单堆上限。 */
    private static int limit = 512;

    /** 不参与放大的物品（注册名，如 {@code minecraft:diamond_sword}）。 */
    private static Set<String> exempt = Collections.emptySet();

    /** 配置是否已经读进来（用于判断能不能打日志）。 */
    private static boolean configured = false;

    private StackOptions() {}

    public static void synchronize(Configuration configuration) {
        enabled = configuration.getBoolean(
            "infiniteStackEnabled",
            Configuration.CATEGORY_GENERAL,
            enabled,
            "Allow items to stack beyond the vanilla 64 limit. When disabled, stacking behaves exactly like vanilla.");

        int raw = configuration.getInt(
            "infiniteStackLimit",
            Configuration.CATEGORY_GENERAL,
            limit,
            1,
            HARD_MAX,
            "Maximum stack size per slot. Range 1-" + HARD_MAX + ". Values above "
                + VANILLA_MAX + " require the extended NBT/network count encoding shipped with this mod.");

        limit = Math.max(1, Math.min(HARD_MAX, raw));

        String rawExempt = configuration.getString(
            "infiniteStackExempt",
            Configuration.CATEGORY_GENERAL,
            "",
            "Comma separated registry names that keep their original stack limit, e.g. \"minecraft:diamond_sword\".");

        exempt = parseExempt(rawExempt);
        configured = true;
    }

    /** 配置是否已经读取完成。 */
    public static boolean isConfigured() {
        return configured;
    }

    private static Set<String> parseExempt(String raw) {
        Set<String> result = new HashSet<String>();
        if (raw == null) {
            return result;
        }
        for (String part : raw.split(",")) {
            String name = part.trim().toLowerCase(Locale.ROOT);
            if (!name.isEmpty()) {
                result.add(name);
            }
        }
        return result.isEmpty() ? Collections.<String>emptySet() : Collections.unmodifiableSet(result);
    }

    public static boolean enabled() {
        return enabled;
    }

    public static int limit() {
        return limit;
    }

    /** 该物品是否被排除在放大之外。 */
    public static boolean isExempt(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        return isExempt(stack.getItem());
    }

    public static boolean isExempt(Item item) {
        if (exempt.isEmpty()) {
            return false;
        }
        String name = Item.itemRegistry.getNameForObject(item);
        if (name == null) {
            return false;
        }
        return exempt.contains(name.toLowerCase(Locale.ROOT));
    }
}
