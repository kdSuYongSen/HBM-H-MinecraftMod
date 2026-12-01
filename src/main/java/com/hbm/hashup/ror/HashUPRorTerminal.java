package com.hbm.hashup.ror;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * 由 {@code MixinRBMKTerminal}（挂原版方法的那一半）转交给
 * {@code MixinRBMKTerminalControl}（挂模组方法、持有状态的那一半）的入口。
 *
 * <p>
 * 拆成两个 Mixin 是因为注解处理器不允许在 {@code remap = true} 的类里写模组自有方法名
 * （{@code eval} / {@code getFunctionInfo}），而原版方法（{@code updateEntity} / {@code readFromNBT}）
 * 又必须靠 refmap 才能同时兼容开发环境和生产环境。两边通过这个接口对接，状态只放在一边。
 * </p>
 */
public interface HashUPRorTerminal {

    /** 每个服务端 tick 调一次：记录坐标、监听频道、必要时中继。 */
    void hashup$rorTick(World world, int x, int y, int z);

    void hashup$rorReadFromNBT(NBTTagCompound nbt);

    void hashup$rorWriteToNBT(NBTTagCompound nbt);
}
