package com.hbm.hashup.legacy;

import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.items.ModItems;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * 历史机器的通用 TileEntity。
 *
 * <p>数值与行为按 1.0.27_X2936 的原实现迁移，具体见 {@link LegacyMachineDef}：</p>
 * <ul>
 * <li>{@code PROCESSOR}：耗电推进进度，完成后写入输出槽。加工模式见 {@link LegacyRecipeMode}；</li>
 * <li>{@code GENERATOR}：烧燃料发电。煤发电机额外需要水（原实现：燃烧时间 /2、25 HE/t、
 * 每 tick 消耗 1 mB 水）；涡轮风扇支持加力升级（×2 / ×3）；</li>
 * <li>{@code SOLAR}：ZPE 发电机，按上方 SPP 顶块数量发电（每块 15 HE/t）；</li>
 * <li>{@code STORAGE}：只有容器功能。</li>
 * </ul>
 *
 * <p>电力走 HBM 的 MK2 电网（{@code TilePort} + {@code IEnergyReceiverMK2}），
 * 与 HBM 自己的机器共用线缆。</p>
 */
public class TileEntityLegacyMachine extends TileEntityMachineBase
    implements IEnergyReceiverMK2, IRORValueProvider, IRORInteractive {

    /** 煤发电机水箱容量（原实现 5000 mB）。 */
    public static final int WATER_CAPACITY = 5000;
    /** 核能熔炉每 tick 消耗的「热量」单位。 */
    private static final int ROD_POWER_PER_BURN = 32;

    private LegacyMachineDef def;
    private long power;
    private int progress;
    private int burnTime;
    private int burnMax;
    private boolean active;
    /** 煤发电机的水量（mB）。 */
    private int water;
    /** 核能熔炉剩余热量。 */
    private int rodPower;

    /** 反应堆堆芯热量（0–1000）。 */
    private int heat;
    /** 是否允许融毁。 */
    private boolean meltdownEnabled = true;
    /** 融毁阈值（0–1000）。 */
    private int meltdownThreshold = 900;
    /** 热传导（0–100%），越高散热越快。 */
    private int heatConduction = 50;
    /** 燃料消耗速率（0–200%）。 */
    private int fuelRate = 100;
    /** 已融毁标记，避免重复爆炸。 */
    private boolean meltedDown;
    /** 结构件转发指令时缓存附近的核心（避免每次查询都扫方块）。 */
    private TileEntityLegacyMachine cachedCore;
    private long cachedCoreTime = -1000L;
    private ItemStack pending;
    private InventoryCrafting craftMatrix;
    private TilePort.PortDef[] cachedPorts;

    public TileEntityLegacyMachine() {
        this(LegacyMachineRegistry.byId("assembler"));
    }

    public TileEntityLegacyMachine(LegacyMachineDef def) {
        // 所有历史机器共用一个 TE 类，槽位数固定（9 输入 + 输出 + 电池），
        // 这样区块重新加载时用无参构造也能还原出正确的槽位结构。
        super(11);
        this.def = def;
    }

    public LegacyMachineDef getDef() {
        return def;
    }

    public int getInputSlots() {
        return def.inputSlots;
    }

    public int getOutputSlot() {
        return def.inputSlots;
    }

    public int getBatterySlot() {
        return def.inputSlots + 1;
    }

    public int getProgress() {
        return progress;
    }

    public int getProcessTicks() {
        return Math.max(1, def.processTicks);
    }

    public boolean isActive() {
        return active;
    }

    public int getBurnTime() {
        return burnTime;
    }

    public int getBurnMax() {
        return burnMax;
    }

    public int getWater() {
        return water;
    }

    public int getHeat() {
        return rodPower;
    }

    /** 所有旧版反应堆：旧反应堆 / 小型反应堆 / 增殖堆 / 各反应堆核心。 */
    public boolean isReactor() {
        String id = def.id;
        return id.equals("generator")
            || id.equals("reactor_small")
            || id.equals("breeder_reactor")
            || id.equals("reactor_core")
            || id.equals("watz_core")
            || id.equals("fwatz_core");
    }

    /** 反应堆结构件（舱门/端口）：本身不发电，只把指令转发给附近的核心。 */
    public boolean isReactorPart() {
        return def.kind == LegacyMachineKind.REACTOR_PART;
    }

    /** 在半径 4 内找一台反应堆核心，结果缓存 100 tick。 */
    private TileEntityLegacyMachine findCore() {
        long now = worldObj == null ? 0L : worldObj.getTotalWorldTime();
        if (cachedCore != null && !cachedCore.isInvalid() && now - cachedCoreTime < 100L) {
            return cachedCore;
        }
        cachedCore = null;
        cachedCoreTime = now;
        if (worldObj == null) {
            return null;
        }
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    TileEntity te = worldObj.getTileEntity(xCoord + dx, yCoord + dy, zCoord + dz);
                    if (te instanceof TileEntityLegacyMachine) {
                        TileEntityLegacyMachine machine = (TileEntityLegacyMachine) te;
                        if (machine.isReactor()) {
                            cachedCore = machine;
                            return machine;
                        }
                    }
                }
            }
        }
        return null;
    }

    public int getCoreHeat() {
        return heat;
    }

    public int getMeltdownThreshold() {
        return meltdownThreshold;
    }

    public int getHeatConduction() {
        return heatConduction;
    }

    public int getFuelRate() {
        return fuelRate;
    }

    public boolean isMeltdownEnabled() {
        return meltdownEnabled;
    }

    @Override
    public String getName() {
        return StatCollector.translateToLocal("tile.hbmhashup.legacy_" + def.id + ".name");
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (slot == getBatterySlot()) {
            return isBattery(stack);
        }
        if (slot == getOutputSlot()) {
            return false;
        }
        if (slot >= def.inputSlots) {
            return false;
        }
        if (def.waterSlot >= 0 && slot == def.waterSlot) {
            return stack != null && (stack.getItem() == Items.water_bucket || stack.getItem() == ModItems.inf_water);
        }
        if (def.upgradeSlot >= 0 && slot == def.upgradeSlot) {
            return stack != null && (stack.getItem() == ModItems.upgrade_afterburn_1
                || stack.getItem() == ModItems.upgrade_afterburn_2);
        }
        return stack != null;
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return slot == getOutputSlot() || slot == getBatterySlot();
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        int[] slots = new int[def.inputSlots + 2];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = i;
        }
        return slots;
    }

    @Override
    public void updateEntity() {
        if (worldObj == null || worldObj.isRemote || def == null) {
            return;
        }
        if (def.kind == LegacyMachineKind.STRUCTURE || def.kind == LegacyMachineKind.REACTOR_PART) {
            return;
        }

        if (def.kind != LegacyMachineKind.STORAGE) {
            setupPowerPorts(getPorts());
            updateAllPorts();
            receivePower();
        }

        switch (def.kind) {
            case PROCESSOR:
                updateProcessor();
                break;
            case GENERATOR:
                updateGenerator();
                break;
            case SOLAR:
                updateSolar();
                break;
            default:
                break;
        }

        if (worldObj.getTotalWorldTime() % 10L == 0L) {
            networkPackNT(32);
        }
    }

    // ===== 加工 =====

    private void updateProcessor() {
        if (def.mode == LegacyRecipeMode.NONE) {
            return;
        }

        if (def.mode == LegacyRecipeMode.FUEL_SMELT) {
            updateFuelSmelt();
            return;
        }

        if (def.mode == LegacyRecipeMode.TRANSMUTE) {
            updateTransmutator();
            return;
        }

        if (pending == null) {
            pending = findRecipe();
            if (pending == null) {
                progress = 0;
                active = false;
                return;
            }
        }

        if (power < def.consumption) {
            active = false;
            return;
        }

        power -= def.consumption;
        active = true;
        progress++;

        if (progress >= Math.max(1, def.processTicks)) {
            progress = 0;
            produce();
            pending = null;
        }
    }

    /** 超镄转化装置：原实现要求接近满电（4,990,000 / 5,000,000），60 tick 后耗尽全部电量。 */
    private void updateTransmutator() {
        if (!canTransmute()) {
            progress = 0;
            active = false;
            return;
        }
        if (power < def.capacity - 10000L) {
            active = false;
            return;
        }

        active = true;
        progress++;
        if (progress >= 60) {
            progress = 0;
            power = 0L;
            slots[0].stackSize--;
            if (slots[0].stackSize <= 0) {
                slots[0] = null;
            }
            ItemStack out = slots[getOutputSlot()];
            if (out == null) {
                slots[getOutputSlot()] = new ItemStack(ModItems.ingot_schrabidium);
            } else {
                out.stackSize++;
            }
            markDirty();
        }
    }

    private boolean canTransmute() {
        ItemStack in = slots[0];
        if (in == null || ModItems.ingot_uranium == null || ModItems.ingot_schrabidium == null) {
            return false;
        }
        if (in.getItem() != ModItems.ingot_uranium) {
            return false;
        }
        ItemStack out = slots[getOutputSlot()];
        return out == null || out.getItem() == ModItems.ingot_schrabidium && out.stackSize < out.getMaxStackSize();
    }

    /** 核能熔炉：燃料槽 0、待烧槽 1、输出槽 2，原实现 30 tick 一个物品，不耗电。 */
    private void updateFuelSmelt() {
        if (rodPower <= 0) {
            ItemStack fuel = slots[0];
            if (fuel != null) {
                int burn = TileEntityFurnace.getItemBurnTime(fuel);
                if (burn > 0) {
                    rodPower = Math.max(1, burn / ROD_POWER_PER_BURN);
                    if (fuel.getItem()
                        .hasContainerItem(fuel)) {
                        slots[0] = fuel.getItem()
                            .getContainerItem(fuel);
                    } else if (--fuel.stackSize <= 0) {
                        slots[0] = null;
                    }
                    markDirty();
                }
            }
        }

        ItemStack in = slots[1];
        ItemStack out = in == null ? null : FurnaceRecipes.smelting()
            .getSmeltingResult(in);
        if (rodPower <= 0 || out == null || !canFit(out)) {
            progress = 0;
            active = false;
            return;
        }

        rodPower--;
        active = true;
        progress++;
        if (progress >= 30) {
            progress = 0;
            ItemStack target = slots[getOutputSlot()];
            if (target == null) {
                slots[getOutputSlot()] = out.copy();
            } else {
                target.stackSize += out.stackSize;
            }
            if (--in.stackSize <= 0) {
                slots[1] = null;
            }
            markDirty();
        }
    }

    private ItemStack findRecipe() {
        switch (def.mode) {
            case SMELT: {
                ItemStack in = slots[0];
                if (in == null) {
                    return null;
                }
                ItemStack out = FurnaceRecipes.smelting()
                    .getSmeltingResult(in);
                return canFit(out) ? out.copy() : null;
            }
            case CENTRIFUGE: {
                ItemStack in = slots[0];
                if (in == null) {
                    return null;
                }
                ItemStack[] outputs = CentrifugeRecipes.getOutput(in);
                if (outputs == null || outputs.length == 0 || outputs[0] == null) {
                    return null;
                }
                return canFit(outputs[0]) ? outputs[0].copy() : null;
            }
            case CRAFT: {
                InventoryCrafting matrix = craftMatrix();
                for (int i = 0; i < 9; i++) {
                    matrix.setInventorySlotContents(i, slots[i]);
                }
                ItemStack out = CraftingManager.getInstance()
                    .findMatchingRecipe(matrix, worldObj);
                return canFit(out) ? out.copy() : null;
            }
            default:
                return null;
        }
    }

    private boolean canFit(ItemStack out) {
        if (out == null || out.stackSize <= 0) {
            return false;
        }
        ItemStack target = slots[getOutputSlot()];
        if (target == null) {
            return out.stackSize <= getInventoryStackLimit();
        }
        if (!target.isItemEqual(out) || !ItemStack.areItemStackTagsEqual(target, out)) {
            return false;
        }
        return target.stackSize + out.stackSize <= Math.min(getInventoryStackLimit(), target.getMaxStackSize());
    }

    private void produce() {
        if (pending == null) {
            return;
        }
        ItemStack target = slots[getOutputSlot()];
        if (target == null) {
            slots[getOutputSlot()] = pending.copy();
        } else {
            target.stackSize += pending.stackSize;
        }

        if (def.mode == LegacyRecipeMode.CRAFT) {
            for (int i = 0; i < 9; i++) {
                if (slots[i] != null && --slots[i].stackSize <= 0) {
                    slots[i] = null;
                }
            }
        } else if (slots[0] != null && --slots[0].stackSize <= 0) {
            slots[0] = null;
        }
        markDirty();
    }

    private InventoryCrafting craftMatrix() {
        if (craftMatrix == null) {
            craftMatrix = new InventoryCrafting(new Container() {

                @Override
                public boolean canInteractWith(EntityPlayer player) {
                    return true;
                }
            }, 3, 3);
        }
        return craftMatrix;
    }

    // ===== 发电 =====

    private void updateGenerator() {
        if (isReactor()) {
            updateReactor();
            return;
        }

        // 涡轮风扇：加力升级 ×2 / ×3（原实现 slot 2）
        int multiplier = 1;
        if (def.upgradeSlot >= 0) {
            ItemStack upgrade = slots[def.upgradeSlot];
            if (upgrade != null) {
                if (upgrade.getItem() == ModItems.upgrade_afterburn_2) {
                    multiplier = 3;
                } else if (upgrade.getItem() == ModItems.upgrade_afterburn_1) {
                    multiplier = 2;
                }
            }
        }

        // 煤发电机：水容器槽 0，水量不足时不发电（原实现只烧不输出）
        boolean hasWater = true;
        if (def.waterSlot >= 0) {
            refillWater();
            hasWater = water > 0;
        }

        if (burnTime <= 0) {
            consumeFuel();
        }

        if (burnTime > 0) {
            burnTime--;
            if (hasWater) {
                if (def.waterSlot >= 0) {
                    water--;
                }
                addPower(def.generation * multiplier);
                active = true;
            } else {
                active = false;
            }
        } else {
            active = false;
        }

        pushPower();
    }

    /** 从水容器槽补满内部水箱（原实现 5000 mB，水桶 1000 mB）。 */
    private void refillWater() {
        if (water >= WATER_CAPACITY) {
            return;
        }
        ItemStack stack = slots[def.waterSlot];
        if (stack == null) {
            return;
        }
        if (stack.getItem() == ModItems.inf_water) {
            water = WATER_CAPACITY;
            return;
        }
        if (stack.getItem() == Items.water_bucket) {
            water = Math.min(WATER_CAPACITY, water + 1000);
            slots[def.waterSlot] = new ItemStack(Items.bucket);
            markDirty();
        }
    }

    private void consumeFuel() {
        ItemStack fuel = slots[def.fuelSlot];
        if (fuel == null) {
            return;
        }
        int time = TileEntityFurnace.getItemBurnTime(fuel);
        if (time <= 0) {
            return;
        }
        // 原实现：煤发电机 burnTime = 原版燃烧时间 / 2
        burnMax = def.id.equals("coal") ? time / 2 : time;
        burnTime = burnMax;
        if (fuel.getItem()
            .hasContainerItem(fuel)) {
            slots[def.fuelSlot] = fuel.getItem()
                .getContainerItem(fuel);
        } else if (--fuel.stackSize <= 0) {
            slots[def.fuelSlot] = null;
        }
        markDirty();
    }

    /** ZPE 发电机：每个 SPP 顶块 15 HE/t（原实现 gen = 结构方块数 × 15）。 */
    private void updateSolar() {
        int tops = 0;
        for (int y = 1; y <= 16; y++) {
            net.minecraft.block.Block block = worldObj.getBlock(xCoord, yCoord + y, zCoord);
            if (block instanceof BlockLegacyMachine
                && ((BlockLegacyMachine) block).def.id.equals("spp_top")) {
                tops++;
            }
        }
        boolean seeSky = worldObj.canBlockSeeTheSky(xCoord, yCoord + tops + 1, zCoord);
        boolean day = worldObj.isDaytime() && !worldObj.isRaining();

        if (tops > 0 && seeSky && day) {
            addPower(Math.min(def.generation, 15 * tops));
            active = true;
        } else {
            active = false;
        }
        pushPower();
    }

    /**
     * 旧版反应堆：燃料按 {@link #fuelRate} 消耗，堆芯热量随燃烧上升、按 {@link #heatConduction} 散热，
     * 超过 {@link #meltdownThreshold} 且允许融毁时爆炸。
     */
    private void updateReactor() {
        boolean burning = burnTime > 0;
        if (!burning && !meltedDown) {
            consumeFuel();
            burning = burnTime > 0;
        }

        int rate = Math.max(0, fuelRate);
        if (burning) {
            // 燃料消耗速率：100% 时每 tick 消耗 1 tick 燃烧时间
            burnTime -= Math.max(1, rate / 100);
            if (burnTime < 0) {
                burnTime = 0;
            }
            heat = Math.min(1000, heat + Math.max(1, rate / 50));
            active = true;
        } else {
            active = false;
        }

        // 热传导散热：50% 约每 tick 降 5 点
        int cooling = Math.max(1, heatConduction / 10);
        heat = Math.max(0, heat - cooling);

        // 输出随堆芯热量提高（基础发电量 × (1 + 热量/1000)）
        if (burning && heat > 0) {
            addPower((int) (def.generation * (1.0F + heat / 1000.0F)));
        }

        if (!meltedDown && meltdownEnabled && heat >= meltdownThreshold) {
            meltDown();
        }

        pushPower();
    }

    /** 融毁：爆炸并把自身变成空气，附带火焰。 */
    private void meltDown() {
        meltedDown = true;
        heat = 0;
        burnTime = 0;
        int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        worldObj.setBlockToAir(xCoord, yCoord, zCoord);
        worldObj.createExplosion(null, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, 8.0F, true);
        for (int i = 0; i < 6; i++) {
            int fx = xCoord + worldObj.rand.nextInt(5) - 2;
            int fy = yCoord + worldObj.rand.nextInt(3);
            int fz = zCoord + worldObj.rand.nextInt(5) - 2;
            if (worldObj.isAirBlock(fx, fy, fz)) {
                worldObj.setBlock(fx, fy, fz, net.minecraft.init.Blocks.fire);
            }
        }
    }

    /** RBMK 风格指令表：VAL 可读值 + FUN 可执行指令。 */
    public static final String[] REACTOR_ROR = new String[] {
        "VAL:heat", "VAL:maxheat", "VAL:threshold", "VAL:conduction", "VAL:fuelrate", "VAL:meltdown",
        "VAL:burn", "VAL:power",
        "FUN:setmeltdown!0:1", "FUN:setthreshold!0:1000", "FUN:setconduction!0:100",
        "FUN:setfuelrate!0:200", "FUN:scram" };

    @Override
    public String[] getFunctionInfo() {
        if (isReactor()) {
            return REACTOR_ROR;
        }
        if (isReactorPart()) {
            TileEntityLegacyMachine core = findCore();
            return core != null ? core.getFunctionInfo() : new String[0];
        }
        return new String[0];
    }

    @Override
    public String provideRORValue(String name) {
        if (isReactorPart()) {
            TileEntityLegacyMachine core = findCore();
            return core == null ? null : core.provideRORValue(name);
        }
        if (!isReactor()) {
            return null;
        }
        switch (name) {
            case "VAL:heat":
                return String.valueOf(heat);
            case "VAL:maxheat":
                return "1000";
            case "VAL:threshold":
                return String.valueOf(meltdownThreshold);
            case "VAL:conduction":
                return String.valueOf(heatConduction);
            case "VAL:fuelrate":
                return String.valueOf(fuelRate);
            case "VAL:meltdown":
                return meltdownEnabled ? "1" : "0";
            case "VAL:burn":
                return String.valueOf(burnTime);
            case "VAL:power":
                return String.valueOf(power);
            default:
                return null;
        }
    }

    @Override
    public String runRORFunction(String name, String[] params) {
        if (isReactorPart()) {
            TileEntityLegacyMachine core = findCore();
            return core == null ? "Exception: No reactor core nearby" : core.runRORFunction(name, params);
        }
        if (!isReactor()) {
            return "Exception: Not a reactor";
        }
        try {
            if ("FUN:setmeltdown".equals(name) && params.length > 0) {
                meltdownEnabled = IRORInteractive.parseInt(params[0], 0, 1) == 1;
            } else if ("FUN:setthreshold".equals(name) && params.length > 0) {
                meltdownThreshold = IRORInteractive.parseInt(params[0], 0, 1000);
            } else if ("FUN:setconduction".equals(name) && params.length > 0) {
                heatConduction = IRORInteractive.parseInt(params[0], 0, 100);
            } else if ("FUN:setfuelrate".equals(name) && params.length > 0) {
                fuelRate = IRORInteractive.parseInt(params[0], 0, 200);
            } else if ("FUN:scram".equals(name)) {
                burnTime = 0;
                heat = 0;
            } else {
                return "Exception: Unknown Command";
            }
            markDirty();
            return "OK heat=" + heat + " threshold=" + meltdownThreshold;
        } catch (Throwable t) {
            return "Exception: " + t.getMessage();
        }
    }

    private void addPower(int amount) {
        power = Math.min(def.capacity, power + amount);
    }

    private void pushPower() {
        if (power <= 0) {
            return;
        }
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (power <= 0) {
                break;
            }
            TileEntity te = worldObj
                .getTileEntity(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ);
            if (te instanceof IEnergyReceiverMK2) {
                power = ((IEnergyReceiverMK2) te).transferPower(power);
            }
        }
    }

    // ===== 电网 =====

    public TilePort.PortDef[] getPorts() {
        if (cachedPorts == null) {
            cachedPorts = new TilePort.PortDef[] {
                TilePort.PortDef.make(xCoord, yCoord, zCoord, ForgeDirection.VALID_DIRECTIONS) };
        }
        return cachedPorts;
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public void setPower(long value) {
        power = value;
    }

    @Override
    public long getMaxPower() {
        return def.capacity;
    }

    @Override
    public boolean canConnect(ForgeDirection dir) {
        return dir != ForgeDirection.UNKNOWN;
    }

    // ===== 同步与存档 =====

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(power);
        buf.writeInt(progress);
        buf.writeInt(burnTime);
        buf.writeInt(burnMax);
        buf.writeBoolean(active);
        buf.writeInt(water);
        buf.writeInt(rodPower);
        buf.writeInt(heat);
        buf.writeInt(meltdownThreshold);
        buf.writeInt(heatConduction);
        buf.writeInt(fuelRate);
        buf.writeBoolean(meltdownEnabled);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        power = buf.readLong();
        progress = buf.readInt();
        burnTime = buf.readInt();
        burnMax = buf.readInt();
        active = buf.readBoolean();
        water = buf.readInt();
        rodPower = buf.readInt();
        heat = buf.readInt();
        meltdownThreshold = buf.readInt();
        heatConduction = buf.readInt();
        fuelRate = buf.readInt();
        meltdownEnabled = buf.readBoolean();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        LegacyMachineDef loaded = LegacyMachineRegistry.byId(nbt.getString("hashupDef"));
        if (loaded != null) {
            def = loaded;
        }
        power = nbt.getLong("hashupPower");
        progress = nbt.getInteger("hashupProgress");
        burnTime = nbt.getInteger("hashupBurn");
        burnMax = nbt.getInteger("hashupBurnMax");
        water = nbt.getInteger("hashupWater");
        rodPower = nbt.getInteger("hashupRodPower");
        heat = nbt.getInteger("hashupHeat");
        meltdownThreshold = nbt.getInteger("hashupThreshold");
        heatConduction = nbt.getInteger("hashupConduction");
        fuelRate = nbt.getInteger("hashupFuelRate");
        meltdownEnabled = nbt.getBoolean("hashupMeltdown");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setString("hashupDef", def.id);
        nbt.setLong("hashupPower", power);
        nbt.setInteger("hashupProgress", progress);
        nbt.setInteger("hashupBurn", burnTime);
        nbt.setInteger("hashupBurnMax", burnMax);
        nbt.setInteger("hashupWater", water);
        nbt.setInteger("hashupRodPower", rodPower);
        nbt.setInteger("hashupHeat", heat);
        nbt.setInteger("hashupThreshold", meltdownThreshold);
        nbt.setInteger("hashupConduction", heatConduction);
        nbt.setInteger("hashupFuelRate", fuelRate);
        nbt.setBoolean("hashupMeltdown", meltdownEnabled);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        cachedPorts = null;
    }

    /** 调试用：容量与耗电。 */
    public String debugInfo() {
        return def.id + " power=" + power
            + "/"
            + def.capacity
            + " progress="
            + progress
            + " active="
            + active
            + (def.waterSlot >= 0 ? " water=" + water : "")
            + (def.mode == LegacyRecipeMode.FUEL_SMELT ? " heat=" + rodPower : "");
    }
}
