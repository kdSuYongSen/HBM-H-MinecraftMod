package com.hbm.blocks.machine.pile;

import api.hbm.block.IInsertable;
import api.hbm.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockFlammable;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@Deprecated
public abstract class BlockGraphiteDrilledBase extends BlockFlammable implements IToolable, IInsertable {
   @SideOnly(Side.CLIENT)
   protected IIcon sideIcon;
   @SideOnly(Side.CLIENT)
   protected IIcon blockIconAluminum;

   public BlockGraphiteDrilledBase() {
      super(
         ModBlocks.block_graphite.getMaterial(),
         ((BlockFlammable)ModBlocks.block_graphite).encouragement,
         ((BlockFlammable)ModBlocks.block_graphite).flammability
      );
      this.setCreativeTab(null);
      this.setStepSound(Block.soundTypeMetal);
      this.setHardness(5.0F);
      this.setResistance(10.0F);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.sideIcon = iconRegister.registerIcon("hbm:block_graphite");
      this.blockIconAluminum = iconRegister.registerIcon("hbm:block_graphite_drilled_aluminum");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      int cfg = metadata & 3;
      int meta = metadata & 4;
      if (side != cfg * 2 && side != cfg * 2 + 1) {
         return this.sideIcon;
      } else {
         return meta == 4 ? this.blockIconAluminum : this.blockIcon;
      }
   }

   protected static void ejectItem(World world, int x, int y, int z, ForgeDirection dir, ItemStack stack) {
      EntityItem dust = new EntityItem(world, x + 0.5 + dir.offsetX * 0.75, y + 0.5 + dir.offsetY * 0.75, z + 0.5 + dir.offsetZ * 0.75, stack);
      dust.motionX = dir.offsetX * 0.25;
      dust.motionY = dir.offsetY * 0.25;
      dust.motionZ = dir.offsetZ * 0.25;
      world.spawnEntityInWorld(dust);
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      return null;
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.SCREWDRIVER) {
         return false;
      } else {
         if (!world.isRemote) {
            int meta = world.getBlockMetadata(x, y, z);
            int cfg = meta & 3;
            if (side == cfg * 2 || side == cfg * 2 + 1) {
               world.setBlock(x, y, z, ModBlocks.block_graphite_drilled, meta & 7, 3);
               ejectItem(world, x, y, z, ForgeDirection.getOrientation(side), new ItemStack(this.getInsertedItem(meta)));
            }
         }

         return true;
      }
   }

   protected Item getInsertedItem(int meta) {
      return this.getInsertedItem();
   }

   protected Item getInsertedItem() {
      return null;
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
      ArrayList<ItemStack> drops = new ArrayList<>();
      drops.add(new ItemStack(ModItems.ingot_graphite, 8));
      if ((meta & 4) == 4) {
         drops.add(new ItemStack(ModItems.shell, 1, Mats.MAT_ALUMINIUM.id));
      }

      if (this.getInsertedItem() != null) {
         drops.add(new ItemStack(this.getInsertedItem(meta), 1));
      }

      return drops;
   }

   protected RecipesCommon.MetaBlock checkInteractions(ItemStack stack) {
      Item item = stack.getItem();
      if (item == ModItems.pile_rod_uranium) {
         return new RecipesCommon.MetaBlock(ModBlocks.block_graphite_fuel);
      } else if (item == ModItems.pile_rod_pu239) {
         return new RecipesCommon.MetaBlock(ModBlocks.block_graphite_fuel, 8);
      } else if (item == ModItems.pile_rod_plutonium) {
         return new RecipesCommon.MetaBlock(ModBlocks.block_graphite_plutonium);
      } else if (item == ModItems.pile_rod_source) {
         return new RecipesCommon.MetaBlock(ModBlocks.block_graphite_source);
      } else if (item == ModItems.pile_rod_boron) {
         return new RecipesCommon.MetaBlock(ModBlocks.block_graphite_rod);
      } else if (item == ModItems.pile_rod_lithium) {
         return new RecipesCommon.MetaBlock(ModBlocks.block_graphite_lithium);
      } else if (item == ModItems.cell_tritium) {
         return new RecipesCommon.MetaBlock(ModBlocks.block_graphite_tritium);
      } else {
         return item == ModItems.pile_rod_detector ? new RecipesCommon.MetaBlock(ModBlocks.block_graphite_detector) : null;
      }
   }

   @Override
   public boolean insertItem(World world, int x, int y, int z, ForgeDirection dir, ItemStack stack) {
      if (stack == null) {
         return false;
      } else {
         RecipesCommon.MetaBlock baseBlock = this.checkInteractions(stack);
         if (baseBlock == null) {
            return false;
         } else {
            int side = dir.ordinal();
            int pureMeta = world.getBlockMetadata(x, y, z) & 3;
            if (side != pureMeta * 2 && side != pureMeta * 2 + 1) {
               return false;
            } else {
               for (int i = 0; i <= 3; i++) {
                  int ix = x + dir.offsetX * i;
                  int iy = y + dir.offsetY * i;
                  int iz = z + dir.offsetZ * i;
                  Block b = world.getBlock(ix, iy, iz);
                  if (!(b instanceof BlockGraphiteDrilledBase)) {
                     if (b.isNormalCube()) {
                        return false;
                     }
                     break;
                  }

                  int baseMeta = world.getBlockMetadata(ix, iy, iz);
                  if ((baseMeta & 3) != pureMeta) {
                     return false;
                  }

                  if (((BlockGraphiteDrilledBase)b).getInsertedItem(baseMeta) == null) {
                     break;
                  }

                  if (i >= 3) {
                     return false;
                  }
               }

               int oldMeta = pureMeta | baseBlock.meta;
               Block oldBlock = baseBlock.block;
               NBTTagCompound oldTag = new NBTTagCompound();
               oldTag.setInteger("x", x);
               oldTag.setInteger("y", y);
               oldTag.setInteger("z", z);

               for (int i = 0; i <= 3; i++) {
                  int ixx = x + dir.offsetX * i;
                  int iyx = y + dir.offsetY * i;
                  int izx = z + dir.offsetZ * i;
                  Block newBlock = world.getBlock(ixx, iyx, izx);
                  if (!(newBlock instanceof BlockGraphiteDrilledBase)) {
                     Item eject = ((BlockGraphiteDrilledBase)oldBlock).getInsertedItem(oldMeta);
                     ejectItem(world, ixx - dir.offsetX, iyx - dir.offsetY, izx - dir.offsetZ, dir, new ItemStack(eject));
                     world.playSoundEffect(ixx + 0.5, iyx + 0.5, izx + 0.5, "hbm:item.upgradePlug", 1.25F, 1.0F);
                     break;
                  }

                  int newMeta = world.getBlockMetadata(ixx, iyx, izx);
                  NBTTagCompound newTag = new NBTTagCompound();
                  if (newBlock instanceof BlockGraphiteDrilledTE) {
                     TileEntity te = world.getTileEntity(ixx, iyx, izx);
                     te.writeToNBT(newTag);
                     newTag.setInteger("x", te.xCoord + dir.offsetX);
                     newTag.setInteger("y", te.yCoord + dir.offsetY);
                     newTag.setInteger("z", te.zCoord + dir.offsetZ);
                  }

                  world.setBlock(ixx, iyx, izx, oldBlock, oldMeta & -5 | newMeta & 4, 0);
                  if (oldBlock instanceof BlockGraphiteDrilledTE && !oldTag.hasNoTags()) {
                     TileEntity te = world.getTileEntity(ixx, iyx, izx);
                     te.readFromNBT(oldTag);
                  }

                  world.markAndNotifyBlock(ixx, iyx, izx, world.getChunkFromBlockCoords(ixx, izx), newBlock, oldBlock, 3);
                  oldMeta = newMeta;
                  oldBlock = newBlock;
                  oldTag = newTag;
                  if (newBlock instanceof BlockGraphiteDrilled) {
                     break;
                  }
               }

               return true;
            }
         }
      }
   }
}
