// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockAlgaeFilm.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.hashup.space.tileentity.machine.TileEntityAlgaeFilm;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.client.registry.RenderingRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class BlockAlgaeFilm extends BlockContainer implements ILookOverlay, ITooltipProvider {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public BlockAlgaeFilm(Material mat) {
      super(mat);
   }

   public int getRenderType() {
      return renderID;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      if (i == 0) {
         world.setBlockMetadataWithNotify(x, y, z, 2, 2);
      }

      if (i == 1) {
         world.setBlockMetadataWithNotify(x, y, z, 5, 2);
      }

      if (i == 2) {
         world.setBlockMetadataWithNotify(x, y, z, 3, 2);
      }

      if (i == 3) {
         world.setBlockMetadataWithNotify(x, y, z, 4, 2);
      }
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityAlgaeFilm();
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof TileEntityAlgaeFilm) {
         TileEntityAlgaeFilm film = (TileEntityAlgaeFilm)tile;
         List<String> text = new ArrayList<>();
         if (!film.canOperate) {
            text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! " + I18nUtil.resolveKey("atmosphere.noGravity") + " ! ! !");
         }

         text.add(
            EnumChatFormatting.GREEN
               + "-> "
               + EnumChatFormatting.RESET
               + film.tanks[0].getTankType().getLocalizedName()
               + ": "
               + film.tanks[0].getFill()
               + "/"
               + film.tanks[0].getMaxFill()
               + "mB"
         );
         text.add(
            EnumChatFormatting.RED
               + "<- "
               + EnumChatFormatting.RESET
               + film.tanks[1].getTankType().getLocalizedName()
               + ": "
               + film.tanks[1].getFill()
               + "/"
               + film.tanks[1].getMaxFill()
               + "mB"
         );
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
