package com.hbm.hashup.mixin.stack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.hashup.stack.StackOptions;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * 放开物品的堆叠上限。
 *
 * <p>
 * 原版每个 {@link Item} 自带一个 {@code maxStackSize}（默认 64）。
 * Forge 把它包装成两个方法：
 * </p>
 * <pre>
 * public int getItemStackLimit()                 // 读 maxStackSize 字段
 * public int getItemStackLimit(ItemStack stack)  // 默认转调上面那个
 * </pre>
 *
 * <p>
 * {@code ItemStack.getMaxStackSize()} 最终走的是带栈参数的那个版本，
 * 所以只改无参版本就够：带栈版本会转调它。
 * </p>
 *
 * <p>
 * 选无参版本有两个好处：
 * </p>
 * <ul>
 *   <li>少数模组（例如 HBM 的 {@code ItemGrenadeUniversal}，它按手雷弹壳种类
 *       给不同的上限）重写的是<b>带栈参数</b>的版本，重写它才不会被本注入影响，
 *       那些物品的特殊规则得以保留；</li>
 *   <li>签名 {@code ()I} 里不含任何会被混淆的类型名，配合 {@code remap = false}
 *       在正式包（混淆后的 Minecraft）里也能精确定位到这个方法。
 *       如果写成带 {@code ItemStack} 参数的签名，混淆后类型名会变，定位就会失败。</li>
 * </ul>
 */
@Mixin(Item.class)
public class MixinItemStackLimit {

    /** 只在第一次真正生效时打一行日志，方便确认注入确实在工作。 */
    private static boolean logged = false;

    @Inject(method = "getItemStackLimit()I", at = @At("HEAD"), cancellable = true, remap = false)
    private void hbmhashup$raiseStackLimit(CallbackInfoReturnable<Integer> cir) {
        if (!StackOptions.enabled()) {
            return;
        }
        Item self = (Item) (Object) this;
        if (StackOptions.isExempt(self)) {
            return;
        }
        cir.setReturnValue(StackOptions.limit());

        if (!logged && StackOptions.isConfigured()) {
            logged = true;
            // 用独立的 logger，不碰 HashUP：那会让 mod 类在引导阶段就被加载
            org.apache.logging.log4j.LogManager
                .getLogger("hbmhashup")
                .info("[stack] item stack limit raised to {} (vanilla 64)", StackOptions.limit());
        }
    }
}
