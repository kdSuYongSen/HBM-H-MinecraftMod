package com.hbm.hashup.legacy;

/**
 * 一台历史机器的静态定义。
 *
 * <p>所有数据都来自 1.0.27_X2936 的 jar：显示名取自 {@code en_US.lang} 的 {@code tile.*.name}，
 * 贴图取自 {@code assets/hbm/textures/blocks/}。</p>
 */
public final class LegacyMachineDef {

    /** 注册名后缀（完整注册名为 {@code hbmhashup:legacy_<id>}）。 */
    public final String id;
    /** 贴图文件名（不含扩展名），位于 {@code assets/hbmhashup/textures/blocks/legacy/}。 */
    public final String texture;
    /** 旧版英文显示名。 */
    public final String displayName;
    public final LegacyMachineKind kind;
    public final LegacyRecipeMode mode;
    /** 输入槽数量（CRAFT 模式固定为 9；发电机按燃料/水/升级槽自动扩展）。 */
    public int inputSlots;
    /** 内部储能上限（HE）。 */
    public final int capacity;
    /** 每 tick 耗电（HE）。 */
    public final int consumption;
    /** 加工一次的 tick 数。 */
    public final int processTicks;
    /** 发电机每 tick 发电量（HE）。 */
    public final int generation;
    public final float hardness;
    public final float resistance;
    /** 合成材料档次：0 = 结构件，1 = 钢，2 = 钛。 */
    public final int tier;
    /** 发光等级（0–15）。 */
    public final int light;

    /** 发电机的燃料槽（默认 0）。 */
    public int fuelSlot = 0;
    /** 升级槽（涡轮风扇的加力升级），-1 表示没有。 */
    public int upgradeSlot = -1;
    /** 水容器槽（煤发电机），-1 表示不需要水。 */
    public int waterSlot = -1;

    private LegacyMachineDef(String id, String texture, String displayName, LegacyMachineKind kind,
        LegacyRecipeMode mode, int inputSlots, int capacity, int consumption, int processTicks, int generation,
        float hardness, float resistance, int tier, int light) {
        this.id = id;
        this.texture = texture;
        this.displayName = displayName;
        this.kind = kind;
        this.mode = mode;
        this.inputSlots = inputSlots;
        this.capacity = capacity;
        this.consumption = consumption;
        this.processTicks = processTicks;
        this.generation = generation;
        this.hardness = hardness;
        this.resistance = resistance;
        this.tier = tier;
        this.light = light;
    }

    /** 加工机。 */
    public static LegacyMachineDef processor(String id, String texture, String name, LegacyRecipeMode mode,
        int inputSlots, int capacity, int consumption, int processTicks, float hardness, float resistance, int tier) {
        return new LegacyMachineDef(
            id,
            texture,
            name,
            LegacyMachineKind.PROCESSOR,
            mode,
            mode == LegacyRecipeMode.CRAFT ? 9 : Math.max(1, inputSlots),
            capacity,
            consumption,
            processTicks,
            0,
            hardness,
            resistance,
            tier,
            0);
    }

    /** 燃料发电机。 */
    public static LegacyMachineDef generator(String id, String texture, String name, int capacity, int generation,
        float hardness, float resistance, int tier) {
        return new LegacyMachineDef(
            id,
            texture,
            name,
            LegacyMachineKind.GENERATOR,
            LegacyRecipeMode.NONE,
            1,
            capacity,
            0,
            0,
            generation,
            hardness,
            resistance,
            tier,
            0);
    }

    /** 太阳能发电机。 */
    public static LegacyMachineDef solar(String id, String texture, String name, int capacity, int generation,
        float hardness, float resistance, int tier) {
        return new LegacyMachineDef(
            id,
            texture,
            name,
            LegacyMachineKind.SOLAR,
            LegacyRecipeMode.NONE,
            0,
            capacity,
            0,
            0,
            generation,
            hardness,
            resistance,
            tier,
            0);
    }

    /** 纯容器机。 */
    public static LegacyMachineDef storage(String id, String texture, String name, int slots, float hardness,
        float resistance, int tier) {
        return new LegacyMachineDef(
            id,
            texture,
            name,
            LegacyMachineKind.STORAGE,
            LegacyRecipeMode.NONE,
            Math.max(1, slots),
            0,
            0,
            0,
            0,
            hardness,
            resistance,
            tier,
            0);
    }

    /** 反应堆结构件（舱门/端口）：有 TE、无 GUI，可转发指令。 */
    public static LegacyMachineDef reactorPart(String id, String texture, String name, float hardness,
        float resistance) {
        return new LegacyMachineDef(
            id,
            texture,
            name,
            LegacyMachineKind.REACTOR_PART,
            LegacyRecipeMode.NONE,
            0,
            0,
            0,
            0,
            0,
            hardness,
            resistance,
            0,
            0);
    }

    /** 结构/装饰方块（无 TE 逻辑、无 GUI）。 */
    public static LegacyMachineDef structure(String id, String texture, String name, float hardness,
        float resistance) {
        return new LegacyMachineDef(
            id,
            texture,
            name,
            LegacyMachineKind.STRUCTURE,
            LegacyRecipeMode.NONE,
            0,
            0,
            0,
            0,
            0,
            hardness,
            resistance,
            0,
            0);
    }

    /** 配置特殊槽位：fuel 燃料槽、upgrade 升级槽、water 水容器槽（-1 表示无）。 */
    public LegacyMachineDef withSlots(int fuel, int upgrade, int water) {
        this.fuelSlot = fuel;
        this.upgradeSlot = upgrade;
        this.waterSlot = water;
        // 槽位索引可能超出工厂默认的 inputSlots（发电机默认只有 1 个），这里同步扩到最大索引 + 1
        this.inputSlots = Math.max(this.inputSlots, Math.max(fuel, Math.max(upgrade, water)) + 1);
        return this;
    }

    public boolean hasGui() {
        return kind != LegacyMachineKind.STRUCTURE && kind != LegacyMachineKind.REACTOR_PART;
    }

    @Override
    public String toString() {
        return id;
    }
}
