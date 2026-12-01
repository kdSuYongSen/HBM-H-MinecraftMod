// 手工编写（非反编译产物）：Space 内容的统一注册入口。
package com.hbm.hashup.space.content;

/**
 * Space 内容的注册入口。
 *
 * <p>顺序：流体 → 方块 → 物品 → 火箭部件。流体必须先注册，机器的储罐在构造时就会按类型取流体。</p>
 */
public final class SpaceContent {

    private static boolean registered;

    private SpaceContent() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        SpaceFluids.register();
        SpaceBlocks.register();
        SpacePlanetBlocks.register();
        SpaceMachineBlocks.register();
        SpaceItems.register();
        SpaceMiscItems.register();
        SpaceMissileParts.register();
    }
}
