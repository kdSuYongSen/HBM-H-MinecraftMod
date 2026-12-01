package com.hbm.hashup.legacy.iter;

import com.hbm.handler.CompatHandler;
import com.hbm.hashup.HashUP;
import com.hbm.util.CompatEnergyControl;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.recipes.BreederRecipes;
import com.hbm.inventory.recipes.BreederRecipes.BreederRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemFusionShield;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.DirPos;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

/**
 * 旧版 ITER 聚变反应堆的控制器逻辑（X5491 的 {@code TileEntityITER}）。
 *
 * <p>
 * 流程沿用原版：</p>
 * <ul>
 *   <li>开机后每 tick 扣 100,000 HE；</li>
 *   <li>等离子 20 mB/t 被消耗（内部循环 20 次、每次 1 mB），同时按表把水变成超浓密蒸汽：
 *       每次消耗 {@code steamPerTick × 10} mB 水、产出 {@code steamPerTick} mB 蒸汽
 *       （所以氘氚是 600 mB/t 蒸汽、6,000 mB/t 水）；</li>
 *   <li>覆层（3 号槽）每 tick 磨损 1 点，磨损超上限就强制停机；没有覆层时只要罐里有等离子就会炸；</li>
 *   <li>等离子温度 ≥ 覆层耐温也会炸；野火等离子额外触发贝利火（这里简化成普通爆炸 + 大范围弹片）；</li>
 *   <li>1 号槽增殖、2 号槽产物、4 号槽副产物，通量与间隔查 {@link IterPlasmaData}。</li>
 * </ul>
 *
 * <p>
 * 集成：ROR（{@code VAL:durability} / {@code VAL:durabilitypercent} / {@code FUN:toggle} /
 * {@code FUN:switch!on|off}）、OpenComputers（组件名 {@code ntm_fusion}，7 个回调）、
 * EnergyControl（{@code active} + 每 mB 的耗水/产汽）。
 * 与 X5491 的差异只剩爆炸简化成原版"非野火"分支。
 * </p>
 */
@Optional.InterfaceList({ @Optional.Interface(iface = "li.cil.oc.api.network.SimpleComponent", modid = "OpenComputers") })
public class TileEntityIter extends TileEntityMachineBase
    implements IEnergyReceiverMK2, IFluidStandardTransceiverMK2, IRORValueProvider, IRORInteractive, IInfoProviderEC,
    SimpleComponent, CompatHandler.OCComponent {

    public static final long MAX_POWER = 10_000_000L;
    public static final int POWER_REQ = 100_000;
    public static final int DURATION = 100;

    public static final int SLOT_BATTERY = 0;
    public static final int SLOT_BREED_IN = 1;
    public static final int SLOT_BREED_OUT = 2;
    public static final int SLOT_SHIELD = 3;
    public static final int SLOT_BYPRODUCT = 4;

    public long power;
    /** 水 / 超浓密蒸汽。 */
    public final FluidTank[] tanks = new FluidTank[2];
    /** 等离子（类型由管道灌入决定）。 */
    public final FluidTank plasma;

    public int progress;
    public long totalRuntime;
    public boolean isOn;

    /** 包层贴图编号（X5491 里同步了但没用到，留着以后换包层用）。 */
    @SideOnly(Side.CLIENT)
    public int blanket;

    /** 转子角度（度）：`lastRotor → rotor` 在渲染时插值。 */
    public float rotor;
    public float lastRotor;
    private float rotorSpeed;
    private AudioWrapper audio;

    public TileEntityIter() {
        super(5);
        this.tanks[0] = new FluidTank(Fluids.WATER, 1_280_000);
        this.tanks[1] = new FluidTank(Fluids.ULTRAHOTSTEAM, 128_000);
        this.plasma = new FluidTank(Fluids.PLASMA_DT, 16_000);
    }

    @Override
    public String getName() {
        return "container.machineITER";
    }

    @Override
    public void updateEntity() {
        if (this.worldObj.isRemote) {
            this.updateClient();
            return;
        }

        this.power = Library.chargeTEFromItems(this.slots, SLOT_BATTERY, this.power, MAX_POWER);

        // 每 20 tick 重新订阅一次电力/进水网络（上游同款）
        if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.updateConnections();
        }

        // 每 tick 把超浓密蒸汽推到连接点（上游同款）
        if (this.tanks[1].getFill() > 0) {
            for (DirPos pos : this.getConPos()) {
                SpaceFluidCompat.provideTank(
                    this,
                    this.tanks[1],
                    this.worldObj,
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    pos.getDir());
            }
        }

        if (!this.isOn) {
            // 关机就把缓存里的等离子倒掉（原版行为）
            this.plasma.setFill(0);
        }

        // 熄火/超温保护：没覆层、或供电不足却还开着，都会炸
        if (this.plasma.getFill() > 0
            && (this.plasma.getTankType().temperature >= this.getShieldTemp()
                || (this.isOn && this.power < POWER_REQ))) {
            this.explode();
            return;
        }

        IterPlasmaData.Entry data = IterPlasmaData.get(this.plasma.getTankType());

        if (this.isOn && this.power >= POWER_REQ) {
            this.power -= POWER_REQ;

            if (this.plasma.getFill() > 0) {
                this.totalRuntime++;
                int delay = data == null ? 0 : data.byproductDelay;
                if (delay > 0 && this.totalRuntime % delay == 0) {
                    this.produceByproduct(data);
                }
            }

            // 覆层磨损
            if (this.plasma.getFill() > 0 && this.getShieldTemp() != 0) {
                ItemStack shield = this.slots[SLOT_SHIELD];
                ItemFusionShield.setShieldDamage(shield, ItemFusionShield.getShieldDamage(shield) + 1);
                if (ItemFusionShield.getShieldDamage(shield) > ((ItemFusionShield) shield.getItem()).maxDamage) {
                    this.slots[SLOT_SHIELD] = null;
                    this.worldObj.playSoundEffect(
                        this.xCoord + 0.5D,
                        this.yCoord + 0.5D,
                        this.zCoord + 0.5D,
                        "hbm:block.shutdown",
                        5.0F,
                        1.0F);
                    this.isOn = false;
                    this.markDirty();
                }
            }

            int prod = data == null ? 0 : data.steamPerTick;
            for (int i = 0; i < 20; i++) {
                if (this.plasma.getFill() <= 0) {
                    break;
                }
                if (prod > 0 && this.tanks[0].getFill() >= prod * 10) {
                    this.tanks[0].setFill(this.tanks[0].getFill() - prod * 10);
                    this.tanks[1].setFill(Math.min(this.tanks[1].getMaxFill(), this.tanks[1].getFill() + prod));
                }
                // 注意：水不够时等离子照样被烧掉（原版如此，是设计缺陷也是"配置不好就维持不下去"的来源）
                this.plasma.setFill(this.plasma.getFill() - 1);
            }
        }

        this.doBreederStuff();

        this.networkPackNT(64);
    }

    // ------------------------------------------------------------------ 客户端：转子 + 音效

    /**
     * 转子与循环音效（X5491 的客户端分支，1:1）。
     *
     * <p>
     * 开机且供电足够时转子每分钟加速到 15°/t，声音跟着变快变响；关机后慢慢停住，
     * 转速降到 0 就把音效停掉。渲染器按 {@code lastRotor → rotor} 插值，所以这里只管累加。
     * </p>
     */
    @SideOnly(Side.CLIENT)
    private void updateClient() {
        this.lastRotor = this.rotor;
        this.rotor += this.rotorSpeed;

        if (this.rotor >= 360.0F) {
            this.rotor -= 360.0F;
            this.lastRotor -= 360.0F;
        }

        if (this.isOn && this.power >= POWER_REQ) {
            this.rotorSpeed = Math.max(0.0F, Math.min(15.0F, this.rotorSpeed + 0.05F));

            if (this.audio == null) {
                this.audio = MainRegistry.proxy.getLoopedSound(
                    "hbm:block.fusionReactorRunning",
                    this.xCoord,
                    this.yCoord,
                    this.zCoord,
                    1.0F,
                    30.0F,
                    1.0F);
                this.audio.startSound();
            }

            float speed = this.rotorSpeed / 15.0F;
            this.audio.updateVolume(this.getVolume(0.5F * speed));
            this.audio.updatePitch(0.25F + 0.75F * speed);
        } else {
            this.rotorSpeed = Math.max(0.0F, Math.min(15.0F, this.rotorSpeed - 0.1F));

            if (this.audio != null) {
                if (this.rotorSpeed > 0.0F) {
                    float speed = this.rotorSpeed / 15.0F;
                    this.audio.updateVolume(this.getVolume(0.5F * speed));
                    this.audio.updatePitch(0.25F + 0.75F * speed);
                } else {
                    this.audio.stopSound();
                    this.audio = null;
                }
            }
        }
    }

    @Override
    public void onChunkUnload() {
        super.onChunkUnload();
        this.stopAudio();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        this.stopAudio();
    }

    private void stopAudio() {
        if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
        }
    }

    // ------------------------------------------------------------------ 管网连接点

    private java.util.List<DirPos> connections;

    /**
     * 连接点（X5491 的 {@code getConPos}，1:1）：顶部 1 个 + 外圈 16 个，底部 1 个 + 外圈 16 个。
     *
     * <p>
     * 环向场线圈的外圈半径是 5.75，所以每 22.5° 取一个点，上下各一圈；
     * 电缆/管道接在这些位置的代理方块上就能连进机器。
     * </p>
     */
    protected java.util.List<DirPos> getConPos() {
        if (this.connections != null && !this.connections.isEmpty()) {
            return this.connections;
        }

        this.connections = new java.util.ArrayList<DirPos>();
        this.connections.add(new DirPos(this.xCoord, this.yCoord + 3, this.zCoord, net.minecraftforge.common.util.ForgeDirection.UP));
        this.connections.add(new DirPos(this.xCoord, this.yCoord - 3, this.zCoord, net.minecraftforge.common.util.ForgeDirection.DOWN));

        net.minecraft.util.Vec3 vec = net.minecraft.util.Vec3.createVectorHelper(5.75D, 0.0D, 0.0D);
        for (int i = 0; i < 16; i++) {
            vec.rotateAroundY((float) (Math.PI / 8));
            this.connections.add(new DirPos(
                this.xCoord + (int) vec.xCoord,
                this.yCoord + 3,
                this.zCoord + (int) vec.zCoord,
                net.minecraftforge.common.util.ForgeDirection.UP));
            this.connections.add(new DirPos(
                this.xCoord + (int) vec.xCoord,
                this.yCoord - 3,
                this.zCoord + (int) vec.zCoord,
                net.minecraftforge.common.util.ForgeDirection.DOWN));
        }

        return this.connections;
    }

    private void updateConnections() {
        for (DirPos pos : this.getConPos()) {
            SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
            SpaceFluidCompat.subscribe(
                this,
                this.tanks[0].getTankType(),
                this.worldObj,
                pos.getX(),
                pos.getY(),
                pos.getZ(),
                pos.getDir());
        }
    }

    // ------------------------------------------------------------------ 界面交互

    /**
     * 界面左下角的磁体开关（X5491 的 {@code handleButtonPacket}）。
     *
     * <p>
     * {@code id == 0} 是磁体开关；数值由 {@code AuxButtonPacket} 从客户端发过来，
     * 服务端翻转后立刻同步一次，客户端就能看到按钮/状态条变化。
     * </p>
     */
    @Override
    public void handleButtonPacket(int value, int id) {
        if (id == 0) {
            this.isOn = !this.isOn;
            this.markChanged();
            this.networkPackNT(64);
        }
    }

    // ------------------------------------------------------------------ 覆层 / 爆炸

    /** 3 号槽覆层的耐温；没插返回 0（= 有等离子就炸）。 */
    public int getShieldTemp() {
        ItemStack shield = this.slots[SLOT_SHIELD];
        if (shield == null || !(shield.getItem() instanceof ItemFusionShield)) {
            return 0;
        }
        return ((ItemFusionShield) shield.getItem()).maxTemp;
    }

    /**
     * 熔毁：先把整台机器拆掉（不掉材料），再放爆炸。
     *
     * <p>
     * X5491 是「把壳体还原成真实方块再炸」，效果等价但会先短暂出现一堆方块；
     * 这里直接按碰撞掩码清空再炸，观感和结果一致，也避免拆解过程中被别的线程读到半成品结构。
     * </p>
     */
    private void explode() {
        int coreX = this.xCoord;
        int coreY = this.yCoord;
        int coreZ = this.zCoord;

        BlockIterMachine.drop = false;
        com.hbm.blocks.BlockDummyable.safeRem = true;
        try {
            for (int iy = 0; iy < 5; iy++) {
                int l = iy > 2 ? 4 - iy : iy;
                for (int ix = 0; ix < 15; ix++) {
                    for (int iz = 0; iz < 15; iz++) {
                        if (TileEntityIterStruct.collisionMask[l][ix][iz] > 0) {
                            this.worldObj.setBlockToAir(coreX + ix - 7, coreY + iy - 2, coreZ + iz - 7);
                        }
                    }
                }
            }
        } finally {
            com.hbm.blocks.BlockDummyable.safeRem = false;
            BlockIterMachine.drop = true;
        }

        this.worldObj.newExplosion(
            null,
            coreX + 0.5D,
            coreY + 0.5D,
            coreZ + 0.5D,
            2.5F,
            this.plasma.getTankType() != Fluids.PLASMA_BF,
            true);
        HashUP.LOG.debug("[iter] reactor meltdown at {},{},{}", coreX, coreY, coreZ);
    }

    // ------------------------------------------------------------------ 增殖 / 副产物

    private void doBreederStuff() {
        if (this.plasma.getFill() <= 0) {
            this.progress = 0;
            return;
        }

        ItemStack in = this.slots[SLOT_BREED_IN];
        BreederRecipe out = BreederRecipes.getOutput(in);

        if (in != null && in.getItem() == ModItems.meteorite_sword_irradiated) {
            out = new BreederRecipe(new ItemStack(ModItems.meteorite_sword_fused), 1000);
        }
        if (in != null && in.getItem() == ModItems.meteorite_sword_fused) {
            out = new BreederRecipe(new ItemStack(ModItems.meteorite_sword_baleful), 4000);
        }
        if (out == null) {
            this.progress = 0;
            return;
        }

        ItemStack outSlot = this.slots[SLOT_BREED_OUT];
        if (outSlot != null && outSlot.stackSize >= outSlot.getMaxStackSize()) {
            this.progress = 0;
            return;
        }

        int flux = IterPlasmaData.flux(this.plasma.getTankType());
        if (out.flux > flux) {
            this.progress = 0;
            return;
        }

        this.progress++;
        if (this.progress > DURATION) {
            this.progress = 0;
            if (outSlot != null) {
                outSlot.stackSize++;
            } else {
                this.slots[SLOT_BREED_OUT] = out.output.copy();
            }
            this.slots[SLOT_BREED_IN].stackSize--;
            if (this.slots[SLOT_BREED_IN].stackSize <= 0) {
                this.slots[SLOT_BREED_IN] = null;
            }
            this.markDirty();
        }
    }

    private void produceByproduct(IterPlasmaData.Entry data) {
        ItemStack by = data.newByproduct();
        if (by == null) {
            return;
        }
        ItemStack slot = this.slots[SLOT_BYPRODUCT];
        if (slot == null) {
            this.slots[SLOT_BYPRODUCT] = by;
        } else if (slot.getItem() == by.getItem() && slot.getItemDamage() == by.getItemDamage()
            && slot.stackSize < slot.getMaxStackSize()) {
                slot.stackSize++;
            }
        this.markDirty();
    }

    // ------------------------------------------------------------------ 能量 / 流体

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

    /**
     * 只有冷却罐接受管道输入（照 X5491 的 {@code getReceivingTanks} 只返回 {@code tanks[0]}）。
     *
     * <p>
     * 等离子罐不能直接灌：它由等离子加热器压进来，或者用识别器先定好类型再由加热器输送。
     * 之前把 plasma 也算进接收罐，会导致管网把等离子往这个罐里硬塞。
     * </p>
     */
    @Override
    public FluidTank[] getReceivingTanks() {
        return new FluidTank[] { this.tanks[0] };
    }

    /**
     * 改冷却液类型（手持流体识别器潜行右键本体）。
     *
     * <p>
     * 换类型时把罐里剩的倒掉，避免两种液体混在一个罐里；{@code updateConnections()} 每 20 tick
     * 会用新的类型重新订阅管网，所以改完等一秒管道就能接上。
     * </p>
     */
    public void setCoolantType(FluidType type) {
        if (type == null || this.tanks[0].getTankType() == type) {
            return;
        }
        this.tanks[0].setTankType(type);
        this.tanks[0].setFill(0);
        this.markChanged();
        this.networkPackNT(64);
    }

    @Override
    public FluidTank[] getSendingTanks() {
        return new FluidTank[] { this.tanks[1] };
    }

    @Override
    public FluidTank[] getAllTanks() {
        return new FluidTank[] { this.tanks[0], this.plasma, this.tanks[1] };
    }

    // ------------------------------------------------------------------ 槽位

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (stack == null) {
            return false;
        }
        if (slot == SLOT_BREED_IN) {
            return BreederRecipes.getOutput(stack) != null || stack.getItem() == ModItems.meteorite_sword_irradiated
                || stack.getItem() == ModItems.meteorite_sword_fused;
        }
        if (slot == SLOT_SHIELD) {
            return stack.getItem() instanceof ItemFusionShield;
        }
        return slot == SLOT_BATTERY;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return new int[] { SLOT_BREED_IN, SLOT_BREED_OUT, SLOT_BYPRODUCT, SLOT_SHIELD };
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return slot == SLOT_BREED_OUT || slot == SLOT_BYPRODUCT;
    }

    // ------------------------------------------------------------------ 存档 / 同步

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.power = nbt.getLong("power");
        this.isOn = nbt.getBoolean("isOn");
        this.progress = nbt.getInteger("progress");
        this.totalRuntime = nbt.getLong("totalRuntime");
        for (int i = 0; i < this.tanks.length; i++) {
            this.tanks[i].readFromNBT(nbt, "t" + i);
        }
        this.plasma.readFromNBT(nbt, "plasma");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setLong("power", this.power);
        nbt.setBoolean("isOn", this.isOn);
        nbt.setInteger("progress", this.progress);
        nbt.setLong("totalRuntime", this.totalRuntime);
        for (int i = 0; i < this.tanks.length; i++) {
            this.tanks[i].writeToNBT(nbt, "t" + i);
        }
        this.plasma.writeToNBT(nbt, "plasma");
    }

    @Override
    public void serialize(ByteBuf buf) {
        super.serialize(buf);
        buf.writeBoolean(this.isOn);
        buf.writeLong(this.power);
        buf.writeInt(this.progress);
        this.tanks[0].serialize(buf);
        this.tanks[1].serialize(buf);
        this.plasma.serialize(buf);
        buf.writeInt(this.getBlanketMeta());
    }

    /**
     * 包层贴图编号（照 X5491：由 3 号槽的覆层决定，0 = 默认包层）。
     *
     * <p>
     * 只能在服务端算：{@code blanket} 字段是 {@code @SideOnly(CLIENT)}，专用服务器上会被剥掉。
     * </p>
     */
    private int getBlanketMeta() {
        ItemStack shield = this.slots[SLOT_SHIELD];
        if (shield == null) {
            return 0;
        }
        if (shield.getItem() == ModItems.fusion_shield_tungsten) {
            return 1;
        }
        if (shield.getItem() == ModItems.fusion_shield_desh) {
            return 2;
        }
        if (shield.getItem() == ModItems.fusion_shield_chlorophyte) {
            return 3;
        }
        if (shield.getItem() == ModItems.fusion_shield_vaporwave) {
            return 4;
        }
        return 0;
    }

    @Override
    public void deserialize(ByteBuf buf) {
        super.deserialize(buf);
        this.isOn = buf.readBoolean();
        this.power = buf.readLong();
        this.progress = buf.readInt();
        this.tanks[0].deserialize(buf);
        this.tanks[1].deserialize(buf);
        this.plasma.deserialize(buf);
        this.blanket = buf.readInt();
    }

    /** 供以后 GUI 用的近似值。 */
    public long getPowerScaled(long scale) {
        return this.power * scale / MAX_POWER;
    }

    public long getProgressScaled(long scale) {
        return this.progress * scale / DURATION;
    }

    private AxisAlignedBB renderBox;

    /** 模型有 15×5×15，不能用单方块包围盒剔，否则控制器一离开视锥整台机器就消失了。 */
    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        if (this.renderBox == null) {
            this.renderBox = AxisAlignedBB.getBoundingBox(
                this.xCoord + 0.5D - 8,
                this.yCoord + 0.5D - 3,
                this.zCoord + 0.5D - 8,
                this.xCoord + 0.5D + 8,
                this.yCoord + 0.5D + 3,
                this.zCoord + 0.5D + 8);
        }
        return this.renderBox;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 65536.0D;
    }

    /** 便于自检/调试：这台机器的碰撞体积是不是都填满了本体方块。 */
    public boolean structureValid() {
        for (int iy = 0; iy < 5; iy++) {
            int l = iy > 2 ? 4 - iy : iy;
            for (int ix = 0; ix < 15; ix++) {
                for (int iz = 0; iz < 15; iz++) {
                    if (TileEntityIterStruct.collisionMask[l][ix][iz] == 0) {
                        continue;
                    }
                    if (this.worldObj.getBlock(this.xCoord + ix - 7, this.yCoord + iy - 2, this.zCoord + iz - 7)
                        != IterContent.machine) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ EnergyControl

    /**
     * EnergyControl 的附加信息（X5491 的 {@code provideExtraInfo}，1:1）。
     *
     * <p>
     * {@link CompatEnergyControl#B_ACTIVE} 表示"真的在发等离子"（开机 + 罐里有货），
     * 后面两个是**每 mB 等离子**对应的耗水/产汽，和原版 {@code FusionRecipes.getSteamProduction}
     * 的口径一致（每 tick 的实际值还要 ×20）。没装 EnergyControl 时这个接口没人调，纯无副作用。
     * </p>
     */
    @Override
    public void provideExtraInfo(NBTTagCompound data) {
        data.setBoolean(CompatEnergyControl.B_ACTIVE, this.isOn && this.plasma.getFill() > 0);
        int output = IterPlasmaData.steamPerTick(this.plasma.getTankType());
        data.setDouble(CompatEnergyControl.D_CONSUMPTION_MB, output * 10);
        data.setDouble(CompatEnergyControl.D_OUTPUT_MB, output);
    }

    // ------------------------------------------------------------------ ROR（Redstone-over-Radio）

    @Override
    public String[] getFunctionInfo() {
        return new String[] {
            PREFIX_VALUE + "durability",
            PREFIX_VALUE + "durabilitypercent",
            PREFIX_FUNCTION + "toggle",
            PREFIX_FUNCTION + "switch" + NAME_SEPARATOR + "on/off",
        };
    }

    @Override
    public String provideRORValue(String name) {
        if ((PREFIX_VALUE + "durability").equals(name)) {
            return this.shieldDurability();
        }
        if ((PREFIX_VALUE + "durabilitypercent").equals(name)) {
            return this.shieldDurabilityPercent();
        }
        return null;
    }

    @Override
    public String runRORFunction(String name, String[] params) {
        if ((PREFIX_FUNCTION + "toggle").equals(name)) {
            this.isOn = !this.isOn;
            this.markChanged();
            return null;
        }

        if ((PREFIX_FUNCTION + "switch").equals(name) && params.length > 0) {
            if ("on".equals(params[0])) {
                this.isOn = true;
                this.markChanged();
                return null;
            }
            if ("off".equals(params[0])) {
                this.isOn = false;
                this.markChanged();
                return null;
            }
        }

        return null;
    }

    /** 覆层剩余耐久（没插覆层按 0，和原版一致）。 */
    private String shieldDurability() {
        ItemStack shield = this.slots[SLOT_SHIELD];
        if (shield != null && shield.getItem() instanceof ItemFusionShield) {
            ItemFusionShield item = (ItemFusionShield) shield.getItem();
            return "" + (item.maxDamage - ItemFusionShield.getShieldDamage(shield));
        }
        return "0";
    }

    /** 覆层剩余百分比。 */
    private String shieldDurabilityPercent() {
        ItemStack shield = this.slots[SLOT_SHIELD];
        if (shield != null && shield.getItem() instanceof ItemFusionShield) {
            ItemFusionShield item = (ItemFusionShield) shield.getItem();
            long left = item.maxDamage - ItemFusionShield.getShieldDamage(shield);
            return "" + (left * 100 / item.maxDamage);
        }
        return "0";
    }

    // ------------------------------------------------------------------ OpenComputers

    @Override
    @Optional.Method(modid = "OpenComputers")
    public String getComponentName() {
        return "ntm_fusion";
    }

    @Callback(direct = true)
    @Optional.Method(modid = "OpenComputers")
    public Object[] getEnergyInfo(Context context, Arguments args) {
        return new Object[] { this.getPower(), this.getMaxPower() };
    }

    @Callback(direct = true)
    @Optional.Method(modid = "OpenComputers")
    public Object[] isActive(Context context, Arguments args) {
        return new Object[] { this.isOn };
    }

    @Callback(direct = true, limit = 4)
    @Optional.Method(modid = "OpenComputers")
    public Object[] setActive(Context context, Arguments args) {
        this.isOn = args.checkBoolean(0);
        this.markChanged();
        return new Object[] {};
    }

    @Callback(direct = true)
    @Optional.Method(modid = "OpenComputers")
    public Object[] getFluid(Context context, Arguments args) {
        return new Object[] {
            this.tanks[0].getFill(), this.tanks[0].getMaxFill(),
            this.tanks[1].getFill(), this.tanks[1].getMaxFill(),
            this.plasma.getFill(), this.plasma.getMaxFill(), this.plasma.getTankType().getUnlocalizedName()
        };
    }

    @Callback(direct = true)
    @Optional.Method(modid = "OpenComputers")
    public Object[] getPlasmaTemp(Context context, Arguments args) {
        return new Object[] { this.plasma.getTankType().temperature };
    }

    @Callback(direct = true)
    @Optional.Method(modid = "OpenComputers")
    public Object[] getMaxTemp(Context context, Arguments args) {
        ItemStack shield = this.slots[SLOT_SHIELD];
        if (shield != null && shield.getItem() instanceof ItemFusionShield) {
            return new Object[] { ((ItemFusionShield) shield.getItem()).maxTemp };
        }
        return new Object[] { "N/A" };
    }

    @Callback(direct = true)
    @Optional.Method(modid = "OpenComputers")
    public Object[] getBlanketDamage(Context context, Arguments args) {
        ItemStack shield = this.slots[SLOT_SHIELD];
        if (shield != null && shield.getItem() instanceof ItemFusionShield) {
            return new Object[] { ItemFusionShield.getShieldDamage(shield),
                ((ItemFusionShield) shield.getItem()).maxDamage };
        }
        return new Object[] { "N/A", "N/A" };
    }

    @Override
    @Optional.Method(modid = "OpenComputers")
    public String[] methods() {
        return new String[] {
            "getEnergyInfo",
            "isActive",
            "setActive",
            "getFluid",
            "getPlasmaTemp",
            "getMaxTemp",
            "getBlanketDamage"
        };
    }

    @Override
    @Optional.Method(modid = "OpenComputers")
    public Object[] invoke(String method, Context context, Arguments args) throws Exception {
        switch (method) {
            case "getEnergyInfo":
                return this.getEnergyInfo(context, args);
            case "isActive":
                return this.isActive(context, args);
            case "setActive":
                return this.setActive(context, args);
            case "getFluid":
                return this.getFluid(context, args);
            case "getPlasmaTemp":
                return this.getPlasmaTemp(context, args);
            case "getMaxTemp":
                return this.getMaxTemp(context, args);
            case "getBlanketDamage":
                return this.getBlanketDamage(context, args);
            default:
                throw new NoSuchMethodException(method);
        }
    }
}
