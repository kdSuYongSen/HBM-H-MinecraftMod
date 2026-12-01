package com.hbm.hashup.mixin.ror;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.hashup.ror.RorEnvelope;
import com.hbm.tileentity.network.TileEntityRadioTorchController;

import api.hbm.redstoneoverradio.IRORInteractive;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * 让无线电红石控制器认识封套报文 {@code [时间][目标][上一条]:"内容"}。
 *
 * <p>
 * 控制器原本把收到的字符串直接当 {@code 名字!参数} 解析；这里在解析之前先看它是不是封套：
 * </p>
 * <ul>
 *   <li>不是封套（裸报文）→ 保持原版行为，一行不动；</li>
 *   <li>是封套且目标匹配自己贴着的那个方块（或目标为 {@code *}）→ 把 {@code 内容} 拆出来正常派发；</li>
 *   <li>是封套但目标不是自己 → 派发一个不存在的指令名，等于静默忽略。</li>
 * </ul>
 *
 * <p>
 * 实现上重定向 {@code IRORInteractive.getCommand/getParams} 这两个<b>静态</b>接口方法
 * （静态调用的重定向处理器也必须是静态的，这样既不用碰 {@code runRORFunction} 的接收者签名，
 * 也不用在处理器里引用 OpenComputers 的类型）。目标坐标在 tick 开头记进静态字段，
 * 因为控制器的 tick 是服务端单线程逐个跑的，不会串台。
 * </p>
 */
@Mixin(value = TileEntityRadioTorchController.class)
public abstract class MixinRadioTorchController {

    /** 控制器所连接方块的坐标（tick 开头刷新）。 */
    @Unique
    private static int hashup$targetX;
    @Unique
    private static int hashup$targetY;
    @Unique
    private static int hashup$targetZ;
    /** getCommand 阶段解出来的载荷，交给紧接着的 getParams 消费。 */
    @Unique
    private static String hashup$unwrapped;

    @Unique
    private static final String HASHUP_IGNORED = "hashup$ignored";

    @Inject(method = "updateEntity", at = @At("HEAD"), require = 0)
    private void hashup$stashTargetPos(CallbackInfo ci) {
        TileEntity self = (TileEntity) (Object) this;
        ForgeDirection dir = ForgeDirection.getOrientation(self.getBlockMetadata())
            .getOpposite();
        hashup$targetX = self.xCoord + dir.offsetX;
        hashup$targetY = self.yCoord + dir.offsetY;
        hashup$targetZ = self.zCoord + dir.offsetZ;
        hashup$unwrapped = null;
    }

    @Redirect(
        method = "updateEntity",
        at = @At(
            value = "INVOKE",
            target = "Lapi/hbm/redstoneoverradio/IRORInteractive;getCommand(Ljava/lang/String;)Ljava/lang/String;"),
        require = 0)
    private static String hashup$unwrapCommand(String rec) {
        RorEnvelope envelope = RorEnvelope.tryParse(rec);
        if (envelope == null) {
            hashup$unwrapped = null;
            return IRORInteractive.getCommand(rec);
        }
        if (!envelope.matches(hashup$targetX, hashup$targetY, hashup$targetZ)) {
            hashup$unwrapped = null;
            return HASHUP_IGNORED; // 不是发给这个方块的
        }
        hashup$unwrapped = envelope.content;
        return IRORInteractive.getCommand(envelope.content);
    }

    @Redirect(
        method = "updateEntity",
        at = @At(
            value = "INVOKE",
            target = "Lapi/hbm/redstoneoverradio/IRORInteractive;getParams(Ljava/lang/String;)[Ljava/lang/String;"),
        require = 0)
    private static String[] hashup$unwrapParams(String rec) {
        String payload = hashup$unwrapped;
        hashup$unwrapped = null;
        return IRORInteractive.getParams(payload != null ? payload : rec);
    }
}
