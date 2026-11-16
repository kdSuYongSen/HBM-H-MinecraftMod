package com.hbm.blocks.machine;

import com.hbm.blocks.ILookOverlay;
import com.hbm.tileentity.machine.TileEntityDeuteriumExtractor;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class MachineDeuteriumExtractor extends BlockContainer implements ILookOverlay {
   @SideOnly(Side.CLIENT)
   private IIcon iconTopH2O;

   public MachineDeuteriumExtractor(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      boolean var3 = false;
      return new TileEntityDeuteriumExtractor();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("hbm:deuterium_extractor_side");
      this.iconTopH2O = iconRegister.registerIcon("hbm:deuterium_extractor_top_water");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side != 0 && side != 1 ? this.blockIcon : this.iconTopH2O;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityDeuteriumExtractor) {
         TileEntityDeuteriumExtractor extractor = (TileEntityDeuteriumExtractor)te;
         List<String> text = new ArrayList<>();
         text.add(
            (extractor.power < extractor.getMaxPower() / 20L ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
               + "Power: "
               + BobMathUtil.getShortNumber(extractor.power)
               + "HE"
         );

         for (int i = 0; i < extractor.tanks.length; i++) {
            text.add(
               (i < 1 ? EnumChatFormatting.GREEN + "-> " : EnumChatFormatting.RED + "<- ")
                  + EnumChatFormatting.RESET
                  + extractor.tanks[i].getTankType().getLocalizedName()
                  + ": "
                  + extractor.tanks[i].getFill()
                  + "/"
                  + extractor.tanks[i].getMaxFill()
                  + "mB"
            );
         }

         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }
}
