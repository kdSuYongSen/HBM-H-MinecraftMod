package com.hbm.items.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraftforge.oredict.OreDictionary;

public class ItemMold extends Item {
   public static List<ItemMold.Mold> molds = new ArrayList<>();
   public static HashMap<Integer, ItemMold.Mold> moldById = new HashMap<>();
   public static HashMap<NTMMaterial, ItemStack> blockOverrides = new HashMap<>();
   protected IIcon[] icons;
   public static int nextOrder = 0;

   public ItemMold() {
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
      blockOverrides.put(Mats.MAT_STONE, new ItemStack(Blocks.stone));
      blockOverrides.put(Mats.MAT_OBSIDIAN, new ItemStack(Blocks.obsidian));
      int S = 0;
      int L = 1;
      this.registerMold(new ItemMold.MoldShape(0, S, "nugget", MaterialShapes.NUGGET));
      this.registerMold(new ItemMold.MoldShape(1, S, "billet", MaterialShapes.BILLET));
      this.registerMold(new ItemMold.MoldShape(2, S, "ingot", MaterialShapes.INGOT));
      this.registerMold(new ItemMold.MoldShape(3, S, "plate", MaterialShapes.PLATE));
      this.registerMold(new ItemMold.MoldShape(4, S, "wire", MaterialShapes.WIRE, 8));
      this.registerMold(new ItemMold.MoldShape(19, S, "plate_cast", MaterialShapes.CASTPLATE));
      this.registerMold(new ItemMold.MoldShape(20, S, "wire_dense", MaterialShapes.DENSEWIRE));
      this.registerMold(
         new ItemMold.MoldMulti(
            5,
            S,
            "blade",
            MaterialShapes.INGOT.q(3),
            Mats.MAT_TITANIUM,
            new ItemStack(ModItems.blade_titanium),
            Mats.MAT_TUNGSTEN,
            new ItemStack(ModItems.blade_tungsten)
         )
      );
      this.registerMold(
         new ItemMold.MoldMulti(
            6,
            S,
            "blades",
            MaterialShapes.INGOT.q(4),
            Mats.MAT_STEEL,
            new ItemStack(ModItems.blades_steel),
            Mats.MAT_TITANIUM,
            new ItemStack(ModItems.blades_titanium)
         )
      );
      this.registerMold(
         new ItemMold.MoldMulti(
            7,
            S,
            "stamp",
            MaterialShapes.INGOT.q(4),
            Mats.MAT_STONE,
            new ItemStack(ModItems.stamp_stone_flat),
            Mats.MAT_IRON,
            new ItemStack(ModItems.stamp_iron_flat),
            Mats.MAT_STEEL,
            new ItemStack(ModItems.stamp_steel_flat),
            Mats.MAT_TITANIUM,
            new ItemStack(ModItems.stamp_titanium_flat),
            Mats.MAT_OBSIDIAN,
            new ItemStack(ModItems.stamp_obsidian_flat)
         )
      );
      this.registerMold(new ItemMold.MoldShape(8, S, "shell", MaterialShapes.SHELL));
      this.registerMold(new ItemMold.MoldShape(9, S, "pipe", MaterialShapes.PIPE));
      this.registerMold(new ItemMold.MoldShape(10, L, "ingots", MaterialShapes.INGOT, 9));
      this.registerMold(new ItemMold.MoldShape(11, L, "plates", MaterialShapes.PLATE, 9));
      this.registerMold(new ItemMold.MoldShape(13, L, "plates_cast", MaterialShapes.CASTPLATE, 3));
      this.registerMold(new ItemMold.MoldShape(21, L, "wires_dense", MaterialShapes.DENSEWIRE, 9));
      this.registerMold(new ItemMold.MoldBlock(12, L, "block", MaterialShapes.BLOCK));
      this.registerMold(
         new ItemMold.MoldMulti(
            16,
            S,
            "c9",
            MaterialShapes.PLATE.q(1, 4),
            Mats.MAT_GUNMETAL,
            OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.SMALL),
            Mats.MAT_WEAPONSTEEL,
            OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.SMALL_STEEL)
         )
      );
      this.registerMold(
         new ItemMold.MoldMulti(
            17,
            S,
            "c50",
            MaterialShapes.PLATE.q(1, 2),
            Mats.MAT_GUNMETAL,
            OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.LARGE),
            Mats.MAT_WEAPONSTEEL,
            OreDictManager.DictFrame.fromOne(ModItems.casing, ItemEnums.EnumCasingType.LARGE_STEEL)
         )
      );
      this.registerMold(new ItemMold.MoldShape(22, S, "barrel_light", MaterialShapes.LIGHTBARREL));
      this.registerMold(new ItemMold.MoldShape(23, S, "barrel_heavy", MaterialShapes.HEAVYBARREL));
      this.registerMold(new ItemMold.MoldShape(24, S, "receiver_light", MaterialShapes.LIGHTRECEIVER));
      this.registerMold(new ItemMold.MoldShape(25, S, "receiver_heavy", MaterialShapes.HEAVYRECEIVER));
      this.registerMold(new ItemMold.MoldShape(26, S, "mechanism", MaterialShapes.MECHANISM));
      this.registerMold(new ItemMold.MoldShape(27, S, "stock", MaterialShapes.STOCK));
      this.registerMold(new ItemMold.MoldShape(28, S, "grip", MaterialShapes.GRIP));
      int smallMolds = 100;
      int largeMolds = 200;

      for (ItemMold.MoldShape shape : MaterialShapes.S_moldShapes) {
         this.registerMold(shape.setId(smallMolds));
         smallMolds++;
      }

      for (ItemMold.MoldShape shape : MaterialShapes.L_moldShapes) {
         this.registerMold(shape.setId(largeMolds));
         largeMolds++;
      }
   }

   public void registerMold(ItemMold.Mold mold) {
      molds.add(mold);
      moldById.put(mold.id, mold);
      mold.order = nextOrder++;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < molds.size(); i++) {
         ItemMold.Mold mold = molds.get(i);
         list.add(new ItemStack(item, 1, mold.id));
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      this.icons = new IIcon[molds.size()];

      for (int i = 0; i < molds.size(); i++) {
         ItemMold.Mold mold = molds.get(i);
         this.icons[i] = reg.registerIcon("hbm:mold_" + mold.name);
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      ItemMold.Mold mold = moldById.get(meta);
      return mold != null ? this.icons[mold.order] : this.icons[0];
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      ItemMold.Mold mold = this.getMold(stack);
      list.add(EnumChatFormatting.YELLOW + mold.getTitle());
      if (mold.size == 0) {
         list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey(ModBlocks.foundry_mold.getUnlocalizedName() + ".name"));
      }

      if (mold.size == 1) {
         list.add(EnumChatFormatting.RED + I18nUtil.resolveKey(ModBlocks.foundry_basin.getUnlocalizedName() + ".name"));
      }
   }

   public ItemMold.Mold getMold(ItemStack stack) {
      ItemMold.Mold mold = moldById.get(stack.getItemDamage());
      return mold != null ? mold : molds.get(0);
   }

   public abstract static class Mold {
      public int order;
      public int id;
      public int size;
      public String name;

      public Mold(int id, int size, String name) {
         this.id = id;
         this.size = size;
         this.name = name;
      }

      public abstract ItemStack getOutput(NTMMaterial var1);

      public abstract int getCost();

      public abstract String getTitle();
   }

   public static class MoldBlock extends ItemMold.MoldShape {
      public MoldBlock(int id, int size, String name, MaterialShapes shape) {
         super(id, size, name, shape);
      }

      @Override
      public ItemStack getOutput(NTMMaterial mat) {
         ItemStack override = ItemMold.blockOverrides.get(mat);
         return override != null ? override.copy() : super.getOutput(mat);
      }
   }

   public static class MoldMulti extends ItemMold.Mold {
      public HashMap<NTMMaterial, ItemStack> map = new HashMap<>();
      public int amount;
      public int stacksize;

      public MoldMulti(int id, int size, String name, int amount, Object... inputs) {
         super(id, size, name);
         this.amount = amount;

         for (int i = 0; i < inputs.length; i += 2) {
            this.map.put((NTMMaterial)inputs[i], (ItemStack)inputs[i + 1]);
            if (i == 0) {
               this.stacksize = ((ItemStack)inputs[i + 1]).stackSize;
            }
         }
      }

      @Override
      public ItemStack getOutput(NTMMaterial mat) {
         ItemStack out = this.map.get(mat);
         return out != null ? out.copy() : out;
      }

      @Override
      public int getCost() {
         return this.amount;
      }

      @Override
      public String getTitle() {
         return I18nUtil.resolveKey("shape." + this.name) + " x" + this.stacksize;
      }
   }

   public static class MoldShape extends ItemMold.Mold {
      public MaterialShapes shape;
      public int amount;

      public MoldShape(int id, int size, String name, MaterialShapes shape) {
         this(id, size, name, shape, 1);
      }

      public MoldShape(int id, int size, String name, MaterialShapes shape, int amount) {
         super(id, size, name);
         this.shape = shape;
         this.amount = amount;
      }

      public ItemMold.MoldShape setId(int id) {
         this.id = id;
         return this;
      }

      @Override
      public ItemStack getOutput(NTMMaterial mat) {
         for (String name : mat.names) {
            String od = this.shape.name() + name;
            List<ItemStack> ores = OreDictionary.getOres(od);
            if (!ores.isEmpty()) {
               for (ItemStack ore : ores) {
                  String registry = Item.itemRegistry.getNameForObject(ore.getItem());
                  if (registry.startsWith("hbm") && !registry.contains("fragment")) {
                     ItemStack copy = ore.copy();
                     copy.stackSize = this.amount;
                     return copy;
                  }
               }

               ItemStack copy = ores.get(0).copy();
               copy.stackSize = this.amount;
               return copy;
            }
         }

         return null;
      }

      @Override
      public int getCost() {
         return this.shape.q(this.amount);
      }

      @Override
      public String getTitle() {
         return I18nUtil.resolveKey("shape." + this.shape.name()) + " x" + this.amount;
      }
   }

   public static class MoldSingle extends ItemMold.Mold {
      public ItemStack out;
      public NTMMaterial mat;
      public int amount;

      public MoldSingle(int id, int size, String name, ItemStack out, NTMMaterial mat, int amount) {
         super(id, size, name);
         this.out = out;
         this.mat = mat;
         this.amount = amount;
      }

      @Override
      public ItemStack getOutput(NTMMaterial mat) {
         return this.mat == mat ? this.out.copy() : null;
      }

      @Override
      public int getCost() {
         return this.amount;
      }

      @Override
      public String getTitle() {
         return this.out.getDisplayName() + " x" + this.out.stackSize;
      }
   }
}
