package com.hbm.items.tool;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockWandStructure;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Tuple;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemWandS extends Item {
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      list.add("Creative-only item");
      list.add("\"Replication breeds decadence\"");
      list.add("(Saves an area defined by two right-clicks,");
      list.add("adds a block to the blacklist by crouch right-clicking!)");
      if (stack.stackTagCompound != null) {
         int px = stack.stackTagCompound.getInteger("x");
         int py = stack.stackTagCompound.getInteger("y");
         int pz = stack.stackTagCompound.getInteger("z");
         if (px == 0 && py == 0 && pz == 0) {
            list.add(EnumChatFormatting.AQUA + "No start position set");
         } else {
            list.add(EnumChatFormatting.AQUA + "From: " + px + ", " + py + ", " + pz);
         }

         Set<Tuple.Pair<Block, Integer>> blocks = this.getBlocks(stack);
         if (blocks.size() > 0) {
            list.add("Blacklist:");

            for (Tuple.Pair<Block, Integer> block : blocks) {
               list.add(EnumChatFormatting.RED + "- " + block.key.getUnlocalizedName());
            }
         }
      }
   }

   public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float fx, float fy, float fz) {
      if (stack.stackTagCompound == null) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      if (player.isSneaking()) {
         Tuple.Pair<Block, Integer> target = new Tuple.Pair<>(world.getBlock(x, y, z), world.getBlockMetadata(x, y, z));
         Set<Tuple.Pair<Block, Integer>> blocks = this.getBlocks(stack);
         if (blocks.contains(target)) {
            blocks.remove(target);
            if (world.isRemote) {
               player.addChatMessage(new ChatComponentText("Removed from blacklist " + target.key.getUnlocalizedName()));
            }
         } else {
            blocks.add(target);
            if (world.isRemote) {
               player.addChatMessage(new ChatComponentText("Added to blacklist " + target.key.getUnlocalizedName()));
            }
         }

         this.setBlocks(stack, blocks);
      } else {
         int px = stack.stackTagCompound.getInteger("x");
         int py = stack.stackTagCompound.getInteger("y");
         int pz = stack.stackTagCompound.getInteger("z");
         if (px == 0 && py == 0 && pz == 0) {
            this.setPosition(stack, x, y, z);
            if (world.isRemote) {
               player.addChatMessage(new ChatComponentText("First position set!"));
            }
         } else {
            this.setPosition(stack, 0, 0, 0);
            int minX = Math.min(x, px);
            int minY = Math.min(y, py) - 1;
            int minZ = Math.min(z, pz);
            int sizeX = Math.abs(x - px) + 1;
            int sizeY = Math.abs(y - py) + 1;
            int sizeZ = Math.abs(z - pz) + 1;
            world.setBlock(minX, minY, minZ, ModBlocks.wand_structure);
            TileEntity te = world.getTileEntity(minX, minY, minZ);
            if (!(te instanceof BlockWandStructure.TileEntityWandStructure)) {
               if (world.isRemote) {
                  player.addChatMessage(new ChatComponentText("Could not add a structure block!"));
               }

               return true;
            }

            BlockWandStructure.TileEntityWandStructure structure = (BlockWandStructure.TileEntityWandStructure)te;
            structure.sizeX = sizeX;
            structure.sizeY = sizeY;
            structure.sizeZ = sizeZ;
            structure.blacklist = this.getBlocks(stack);
            if (world.isRemote) {
               player.addChatMessage(new ChatComponentText("Structure block configured and added at: " + minX + ", " + minY + ", " + minZ));
            }
         }
      }

      return true;
   }

   private void setPosition(ItemStack stack, int x, int y, int z) {
      stack.stackTagCompound.setInteger("x", x);
      stack.stackTagCompound.setInteger("y", y);
      stack.stackTagCompound.setInteger("z", z);
   }

   private Set<Tuple.Pair<Block, Integer>> getBlocks(ItemStack stack) {
      if (stack.stackTagCompound == null) {
         return new HashSet<>();
      } else {
         int[] blockIds = stack.stackTagCompound.getIntArray("blocks");
         int[] metas = stack.stackTagCompound.getIntArray("metas");
         Set<Tuple.Pair<Block, Integer>> blocks = new HashSet<>(blockIds.length);

         for (int i = 0; i < blockIds.length; i++) {
            blocks.add(new Tuple.Pair<>(Block.getBlockById(blockIds[i]), metas[i]));
         }

         return blocks;
      }
   }

   private void setBlocks(ItemStack stack, Set<Tuple.Pair<Block, Integer>> blocks) {
      if (stack.stackTagCompound == null) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setIntArray("blocks", BobMathUtil.collectionToIntArray(blocks, i -> Block.getIdFromBlock((Block)((Tuple.Pair)i).getKey())));
      stack.stackTagCompound.setIntArray("metas", BobMathUtil.collectionToIntArray(blocks, i -> (Integer)((Tuple.Pair)i).getValue()));
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (stack.stackTagCompound == null) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      if (player.isSneaking()) {
         stack.stackTagCompound.setIntArray("blocks", new int[0]);
         stack.stackTagCompound.setIntArray("metas", new int[0]);
         if (world.isRemote) {
            player.addChatMessage(new ChatComponentText("Cleared blacklist"));
         }
      }

      return stack;
   }
}
