package com.hbm.hashup.mixin.client;

import java.util.List;

import com.hbm.items.machine.ItemPACoil;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

/**
 * 中文化大型线圈的物品提示（截图：大型金线圈的 6 行英文说明）。
 *
 * <p>HBM 把这些提示硬编码在 {@code addInformation} 里，不走 .lang 系统，
 * 因此语言补丁无法覆盖。这里在原方法末尾移除它刚加入的 6 行英文，再按同格式写回中文。</p>
 *
 * <p>枚举值由 damage 直接索引（{@code EnumCoilType.values()}），不 shadow 父类字段
 * {@code theEnum}，避免跨类字段匹配失败。</p>
 *
 * <p>目标为 HBM 自有类、自有方法，{@code remap=false}。</p>
 */
@Mixin(value = ItemPACoil.class, remap = false)
public abstract class MixinItemPACoilTooltip {

    @Inject(method = "addInformation", at = @At("TAIL"), remap = false)
    private void hbmhashup$localizeTooltip(ItemStack stack, EntityPlayer player, List list, boolean bool, CallbackInfo ci) {
        // 原方法恰好加入 6 行英文；只在确实存在时替换，避免误删其他 mod 附加的行。
        if (list.size() < 6) return;

        ItemPACoil.EnumCoilType[] values = ItemPACoil.EnumCoilType.values();
        int meta = stack.getItemDamage();
        ItemPACoil.EnumCoilType type = values[meta >= 0 && meta < values.length ? meta : 0];

        list.clear();

        list.add(EnumChatFormatting.BLUE + "四极磁铁工作范围: " + EnumChatFormatting.RESET + String.format("%,d", type.quadMin) + " - " + String.format("%,d", type.quadMax));
        list.add(EnumChatFormatting.BLUE + "偶极磁铁工作范围: " + EnumChatFormatting.RESET + String.format("%,d", type.diMin) + " - " + String.format("%,d", type.diMax));
        list.add(EnumChatFormatting.BLUE + "偶极磁铁最小边长: " + EnumChatFormatting.RESET + type.diDistMin);
        list.add(EnumChatFormatting.RED + "未达到下限会导致能耗增加!");
        list.add(EnumChatFormatting.RED + "超过上限会导致粒子撞毁!");
        list.add(EnumChatFormatting.RED + "两项惩罚同时生效时粒子会在偶极磁铁中撞毁!");
    }
}
