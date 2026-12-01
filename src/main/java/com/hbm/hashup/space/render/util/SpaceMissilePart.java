// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/util/MissilePart.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.util;

import com.hbm.items.ModItems;
import com.hbm.hashup.space.items.weapon.SpaceItemCustomMissilePart;
import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.render.entity.rocket.part.RenderDropPod;
import com.hbm.hashup.space.render.entity.rocket.part.RenderRocketPart;
import java.util.HashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import com.hbm.hashup.space.content.SpaceItems;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMissileParts;

public class SpaceMissilePart {
   public static HashMap<Integer, SpaceMissilePart> parts = new HashMap<>();
   public SpaceItemCustomMissilePart part;
   public SpaceItemCustomMissilePart.PartType type;
   public double height;
   public double guiheight;
   public IModelCustom model;
   public IModelCustom deployedModel;
   public IModelCustom shroudModel;
   public ResourceLocation texture;
   public boolean renderInventoryModel = true;
   public RenderRocketPart renderer;

   private SpaceMissilePart(Item item, SpaceItemCustomMissilePart.PartType type, double height, double guiheight, IModelCustom model, ResourceLocation texture) {
      this.part = (SpaceItemCustomMissilePart)item;
      this.type = type;
      this.height = height;
      this.guiheight = guiheight;
      this.model = model;
      this.texture = texture;
   }

   private SpaceMissilePart withDeployed(IModelCustom deployedModel) {
      this.deployedModel = deployedModel;
      return this;
   }

   private SpaceMissilePart withShroud(IModelCustom shroudModel) {
      this.shroudModel = shroudModel;
      return this;
   }

   private SpaceMissilePart withRenderer(RenderRocketPart renderer) {
      this.renderer = renderer;
      return this;
   }

   private SpaceMissilePart hideInventoryModel() {
      this.renderInventoryModel = false;
      return this;
   }

   public IModelCustom getModel(boolean deployed) {
      return deployed && this.deployedModel != null ? this.deployedModel : this.model;
   }

   public IModelCustom getShroud() {
      return this.shroudModel != null ? this.shroudModel : this.model;
   }

   public static void registerAllParts() {
      parts.clear();
      registerPart(
         ModItems.mp_thruster_10_kerosene,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         1.0,
         1.0,
         ResourceManager.mp_t_10_kerosene,
         ResourceManager.mp_t_10_kerosene_tex
      );
      registerPart(
         ModItems.mp_thruster_10_solid, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0, ResourceManager.mp_t_10_solid, ResourceManager.mp_t_10_solid_tex
      );
      registerPart(
         SpaceMissileParts.mp_thruster_10_hydrazine, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0, ResourceManager.mp_t_10_solid, ResourceManager.mp_t_10_solid_tex
      );
      registerPart(
         ModItems.mp_thruster_10_xenon, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0, ResourceManager.mp_t_10_xenon, ResourceManager.mp_t_10_xenon_tex
      );
      registerPart(
         SpaceMissileParts.mp_thruster_10_hydrazine, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0, ResourceManager.mp_t_10_solid, ResourceManager.mp_t_10_solid_tex
      );
      registerPart(
         ModItems.mp_thruster_15_kerosene,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         1.5,
         1.5,
         ResourceManager.mp_t_15_kerosene,
         ResourceManager.mp_t_15_kerosene_tex
      );
      registerPart(
         ModItems.mp_thruster_15_kerosene_dual,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         1.0,
         1.5,
         ResourceManager.mp_t_15_kerosene_dual,
         ResourceManager.mp_t_15_kerosene_dual_tex
      );
      registerPart(
         ModItems.mp_thruster_15_kerosene_triple,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         1.0,
         1.5,
         ResourceManager.mp_t_15_kerosene_triple,
         ResourceManager.mp_t_15_kerosene_dual_tex
      );
      registerPart(
         ModItems.mp_thruster_15_solid, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0, ResourceManager.mp_t_15_solid, ResourceManager.mp_t_15_solid_tex
      );
      registerPart(
         ModItems.mp_thruster_15_solid_hexdecuple,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         0.5,
         1.0,
         ResourceManager.mp_t_15_solid_hexdecuple,
         ResourceManager.mp_t_15_solid_hexdecuple_tex
      );
      registerPart(
         ModItems.mp_thruster_15_hydrogen,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         1.5,
         1.5,
         ResourceManager.mp_t_15_kerosene,
         ResourceManager.mp_t_15_hydrogen_tex
      );
      registerPart(
         ModItems.mp_thruster_15_hydrogen_dual,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         1.0,
         1.5,
         ResourceManager.mp_t_15_kerosene_dual,
         ResourceManager.mp_t_15_hydrogen_dual_tex
      );
      registerPart(
         ModItems.mp_thruster_15_balefire_short,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         2.0,
         2.0,
         ResourceManager.mp_t_15_balefire_short,
         ResourceManager.mp_t_15_balefire_short_tex
      );
      registerPart(
         ModItems.mp_thruster_15_balefire,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         3.0,
         2.5,
         ResourceManager.mp_t_15_balefire,
         ResourceManager.mp_t_15_balefire_tex
      );
      registerPart(
         ModItems.mp_thruster_15_balefire_large,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         3.0,
         2.5,
         ResourceManager.mp_t_15_balefire_large,
         ResourceManager.mp_t_15_balefire_large_tex
      );
      registerPart(
         ModItems.mp_thruster_15_balefire_large_rad,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         3.0,
         2.5,
         ResourceManager.mp_t_15_balefire_large,
         ResourceManager.mp_t_15_balefire_large_rad_tex
      );
      registerPart(
         ModItems.mp_thruster_20_kerosene,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         2.0,
         2.0,
         ResourceManager.mp_t_20_kerosene,
         ResourceManager.mp_t_20_kerosene_tex
      );
      registerPart(
         ModItems.mp_thruster_20_kerosene_dual,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         2.0,
         2.0,
         ResourceManager.mp_t_20_kerosene_dual,
         ResourceManager.mp_t_20_kerosene_dual_tex
      );
      registerPart(
         ModItems.mp_thruster_20_kerosene_triple,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         2.0,
         2.0,
         ResourceManager.mp_t_20_kerosene_triple,
         ResourceManager.mp_t_20_kerosene_dual_tex
      );
      registerPart(
         SpaceMissileParts.mp_thruster_20_methalox,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         2.0,
         2.0,
         ResourceManager.mp_t_20_kerosene,
         SpaceResources.mp_t_20_methalox_tex
      );
      registerPart(
         SpaceMissileParts.mp_thruster_20_methalox_dual,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         2.0,
         2.0,
         ResourceManager.mp_t_20_kerosene_dual,
         SpaceResources.mp_t_20_methalox_dual_tex
      );
      registerPart(
         SpaceMissileParts.mp_thruster_20_methalox_triple,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         2.0,
         2.0,
         ResourceManager.mp_t_20_kerosene_triple,
         SpaceResources.mp_t_20_methalox_dual_tex
      );
      registerPart(
         SpaceMissileParts.mp_thruster_20_hydrogen,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         2.0,
         2.0,
         ResourceManager.mp_t_20_kerosene,
         SpaceResources.mp_t_20_hydrogen_tex
      );
      registerPart(
         SpaceMissileParts.mp_thruster_20_hydrogen_dual,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         2.0,
         2.0,
         ResourceManager.mp_t_20_kerosene_dual,
         SpaceResources.mp_t_20_hydrogen_dual_tex
      );
      registerPart(
         SpaceMissileParts.mp_thruster_20_hydrogen_triple,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         2.0,
         2.0,
         ResourceManager.mp_t_20_kerosene_triple,
         SpaceResources.mp_t_20_hydrogen_dual_tex
      );
      registerPart(
         ModItems.mp_thruster_20_solid, SpaceItemCustomMissilePart.PartType.THRUSTER, 1.0, 1.75, ResourceManager.mp_t_20_solid, ResourceManager.mp_t_20_solid_tex
      );
      registerPart(
         ModItems.mp_thruster_20_solid_multi,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         0.5,
         1.5,
         ResourceManager.mp_t_20_solid_multi,
         ResourceManager.mp_t_20_solid_multi_tex
      );
      registerPart(
         ModItems.mp_thruster_20_solid_multier,
         SpaceItemCustomMissilePart.PartType.THRUSTER,
         0.5,
         1.5,
         ResourceManager.mp_t_20_solid_multi,
         ResourceManager.mp_t_20_solid_multier_tex
      );
      registerPart(
         SpaceMissileParts.mp_thruster_20_hydrazine, SpaceItemCustomMissilePart.PartType.THRUSTER, 3.0, 2.5, SpaceResources.mp_t_20_azide, SpaceResources.mp_t_20_azide_tex
      );
      registerPart(ModItems.mp_stability_10_flat, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 2.0, ResourceManager.mp_s_10_flat, ResourceManager.mp_s_10_flat_tex);
      registerPart(
         ModItems.mp_stability_10_cruise, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 3.0, ResourceManager.mp_s_10_cruise, ResourceManager.mp_s_10_cruise_tex
      );
      registerPart(
         ModItems.mp_stability_10_space, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 2.0, ResourceManager.mp_s_10_space, ResourceManager.mp_s_10_space_tex
      );
      registerPart(ModItems.mp_stability_15_flat, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 3.0, ResourceManager.mp_s_15_flat, ResourceManager.mp_s_15_flat_tex);
      registerPart(ModItems.mp_stability_15_thin, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 3.0, ResourceManager.mp_s_15_thin, ResourceManager.mp_s_15_thin_tex);
      registerPart(
         ModItems.mp_stability_15_soyuz, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 3.0, ResourceManager.mp_s_15_soyuz, ResourceManager.mp_s_15_soyuz_tex
      );
      registerPart(ModItems.mp_stability_20_flat, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 3.0, ResourceManager.mp_s_20, ResourceManager.universal);
      registerPart(SpaceMissileParts.rp_legs_20, SpaceItemCustomMissilePart.PartType.FINS, 2.4, 3.0, SpaceResources.rp_s_20_leggy, ResourceManager.universal)
         .withDeployed(SpaceResources.rp_s_20_leggy_deployed);
      registerPart(
         ModItems.mp_fuselage_10_kerosene,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_kerosene_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_kerosene_camo,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_kerosene_camo_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_kerosene_desert,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_kerosene_desert_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_kerosene_sky,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_kerosene_sky_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_kerosene_insulation,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_kerosene_insulation_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_kerosene_flames,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_kerosene_flames_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_kerosene_sleek,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_kerosene_sleek_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_kerosene_metal,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_kerosene_metal_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_kerosene_taint,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_kerosene_taint_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_solid, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0, ResourceManager.mp_f_10_kerosene, ResourceManager.mp_f_10_solid_tex
      );
      registerPart(
         SpaceMissileParts.mp_fuselage_10_hydrazine,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         SpaceResources.mp_f_10_hydrazine_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_solid_flames,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_solid_flames_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_solid_insulation,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_solid_insulation_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_solid_sleek,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_solid_sleek_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_solid_soviet_glory,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_solid_soviet_glory_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_solid_cathedral,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_solid_cathedral_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_solid_moonlit,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_solid_moonlit_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_solid_battery,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_solid_battery_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_solid_duracell,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_solid_duracell_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_xenon, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0, ResourceManager.mp_f_10_kerosene, ResourceManager.mp_f_10_xenon_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_xenon_bhole,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         4.0,
         3.0,
         ResourceManager.mp_f_10_kerosene,
         ResourceManager.mp_f_10_xenon_bhole_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene_camo,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_camo_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene_desert,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_desert_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene_sky,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_sky_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene_flames,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_flames_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene_insulation,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_insulation_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene_sleek,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_sleek_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene_metal,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_metal_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene_dash,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_dash_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene_taint,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_taint_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_kerosene_vap,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_kerosene_vap_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_solid,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_solid_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_solid_flames,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_solid_flames_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_solid_insulation,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_solid_insulation_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_solid_sleek,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_solid_sleek_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_solid_soviet_glory,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_solid_soviet_glory_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_solid_bullet,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_solid_bullet_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_long_solid_silvermoonlight,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         7.0,
         5.0,
         ResourceManager.mp_f_10_long_kerosene,
         ResourceManager.mp_f_10_long_solid_silvermoonlight_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_15_kerosene,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         9.0,
         5.5,
         ResourceManager.mp_f_10_15_kerosene,
         ResourceManager.mp_f_10_15_kerosene_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_15_solid,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         9.0,
         5.5,
         ResourceManager.mp_f_10_15_kerosene,
         ResourceManager.mp_f_10_15_solid_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_15_hydrogen,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         9.0,
         5.5,
         ResourceManager.mp_f_10_15_kerosene,
         ResourceManager.mp_f_10_15_hydrogen_tex
      );
      registerPart(
         ModItems.mp_fuselage_10_15_balefire,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         9.0,
         5.5,
         ResourceManager.mp_f_10_15_kerosene,
         ResourceManager.mp_f_10_15_balefire_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_camo,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_camo_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_desert,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_desert_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_sky,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_sky_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_insulation,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_insulation_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_metal,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_metal_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_decorated,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_decorated_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_steampunk,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_steampunk_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_polite,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_polite_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_blackjack,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_blackjack_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_lambda,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_lambda_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_minuteman,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_minuteman_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_pip,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_pip_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_taint,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_taint_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_kerosene_yuck,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_kerosene_yuck_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0, ResourceManager.mp_f_15_kerosene, ResourceManager.mp_f_15_solid_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid_insulation,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_solid_insulation_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid_desh,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_solid_desh_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid_soviet_glory,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_solid_soviet_glory_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid_soviet_stank,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_solid_soviet_stank_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid_faust,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_solid_faust_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid_silvermoonlight,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_solid_silvermoonlight_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid_snowy,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_solid_snowy_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid_panorama,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_solid_panorama_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid_roses,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_solid_roses_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_solid_mimi,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_kerosene,
         ResourceManager.mp_f_15_solid_mimi_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_hydrogen,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_hydrogen,
         ResourceManager.mp_f_15_hydrogen_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_hydrogen_cathedral,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_hydrogen,
         ResourceManager.mp_f_15_hydrogen_cathedral_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_balefire,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         6.0,
         ResourceManager.mp_f_15_hydrogen,
         ResourceManager.mp_f_15_balefire_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_20_kerosene,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         16.0,
         10.0,
         ResourceManager.mp_f_15_20_kerosene,
         ResourceManager.mp_f_15_20_kerosene_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_20_kerosene_magnusson,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         16.0,
         10.0,
         ResourceManager.mp_f_15_20_kerosene,
         ResourceManager.mp_f_15_20_kerosene_magnusson_tex
      );
      registerPart(
         ModItems.mp_fuselage_15_20_solid,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         16.0,
         10.0,
         ResourceManager.mp_f_15_20_kerosene,
         ResourceManager.mp_f_15_20_solid_tex
      );
      registerPart(
         SpaceMissileParts.rp_fuselage_20_12, SpaceItemCustomMissilePart.PartType.FUSELAGE, 12.0, 8.0, SpaceResources.mp_f_20_12_usa, SpaceResources.mp_f_20_kerolox_usa
      );
      registerPart(
         SpaceMissileParts.rp_fuselage_20_6, SpaceItemCustomMissilePart.PartType.FUSELAGE, 6.0, 4.5, SpaceResources.mp_f_20_6_usa, SpaceResources.mp_f_20_kerolox_usa
      );
      registerPart(SpaceMissileParts.rp_fuselage_20_3, SpaceItemCustomMissilePart.PartType.FUSELAGE, 3.0, 2.5, SpaceResources.mp_f_20_3_usa, SpaceResources.mp_f_20_kerolox)
         .withShroud(SpaceResources.mp_f_20_6_usa);
      registerPart(SpaceMissileParts.rp_fuselage_20_1, SpaceItemCustomMissilePart.PartType.FUSELAGE, 1.0, 1.5, SpaceResources.mp_f_20_1_usa, SpaceResources.mp_f_20_kerolox)
         .withShroud(SpaceResources.mp_f_20_6_usa);
      registerPart(
         SpaceMissileParts.rp_fuselage_20_12_hydrazine,
         SpaceItemCustomMissilePart.PartType.FUSELAGE,
         10.0,
         8.0,
         SpaceResources.mp_f_20_neo,
         SpaceResources.mp_f_20_hydrazine_tex
      );
      registerPart(ModItems.mp_warhead_10_he, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.0, 1.5, ResourceManager.mp_w_10_he, ResourceManager.mp_w_10_he_tex);
      registerPart(
         ModItems.mp_warhead_10_incendiary,
         SpaceItemCustomMissilePart.PartType.WARHEAD,
         2.5,
         2.0,
         ResourceManager.mp_w_10_incendiary,
         ResourceManager.mp_w_10_incendiary_tex
      );
      registerPart(
         ModItems.mp_warhead_10_buster, SpaceItemCustomMissilePart.PartType.WARHEAD, 0.5, 1.0, ResourceManager.mp_w_10_buster, ResourceManager.mp_w_10_buster_tex
      );
      registerPart(
         ModItems.mp_warhead_10_nuclear, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.0, 1.5, ResourceManager.mp_w_10_nuclear, ResourceManager.mp_w_10_nuclear_tex
      );
      registerPart(
         ModItems.mp_warhead_10_nuclear_large,
         SpaceItemCustomMissilePart.PartType.WARHEAD,
         2.5,
         1.5,
         ResourceManager.mp_w_10_nuclear_large,
         ResourceManager.mp_w_10_nuclear_large_tex
      );
      registerPart(
         ModItems.mp_warhead_10_taint, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.25, 1.5, ResourceManager.mp_w_10_taint, ResourceManager.mp_w_10_taint_tex
      );
      registerPart(
         ModItems.mp_warhead_10_cloud, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.25, 1.5, ResourceManager.mp_w_10_taint, ResourceManager.mp_w_10_cloud_tex
      );
      registerPart(ModItems.mp_warhead_15_he, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.0, 1.5, ResourceManager.mp_w_15_he, ResourceManager.mp_w_15_he_tex);
      registerPart(
         ModItems.mp_warhead_15_incendiary,
         SpaceItemCustomMissilePart.PartType.WARHEAD,
         2.0,
         1.5,
         ResourceManager.mp_w_15_incendiary,
         ResourceManager.mp_w_15_incendiary_tex
      );
      registerPart(
         ModItems.mp_warhead_15_nuclear, SpaceItemCustomMissilePart.PartType.WARHEAD, 3.5, 2.0, ResourceManager.mp_w_15_nuclear, ResourceManager.mp_w_15_nuclear_tex
      );
      registerPart(
         ModItems.mp_warhead_15_nuclear_shark,
         SpaceItemCustomMissilePart.PartType.WARHEAD,
         3.5,
         2.0,
         ResourceManager.mp_w_15_nuclear,
         ResourceManager.mp_w_15_nuclear_shark_tex
      );
      registerPart(
         ModItems.mp_warhead_15_nuclear_mimi,
         SpaceItemCustomMissilePart.PartType.WARHEAD,
         3.5,
         2.0,
         ResourceManager.mp_w_15_nuclear,
         ResourceManager.mp_w_15_nuclear_mimi_tex
      );
      registerPart(ModItems.mp_warhead_15_boxcar, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.25, 7.5, ResourceManager.mp_w_15_boxcar, ResourceManager.boxcar_tex);
      registerPart(ModItems.mp_warhead_15_n2, SpaceItemCustomMissilePart.PartType.WARHEAD, 3.0, 2.0, ResourceManager.mp_w_15_n2, ResourceManager.mp_w_15_n2_tex);
      registerPart(
         ModItems.mp_warhead_15_balefire,
         SpaceItemCustomMissilePart.PartType.WARHEAD,
         2.75,
         2.0,
         ResourceManager.mp_w_15_balefire,
         ResourceManager.mp_w_15_balefire_tex
      );
      registerPart(
         ModItems.mp_warhead_15_turbine,
         SpaceItemCustomMissilePart.PartType.WARHEAD,
         2.25,
         2.0,
         ResourceManager.mp_w_15_turbine,
         ResourceManager.mp_w_15_turbine_tex
      );
      registerPart(
         SpaceMissileParts.rp_capsule_20, SpaceItemCustomMissilePart.PartType.WARHEAD, 3.5, 2.25, SpaceResources.landing_capsule, SpaceResources.landing_capsule_tex
      );
      registerPart(
         SpaceMissileParts.rp_station_core_20, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex
      );
      registerPart(SpaceMissileParts.rp_pod_20, SpaceItemCustomMissilePart.PartType.WARHEAD, 3.0, 2.25, SpaceResources.drop_pod, SpaceResources.drop_pod_tex)
         .withRenderer(new RenderDropPod());
      registerPart(ModItems.sat_mapper, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex)
         .hideInventoryModel();
      registerPart(ModItems.sat_scanner, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex)
         .hideInventoryModel();
      registerPart(ModItems.sat_radar, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex)
         .hideInventoryModel();
      registerPart(ModItems.sat_laser, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex)
         .hideInventoryModel();
      registerPart(ModItems.sat_foeq, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex)
         .hideInventoryModel();
      registerPart(ModItems.sat_resonator, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex)
         .hideInventoryModel();
      registerPart(ModItems.sat_miner, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex)
         .hideInventoryModel();
      registerPart(ModItems.sat_lunar_miner, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex)
         .hideInventoryModel();
      registerPart(ModItems.sat_gerald, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex)
         .hideInventoryModel();
      registerPart(SpaceItems.sat_war, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex);
      registerPart(SpaceItems.sat_dyson_relay, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0, SpaceResources.mp_w_fairing, SpaceResources.mp_w_fairing_tex)
         .hideInventoryModel();
   }

   public static void registerAllPartsServer() {
      parts.clear();
      registerPart(ModItems.mp_thruster_10_kerosene, SpaceItemCustomMissilePart.PartType.THRUSTER, 1.0, 1.0);
      registerPart(ModItems.mp_thruster_10_solid, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0);
      registerPart(SpaceMissileParts.mp_thruster_10_hydrazine, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0);
      registerPart(ModItems.mp_thruster_10_xenon, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0);
      registerPart(SpaceMissileParts.mp_thruster_10_hydrazine, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0);
      registerPart(ModItems.mp_thruster_15_kerosene, SpaceItemCustomMissilePart.PartType.THRUSTER, 1.5, 1.5);
      registerPart(ModItems.mp_thruster_15_kerosene_dual, SpaceItemCustomMissilePart.PartType.THRUSTER, 1.0, 1.5);
      registerPart(ModItems.mp_thruster_15_kerosene_triple, SpaceItemCustomMissilePart.PartType.THRUSTER, 1.0, 1.5);
      registerPart(ModItems.mp_thruster_15_solid, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0);
      registerPart(ModItems.mp_thruster_15_solid_hexdecuple, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.0);
      registerPart(ModItems.mp_thruster_15_hydrogen, SpaceItemCustomMissilePart.PartType.THRUSTER, 1.5, 1.5);
      registerPart(ModItems.mp_thruster_15_hydrogen_dual, SpaceItemCustomMissilePart.PartType.THRUSTER, 1.0, 1.5);
      registerPart(ModItems.mp_thruster_15_balefire_short, SpaceItemCustomMissilePart.PartType.THRUSTER, 2.0, 2.0);
      registerPart(ModItems.mp_thruster_15_balefire, SpaceItemCustomMissilePart.PartType.THRUSTER, 3.0, 2.5);
      registerPart(ModItems.mp_thruster_15_balefire_large, SpaceItemCustomMissilePart.PartType.THRUSTER, 3.0, 2.5);
      registerPart(ModItems.mp_thruster_15_balefire_large_rad, SpaceItemCustomMissilePart.PartType.THRUSTER, 3.0, 2.5);
      registerPart(ModItems.mp_thruster_20_kerosene, SpaceItemCustomMissilePart.PartType.THRUSTER, 2.0, 2.0);
      registerPart(ModItems.mp_thruster_20_kerosene_dual, SpaceItemCustomMissilePart.PartType.THRUSTER, 2.0, 2.0);
      registerPart(ModItems.mp_thruster_20_kerosene_triple, SpaceItemCustomMissilePart.PartType.THRUSTER, 2.0, 2.0);
      registerPart(SpaceMissileParts.mp_thruster_20_methalox, SpaceItemCustomMissilePart.PartType.THRUSTER, 2.0, 2.0);
      registerPart(SpaceMissileParts.mp_thruster_20_methalox_dual, SpaceItemCustomMissilePart.PartType.THRUSTER, 2.0, 2.0);
      registerPart(SpaceMissileParts.mp_thruster_20_methalox_triple, SpaceItemCustomMissilePart.PartType.THRUSTER, 2.0, 2.0);
      registerPart(SpaceMissileParts.mp_thruster_20_hydrogen, SpaceItemCustomMissilePart.PartType.THRUSTER, 2.0, 2.0);
      registerPart(SpaceMissileParts.mp_thruster_20_hydrogen_dual, SpaceItemCustomMissilePart.PartType.THRUSTER, 2.0, 2.0);
      registerPart(SpaceMissileParts.mp_thruster_20_hydrogen_triple, SpaceItemCustomMissilePart.PartType.THRUSTER, 2.0, 2.0);
      registerPart(ModItems.mp_thruster_20_solid, SpaceItemCustomMissilePart.PartType.THRUSTER, 1.0, 1.75);
      registerPart(ModItems.mp_thruster_20_solid_multi, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.5);
      registerPart(ModItems.mp_thruster_20_solid_multier, SpaceItemCustomMissilePart.PartType.THRUSTER, 0.5, 1.5);
      registerPart(SpaceMissileParts.mp_thruster_20_hydrazine, SpaceItemCustomMissilePart.PartType.THRUSTER, 3.0, 2.5);
      registerPart(ModItems.mp_stability_10_flat, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 2.0);
      registerPart(ModItems.mp_stability_10_cruise, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 3.0);
      registerPart(ModItems.mp_stability_10_space, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 2.0);
      registerPart(ModItems.mp_stability_15_flat, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 3.0);
      registerPart(ModItems.mp_stability_15_thin, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 3.0);
      registerPart(ModItems.mp_stability_15_soyuz, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 3.0);
      registerPart(ModItems.mp_stability_20_flat, SpaceItemCustomMissilePart.PartType.FINS, 0.0, 3.0);
      registerPart(SpaceMissileParts.rp_legs_20, SpaceItemCustomMissilePart.PartType.FINS, 2.4, 3.0);
      registerPart(ModItems.mp_fuselage_10_kerosene, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_kerosene_camo, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_kerosene_desert, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_kerosene_sky, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_kerosene_insulation, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_kerosene_flames, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_kerosene_sleek, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_kerosene_metal, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_kerosene_taint, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_solid, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(SpaceMissileParts.mp_fuselage_10_hydrazine, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_solid_flames, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_solid_insulation, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_solid_sleek, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_solid_soviet_glory, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_solid_cathedral, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_solid_moonlit, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_solid_battery, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_solid_duracell, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_xenon, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_xenon_bhole, SpaceItemCustomMissilePart.PartType.FUSELAGE, 4.0, 3.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene_camo, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene_desert, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene_sky, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene_flames, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene_insulation, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene_sleek, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene_metal, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene_dash, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene_taint, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_kerosene_vap, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_solid, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_solid_flames, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_solid_insulation, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_solid_sleek, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_solid_soviet_glory, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_solid_bullet, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_long_solid_silvermoonlight, SpaceItemCustomMissilePart.PartType.FUSELAGE, 7.0, 5.0);
      registerPart(ModItems.mp_fuselage_10_15_kerosene, SpaceItemCustomMissilePart.PartType.FUSELAGE, 9.0, 5.5);
      registerPart(ModItems.mp_fuselage_10_15_solid, SpaceItemCustomMissilePart.PartType.FUSELAGE, 9.0, 5.5);
      registerPart(ModItems.mp_fuselage_10_15_hydrogen, SpaceItemCustomMissilePart.PartType.FUSELAGE, 9.0, 5.5);
      registerPart(ModItems.mp_fuselage_10_15_balefire, SpaceItemCustomMissilePart.PartType.FUSELAGE, 9.0, 5.5);
      registerPart(ModItems.mp_fuselage_15_kerosene, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_camo, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_desert, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_sky, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_insulation, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_metal, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_decorated, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_steampunk, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_polite, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_blackjack, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_lambda, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_minuteman, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_pip, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_taint, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_kerosene_yuck, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid_insulation, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid_desh, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid_soviet_glory, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid_soviet_stank, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid_faust, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid_silvermoonlight, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid_snowy, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid_panorama, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid_roses, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_solid_mimi, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_hydrogen, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_hydrogen_cathedral, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_balefire, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 6.0);
      registerPart(ModItems.mp_fuselage_15_20_kerosene, SpaceItemCustomMissilePart.PartType.FUSELAGE, 16.0, 10.0);
      registerPart(ModItems.mp_fuselage_15_20_kerosene_magnusson, SpaceItemCustomMissilePart.PartType.FUSELAGE, 16.0, 10.0);
      registerPart(ModItems.mp_fuselage_15_20_solid, SpaceItemCustomMissilePart.PartType.FUSELAGE, 16.0, 10.0);
      registerPart(SpaceMissileParts.rp_fuselage_20_12, SpaceItemCustomMissilePart.PartType.FUSELAGE, 12.0, 8.0);
      registerPart(SpaceMissileParts.rp_fuselage_20_6, SpaceItemCustomMissilePart.PartType.FUSELAGE, 6.0, 4.5);
      registerPart(SpaceMissileParts.rp_fuselage_20_3, SpaceItemCustomMissilePart.PartType.FUSELAGE, 3.0, 2.5);
      registerPart(SpaceMissileParts.rp_fuselage_20_1, SpaceItemCustomMissilePart.PartType.FUSELAGE, 1.0, 2.0);
      registerPart(SpaceMissileParts.rp_fuselage_20_12_hydrazine, SpaceItemCustomMissilePart.PartType.FUSELAGE, 10.0, 8.0);
      registerPart(ModItems.mp_warhead_10_he, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.0, 1.5);
      registerPart(ModItems.mp_warhead_10_incendiary, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.5, 2.0);
      registerPart(ModItems.mp_warhead_10_buster, SpaceItemCustomMissilePart.PartType.WARHEAD, 0.5, 1.0);
      registerPart(ModItems.mp_warhead_10_nuclear, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.0, 1.5);
      registerPart(ModItems.mp_warhead_10_nuclear_large, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.5, 1.5);
      registerPart(ModItems.mp_warhead_10_taint, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.25, 1.5);
      registerPart(ModItems.mp_warhead_10_cloud, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.25, 1.5);
      registerPart(ModItems.mp_warhead_15_he, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.0, 1.5);
      registerPart(ModItems.mp_warhead_15_incendiary, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.0, 1.5);
      registerPart(ModItems.mp_warhead_15_nuclear, SpaceItemCustomMissilePart.PartType.WARHEAD, 3.5, 2.0);
      registerPart(ModItems.mp_warhead_15_nuclear_shark, SpaceItemCustomMissilePart.PartType.WARHEAD, 3.5, 2.0);
      registerPart(ModItems.mp_warhead_15_nuclear_mimi, SpaceItemCustomMissilePart.PartType.WARHEAD, 3.5, 2.0);
      registerPart(ModItems.mp_warhead_15_boxcar, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.25, 7.5);
      registerPart(ModItems.mp_warhead_15_n2, SpaceItemCustomMissilePart.PartType.WARHEAD, 3.0, 2.0);
      registerPart(ModItems.mp_warhead_15_balefire, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.75, 2.0);
      registerPart(ModItems.mp_warhead_15_turbine, SpaceItemCustomMissilePart.PartType.WARHEAD, 2.25, 2.0);
      registerPart(SpaceMissileParts.rp_capsule_20, SpaceItemCustomMissilePart.PartType.WARHEAD, 3.5, 2.25);
      registerPart(SpaceMissileParts.rp_station_core_20, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(SpaceMissileParts.rp_pod_20, SpaceItemCustomMissilePart.PartType.WARHEAD, 3.0, 2.25);
      registerPart(ModItems.sat_mapper, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(ModItems.sat_scanner, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(ModItems.sat_radar, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(ModItems.sat_laser, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(ModItems.sat_foeq, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(ModItems.sat_resonator, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(ModItems.sat_miner, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(ModItems.sat_lunar_miner, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(ModItems.sat_gerald, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(SpaceItems.sat_war, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
      registerPart(SpaceItems.sat_dyson_relay, SpaceItemCustomMissilePart.PartType.WARHEAD, 7.0, 5.0);
   }

   public static SpaceMissilePart registerPart(Item item, SpaceItemCustomMissilePart.PartType type, double height, double guiheight) {
      SpaceMissilePart part = new SpaceMissilePart(item, type, height, guiheight, null, null);
      parts.put(item.hashCode(), part);
      return part;
   }

   public static SpaceMissilePart registerPart(
      Item item, SpaceItemCustomMissilePart.PartType type, double height, double guiheight, IModelCustom model, ResourceLocation texture
   ) {
      SpaceMissilePart part = new SpaceMissilePart(item, type, height, guiheight, model, texture);
      parts.put(item.hashCode(), part);
      return part;
   }

   public static SpaceMissilePart getPart(ItemStack stack) {
      return stack == null ? null : getPart(stack.getItem());
   }

   public static SpaceMissilePart getPart(Item item) {
      return item == null ? null : parts.get(item.hashCode());
   }

   public static SpaceMissilePart getPart(int id) {
      return id <= 0 ? null : getPart(Item.getItemById(id));
   }

   public static int getId(SpaceMissilePart m) {
      return m == null ? 0 : Item.getIdFromItem(m.part);
   }
}
