package com.hbm.hashup.legacy.iter;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.lib.Library;
import com.hbm.tileentity.TileEntityMachineBase;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * 等离子加热器逻辑（X5491 的 {@code TileEntityMachinePlasmaHeater}）。
 *
 * <p>
 * 数值照原版：</p>
 * <ul>
 *   <li>储能 100,000,000 HE，两个进气罐各 16,000 mB，等离子罐 64,000 mB；</li>
 *   <li>每 tick 最多把 50 mB 的「甲」「乙」两种气体各吃掉 1 mB，合成 2 mB 等离子，
 *       每合成 1 mB 花 10,000 HE（所以 50 mB 满速是 500,000 HE/t）；</li>
 *   <li>成品种类由两种气体的组合决定，见 {@link #updateType()}；</li>
 *   <li>沿朝向找到 11 格外的 ITER 后，以 40 mB/t 把等离子压进反应堆的等离子罐
 *       （反应堆开机时才推，和原版一致）。</li>
 * </ul>
 *
 * <p>
 * 与原版的差异：原版还会顺带喂空间包的 {@code HTRF4}，本工程里那台是 Space 模块的机器，
 * 这里只对接旧版 ITER；找不到反应堆时加热器照常合成，等离子存在自己的罐里，接管道也能抽走。
 * </p>
 */
public class TileEntityPlasmaHeater extends TileEntityMachineBase
    implements IEnergyReceiverMK2, IFluidStandardReceiverMK2 {

    public static final long MAX_POWER = 100_000_000L;
    /** 每合成 1 mB 等离子的耗电。 */
    public static final int POWER_PER_MB = 10_000;
    /** 每 tick 最多合成的量。 */
    public static final int MAX_CONVERT = 50;
    /** 向 ITER 输送的速度。 */
    public static final int TRANSFER_RATE = 40;

    public static final int SLOT_BATTERY = 0;
    public static final int SLOT_GAS_A_IN = 1;
    public static final int SLOT_GAS_A_OUT = 2;
    public static final int SLOT_GAS_B_IN = 3;
    public static final int SLOT_GAS_B_OUT = 4;

    public long power;
    /** 进气罐：0 = 甲，1 = 乙。 */
    public final FluidTank[] tanks = new FluidTank[2];
    /** 出料罐。 */
    public final FluidTank plasma;

    /** 缓存的对接反应堆，省得每 tick 扫格子。 */
    private TileEntityIter target;
    private int scanCooldown;

    public TileEntityPlasmaHeater() {
        super(5);
        this.tanks[0] = new FluidTank(Fluids.DEUTERIUM, 16_000);
        this.tanks[1] = new FluidTank(Fluids.TRITIUM, 16_000);
        this.plasma = new FluidTank(Fluids.PLASMA_DT, 64_000);
    }

    @Override
    public String getName() {
        return "container.plasmaHeater";
    }

    @Override
    public void updateEntity() {
        if (this.worldObj.isRemote) {
            return;
        }

        this.power = Library.chargeTEFromItems(this.slots, SLOT_BATTERY, this.power, MAX_POWER);

        // 每 20 tick 重新订阅两侧的进气/供电网络（上游同款）
        if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.updateConnections();
        }

        // 气体罐从「输入槽 + 空容器槽」里补充/回收
        this.tanks[0].setType(SLOT_GAS_A_IN, SLOT_GAS_A_OUT, this.slots);
        this.tanks[1].setType(SLOT_GAS_B_IN, SLOT_GAS_B_OUT, this.slots);
        this.updateType();

        int convert = Math.min(this.tanks[0].getFill(), this.tanks[1].getFill());
        convert = Math.min(convert, (this.plasma.getMaxFill() - this.plasma.getFill()) / 2);
        convert = Math.min(convert, MAX_CONVERT);
        convert = (int) Math.min((long) convert, this.power / POWER_PER_MB);
        convert = Math.max(0, convert);

        if (convert > 0 && this.plasma.getTankType() != Fluids.NONE) {
            this.tanks[0].setFill(this.tanks[0].getFill() - convert);
            this.tanks[1].setFill(this.tanks[1].getFill() - convert);
            this.plasma.setFill(this.plasma.getFill() + convert * 2);
            this.power -= (long) convert * POWER_PER_MB;
            this.markDirty();
        }

        this.pushToReactor();
        this.networkPackNT(50);
    }

    /**
     * 连接点（X5491 的 {@code updateConnections}，1:1）：
     * 控制器两侧各 3 格、从 y+1 到 y+3，共 9 个位置。
     */
    private void updateConnections() {
        net.minecraftforge.common.util.ForgeDirection dir =
            net.minecraftforge.common.util.ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
        net.minecraftforge.common.util.ForgeDirection side =
            dir.getRotation(net.minecraftforge.common.util.ForgeDirection.UP);

        for (int i = 1; i < 4; i++) {
            for (int j = -1; j < 2; j++) {
                int bx = this.xCoord + side.offsetX * j + dir.offsetX * 2;
                int bz = this.zCoord + side.offsetZ * j + dir.offsetZ * 2;
                int by = this.yCoord + i;
                net.minecraftforge.common.util.ForgeDirection face =
                    j < 0 ? net.minecraftforge.common.util.ForgeDirection.DOWN
                        : net.minecraftforge.common.util.ForgeDirection.UP;

                com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, bx, by, bz, face);
                com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(
                    this, this.tanks[0].getTankType(), this.worldObj, bx, by, bz, face);
                com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(
                    this, this.tanks[1].getTankType(), this.worldObj, bx, by, bz, face);
            }
        }
    }

    /** 每 20 tick 重新找一次反应堆，避免每 tick 扫描 100 个方块。 */
    private void pushToReactor() {
        if (this.scanCooldown-- <= 0 || this.target == null || this.target.isInvalid()) {
            this.target = this.findReactor();
            this.scanCooldown = 20;
        }

        TileEntityIter iter = this.target;
        if (iter == null || !iter.isOn || this.plasma.getFill() <= 0) {
            return;
        }
        if (this.plasma.getTankType() == Fluids.NONE) {
            return;
        }
        if (iter.plasma.getFill() == 0) {
            iter.plasma.setTankType(this.plasma.getTankType());
        }
        if (iter.plasma.getTankType() != this.plasma.getTankType()) {
            return;
        }

        int toLoad = Math.min(iter.plasma.getMaxFill() - iter.plasma.getFill(), this.plasma.getFill());
        toLoad = Math.min(toLoad, TRANSFER_RATE);
        if (toLoad <= 0) {
            return;
        }

        this.plasma.setFill(this.plasma.getFill() - toLoad);
        iter.plasma.setFill(iter.plasma.getFill() + toLoad);
        this.markDirty();
        iter.markDirty();
    }

    /**
     * 找旧版 ITER 的控制器。
     *
     * <p>
     * 方向和原版一致：梁身朝反应堆方向铺（{@code getOpposite()}），反应堆在梁头那一侧。
     * 原版把距离写死成 11 格（那是原版反应堆中间有个能穿梁的圆孔）；
     * 本工程的 15×15×5 壳体是封闭的，梁头必须停在壳体外面，实际摆放距离是 18 格左右，
     * 所以这里改成「6~28 格、上下 3 格」扫一遍，只要命中 {@link IterContent#machine}
     * 且挂着 {@link TileEntityIter} 就算对接成功。
     * </p>
     */
    private TileEntityIter findReactor() {
        ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
        for (int d = 6; d <= 28; d++) {
            int bx = this.xCoord + dir.offsetX * d;
            int bz = this.zCoord + dir.offsetZ * d;
            for (int dy = -3; dy <= 3; dy++) {
                int by = this.yCoord + dy;
                if (this.worldObj.getBlock(bx, by, bz) != IterContent.machine) {
                    continue;
                }
                TileEntity te = this.worldObj.getTileEntity(bx, by, bz);
                if (te instanceof TileEntityIter) {
                    return (TileEntityIter) te;
                }
            }
        }
        return null;
    }

    /**
     * 两种气体组合 → 等离子种类。
     *
     * <p>
     * 配对表放在 {@link IterPlasmaData} 里（NEI 配方页也用同一张表），
     * 这里只做一次反查；对不上就 {@code NONE}，和原版一致。
     * </p>
     */
    private void updateType() {
        FluidType plasma = IterPlasmaData.plasmaFor(this.tanks[0].getTankType(), this.tanks[1].getTankType());
        this.plasma.setTankType(plasma == null ? Fluids.NONE : plasma);
    }

    public long getPowerScaled(long scale) {
        return this.power * scale / MAX_POWER;
    }

    // ------------------------------------------------------------------ 流体接口

    /**
     * 两个进气罐就是接收罐。
     *
     * <p>
     * <b>这两个方法是"能不能灌进气"的关键</b>：{@code SpaceFluidCompat.subscribe()} 第一句就检查
     * {@code receiver instanceof IFluidReceiverMK2}，之前这个 TE 只实现了 {@code IEnergyReceiverMK2}，
     * 订阅直接被跳过——管子接得再对，罐子也永远是空的（这就是"加热器不加热"的根因）。
     * </p>
     */
    @Override
    public FluidTank[] getReceivingTanks() {
        return this.tanks;
    }

    @Override
    public FluidTank[] getAllTanks() {
        return new FluidTank[] { this.tanks[0], this.tanks[1], this.plasma };
    }

    // ------------------------------------------------------------------ 能量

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

    // ------------------------------------------------------------------ 槽位

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (stack == null) {
            return false;
        }
        if (slot == SLOT_BATTERY) {
            return stack.getItem() instanceof IBatteryItem;
        }
        // 进气槽：让 FluidTank.setType 自己判断能不能抽出对应气体
        return slot == SLOT_GAS_A_IN || slot == SLOT_GAS_B_IN;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return new int[] { SLOT_BATTERY, SLOT_GAS_A_IN, SLOT_GAS_A_OUT, SLOT_GAS_B_IN, SLOT_GAS_B_OUT };
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return slot == SLOT_GAS_A_OUT || slot == SLOT_GAS_B_OUT;
    }

    // ------------------------------------------------------------------ 存档 / 同步

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.power = nbt.getLong("power");
        this.tanks[0].readFromNBT(nbt, "gas_a");
        this.tanks[1].readFromNBT(nbt, "gas_b");
        this.plasma.readFromNBT(nbt, "plasma");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setLong("power", this.power);
        this.tanks[0].writeToNBT(nbt, "gas_a");
        this.tanks[1].writeToNBT(nbt, "gas_b");
        this.plasma.writeToNBT(nbt, "plasma");
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeLong(this.power);
        this.tanks[0].serialize(buf);
        this.tanks[1].serialize(buf);
        this.plasma.serialize(buf);
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        this.power = buf.readLong();
        this.tanks[0].deserialize(buf);
        this.tanks[1].deserialize(buf);
        this.plasma.deserialize(buf);
    }

    // ------------------------------------------------------------------ 渲染范围

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return TileEntity.INFINITE_EXTENT_AABB;
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 65536.0D;
    }
}
