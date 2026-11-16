package com.hbm.items.armor;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.HazmatRegistry;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.interfaces.NotableComments;
import com.hbm.items.ModItems;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorUtil;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ShadyUtil;
import com.hbm.util.Tuple;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.client.model.IModelCustom;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.lwjgl.opengl.GL11;

@NotableComments
public class ArmorFSB extends ItemArmor implements IArmorDisableModel {
   private String texture = "";
   private ResourceLocation overlay = null;
   public List<PotionEffect> effects = new ArrayList<>();
   public boolean noHelmet = false;
   public boolean vats = false;
   public boolean thermal = false;
   public boolean geigerSound = false;
   public boolean customGeiger = false;
   public boolean hardLanding = false;
   public int dashCount = 0;
   public int stepSize = 0;
   public String step;
   public String jump;
   public String fall;
   public double radResist = 0.0;
   private HashSet<IArmorDisableModel.EnumPlayerPart> hidden = new HashSet<>();
   private boolean needsFullSet = false;

   public ArmorFSB(ArmorMaterial material, int slot, String texture) {
      super(material, 0, slot);
      this.texture = texture;
      this.setTextureName("hbm:armor");
   }

   public ArmorFSB addEffect(PotionEffect effect) {
      this.effects.add(effect);
      return this;
   }

   public ArmorFSB setNoHelmet(boolean noHelmet) {
      this.noHelmet = noHelmet;
      return this;
   }

   public ArmorFSB enableVATS(boolean vats) {
      this.vats = vats;
      return this;
   }

   public ArmorFSB enableThermalSight(boolean thermal) {
      this.thermal = thermal;
      return this;
   }

   public ArmorFSB setHasGeigerSound(boolean geiger) {
      this.geigerSound = geiger;
      return this;
   }

   public ArmorFSB setHasCustomGeiger(boolean geiger) {
      this.customGeiger = geiger;
      return this;
   }

   public ArmorFSB setHasHardLanding(boolean hardLanding) {
      this.hardLanding = hardLanding;
      return this;
   }

   public ArmorFSB setDashCount(int dashCount) {
      this.dashCount = dashCount;
      return this;
   }

   public ArmorFSB setStepSize(int stepSize) {
      this.stepSize = stepSize;
      return this;
   }

   public ArmorFSB setStep(String step) {
      this.step = step;
      return this;
   }

   public ArmorFSB setJump(String jump) {
      this.jump = jump;
      return this;
   }

   public ArmorFSB setFall(String fall) {
      this.fall = fall;
      return this;
   }

   public ArmorFSB setOverlay(String path) {
      this.overlay = new ResourceLocation(path);
      return this;
   }

   public ArmorFSB setHazardClass(ArmorRegistry.HazardClass... classes) {
      ArmorUtil.external.add(new Tuple.Pair<>(this, classes));
      return this;
   }

   public ArmorFSB setRadResist(double fullSet) {
      this.radResist = fullSet;
      if (fullSet > 0.0) {
         double mult = this.armorType == 0
            ? HazmatRegistry.helmet
            : (this.armorType == 1 ? HazmatRegistry.chest : (this.armorType == 2 ? HazmatRegistry.legs : HazmatRegistry.boots));
         HazmatRegistry.external.add(new Tuple.Pair<>(this, fullSet * mult));
      }

      return this;
   }

   public ArmorFSB cloneStats(ArmorFSB original) {
      this.effects = original.effects;
      this.noHelmet = original.noHelmet;
      this.vats = original.vats;
      this.thermal = original.thermal;
      this.geigerSound = original.geigerSound;
      this.customGeiger = original.customGeiger;
      this.hardLanding = original.hardLanding;
      this.dashCount = original.dashCount;
      this.stepSize = original.stepSize;
      this.step = original.step;
      this.jump = original.jump;
      this.fall = original.fall;
      this.setRadResist(original.radResist);
      return this;
   }

   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String layer) {
      return this.texture;
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      List toAdd = new ArrayList();
      if (!this.effects.isEmpty()) {
         List potionList = new ArrayList();

         for (PotionEffect effect : this.effects) {
            potionList.add(I18nUtil.format(Potion.potionTypes[effect.getPotionID()].getName()));
         }

         toAdd.add(EnumChatFormatting.AQUA + String.join(", ", potionList));
      }

      if (this.geigerSound) {
         toAdd.add(EnumChatFormatting.GOLD + "  " + I18nUtil.resolveKey("armor.geigerSound"));
      }

      if (this.customGeiger) {
         toAdd.add(EnumChatFormatting.GOLD + "  " + I18nUtil.resolveKey("armor.geigerHUD"));
      }

      if (this.vats) {
         toAdd.add(EnumChatFormatting.RED + "  " + I18nUtil.resolveKey("armor.vats"));
      }

      if (this.thermal) {
         toAdd.add(EnumChatFormatting.RED + "  " + I18nUtil.resolveKey("armor.thermal"));
      }

      if (this.hardLanding) {
         toAdd.add(EnumChatFormatting.RED + "  " + I18nUtil.resolveKey("armor.hardLanding"));
      }

      if (this.stepSize != 0) {
         toAdd.add(EnumChatFormatting.BLUE + "  " + I18nUtil.resolveKey("armor.stepSize", this.stepSize));
      }

      if (this.dashCount > 0) {
         toAdd.add(EnumChatFormatting.AQUA + "  " + I18nUtil.resolveKey("armor.dash", this.dashCount));
      }

      if (!toAdd.isEmpty()) {
         list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("armor.fullSetBonus"));
         list.addAll(toAdd);
      }
   }

   public static boolean hasFSBArmor(EntityPlayer player) {
      ItemStack plate = player.inventory.armorInventory[2];
      if (plate != null && plate.getItem() instanceof ArmorFSB) {
         ArmorFSB chestplate = (ArmorFSB)plate.getItem();
         boolean noHelmet = chestplate.noHelmet;

         for (int i = 0; i < (noHelmet ? 3 : 4); i++) {
            ItemStack armor = player.inventory.armorInventory[i];
            if (armor == null || !(armor.getItem() instanceof ArmorFSB)) {
               return false;
            }

            if (((ArmorFSB)armor.getItem()).getArmorMaterial() != chestplate.getArmorMaterial()) {
               return false;
            }

            if (!((ArmorFSB)armor.getItem()).isArmorEnabled(armor)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean hasFSBArmorIgnoreCharge(EntityPlayer player) {
      ItemStack plate = player.inventory.armorInventory[2];
      if (plate != null && plate.getItem() instanceof ArmorFSB) {
         ArmorFSB chestplate = (ArmorFSB)plate.getItem();
         boolean noHelmet = chestplate.noHelmet;

         for (int i = 0; i < (noHelmet ? 3 : 4); i++) {
            ItemStack armor = player.inventory.armorInventory[i];
            if (armor == null || !(armor.getItem() instanceof ArmorFSB)) {
               return false;
            }

            if (((ArmorFSB)armor.getItem()).getArmorMaterial() != chestplate.getArmorMaterial()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public void handleTick(PlayerTickEvent event) {
      EntityPlayer player = event.player;
      boolean step = true;
      if (player.getUniqueID().equals(ShadyUtil.the_NCR) || player.getUniqueID().equals(ShadyUtil.Barnaby99_x)) {
         step = false;
         if (player.worldObj.isRemote && player.onGround) {
            steppy(player, "hbm:step.powered");
         }
      }

      if (hasFSBArmor(player)) {
         ItemStack plate = player.inventory.armorInventory[2];
         ArmorFSB chestplate = (ArmorFSB)plate.getItem();
         if (!chestplate.effects.isEmpty()) {
            for (PotionEffect i : chestplate.effects) {
               player.addPotionEffect(new PotionEffect(i.getPotionID(), i.getDuration(), i.getAmplifier(), true));
            }
         }

         if (step && chestplate.step != null && player.worldObj.isRemote && player.onGround) {
            steppy(player, chestplate.step);
         }
      }
   }

   public static void steppy(EntityPlayer player, String sound) {
      try {
         Field nextStepDistance = ReflectionHelper.findField(Entity.class, new String[]{"nextStepDistance", "field_70150_b"});
         Field distanceWalkedOnStepModified = ReflectionHelper.findField(Entity.class, new String[]{"distanceWalkedOnStepModified", "field_82151_R"});
         if (player.getEntityData().getFloat("hfr_nextStepDistance") == 0.0F) {
            player.getEntityData().setFloat("hfr_nextStepDistance", nextStepDistance.getFloat(player));
         }

         int px = MathHelper.floor_double(player.posX);
         int py = MathHelper.floor_double(player.posY - 0.2 - player.yOffset);
         int pz = MathHelper.floor_double(player.posZ);
         Block block = player.worldObj.getBlock(px, py, pz);
         if (block.getMaterial() != Material.air && player.getEntityData().getFloat("hfr_nextStepDistance") <= distanceWalkedOnStepModified.getFloat(player)) {
            player.playSound(sound, 0.25F, 1.0F);
         }

         player.getEntityData().setFloat("hfr_nextStepDistance", nextStepDistance.getFloat(player));
      } catch (Exception var8) {
      }
   }

   public void handleJump(EntityPlayer player) {
      if (hasFSBArmor(player)) {
         ArmorFSB chestplate = (ArmorFSB)player.inventory.armorInventory[2].getItem();
         if (chestplate.jump != null) {
            player.playSound(chestplate.jump, 0.5F, 1.0F);
         }
      }
   }

   public void handleFall(EntityPlayer player) {
      if (hasFSBArmor(player)) {
         ArmorFSB chestplate = (ArmorFSB)player.inventory.armorInventory[2].getItem();
         if (chestplate.hardLanding && player.fallDistance > 10.0F) {
            for (Entity e : player.worldObj.getEntitiesWithinAABBExcludingEntity(player, player.boundingBox.expand(3.0, 0.0, 3.0))) {
               if (!(e instanceof EntityItem)) {
                  Vec3 vec = Vec3.createVectorHelper(player.posX - e.posX, 0.0, player.posZ - e.posZ);
                  if (vec.lengthVector() < 3.0) {
                     double intensity = 3.0 - vec.lengthVector();
                     e.motionX = e.motionX + vec.xCoord * intensity * -2.0;
                     e.motionY += 0.1 * intensity;
                     e.motionZ = e.motionZ + vec.zCoord * intensity * -2.0;
                     e.attackEntityFrom(DamageSource.causePlayerDamage(player).setDamageBypassesArmor(), (float)(intensity * 10.0));
                  }
               }
            }
         }

         if (chestplate.fall != null && player.fallDistance > 0.5) {
            player.playSound(chestplate.fall, 0.5F, 1.0F);
         }
      }
   }

   public void onArmorTick(World world, EntityPlayer entity, ItemStack stack) {
      if (this.armorType == 1) {
         if (hasFSBArmor(entity) && this.geigerSound) {
            if (!entity.inventory.hasItem(ModItems.geiger_counter) && !entity.inventory.hasItem(ModItems.dosimeter)) {
               if (world.getTotalWorldTime() % 5L == 0L) {
                  float mod = ContaminationUtil.calculateRadiationMod(entity);
                  float x = HbmLivingProps.getRadBuf(entity) * mod;
                  if (x > 1.0E-5) {
                     List<Integer> list = new ArrayList<>();
                     if (x < 1.0F) {
                        list.add(0);
                     }

                     if (x < 5.0F) {
                        list.add(0);
                     }

                     if (x < 10.0F) {
                        list.add(1);
                     }

                     if (x > 5.0F && x < 15.0F) {
                        list.add(2);
                     }

                     if (x > 10.0F && x < 20.0F) {
                        list.add(3);
                     }

                     if (x > 15.0F && x < 25.0F) {
                        list.add(4);
                     }

                     if (x > 20.0F && x < 30.0F) {
                        list.add(5);
                     }

                     if (x > 25.0F) {
                        list.add(6);
                     }

                     int r = list.get(world.rand.nextInt(list.size()));
                     if (r > 0) {
                        world.playSoundAtEntity(entity, "hbm:item.geiger" + r, 1.0F, 1.0F);
                     }
                  }
               }
            }
         }
      }
   }

   public static int check(World world, int x, int y, int z) {
      return (int)Math.ceil(ChunkRadiationManager.proxy.getRadiation(world, x, y, z));
   }

   @SideOnly(Side.CLIENT)
   public void handleOverlay(Pre event, EntityPlayer player) {
   }

   public boolean isArmorEnabled(ItemStack stack) {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public void renderHelmetOverlay(
      ItemStack stack, EntityPlayer player, ScaledResolution resolution, float partialTicks, boolean hasScreen, int mouseX, int mouseY
   ) {
      if (this.overlay != null) {
         GL11.glEnable(3042);
         GL11.glDisable(2929);
         GL11.glDepthMask(false);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(3008);
         Minecraft.getMinecraft().getTextureManager().bindTexture(this.overlay);
         Tessellator tessellator = Tessellator.instance;
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(0.0, resolution.getScaledHeight(), -90.0, 0.0, 1.0);
         tessellator.addVertexWithUV(resolution.getScaledWidth(), resolution.getScaledHeight(), -90.0, 1.0, 1.0);
         tessellator.addVertexWithUV(resolution.getScaledWidth(), 0.0, -90.0, 1.0, 0.0);
         tessellator.addVertexWithUV(0.0, 0.0, -90.0, 0.0, 0.0);
         tessellator.draw();
         GL11.glDepthMask(true);
         GL11.glEnable(2929);
         GL11.glEnable(3008);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public ArmorFSB hides(IArmorDisableModel.EnumPlayerPart... parts) {
      Collections.addAll(this.hidden, parts);
      return this;
   }

   public ArmorFSB setFullSetForHide() {
      this.needsFullSet = true;
      return this;
   }

   @Override
   public boolean disablesPart(EntityPlayer player, ItemStack stack, IArmorDisableModel.EnumPlayerPart part) {
      return this.hidden.contains(part) && (!this.needsFullSet || hasFSBArmorIgnoreCharge(player));
   }

   public void handleAttack(LivingAttackEvent event) {
   }

   public void handleHurt(LivingHurtEvent event) {
   }

   public static void setupRenderInv() {
      GL11.glTranslated(0.0, -1.5, 0.0);
      GL11.glScaled(3.25, 3.25, 3.25);
      GL11.glRotated(180.0, 1.0, 0.0, 0.0);
      GL11.glRotated(-135.0, 0.0, 1.0, 0.0);
      GL11.glRotated(-20.0, 1.0, 0.0, 0.0);
   }

   public static void setupRenderNonInv() {
      GL11.glRotated(180.0, 1.0, 0.0, 0.0);
      GL11.glScaled(0.75, 0.75, 0.75);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
   }

   public static void renderStandard(
      IModelCustom model,
      int armorType,
      ResourceLocation helmetTex,
      ResourceLocation chestTex,
      ResourceLocation armTex,
      ResourceLocation legTex,
      String helmet,
      String chest,
      String leftArm,
      String rightArm,
      String leftLeg,
      String rightLeg,
      String leftBoot,
      String rightBoot
   ) {
      GL11.glShadeModel(7425);
      if (armorType == 0) {
         GL11.glScaled(0.3125, 0.3125, 0.3125);
         GL11.glTranslated(0.0, 1.0, 0.0);
         Minecraft.getMinecraft().getTextureManager().bindTexture(helmetTex);

         for (String s : helmet.split(",")) {
            model.renderPart(s);
         }
      }

      if (armorType == 1) {
         GL11.glScaled(0.225, 0.225, 0.225);
         GL11.glTranslated(0.0, -10.0, 0.0);
         Minecraft.getMinecraft().getTextureManager().bindTexture(chestTex);

         for (String s : chest.split(",")) {
            model.renderPart(s);
         }

         GL11.glTranslated(0.0, 0.0, 0.1);
         Minecraft.getMinecraft().getTextureManager().bindTexture(armTex);

         for (String s : leftArm.split(",")) {
            model.renderPart(s);
         }

         for (String s : rightArm.split(",")) {
            model.renderPart(s);
         }
      }

      if (armorType == 2) {
         GL11.glScaled(0.25, 0.25, 0.25);
         GL11.glTranslated(0.0, -20.0, 0.0);
         Minecraft.getMinecraft().getTextureManager().bindTexture(legTex);
         GL11.glDisable(2884);

         for (String s : leftLeg.split(",")) {
            model.renderPart(s);
         }

         GL11.glTranslated(0.0, 0.0, 0.1);

         for (String s : rightLeg.split(",")) {
            model.renderPart(s);
         }

         GL11.glEnable(2884);
      }

      if (armorType == 3) {
         GL11.glScaled(0.25, 0.25, 0.25);
         GL11.glTranslated(0.0, -22.0, 0.0);
         Minecraft.getMinecraft().getTextureManager().bindTexture(legTex);
         GL11.glDisable(2884);

         for (String s : leftBoot.split(",")) {
            model.renderPart(s);
         }

         GL11.glTranslated(0.0, 0.0, 0.1);

         for (String s : rightBoot.split(",")) {
            model.renderPart(s);
         }

         GL11.glEnable(2884);
      }

      GL11.glShadeModel(7424);
   }
}
