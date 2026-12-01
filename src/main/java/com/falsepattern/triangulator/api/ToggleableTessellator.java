package com.falsepattern.triangulator.api;

/**
 * 占位接口：对应可选 mod Triangulator 的 API。
 * HBM-HashUP 未安装该 mod 时，Neodymium 的 Loader.isModLoaded("triangulator") 为 false，
 * 不会走到强转调用点；此接口仅用于让源码通过编译。
 */
public interface ToggleableTessellator {
    void disableTriangulator();
}
