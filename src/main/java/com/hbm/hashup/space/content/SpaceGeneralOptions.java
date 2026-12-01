// 手工编写（非反编译产物）：Space 往 HBM 的 GeneralConfig 里新增的开关。
// 主分支的 GeneralConfig 没有这些字段，不能改本体，所以单独放一份，成员映射会把
// GeneralConfig.xxx 指到这里（见 tools/space_member_index.txt）。
package com.hbm.hashup.space.content;

import com.hbm.config.CommonConfig;

import net.minecraftforge.common.config.Configuration;

/**
 * Space 新增的通用开关。
 *
 * <p>字段名与默认值逐条对应 HBM: Space 1.0.27_X5645_H261 的 {@code com.hbm.config.GeneralConfig}。
 * 移植代码里出现 {@code GeneralConfig.enableHardcoreDarkness} 之类时，会自动指向这里。</p>
 */
public final class SpaceGeneralOptions {

    /** 天体维度是否启用硬核黑暗（无光照即全黑）。 */
    public static boolean enableHardcoreDarkness = false;

    /** 大气是否在独立线程里更新。 */
    public static boolean enableThreadedAtmospheres = true;

    /** 反射器兼容模式。 */
    public static boolean enableReflectorCompat = false;

    /** LBSM 全量 schrabidium 模式。 */
    public static boolean enableLBSMFullSchrab = true;

    /** LBSM 中子净化模式。 */
    public static boolean enableLBSMNeutronDecon = true;

    /** 允许「亵渎」内容。 */
    public static boolean enableSacrilege = false;

    private SpaceGeneralOptions() {}

    public static void loadFromConfig(Configuration config) {
        String cat = "01_general";
        enableHardcoreDarkness = CommonConfig.createConfigBool(
            config, cat, "1.95_enableHardcoreDarkness", "Should celestial bodies be pitch black without light?", enableHardcoreDarkness);
        enableThreadedAtmospheres = CommonConfig.createConfigBool(
            config, cat, "1.96_enableThreadedAtmospheres", "Should atmosphere updates run on their own thread?", enableThreadedAtmospheres);
        enableReflectorCompat = CommonConfig.createConfigBool(
            config, cat, "1.97_enableReflectorCompat", "Enable reflector compatibility mode", enableReflectorCompat);
        enableLBSMFullSchrab = CommonConfig.createConfigBool(
            config, cat, "1.98_enableLBSMFullSchrab", "Enable full schrabidium LBSM mode", enableLBSMFullSchrab);
        enableLBSMNeutronDecon = CommonConfig.createConfigBool(
            config, cat, "1.99_enableLBSMNeutronDecon", "Enable neutron decontamination in LBSM", enableLBSMNeutronDecon);
        enableSacrilege = CommonConfig.createConfigBool(
            config, cat, "1.100_enableSacrilege", "Enable sacrilege content", enableSacrilege);
    }
}
