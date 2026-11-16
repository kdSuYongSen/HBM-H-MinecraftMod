package com.hbm.items.weapon.sedna;

import com.hbm.config.GeneralConfig;
import com.hbm.handler.HbmKeybinds;
import com.hbm.interfaces.IItemHUD;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.gui.GUIWeaponTable;
import com.hbm.items.IEquipReceiver;
import com.hbm.items.IKeybindReceiver;
import com.hbm.items.ModItems;
import com.hbm.items.armor.ArmorTrenchmaster;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import com.hbm.items.weapon.sedna.hud.IHUDComponent;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.items.weapon.sedna.mags.MagazineInfinite;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.HbmAnimationPacket;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.util.RenderScreenOverlay;
import com.hbm.sound.AudioWrapper;
import com.hbm.util.BobMathUtil;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class ItemGunBaseNT extends Item implements IKeybindReceiver, IItemHUD, IEquipReceiver {
   public long[] lastShot;
   public double shotRand = 0.0;
   public static List<Item> secrets = new ArrayList<>();
   public List<RecipesCommon.ComparableStack> recognizedMods = new ArrayList<>();
   public ItemStack defaultAmmo;
   public boolean isDefaultExpensive = false;
   public static final DecimalFormatSymbols SYMBOLS_US = new DecimalFormatSymbols(Locale.US);
   public static final DecimalFormat FORMAT_DMG = new DecimalFormat("#.##", SYMBOLS_US);
   public static float recoilVertical = 0.0F;
   public static float recoilHorizontal = 0.0F;
   public static float recoilDecay = 0.75F;
   public static float recoilRebound = 0.25F;
   public static float offsetVertical = 0.0F;
   public static float offsetHorizontal = 0.0F;
   public static final String O_GUNCONFIG = "O_GUNCONFIG_";
   public static final String KEY_DRAWN = "drawn";
   public static final String KEY_AIMING = "aiming";
   public static final String KEY_MODE = "mode_";
   public static final String KEY_WEAR = "wear_";
   public static final String KEY_TIMER = "timer_";
   public static final String KEY_STATE = "state_";
   public static final String KEY_PRIMARY = "mouse1_";
   public static final String KEY_SECONDARY = "mouse2_";
   public static final String KEY_TERTIARY = "mouse3_";
   public static final String KEY_RELOAD = "reload_";
   public static final String KEY_LASTANIM = "lastanim_";
   public static final String KEY_ANIMTIMER = "animtimer_";
   public static final String KEY_LOCKONTARGET = "lockontarget";
   public static final String KEY_LOCKEDON = "lockedon";
   public static final String KEY_CANCELRELOAD = "cancel";
   public static final String KEY_EQUIPPED = "eqipped";
   public static ConcurrentHashMap<EntityLivingBase, AudioWrapper> loopedSounds = new ConcurrentHashMap<>();
   public static float prevAimingProgress;
   public static float aimingProgress;
   protected GunConfig[] configs_DNA;
   public Function<ItemStack, String> LAMBDA_NAME_MUTATOR;
   public ItemGunBaseNT.WeaponQuality quality;

   public static void setupRecoil(float vertical, float horizontal, float decay, float rebound) {
      recoilVertical += vertical;
      recoilHorizontal += horizontal;
      recoilDecay = decay;
      recoilRebound = rebound;
   }

   public static void setupRecoil(float vertical, float horizontal) {
      setupRecoil(vertical, horizontal, 0.75F, 0.25F);
   }

   public GunConfig getConfig(ItemStack stack, int index) {
      GunConfig cfg = this.configs_DNA[index];
      return stack == null ? cfg : XWeaponModManager.eval(cfg, stack, "O_GUNCONFIG_" + index, this, index);
   }

   public int getConfigCount() {
      return this.configs_DNA.length;
   }

   public ItemGunBaseNT(ItemGunBaseNT.WeaponQuality quality, GunConfig... cfg) {
      this.setMaxStackSize(1);
      this.configs_DNA = cfg;
      this.quality = quality;
      this.lastShot = new long[cfg.length];
      int i = 0;

      while (i < cfg.length) {
         cfg[i].index = i++;
      }

      if (quality == ItemGunBaseNT.WeaponQuality.A_SIDE || quality == ItemGunBaseNT.WeaponQuality.SPECIAL || quality == ItemGunBaseNT.WeaponQuality.UTILITY) {
         this.setCreativeTab(MainRegistry.weaponTab);
      }

      if (quality == ItemGunBaseNT.WeaponQuality.LEGENDARY || quality == ItemGunBaseNT.WeaponQuality.SECRET) {
         secrets.add(this);
      }

      this.setTextureName("hbm:gun_darter");
   }

   public ItemGunBaseNT setDefaultAmmo(GunFactory.EnumAmmo ammo, int amount) {
      this.defaultAmmo = new ItemStack(ModItems.ammo_standard, amount, ammo.ordinal());
      return this;
   }

   public ItemGunBaseNT setDefaultAmmoExpensive(GunFactory.EnumAmmo ammo, int amount) {
      this.isDefaultExpensive = true;
      return this.setDefaultAmmo(ammo, amount);
   }

   public ItemGunBaseNT setNameMutator(Function<ItemStack, String> lambda) {
      this.LAMBDA_NAME_MUTATOR = lambda;
      return this;
   }

   public String getItemStackDisplayName(ItemStack stack) {
      if (this.LAMBDA_NAME_MUTATOR != null) {
         String unloc = this.LAMBDA_NAME_MUTATOR.apply(stack);
         if (unloc != null) {
            return StatCollector.translateToLocal(unloc + ".name").trim();
         }
      }

      return super.getItemStackDisplayName(stack);
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      int configs = this.configs_DNA.length;

      for (int i = 0; i < configs; i++) {
         GunConfig config = this.getConfig(stack, i);

         for (Receiver rec : config.getReceivers(stack)) {
            IMagazine mag = rec.getMagazine(stack);
            if (!(mag instanceof MagazineInfinite)) {
               list.add(
                  I18nUtil.resolveKey("gui.weapon.ammo")
                     + ": "
                     + mag.getIconForHUD(stack, player).getDisplayName()
                     + " "
                     + mag.reportAmmoStateForHUD(stack, player)
               );
            }

            float dmg = rec.getBaseDamage(stack);
            list.add(I18nUtil.resolveKey("gui.weapon.baseDamage") + ": " + FORMAT_DMG.format(dmg));
            if (mag.getType(stack, player.inventory) instanceof BulletConfig) {
               BulletConfig bullet = (BulletConfig)mag.getType(stack, player.inventory);
               int min = (int)(bullet.projectilesMin * rec.getSplitProjectiles(stack));
               int max = (int)(bullet.projectilesMax * rec.getSplitProjectiles(stack));
               list.add(
                  I18nUtil.resolveKey("gui.weapon.damageWithAmmo")
                     + ": "
                     + FORMAT_DMG.format(dmg * bullet.damageMult)
                     + (min > 1 ? " x" + (min != max ? min + "-" + max : min) : "")
               );
            }
         }

         float maxDura = config.getDurability(stack);
         if (maxDura > 0.0F) {
            int dura = MathHelper.clamp_int((int)((maxDura - getWear(stack, i)) * 100.0F / maxDura), 0, 100);
            list.add(I18nUtil.resolveKey("gui.weapon.condition") + ": " + dura + "%");
         }

         for (ItemStack upgrade : XWeaponModManager.getUpgradeItems(stack, i)) {
            list.add(EnumChatFormatting.YELLOW + upgrade.getDisplayName());
         }
      }

      switch (this.quality) {
         case A_SIDE:
            list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("gui.weapon.quality.aside"));
            break;
         case B_SIDE:
            list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("gui.weapon.quality.bside"));
            break;
         case LEGENDARY:
            list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("gui.weapon.quality.legendary"));
            break;
         case SPECIAL:
            list.add(EnumChatFormatting.AQUA + I18nUtil.resolveKey("gui.weapon.quality.special"));
            break;
         case UTILITY:
            list.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("gui.weapon.quality.utility"));
            break;
         case SECRET:
            list.add((BobMathUtil.getBlink() ? EnumChatFormatting.DARK_RED : EnumChatFormatting.RED) + I18nUtil.resolveKey("gui.weapon.quality.secret"));
            break;
         case DEBUG:
            list.add((BobMathUtil.getBlink() ? EnumChatFormatting.YELLOW : EnumChatFormatting.GOLD) + I18nUtil.resolveKey("gui.weapon.quality.debug"));
      }

      if (Minecraft.getMinecraft().currentScreen instanceof GUIWeaponTable && !this.recognizedMods.isEmpty()) {
         list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("gui.weapon.accepts") + ":");

         for (RecipesCommon.ComparableStack comp : this.recognizedMods) {
            list.add(EnumChatFormatting.RED + "  " + comp.toStack().getDisplayName());
         }
      }
   }

   @Override
   public boolean canHandleKeybind(EntityPlayer player, ItemStack stack, HbmKeybinds.EnumKeybind keybind) {
      return keybind == HbmKeybinds.EnumKeybind.GUN_PRIMARY
         || keybind == HbmKeybinds.EnumKeybind.GUN_SECONDARY
         || keybind == HbmKeybinds.EnumKeybind.GUN_TERTIARY
         || keybind == HbmKeybinds.EnumKeybind.RELOAD;
   }

   @Override
   public void handleKeybind(EntityPlayer player, ItemStack stack, HbmKeybinds.EnumKeybind keybind, boolean newState) {
      this.handleKeybind(player, player.inventory, stack, keybind, newState);
   }

   public void handleKeybind(EntityLivingBase entity, IInventory inventory, ItemStack stack, HbmKeybinds.EnumKeybind keybind, boolean newState) {
      if (GeneralConfig.enableGuns) {
         int configs = this.configs_DNA.length;

         for (int i = 0; i < configs; i++) {
            GunConfig config = this.getConfig(stack, i);
            ItemGunBaseNT.LambdaContext ctx = new ItemGunBaseNT.LambdaContext(config, entity, inventory, i);
            if (keybind == HbmKeybinds.EnumKeybind.GUN_PRIMARY && newState && !getPrimary(stack, i)) {
               if (config.getPressPrimary(stack) != null) {
                  config.getPressPrimary(stack).accept(stack, ctx);
               }

               setPrimary(stack, i, newState);
            } else if (keybind == HbmKeybinds.EnumKeybind.GUN_PRIMARY && !newState && getPrimary(stack, i)) {
               if (config.getReleasePrimary(stack) != null) {
                  config.getReleasePrimary(stack).accept(stack, ctx);
               }

               setPrimary(stack, i, newState);
            } else if (keybind == HbmKeybinds.EnumKeybind.GUN_SECONDARY && newState && !getSecondary(stack, i)) {
               if (config.getPressSecondary(stack) != null) {
                  config.getPressSecondary(stack).accept(stack, ctx);
               }

               setSecondary(stack, i, newState);
            } else if (keybind == HbmKeybinds.EnumKeybind.GUN_SECONDARY && !newState && getSecondary(stack, i)) {
               if (config.getReleaseSecondary(stack) != null) {
                  config.getReleaseSecondary(stack).accept(stack, ctx);
               }

               setSecondary(stack, i, newState);
            } else if (keybind == HbmKeybinds.EnumKeybind.GUN_TERTIARY && newState && !getTertiary(stack, i)) {
               if (config.getPressTertiary(stack) != null) {
                  config.getPressTertiary(stack).accept(stack, ctx);
               }

               setTertiary(stack, i, newState);
            } else if (keybind == HbmKeybinds.EnumKeybind.GUN_TERTIARY && !newState && getTertiary(stack, i)) {
               if (config.getReleaseTertiary(stack) != null) {
                  config.getReleaseTertiary(stack).accept(stack, ctx);
               }

               setTertiary(stack, i, newState);
            } else if (keybind == HbmKeybinds.EnumKeybind.RELOAD && newState && !getReloadKey(stack, i)) {
               if (config.getPressReload(stack) != null) {
                  config.getPressReload(stack).accept(stack, ctx);
               }

               setReloadKey(stack, i, newState);
            } else if (keybind == HbmKeybinds.EnumKeybind.RELOAD && !newState && getReloadKey(stack, i)) {
               if (config.getReleaseReload(stack) != null) {
                  config.getReleaseReload(stack).accept(stack, ctx);
               }

               setReloadKey(stack, i, newState);
            }
         }
      }
   }

   @Override
   public void onEquip(EntityPlayer player, ItemStack stack) {
      for (int i = 0; i < this.configs_DNA.length; i++) {
         if (getLastAnim(stack, i) != AnimationEnums.GunAnimation.EQUIP || getAnimTimer(stack, i) >= 5) {
            playAnimation(player, stack, AnimationEnums.GunAnimation.EQUIP, i);
            setPrimary(stack, i, false);
            setSecondary(stack, i, false);
            setTertiary(stack, i, false);
            setReloadKey(stack, i, false);
         }
      }
   }

   public static void playAnimation(EntityPlayer player, ItemStack stack, AnimationEnums.GunAnimation type, int index) {
      if (player instanceof EntityPlayerMP) {
         PacketDispatcher.wrapper.sendTo(new HbmAnimationPacket(type.ordinal(), 0, index), (EntityPlayerMP)player);
      }

      setLastAnim(stack, index, type);
      setAnimTimer(stack, index, 0);
   }

   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
      if (entity instanceof EntityLivingBase) {
         EntityPlayer player = entity instanceof EntityPlayer ? (EntityPlayer)entity : null;
         int confNo = this.configs_DNA.length;
         GunConfig[] configs = new GunConfig[confNo];
         ItemGunBaseNT.LambdaContext[] ctx = new ItemGunBaseNT.LambdaContext[confNo];

         for (int i = 0; i < confNo; i++) {
            configs[i] = this.getConfig(stack, i);
            ctx[i] = new ItemGunBaseNT.LambdaContext(configs[i], (EntityLivingBase)entity, player != null ? player.inventory : null, i);
         }

         if (world.isRemote) {
            if (isHeld && player == MainRegistry.proxy.me()) {
               prevAimingProgress = aimingProgress;
               boolean aiming = getIsAiming(stack);
               float aimSpeed = 0.25F;
               if (aiming && aimingProgress < 1.0F) {
                  aimingProgress += aimSpeed;
               }

               if (!aiming && aimingProgress > 0.0F) {
                  aimingProgress -= aimSpeed;
               }

               aimingProgress = MathHelper.clamp_float(aimingProgress, 0.0F, 1.0F);

               for (int i = 0; i < confNo; i++) {
                  if (configs[i].getSmokeHandler(stack) != null) {
                     configs[i].getSmokeHandler(stack).accept(stack, ctx[i]);
                  }
               }

               for (int ix = 0; ix < confNo; ix++) {
                  BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> orchestra = configs[ix].getOrchestra(stack);
                  if (orchestra != null) {
                     orchestra.accept(stack, ctx[ix]);
                  }
               }
            }
         } else {
            if (player != null) {
               boolean wasHeld = getIsEquipped(stack);
               if (!wasHeld && isHeld && player != null) {
                  this.onEquip(player, stack);
               }
            }

            setIsEquipped(stack, isHeld);
            if (!isHeld) {
               for (int ixx = 0; ixx < confNo; ixx++) {
                  ItemGunBaseNT.GunState current = getState(stack, ixx);
                  if (current != ItemGunBaseNT.GunState.JAMMED) {
                     setState(stack, ixx, ItemGunBaseNT.GunState.DRAWING);
                     setTimer(stack, ixx, configs[ixx].getDrawDuration(stack));
                  }

                  setLastAnim(stack, ixx, AnimationEnums.GunAnimation.CYCLE);
               }

               setIsAiming(stack, false);
               setReloadCancel(stack, false);
            } else {
               for (int ixx = 0; ixx < confNo; ixx++) {
                  for (int k = 0; k == 0 || k < 2 && ArmorTrenchmaster.isTrenchMaster(player) && getState(stack, ixx) == ItemGunBaseNT.GunState.RELOADING; k++) {
                     BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> orchestra = configs[ixx].getOrchestra(stack);
                     if (orchestra != null) {
                        orchestra.accept(stack, ctx[ixx]);
                     }

                     setAnimTimer(stack, ixx, getAnimTimer(stack, ixx) + 1);
                     int timer = getTimer(stack, ixx);
                     if (timer > 0) {
                        setTimer(stack, ixx, timer - 1);
                     }

                     if (timer <= 1) {
                        configs[ixx].getDecider(stack).accept(stack, ctx[ixx]);
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean getIsDrawn(ItemStack stack) {
      return getValueBool(stack, "drawn");
   }

   public static void setIsDrawn(ItemStack stack, boolean value) {
      setValueBool(stack, "drawn", value);
   }

   public static int getTimer(ItemStack stack, int index) {
      return getValueInt(stack, "timer_" + index);
   }

   public static void setTimer(ItemStack stack, int index, int value) {
      setValueInt(stack, "timer_" + index, value);
   }

   public static ItemGunBaseNT.GunState getState(ItemStack stack, int index) {
      return EnumUtil.grabEnumSafely(ItemGunBaseNT.GunState.class, getValueByte(stack, "state_" + index));
   }

   public static void setState(ItemStack stack, int index, ItemGunBaseNT.GunState value) {
      setValueByte(stack, "state_" + index, (byte)value.ordinal());
   }

   public static int getMode(ItemStack stack, int index) {
      return getValueInt(stack, "mode_" + index);
   }

   public static void setMode(ItemStack stack, int index, int value) {
      setValueInt(stack, "mode_" + index, value);
   }

   public static boolean getIsAiming(ItemStack stack) {
      return getValueBool(stack, "aiming");
   }

   public static void setIsAiming(ItemStack stack, boolean value) {
      setValueBool(stack, "aiming", value);
   }

   public static float getWear(ItemStack stack, int index) {
      return getValueFloat(stack, "wear_" + index);
   }

   public static void setWear(ItemStack stack, int index, float value) {
      setValueFloat(stack, "wear_" + index, value);
   }

   public static int getLockonTarget(ItemStack stack) {
      return getValueInt(stack, "lockontarget");
   }

   public static void setLockonTarget(ItemStack stack, int value) {
      setValueInt(stack, "lockontarget", value);
   }

   public static boolean getIsLockedOn(ItemStack stack) {
      return getValueBool(stack, "lockedon");
   }

   public static void setIsLockedOn(ItemStack stack, boolean value) {
      setValueBool(stack, "lockedon", value);
   }

   public static AnimationEnums.GunAnimation getLastAnim(ItemStack stack, int index) {
      return EnumUtil.grabEnumSafely(AnimationEnums.GunAnimation.class, getValueInt(stack, "lastanim_" + index));
   }

   public static void setLastAnim(ItemStack stack, int index, AnimationEnums.GunAnimation value) {
      setValueInt(stack, "lastanim_" + index, value.ordinal());
   }

   public static int getAnimTimer(ItemStack stack, int index) {
      return getValueInt(stack, "animtimer_" + index);
   }

   public static void setAnimTimer(ItemStack stack, int index, int value) {
      setValueInt(stack, "animtimer_" + index, value);
   }

   public static boolean getPrimary(ItemStack stack, int index) {
      return getValueBool(stack, "mouse1_" + index);
   }

   public static void setPrimary(ItemStack stack, int index, boolean value) {
      setValueBool(stack, "mouse1_" + index, value);
   }

   public static boolean getSecondary(ItemStack stack, int index) {
      return getValueBool(stack, "mouse2_" + index);
   }

   public static void setSecondary(ItemStack stack, int index, boolean value) {
      setValueBool(stack, "mouse2_" + index, value);
   }

   public static boolean getTertiary(ItemStack stack, int index) {
      return getValueBool(stack, "mouse3_" + index);
   }

   public static void setTertiary(ItemStack stack, int index, boolean value) {
      setValueBool(stack, "mouse3_" + index, value);
   }

   public static boolean getReloadKey(ItemStack stack, int index) {
      return getValueBool(stack, "reload_" + index);
   }

   public static void setReloadKey(ItemStack stack, int index, boolean value) {
      setValueBool(stack, "reload_" + index, value);
   }

   public static boolean getReloadCancel(ItemStack stack) {
      return getValueBool(stack, "cancel");
   }

   public static void setReloadCancel(ItemStack stack, boolean value) {
      setValueBool(stack, "cancel", value);
   }

   public static boolean getIsEquipped(ItemStack stack) {
      return getValueBool(stack, "eqipped");
   }

   public static void setIsEquipped(ItemStack stack, boolean value) {
      setValueBool(stack, "eqipped", value);
   }

   public static int getValueInt(ItemStack stack, String name) {
      return stack.hasTagCompound() ? stack.getTagCompound().getInteger(name) : 0;
   }

   public static void setValueInt(ItemStack stack, String name, int value) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.getTagCompound().setInteger(name, value);
   }

   public static float getValueFloat(ItemStack stack, String name) {
      return stack.hasTagCompound() ? stack.getTagCompound().getFloat(name) : 0.0F;
   }

   public static void setValueFloat(ItemStack stack, String name, float value) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.getTagCompound().setFloat(name, value);
   }

   public static byte getValueByte(ItemStack stack, String name) {
      return stack.hasTagCompound() ? stack.getTagCompound().getByte(name) : 0;
   }

   public static void setValueByte(ItemStack stack, String name, byte value) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.getTagCompound().setByte(name, value);
   }

   public static boolean getValueBool(ItemStack stack, String name) {
      return stack.hasTagCompound() ? stack.getTagCompound().getBoolean(name) : false;
   }

   public static void setValueBool(ItemStack stack, String name, boolean value) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.getTagCompound().setBoolean(name, value);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void renderHUD(Pre event, ElementType type, EntityPlayer player, ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      if (type == ElementType.CROSSHAIRS) {
         event.setCanceled(true);
         GunConfig config = gun.getConfig(stack, 0);
         if (config.getHideCrosshair(stack) && aimingProgress >= 1.0F) {
            return;
         }

         RenderScreenOverlay.renderCustomCrosshairs(event.resolution, Minecraft.getMinecraft().ingameGUI, config.getCrosshair(stack));
      }

      int confNo = this.configs_DNA.length;

      for (int i = 0; i < confNo; i++) {
         IHUDComponent[] components = gun.getConfig(stack, i).getHUDComponents(stack);
         int bottomOffset = 0;
         if (components != null) {
            for (IHUDComponent component : components) {
               component.renderHUDComponent(event, type, player, stack, bottomOffset, i);
               bottomOffset += component.getComponentHeight(player, stack);
            }
         }
      }

      Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
   }

   public static enum GunState {
      DRAWING,
      IDLE,
      COOLDOWN,
      RELOADING,
      JAMMED;
   }

   public static class LambdaContext {
      public final GunConfig config;
      public final EntityLivingBase entity;
      public final IInventory inventory;
      public final int configIndex;

      public LambdaContext(GunConfig config, EntityLivingBase player, IInventory inventory, int configIndex) {
         this.config = config;
         this.entity = player;
         this.inventory = inventory;
         this.configIndex = configIndex;
      }

      public EntityPlayer getPlayer() {
         return !(this.entity instanceof EntityPlayer) ? null : (EntityPlayer)this.entity;
      }
   }

   public static class SmokeNode {
      public double forward = 0.0;
      public double side = 0.0;
      public double lift = 0.0;
      public double alpha;
      public double width = 1.0;

      public SmokeNode(double alpha) {
         this.alpha = alpha;
      }
   }

   public static enum WeaponQuality {
      A_SIDE,
      B_SIDE,
      LEGENDARY,
      SPECIAL,
      UTILITY,
      SECRET,
      DEBUG;
   }
}
