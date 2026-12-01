package com.hbm.hashup.mixin.stack;

import java.io.IOException;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.hashup.stack.StackOptions;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;

/**
 * 让物品在网络同步时也能携带超过 127 的数量。
 *
 * <p>
 * 1.7.10 的 {@code PacketBuffer.writeItemStackToBuffer} 把 count 写成一个字节：
 * </p>
 * <pre>
 * short itemId; byte count; short damage; nbt
 * </pre>
 *
 * <p>
 * 数量超过 127 时字节会截断，玩家从箱子里拿东西、捡起掉落物、机器同步槽位都会少物品。
 * 这里给「大于 127」的情况加一个扩展格式：
 * </p>
 * <pre>
 * short itemId; byte(0x80 | 高 7 位); short(低 16 位); short damage; nbt
 * </pre>
 *
 * <p>
 * count 字节的最高位是扩展标记。数量 ≤ 127 时写入的字节和原版一模一样，
 * 所以没装本 mod 的客户端/服务端照样能读；只有大堆叠才会走扩展分支，
 * 而那种堆叠本来就只有装了本 mod 的一方才可能产生，两端都装即可。
 * </p>
 */
@Mixin(PacketBuffer.class)
public class MixinPacketBufferItems {

    /** count 字节的最高位：1 表示后面跟着一个 16 位的低位。 */
    private static final int EXTENDED_FLAG = 0x80;

    @Inject(method = "writeItemStackToBuffer", at = @At("HEAD"), cancellable = true)
    private void hbmhashup$writeExtendedCount(ItemStack stack, CallbackInfo ci) throws IOException {
        if (!StackOptions.enabled() || stack == null || stack.stackSize <= StackOptions.VANILLA_MAX) {
            // 原版格式能装下，交给原版方法
            return;
        }

        PacketBuffer self = (PacketBuffer) (Object) this;
        int count = stack.stackSize;
        self.writeShort(Item.getIdFromItem(stack.getItem()));
        self.writeByte(EXTENDED_FLAG | ((count >> 16) & 0x7F));
        self.writeShort(count & 0xFFFF);
        self.writeShort(stack.getItemDamage());

        NBTTagCompound nbt = null;
        if (stack.getItem().isDamageable() || stack.getItem().getShareTag()) {
            nbt = stack.stackTagCompound;
        }
        self.writeNBTTagCompoundToBuffer(nbt);

        ci.cancel();
    }

    @Inject(method = "readItemStackFromBuffer", at = @At("HEAD"), cancellable = true)
    private void hbmhashup$readExtendedCount(CallbackInfoReturnable<ItemStack> cir) throws IOException {
        if (!StackOptions.enabled()) {
            return;
        }

        PacketBuffer self = (PacketBuffer) (Object) this;
        short id = self.readShort();
        if (id < 0) {
            cir.setReturnValue(null);
            return;
        }

        byte raw = self.readByte();
        int count = raw;
        if ((raw & EXTENDED_FLAG) != 0) {
            int low = self.readShort() & 0xFFFF;
            count = ((raw & 0x7F) << 16) | low;
        }
        short damage = self.readShort();

        ItemStack stack = new ItemStack(Item.getItemById(id), count, damage);
        stack.stackTagCompound = self.readNBTTagCompoundFromBuffer();

        cir.setReturnValue(stack);
    }
}
