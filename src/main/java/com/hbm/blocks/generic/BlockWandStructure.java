package com.hbm.blocks.generic;

import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.ServerConfig;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.element.GuiFileList;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.Tuple;
import com.hbm.util.i18n.I18nUtil;
import com.hbm.world.gen.nbt.NBTStructure;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.File;
import java.io.FileFilter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent.Action;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import org.lwjgl.input.Keyboard;

public class BlockWandStructure extends BlockContainer implements IBlockMulti, IGUIProvider, ILookOverlay {
   private IIcon saveIcon;
   private IIcon loadIcon;

   public BlockWandStructure() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new BlockWandStructure.TileEntityWandStructure();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.saveIcon = iconRegister.registerIcon("hbm:wand_structure_save");
      this.loadIcon = iconRegister.registerIcon("hbm:wand_structure_load");
   }

   public IIcon getIcon(int side, int meta) {
      return meta == 1 ? this.loadIcon : this.saveIcon;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (!(te instanceof BlockWandStructure.TileEntityWandStructure)) {
         return false;
      } else {
         BlockWandStructure.TileEntityWandStructure structure = (BlockWandStructure.TileEntityWandStructure)te;
         if (!player.isSneaking()) {
            Block block = ModBlocks.getBlockFromStack(player.getHeldItem());
            if (block != null && !ModBlocks.isStructureBlock(block, true)) {
               Tuple.Pair<Block, Integer> bm = new Tuple.Pair<>(block, player.getHeldItem().getItemDamage());
               if (structure.blacklist.contains(bm)) {
                  structure.blacklist.remove(bm);
               } else {
                  structure.blacklist.add(bm);
               }

               return true;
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
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      list.add(new ItemStack(itemIn, 1, 0));
      list.add(new ItemStack(itemIn, 1, 1));
   }

   @Override
   public int getSubCount() {
      return 2;
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      int meta = stack.getItemDamage();
      return meta == 1 ? this.getUnlocalizedName() + ".load" : this.getUnlocalizedName() + ".save";
   }

   public int damageDropped(int meta) {
      return meta;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      BlockWandStructure.TileEntityWandStructure structure = (BlockWandStructure.TileEntityWandStructure)world.getTileEntity(x, y, z);
      return meta == 1 ? new BlockWandStructure.GuiStructureLoad(structure) : new BlockWandStructure.GuiStructureSave(structure);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      if (world.getBlockMetadata(x, y, z) == 0) {
         TileEntity te = world.getTileEntity(x, y, z);
         if (te instanceof BlockWandStructure.TileEntityWandStructure) {
            BlockWandStructure.TileEntityWandStructure structure = (BlockWandStructure.TileEntityWandStructure)te;
            List<String> text = new ArrayList<>();
            text.add(EnumChatFormatting.GRAY + "Name: " + EnumChatFormatting.RESET + structure.name);
            text.add(EnumChatFormatting.GRAY + "Blacklist:");

            for (Tuple.Pair<Block, Integer> bm : structure.blacklist) {
               text.add(EnumChatFormatting.RED + "- " + bm.getKey().getUnlocalizedName() + " : " + bm.getValue());
            }

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".save.name"), 16776960, 4210688, text);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public static class GuiStructureLoad extends GuiScreen {
      private final BlockWandStructure.TileEntityWandStructure tile;
      private GuiTextField textName;
      private GuiFileList fileList;
      private GuiButton performAction;
      private boolean loadOnClose = false;
      private static File structureDirectory = new File(Minecraft.getMinecraft().mcDataDir, "structures");
      private static String nameFilter = "";
      private static final FileFilter structureFilter = new FileFilter() {
         @Override
         public boolean accept(File file) {
            return file.isFile() && file.getName().endsWith(".nbt")
               ? BlockWandStructure.GuiStructureLoad.nameFilter.isEmpty() || file.getName().contains(BlockWandStructure.GuiStructureLoad.nameFilter)
               : false;
         }
      };

      public GuiStructureLoad(BlockWandStructure.TileEntityWandStructure tile) {
         this.tile = tile;
      }

      public void initGui() {
         Keyboard.enableRepeatEvents(true);
         this.textName = new GuiTextField(this.fontRendererObj, this.width / 2 - 150, 50, 300, 20);
         this.textName.setText(this.tile.name);
         nameFilter = this.tile.name;
         structureDirectory.mkdir();
         this.fileList = new GuiFileList(
            this.mc, structureDirectory.listFiles(structureFilter), this::selectFile, nameFilter, this.width, this.height, 70, this.height - 90, 16
         );
         this.performAction = new GuiButton(0, this.width / 2 - 150, this.height - 70, 300, 20, "LOAD");
      }

      public void selectFile(File file) {
         String fileName = file.getName();
         this.textName.setText(fileName.substring(0, fileName.length() - 4));
      }

      public void drawScreen(int mouseX, int mouseY, float partialTicks) {
         this.fileList.drawScreen(mouseX, mouseY, partialTicks);
         this.textName.drawTextBox();
         this.performAction.drawButton(this.mc, mouseX, mouseY);
         super.drawScreen(mouseX, mouseY, partialTicks);
      }

      public void onGuiClosed() {
         Keyboard.enableRepeatEvents(false);
         NBTTagCompound data = new NBTTagCompound();
         data.setString("name", this.textName.getText());
         if (this.loadOnClose) {
            data.setBoolean("load", true);
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.tile.xCoord, this.tile.yCoord, this.tile.zCoord));
      }

      protected void keyTyped(char typedChar, int keyCode) {
         super.keyTyped(typedChar, keyCode);
         this.textName.textboxKeyTyped(typedChar, keyCode);
         if (!nameFilter.equals(this.textName.getText())) {
            nameFilter = this.textName.getText();
            this.fileList = new GuiFileList(
               this.mc, structureDirectory.listFiles(structureFilter), this::selectFile, nameFilter, this.width, this.height, 70, this.height - 90, 16
            );
         }
      }

      protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
         super.mouseClicked(mouseX, mouseY, mouseButton);
         this.textName.mouseClicked(mouseX, mouseY, mouseButton);
         this.fileList.func_148179_a(mouseX, mouseY, mouseButton);
         this.fileList.select(this.textName.getText());
         if (this.performAction.mousePressed(this.mc, mouseX, mouseY)) {
            this.loadOnClose = true;
            this.mc.displayGuiScreen(null);
            this.mc.setIngameFocus();
         }
      }

      protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
         super.mouseMovedOrUp(mouseX, mouseY, state);
         this.fileList.func_148181_b(mouseX, mouseY, state);
      }

      public boolean doesGuiPauseGame() {
         return false;
      }
   }

   @SideOnly(Side.CLIENT)
   public static class GuiStructureSave extends GuiScreen {
      private final BlockWandStructure.TileEntityWandStructure tile;
      private GuiTextField textName;
      private GuiTextField textSizeX;
      private GuiTextField textSizeY;
      private GuiTextField textSizeZ;
      private GuiButton performAction;
      private boolean saveOnClose = false;

      public GuiStructureSave(BlockWandStructure.TileEntityWandStructure tile) {
         this.tile = tile;
      }

      public void initGui() {
         Keyboard.enableRepeatEvents(true);
         this.textName = new GuiTextField(this.fontRendererObj, this.width / 2 - 150, 50, 300, 20);
         this.textName.setText(this.tile.name);
         this.textSizeX = new GuiTextField(this.fontRendererObj, this.width / 2 - 150, 100, 50, 20);
         this.textSizeX.setText("" + this.tile.sizeX);
         this.textSizeY = new GuiTextField(this.fontRendererObj, this.width / 2 - 100, 100, 50, 20);
         this.textSizeY.setText("" + this.tile.sizeY);
         this.textSizeZ = new GuiTextField(this.fontRendererObj, this.width / 2 - 50, 100, 50, 20);
         this.textSizeZ.setText("" + this.tile.sizeZ);
         this.performAction = new GuiButton(0, this.width / 2 - 150, 150, 300, 20, "SAVE");
      }

      public void drawScreen(int mouseX, int mouseY, float partialTicks) {
         this.drawDefaultBackground();
         this.textName.drawTextBox();
         this.textSizeX.drawTextBox();
         this.textSizeY.drawTextBox();
         this.textSizeZ.drawTextBox();
         this.performAction.drawButton(this.mc, mouseX, mouseY);
         super.drawScreen(mouseX, mouseY, partialTicks);
      }

      public void onGuiClosed() {
         Keyboard.enableRepeatEvents(false);
         NBTTagCompound data = new NBTTagCompound();
         data.setString("name", this.textName.getText());

         try {
            data.setInteger("sizeX", Integer.parseInt(this.textSizeX.getText()));
         } catch (Exception var5) {
         }

         try {
            data.setInteger("sizeY", Integer.parseInt(this.textSizeY.getText()));
         } catch (Exception var4) {
         }

         try {
            data.setInteger("sizeZ", Integer.parseInt(this.textSizeZ.getText()));
         } catch (Exception var3) {
         }

         if (this.saveOnClose) {
            data.setBoolean("save", true);
         }

         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.tile.xCoord, this.tile.yCoord, this.tile.zCoord));
      }

      protected void keyTyped(char typedChar, int keyCode) {
         super.keyTyped(typedChar, keyCode);
         this.textName.textboxKeyTyped(typedChar, keyCode);
         this.textSizeX.textboxKeyTyped(typedChar, keyCode);
         this.textSizeY.textboxKeyTyped(typedChar, keyCode);
         this.textSizeZ.textboxKeyTyped(typedChar, keyCode);
      }

      protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
         super.mouseClicked(mouseX, mouseY, mouseButton);
         this.textName.mouseClicked(mouseX, mouseY, mouseButton);
         this.textSizeX.mouseClicked(mouseX, mouseY, mouseButton);
         this.textSizeY.mouseClicked(mouseX, mouseY, mouseButton);
         this.textSizeZ.mouseClicked(mouseX, mouseY, mouseButton);
         if (this.performAction.mousePressed(this.mc, mouseX, mouseY)) {
            this.saveOnClose = true;
            this.mc.displayGuiScreen(null);
            this.mc.setIngameFocus();
         }
      }

      public boolean doesGuiPauseGame() {
         return false;
      }
   }

   public static class TileEntityWandStructure extends TileEntityLoadedBase implements IControlReceiver {
      public static final int MAX_SAVE_VOLUME = 8388608;
      public String name = "";
      public int sizeX = 1;
      public int sizeY = 1;
      public int sizeZ = 1;
      public Set<Tuple.Pair<Block, Integer>> blacklist = new HashSet<>();

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            this.networkPackNT(256);
         }
      }

      private static File structuresFile(String name) {
         File directory = new File(Minecraft.getMinecraft().mcDataDir, "structures");
         directory.mkdir();

         try {
            File file = new File(directory, name + ".nbt").getCanonicalFile();
            return file.getParentFile().equals(directory.getCanonicalFile()) ? file : null;
         } catch (IOException var3) {
            return null;
         }
      }

      public void saveStructure(EntityPlayer player) {
         if (this.name.isEmpty()) {
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Could not save: invalid name"));
         } else if (this.sizeX > 0 && this.sizeY > 0 && this.sizeZ > 0) {
            if ((long)this.sizeX * this.sizeY > 8388608 / this.sizeZ) {
               player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Could not save: selection exceeds " + 8388608 + " blocks"));
            } else if (structuresFile(this.name) == null) {
               player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Could not save: invalid name"));
            } else {
               Tuple.Pair<Block, Integer> air = new Tuple.Pair<>(Blocks.air, 0);
               this.blacklist.add(air);
               File file = NBTStructure.quickSaveArea(
                  this.name + ".nbt",
                  this.worldObj,
                  this.xCoord,
                  this.yCoord + 1,
                  this.zCoord,
                  this.xCoord + this.sizeX - 1,
                  this.yCoord + this.sizeY,
                  this.zCoord + this.sizeZ - 1,
                  this.blacklist
               );
               this.blacklist.remove(air);
               if (file == null) {
                  player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Failed to save structure"));
               } else {
                  ChatComponentText fileText = new ChatComponentText(file.getName());
                  fileText.getChatStyle().setChatClickEvent(new ClickEvent(Action.OPEN_FILE, file.getParentFile().getAbsolutePath()));
                  fileText.getChatStyle().setUnderlined(true);
                  player.addChatMessage(new ChatComponentText("Saved structure as ").appendSibling(fileText));
               }
            }
         } else {
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Could not save: invalid dimensions"));
         }
      }

      public void loadStructure(EntityPlayer player) {
         if (this.name.isEmpty()) {
            player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Could not load: no filename specified"));
         } else {
            File structureFile = structuresFile(this.name);
            if (structureFile == null) {
               player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Could not load: invalid name"));
            } else {
               boolean debug = !this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord);
               boolean previousDebug = ServerConfig.STRUCTURE_DEBUG.get();
               ServerConfig.STRUCTURE_DEBUG.set(debug);

               try {
                  NBTStructure structure = new NBTStructure(structureFile);
                  this.sizeX = structure.getSizeX();
                  this.sizeY = structure.getSizeY();
                  this.sizeZ = structure.getSizeZ();
                  structure.build(this.worldObj, this.xCoord, this.yCoord + 1, this.zCoord, 0, false, true);
                  this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, 0, 3);
                  player.addChatMessage(new ChatComponentText("Structure loaded"));
               } catch (FileNotFoundException var9) {
                  player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Could not load: file not found"));
               } finally {
                  ServerConfig.STRUCTURE_DEBUG.set(previousDebug);
               }
            }
         }
      }

      @Override
      public void serialize(ByteBuf buf) {
         BufferUtil.writeString(buf, this.name);
         buf.writeInt(this.sizeX);
         buf.writeInt(this.sizeY);
         buf.writeInt(this.sizeZ);
         buf.writeInt(this.blacklist.size());

         for (Tuple.Pair<Block, Integer> bm : this.blacklist) {
            buf.writeInt(Block.getIdFromBlock(bm.getKey()));
            buf.writeInt(bm.getValue());
         }
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.name = BufferUtil.readString(buf);
         this.sizeX = buf.readInt();
         this.sizeY = buf.readInt();
         this.sizeZ = buf.readInt();
         int count = buf.readInt();
         this.blacklist = new HashSet<>();

         for (int i = 0; i < count; i++) {
            Block block = Block.getBlockById(buf.readInt());
            int meta = buf.readInt();
            this.blacklist.add(new Tuple.Pair<>(block, meta));
         }
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.name = nbt.getString("name");
         this.sizeX = nbt.getInteger("sizeX");
         this.sizeY = nbt.getInteger("sizeY");
         this.sizeZ = nbt.getInteger("sizeZ");
         int[] blocks = nbt.getIntArray("blocks");
         int[] metas = nbt.getIntArray("metas");
         this.blacklist = new HashSet<>();

         for (int i = 0; i < blocks.length; i++) {
            this.blacklist.add(new Tuple.Pair<>(Block.getBlockById(blocks[i]), metas[i]));
         }
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setString("name", this.name);
         nbt.setInteger("sizeX", this.sizeX);
         nbt.setInteger("sizeY", this.sizeY);
         nbt.setInteger("sizeZ", this.sizeZ);
         nbt.setIntArray("blocks", this.blacklist.stream().mapToInt(b -> Block.getIdFromBlock(b.getKey())).toArray());
         nbt.setIntArray("metas", this.blacklist.stream().mapToInt(b -> b.getValue()).toArray());
      }

      @Override
      public boolean hasPermission(EntityPlayer player) {
         return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
      }

      @Override
      public void receiveControl(EntityPlayer player, NBTTagCompound nbt) {
         this.name = nbt.getString("name");
         if (nbt.hasKey("sizeX")) {
            this.sizeX = nbt.getInteger("sizeX");
         }

         if (nbt.hasKey("sizeY")) {
            this.sizeY = nbt.getInteger("sizeY");
         }

         if (nbt.hasKey("sizeZ")) {
            this.sizeZ = nbt.getInteger("sizeZ");
         }

         this.markDirty();
         if (nbt.getBoolean("save")) {
            this.saveStructure(player);
         }

         if (nbt.getBoolean("load")) {
            this.loadStructure(player);
         }
      }

      @SideOnly(Side.CLIENT)
      public AxisAlignedBB getRenderBoundingBox() {
         return INFINITE_EXTENT_AABB;
      }

      @SideOnly(Side.CLIENT)
      public double getMaxRenderDistanceSquared() {
         return 65536.0;
      }
   }
}
