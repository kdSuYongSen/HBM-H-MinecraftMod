package com.hbm.items.food;

import com.hbm.entity.effect.EntityVortex;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItems;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemConserve extends ItemEnumMulti {
   public ItemConserve() {
      super(ItemConserve.EnumFoodType.class, true, true);
   }

   public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
      ItemConserve.EnumFoodType num = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
      stack.stackSize--;
      player.getFoodStats().addStats(num.foodLevel, num.saturation);
      world.playSoundAtEntity(player, "random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
      this.onFoodEaten(stack, world, player);
      return stack;
   }

   protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
      player.inventory.addItemStackToInventory(new ItemStack(ModItems.can_key));
      ItemConserve.EnumFoodType num = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
      if (num == ItemConserve.EnumFoodType.BHOLE && !world.isRemote) {
         EntityVortex vortex = (EntityVortex)new EntityVortex(world, 0.5F).setShrinkRate(0.01F).noBreak();
         vortex.posX = player.posX;
         vortex.posY = player.posY;
         vortex.posZ = player.posZ;
         world.spawnEntityInWorld(vortex);
      } else if (num == ItemConserve.EnumFoodType.RECURSION && world.rand.nextInt(10) > 0) {
         player.inventory.addItemStackToInventory(this.stackFromEnum(ItemConserve.EnumFoodType.RECURSION));
      } else if (num == ItemConserve.EnumFoodType.FIST) {
         player.attackEntityFrom(DamageSource.magic, 2.0F);
      }
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 32;
   }

   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.eat;
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (player.canEat(false)) {
         player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
      }

      return stack;
   }

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      String unloc = this.getUnlocalizedName(itemstack) + ".desc";
      String loc = I18nUtil.resolveKey(unloc);
      if (!unloc.equals(loc)) {
         String[] locs = loc.split("\\$");

         for (String s : locs) {
            list.add(s);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerIcons(IIconRegister reg) {
      Enum[] enums = this.theEnum.getEnumConstants();
      this.icons = new IIcon[enums.length];

      for (int i = 0; i < this.icons.length; i++) {
         Enum num = enums[i];
         this.icons[i] = reg.registerIcon(this.getIconString() + "_" + num.name().toLowerCase(Locale.US));
      }
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      Enum num = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
      return "item.canned_" + num.name().toLowerCase(Locale.US);
   }

   public static enum EnumFoodType {
      BEEF(8, 0.75F),
      TUNA(4, 0.75F),
      MYSTERY(6, 0.5F),
      PASHTET(4, 0.5F),
      CHEESE(3, 1.0F),
      SLIME(15, 5.0F),
      MILK(5, 0.25F),
      ASS(6, 0.75F),
      PIZZA(8, 75.0F),
      TUBE(2, 0.25F),
      TOMATO(4, 0.5F),
      ASBESTOS(7, 1.0F),
      BHOLE(10, 1.0F),
      HOTDOGS(5, 0.75F),
      LEFTOVERS(1, 0.1F),
      YOGURT(3, 0.5F),
      STEW(5, 0.5F),
      CHINESE(6, 0.1F),
      OIL(3, 1.0F),
      FIST(6, 0.75F),
      SPAM(8, 1.0F),
      FRIED(10, 0.75F),
      NAPALM(6, 1.0F),
      DIESEL(6, 1.0F),
      KEROSENE(6, 1.0F),
      RECURSION(1, 1.0F),
      BARK(2, 1.0F);

      protected int foodLevel;
      protected float saturation;

      private EnumFoodType(int level, float sat) {
         this.foodLevel = level;
         this.saturation = sat;
      }
   }
}
