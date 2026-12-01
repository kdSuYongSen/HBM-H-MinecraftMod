package com.hbm.hashup.legacy.fusion;

/**
 * 聚变堆自定义渲染器的 ID 存放处。
 *
 * <p>
 * 方块（通用侧的 {@link BlockLegacyFusionPlasma}）需要 {@code getRenderType()} 的返回值，
 * 但渲染器本身是客户端类（{@code ISimpleBlockRenderingHandler}），服务端不能引用。
 * 所以这里只放一个纯 int：客户端初始化时把 {@code RenderingRegistry.getNextAvailableRenderId()}
 * 写进来，服务端读到的始终是 -1（走原版渲染，反正服务端不渲染）。
 * </p>
 */
public final class FusionRenderIds {

    /** 等离子方块的自定义渲染器 ID；-1 表示未注册（客户端还没初始化）。 */
    public static int plasma = -1;

    private FusionRenderIds() {}
}
