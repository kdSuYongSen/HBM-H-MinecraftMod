package com.hbm.hashup.mixin.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.hashup.HashUP;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/**
 * NEI 的「越界槽位」兜底。
 *
 * <p>
 * 现象：点 NEI 物品面板/取物品时，服务端抛
 * {@code IndexOutOfBoundsException: Index: 50, Size: 45}，整台服务器直接崩掉
 * （单人游戏表现为「游戏崩溃」）。原因是 NEI 的客户端发来的槽位号基于它自己记的容器布局，
 * 而服务端当前 {@code openContainer} 的槽位数可能更少（典型：创造物品栏 45 格、
 * 我们自己的 GUI 只有 41 格），{@code Container#getSlot(i)} 就直接越界了。
 * </p>
 *
 * <p>
 * 这里在 NEI 往容器写槽位之前范围校验一下：越界就丢弃并记一条 warn，不再让一个
 * 第三方模组的失步包把整个存档进程打掉。写入合法的槽位不受影响。
 * </p>
 *
 * <p>
 * 目标类用 {@link Pseudo} + {@code targets} 指定：没装 NEI 时本 Mixin 自动跳过，
 * 所以它放在 {@code required:false} 的 NEI 专用配置文件里也不会影响启动。
 * </p>
 */
@Pseudo
@Mixin(targets = "codechicken.nei.NEIServerUtils", remap = false)
public abstract class MixinNEIServerUtils {

    // 只按方法名匹配（NEI 的方法名不会被混淆，描述符里的 MC 类型在运行期会变），
    // require = 0：万一将来 NEI 改了实现，也只是不生效并留一条日志，绝不因为兜底补丁本身起不来。
    @Inject(method = "setSlotContents", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void hashup$guardContainerSlot(EntityPlayer player, int slot, ItemStack stack, boolean container,
        CallbackInfo ci) {
        if (!container || player == null || player.openContainer == null) {
            return;
        }
        int size = player.openContainer.inventorySlots.size();
        if (slot < 0 || slot >= size) {
            HashUP.LOG.warn(
                "[nei] 丢弃越界的槽位写入：slot={} size={} item={}（NEI 与容器布局失步，已拦截）",
                slot,
                size,
                stack);
            ci.cancel();
        }
    }
}
