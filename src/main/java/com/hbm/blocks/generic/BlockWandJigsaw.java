package com.hbm.blocks.generic;

import com.hbm.blocks.IBlockSideRotation;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.i18n.I18nUtil;
import com.hbm.world.gen.nbt.INBTBlockTransformable;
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
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import org.lwjgl.input.Keyboard;

public class BlockWandJigsaw extends BlockContainer implements IBlockSideRotation, INBTBlockTransformable, IGUIProvider, ILookOverlay {
   private IIcon iconTop;
   private IIcon iconSide;
   private IIcon iconBack;

   public BlockWandJigsaw() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockWandJigsaw.TileEntityWandJigsaw();
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int l = BlockPistonBase.determineOrientation(world, x, y, z, player);
      world.setBlockMetadataWithNotify(x, y, z, l, 2);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("hbm:wand_jigsaw");
      this.iconTop = iconRegister.registerIcon("hbm:wand_jigsaw_top");
      this.iconSide = iconRegister.registerIcon("hbm:wand_jigsaw_side");
      this.iconBack = iconRegister.registerIcon("hbm:wand_jigsaw_back");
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
      if (!(te instanceof BlockWandJigsaw.TileEntityWandJigsaw)) {
         return false;
      } else {
         BlockWandJigsaw.TileEntityWandJigsaw jigsaw = (BlockWandJigsaw.TileEntityWandJigsaw)te;
         if (!player.isSneaking()) {
            Block block = ModBlocks.getBlockFromStack(player.getHeldItem());
            if (block == ModBlocks.wand_air) {
               block = Blocks.air;
            }

            if (block != null && !ModBlocks.isStructureBlock(block, false)) {
               jigsaw.replaceBlock = block;
               jigsaw.replaceMeta = player.getHeldItem().getItemDamage();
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
      return new BlockWandJigsaw.GuiWandJigsaw((BlockWandJigsaw.TileEntityWandJigsaw)world.getTileEntity(x, y, z));
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof BlockWandJigsaw.TileEntityWandJigsaw) {
         BlockWandJigsaw.TileEntityWandJigsaw jigsaw = (BlockWandJigsaw.TileEntityWandJigsaw)te;
         List<String> text = new ArrayList<>();
         text.add(EnumChatFormatting.GRAY + "Target pool: " + EnumChatFormatting.RESET + jigsaw.pool);
         text.add(EnumChatFormatting.GRAY + "Name: " + EnumChatFormatting.RESET + jigsaw.name);
         text.add(EnumChatFormatting.GRAY + "Target name: " + EnumChatFormatting.RESET + jigsaw.target);
         text.add(EnumChatFormatting.GRAY + "Turns into: " + EnumChatFormatting.RESET + GameRegistry.findUniqueIdentifierFor(jigsaw.replaceBlock).toString());
         text.add(EnumChatFormatting.GRAY + "   with meta: " + EnumChatFormatting.RESET + jigsaw.replaceMeta);
         text.add(
            EnumChatFormatting.GRAY + "Selection/Placement priority: " + EnumChatFormatting.RESET + jigsaw.selectionPriority + "/" + jigsaw.placementPriority
         );
         text.add(EnumChatFormatting.GRAY + "Joint type: " + EnumChatFormatting.RESET + (jigsaw.isRollable ? "Rollable" : "Aligned"));
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   public static class GuiWandJigsaw extends GuiScreen {
      private final BlockWandJigsaw.TileEntityWandJigsaw jigsaw;
      private GuiTextField textPool;
      private GuiTextField textName;
      private GuiTextField textTarget;
      private GuiTextField textSelectionPriority;
      private GuiTextField textPlacementPriority;
      private GuiButton jointToggle;

      public GuiWandJigsaw(BlockWandJigsaw.TileEntityWandJigsaw jigsaw) {
         this.jigsaw = jigsaw;
      }

      public void initGui() {
         Keyboard.enableRepeatEvents(true);
         this.textPool = new GuiTextField(this.fontRendererObj, this.width / 2 - 150, 50, 300, 20);
         this.textPool.setText(this.jigsaw.pool);
         this.textName = new GuiTextField(this.fontRendererObj, this.width / 2 - 150, 100, 140, 20);
         this.textName.setText(this.jigsaw.name);
         this.textTarget = new GuiTextField(this.fontRendererObj, this.width / 2 + 10, 100, 140, 20);
         this.textTarget.setText(this.jigsaw.target);
         this.textSelectionPriority = new GuiTextField(this.fontRendererObj, this.width / 2 - 150, 150, 90, 20);
         this.textSelectionPriority.setText("" + this.jigsaw.selectionPriority);
         this.textPlacementPriority = new GuiTextField(this.fontRendererObj, this.width / 2 - 40, 150, 90, 20);
         this.textPlacementPriority.setText("" + this.jigsaw.placementPriority);
         this.jointToggle = new GuiButton(0, this.width / 2 + 60, 150, 90, 20, this.jigsaw.isRollable ? "Rollable" : "Aligned");
      }

      public void drawScreen(int mouseX, int mouseY, float partialTicks) {
         this.drawDefaultBackground();
         this.drawString(this.fontRendererObj, "Target pool:", this.width / 2 - 150, 37, 10526880);
         this.textPool.drawTextBox();
         this.drawString(this.fontRendererObj, "Name:", this.width / 2 - 150, 87, 10526880);
         this.textName.drawTextBox();
         this.drawString(this.fontRendererObj, "Target name:", this.width / 2 + 10, 87, 10526880);
         this.textTarget.drawTextBox();
         this.drawString(this.fontRendererObj, "Selection priority:", this.width / 2 - 150, 137, 10526880);
         this.textSelectionPriority.drawTextBox();
         this.drawString(this.fontRendererObj, "Placement priority:", this.width / 2 - 40, 137, 10526880);
         this.textPlacementPriority.drawTextBox();
         this.drawString(this.fontRendererObj, "Joint type:", this.width / 2 + 60, 137, 10526880);
         this.jointToggle.drawButton(this.mc, mouseX, mouseY);
         super.drawScreen(mouseX, mouseY, partialTicks);
      }

      public void onGuiClosed() {
         Keyboard.enableRepeatEvents(false);
         NBTTagCompound data = new NBTTagCompound();
         this.jigsaw.writeToNBT(data);
         data.setString("pool", this.textPool.getText());
         data.setString("name", this.textName.getText());
         data.setString("target", this.textTarget.getText());

         try {
            data.setInteger("selection", Integer.parseInt(this.textSelectionPriority.getText()));
         } catch (Exception var4) {
         }

         try {
            data.setInteger("placement", Integer.parseInt(this.textPlacementPriority.getText()));
         } catch (Exception var3) {
         }

         data.setBoolean("roll", this.jointToggle.displayString == "Rollable");
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.jigsaw.xCoord, this.jigsaw.yCoord, this.jigsaw.zCoord));
      }

      protected void keyTyped(char typedChar, int keyCode) {
         super.keyTyped(typedChar, keyCode);
         this.textPool.textboxKeyTyped(typedChar, keyCode);
         this.textName.textboxKeyTyped(typedChar, keyCode);
         this.textTarget.textboxKeyTyped(typedChar, keyCode);
         this.textSelectionPriority.textboxKeyTyped(typedChar, keyCode);
         this.textPlacementPriority.textboxKeyTyped(typedChar, keyCode);
      }

      protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
         super.mouseClicked(mouseX, mouseY, mouseButton);
         this.textPool.mouseClicked(mouseX, mouseY, mouseButton);
         this.textName.mouseClicked(mouseX, mouseY, mouseButton);
         this.textTarget.mouseClicked(mouseX, mouseY, mouseButton);
         this.textSelectionPriority.mouseClicked(mouseX, mouseY, mouseButton);
         this.textPlacementPriority.mouseClicked(mouseX, mouseY, mouseButton);
         if (this.jointToggle.mousePressed(this.mc, mouseX, mouseY)) {
            System.out.println("displayString: " + this.jointToggle.displayString);
            this.jointToggle.displayString = this.jointToggle.displayString == "Rollable" ? "Aligned" : "Rollable";
         }
      }
   }

   public static class TileEntityWandJigsaw extends TileEntityLoadedBase implements IControlReceiver {
      private int selectionPriority = 0;
      private int placementPriority = 0;
      private String pool = "default";
      private String name = "default";
      private String target = "default";
      private Block replaceBlock = Blocks.air;
      private int replaceMeta = 0;
      private boolean isRollable = true;

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            this.networkPackNT(15);
         }
      }

      @Override
      public void serialize(ByteBuf buf) {
         buf.writeInt(this.selectionPriority);
         buf.writeInt(this.placementPriority);
         BufferUtil.writeString(buf, this.pool);
         BufferUtil.writeString(buf, this.name);
         BufferUtil.writeString(buf, this.target);
         buf.writeInt(Block.getIdFromBlock(this.replaceBlock));
         buf.writeInt(this.replaceMeta);
         buf.writeBoolean(this.isRollable);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.selectionPriority = buf.readInt();
         this.placementPriority = buf.readInt();
         this.pool = BufferUtil.readString(buf);
         this.name = BufferUtil.readString(buf);
         this.target = BufferUtil.readString(buf);
         this.replaceBlock = Block.getBlockById(buf.readInt());
         this.replaceMeta = buf.readInt();
         this.isRollable = buf.readBoolean();
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setInteger("direction", this.getBlockMetadata());
         nbt.setInteger("selection", this.selectionPriority);
         nbt.setInteger("placement", this.placementPriority);
         nbt.setString("pool", this.pool);
         nbt.setString("name", this.name);
         nbt.setString("target", this.target);
         nbt.setString("block", GameRegistry.findUniqueIdentifierFor(this.replaceBlock).toString());
         nbt.setInteger("meta", this.replaceMeta);
         nbt.setBoolean("roll", this.isRollable);
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.selectionPriority = nbt.getInteger("selection");
         this.placementPriority = nbt.getInteger("placement");
         this.pool = nbt.getString("pool");
         this.name = nbt.getString("name");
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
   }
}
