package com.hbm.items.machine;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ModItems;
import com.hbm.util.BobMathUtil;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;

public class ItemICFPellet extends Item {
   protected IIcon iconBG;
   public static HashMap<FluidType, ItemICFPellet.EnumICFFuel> fluidMap = new HashMap<>();
   public static HashMap<NTMMaterial, ItemICFPellet.EnumICFFuel> materialMap = new HashMap<>();

   public static void init() {
      if (fluidMap.isEmpty() || materialMap.isEmpty()) {
         fluidMap.put(Fluids.HYDROGEN, ItemICFPellet.EnumICFFuel.HYDROGEN);
         fluidMap.put(Fluids.DEUTERIUM, ItemICFPellet.EnumICFFuel.DEUTERIUM);
         fluidMap.put(Fluids.TRITIUM, ItemICFPellet.EnumICFFuel.TRITIUM);
         fluidMap.put(Fluids.HELIUM3, ItemICFPellet.EnumICFFuel.HELIUM3);
         fluidMap.put(Fluids.HELIUM4, ItemICFPellet.EnumICFFuel.HELIUM4);
         materialMap.put(Mats.MAT_LITHIUM, ItemICFPellet.EnumICFFuel.LITHIUM);
         materialMap.put(Mats.MAT_BERYLLIUM, ItemICFPellet.EnumICFFuel.BERYLLIUM);
         materialMap.put(Mats.MAT_BORON, ItemICFPellet.EnumICFFuel.BORON);
         materialMap.put(Mats.MAT_GRAPHITE, ItemICFPellet.EnumICFFuel.CARBON);
         fluidMap.put(Fluids.OXYGEN, ItemICFPellet.EnumICFFuel.OXYGEN);
         materialMap.put(Mats.MAT_SODIUM, ItemICFPellet.EnumICFFuel.SODIUM);
         fluidMap.put(Fluids.CHLORINE, ItemICFPellet.EnumICFFuel.CHLORINE);
         materialMap.put(Mats.MAT_CALCIUM, ItemICFPellet.EnumICFFuel.CALCIUM);
      }
   }

   public ItemICFPellet() {
      this.setMaxStackSize(1);
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      list.add(setup(ItemICFPellet.EnumICFFuel.DEUTERIUM, ItemICFPellet.EnumICFFuel.TRITIUM, false));
      list.add(setup(ItemICFPellet.EnumICFFuel.HELIUM3, ItemICFPellet.EnumICFFuel.HELIUM4, false));
      list.add(setup(ItemICFPellet.EnumICFFuel.LITHIUM, ItemICFPellet.EnumICFFuel.OXYGEN, false));
      list.add(setup(ItemICFPellet.EnumICFFuel.SODIUM, ItemICFPellet.EnumICFFuel.CHLORINE, true));
      list.add(setup(ItemICFPellet.EnumICFFuel.BERYLLIUM, ItemICFPellet.EnumICFFuel.CALCIUM, true));
   }

   public static long getMaxDepletion(ItemStack stack) {
      long base = 50000000000L;
      base = (long)(base / getType(stack, true).depletionSpeed);
      return (long)(base / getType(stack, false).depletionSpeed);
   }

   public static long getFusingDifficulty(ItemStack stack) {
      long base = 10000000L;
      base = (long)(base * (getType(stack, true).fusingDifficulty * getType(stack, false).fusingDifficulty));
      if (stack.hasTagCompound() && stack.stackTagCompound.getBoolean("muon")) {
         base /= 4L;
      }

      return base;
   }

   public static long getDepletion(ItemStack stack) {
      return !stack.hasTagCompound() ? 0L : stack.stackTagCompound.getLong("depletion");
   }

   public static long react(ItemStack stack, long heat) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setLong("depletion", stack.stackTagCompound.getLong("depletion") + heat);
      return (long)(heat * getType(stack, true).reactionMult * getType(stack, false).reactionMult);
   }

   public static ItemStack setup(ItemICFPellet.EnumICFFuel type1, ItemICFPellet.EnumICFFuel type2, boolean muon) {
      return setup(new ItemStack(ModItems.icf_pellet), type1, type2, muon);
   }

   public static ItemStack setup(ItemStack stack, ItemICFPellet.EnumICFFuel type1, ItemICFPellet.EnumICFFuel type2, boolean muon) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setByte("type1", (byte)type1.ordinal());
      stack.stackTagCompound.setByte("type2", (byte)type2.ordinal());
      stack.stackTagCompound.setBoolean("muon", muon);
      return stack;
   }

   public static ItemICFPellet.EnumICFFuel getType(ItemStack stack, boolean first) {
      if (!stack.hasTagCompound()) {
         return first ? ItemICFPellet.EnumICFFuel.DEUTERIUM : ItemICFPellet.EnumICFFuel.TRITIUM;
      } else {
         return EnumUtil.grabEnumSafely(ItemICFPellet.EnumICFFuel.class, stack.stackTagCompound.getByte("type" + (first ? 1 : 2)));
      }
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this.getDurabilityForDisplay(stack) > 0.0;
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return (double)getDepletion(stack) / getMaxDepletion(stack);
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      super.registerIcons(reg);
      this.iconBG = reg.registerIcon("hbm:icf_pellet_bg");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
      return pass == 1 ? super.getIconFromDamageForRenderPass(meta, pass) : this.iconBG;
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      if (pass == 0) {
         ItemICFPellet.EnumICFFuel type1 = getType(stack, true);
         ItemICFPellet.EnumICFFuel type2 = getType(stack, false);
         int r = (((type1.color & 0xFF0000) >> 16) + ((type2.color & 0xFF0000) >> 16)) / 2;
         int g = (((type1.color & 0xFF00) >> 8) + ((type2.color & 0xFF00) >> 8)) / 2;
         int b = ((type1.color & 0xFF) + (type2.color & 0xFF)) / 2;
         return r << 16 | g << 8 | b;
      } else {
         return 16777215;
      }
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      boolean muon = stack.hasTagCompound() && stack.stackTagCompound.getBoolean("muon");
      list.add(EnumChatFormatting.GREEN + "Depletion: " + String.format(Locale.US, "%.1f", this.getDurabilityForDisplay(stack) * 100.0) + "%");
      list.add(
         EnumChatFormatting.YELLOW
            + "Fuel: "
            + I18nUtil.resolveKey("icffuel." + getType(stack, true).name().toLowerCase(Locale.US))
            + " / "
            + I18nUtil.resolveKey("icffuel." + getType(stack, false).name().toLowerCase(Locale.US))
      );
      list.add(EnumChatFormatting.YELLOW + "Heat required: " + BobMathUtil.getShortNumber(getFusingDifficulty(stack)) + "TU");
      list.add(
         EnumChatFormatting.YELLOW + "Reactivity multiplier: x" + (int)(getType(stack, true).reactionMult * getType(stack, false).reactionMult * 100.0) / 100.0
      );
      if (muon) {
         list.add(EnumChatFormatting.DARK_AQUA + "Muon catalyzed!");
      }
   }

   public static enum EnumICFFuel {
      HYDROGEN(4210943, 1.0, 0.85, 1.0),
      DEUTERIUM(2631883, 1.25, 1.0, 1.0),
      TRITIUM(146, 1.5, 1.0, 1.05),
      HELIUM3(16773279, 1.75, 1.0, 1.25),
      HELIUM4(16751456, 2.0, 1.0, 1.5),
      LITHIUM(15329769, 1.25, 0.85, 2.0),
      BERYLLIUM(10984832, 2.0, 1.0, 2.5),
      BORON(6913929, 3.0, 0.5, 3.5),
      CARBON(4539717, 2.0, 1.0, 5.0),
      OXYGEN(11854591, 1.25, 1.5, 7.5),
      SODIUM(14673127, 3.0, 0.75, 8.75),
      CHLORINE(14345624, 2.5, 1.0, 9.25),
      CALCIUM(13813673, 3.0, 1.0, 9.75);

      public int color;
      public double reactionMult;
      public double depletionSpeed;
      public double fusingDifficulty;

      private EnumICFFuel(int color, double react, double depl, double laser) {
         this.color = color;
         this.reactionMult = react;
         this.depletionSpeed = depl;
         this.fusingDifficulty = laser;
      }
   }
}
