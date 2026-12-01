package com.hbm.hashup.ror;

/**
 * 控制台状态的只读视图，给客户端 GUI 用。
 *
 * <p>
 * 为什么不直接引用 {@code TileEntityRBMKTerminal}：HBM 的 TE 实现了 OpenComputers 的接口，
 * 而本工程编译期没有 OC 的 API，只要 javac 需要解析它的继承链（字段声明、强制转换都会触发），
 * 就会报「无法访问 SimpleComponent」。所以跨类共享一律走这个模组自有接口。
 * </p>
 */
public interface RorTerminalView {

    /** 17 行历史，索引 0 是最新一条。 */
    String[] hashup$viewHistory();

    String hashup$viewChannel();

    String hashup$viewTarget();

    String hashup$viewPrev();

    boolean hashup$viewRecv();

    int hashup$viewX();

    int hashup$viewY();

    int hashup$viewZ();
}
