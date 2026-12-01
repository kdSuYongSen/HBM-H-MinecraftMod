package com.hbm.hashup.legacy.fusion;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * 旧版聚变堆控制器（{@code TileEntityFusionMultiblock} 的现代重写）。
 *
 * <p>
 * 基准是上游 GitHub 仓库 {@code HbmMods/Hbm-s-Nuclear-Tech-GIT} 在删除大型聚变堆之前
 * 最后一次提交（{@code 7c75ae997a}，发布标签 {@code 1.0.27X4214}）的源码，
 * 原文见 {@code reference/hbm-fusion-src/}。结构与涂层坐标由
 * {@code tools/verify_fusion_structure.py} 逐格比对过，与上游完全一致。
 * </p>
 *
 * <p>
 * 数值与流程逐条对齐上游原实现：
 * </p>
 * <ul>
 *   <li>水箱 128,000 mB、氘罐 / 氚罐各 64,000 mB；</li>
 *   <li><b>点火</b>：4–7 号槽各放一个「聚变核心」({@code hbm:fusion_core}) 或「能量核心」
 *       ({@code hbmhashup:energy_core})，8 号槽放保险丝或螺丝刀，且氘、氚都不空 →
 *       吃掉 4 个核心，在中心层半径 4 的环上铺满 32 格等离子；</li>
 *   <li><b>运行</b>：每 tick 各消耗 1 mB 氘和氚；水 ≥ 20 mB 时再扣 20 mB 并发电 100,000 HE，
 *       若<b>涂层</b>（116 格钨块）完好则再 +100,000 HE（翻倍），上限 1 亿 HE；</li>
 *   <li><b>熄火</b>：结构失效 / 保险丝被拿走 / 氘或氚耗尽 → 清掉环上的等离子；</li>
 *   <li><b>蛋糕</b>：2 / 3 号槽里的「氚氘蛋糕」每 tick 被吃掉一个，各给氘、氚 +10,000 mB
 *       （上游就是这样，一个蛋糕只够一个 tick，相当于一次性燃料盒）。</li>
 * </ul>
 *
 * <p>
 * 「正在运行」在上游里是 {@code hasFuse() && 32 格里<b>任意一格</b>有等离子}，
 * 所以环上破一个洞不会立刻停机——控制器每 tick 都会把等离子补回去。这里保持一致。
 * </p>
 *
 * <p>
 * 槽位沿用上游布局：0 水容器入 / 1 电池 / 2 氘入 / 3 氚入 / 4–7 聚变核心 / 8 保险丝 /
 * 9 水容器出 / 10 氘容器出 / 11 氚容器出。电力走 MK2 电网（{@link IEnergyProviderMK2}），
 * 液体除了容器装卸外还实现了 {@link IFluidStandardReceiverMK2}，管道可以直接灌水/氘/氚
 * （上游是 {@code IFluidContainer}/{@code IFluidAcceptor}，1.0.27 里已改名）。
 * </p>
 *
 * <p>
 * 上游那些「一律放行 / 一律禁止」的地方（{@code isItemValidForSlot} 全部返回 true、
 * {@code canInsertItem}/{@code canExtractItem} 全部返回 false、Shift 键不能从背包塞进机器）
 * 这里也原样保留，详见 {@code docs/旧聚变堆移植.md}。
 * </p>
 */
public class TileEntityLegacyFusion extends TileEntityMachineBase
    implements IEnergyProviderMK2, IFluidStandardReceiverMK2, IGUIProvider {

    public static final long MAX_POWER = 100_000_000L;
    public static final int WATER_CAPACITY = 128_000;
    public static final int GAS_CAPACITY = 64_000;

    /** 一个氚氘蛋糕提供的液体量（mB，氘与氚各一份）。 */
    public static final int CAKE_YIELD = 10_000;

    public static final int SLOT_WATER_IN = 0;
    public static final int SLOT_BATTERY = 1;
    public static final int SLOT_DEUTERIUM_IN = 2;
    public static final int SLOT_TRITIUM_IN = 3;
    public static final int SLOT_CORE_MIN = 4;
    public static final int SLOT_CORE_MAX = 7;
    public static final int SLOT_FUSE = 8;
    public static final int SLOT_WATER_OUT = 9;
    public static final int SLOT_DEUTERIUM_OUT = 10;
    public static final int SLOT_TRITIUM_OUT = 11;

    /** 基础发电量：旧版每 tick +100,000 HE。 */
    public static final long POWER_PER_TICK = 100_000L;
    /** 涂层加成：旧版 isCoatingValid 为真时再 +100,000 HE。 */
    public static final long COATING_BONUS = 100_000L;
    public static final int WATER_PER_TICK = 20;

    public long power;
    /** 插着保险丝且环上有等离子 = 正在运行（逻辑判定用 {@link #isRunning()}）。 */
    public boolean running;
    /** 上次结构校验的结果（每 10 tick 刷新）。 */
    public boolean structureOk;
    /** 上次涂层校验的结果（每 10 tick 刷新）。 */
    public boolean coatingOk;
    /** 是否显示 3D 全息预览（由投影器右键切换，客户端渲染用）。 */
    public boolean hologram;

    public final FluidTank[] tanks = new FluidTank[3];

    private static final int[][] RING = FusionStructure.plasmaRing();

    public TileEntityLegacyFusion() {
        super(12);
        this.tanks[0] = new FluidTank(Fluids.WATER, WATER_CAPACITY);
        this.tanks[1] = new FluidTank(Fluids.DEUTERIUM, GAS_CAPACITY);
        this.tanks[2] = new FluidTank(Fluids.TRITIUM, GAS_CAPACITY);
    }

    /**
     * 上游 {@code getInventoryName()} 的默认值。
     *
     * <p>
     * 用的是 HBM 自己的语言键 {@code container.fusionMultiblock}（上游删掉这套机器时
     * 没删语言条目，1.0.27 的语言文件里仍然是 {@code Big Fusion Reactor} /
     * {@code 大型聚变反应堆}），所以界面标题直接用上游的翻译，不用自己再造一个键。
     * </p>
     */
    @Override
    public String getName() {
        return "container.fusionMultiblock";
    }

    // ------------------------------------------------------------------ tick

    @Override
    public void updateEntity() {
        if (this.worldObj.isRemote) {
            return;
        }

        // 上游是每 tick 查一次结构（569 格）与涂层（116 格），这里跟着来：
        // 拆掉方块后下一 tick 就该熄火，不存在「半秒后才反应」的窗口。
        this.structureOk = FusionStructure.validate(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
        this.coatingOk = FusionStructure.isCoatingValid(this.worldObj, this.xCoord, this.yCoord, this.zCoord);

        // 容器装卸：进料槽 0 / 2 / 3，空容器出 9 / 10 / 11（上游顺序）
        this.tanks[0].loadTank(SLOT_WATER_IN, SLOT_WATER_OUT, this.slots);
        this.tanks[1].loadTank(SLOT_DEUTERIUM_IN, SLOT_DEUTERIUM_OUT, this.slots);
        this.tanks[2].loadTank(SLOT_TRITIUM_IN, SLOT_TRITIUM_OUT, this.slots);

        // 氘氚蛋糕：两个进料槽各吃一个，各给氘、氚 +10,000 mB
        hashup$feedCake(SLOT_DEUTERIUM_IN);
        hashup$feedCake(SLOT_TRITIUM_IN);

        if (!this.isRunning() && this.canIgnite()) {
            this.consumeCores();
            this.fillPlasma();
        } else if (this.structureOk && this.isRunning()) {
            // 每 tick 各扣 1 mB 氘 / 氚。上游不夹 0，扣到负数就靠下面的
            // “氘或氚 <= 0 就熄火”收尾，这里保持一致。
            this.tanks[1].setFill(this.tanks[1].getFill() - 1);
            this.tanks[2].setFill(this.tanks[2].getFill() - 1);

            if (this.tanks[0].getFill() >= WATER_PER_TICK) {
                this.tanks[0].setFill(this.tanks[0].getFill() - WATER_PER_TICK);
                long gain = POWER_PER_TICK + (this.coatingOk ? COATING_BONUS : 0L);
                this.power = Math.min(MAX_POWER, this.power + gain);
            }

            // 环上缺了就补回来（旧版同样每 tick 调一次）
            this.fillPlasma();
        } else {
            this.emptyPlasma();
        }

        if (!this.isRunning()) {
            this.emptyPlasma();
        }
        if (this.tanks[1].getFill() <= 0 || this.tanks[2].getFill() <= 0) {
            this.emptyPlasma();
        }

        this.running = this.isRunning();
        this.power = Library.chargeItemsFromTE(this.slots, SLOT_BATTERY, this.power, MAX_POWER);

        // 参数是"同步半径"，不是间隔；17×5×17 的机器得给够距离，否则站远一点界面就不刷新了
        networkPackNT(64);
    }

    /** 旧版：{@code hasFuse() && 32 格里任意一格是等离子}。 */
    public boolean isRunning() {
        if (!this.hasFuse()) {
            return false;
        }
        for (int[] p : RING) {
            if (this.worldObj.getBlock(this.xCoord + p[0], this.yCoord, this.zCoord + p[1]) == FusionContent.plasma) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ 点火

    /**
     * 旧版点火条件：4 个核心 + 保险丝 + 氘氚都不空。
     *
     * <p>
     * 注意旧版<b>不校验结构</b>——结构没搭好就点火会白白吃掉 4 个核心。这里保持原样
     * （提示交给 GUI 上的红字），要改成「结构必须有效」只需在开头加一行判断。
     * </p>
     */
    private boolean canIgnite() {
        if (this.tanks[1].getFill() <= 0 || this.tanks[2].getFill() <= 0) {
            return false;
        }
        if (!this.hasFuse()) {
            return false;
        }
        for (int i = SLOT_CORE_MIN; i <= SLOT_CORE_MAX; i++) {
            ItemStack stack = this.slots[i];
            if (stack == null || !hashup$isCore(stack.getItem()) || stack.getItemDamage() != 0) {
                return false;
            }
        }
        return true;
    }

    private static boolean hashup$isCore(Item item) {
        return item == ModItems.fusion_core || item == FusionContent.energyCore;
    }

    private void consumeCores() {
        for (int i = SLOT_CORE_MIN; i <= SLOT_CORE_MAX; i++) {
            this.slots[i] = null;
        }
    }

    public boolean hasFuse() {
        ItemStack stack = this.slots[SLOT_FUSE];
        return stack != null && (stack.getItem() == ModItems.fuse || stack.getItem() == ModItems.screwdriver);
    }

    private void hashup$feedCake(int slot) {
        ItemStack stack = this.slots[slot];
        if (stack == null || stack.getItem() != FusionContent.deuteriumCake) {
            return;
        }
        stack.stackSize--;
        if (stack.stackSize <= 0) {
            this.slots[slot] = null;
        }
        this.tanks[1].setFill(Math.min(this.tanks[1].getMaxFill(), this.tanks[1].getFill() + CAKE_YIELD));
        this.tanks[2].setFill(Math.min(this.tanks[2].getMaxFill(), this.tanks[2].getFill() + CAKE_YIELD));
    }

    // ------------------------------------------------------------------ 等离子

    public boolean hasPlasma() {
        for (int[] p : RING) {
            if (this.worldObj.getBlock(this.xCoord + p[0], this.yCoord, this.zCoord + p[1]) != FusionContent.plasma) {
                return false;
            }
        }
        return true;
    }

    /** 上游：把环上 32 格等离子补满（缺哪补哪，已有等离子不动）。 */
    public void fillPlasma() {
        for (int[] p : RING) {
            int x = this.xCoord + p[0];
            int z = this.zCoord + p[1];
            if (this.worldObj.getBlock(x, this.yCoord, z) != FusionContent.plasma) {
                this.worldObj.setBlock(x, this.yCoord, z, FusionContent.plasma);
            }
        }
    }

    /** 上游：清掉环上 32 格等离子。 */
    public void emptyPlasma() {
        for (int[] p : RING) {
            int x = this.xCoord + p[0];
            int z = this.zCoord + p[1];
            if (this.worldObj.getBlock(x, this.yCoord, z) == FusionContent.plasma) {
                this.worldObj.setBlockToAir(x, this.yCoord, z);
            }
        }
    }

    // ------------------------------------------------------------------ 电力 / 液体

    @Override
    public long getPower() {
        return this.power;
    }

    @Override
    public void setPower(long power) {
        this.power = power;
    }

    @Override
    public long getMaxPower() {
        return MAX_POWER;
    }

    @Override
    public FluidTank[] getReceivingTanks() {
        return this.tanks;
    }

    @Override
    public FluidTank[] getAllTanks() {
        return this.tanks;
    }

    // ------------------------------------------------------------------ 槽位

    /**
     * 上游 {@code isItemValidForSlot} 对所有槽位一律返回 {@code true}：
     * 核心、保险丝、蛋糕放错槽位都不会被拦，只是机器认不出来而已。
     * 这里保持原样，不替上游做「更贴心」的限制。
     */
    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
    }

    /** 上游 {@code canInsertItem} 恒为 false：漏斗不能自动往机器里塞东西。 */
    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return false;
    }

    /** 上游 {@code canExtractItem} 恒为 false：漏斗也不能从机器里自动取东西。 */
    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return false;
    }

    // ------------------------------------------------------------------ 界面

    @Override
    public Container provideContainer(int id, EntityPlayer player, World world, int x, int y, int z) {
        return new ContainerLegacyFusion(player.inventory, this);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Object provideGUI(int id, EntityPlayer player, World world, int x, int y, int z) {
        return new GuiLegacyFusion(new ContainerLegacyFusion(player.inventory, this));
    }

    // ------------------------------------------------------------------ 存档 / 同步

    /**
     * 上游的液体存档键：water / deut / trit。
     *
     * <p>本 mod 早期版本用的是 t0 / t1 / t2，这里读的时候两个都认，旧存档不会丢液体。</p>
     */
    private static final String[] TANK_KEYS = { "water", "deut", "trit" };
    private static final String[] TANK_KEYS_LEGACY = { "t0", "t1", "t2" };

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.power = nbt.getLong("power");
        this.running = nbt.getBoolean("running");
        this.hologram = nbt.getBoolean("hologram");
        for (int i = 0; i < this.tanks.length; i++) {
            this.tanks[i].readFromNBT(nbt, TANK_KEYS[i]);
            if (nbt.hasKey(TANK_KEYS[i])) {
                continue;
            }
            // 旧存档：退回 t0 / t1 / t2
            this.tanks[i].readFromNBT(nbt, TANK_KEYS_LEGACY[i]);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setLong("power", this.power);
        nbt.setBoolean("running", this.running);
        nbt.setBoolean("hologram", this.hologram);
        for (int i = 0; i < this.tanks.length; i++) {
            this.tanks[i].writeToNBT(nbt, TANK_KEYS[i]);
        }
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(this.power);
        buf.writeBoolean(this.running);
        buf.writeBoolean(this.structureOk);
        buf.writeBoolean(this.coatingOk);
        buf.writeBoolean(this.hologram);
        for (FluidTank tank : this.tanks) {
            buf.writeInt(tank.getFill());
        }
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        this.power = buf.readLong();
        this.running = buf.readBoolean();
        this.structureOk = buf.readBoolean();
        this.coatingOk = buf.readBoolean();
        this.hologram = buf.readBoolean();
        for (FluidTank tank : this.tanks) {
            tank.setFill(buf.readInt());
        }
    }
}
