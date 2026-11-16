package com.hbm.blocks.generic;

import api.hbm.fluidmk2.IFluidReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.ClientConfig;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemRebarPlacer;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.render.block.ISBRHUniversal;
import com.hbm.render.util.RenderBlocksNT;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.RebarNetwork;
import com.hbm.uninos.networkproviders.RebarNetworkProvider;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Compat;
import com.hbm.util.InventoryUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public class BlockRebar extends BlockContainer implements ISBRHUniversal {
   @SideOnly(Side.CLIENT)
   protected IIcon concrete;

   public BlockRebar() {
      super(Material.iron);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.concrete = reg.registerIcon("hbm:concrete_liquid");
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockRebar.TileEntityRebar();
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

   @SideOnly(Side.CLIENT)
   public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
      return true;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof BlockRebar.TileEntityRebar) {
         BlockRebar.TileEntityRebar rebar = (BlockRebar.TileEntityRebar)tile;
         rebar.hasConnection = false;

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            TileEntity neighbor = Compat.getTileStandard(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
            if (neighbor instanceof TileEntityPipeBaseNT) {
               rebar.hasConnection = true;
               return;
            }
         }
      }
   }

   @Override
   public void renderInventoryBlock(Block block, int meta, int modelId, Object renderBlocks) {
      GL11.glPushMatrix();
      RenderBlocks renderer = (RenderBlocks)renderBlocks;
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      double o = 0.25;
      renderer.setRenderBounds(0.4375 - o, 0.0, 0.4375 - o, 0.5625 - o, 1.0, 0.5625 - o);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.4375 - o, 0.0, 0.4375 + o, 0.5625 - o, 1.0, 0.5625 + o);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.4375 + o, 0.0, 0.4375 - o, 0.5625 + o, 1.0, 0.5625 - o);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.4375 + o, 0.0, 0.4375 + o, 0.5625 + o, 1.0, 0.5625 + o);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.0, 0.4375 - o, 0.4375 - o, 1.0, 0.5625 - o, 0.5625 - o);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.0, 0.4375 - o, 0.4375 + o, 1.0, 0.5625 - o, 0.5625 + o);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.0, 0.4375 + o, 0.4375 - o, 1.0, 0.5625 + o, 0.5625 - o);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.0, 0.4375 + o, 0.4375 + o, 1.0, 0.5625 + o, 0.5625 + o);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.4375 - o, 0.4375 - o, 0.0, 0.5625 - o, 0.5625 - o, 1.0);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.4375 - o, 0.4375 + o, 0.0, 0.5625 - o, 0.5625 + o, 1.0);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.4375 + o, 0.4375 - o, 0.0, 0.5625 + o, 0.5625 - o, 1.0);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      renderer.setRenderBounds(0.4375 + o, 0.4375 + o, 0.0, 0.5625 + o, 0.5625 + o, 1.0);
      RenderBlocksNT.renderStandardInventoryBlock(block, meta, renderer);
      GL11.glPopMatrix();
   }

   @Override
   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, Object renderBlocks) {
      RenderBlocksNT renderer = RenderBlocksNT.INSTANCE.setWorld(world);
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      double o = 0.25;
      double min = -0.001;
      double max = 1.001;
      if (ClientConfig.RENDER_REBAR_SIMPLE.get()) {
         renderer.setRenderBounds(0.4375, min, 0.4375, 0.5625, max, 0.5625);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(min, 0.4375, 0.4375, max, 0.5625, 0.5625);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.4375, 0.4375, min, 0.5625, 0.5625, max);
         renderer.renderStandardBlock(block, x, y, z);
      } else {
         renderer.setRenderBounds(0.4375 - o, min, 0.4375 - o, 0.5625 - o, max, 0.5625 - o);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.4375 - o, min, 0.4375 + o, 0.5625 - o, max, 0.5625 + o);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.4375 + o, min, 0.4375 - o, 0.5625 + o, max, 0.5625 - o);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.4375 + o, min, 0.4375 + o, 0.5625 + o, max, 0.5625 + o);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(min, 0.4375 - o, 0.4375 - o, max, 0.5625 - o, 0.5625 - o);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(min, 0.4375 - o, 0.4375 + o, max, 0.5625 - o, 0.5625 + o);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(min, 0.4375 + o, 0.4375 - o, max, 0.5625 + o, 0.5625 - o);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(min, 0.4375 + o, 0.4375 + o, max, 0.5625 + o, 0.5625 + o);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.4375 - o, 0.4375 - o, min, 0.5625 - o, 0.5625 - o, max);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.4375 - o, 0.4375 + o, min, 0.5625 - o, 0.5625 + o, max);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.4375 + o, 0.4375 - o, min, 0.5625 + o, 0.5625 - o, max);
         renderer.renderStandardBlock(block, x, y, z);
         renderer.setRenderBounds(0.4375 + o, 0.4375 + o, min, 0.5625 + o, 0.5625 + o, max);
         renderer.renderStandardBlock(block, x, y, z);
      }

      return true;
   }

   @SideOnly(Side.CLIENT)
   public static void renderRebar(List tiles, float interp) {
      List<BlockRebar.TileEntityRebar> rebars = new ArrayList<>();

      for (Object o : tiles) {
         if (o instanceof BlockRebar.TileEntityRebar) {
            BlockRebar.TileEntityRebar rebar = (BlockRebar.TileEntityRebar)o;
            if (rebar.progress > 0) {
               rebars.add(rebar);
            }

            if (rebars.size() >= ClientConfig.RENDER_REBAR_LIMIT.get()) {
               break;
            }
         }
      }

      Minecraft mc = Minecraft.getMinecraft();
      EntityPlayer player = mc.thePlayer;
      World world = mc.theWorld;
      double dx = player.prevPosX + (player.posX - player.prevPosX) * interp;
      double dy = player.prevPosY + (player.posY - player.prevPosY) * interp;
      double dz = player.prevPosZ + (player.posZ - player.prevPosZ) * interp;
      if (!rebars.isEmpty()) {
         GL11.glPushMatrix();
         GL11.glShadeModel(7425);
         EntityRenderer entityRenderer = mc.entityRenderer;
         entityRenderer.enableLightmap(interp);
         RenderBlocksNT renderer = RenderBlocksNT.INSTANCE.setWorld(world);
         renderer.setOverrideBlockTexture(((BlockRebar)ModBlocks.rebar).concrete);
         mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         Tessellator tess = Tessellator.instance;
         tess.startDrawingQuads();

         for (BlockRebar.TileEntityRebar rebarx : rebars) {
            tess.setTranslation(-dx, -dy, -dz);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
            renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, rebarx.progress / 1000.0, 1.0);
            renderer.renderStandardBlock(ModBlocks.rebar, rebarx.xCoord, rebarx.yCoord, rebarx.zCoord);
         }

         tess.draw();
         tess.setTranslation(0.0, 0.0, 0.0);
         renderer.clearOverrideBlockTexture();
         entityRenderer.disableLightmap(interp);
         GL11.glShadeModel(7424);
         GL11.glPopMatrix();
      }

      if (player.getHeldItem() != null
         && player.getHeldItem().getItem() == ModItems.rebar_placer
         && player.getHeldItem().hasTagCompound()
         && player.getHeldItem().stackTagCompound.hasKey("pos")
         && mc.objectMouseOver != null
         && mc.objectMouseOver.typeOfHit == MovingObjectType.BLOCK) {
         int[] pos = player.getHeldItem().stackTagCompound.getIntArray("pos");
         MovingObjectPosition mop = mc.objectMouseOver;
         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         int iX = mop.blockX + dir.offsetX;
         int iY = mop.blockY + dir.offsetY;
         int iZ = mop.blockZ + dir.offsetZ;
         double minX = Math.min(pos[0], iX) + 0.125;
         double maxX = Math.max(pos[0], iX) + 0.875;
         double minY = Math.min(pos[1], iY) + 0.125;
         double maxY = Math.max(pos[1], iY) + 0.875;
         double minZ = Math.min(pos[2], iZ) + 0.125;
         double maxZ = Math.max(pos[2], iZ) + 0.875;
         GL11.glPushMatrix();
         GL11.glDisable(2896);
         GL11.glDisable(3553);
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         Tessellator tess = Tessellator.instance;
         tess.setTranslation(-dx, -dy, -dz);
         tess.startDrawing(1);
         tess.setBrightness(240);
         tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
         tess.addVertex(minX, maxY, minZ);
         tess.addVertex(minX, maxY, maxZ);
         tess.addVertex(minX, maxY, maxZ);
         tess.addVertex(maxX, maxY, maxZ);
         tess.addVertex(maxX, maxY, maxZ);
         tess.addVertex(maxX, maxY, minZ);
         tess.addVertex(maxX, maxY, minZ);
         tess.addVertex(minX, maxY, minZ);
         tess.addVertex(minX, minY, minZ);
         tess.addVertex(minX, minY, maxZ);
         tess.addVertex(minX, minY, maxZ);
         tess.addVertex(maxX, minY, maxZ);
         tess.addVertex(maxX, minY, maxZ);
         tess.addVertex(maxX, minY, minZ);
         tess.addVertex(maxX, minY, minZ);
         tess.addVertex(minX, minY, minZ);
         tess.addVertex(minX, minY, minZ);
         tess.addVertex(minX, maxY, minZ);
         tess.addVertex(maxX, minY, minZ);
         tess.addVertex(maxX, maxY, minZ);
         tess.addVertex(maxX, minY, maxZ);
         tess.addVertex(maxX, maxY, maxZ);
         tess.addVertex(minX, minY, maxZ);
         tess.addVertex(minX, maxY, maxZ);
         tess.draw();
         tess.setTranslation(0.0, 0.0, 0.0);
         GL11.glEnable(3553);
         GL11.glDisable(2896);
         GL11.glPopMatrix();
         int rebarLeft = InventoryUtil.countAStackMatches(player, new RecipesCommon.ComparableStack(ModBlocks.rebar), true);
         int rebarRequired = (Math.max(pos[0], iX) - Math.min(pos[0], iX) + 1)
            * (Math.max(pos[1], iY) - Math.min(pos[1], iY) + 1)
            * (Math.max(pos[2], iZ) - Math.min(pos[2], iZ) + 1);
         MainRegistry.proxy
            .displayTooltip("" + (rebarRequired > rebarLeft ? EnumChatFormatting.RED : EnumChatFormatting.GREEN) + rebarLeft + " / " + rebarRequired, 1000, 3);
      }
   }

   public static class RebarNode extends GenNode<RebarNetwork> {
      public RebarNode(INetworkProvider<RebarNetwork> provider, BlockPos... positions) {
         super(provider, positions);
      }

      public BlockRebar.RebarNode setConnections(DirPos... connections) {
         super.setConnections(connections);
         return this;
      }
   }

   public static class TileEntityRebar extends TileEntityLoadedBase implements IFluidReceiverMK2, IBufPacketReceiver {
      public Block concrete;
      public int concreteMeta;
      public int progress;
      public int prevProgress;
      protected BlockRebar.RebarNode node;
      public boolean hasConnection = false;

      public BlockRebar.TileEntityRebar setup(Block b, int m) {
         this.concrete = b;
         this.concreteMeta = m;
         return this;
      }

      @Override
      public boolean canConnect(FluidType type, ForgeDirection dir) {
         return dir == ForgeDirection.UP && type == Fluids.CONCRETE;
      }

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            if (this.hasConnection) {
               if (this.fluidInPorts == null) {
                  this.fluidInPorts = new TilePort[1];
                  this.fluidInPorts[0] = new TilePort()
                     .setupOwner(this)
                     .setupType(Fluids.CONCRETE.getNetworkProvider())
                     .setupPositions(new BlockPos(this.xCoord, this.yCoord, this.zCoord))
                     .setupConnections(new DirPos(this.xCoord, this.yCoord + 1, this.zCoord, Library.POS_Y));
               }

               this.fluidInPorts[0].update(this.worldObj);
               this.fluidInPorts[0].checkSubscribe(this.worldObj);
            } else if (this.fluidInPorts != null) {
               this.fluidInPorts[0].disableIfPresent(this.worldObj);
               this.fluidInPorts = null;
            }

            if (this.prevProgress != this.progress) {
               this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
               this.prevProgress = this.progress;
            }

            if (this.progress >= 1000) {
               if (this.concrete != null && ItemRebarPlacer.isValidConk(Item.getItemFromBlock(this.concrete), this.concreteMeta)) {
                  this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, this.concrete, this.concreteMeta, 3);
               } else {
                  this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.concrete_rebar);
               }

               return;
            }

            if (this.node == null || this.node.expired) {
               this.node = (BlockRebar.RebarNode)UniNodespace.getNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, RebarNetworkProvider.THE_PROVIDER);
               if (this.node == null || this.node.expired) {
                  this.node = this.createNode();
                  UniNodespace.createNode(this.worldObj, this.node);
               }
            }

            this.networkPackNT(100);
         }
      }

      @Override
      public void invalidate() {
         super.invalidate();
         if (this.fluidInPorts != null) {
            this.fluidInPorts[0].disable();
         }

         if (!this.worldObj.isRemote && this.node != null) {
            UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, RebarNetworkProvider.THE_PROVIDER);
         }
      }

      @Override
      public void serialize(ByteBuf buf) {
         buf.writeInt(this.progress);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.progress = buf.readInt();
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.progress = nbt.getInteger("progress");
         this.hasConnection = nbt.getBoolean("hasConnection");
         if (nbt.hasKey("block")) {
            this.concrete = Block.getBlockById(nbt.getInteger("block"));
            this.concreteMeta = nbt.getInteger("meta");
         }
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setInteger("progress", this.progress);
         nbt.setBoolean("hasConnection", this.hasConnection);
         if (this.concrete != null) {
            nbt.setInteger("block", Block.getIdFromBlock(this.concrete));
            nbt.setInteger("meta", this.concreteMeta);
         }
      }

      public BlockRebar.RebarNode createNode() {
         return new BlockRebar.RebarNode(RebarNetworkProvider.THE_PROVIDER, new BlockPos(super.xCoord, super.yCoord, super.zCoord))
            .setConnections(
               new DirPos(super.xCoord + 1, super.yCoord, super.zCoord, Library.POS_X),
               new DirPos(super.xCoord - 1, super.yCoord, super.zCoord, Library.NEG_X),
               new DirPos(super.xCoord, super.yCoord + 1, super.zCoord, Library.POS_Y),
               new DirPos(super.xCoord, super.yCoord - 1, super.zCoord, Library.NEG_Y),
               new DirPos(super.xCoord, super.yCoord, super.zCoord + 1, Library.POS_Z),
               new DirPos(super.xCoord, super.yCoord, super.zCoord - 1, Library.NEG_Z)
            );
      }

      @Override
      public FluidTank[] getAllTanks() {
         FluidTank tank = new FluidTank(Fluids.CONCRETE, 1000);
         tank.setFill(this.progress);
         return new FluidTank[]{tank};
      }

      @Override
      public long transferFluid(FluidType type, int pressure, long amount) {
         if (type != Fluids.CONCRETE) {
            return amount;
         } else if (this.node != null && !this.node.expired && this.node.hasValidNet()) {
            List<BlockRebar.TileEntityRebar> lowestLinks = new ArrayList<>();
            int lowestY = 256;
            int progress = 0;
            int capacity = 0;

            for (Object o : this.node.net.links) {
               BlockRebar.RebarNode node = (BlockRebar.RebarNode)o;
               int y = node.positions[0].getY();
               if (y < lowestY) {
                  lowestY = y;
                  progress = 0;
                  capacity = 0;
                  lowestLinks.clear();
               }

               if (y == lowestY) {
                  TileEntity tile = this.worldObj.getTileEntity(node.positions[0].getX(), y, node.positions[0].getZ());
                  if (tile instanceof BlockRebar.TileEntityRebar) {
                     BlockRebar.TileEntityRebar rebar = (BlockRebar.TileEntityRebar)tile;
                     progress += rebar.progress;
                     capacity += 1000;
                     lowestLinks.add(rebar);
                  }
               }
            }

            if (capacity > 0 && !lowestLinks.isEmpty()) {
               int maxSpeed = 50;
               int maxAccept = (int)BobMathUtil.min((long)(capacity - progress), amount, (long)(maxSpeed * lowestLinks.size()));
               int target = Math.min((progress + maxAccept) / lowestLinks.size(), 1000);

               for (BlockRebar.TileEntityRebar rebar : lowestLinks) {
                  if (rebar.progress < target) {
                     int delta = target - rebar.progress;
                     if (delta <= amount) {
                        rebar.progress += delta;
                        amount -= delta;
                     }
                  }
               }
            }

            return amount;
         } else {
            return amount;
         }
      }

      @Override
      public long getDemand(FluidType type, int pressure) {
         return 10000L;
      }
   }
}
