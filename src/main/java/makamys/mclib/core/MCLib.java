package makamys.mclib.core;

/**
 * 轻量占位实现：HBM-HashUP 内嵌 CoreTweaks/Neodymium 时不再依赖独立 MCLib mod。
 * 原版 MCLib.init() 仅做共享库初始化，这里以空实现满足调用点。
 */
public final class MCLib {
    private MCLib() {}

    public static void init() {
        // no-op：本工程不依赖 MCLib 的额外功能
    }
}
