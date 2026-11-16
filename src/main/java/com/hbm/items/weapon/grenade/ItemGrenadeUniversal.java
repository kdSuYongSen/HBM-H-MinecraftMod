package com.hbm.items.weapon.grenade;

import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.items.IAnimatedItem;
import com.hbm.items.IEquipReceiver;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.HbmAnimationPacket;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Locale;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemGrenadeUniversal extends Item implements IEquipReceiver, IAnimatedItem {
   public static final String KEY_SHELL = "shell";
   public static final String KEY_FILLING = "filling";
   public static final String KEY_FUZE = "fuze";
   public static final String KEY_EXTRA = "extra";

   public int getItemStackLimit(ItemStack stack) {
      return getShell(stack).getStackLimit();
   }

   @Override
   public void onEquip(EntityPlayer player, ItemStack stack) {
      HbmPlayerProps.getData(player).grenadeDeployment = 0;
      if (player instanceof EntityPlayerMP) {
         PacketDispatcher.wrapper.sendTo(new HbmAnimationPacket(AnimationEnums.GunAnimation.EQUIP.ordinal(), 0), (EntityPlayerMP)player);
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      ItemGrenadeShell.EnumGrenadeShell shell = getShell(stack);
      if (HbmPlayerProps.getData(player).grenadeDeployment >= shell.getDrawDuration()) {
         if (!world.isRemote) {
            EntityGrenadeUniversal grenade = new EntityGrenadeUniversal(world, player, stack);
            world.spawnEntityInWorld(grenade);
         }

         if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
         }

         if (stack.stackSize > 0) {
            this.onEquip(player, stack);
         }
      }

      return stack;
   }

   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
      if (entity instanceof EntityLivingBase) {
         EntityPlayer player = entity instanceof EntityPlayer ? (EntityPlayer)entity : null;
         if (player != null) {
            boolean wasHeld = ItemGunBaseNT.getIsEquipped(stack);
            if (!wasHeld && isHeld) {
               this.onEquip(player, stack);
            } else if (isHeld) {
               HbmPlayerProps.getData(player).grenadeDeployment++;
               int deployment = HbmPlayerProps.getData(player).grenadeDeployment;
               ItemGrenadeShell.EnumGrenadeShell shell = getShell(stack);
               if (shell == ItemGrenadeShell.EnumGrenadeShell.FRAG && deployment == 18) {
                  world.playSoundAtEntity(player, "hbm:weapon.reload.revolverCock", 1.0F, 1.0F);
               }

               if (shell == ItemGrenadeShell.EnumGrenadeShell.STICK) {
                  if (deployment == 16) {
                     world.playSoundAtEntity(player, "hbm:weapon.reload.boltOpen", 1.0F, 1.25F);
                  }

                  if (deployment == 25) {
                     world.playSoundAtEntity(player, "hbm:weapon.reload.boltOpen", 1.0F, 1.25F);
                  }
               }

               if (shell == ItemGrenadeShell.EnumGrenadeShell.TECH && deployment == 18) {
                  world.playSoundAtEntity(player, "hbm:weapon.reload.grenadeTech", 1.0F, 1.0F);
               }

               if (shell == ItemGrenadeShell.EnumGrenadeShell.NUKE && deployment == 26) {
                  world.playSoundAtEntity(player, "hbm:weapon.reload.grenadeNuka", 1.0F, 1.0F);
               }
            }
         }

         ItemGunBaseNT.setIsEquipped(stack, isHeld);
      }
   }

   public static ItemGrenadeShell.EnumGrenadeShell getShell(ItemStack stack) {
      if (stack != null && stack.hasTagCompound()) {
         int i = stack.stackTagCompound.getInteger("shell");
         return EnumUtil.grabEnumSafely(ItemGrenadeShell.EnumGrenadeShell.class, i);
      } else {
         return ItemGrenadeShell.EnumGrenadeShell.FRAG;
      }
   }

   public static ItemGrenadeFilling.EnumGrenadeFilling getFilling(ItemStack stack) {
      if (stack != null && stack.hasTagCompound()) {
         int i = stack.stackTagCompound.getInteger("filling");
         return EnumUtil.grabEnumSafely(ItemGrenadeFilling.EnumGrenadeFilling.class, i);
      } else {
         return ItemGrenadeFilling.EnumGrenadeFilling.HE;
      }
   }

   public static ItemGrenadeFuze.EnumGrenadeFuze getFuze(ItemStack stack) {
      if (stack != null && stack.hasTagCompound()) {
         int i = stack.stackTagCompound.getInteger("fuze");
         return EnumUtil.grabEnumSafely(ItemGrenadeFuze.EnumGrenadeFuze.class, i);
      } else {
         return ItemGrenadeFuze.EnumGrenadeFuze.S3;
      }
   }

   public static ItemGrenadeExtra.EnumGrenadeExtra getExtra(ItemStack stack) {
      if (stack != null && stack.hasTagCompound() && stack.stackTagCompound.hasKey("extra")) {
         int i = stack.stackTagCompound.getInteger("extra");
         return EnumUtil.grabEnumSafely(ItemGrenadeExtra.EnumGrenadeExtra.class, i);
      } else {
         return null;
      }
   }

   public static ItemStack make(ItemGrenadeShell.EnumGrenadeShell shell, ItemGrenadeFilling.EnumGrenadeFilling filling, ItemGrenadeFuze.EnumGrenadeFuze fuze) {
      return make(shell, filling, fuze, null, 1);
   }

   public static ItemStack make(
      ItemGrenadeShell.EnumGrenadeShell shell,
      ItemGrenadeFilling.EnumGrenadeFilling filling,
      ItemGrenadeFuze.EnumGrenadeFuze fuze,
      ItemGrenadeExtra.EnumGrenadeExtra extra
   ) {
      return make(shell, filling, fuze, extra, 1);
   }

   public static ItemStack make(
      ItemGrenadeShell.EnumGrenadeShell shell,
      ItemGrenadeFilling.EnumGrenadeFilling filling,
      ItemGrenadeFuze.EnumGrenadeFuze fuze,
      ItemGrenadeExtra.EnumGrenadeExtra extra,
      int amount
   ) {
      ItemStack stack = new ItemStack(ModItems.grenade_universal, amount);
      stack.stackTagCompound = new NBTTagCompound();
      stack.stackTagCompound.setInteger("shell", shell.ordinal());
      stack.stackTagCompound.setInteger("filling", filling.ordinal());
      stack.stackTagCompound.setInteger("fuze", fuze.ordinal());
      if (extra != null) {
         stack.stackTagCompound.setInteger("extra", extra.ordinal());
      }

      return stack;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      for (ItemGrenadeShell.EnumGrenadeShell shell : ItemGrenadeShell.EnumGrenadeShell.values()) {
         for (ItemGrenadeFilling.EnumGrenadeFilling filling : ItemGrenadeFilling.EnumGrenadeFilling.values()) {
            if (filling.compatibleShells.contains(shell)) {
               for (ItemGrenadeFuze.EnumGrenadeFuze fuze : ItemGrenadeFuze.EnumGrenadeFuze.values()) {
                  list.add(make(shell, filling, fuze));

                  for (ItemGrenadeExtra.EnumGrenadeExtra extra : ItemGrenadeExtra.EnumGrenadeExtra.values()) {
                     list.add(make(shell, filling, fuze, extra));
                  }
               }
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add(
         EnumChatFormatting.YELLOW
            + I18nUtil.resolveKey(ModItems.grenade_shell.getUnlocalizedName() + "." + getShell(stack).name().toLowerCase(Locale.US) + ".name")
      );
      list.add(
         EnumChatFormatting.YELLOW
            + I18nUtil.resolveKey(ModItems.grenade_filling.getUnlocalizedName() + "." + getFilling(stack).name().toLowerCase(Locale.US) + ".name")
      );
      list.add(
         EnumChatFormatting.YELLOW
            + I18nUtil.resolveKey(ModItems.grenade_fuze.getUnlocalizedName() + "." + getFuze(stack).name().toLowerCase(Locale.US) + ".name")
      );
      ItemGrenadeExtra.EnumGrenadeExtra extra = getExtra(stack);
      if (extra != null) {
         list.add(
            EnumChatFormatting.RED + I18nUtil.resolveKey(ModItems.grenade_extra.getUnlocalizedName() + "." + extra.name().toLowerCase(Locale.US) + ".name")
         );
      }
   }

   @Override
   public BusAnimation getAnimation(Enum type, ItemStack stack) {
      if (type != AnimationEnums.GunAnimation.EQUIP) {
         return null;
      } else {
         ItemGrenadeShell.EnumGrenadeShell shell = getShell(stack);
         if (shell == ItemGrenadeShell.EnumGrenadeShell.FRAG) {
            return new BusAnimation()
               .addBus(
                  "BODYMOVE",
                  new BusAnimationSequence().setPos(0.0, -5.0, 0.0).addPos(0.0, -3.0, 0.0, 350).addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "BODYTURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 45.0, 350)
                     .addPos(0.0, 0.0, -15.0, 350, BusAnimationKeyframe.IType.SIN_DOWN)
                     .hold(200)
                     .addPos(0.0, 0.0, -20.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("RINGMOVE", new BusAnimationSequence().hold(900).addPos(0.0, 0.0, 1.0, 150).addPos(0.0, -3.0, 3.0, 300))
               .addBus("RINGTURN", new BusAnimationSequence().hold(900).addPos(0.0, 0.0, 45.0, 300))
               .addBus("RENDERRING", new BusAnimationSequence().setPos(1.0, 1.0, 1.0).hold(1350).setPos(0.0, 0.0, 0.0));
         } else if (shell == ItemGrenadeShell.EnumGrenadeShell.STICK) {
            return new BusAnimation()
               .addBus(
                  "BODYMOVE",
                  new BusAnimationSequence()
                     .setPos(0.0, -7.0, 0.0)
                     .addPos(0.0, 3.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_DOWN)
                     .holdUntil(1900)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "BODYTURN",
                  new BusAnimationSequence()
                     .setPos(0.0, 0.0, 90.0)
                     .addPos(0.0, 0.0, -45.0, 750, BusAnimationKeyframe.IType.SIN_DOWN)
                     .holdUntil(1900)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "RINGMOVE",
                  new BusAnimationSequence()
                     .hold(800)
                     .addPos(0.0, -0.25, 0.0, 200, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(250)
                     .addPos(0.0, -0.5, 0.0, 200, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(2.0, -5.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "RINGTURN",
                  new BusAnimationSequence()
                     .hold(800)
                     .addPos(0.0, 360.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(250)
                     .addPos(0.0, 720.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("RENDERRING", new BusAnimationSequence().setPos(1.0, 1.0, 1.0).hold(2100).setPos(0.0, 0.0, 0.0));
         } else if (shell == ItemGrenadeShell.EnumGrenadeShell.TECH) {
            return new BusAnimation()
               .addBus(
                  "BODYMOVE",
                  new BusAnimationSequence().setPos(0.0, -5.0, 0.0).addPos(0.0, -3.0, 0.0, 350).addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "BODYTURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 45.0, 350)
                     .addPos(0.0, 0.0, -15.0, 350, BusAnimationKeyframe.IType.SIN_DOWN)
                     .hold(200)
                     .addPos(0.0, 0.0, -20.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("RINGMOVE", new BusAnimationSequence().hold(900).addPos(0.0, 0.0, 1.0, 150).addPos(0.0, -3.0, 3.0, 300))
               .addBus("RINGTURN", new BusAnimationSequence().hold(900).addPos(0.0, 0.0, 45.0, 300))
               .addBus("RENDERRING", new BusAnimationSequence().setPos(1.0, 1.0, 1.0).hold(1350).setPos(0.0, 0.0, 0.0));
         } else {
            return shell == ItemGrenadeShell.EnumGrenadeShell.NUKE
               ? new BusAnimation()
                  .addBus(
                     "BODYMOVE", new BusAnimationSequence().setPos(0.0, -5.0, 0.0).hold(250).addPos(0.0, 0.0, 0.0, 850, BusAnimationKeyframe.IType.SIN_DOWN)
                  )
                  .addBus(
                     "BODYTURN",
                     new BusAnimationSequence()
                        .setPos(0.0, 0.0, 90.0)
                        .hold(250)
                        .addPos(0.0, 0.0, -25.0, 850, BusAnimationKeyframe.IType.SIN_DOWN)
                        .hold(200)
                        .addPos(0.0, 0.0, -30.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                        .addPos(0.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_FULL)
                  )
                  .addBus("RINGMOVE", new BusAnimationSequence().hold(1300).addPos(0.0, 0.0, 1.0, 150).addPos(0.0, -3.0, 3.0, 300))
                  .addBus("RINGTURN", new BusAnimationSequence().hold(1300).addPos(0.0, 0.0, 720.0, 500))
                  .addBus("RENDERRING", new BusAnimationSequence().setPos(1.0, 1.0, 1.0).hold(1750).setPos(0.0, 0.0, 0.0))
               : null;
         }
      }
   }

   @Override
   public boolean shouldPlayerModelAim(ItemStack stack) {
      return false;
   }

   @Override
   public Class getEnum() {
      return AnimationEnums.GunAnimation.class;
   }
}
