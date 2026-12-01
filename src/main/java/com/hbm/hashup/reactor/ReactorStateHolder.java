package com.hbm.hashup.reactor;

/** 让同一继承链上的 Mixin 共享同一份指令状态（RBMK 基类 / 燃料棒）。 */
public interface ReactorStateHolder {

    ReactorCommandState hashup$getState();

    double hashup$getHeat();

    void hashup$setHeat(double heat);
}
