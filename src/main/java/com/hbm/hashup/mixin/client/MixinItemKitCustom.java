package com.hbm.hashup.mixin.client;

import java.util.List;

import com.hbm.hashup.HashUP;
import com.hbm.items.special.ItemKitCustom;
import com.kdsys.reactionindustry.config.RIOptions;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 让「自定义工具包」（{@code hbm:item.kit_custom}）在恢复隐藏内容时能显示出来。
 *
 * <p>
 * 原版 {@code ItemKitCustom.getSubItems} 是空实现——它必须靠 NBT 指定颜色和内容，
 * 所以创造模式里永远拿不到一个可显示的 stack。这也是「显示隐藏内容」开启后
 * 少数几个仍然看不到的条目之一。
 * </p>
 *
 * <p>
 * 开关开启时补一个默认（空）工具包 stack；关闭时保持原行为。属于客户端渲染/物品栏逻辑，
 * 目标类是 HBM 自有类，故 {@code remap = false}。
 * </p>
 */
@Mixin(value = ItemKitCustom.class, remap = false)
public class MixinItemKitCustom {

    @Inject(method = "getSubItems", at = @At("HEAD"), cancellable = true)
    private void hashup$addDefaultKit(Item item, CreativeTabs tab, List list, CallbackInfo ci) {
        if (!RIOptions.showHiddenContent()) {
            return;
        }
        // 这个 list 是所有物品共用的，不能判断 isEmpty；只检查本物品是否已经有 stack
        for (Object obj : list) {
            if (obj instanceof ItemStack && ((ItemStack) obj).getItem() == item) {
                return;
            }
        }
        try {
            list.add(new ItemStack(item));
        } catch (Throwable t) {
            HashUP.LOG.warn("[hidden] failed to add default kit_custom stack", t);
        }
        ci.cancel();
    }
}
