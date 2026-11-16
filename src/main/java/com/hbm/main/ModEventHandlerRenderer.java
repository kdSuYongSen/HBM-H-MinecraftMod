package com.hbm.main;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ICustomBlockHighlight;
import com.hbm.config.ClientConfig;
import com.hbm.config.RadiationConfig;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.items.IAnimatedItem;
import com.hbm.items.ModItems;
import com.hbm.items.armor.IArmorDisableModel;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.factory.XFactoryDrill;
import com.hbm.packet.PermaSyncHandler;
import com.hbm.render.item.weapon.sedna.ItemRenderWeaponBase;
import com.hbm.render.model.ModelMan;
import com.hbm.render.util.RenderScreenOverlay;
import com.hbm.util.Clock;
import com.hbm.world.biome.BiomeGenCraterBase;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent.FogColors;
import net.minecraftforge.client.event.EntityViewRenderEvent.FogDensity;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderPlayerEvent.Post;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.client.event.RenderPlayerEvent.SetArmorModel;
import net.minecraftforge.common.ForgeModContainer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

public class ModEventHandlerRenderer {
   private static ModelMan manlyModel;
   private static boolean[] partsHidden = new boolean[7];
   public static int currentBrightness = 0;
   public static int lastBrightness = 0;
   float renderSoot = 0.0F;
   private static boolean fogInit = false;
   private static int fogX;
   private static int fogZ;
   private static Vec3 fogRGBMultiplier;
   private static boolean doesBiomeApply = false;
   private static long fogTimer = 0L;

   @SubscribeEvent
   public void onRenderTickPre(RenderTickEvent event) {
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST,
      receiveCanceled = true
   )
   public void onRenderPlayerPre(Pre event) {
      EntityPlayer player = event.entityPlayer;
      RenderPlayer renderer = event.renderer;
      ItemStack held = player.getHeldItem();
      boolean isManly = PermaSyncHandler.boykissers.contains(player.getEntityId());

      for (int j = 0; j < 7; j++) {
         if (isManly) {
            partsHidden[j] = true;
            IArmorDisableModel.EnumPlayerPart type = IArmorDisableModel.EnumPlayerPart.values()[j];
            ModelRenderer box = getBoxFromType(renderer, type);
            box.isHidden = true;
         } else {
            partsHidden[j] = false;
         }
      }

      if (held != null) {
         IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(held, ItemRenderType.EQUIPPED);
         if (customRenderer instanceof ItemRenderWeaponBase) {
            ItemRenderWeaponBase renderGun = (ItemRenderWeaponBase)customRenderer;
            if (renderGun.isAkimbo(player)) {
               partsHidden[IArmorDisableModel.EnumPlayerPart.LEFT_ARM.ordinal()] = true;
               ModelRenderer box = getBoxFromType(renderer, IArmorDisableModel.EnumPlayerPart.LEFT_ARM);
               box.isHidden = true;
            }

            if (renderGun.isLeftHanded()) {
               partsHidden[IArmorDisableModel.EnumPlayerPart.LEFT_ARM.ordinal()] = true;
               partsHidden[IArmorDisableModel.EnumPlayerPart.RIGHT_ARM.ordinal()] = true;
               getBoxFromType(renderer, IArmorDisableModel.EnumPlayerPart.LEFT_ARM).isHidden = true;
               getBoxFromType(renderer, IArmorDisableModel.EnumPlayerPart.RIGHT_ARM).isHidden = true;
            }
         }
      }

      if (!isManly) {
         for (int i = 1; i < 5; i++) {
            ItemStack stack = player.getEquipmentInSlot(i);
            if (stack != null && stack.getItem() instanceof IArmorDisableModel) {
               IArmorDisableModel disable = (IArmorDisableModel)stack.getItem();

               for (int jx = 0; jx < 7; jx++) {
                  IArmorDisableModel.EnumPlayerPart type = IArmorDisableModel.EnumPlayerPart.values()[jx];
                  ModelRenderer box = getBoxFromType(renderer, type);
                  if (disable.disablesPart(player, stack, type) && !box.isHidden) {
                     partsHidden[jx] = true;
                     box.isHidden = true;
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onRenderArmorEvent(SetArmorModel event) {
      EntityPlayer player = event.entityPlayer;
      RenderPlayer renderer = event.renderer;
      boolean akimbo = false;
      boolean leftHand = false;
      ItemStack held = player.getHeldItem();
      if (held != null) {
         IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(held, ItemRenderType.EQUIPPED);
         if (customRenderer instanceof ItemRenderWeaponBase) {
            ItemRenderWeaponBase renderGun = (ItemRenderWeaponBase)customRenderer;
            if (renderGun.isAkimbo(player)) {
               akimbo = true;
            }

            if (renderGun.isLeftHanded()) {
               leftHand = true;
            }
         }
      }

      boolean isManly = PermaSyncHandler.boykissers.contains(player.getEntityId());
      if (akimbo) {
         ModelBiped biped = renderer.modelBipedMain;
         renderer.modelArmorChestplate.bipedLeftArm.rotateAngleY = renderer.modelArmor.bipedLeftArm.rotateAngleY = biped.bipedLeftArm.rotateAngleY = 0.1F
            + biped.bipedHead.rotateAngleY;
         if (!isManly) {
            AbstractClientPlayer acp = (AbstractClientPlayer)player;
            Minecraft.getMinecraft().getTextureManager().bindTexture(acp.getLocationSkin());
            biped.bipedLeftArm.isHidden = false;
            biped.bipedLeftArm.render(0.0625F);
         }
      }

      if (leftHand) {
         ModelBiped biped = renderer.modelBipedMain;
         renderer.modelArmorChestplate.bipedLeftArm.rotateAngleY = renderer.modelArmor.bipedLeftArm.rotateAngleY = biped.bipedLeftArm.rotateAngleY = 0.1F
            + biped.bipedHead.rotateAngleY;
         renderer.modelArmorChestplate.bipedRightArm.rotateAngleY = renderer.modelArmor.bipedRightArm.rotateAngleY = biped.bipedRightArm.rotateAngleY = -0.5F
            + biped.bipedHead.rotateAngleY;
         if (!isManly) {
            AbstractClientPlayer acp = (AbstractClientPlayer)player;
            Minecraft.getMinecraft().getTextureManager().bindTexture(acp.getLocationSkin());
            biped.bipedLeftArm.isHidden = false;
            biped.bipedLeftArm.render(0.0625F);
            biped.bipedRightArm.isHidden = false;
            biped.bipedRightArm.render(0.0625F);
         }
      }

      if (isManly) {
         if (manlyModel == null) {
            manlyModel = new ModelMan();
         }

         float interp = event.partialRenderTick;
         float yawHead = player.prevRotationYawHead + (player.rotationYawHead - player.prevRotationYawHead) * interp;
         float yawOffset = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * interp;
         float yaw = yawHead - yawOffset;
         float yawWrapped = MathHelper.wrapAngleTo180_float(yawHead - yawOffset);
         float pitch = player.rotationPitch;
         float f6 = player.prevLimbSwingAmount + (player.limbSwingAmount - player.prevLimbSwingAmount) * interp;
         float f7 = player.limbSwing - player.limbSwingAmount * (1.0F - interp);
         if (f6 > 1.0F) {
            f6 = 1.0F;
         }

         manlyModel.render(event.entityPlayer, f7, f6, yawWrapped, yaw, pitch, 0.0625F, renderer);
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST,
      receiveCanceled = true
   )
   public void onRenderPlayerPost(Post event) {
      RenderPlayer renderer = event.renderer;

      for (int j = 0; j < 7; j++) {
         IArmorDisableModel.EnumPlayerPart type = IArmorDisableModel.EnumPlayerPart.values()[j];
         if (partsHidden[j]) {
            getBoxFromType(renderer, type).isHidden = false;
         }
      }
   }

   @SubscribeEvent
   public void onRenderHeldGun(Pre event) {
      EntityPlayer player = event.entityPlayer;
      RenderPlayer renderer = event.renderer;
      ItemStack held = player.getHeldItem();
      if (held != null) {
         if (held.getItem() instanceof IAnimatedItem && ((IAnimatedItem)held.getItem()).shouldPlayerModelAim(held)) {
            renderer.modelBipedMain.aimedBow = true;
            renderer.modelArmor.aimedBow = true;
            renderer.modelArmorChestplate.aimedBow = true;
         }

         if (held.getItem() instanceof ItemGunBaseNT) {
            renderer.modelBipedMain.aimedBow = true;
            renderer.modelArmor.aimedBow = true;
            renderer.modelArmorChestplate.aimedBow = true;
            IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(held, ItemRenderType.EQUIPPED);
            if (customRenderer instanceof ItemRenderWeaponBase) {
               ItemRenderWeaponBase renderGun = (ItemRenderWeaponBase)customRenderer;
               if (renderGun.isAkimbo(player)) {
                  ModelBiped biped = renderer.modelBipedMain;
                  renderer.modelArmorChestplate.bipedLeftArm.rotateAngleY = renderer.modelArmor.bipedLeftArm.rotateAngleY = biped.bipedLeftArm.rotateAngleY = 0.1F
                     + biped.bipedHead.rotateAngleY;
               }

               if (renderGun.isLeftHanded()) {
                  ModelBiped biped = renderer.modelBipedMain;
                  renderer.modelArmorChestplate.bipedLeftArm.rotateAngleY = renderer.modelArmor.bipedLeftArm.rotateAngleY = biped.bipedLeftArm.rotateAngleY = 0.1F
                     + biped.bipedHead.rotateAngleY;
                  renderer.modelArmorChestplate.bipedRightArm.rotateAngleY = renderer.modelArmor.bipedRightArm.rotateAngleY = biped.bipedRightArm.rotateAngleY = -0.5F
                     + biped.bipedHead.rotateAngleY;
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onRenderAkimbo(net.minecraftforge.client.event.RenderPlayerEvent.Specials.Pre event) {
      EntityPlayer player = event.entityPlayer;
      RenderPlayer renderer = event.renderer;
      ItemStack held = player.getHeldItem();
      if (held != null) {
         IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(held, ItemRenderType.EQUIPPED);
         if (customRenderer instanceof ItemRenderWeaponBase) {
            ItemRenderWeaponBase renderWeapon = (ItemRenderWeaponBase)customRenderer;
            if (renderWeapon.isAkimbo(player) || renderWeapon.isLeftHanded()) {
               GL11.glPushMatrix();
               renderer.modelBipedMain.bipedLeftArm.isHidden = false;
               renderer.modelBipedMain.bipedLeftArm.postRender(0.0625F);
               GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
               float scale = 0.375F;
               GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
               GL11.glScalef(scale, scale, scale);
               GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
               GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
               GL11.glEnable(32826);
               GL11.glTranslatef(0.0F, -0.3F, 0.0F);
               GL11.glScalef(1.5F, 1.5F, 1.5F);
               GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
               GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);
               if (renderWeapon.isLeftHanded()) {
                  GL11.glTranslatef(0.1875F, 0.0F, 0.0F);
                  renderWeapon.setupThirdPerson(held);
                  renderWeapon.renderEquippedAkimbo(held, player);
               } else {
                  renderWeapon.setupThirdPersonAkimbo(held);
                  renderWeapon.renderEquippedAkimbo(held, player);
               }

               GL11.glDisable(32826);
               GL11.glPopMatrix();
            }
         }
      }
   }

   @SubscribeEvent
   public void onRenderHeldItem(net.minecraftforge.client.event.RenderPlayerEvent.Specials.Pre event) {
      EntityPlayer player = event.entityPlayer;
      boolean isManly = PermaSyncHandler.boykissers.contains(player.getEntityId());
      if (isManly) {
         if (manlyModel == null) {
            manlyModel = new ModelMan();
         }

         event.renderItem = false;
         float f2 = 1.3333334F;
         ItemStack held = player.getHeldItem();
         if (held != null) {
            GL11.glPushMatrix();
            manlyModel.rightArm.postRender(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (player.fishEntity != null) {
               held = new ItemStack(Items.stick);
            }

            EnumAction enumaction = null;
            if (player.getItemInUseCount() > 0) {
               enumaction = held.getItemUseAction();
            }

            IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(held, ItemRenderType.EQUIPPED);
            boolean is3D = customRenderer != null && customRenderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED, held, ItemRendererHelper.BLOCK_3D);
            if (!is3D && (!(held.getItem() instanceof ItemBlock) || !RenderBlocks.renderItemIn3d(Block.getBlockFromItem(held.getItem()).getRenderType()))) {
               if (held.getItem() == Items.bow) {
                  f2 = 0.625F;
                  GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                  GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                  GL11.glScalef(f2, -f2, f2);
                  GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
               } else if (held.getItem().isFull3D()) {
                  f2 = 0.625F;
                  if (held.getItem().shouldRotateAroundWhenRendering()) {
                     GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                     GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                  }

                  if (player.getItemInUseCount() > 0 && enumaction == EnumAction.block) {
                     GL11.glTranslatef(0.05F, 0.0F, -0.1F);
                     GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                     GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
                  }

                  GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
                  GL11.glScalef(f2, -f2, f2);
                  GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
               } else {
                  f2 = 0.375F;
                  GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                  GL11.glScalef(f2, f2, f2);
                  GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                  GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
               }
            } else {
               f2 = 0.5F;
               GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
               f2 *= 0.75F;
               GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(-f2, -f2, f2);
            }

            if (held.getItem().requiresMultipleRenderPasses()) {
               for (int k = 0; k < held.getItem().getRenderPasses(held.getItemDamage()); k++) {
                  int i = held.getItem().getColorFromItemStack(held, k);
                  float f12 = (i >> 16 & 0xFF) / 255.0F;
                  float f3 = (i >> 8 & 0xFF) / 255.0F;
                  float f4 = (i & 0xFF) / 255.0F;
                  GL11.glColor4f(f12, f3, f4, 1.0F);
                  RenderManager.instance.itemRenderer.renderItem(player, held, k);
               }
            } else {
               int k = held.getItem().getColorFromItemStack(held, 0);
               float f11 = (k >> 16 & 0xFF) / 255.0F;
               float f12 = (k >> 8 & 0xFF) / 255.0F;
               float f3 = (k & 0xFF) / 255.0F;
               GL11.glColor4f(f11, f12, f3, 1.0F);
               RenderManager.instance.itemRenderer.renderItem(player, held, 0);
            }

            GL11.glPopMatrix();
         }
      }
   }

   private static ModelRenderer getBoxFromType(RenderPlayer renderer, IArmorDisableModel.EnumPlayerPart part) {
      switch (part) {
         case BODY:
            return renderer.modelBipedMain.bipedBody;
         case HAT:
            return renderer.modelBipedMain.bipedHeadwear;
         case HEAD:
            return renderer.modelBipedMain.bipedHead;
         case LEFT_ARM:
            return renderer.modelBipedMain.bipedLeftArm;
         case LEFT_LEG:
            return renderer.modelBipedMain.bipedLeftLeg;
         case RIGHT_ARM:
            return renderer.modelBipedMain.bipedRightArm;
         case RIGHT_LEG:
            return renderer.modelBipedMain.bipedRightLeg;
         default:
            return null;
      }
   }

   @SubscribeEvent
   public void onDrawHighlight(DrawBlockHighlightEvent event) {
      EntityPlayer player = MainRegistry.proxy.me();
      if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemBlock) {
         Block b = Block.getBlockFromItem(player.getHeldItem().getItem());
         if (b instanceof BlockDummyable) {
            ((BlockDummyable)b).drawPlacementHighlight(player, event.partialTicks);
            event.setCanceled(true);
            return;
         }
      }

      if (player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.gun_drill) {
         XFactoryDrill.drawBlockHighlight(player, player.getHeldItem(), event.partialTicks);
         event.setCanceled(true);
      } else {
         MovingObjectPosition mop = event.target;
         if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
            Block b = event.player.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
            if (b instanceof ICustomBlockHighlight) {
               ICustomBlockHighlight cus = (ICustomBlockHighlight)b;
               if (cus.shouldDrawHighlight(event.player.worldObj, mop.blockX, mop.blockY, mop.blockZ)) {
                  cus.drawHighlight(event, event.player.worldObj, mop.blockX, mop.blockY, mop.blockZ);
                  event.setCanceled(true);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void worldTick(WorldTickEvent event) {
      if (event.phase == Phase.START && RadiationConfig.enableSootFog) {
         float step = 0.05F;
         float soot = PermaSyncHandler.pollution[PollutionHandler.PollutionType.SOOT.ordinal()];
         if (Math.abs(this.renderSoot - soot) < step) {
            this.renderSoot = soot;
         } else if (this.renderSoot < soot) {
            this.renderSoot += step;
         } else if (this.renderSoot > soot) {
            this.renderSoot -= step;
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public void thickenFog(FogDensity event) {
      float soot = (float)(this.renderSoot - RadiationConfig.sootFogThreshold);
      if (soot > 0.0F && RadiationConfig.enableSootFog) {
         float farPlaneDistance = Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16;
         float fogDist = farPlaneDistance / (1.0F + soot * 5.0F / (float)RadiationConfig.sootFogDivisor);
         GL11.glFogf(2915, 0.0F);
         GL11.glFogf(2916, fogDist);
         if (GLContext.getCapabilities().GL_NV_fog_distance) {
            GL11.glFogi(34138, 34139);
         }

         event.setCanceled(true);
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public void tintFog(FogColors event) {
      EntityPlayer player = MainRegistry.proxy.me();
      if (player.worldObj.getBlock((int)Math.floor(player.posX), (int)Math.floor(player.posY), (int)Math.floor(player.posZ)).getMaterial() != Material.water) {
         Vec3 color = getFogBlendColor(
            player.worldObj, (int)Math.floor(player.posX), (int)Math.floor(player.posZ), event.red, event.green, event.blue, event.renderPartialTicks
         );
         if (color != null) {
            event.red = (float)color.xCoord;
            event.green = (float)color.yCoord;
            event.blue = (float)color.zCoord;
         }
      }

      float soot = (float)(this.renderSoot - RadiationConfig.sootFogThreshold);
      float sootColor = 0.15F;
      float sootReq = (float)RadiationConfig.sootFogDivisor;
      if (soot > 0.0F && RadiationConfig.enableSootFog) {
         float interp = Math.min(soot / sootReq, 1.0F);
         event.red = event.red * (1.0F - interp) + sootColor * interp;
         event.green = event.green * (1.0F - interp) + sootColor * interp;
         event.blue = event.blue * (1.0F - interp) + sootColor * interp;
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public void onRenderHUD(net.minecraftforge.client.event.RenderGameOverlayEvent.Pre event) {
      if (event.type == ElementType.ALL && ClientConfig.BADGES_HUD.get()) {
         RenderScreenOverlay.renderBadges(event.resolution, Minecraft.getMinecraft().ingameGUI);
      }

      if (event.type == ElementType.HOTBAR
         && ModEventHandlerClient.shakeTimestamp + 1500L - System.currentTimeMillis() > 0L
         && ClientConfig.NUKE_HUD_SHAKE.get()) {
         double mult = (ModEventHandlerClient.shakeTimestamp + 1500L - System.currentTimeMillis()) / 1500.0 * 2.0;
         double horizontal = MathHelper.clamp_double(Math.sin(System.currentTimeMillis() * 0.02), -0.7, 0.7) * 15.0;
         double vertical = MathHelper.clamp_double(Math.sin(System.currentTimeMillis() * 0.01 + 2.0), -0.7, 0.7) * 3.0;
         GL11.glTranslated(horizontal * mult, vertical * mult, 0.0);
      }
   }

   @SubscribeEvent
   public void onRenderHand(RenderHandEvent event) {
      ItemStack toRender = Minecraft.getMinecraft().entityRenderer.itemRenderer.itemToRender;
      if (toRender != null) {
         IItemRenderer renderer = MinecraftForgeClient.getItemRenderer(toRender, ItemRenderType.EQUIPPED_FIRST_PERSON);
         if (renderer instanceof ItemRenderWeaponBase) {
            ((ItemRenderWeaponBase)renderer).setPerspectiveAndRender(toRender, event.partialTicks);
            event.setCanceled(true);
         }
      }
   }

   public static Vec3 getFogBlendColor(World world, int playerX, int playerZ, float red, float green, float blue, double partialTicks) {
      long millis = Clock.get_ms() - fogTimer;
      if (playerX == fogX && playerZ == fogZ && fogInit && millis < 3000L) {
         return fogRGBMultiplier;
      } else {
         fogInit = true;
         fogTimer = Clock.get_ms();
         GameSettings settings = Minecraft.getMinecraft().gameSettings;
         int[] ranges = ForgeModContainer.blendRanges;
         int distance = 0;
         if (settings.fancyGraphics && settings.renderDistanceChunks >= 0) {
            distance = ranges[Math.min(settings.renderDistanceChunks, ranges.length - 1)];
         }

         float r = 0.0F;
         float g = 0.0F;
         float b = 0.0F;
         int divider = 0;
         doesBiomeApply = false;

         for (int x = -distance; x <= distance; x++) {
            for (int z = -distance; z <= distance; z++) {
               BiomeGenBase biome = world.getBiomeGenForCoords(playerX + x, playerZ + z);
               Vec3 color = getBiomeFogColors(world, biome, red, green, blue, partialTicks);
               r = (float)(r + color.xCoord);
               g = (float)(g + color.yCoord);
               b = (float)(b + color.zCoord);
               divider++;
            }
         }

         fogX = playerX;
         fogZ = playerZ;
         if (doesBiomeApply) {
            fogRGBMultiplier = Vec3.createVectorHelper(r / divider, g / divider, b / divider);
         } else {
            fogRGBMultiplier = null;
         }

         return fogRGBMultiplier;
      }
   }

   public static Vec3 getBiomeFogColors(World world, BiomeGenBase biome, float r, float g, float b, double partialTicks) {
      if (biome instanceof BiomeGenCraterBase) {
         int color = biome.getSkyColorByTemp(biome.temperature);
         r = ((color & 0xFF0000) >> 16) / 255.0F;
         g = ((color & 0xFF00) >> 8) / 255.0F;
         b = (color & 0xFF) / 255.0F;
         float celestialAngle = world.getCelestialAngle((float)partialTicks);
         float skyBrightness = MathHelper.clamp_float(MathHelper.cos(celestialAngle * (float) Math.PI * 2.0F) * 2.0F + 0.5F, 0.0F, 1.0F);
         r *= skyBrightness;
         g *= skyBrightness;
         b *= skyBrightness;
         doesBiomeApply = true;
      }

      return Vec3.createVectorHelper(r, g, b);
   }
}
