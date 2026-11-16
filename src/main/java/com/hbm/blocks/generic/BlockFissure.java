package com.hbm.blocks.generic;

import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.blocks.IBlockMultiPass;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.render.block.RenderBlockMultipass;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockFissure extends BlockContainer implements IBlockMultiPass {
   private IIcon overlay;

   public BlockFissure() {
      super(Material.rock);
      this.setBlockTextureName("bedrock");
      this.setBlockUnbreakable();
      this.setResistance(1000000.0F);
      this.setTickRandomly(true);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("bedrock");
      this.overlay = reg.registerIcon("hbm:molten_overlay");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return RenderBlockMultipass.currentPass == 0 ? Blocks.bedrock.getIcon(0, 0) : this.overlay;
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      boolean crater = world.getBlockMetadata(x, y, z) != 0;
      if (world.getBlock(x, y + 1, z).isReplaceable(world, x, y + 1, z)) {
         world.setBlock(x, y + 1, z, crater ? ModBlocks.rad_lava_block : ModBlocks.volcanic_lava_block);
      }
   }

   @Override
   public boolean shouldRenderItemMulti() {
      return true;
   }

   @Override
   public int getPasses() {
      return 2;
   }

   public int getRenderType() {
      return IBlockMultiPass.getRenderType();
   }

   public TileEntity createNewTileEntity(World p_149915_1_, int p_149915_2_) {
      return new BlockFissure.TileEntityFissure();
   }

   public static class TileEntityFissure extends TileEntityLoadedBase implements IFluidStandardSenderMK2 {
      public FluidTank lava = new FluidTank(Fluids.LAVA, 1000);
      protected TilePort.PortDef[] cachedPorts;

      public TilePort.PortDef[] getPorts() {
         if (this.cachedPorts == null) {
            this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
         }

         return this.cachedPorts;
      }

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            this.setupFluidPorts(this.getPorts());
            this.updatePortFIFO();
            this.lava.setFill(1000);
         }
      }

      @Override
      public FluidTank[] getAllTanks() {
         return new FluidTank[]{this.lava};
      }

      @Override
      public FluidTank[] getSendingTanks() {
         return new FluidTank[]{this.lava};
      }
   }
}
