package com.hbm.hashup.audio;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALCcontext;
import org.lwjgl.openal.ALCdevice;

import com.hbm.hashup.HashUP;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 通过 OpenAL Soft 的 {@code ALC_SOFT_reopen_device} 扩展做<b>无缝</b>音频设备切换。
 *
 * <p>与 {@link SoundManager#reloadSoundSystem()} 不同，这个扩展不会销毁 device/context/source，
 * 只是把同一个 ALCdevice 的输出重定向到新设备名，因此<b>正在播放的音频会从断点继续</b>，
 * 不会出现"断一下再从头播"的撕裂感。
 *
 * <h3>为什么用反射调 JNA</h3>
 * LWJGL 2.9.4 只暴露了 {@code alcIsExtensionPresent}，<b>没有</b> {@code alcGetProcAddress}，
 * 拿不到扩展函数指针；而alcReopenDeviceSOFT不是 ALC1.0 标准函数，LWJGL 也没绑定。
 * 因此只能借助 JNA 按符号名解析。为了不让本 mod 对 JNA 产生硬编译依赖、且允许玩家
 * 环境里 JNA 缺失时优雅降级，这里全部走反射：JNA 在 classpath 里就用，否则返回
 * {@link Result#UNAVAILABLE} 让调用方回退到 SoundManager 重建路径。
 *
 * <h3>函数签名</h3>
 * <pre>
 * ALCboolean alcReopenDeviceSOFT(ALCdevice *device, const ALCchar *deviceName, const ALCint *attribs);
 * </pre>
 * deviceName 传 null 表示"重新打开系统当前默认设备"——这正是热插拔后需要的语义。
 */
@SideOnly(Side.CLIENT)
public final class AlcReopenSoft {

    /** 结果枚举，供上层决定是否需要降级重建。 */
    public enum Result {
        /** 无缝重开成功，不需要再动 SoundManager。 */
        SUCCESS,
        /** 扩展不存在 / 函数符号缺失 / JNA 不在 classpath——需要降级重建。 */
        UNAVAILABLE,
        /** 调用发生了异常，需要降级重建。 */
        FAILED
    }

    private static final String EXTENSION = "ALC_SOFT_reopen_device";
    private static final String FN_REOPEN = "alcReopenDeviceSOFT";

    /** 已确认可用的函数对象（com.sun.jna.Function），null 表示尚未探测或不可用。 */
    private static Object reopenFn;
    /** 探测是否已执行，避免每次设备抖动都去 Class.forName。 */
    private static boolean probed;
    /** 上次探测失败的原因，仅用于日志。 */
    private static String probeReason;

    private AlcReopenSoft() {}

    /**
     * 尝试把当前正在使用的 ALCdevice 无缝重开到新的（默认）音频设备。
     *
     * @param newDeviceName 新设备名；传 null 表示用系统当前默认设备（推荐）
     * @return 是否成功；false 时调用方必须回退到重建路径
     */
    public static Result tryReopen(String newDeviceName) {
        if (!probe()) return Result.UNAVAILABLE;

        try {
            long devicePtr = currentDevicePointer();
            if (devicePtr == 0L) {
                HashUP.LOG.warn("[audio] SOFT reopen: no current ALCdevice");
                return Result.FAILED;
            }

            // 构造 varargs：Function.invokeInt(Object[]) 需要 Object[]，
            // 指针用 Long（JNA 会按 native long 传递，64 位下与指针等宽）。
            Object[] args = new Object[3];
            args[0] = Long.valueOf(devicePtr);
            args[1] = newDeviceName; // null -> 系统默认设备；String -> JNA 自动转 char*
            args[2] = null;          // attribs 沿用原设备的属性

            Method invokeInt = reopenFn.getClass().getMethod("invokeInt", Object[].class);
            int ok = ((Integer) invokeInt.invoke(reopenFn, new Object[] { args })).intValue();
            if (ok == 1) {
                HashUP.LOG.info("[audio] ALC_SOFT_reopen_device: seamlessly moved to '{}'",
                    newDeviceName == null ? "<system default>" : newDeviceName);
                return Result.SUCCESS;
            }
            HashUP.LOG.warn("[audio] alcReopenDeviceSOFT returned false (ALC error 0x{})",
                Integer.toHexString(ALC10.alcGetError(currentDevice())));
            return Result.FAILED;
        } catch (Throwable t) {
            HashUP.LOG.warn("[audio] alcReopenDeviceSOFT invocation failed", t);
            return Result.FAILED;
        }
    }

    /** 扩展 + 函数符号 + JNA 是否都可用。只探测一次。 */
    private static boolean probe() {
        if (probed) return reopenFn != null;
        probed = true;

        try {
            ALCdevice device = currentDevice();
            if (device == null || !ALC10.alcIsExtensionPresent(device, EXTENSION)) {
                probeReason = "ALC_SOFT_reopen_device extension not present in this OpenAL implementation";
                HashUP.LOG.info("[audio] {}", probeReason);
                return false;
            }

            Class<?> nativeLibrary = Class.forName("com.sun.jna.NativeLibrary");
            String libName = System.getProperty("os.name", "").toLowerCase().contains("win")
                ? "OpenAL32" : "openal";
            Object library = nativeLibrary.getMethod("getInstance", String.class).invoke(null, libName);
            Object fn = nativeLibrary.getMethod("getFunction", String.class).invoke(library, FN_REOPEN);
            if (fn == null) {
                probeReason = "JNA could not resolve symbol " + FN_REOPEN;
                return false;
            }

            // 关键校验：JNA 加载的 OpenAL 必须与 LWJGL 用的是同一份 native 库。
            // 否则 device/context 指针跨库无效，强行调用会崩溃 JVM。
            // 用两边拿到的 alcGetCurrentContext 指针比对来确认同源。
            if (!sameLibrary(nativeLibrary, library)) {
                probeReason = "JNA loaded a different OpenAL instance than LWJGL; refusing SOFT reopen";
                HashUP.LOG.info("[audio] {}", probeReason);
                return false;
            }

            reopenFn = fn;
            HashUP.LOG.info("[audio] JNA found {}, seamless device switching enabled", FN_REOPEN);
            return true;
        } catch (Throwable t) {
            probeReason = "JNA not available or probing failed: " + t.getClass().getSimpleName();
            HashUP.LOG.info("[audio] {}", probeReason);
            return false;
        }
    }

    /**
     * 确认 JNA 解析出的 OpenAL 与 LWJGL 用的是同一份 native 库。
     *
     * <p>做法：JNA 侧调无参的 {@code alcGetCurrentContext()} 拿 Pointer，转成长整型地址；
     * LWJGL 侧通过反射读 {@code ALCcontext.context} 字段。两者相同才说明是同一份库。
     */
    private static boolean sameLibrary(Class<?> nativeLibrary, Object library) throws Exception {
        ALCcontext lwjglCtx = ALC10.alcGetCurrentContext();
        if (lwjglCtx == null) {
            // 探测时通常还没有 context（preInit 阶段），跳过此项校验
            return true;
        }
        Field ctxField = ALCcontext.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        long lwjglPtr = ctxField.getLong(lwjglCtx);

        Object getCtxFn = nativeLibrary.getMethod("getFunction", String.class)
            .invoke(library, "alcGetCurrentContext");
        Method invokePointer = getCtxFn.getClass().getMethod("invokePointer", Object[].class);
        Object ptr = invokePointer.invoke(getCtxFn, new Object[] { new Object[0] });
        if (ptr == null) return false;

        Class<?> pointerClass = Class.forName("com.sun.jna.Pointer");
        Method nativeValue = pointerClass.getMethod("nativeValue", pointerClass);
        long jnaPtr = ((Long) nativeValue.invoke(null, ptr)).longValue();
        HashUP.LOG.info("[audio] OpenAL context pointer: LWJGL=0x{} JNA=0x{}",
            Long.toHexString(lwjglPtr), Long.toHexString(jnaPtr));
        return lwjglPtr == jnaPtr;
    }

    /** 当前 context 关联的 ALCdevice（{@code alcGetContextsDevice}）。 */
    private static ALCdevice currentDevice() {
        try {
            ALCcontext ctx = ALC10.alcGetCurrentContext();
            return ctx == null ? null : ALC10.alcGetContextsDevice(ctx);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * 取 ALCdevice 的 native 指针。LWJGL 2 把句柄存在包级私有字段 {@code device} 里，
     * 这里用反射读，避免依赖任何混淆名。
     */
    private static long currentDevicePointer() {
        ALCdevice device = currentDevice();
        if (device == null) return 0L;
        try {
            Field f = ALCdevice.class.getDeclaredField("device");
            f.setAccessible(true);
            return f.getLong(device);
        } catch (Throwable t) {
            HashUP.LOG.warn("[audio] could not read ALCdevice pointer", t);
            return 0L;
        }
    }
}
