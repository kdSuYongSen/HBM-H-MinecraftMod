// 手工编写（非反编译产物）：Space 生物的注册表。
//
// 上游把这些生物挂在 com/hbm/entity/EntityMappings 里，再统一走 ModEntityList.registerEntity()，
// 但那张表的 id 是自增的、且已经在使用的 id 不能复用 —— 本项目不能改本体那张表，
// 所以这里单独注册，id 从 700 起（本体那套是 0 起的连续表，700 之外不会撞）。
//
// 注册名沿用上游（entity_moon_cow / entity_tankbot …），因此语言键是
// entity.hbmhashup.<name>.name（FML 会自动给模组实体加 <modid>. 前缀）。
package com.hbm.hashup.space.content;

import com.hbm.hashup.HashUP;
import com.hbm.hashup.space.entity.mob.EntityBFAngel;
import com.hbm.hashup.space.entity.mob.EntityCreeperFlesh;
import com.hbm.hashup.space.entity.mob.EntityDepthSquid;
import com.hbm.hashup.space.entity.mob.EntityMoonCow;
import com.hbm.hashup.space.entity.mob.EntityScrapFish;
import com.hbm.hashup.space.entity.mob.EntityScutterfish;
import com.hbm.hashup.space.entity.mob.EntityScuttlecrab;
import com.hbm.hashup.space.entity.mob.EntitySifterEel;
import com.hbm.hashup.space.entity.mob.EntityTankbot;
import com.hbm.hashup.space.entity.mob.EntityWarBehemoth;
import com.hbm.hashup.space.entity.mob.siege.EntitySiegeUFO;

import cpw.mods.fml.common.registry.EntityRegistry;
import net.minecraft.entity.Entity;

/**
 * Space 新增生物（P5）。渲染绑定在 {@code SpaceClientContent}，刷怪项在各星球 biome 里。
 *
 * <p>不做刷怪蛋：1.7.10 的刷怪蛋要靠 {@code EntityList} 里的 egg 颜色表，本体的
 * {@code ModEntityList} 不对外开放，所以只能用 {@code /summon}。</p>
 */
public final class SpaceEntities {

    private static boolean registered;

    private SpaceEntities() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        // 水生（Laythe）
        reg(EntityScutterfish.class, "entity_scutterfish", 700, 64, 3);
        reg(EntityScrapFish.class, "entity_scrapfish", 701, 64, 3);
        reg(EntitySifterEel.class, "entity_siftereel", 702, 64, 3);
        reg(EntityDepthSquid.class, "entity_depthsquid", 703, 64, 3);
        reg(EntityScuttlecrab.class, "entity_scuttlecrab", 704, 64, 3);

        // 陆地
        reg(EntityMoonCow.class, "entity_moon_cow", 705, 80, 3);
        reg(EntityCreeperFlesh.class, "entity_mob_flesh_creeper", 706, 64, 3);
        reg(EntityTankbot.class, "entity_tankbot", 707, 128, 3);
        reg(EntityWarBehemoth.class, "entity_war_behemoth", 708, 128, 3);

        // 空中 / 入侵
        reg(EntityBFAngel.class, "entity_ntm_bfa", 709, 160, 2);
        reg(EntitySiegeUFO.class, "entity_meme_ufo", 710, 256, 2);
    }

    private static void reg(Class<? extends Entity> clazz, String name, int id, int range, int freq) {
        EntityRegistry.registerModEntity(clazz, name, id, HashUP.instance, range, freq, true);
    }
}
