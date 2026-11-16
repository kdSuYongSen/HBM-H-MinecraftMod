package com.hbm.blocks.generic;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.items.ModItems;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Locale;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;

public class BlockCap extends BlockEnumMulti {
   protected IIcon[] iconsTop;

   public BlockCap() {
      super(Material.iron, BlockCap.EnumCapBlock.class, true, true);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister reg) {
      Enum[] enums = this.theEnum.getEnumConstants();
      this.icons = new IIcon[enums.length];
      this.iconsTop = new IIcon[enums.length];

      for (int i = 0; i < this.icons.length; i++) {
         Enum num = enums[i];
         this.icons[i] = reg.registerIcon(this.getTextureMultiName(num));
         this.iconsTop[i] = reg.registerIcon(this.getTextureMultiName(num) + "_top");
      }
   }

   @Override
   public String getTextureMultiName(Enum num) {
      return this.getTextureName() + "_" + num.name().toLowerCase(Locale.US);
   }

   @Override
   public String getUnlocalizedMultiName(Enum num) {
      return super.getUnlocalizedName() + "_" + num.name().toLowerCase(Locale.US);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IIcon getIcon(int side, int meta) {
      return side != 0 && side != 1 ? this.icons[meta % this.icons.length] : this.iconsTop[meta % this.iconsTop.length];
   }

   public Item getItemDropped(int meta, Random rand, int j) {
      BlockCap.EnumCapBlock cap = EnumUtil.grabEnumSafely(BlockCap.EnumCapBlock.class, meta);
      if (cap == BlockCap.EnumCapBlock.NUKA) {
         return ModItems.cap_nuka;
      } else if (cap == BlockCap.EnumCapBlock.QUANTUM) {
         return ModItems.cap_quantum;
      } else if (cap == BlockCap.EnumCapBlock.SPARKLE) {
         return ModItems.cap_sparkle;
      } else if (cap == BlockCap.EnumCapBlock.RAD) {
         return ModItems.cap_rad;
      } else if (cap == BlockCap.EnumCapBlock.KORL) {
         return ModItems.cap_korl;
      } else {
         return cap == BlockCap.EnumCapBlock.FRITZ ? ModItems.cap_fritz : null;
      }
   }

   public int quantityDropped(Random rand) {
      return 128;
   }

   public static enum EnumCapBlock {
      NUKA,
      QUANTUM,
      SPARKLE,
      RAD,
      KORL,
      FRITZ;
   }
}
