package com.hbm.main;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockAshes;
import com.hbm.blocks.generic.BlockRebar;
import com.hbm.config.ClientConfig;
import com.hbm.config.GeneralConfig;
import com.hbm.entity.mob.EntityHunterChopper;
import com.hbm.entity.projectile.EntityChopperMine;
import com.hbm.entity.train.EntityRailCarRidable;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.ArmorModHandler;
import com.hbm.handler.HTTPHandler;
import com.hbm.handler.HazmatRegistry;
import com.hbm.handler.HbmKeybinds;
import com.hbm.handler.ImpactWorldHandler;
import com.hbm.hazard.HazardSystem;
import com.hbm.interfaces.IHoldableWeapon;
import com.hbm.interfaces.IItemHUD;
import com.hbm.interfaces.Spaghetti;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.gui.GUIArmorTable;
import com.hbm.inventory.gui.GUIScreenPreview;
import com.hbm.inventory.gui.GUIScreenWikiRender;
import com.hbm.inventory.gui.LoadingScreenRendererNT;
import com.hbm.items.ItemCustomLore;
import com.hbm.items.ModItems;
import com.hbm.items.armor.ArmorFSB;
import com.hbm.items.armor.ArmorFSBPowered;
import com.hbm.items.armor.ArmorNo9;
import com.hbm.items.armor.ItemArmorMod;
import com.hbm.items.armor.JetpackBase;
import com.hbm.items.armor.JetpackFueledBase;
import com.hbm.items.machine.ItemDepletedFuel;
import com.hbm.items.machine.ItemFluidDuct;
import com.hbm.items.machine.ItemRBMKPellet;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.lib.Library;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.qmaw.GuiQMAW;
import com.hbm.qmaw.QMAWLoader;
import com.hbm.qmaw.QuickManualAndWiki;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.render.block.ct.CTStitchReceiver;
import com.hbm.render.item.weapon.sedna.ItemRenderWeaponBase;
import com.hbm.render.util.RenderAccessoryUtility;
import com.hbm.render.util.RenderOverhead;
import com.hbm.render.util.RenderScreenOverlay;
import com.hbm.render.util.SoyuzPronter;
import com.hbm.render.world.RenderNTMSkyboxChainloader;
import com.hbm.render.world.RenderNTMSkyboxImpact;
import com.hbm.sound.MovingSoundChopper;
import com.hbm.sound.MovingSoundChopperMine;
import com.hbm.sound.MovingSoundCrashing;
import com.hbm.sound.MovingSoundPlayerLoop;
import com.hbm.tileentity.bomb.TileEntityNukeCustom;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorUtil;
import com.hbm.util.Clock;
import com.hbm.util.DamageResistanceHandler;
import com.hbm.util.ItemStackUtil;
import com.hbm.util.LoggingUtil;
import com.hbm.util.ShadyUtil;
import com.hbm.util.Tuple;
import com.hbm.util.Vec3NT;
import com.hbm.util.i18n.I18nUtil;
import com.hbm.wiaj.GuiWorldInAJar;
import com.hbm.wiaj.cannery.CanneryBase;
import com.hbm.wiaj.cannery.Jars;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C0CPacketInput;
import net.minecraft.network.play.client.C03PacketPlayer.C05PacketPlayerLook;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderSurface;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderItemInFrameEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Post;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.client.event.RenderPlayerEvent.SetArmorModel;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class ModEventHandlerClient {
   public static final int flashDuration = 5000;
   public static long flashTimestamp;
   public static final int shakeDuration = 1500;
   public static long shakeTimestamp;
   public static boolean ducked = false;
   private static long canneryTimestamp;
   private static RecipesCommon.ComparableStack lastCannery = null;
   private static long qmawTimestamp;
   private static QuickManualAndWiki lastQMAW = null;
   private ResourceLocation ashes = new ResourceLocation("hbm:textures/misc/overlay_ash.png");
   public static int currentBrightness = 0;
   public static int lastBrightness = 0;
   static boolean isRenderingItems = false;
   public static boolean renderLodeStar = false;
   public static long lastStarCheck = 0L;
   public static long lastLoadScreenReplacement = 0L;
   public static int loadingScreenReplacementRetry = 0;
   public static IIcon particleBase;
   public static IIcon particleLeaf;
   public static IIcon particleSplash;
   public static IIcon particleAshes;
   private static final ResourceLocation poster = new ResourceLocation("hbm:textures/models/misc/poster.png");
   private static final ResourceLocation poster_cat = new ResourceLocation("hbm:textures/models/misc/poster_cat.png");

   @SubscribeEvent
   public void onOverlayRender(Pre event) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      if (event.type == ElementType.CROSSHAIRS && flashTimestamp + 5000L - Clock.get_ms() > 0L && ClientConfig.NUKE_HUD_FLASH.get()) {
         int width = event.resolution.getScaledWidth();
         int height = event.resolution.getScaledHeight();
         Tessellator tess = Tessellator.instance;
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         GL11.glAlphaFunc(518, 0.0F);
         GL11.glDepthMask(false);
         tess.startDrawingQuads();
         float brightness = (float)(flashTimestamp + 5000L - Clock.get_ms()) / 5000.0F;
         tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, brightness * 1.0F);
         tess.addVertex(width, 0.0, 0.0);
         tess.addVertex(0.0, 0.0, 0.0);
         tess.addVertex(0.0, height, 0.0);
         tess.addVertex(width, height, 0.0);
         tess.draw();
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glEnable(3553);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glDepthMask(true);
      } else {
         if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof IItemHUD) {
            ((IItemHUD)player.getHeldItem().getItem()).renderHUD(event, event.type, player, player.getHeldItem());
         }

         if (event.type == ElementType.HOTBAR
            && (!ArmorFSB.hasFSBArmor(player) || !((ArmorFSB)player.inventory.armorInventory[2].getItem()).customGeiger)
            && player.inventory.hasItem(ModItems.geiger_counter)) {
            float rads = HbmLivingProps.getRadiation(player);
            RenderScreenOverlay.renderRadCounter(event.resolution, rads, Minecraft.getMinecraft().ingameGUI);
         }

         if (event.type == ElementType.CROSSHAIRS && ClientConfig.DODD_RBMK_DIAGNOSTIC.get()) {
            Minecraft mc = Minecraft.getMinecraft();
            World world = mc.theWorld;
            MovingObjectPosition mop = mc.objectMouseOver;
            if (mop != null) {
               if (mop.typeOfHit != MovingObjectType.BLOCK) {
                  if (mop.typeOfHit == MovingObjectType.ENTITY) {
                     Entity entity = mop.entityHit;
                     if (entity instanceof ILookOverlay) {
                        ((ILookOverlay)entity).printHook(event, world, 0, 0, 0);
                     }
                  }
               } else {
                  if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ILookOverlay) {
                     ((ILookOverlay)player.getHeldItem().getItem()).printHook(event, world, mop.blockX, mop.blockY, mop.blockZ);
                  } else if (world.getBlock(mop.blockX, mop.blockY, mop.blockZ) instanceof ILookOverlay) {
                     ((ILookOverlay)world.getBlock(mop.blockX, mop.blockY, mop.blockZ)).printHook(event, world, mop.blockX, mop.blockY, mop.blockZ);
                  }

                  if (ClientConfig.SHOW_BLOCK_META_OVERLAY.get()) {
                     Block b = world.getBlock(mop.blockX, mop.blockY, mop.blockZ);
                     int i = world.getBlockMetadata(mop.blockX, mop.blockY, mop.blockZ);
                     List<String> text = new ArrayList<>();
                     text.add(b.getUnlocalizedName());
                     text.add("Meta: " + i);
                     ILookOverlay.printGeneric(event, "DEBUG", 16776960, 67371008, text);
                  }
               }

               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }

         for (int i = 0; i < HbmAnimations.hotbar.length; i++) {
            for (int j = 0; j < HbmAnimations.hotbar[i].length; j++) {
               HbmAnimations.Animation animation = HbmAnimations.hotbar[i][j];
               if (animation != null && !animation.holdLastFrame) {
                  long time = Clock.get_ms() - animation.startMillis;
                  if (time > animation.animation.getDuration()) {
                     HbmAnimations.hotbar[i][j] = null;
                  }
               }
            }
         }

         if (!ducked && Keyboard.isKeyDown(24) && Minecraft.getMinecraft().currentScreen == null) {
            ducked = true;
            PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(0, 0, 0, 999, 0));
         }

         ItemStack held = player.getHeldItem();
         if (held != null
            && held.getItem() instanceof ItemGunBaseNT
            && ItemGunBaseNT.aimingProgress == ItemGunBaseNT.prevAimingProgress
            && ItemGunBaseNT.aimingProgress == 1.0F
            && event.type == ElementType.HOTBAR) {
            ItemGunBaseNT gun = (ItemGunBaseNT)held.getItem();
            GunConfig cfg = gun.getConfig(held, 0);
            if (cfg.getScopeTexture(held) != null) {
               ScaledResolution resolution = event.resolution;
               RenderScreenOverlay.renderScope(resolution, cfg.getScopeTexture(held));
            }
         }

         if (held != null
            && held.getItem() instanceof ItemGunBaseNT
            && Minecraft.getMinecraft().ingameGUI.highlightingItemStack != null
            && Minecraft.getMinecraft().ingameGUI.highlightingItemStack.getItem() == held.getItem()) {
            Minecraft.getMinecraft().ingameGUI.highlightingItemStack = held;
         }

         ItemStack helmet = player.inventory.armorInventory[3];
         if (helmet != null && helmet.getItem() instanceof ArmorFSB) {
            ((ArmorFSB)helmet.getItem()).handleOverlay(event, player);
         }

         if (!event.isCanceled() && event.type == ElementType.HOTBAR) {
            HbmPlayerProps props = HbmPlayerProps.getData(player);
            if (props.getDashCount() > 0) {
               RenderScreenOverlay.renderDashBar(event.resolution, Minecraft.getMinecraft().ingameGUI, props);
            }
         }
      }
   }

   @SubscribeEvent(
      receiveCanceled = true
   )
   public void onHUDRenderShield(Pre event) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      if (event.type == ElementType.ARMOR) {
         HbmPlayerProps props = HbmPlayerProps.getData(player);
         if (props.getEffectiveMaxShield() > 0.0F) {
            RenderScreenOverlay.renderShieldBar(event.resolution, Minecraft.getMinecraft().ingameGUI);
         }
      }
   }

   private List<Tuple.Pair<Float, Integer>> getBars(ItemStack stack, EntityPlayer player) {
      List<Tuple.Pair<Float, Integer>> bars = new ArrayList<>();
      if (stack.getItem() instanceof ArmorFSBPowered && ArmorFSBPowered.hasFSBArmorIgnoreCharge(player)) {
         float charge = 1.0F - (float)((ArmorFSBPowered)stack.getItem()).getDurabilityForDisplay(stack);
         bars.add(new Tuple.Pair<>(charge, 65280));
      }

      if (stack.getItem() instanceof JetpackFueledBase) {
         JetpackFueledBase jetpack = (JetpackFueledBase)stack.getItem();
         float fuel = (float)JetpackFueledBase.getFuel(stack) / jetpack.maxFuel;
         bars.add(new Tuple.Pair<>(fuel, jetpack.fuel.getColor()));
      }

      return bars;
   }

   @SubscribeEvent(
      receiveCanceled = true,
      priority = EventPriority.LOW
   )
   public void onHUDRenderBar(Post event) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      Tessellator tess = Tessellator.instance;
      if (event.type == ElementType.ARMOR) {
         List<List<Tuple.Pair<Float, Integer>>> barsList = new ArrayList<>();

         for (int i = 0; i < 4; i++) {
            barsList.add(new ArrayList<>());
            ItemStack stack = player.inventory.armorInventory[i];
            if (stack != null) {
               barsList.get(i).addAll(this.getBars(stack, player));
               if (ArmorModHandler.hasMods(stack)) {
                  for (ItemStack mod : ArmorModHandler.pryMods(stack)) {
                     if (mod != null) {
                        barsList.get(i).addAll(this.getBars(mod, player));
                     }
                  }
               }
            }
         }

         GL11.glDisable(3553);
         tess.startDrawingQuads();
         if (ForgeHooks.getTotalArmorValue(player) == 0) {
            GuiIngameForge.left_height -= 10;
         }

         int width = event.resolution.getScaledWidth();
         int height = event.resolution.getScaledHeight();
         int left = width / 2 - 91;

         for (List<Tuple.Pair<Float, Integer>> bars : barsList) {
            if (!bars.isEmpty()) {
               int top = height - GuiIngameForge.left_height + 7;

               for (int ix = 0; ix < bars.size(); ix++) {
                  float val = (Float)bars.get(ix).key;
                  int hstart;
                  int hend;
                  if (ix == 0) {
                     hstart = left;
                     hend = left + (bars.size() == 1 ? 81 : 40);
                  } else {
                     int bl = (int)Math.ceil(40.0F / (bars.size() - 1));
                     hstart = left + 41 + bl * (ix - 1);
                     hend = ix == bars.size() - 1 ? left + 81 : hstart + bl;
                     if (ix != 1) {
                        hstart++;
                     }
                  }

                  tess.setColorOpaque_F(0.25F, 0.25F, 0.25F);
                  tess.addVertex(hstart, top - 1, 0.0);
                  tess.addVertex(hstart, top + 2, 0.0);
                  tess.addVertex(hend, top + 2, 0.0);
                  tess.addVertex(hend, top - 1, 0.0);
                  float valx = hstart + (hend - hstart - 1) * val;
                  int color = (Integer)bars.get(ix).value;
                  float r = (color >> 16 & 0xFF) / 255.0F;
                  float g = (color >> 8 & 0xFF) / 255.0F;
                  float b = (color & 0xFF) / 255.0F;
                  tess.setColorOpaque_F(r, g, b);
                  tess.addVertex(hstart + 1, top, 0.0);
                  tess.addVertex(hstart + 1, top + 1, 0.0);
                  tess.addVertex(valx, top + 1, 0.0);
                  tess.addVertex(valx, top, 0.0);
               }

               GuiIngameForge.left_height += 4;
            }
         }

         tess.draw();
         GL11.glEnable(3553);
      }
   }

   @SubscribeEvent
   public void setupFOV(FOVUpdateEvent event) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      ItemStack held = player.getHeldItem();
      if (held != null) {
         IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(held, ItemRenderType.EQUIPPED);
         if (customRenderer instanceof ItemRenderWeaponBase) {
            ItemRenderWeaponBase renderGun = (ItemRenderWeaponBase)customRenderer;
            event.newfov = renderGun.getViewFOV(held, event.fov);
         }
      }
   }

   @SubscribeEvent
   public void preRenderEvent(net.minecraftforge.client.event.RenderPlayerEvent.Pre event) {
      RenderPlayer renderer = event.renderer;
      AbstractClientPlayer player = (AbstractClientPlayer)event.entityPlayer;
      PotionEffect invis = player.getActivePotionEffect(Potion.invisibility);
      if (invis != null && invis.getAmplifier() > 0) {
         event.setCanceled(true);
      }

      if (player.getDisplayName().toLowerCase(Locale.US).equals("martmn")) {
         event.setCanceled(true);
         float pX = (float)(player.prevPosX + (player.posX - player.prevPosX) * event.partialRenderTick);
         float pY = (float)(player.prevPosY + (player.posY - player.prevPosY) * event.partialRenderTick);
         float pZ = (float)(player.prevPosZ + (player.posZ - player.prevPosZ) * event.partialRenderTick);
         EntityPlayer me = Minecraft.getMinecraft().thePlayer;
         float mX = (float)(me.prevPosX + (me.posX - me.prevPosX) * event.partialRenderTick);
         float mY = (float)(me.prevPosY + (me.posY - me.prevPosY) * event.partialRenderTick);
         float mZ = (float)(me.prevPosZ + (me.posZ - me.prevPosZ) * event.partialRenderTick);
         Minecraft.getMinecraft().renderEngine.bindTexture(new ResourceLocation("hbm:textures/particle/fart.png"));
         GL11.glPushMatrix();
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         GL11.glTranslatef(pX - mX, pY - mY + 0.75F - (float)player.getYOffset(), pZ - mZ);
         GL11.glRotatef(-me.rotationYaw, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(me.rotationPitch, 1.0F, 0.0F, 0.0F);
         Tessellator t = Tessellator.instance;
         t.startDrawingQuads();
         t.setBrightness(240);
         t.addVertexWithUV(-1.0, 1.0, 0.0, 0.0, 0.0);
         t.addVertexWithUV(1.0, 1.0, 0.0, 1.0, 0.0);
         t.addVertexWithUV(1.0, -1.0, 0.0, 1.0, 1.0);
         t.addVertexWithUV(-1.0, -1.0, 0.0, 0.0, 1.0);
         t.draw();
         GL11.glEnable(2896);
         GL11.glPopMatrix();
      }

      ResourceLocation cloak = RenderAccessoryUtility.getCloakFromPlayer(player);
      if (cloak != null) {
         player.func_152121_a(Type.CAPE, cloak);
      }

      if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof IHoldableWeapon) {
         renderer.modelBipedMain.aimedBow = true;
         renderer.modelArmor.aimedBow = true;
         renderer.modelArmorChestplate.aimedBow = true;
      }
   }

   @SubscribeEvent
   public void onRenderArmorEvent(SetArmorModel event) {
      EntityPlayer player = event.entityPlayer;

      for (int i = 0; i < 4; i++) {
         ItemStack armor = player.getCurrentArmor(i);
         if (armor != null && ArmorModHandler.hasMods(armor)) {
            for (ItemStack mod : ArmorModHandler.pryMods(armor)) {
               if (mod != null && mod.getItem() instanceof ItemArmorMod) {
                  ((ItemArmorMod)mod.getItem()).modRender(event, armor);
               }
            }
         }

         if (armor != null && armor.getItem() instanceof JetpackBase) {
            ((ItemArmorMod)armor.getItem()).modRender(event, armor);
         }
      }

      if (player.getCurrentArmor(2) == null && !player.isPotionActive(Potion.invisibility)) {
         if (player.getUniqueID().toString().equals(ShadyUtil.HbMinecraft) || player.getDisplayName().equals("HbMinecraft")) {
            RenderAccessoryUtility.renderWings(event, 2);
         }

         if (player.getUniqueID().toString().equals(ShadyUtil.the_NCR) || player.getDisplayName().equals("the_NCR")) {
            RenderAccessoryUtility.renderWings(event, 3);
         }

         if (player.getUniqueID().toString().equals(ShadyUtil.Barnaby99_x) || player.getDisplayName().equals("pheo7")) {
            RenderAccessoryUtility.renderAxePack(event);
         }

         if (player.getUniqueID().toString().equals(ShadyUtil.LePeeperSauvage) || player.getDisplayName().equals("LePeeperSauvage")) {
            RenderAccessoryUtility.renderFaggot(event);
         }
      }
   }

   @SubscribeEvent
   @Spaghetti("please get this shit out of my face")
   public void onPlaySound(PlaySoundEvent17 e) {
      Minecraft mc = Minecraft.getMinecraft();
      ResourceLocation r = e.sound.getPositionedSoundLocation();
      WorldClient wc = mc.theWorld;
      if (r.toString().equals("hbm:misc.nullChopper")
         && Library.getClosestChopperForSound(wc, e.sound.getXPosF(), e.sound.getYPosF(), e.sound.getZPosF(), 2.0) != null) {
         EntityHunterChopper ent = Library.getClosestChopperForSound(wc, e.sound.getXPosF(), e.sound.getYPosF(), e.sound.getZPosF(), 2.0);
         if (MovingSoundPlayerLoop.getSoundByPlayer(ent, MovingSoundPlayerLoop.EnumHbmSound.soundChopperLoop) == null) {
            MovingSoundPlayerLoop.globalSoundList
               .add(new MovingSoundChopper(new ResourceLocation("hbm:entity.chopperFlyingLoop"), ent, MovingSoundPlayerLoop.EnumHbmSound.soundChopperLoop));
            MovingSoundPlayerLoop.getSoundByPlayer(ent, MovingSoundPlayerLoop.EnumHbmSound.soundChopperLoop).setVolume(10.0F);
         }
      }

      if (r.toString().equals("hbm:misc.nullCrashing")
         && Library.getClosestChopperForSound(wc, e.sound.getXPosF(), e.sound.getYPosF(), e.sound.getZPosF(), 2.0) != null) {
         EntityHunterChopper ent = Library.getClosestChopperForSound(wc, e.sound.getXPosF(), e.sound.getYPosF(), e.sound.getZPosF(), 2.0);
         if (MovingSoundPlayerLoop.getSoundByPlayer(ent, MovingSoundPlayerLoop.EnumHbmSound.soundCrashingLoop) == null) {
            MovingSoundPlayerLoop.globalSoundList
               .add(new MovingSoundCrashing(new ResourceLocation("hbm:entity.chopperCrashingLoop"), ent, MovingSoundPlayerLoop.EnumHbmSound.soundCrashingLoop));
            MovingSoundPlayerLoop.getSoundByPlayer(ent, MovingSoundPlayerLoop.EnumHbmSound.soundCrashingLoop).setVolume(10.0F);
         }
      }

      if (r.toString().equals("hbm:misc.nullMine")
         && Library.getClosestMineForSound(wc, e.sound.getXPosF(), e.sound.getYPosF(), e.sound.getZPosF(), 2.0) != null) {
         EntityChopperMine ent = Library.getClosestMineForSound(wc, e.sound.getXPosF(), e.sound.getYPosF(), e.sound.getZPosF(), 2.0);
         if (MovingSoundPlayerLoop.getSoundByPlayer(ent, MovingSoundPlayerLoop.EnumHbmSound.soundMineLoop) == null) {
            MovingSoundPlayerLoop.globalSoundList
               .add(new MovingSoundChopperMine(new ResourceLocation("hbm:entity.chopperMineLoop"), ent, MovingSoundPlayerLoop.EnumHbmSound.soundMineLoop));
            MovingSoundPlayerLoop.getSoundByPlayer(ent, MovingSoundPlayerLoop.EnumHbmSound.soundMineLoop).setVolume(10.0F);
         }
      }

      for (MovingSoundPlayerLoop sounds : MovingSoundPlayerLoop.globalSoundList) {
         if (!sounds.init || sounds.isDonePlaying()) {
            sounds.init = true;
            sounds.setDone(false);
            mc.getSoundHandler().playSound(sounds);
         }
      }
   }

   @SubscribeEvent
   public void drawTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.itemStack;
      List<String> list = event.toolTip;
      DamageResistanceHandler.addInfo(stack, list);
      List<ArmorRegistry.HazardClass> hazInfo = ArmorRegistry.hazardClasses.get(stack.getItem());
      if (hazInfo != null) {
         if (Keyboard.isKeyDown(42)) {
            list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("hazard.prot"));

            for (ArmorRegistry.HazardClass clazz : hazInfo) {
               list.add(EnumChatFormatting.YELLOW + "  " + I18nUtil.resolveKey(clazz.lang));
            }
         } else {
            list.add(
               EnumChatFormatting.DARK_GRAY
                  + ""
                  + EnumChatFormatting.ITALIC
                  + "Hold <"
                  + EnumChatFormatting.YELLOW
                  + ""
                  + EnumChatFormatting.ITALIC
                  + "LSHIFT"
                  + EnumChatFormatting.DARK_GRAY
                  + ""
                  + EnumChatFormatting.ITALIC
                  + "> to display protection info"
            );
         }
      }

      double rad = HazmatRegistry.getResistance(stack);
      rad = (int)(rad * 1000.0) / 1000.0;
      if (rad > 0.0) {
         list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("trait.radResistance", rad));
      }

      if (stack.getItem() instanceof ItemArmor && ArmorModHandler.hasMods(stack)) {
         if (!Keyboard.isKeyDown(42) && !(Minecraft.getMinecraft().currentScreen instanceof GUIArmorTable)) {
            list.add(
               EnumChatFormatting.DARK_GRAY
                  + ""
                  + EnumChatFormatting.ITALIC
                  + "Hold <"
                  + EnumChatFormatting.YELLOW
                  + ""
                  + EnumChatFormatting.ITALIC
                  + "LSHIFT"
                  + EnumChatFormatting.DARK_GRAY
                  + ""
                  + EnumChatFormatting.ITALIC
                  + "> to display installed armor mods"
            );
         } else {
            list.add(EnumChatFormatting.YELLOW + "Mods:");
            ItemStack[] mods = ArmorModHandler.pryMods(stack);

            for (int i = 0; i < 8; i++) {
               if (mods[i] != null && mods[i].getItem() instanceof ItemArmorMod) {
                  ((ItemArmorMod)mods[i].getItem()).addDesc(list, mods[i], stack);
               }
            }
         }
      }

      HazardSystem.addFullTooltip(stack, event.entityPlayer, list);
      if (event.showAdvancedItemTooltips && ClientConfig.ITEM_TOOLTIP_SHOW_OREDICT.get()) {
         List<String> names = ItemStackUtil.getOreDictNames(stack);
         if (names.size() > 0) {
            list.add(EnumChatFormatting.BLUE + "Ore Dict:");

            for (String s : names) {
               list.add(EnumChatFormatting.AQUA + " -" + s);
            }
         }
      }

      RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(stack).makeSingular();
      if (ClientConfig.ITEM_TOOLTIP_SHOW_CUSTOM_NUKE.get()) {
         TileEntityNukeCustom.CustomNukeEntry entry = TileEntityNukeCustom.entries.get(comp);
         if (entry != null) {
            if (!list.isEmpty()) {
               list.add("");
            }

            if (entry.entry == TileEntityNukeCustom.EnumEntryType.ADD) {
               list.add(EnumChatFormatting.GOLD + "Adds " + entry.value + " to the custom nuke stage " + entry.type);
            }

            if (entry.entry == TileEntityNukeCustom.EnumEntryType.MULT) {
               list.add(EnumChatFormatting.GOLD + "Adds multiplier " + entry.value + " to the custom nuke stage " + entry.type);
            }
         }
      }

      try {
         QuickManualAndWiki qmaw = QMAWLoader.triggers.get(comp);
         if (qmaw == null) {
            qmaw = QMAWLoader.triggers.get(new RecipesCommon.ComparableStack(comp.item, 1, 32767));
         }

         if (qmaw != null) {
            list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("qmaw.tab", Keyboard.getKeyName(HbmKeybinds.qmaw.getKeyCode())));
            lastQMAW = qmaw;
            qmawTimestamp = Clock.get_ms();
         }
      } catch (Exception var11) {
         list.add(EnumChatFormatting.RED + "Error loading cannery: " + var11.getLocalizedMessage());
      }

      try {
         CanneryBase cannery = Jars.canneries.get(comp);
         if (cannery != null) {
            list.add(
               EnumChatFormatting.GREEN
                  + I18nUtil.resolveKey("cannery.f1", Keyboard.getKeyName(42) + " + " + Keyboard.getKeyName(HbmKeybinds.qmaw.getKeyCode()))
            );
            lastCannery = comp;
            canneryTimestamp = Clock.get_ms();
         }
      } catch (Exception var10) {
         list.add(EnumChatFormatting.RED + "Error loading cannery: " + var10.getLocalizedMessage());
      }
   }

   @SideOnly(Side.CLIENT)
   public void onRenderStorm(RenderHandEvent event) {
      if (BlockAshes.ashes > 0) {
         GL11.glPushMatrix();
         Minecraft mc = Minecraft.getMinecraft();
         GL11.glRotatef(-mc.thePlayer.rotationYaw, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(mc.thePlayer.rotationPitch, 1.0F, 0.0F, 0.0F);
         ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
         GL11.glDisable(2929);
         GL11.glDepthMask(false);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glEnable(3008);
         int w = resolution.getScaledWidth();
         int h = resolution.getScaledHeight();
         double off = Clock.get_ms() / -10000.0 % 10000.0;
         double aw = 25.0;
         Tessellator tessellator = Tessellator.instance;
         int cX = currentBrightness % 65536;
         int cY = currentBrightness / 65536;
         int lX = lastBrightness % 65536;
         int lY = lastBrightness / 65536;
         float interp = (float)(mc.theWorld.getTotalWorldTime() % 20L) * 0.05F;
         if (mc.theWorld.getTotalWorldTime() == 1L) {
            lastBrightness = currentBrightness;
         }

         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (lX + (cX - lX) * interp) / 1.0F, (lY + (cY - lY) * interp) / 1.0F);
         mc.entityRenderer.enableLightmap(event.partialTicks);
         mc.getTextureManager().bindTexture(this.ashes);

         for (int i = 1; i < 3; i++) {
            GL11.glRotatef(-15.0F, 0.0F, 0.0F, 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, BlockAshes.ashes / 256.0F * 0.98F / i);
            tessellator.startDrawingQuads();
            tessellator.addVertexWithUV(-w * 0.25, h * 0.25, aw, 0.0 + off * i, 1.0);
            tessellator.addVertexWithUV(w * 0.25, h * 0.25, aw, 1.0 + off * i, 1.0);
            tessellator.addVertexWithUV(w * 0.25, -h * 0.25, aw, 1.0 + off * i, 0.0);
            tessellator.addVertexWithUV(-w * 0.25, -h * 0.25, aw, 0.0 + off * i, 0.0);
            tessellator.draw();
         }

         mc.entityRenderer.disableLightmap(event.partialTicks);
         GL11.glDepthMask(true);
         GL11.glEnable(2929);
         GL11.glDisable(3042);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }
   }

   @SubscribeEvent
   public void clientTick(ClientTickEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      ArmorNo9.updateWorldHook(mc.theWorld);
      boolean supportsHighRenderDistance = FMLClientHandler.instance().hasOptifine() || Loader.isModLoaded("angelica");
      if (mc.gameSettings.renderDistanceChunks > 16 && GeneralConfig.enableRenderDistCheck && !supportsHighRenderDistance) {
         mc.gameSettings.renderDistanceChunks = 16;
         LoggingUtil.errorWithHighlight("========================== WARNING ==========================");
         LoggingUtil.errorWithHighlight("Dangerous render distance detected: Values over 16 only work on 1.8+ or with Optifine/Angelica installed!!");
         LoggingUtil.errorWithHighlight("Set '1.25_enableRenderDistCheck' in hbm.cfg to 'false' to disable this check.");
         LoggingUtil.errorWithHighlight("========================== WARNING ==========================");
         LoggingUtil.errorWithHighlight("If you got this error after removing Optifine/Angelica: Consider deleting your option files after removing mods.");
         LoggingUtil.errorWithHighlight(
            "If you got this error after downgrading your Minecraft version: Consider using a launcher that doesn't reuse the same folders for every game instance. MultiMC for example, it's really good and it comes with a dedicated cat button. You like cats, right? Are you using the Microsoft launcher? The one launcher that turns every version switch into a tightrope act because all the old config and options files are still here because different instances all use the same folder structure instead of different folders like a competent launcher would, because some MO-RON thought that this was an acceptable way of doing things? Really? The launcher that circumcises every crashlog into indecipherable garbage, tricking oblivious people into posting that as a \"crash report\", effectively wasting everyone's time? The launcher made by the company that thought it would be HI-LA-RI-OUS to force everyone to use Microsoft accounts, effectively breaking every other launcher until they implement their terrible auth system?"
         );
         LoggingUtil.errorWithHighlight("========================== WARNING ==========================");
      }

      if (mc.theWorld != null && mc.thePlayer != null) {
         if (event.phase == Phase.START && event.side == Side.CLIENT) {
            if (BlockAshes.ashes > 256) {
               BlockAshes.ashes = 256;
            }

            if (BlockAshes.ashes > 0) {
               BlockAshes.ashes -= 2;
            }

            if (BlockAshes.ashes < 0) {
               BlockAshes.ashes = 0;
            }

            if (mc.theWorld.getTotalWorldTime() % 20L == 0L) {
               lastBrightness = currentBrightness;
               currentBrightness = mc.theWorld
                  .getLightBrightnessForSkyBlocks(
                     MathHelper.floor_double(mc.thePlayer.posX), MathHelper.floor_double(mc.thePlayer.posY), MathHelper.floor_double(mc.thePlayer.posZ), 0
                  );
            }

            if (ArmorUtil.isWearingEmptyMask(mc.thePlayer)) {
               MainRegistry.proxy.displayTooltip(EnumChatFormatting.RED + "Your mask has no filter!", 1);
            }

            if (mc.theWorld.getTotalWorldTime() % 30L == 0L) {
               long millis = System.currentTimeMillis();
               ItemRenderWeaponBase.flashMap.values().removeIf(entry -> millis - entry >= 150L);
            }
         }

         if (Keyboard.isKeyDown(HbmKeybinds.qmaw.getKeyCode()) && Keyboard.isKeyDown(42) && Minecraft.getMinecraft().currentScreen != null) {
            RecipesCommon.ComparableStack comp = canneryTimestamp > Clock.get_ms() - 100L ? lastCannery : null;
            if (comp == null) {
               ItemStack stack = getMouseOverStack();
               if (stack != null) {
                  comp = new RecipesCommon.ComparableStack(stack).makeSingular();
               }
            }

            if (comp != null) {
               CanneryBase cannery = Jars.canneries.get(comp);
               if (cannery != null) {
                  Minecraft.getMinecraft().thePlayer.closeScreen();
                  FMLCommonHandler.instance()
                     .showGuiScreen(new GuiWorldInAJar(cannery.createScript(), cannery.getName(), cannery.getIcon(), cannery.seeAlso()));
               }
            }
         }

         if (Keyboard.isKeyDown(HbmKeybinds.qmaw.getKeyCode()) && !Keyboard.isKeyDown(42) && Minecraft.getMinecraft().currentScreen != null) {
            QuickManualAndWiki qmaw = qmawTimestamp > Clock.get_ms() - 100L ? lastQMAW : null;
            if (qmaw != null) {
               Minecraft.getMinecraft().thePlayer.closeScreen();
               FMLCommonHandler.instance().showGuiScreen(new GuiQMAW(qmaw));
            }
         }

         if (Keyboard.isKeyDown(29) && Keyboard.isKeyDown(56)) {
            ItemStack stack = getMouseOverStack();
            if (stack != null) {
               stack = stack.copy();
               stack.stackSize = 1;
               Minecraft.getMinecraft().thePlayer.closeScreen();
               FMLCommonHandler.instance().showGuiScreen(new GUIScreenPreview(stack));
            }
         }

         if (!Keyboard.isKeyDown(29) || !Keyboard.isKeyDown(11) || !Keyboard.isKeyDown(2)) {
            isRenderingItems = false;
         } else if (!isRenderingItems) {
            isRenderingItems = true;
            MainRegistry.logger.info("Taking a screenshot of ALL items, if you did this by mistake: fucking lmao get rekt nerd");
            List<Item> ignoredItems = Arrays.asList(ModItems.achievement_icon, Items.spawn_egg, Item.getItemFromBlock(Blocks.mob_spawner));
            List<Class<? extends Item>> collapsedClasses = Arrays.asList(ItemRBMKPellet.class, ItemDepletedFuel.class, ItemFluidDuct.class);
            String prefix = "Gun ";
            int slotScale = 16;
            boolean ignoreNonNTM = true;
            boolean onlyGuns = true;
            List<ItemStack> stacks = new ArrayList<>();

            for (Object reg : Item.itemRegistry) {
               Item item = (Item)reg;
               if ((!ignoreNonNTM || Item.itemRegistry.getNameForObject(item).startsWith("hbm:"))
                  && !ignoredItems.contains(item)
                  && (!onlyGuns || item instanceof ItemGunBaseNT)) {
                  if (collapsedClasses.contains(item.getClass())) {
                     stacks.add(new ItemStack(item));
                  } else {
                     item.getSubItems(item, null, stacks);
                  }
               }
            }

            Minecraft.getMinecraft().thePlayer.closeScreen();
            FMLCommonHandler.instance().showGuiScreen(new GUIScreenWikiRender(stacks.toArray(new ItemStack[0]), prefix, "wiki-block-renders-256", slotScale));
         }

         EntityPlayer player = mc.thePlayer;
         if (event.phase == Phase.START) {
            float discriminator = 0.003F;
            float defaultStepSize = 0.5F;
            int newStepSize = 0;
            if (player.inventory.armorInventory[2] != null && player.inventory.armorInventory[2].getItem() instanceof ArmorFSB) {
               ArmorFSB plate = (ArmorFSB)player.inventory.armorInventory[2].getItem();
               if (ArmorFSB.hasFSBArmor(player)) {
                  newStepSize = plate.stepSize;
               }
            }

            if (newStepSize > 0) {
               player.stepHeight = newStepSize + discriminator;
            } else {
               for (int i = 1; i < 4; i++) {
                  if (player.stepHeight == i + discriminator) {
                     player.stepHeight = defaultStepSize;
                  }
               }
            }
         }

         if (event.phase == Phase.END) {
            if (ClientConfig.GUN_VISUAL_RECOIL.get()) {
               ItemGunBaseNT.offsetVertical = ItemGunBaseNT.offsetVertical + ItemGunBaseNT.recoilVertical;
               ItemGunBaseNT.offsetHorizontal = ItemGunBaseNT.offsetHorizontal + ItemGunBaseNT.recoilHorizontal;
               player.rotationPitch = player.rotationPitch - ItemGunBaseNT.recoilVertical;
               player.rotationYaw = player.rotationYaw - ItemGunBaseNT.recoilHorizontal;
               ItemGunBaseNT.recoilVertical = ItemGunBaseNT.recoilVertical * ItemGunBaseNT.recoilDecay;
               ItemGunBaseNT.recoilHorizontal = ItemGunBaseNT.recoilHorizontal * ItemGunBaseNT.recoilDecay;
               float dV = ItemGunBaseNT.offsetVertical * ItemGunBaseNT.recoilRebound;
               float dH = ItemGunBaseNT.offsetHorizontal * ItemGunBaseNT.recoilRebound;
               ItemGunBaseNT.offsetVertical -= dV;
               ItemGunBaseNT.offsetHorizontal -= dH;
               player.rotationPitch += dV;
               player.rotationYaw += dH;
            } else {
               ItemGunBaseNT.offsetVertical = 0.0F;
               ItemGunBaseNT.offsetHorizontal = 0.0F;
               ItemGunBaseNT.recoilVertical = 0.0F;
               ItemGunBaseNT.recoilHorizontal = 0.0F;
            }
         }
      }
   }

   public static ItemStack getMouseOverStack() {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.currentScreen instanceof GuiContainer) {
         ScaledResolution scaledresolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
         int width = scaledresolution.getScaledWidth();
         int height = scaledresolution.getScaledHeight();
         int mouseX = Mouse.getX() * width / mc.displayWidth;
         int mouseY = height - Mouse.getY() * height / mc.displayHeight - 1;
         GuiContainer container = (GuiContainer)mc.currentScreen;

         for (Object o : container.inventorySlots.inventorySlots) {
            Slot slot = (Slot)o;
            if (slot.getHasStack()) {
               try {
                  Method isMouseOverSlot = ReflectionHelper.findMethod(
                     GuiContainer.class, container, new String[]{"func_146981_a", "isMouseOverSlot"}, new Class[]{Slot.class, int.class, int.class}
                  );
                  if ((Boolean)isMouseOverSlot.invoke(container, slot, mouseX, mouseY)) {
                     return slot.getStack();
                  }
               } catch (Exception var11) {
               }
            }
         }
      }

      return null;
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public void onClientTickLast(ClientTickEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      long millis = Clock.get_ms();
      if (millis == 0L) {
         millis = System.currentTimeMillis();
      }

      if (GeneralConfig.enableLoadScreenReplacement
         && loadingScreenReplacementRetry < 25
         && !(mc.loadingScreen instanceof LoadingScreenRendererNT)
         && millis > lastLoadScreenReplacement + 5000L) {
         mc.loadingScreen = new LoadingScreenRendererNT(mc);
         lastLoadScreenReplacement = millis;
         loadingScreenReplacementRetry++;
      }

      if (event.phase == Phase.START && GeneralConfig.enableSkyboxes) {
         World world = mc.theWorld;
         if (world == null) {
            return;
         }

         IRenderHandler sky = world.provider.getSkyRenderer();
         if (world.provider instanceof WorldProviderSurface
            && (ImpactWorldHandler.getDustForClient(world) > 0.0F || ImpactWorldHandler.getFireForClient(world) > 0.0F)
            && !(sky instanceof RenderNTMSkyboxImpact)) {
            world.provider.setSkyRenderer(new RenderNTMSkyboxImpact());
            return;
         }

         if (world.provider.dimensionId == 0 && !(sky instanceof RenderNTMSkyboxChainloader)) {
            world.provider.setSkyRenderer(new RenderNTMSkyboxChainloader(sky));
         }

         EntityPlayer player = mc.thePlayer;
         if (lastStarCheck + 200L < millis) {
            renderLodeStar = false;
            lastStarCheck = millis;
            if (player != null) {
               Vec3NT pos = new Vec3NT(player.posX, player.posY, player.posZ);
               Vec3NT lodestarHeading = new Vec3NT(0.0, 0.0, -1.0).rotateAroundXDeg(-15.0).multiply(25.0);
               Vec3NT nextPos = new Vec3NT(pos).add(lodestarHeading.xCoord, lodestarHeading.yCoord, lodestarHeading.zCoord);
               MovingObjectPosition mop = world.func_147447_a(pos, nextPos, false, true, false);
               if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK && world.getBlock(mop.blockX, mop.blockY, mop.blockZ) == ModBlocks.glass_polarized) {
                  renderLodeStar = true;
               }
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent event) {
      EntityPlayer player = event.player;
      int x = MathHelper.floor_double(player.posX);
      int y = MathHelper.floor_double(player.posY);
      int z = MathHelper.floor_double(player.posZ);
      Block b = player.worldObj.getBlock(x, y, z);
      if (b.isLadder(player.worldObj, x, y, z, player)
         && b.getCollisionBoundingBoxFromPool(player.worldObj, x, y, z) == null
         && !player.capabilities.isFlying
         && GameSettings.isKeyDown(Minecraft.getMinecraft().gameSettings.keyBindJump)
         && player.motionY < 0.15) {
         player.motionY = 0.15;
      }
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onRenderWorldLastEvent(RenderWorldLastEvent event) {
      Clock.update();
      BlockRebar.renderRebar(Minecraft.getMinecraft().theWorld.loadedTileEntityList, event.partialTicks);
      GL11.glPushMatrix();
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double dx = player.prevPosX + (player.posX - player.prevPosX) * event.partialTicks;
      double dy = player.prevPosY + (player.posY - player.prevPosY) * event.partialTicks;
      double dz = player.prevPosZ + (player.posZ - player.prevPosZ) * event.partialTicks;
      int dist = 300;
      int x = 0;
      int y = 500;
      int z = 0;
      Vec3 vec = Vec3.createVectorHelper(x - dx, y - dy, z - dz);
      if (player.worldObj.provider.dimensionId == 0 && vec.lengthVector() < dist && !HTTPHandler.capsule.isEmpty()) {
         GL11.glTranslated(vec.xCoord, vec.yCoord, vec.zCoord);
         GL11.glPushMatrix();
         RenderHelper.enableStandardItemLighting();
         GL11.glRotated(80.0, 0.0, 0.0, 1.0);
         GL11.glRotated(30.0, 0.0, 1.0, 0.0);
         double sine = Math.sin(Clock.get_ms() * 5.0E-4) * 5.0;
         double sin3 = Math.sin(Clock.get_ms() * 5.0E-4 + (Math.PI / 2)) * 5.0;
         GL11.glRotated(sine, 0.0, 0.0, 1.0);
         GL11.glRotated(sin3, 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -3.0, 0.0);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 6500.0F, 30.0F);
         SoyuzPronter.prontCapsule();
         GL11.glRotated(Clock.get_ms() * 0.025 % 360.0, 0.0, -1.0, 0.0);
         int rand = new Random(MainRegistry.startupTime).nextInt(HTTPHandler.capsule.size());
         String msg = HTTPHandler.capsule.get(rand);
         GL11.glTranslated(0.0, 3.75, 0.0);
         GL11.glRotated(180.0, 1.0, 0.0, 0.0);
         float rot = 0.0F;

         for (char c : msg.toCharArray()) {
            GL11.glPushMatrix();
            GL11.glRotatef(rot, 0.0F, 1.0F, 0.0F);
            float width = Minecraft.getMinecraft().fontRenderer.getStringWidth(msg);
            float scale = 5.0F / width;
            rot -= Minecraft.getMinecraft().fontRenderer.getCharWidth(c) * scale * 50.0F;
            GL11.glTranslated(2.0, 0.0, 0.0);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(scale, scale, scale);
            GL11.glDisable(2884);
            Minecraft.getMinecraft().fontRenderer.drawString(String.valueOf(c), 0, 0, 16711935);
            GL11.glEnable(2884);
            GL11.glPopMatrix();
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderHelper.disableStandardItemLighting();
         GL11.glPopMatrix();
      }

      GL11.glPopMatrix();
      boolean hudOn = HbmPlayerProps.getData(player).enableHUD;
      if (hudOn) {
         RenderOverhead.renderMarkers(event.partialTicks);
         boolean thermalSights = false;
         if (ArmorFSB.hasFSBArmor(player)) {
            ItemStack plate = player.inventory.armorInventory[2];
            ArmorFSB chestplate = (ArmorFSB)plate.getItem();
            if (chestplate.thermal) {
               thermalSights = true;
            }
         }

         if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemGunBaseNT && ItemGunBaseNT.aimingProgress == 1.0F) {
            ItemGunBaseNT gun = (ItemGunBaseNT)player.getHeldItem().getItem();

            for (int i = 0; i < gun.getConfigCount(); i++) {
               if (gun.getConfig(player.getHeldItem(), i).hasThermalSights(player.getHeldItem())) {
                  thermalSights = true;
               }
            }
         }

         if (thermalSights) {
            RenderOverhead.renderThermalSight(event.partialTicks);
         }
      }

      RenderOverhead.renderActionPreview(event.partialTicks);
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public void preRenderEventFirst(net.minecraftforge.client.event.RenderLivingEvent.Pre event) {
      if (MainRegistry.proxy.isVanished(event.entity)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void preRenderEvent(net.minecraftforge.client.event.RenderLivingEvent.Pre event) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      if (ArmorFSB.hasFSBArmor(player) && HbmPlayerProps.getData(player).enableHUD) {
         ItemStack plate = player.inventory.armorInventory[2];
         ArmorFSB chestplate = (ArmorFSB)plate.getItem();
         if (chestplate.vats) {
            int count = (int)Math.min(event.entity.getMaxHealth(), 100.0F);
            int bars = (int)Math.ceil(event.entity.getHealth() * count / event.entity.getMaxHealth());
            String bar = EnumChatFormatting.RED + "";

            for (int i = 0; i < count; i++) {
               if (i == bars) {
                  bar = bar + EnumChatFormatting.RESET + "";
               }

               bar = bar + "|";
            }

            RenderOverhead.renderTag(event.entity, event.x, event.y, event.z, event.renderer, bar, chestplate.thermal);
         }
      }
   }

   @SubscribeEvent
   public void onTextureStitch(net.minecraftforge.client.event.TextureStitchEvent.Pre event) {
      if (event.map.getTextureType() == 0) {
         particleBase = event.map.registerIcon("hbm:particle/particle_base");
         particleLeaf = event.map.registerIcon("hbm:particle/dead_leaf");
         particleSplash = event.map.registerIcon("hbm:particle/particle_splash");
         particleAshes = event.map.registerIcon("hbm:particle/particle_ashes");
      }
   }

   @SubscribeEvent
   public void postTextureStitch(net.minecraftforge.client.event.TextureStitchEvent.Post event) {
      CTStitchReceiver.receivers.forEach(x -> x.postStitch());
   }

   @SubscribeEvent
   public void renderFrame(RenderItemInFrameEvent event) {
      if (event.item != null && event.item.getItem() == ModItems.flame_pony) {
         event.setCanceled(true);
         double p = 0.0625;
         double o = p * 2.75;
         GL11.glDisable(2896);
         Minecraft.getMinecraft().renderEngine.bindTexture(poster);
         Tessellator tess = Tessellator.instance;
         tess.startDrawingQuads();
         tess.addVertexWithUV(0.5, 0.5 + o, p * 0.5, 1.0, 0.0);
         tess.addVertexWithUV(-0.5, 0.5 + o, p * 0.5, 0.0, 0.0);
         tess.addVertexWithUV(-0.5, -0.5 + o, p * 0.5, 0.0, 1.0);
         tess.addVertexWithUV(0.5, -0.5 + o, p * 0.5, 1.0, 1.0);
         tess.draw();
         GL11.glEnable(2896);
      }

      if (event.item != null && event.item.getItem() == Items.paper) {
         event.setCanceled(true);
         double p = 0.0625;
         double o = p * 2.75;
         GL11.glDisable(2896);
         Minecraft.getMinecraft().renderEngine.bindTexture(poster_cat);
         Tessellator tess = Tessellator.instance;
         tess.startDrawingQuads();
         tess.addVertexWithUV(0.5, 0.5 + o, p * 0.5, 1.0, 0.0);
         tess.addVertexWithUV(-0.5, 0.5 + o, p * 0.5, 0.0, 0.0);
         tess.addVertexWithUV(-0.5, -0.5 + o, p * 0.5, 0.0, 1.0);
         tess.addVertexWithUV(0.5, -0.5 + o, p * 0.5, 1.0, 1.0);
         tess.draw();
         GL11.glEnable(2896);
      }
   }

   @SubscribeEvent
   public void worldTick(WorldTickEvent event) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      if (player != null && player.ridingEntity instanceof EntityRailCarRidable && player instanceof EntityClientPlayerMP) {
         EntityRailCarRidable train = (EntityRailCarRidable)player.ridingEntity;
         EntityClientPlayerMP client = (EntityClientPlayerMP)player;
         if (!train.shouldRiderSit()) {
            client.sendQueue.addToSendQueue(new C05PacketPlayerLook(client.rotationYaw, client.rotationPitch, client.onGround));
            client.sendQueue.addToSendQueue(new C0CPacketInput(client.moveStrafing, client.moveForward, client.movementInput.jump, client.movementInput.sneak));
         }
      }

      if (event.phase == Phase.END) {
         ItemCustomLore.updateSystem();
      }
   }

   @SubscribeEvent
   public void onOpenGUI(GuiOpenEvent event) {
      if (event.gui instanceof GuiMainMenu && ClientConfig.MAIN_MENU_WACKY_SPLASHES.get()) {
         GuiMainMenu main = (GuiMainMenu)event.gui;
         int rand = (int)(Math.random() * 150.0);
         switch (rand) {
            case 0:
               main.splashText = "Floppenheimer!";
               break;
            case 1:
               main.splashText = "i should dip my balls in sulfuric acid";
               break;
            case 2:
               main.splashText = "All answers are popbob!";
               break;
            case 3:
               main.splashText = "None may enter The Orb!";
               break;
            case 4:
               main.splashText = "Wacarb was here";
               break;
            case 5:
               main.splashText = "SpongeBoy me Bob I am overdosing on ketamine agagagagaga";
               break;
            case 6:
               main.splashText = EnumChatFormatting.RED + "I know where you live, " + System.getProperty("user.name");
               break;
            case 7:
               main.splashText = "Nice toes, now hand them over.";
               break;
            case 8:
               main.splashText = "I smell burnt toast!";
               break;
            case 9:
               main.splashText = "There are bugs under your skin!";
               break;
            case 10:
               main.splashText = "Fentanyl!";
               break;
            case 11:
               main.splashText = "Do drugs!";
               break;
            case 12:
               main.splashText = "Imagine being scared by splash texts!";
               break;
            case 13:
               main.splashText = "Semantic versioning? More like pedantic versioning.";
         }

         double d = Math.random();
         if (d < 0.025) {
            main.splashText = "Redditors aren't people!";
         }
      }
   }
}
