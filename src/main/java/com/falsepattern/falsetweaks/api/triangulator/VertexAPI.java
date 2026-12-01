package com.falsepattern.falsetweaks.api.triangulator;

/** 占位类：对应可选 mod FalseTweaks 的 VertexAPI（仅编译期需要）。 */
public final class VertexAPI {
    private VertexAPI() {}
    public static int recomputeVertexInfo(int vertexSize, int padding) {
        return vertexSize * 4;
    }
}
