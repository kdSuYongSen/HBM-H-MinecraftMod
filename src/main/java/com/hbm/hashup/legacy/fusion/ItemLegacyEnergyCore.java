package com.hbm.hashup.legacy.fusion;

import java.util.List;

import api.hbm.energymk2.IBatteryItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/**
 * 旧版「能量核心」({@code energy_core})：100,000 HE 的电池，同时可当聚变堆的点火核心。
 *
 * <p>
 * 旧版是 {@code new ItemBattery(100000, 0, 10)}，实现 {@code IBatteryItem}；
 * 这里按同样的思路重写：容量 100,000，可被电池充电器充电、也能给用电器放电。
 * 聚变堆点火时它和 {@code fusion_core} 等价（4 个 + 保险丝 + 氘氚）。
 * </p>
 */
public class ItemLegacyEnergyCore extends Item implements IBatteryItem {

    public static final long CAPACITY = 100_000L;
    public static final long CHARGE_RATE = 10_000L;
    public static final long DISCHARGE_RATE = 100L;

    public ItemLegacyEnergyCore() {
        this.setMaxStackSize(1);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(
            EnumChatFormatting.YELLOW + String.format(
                "%,d / %,d HE",
                this.getCharge(stack),
                this.getMaxCharge(stack)));
        String desc = StatCollector.translateToLocal(this.getUnlocalizedName() + ".desc");
        if (desc != null && !desc.isEmpty() && !desc.equals(this.getUnlocalizedName() + ".desc")) {
            for (String line : desc.split("\\$")) {
                list.add(line);
            }
        }
    }

    // ------------------------------------------------------------------ IBatteryItem

    @Override
    public void chargeBattery(ItemStack stack, long amount) {
        if (stack != null && stack.getItem() instanceof IBatteryItem) {
            this.setCharge(stack, Math.min(this.getMaxCharge(stack), this.getCharge(stack) + amount));
        }
    }

    @Override
    public void setCharge(ItemStack stack, long amount) {
        if (stack.stackTagCompound == null) {
            stack.stackTagCompound = new NBTTagCompound();
        }
        stack.stackTagCompound.setLong("charge", Math.max(0L, Math.min(this.getMaxCharge(stack), amount)));
    }

    @Override
    public void dischargeBattery(ItemStack stack, long amount) {
        if (stack != null && stack.getItem() instanceof IBatteryItem) {
            this.setCharge(stack, Math.max(0L, this.getCharge(stack) - amount));
        }
    }

    @Override
    public long getCharge(ItemStack stack) {
        return stack.stackTagCompound == null ? 0L : stack.stackTagCompound.getLong("charge");
    }

    @Override
    public long getMaxCharge(ItemStack stack) {
        return CAPACITY;
    }

    @Override
    public long getChargeRate(ItemStack stack) {
        return CHARGE_RATE;
    }

    @Override
    public long getDischargeRate(ItemStack stack) {
        return DISCHARGE_RATE;
    }
}
