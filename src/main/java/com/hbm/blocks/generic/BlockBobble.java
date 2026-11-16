package com.hbm.blocks.generic;

import com.hbm.inventory.gui.GUIScreenBobble;
import com.hbm.items.special.ItemPlasticScrap;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.world.gen.nbt.INBTBlockTransformable;
import com.hbm.world.gen.nbt.INBTTileEntityTransformable;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockBobble extends BlockContainer implements IGUIProvider, INBTBlockTransformable {
   public BlockBobble() {
      super(Material.iron);
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }

   public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
      BlockBobble.TileEntityBobble entity = (BlockBobble.TileEntityBobble)world.getTileEntity(x, y, z);
      return entity != null ? new ItemStack(this, 1, entity.type.ordinal()) : super.getPickBlock(target, world, x, y, z, player);
   }

   public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         this.harvesters.set(player);
         if (!world.isRemote) {
            BlockBobble.TileEntityBobble entity = (BlockBobble.TileEntityBobble)world.getTileEntity(x, y, z);
            if (entity != null) {
               EntityItem item = new EntityItem(world, x + 0.5, y, z + 0.5, new ItemStack(this, 1, entity.type.ordinal()));
               item.motionX = 0.0;
               item.motionY = 0.0;
               item.motionZ = 0.0;
               world.spawnEntityInWorld(item);
            }
         }

         this.harvesters.set(null);
      }
   }

   public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
      player.addStat(StatList.mineBlockStatArray[getIdFromBlock(this)], 1);
      player.addExhaustion(0.025F);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, x, y, z);
         return true;
      } else {
         return true;
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 1; i < BlockBobble.BobbleType.values().length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int meta = MathHelper.floor_double((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
      world.setBlockMetadataWithNotify(x, y, z, meta, 2);
      BlockBobble.TileEntityBobble bobble = (BlockBobble.TileEntityBobble)world.getTileEntity(x, y, z);
      bobble.type = BlockBobble.BobbleType.values()[Math.abs(stack.getItemDamage()) % BlockBobble.BobbleType.values().length];
      bobble.markDirty();
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      float f = 0.0625F;
      this.setBlockBounds(5.5F * f, 0.0F, 5.5F * f, 1.0F - 5.5F * f, 0.625F, 1.0F - 5.5F * f);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   @Override
   public int transformMeta(int meta, int coordBaseMode) {
      return (meta + coordBaseMode * 4) % 16;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockBobble.TileEntityBobble();
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenBobble((BlockBobble.TileEntityBobble)world.getTileEntity(x, y, z));
   }

   public static enum BobbleType {
      NONE("null", "null", null, null, false, ItemPlasticScrap.ScrapType.BOARD_BLANK),
      STRENGTH("Strength", "Strength", null, "It's essential to give your arguments impact.", false, ItemPlasticScrap.ScrapType.BRIDGE_BIOS),
      PERCEPTION("Perception", "Perception", null, "Only through observation will you perceive weakness.", false, ItemPlasticScrap.ScrapType.BRIDGE_NORTH),
      ENDURANCE("Endurance", "Endurance", null, "Always be ready to take one for the team.", false, ItemPlasticScrap.ScrapType.BRIDGE_SOUTH),
      CHARISMA("Charisma", "Charisma", null, "Nothing says pizzaz like a winning smile.", false, ItemPlasticScrap.ScrapType.BRIDGE_IO),
      INTELLIGENCE(
         "Intelligence",
         "Intelligence",
         null,
         "It takes the smartest individuals to realize$there's always more to learn.",
         false,
         ItemPlasticScrap.ScrapType.BRIDGE_BUS
      ),
      AGILITY("Agility", "Agility", null, "Never be afraid to dodge the sensitive issues.", false, ItemPlasticScrap.ScrapType.BRIDGE_CHIPSET),
      LUCK("Luck", "Luck", null, "There's only one way to give 110%.", false, ItemPlasticScrap.ScrapType.BRIDGE_CMOS),
      BOB(
         "Robert \"The Bobcat\" Katzinsky",
         "HbMinecraft",
         "Hbm's Nuclear Tech Mod",
         "I know where you live, " + System.getProperty("user.name"),
         false,
         ItemPlasticScrap.ScrapType.CPU_SOCKET
      ),
      FRIZZLE("Frooz", "Frooz", "Weapon models", "BLOOD IS FUEL", true, ItemPlasticScrap.ScrapType.CPU_CLOCK),
      PU238("Pu-238", "Pu-238", "Improved Tom impact mechanics", null, false, ItemPlasticScrap.ScrapType.CPU_REGISTER),
      VT("VT-6/24", "VT-6/24", "Balefire warhead model and general texturework", "You cannot unfuck a horse.", true, ItemPlasticScrap.ScrapType.CPU_EXT),
      DOC(
         "The Doctor",
         "Doctor17PH",
         "Russian localization, lunar miner",
         "Perhaps the moon rocks were too expensive",
         true,
         ItemPlasticScrap.ScrapType.CPU_CACHE
      ),
      BLUEHAT("The Blue Hat", "The Blue Hat", "Textures", "payday 2's deagle freeaim champ of the year 2022", true, ItemPlasticScrap.ScrapType.MEM_16K_A),
      PHEO(
         "Pheo",
         "Pheonix",
         "Deuterium machines, tantalium textures, Reliant Rocket",
         "RUN TO THE BEDROOM, ON THE SUITCASE ON THE LEFT,$YOU'LL FIND MY FAVORITE AXE",
         true,
         ItemPlasticScrap.ScrapType.MEM_16K_B
      ),
      ADAM29(
         "Adam29",
         "Adam29",
         "Ethanol, liquid petroleum gas",
         "You know, nukes are really quite beatiful.$It's like watching a star be born for a split second.",
         true,
         ItemPlasticScrap.ScrapType.MEM_16K_C
      ),
      UFFR("UFFR", "UFFR", "All sorts of things from his PR", "fried shrimp", false, ItemPlasticScrap.ScrapType.MEM_SOCKET),
      VAER("vaer", "vaer", "ZIRNOX", "taken de family out to the weekend cigarette festival", true, ItemPlasticScrap.ScrapType.MEM_16K_D),
      NOS(
         "Dr Nostalgia",
         "Dr Nostalgia",
         "SSG and Vortex models",
         "Take a picture, I'ma pose, paparazzi$I've been drinking, moving like a zombie",
         true,
         ItemPlasticScrap.ScrapType.BOARD_TRANSISTOR
      ),
      DRILLGON("Drillgon200", "Drillgon200", "1.12 Port", null, false, ItemPlasticScrap.ScrapType.CPU_LOGIC),
      CIRNO("Cirno", "Cirno", "the only multi layered skin i had", "No brain. Head empty.", true, ItemPlasticScrap.ScrapType.BOARD_BLANK),
      MICROWAVE(
         "Microwave",
         "Microwave",
         "OC Compatibility and massive RBMK/packet optimizations",
         "they call me the food heater$john optimization",
         true,
         ItemPlasticScrap.ScrapType.BOARD_CONVERTER
      ),
      PEEP(
         "Peep",
         "LePeeperSauvage",
         "Coilgun, Leadburster and Congo Lake models, BDCL QC",
         "Fluffy ears can't hide in ash, nor snow.",
         true,
         ItemPlasticScrap.ScrapType.CARD_BOARD
      ),
      MELLOW(
         "MELLOWARPEGGIATION",
         "Mellow",
         "NBT Structures, industrial lighting, animation tools",
         "Make something cool now, ask for permission later.",
         true,
         ItemPlasticScrap.ScrapType.CARD_PROCESSOR
      ),
      ABEL("Abel1502", "Abel1502", "Abilities GUI, optimizations and many QoL improvements", "NANTO SUBARASHII", true, ItemPlasticScrap.ScrapType.CPU_REGISTER);

      public String name;
      public String label;
      public String contribution;
      public String inscription;
      public boolean skinLayers;
      public ItemPlasticScrap.ScrapType scrap;

      private BobbleType(String name, String label, String contribution, String inscription, boolean layers, ItemPlasticScrap.ScrapType scrap) {
         this.name = name;
         this.label = label;
         this.contribution = contribution;
         this.inscription = inscription;
         this.skinLayers = layers;
         this.scrap = scrap;
      }
   }

   public static class TileEntityBobble extends TileEntity implements INBTTileEntityTransformable {
      public BlockBobble.BobbleType type = BlockBobble.BobbleType.NONE;

      public boolean canUpdate() {
         return false;
      }

      public Packet getDescriptionPacket() {
         NBTTagCompound nbt = new NBTTagCompound();
         this.writeToNBT(nbt);
         return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
      }

      public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
         this.readFromNBT(pkt.func_148857_g());
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.type = BlockBobble.BobbleType.values()[Math.abs(nbt.getByte("type")) % BlockBobble.BobbleType.values().length];
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setByte("type", (byte)this.type.ordinal());
      }

      @Override
      public void transformTE(World world, int coordBaseMode) {
         this.type = BlockBobble.BobbleType.values()[world.rand.nextInt(BlockBobble.BobbleType.values().length - 1) + 1];
      }
   }
}
