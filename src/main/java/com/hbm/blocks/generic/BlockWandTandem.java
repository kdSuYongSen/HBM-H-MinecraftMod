package com.hbm.blocks.generic;

import com.hbm.blocks.IBlockSideRotation;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.interfaces.NotableComments;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.hbm.world.gen.nbt.INBTBlockTransformable;
import com.hbm.world.gen.nbt.JigsawPiece;
import com.hbm.world.gen.nbt.JigsawPool;
import com.hbm.world.gen.nbt.NBTStructure;
import com.hbm.world.gen.nbt.SpawnCondition;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.input.Keyboard;

@NotableComments
public class BlockWandTandem extends BlockContainer implements IBlockSideRotation, INBTBlockTransformable, IGUIProvider, ILookOverlay {
   private IIcon iconTop;
   private IIcon iconSide;
   private IIcon iconBack;

   public BlockWandTandem() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockWandTandem.TileEntityWandTandem();
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int l = BlockPistonBase.determineOrientation(world, x, y, z, player);
      world.setBlockMetadataWithNotify(x, y, z, l, 2);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("hbm:wand_tandem");
      this.iconTop = iconRegister.registerIcon("hbm:wand_tandem_top");
      this.iconSide = iconRegister.registerIcon("hbm:wand_tandem_side");
      this.iconBack = iconRegister.registerIcon("hbm:wand_tandem_back");
   }

   public IIcon getIcon(int side, int meta) {
      if (side == meta) {
         return this.blockIcon;
      } else if (IBlockSideRotation.isOpposite(side, meta)) {
         return this.iconBack;
      } else if (side <= 1) {
         return this.iconTop;
      } else {
         return side > 3 && meta <= 1 ? this.iconTop : this.iconSide;
      }
   }

   @Override
   public int getRotationFromSide(IBlockAccess world, int x, int y, int z, int side) {
      if (side == 0) {
         return IBlockSideRotation.topToBottom(this.getRotationFromSide(world, x, y, z, 1));
      } else {
         int meta = world.getBlockMetadata(x, y, z);
         if (side == meta || IBlockSideRotation.isOpposite(side, meta)) {
            return 0;
         } else if (meta == 0) {
            return 0;
         } else if (meta == 1) {
            return 3;
         } else {
            if (side == 1) {
               switch (meta) {
                  case 2:
                     return 3;
                  case 3:
                     return 0;
                  case 4:
                     return 1;
                  case 5:
                     return 2;
               }
            }

            if (meta == 2) {
               return side == 4 ? 2 : 1;
            } else if (meta == 3) {
               return side == 4 ? 1 : 2;
            } else if (meta == 4) {
               return side == 2 ? 1 : 2;
            } else if (meta == 5) {
               return side == 2 ? 2 : 1;
            } else {
               return 0;
            }
         }
      }
   }

   public int getRenderType() {
      return IBlockSideRotation.getRenderType();
   }

   @Override
   public int transformMeta(int meta, int coordBaseMode) {
      return INBTBlockTransformable.transformMetaDeco(meta, coordBaseMode);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (!(te instanceof BlockWandTandem.TileEntityWandTandem)) {
         return false;
      } else {
         BlockWandTandem.TileEntityWandTandem jigsaw = (BlockWandTandem.TileEntityWandTandem)te;
         if (player.getHeldItem() != null && player.getHeldItem().getItem() == Items.paper) {
            BlockWandTandem.TileEntityWandTandem.copyMode = true;
            if (!player.getHeldItem().hasTagCompound()) {
               player.getHeldItem().stackTagCompound = new NBTTagCompound();
               jigsaw.writeToNBT(player.getHeldItem().stackTagCompound);
            } else {
               jigsaw.readFromNBT(player.getHeldItem().stackTagCompound);
               jigsaw.markDirty();
            }

            BlockWandTandem.TileEntityWandTandem.copyMode = false;
            return true;
         } else if (!player.isSneaking()) {
            Block block = ModBlocks.getBlockFromStack(player.getHeldItem());
            if (block == ModBlocks.wand_air) {
               block = Blocks.air;
            }

            if (block != null && !ModBlocks.isStructureBlock(block, false)) {
               jigsaw.replaceBlock = block;
               jigsaw.replaceMeta = player.getHeldItem().getItemDamage();
               jigsaw.markDirty();
               return true;
            } else if (player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.wand_s) {
               return false;
            } else {
               if (world.isRemote) {
                  FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, x, y, z);
               }

               return true;
            }
         } else {
            return false;
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new BlockWandTandem.GuiWandTandem((BlockWandTandem.TileEntityWandTandem)world.getTileEntity(x, y, z));
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof BlockWandTandem.TileEntityWandTandem) {
         BlockWandTandem.TileEntityWandTandem jigsaw = (BlockWandTandem.TileEntityWandTandem)te;
         List<String> text = new ArrayList<>();
         text.add(EnumChatFormatting.GRAY + "Target pool: " + EnumChatFormatting.RESET + jigsaw.pool);
         text.add(EnumChatFormatting.GRAY + "Target name: " + EnumChatFormatting.RESET + jigsaw.target);
         text.add(EnumChatFormatting.GRAY + "Turns into: " + EnumChatFormatting.RESET + GameRegistry.findUniqueIdentifierFor(jigsaw.replaceBlock).toString());
         text.add(EnumChatFormatting.GRAY + "   with meta: " + EnumChatFormatting.RESET + jigsaw.replaceMeta);
         text.add(EnumChatFormatting.GRAY + "Joint type: " + EnumChatFormatting.RESET + (jigsaw.isRollable ? "Rollable" : "Aligned"));
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   public static class GuiWandTandem extends GuiScreen {
      private final BlockWandTandem.TileEntityWandTandem jigsaw;
      private GuiTextField textPool;
      private GuiTextField textTarget;
      private GuiButton jointToggle;

      public GuiWandTandem(BlockWandTandem.TileEntityWandTandem jigsaw) {
         this.jigsaw = jigsaw;
      }

      public void initGui() {
         Keyboard.enableRepeatEvents(true);
         this.textPool = new GuiTextField(this.fontRendererObj, this.width / 2 - 150, 50, 300, 20);
         this.textPool.setText(this.jigsaw.pool);
         this.textTarget = new GuiTextField(this.fontRendererObj, this.width / 2 + 10, 100, 140, 20);
         this.textTarget.setText(this.jigsaw.target);
         this.jointToggle = new GuiButton(0, this.width / 2 + 60, 150, 90, 20, this.jigsaw.isRollable ? "Rollable" : "Aligned");
      }

      public void drawScreen(int mouseX, int mouseY, float partialTicks) {
         this.drawDefaultBackground();
         this.drawString(this.fontRendererObj, "Target pool:", this.width / 2 - 150, 37, 10526880);
         this.textPool.drawTextBox();
         this.drawString(this.fontRendererObj, "Target name:", this.width / 2 + 10, 87, 10526880);
         this.textTarget.drawTextBox();
         this.drawString(this.fontRendererObj, "Joint type:", this.width / 2 + 60, 137, 10526880);
         this.jointToggle.drawButton(this.mc, mouseX, mouseY);
         super.drawScreen(mouseX, mouseY, partialTicks);
      }

      public void onGuiClosed() {
         Keyboard.enableRepeatEvents(false);
         NBTTagCompound data = new NBTTagCompound();
         this.jigsaw.writeToNBT(data);
         data.setString("pool", this.textPool.getText());
         data.setString("target", this.textTarget.getText());
         data.setBoolean("roll", this.jointToggle.displayString == "Rollable");
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.jigsaw.xCoord, this.jigsaw.yCoord, this.jigsaw.zCoord));
      }

      protected void keyTyped(char typedChar, int keyCode) {
         super.keyTyped(typedChar, keyCode);
         this.textPool.textboxKeyTyped(typedChar, keyCode);
         this.textTarget.textboxKeyTyped(typedChar, keyCode);
      }

      protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
         super.mouseClicked(mouseX, mouseY, mouseButton);
         this.textPool.mouseClicked(mouseX, mouseY, mouseButton);
         this.textTarget.mouseClicked(mouseX, mouseY, mouseButton);
         if (this.jointToggle.mousePressed(this.mc, mouseX, mouseY)) {
            this.jointToggle.displayString = this.jointToggle.displayString == "Rollable" ? "Aligned" : "Rollable";
         }
      }

      public boolean doesGuiPauseGame() {
         return false;
      }
   }

   public static class TileEntityWandTandem extends TileEntityLoadedBase implements IControlReceiver {
      public static boolean copyMode = false;
      private String pool = "default";
      private String target = "default";
      private Block replaceBlock = Blocks.air;
      private int replaceMeta = 0;
      private boolean isRollable = true;
      private boolean isArmed = false;
      private SpawnCondition structure;

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            this.tryGenerate();
            this.networkPackNT(15);
         }
      }

      private void tryGenerate() {
         if (this.isArmed && this.target != null && !this.target.isEmpty() && this.pool != null && !this.pool.isEmpty()) {
            JigsawPool pool = this.structure.getPool(this.pool);
            if (pool != null) {
               JigsawPiece nextPiece = pool.get(this.worldObj.rand);
               if (nextPiece != null) {
                  ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
                  List<NBTStructure.JigsawConnection> connectionPool = nextPiece.structure.getConnectionPool(dir, this.target);
                  if (connectionPool != null) {
                     NBTStructure.JigsawConnection toConnection = connectionPool.get(this.worldObj.rand.nextInt(connectionPool.size()));
                     int nextCoordBase = this.directionOffsetToCoordBase(dir.getOpposite(), toConnection.dir);
                     BlockPos pos = new BlockPos(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ);
                     int ox = nextPiece.structure.rotateX(toConnection.pos.x, toConnection.pos.z, nextCoordBase);
                     int oy = toConnection.pos.y;
                     int oz = nextPiece.structure.rotateZ(toConnection.pos.x, toConnection.pos.z, nextCoordBase);
                     nextPiece.structure.build(this.worldObj, nextPiece, pos.getX() - ox, pos.getY() - oy, pos.getZ() - oz, nextCoordBase, this.structure.name);
                     this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, this.replaceBlock, this.replaceMeta, 2);
                  }
               }
            }
         }
      }

      private int directionOffsetToCoordBase(ForgeDirection from, ForgeDirection to) {
         for (int i = 0; i < 4; i++) {
            if (from == to) {
               return i % 4;
            }

            from = from.getRotation(ForgeDirection.DOWN);
         }

         return 0;
      }

      @Override
      public void serialize(ByteBuf buf) {
         BufferUtil.writeString(buf, this.pool);
         BufferUtil.writeString(buf, this.target);
         buf.writeInt(Block.getIdFromBlock(this.replaceBlock));
         buf.writeInt(this.replaceMeta);
         buf.writeBoolean(this.isRollable);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.pool = BufferUtil.readString(buf);
         this.target = BufferUtil.readString(buf);
         this.replaceBlock = Block.getBlockById(buf.readInt());
         this.replaceMeta = buf.readInt();
         this.isRollable = buf.readBoolean();
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         if (!copyMode) {
            super.writeToNBT(nbt);
            nbt.setInteger("direction", this.getBlockMetadata());
            if (this.isArmed) {
               nbt.setBoolean("isArmed", this.isArmed);
               nbt.setString("structure", this.structure.name);
            }
         }

         nbt.setString("pool", this.pool);
         nbt.setString("target", this.target);
         nbt.setString("block", GameRegistry.findUniqueIdentifierFor(this.replaceBlock).toString());
         nbt.setInteger("meta", this.replaceMeta);
         nbt.setBoolean("roll", this.isRollable);
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         if (!copyMode) {
            super.readFromNBT(nbt);
            this.isArmed = nbt.getBoolean("isArmed");
            this.structure = NBTStructure.getStructure(nbt.getString("structure"));
         }

         this.pool = nbt.getString("pool");
         this.target = nbt.getString("target");
         this.replaceBlock = Block.getBlockFromName(nbt.getString("block"));
         this.replaceMeta = nbt.getInteger("meta");
         this.isRollable = nbt.getBoolean("roll");
      }

      @Override
      public boolean hasPermission(EntityPlayer player) {
         return true;
      }

      @Override
      public void receiveControl(EntityPlayer player, NBTTagCompound nbt) {
         this.readFromNBT(nbt);
         this.markDirty();
      }

      public void arm(SpawnCondition structure) {
         this.isArmed = true;
         this.structure = structure;
      }
   }
}
