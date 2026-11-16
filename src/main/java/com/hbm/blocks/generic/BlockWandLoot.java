package com.hbm.blocks.generic;

import api.hbm.block.IToolable;
import com.hbm.blocks.IBlockSideRotation;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.ServerConfig;
import com.hbm.interfaces.IBomb;
import com.hbm.interfaces.ICopiable;
import com.hbm.itempool.ItemPool;
import com.hbm.items.tool.ItemLock;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.machine.TileEntityLockableBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.LootGenerator;
import com.hbm.util.i18n.I18nUtil;
import com.hbm.world.gen.nbt.INBTTileEntityTransformable;
import com.mojang.authlib.GameProfile;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

public class BlockWandLoot extends BlockContainer implements ILookOverlay, IToolable, ITooltipProvider, IBlockSideRotation, IBomb {
   @SideOnly(Side.CLIENT)
   protected IIcon iconTop;

   public BlockWandLoot() {
      super(Material.iron);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("hbm:wand_loot");
      this.iconTop = iconRegister.registerIcon("hbm:wand_loot_top");
   }

   public IIcon getIcon(int side, int meta) {
      return side <= 1 ? this.iconTop : this.blockIcon;
   }

   @Override
   public int getRotationFromSide(IBlockAccess world, int x, int y, int z, int side) {
      if (side == 0) {
         return IBlockSideRotation.topToBottom(world.getBlockMetadata(x, y, z));
      } else {
         return side == 1 ? world.getBlockMetadata(x, y, z) : 0;
      }
   }

   public int getRenderType() {
      return IBlockSideRotation.getRenderType();
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      if (i == 0) {
         world.setBlockMetadataWithNotify(x, y, z, 3, 2);
      }

      if (i == 1) {
         world.setBlockMetadataWithNotify(x, y, z, 2, 2);
      }

      if (i == 2) {
         world.setBlockMetadataWithNotify(x, y, z, 0, 2);
      }

      if (i == 3) {
         world.setBlockMetadataWithNotify(x, y, z, 1, 2);
      }

      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof BlockWandLoot.TileEntityWandLoot) {
         ((BlockWandLoot.TileEntityWandLoot)te).placedRotation = player.rotationYaw;
      }
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof BlockWandLoot.TileEntityWandLoot) {
         BlockWandLoot.TileEntityWandLoot loot = (BlockWandLoot.TileEntityWandLoot)te;
         List<String> text = new ArrayList<>();
         text.add("Will replace with: " + loot.replaceBlock.getUnlocalizedName());
         text.add("   meta: " + loot.replaceMeta);
         text.add("Loot pool: " + loot.poolName);
         if (loot.replaceBlock != ModBlocks.deco_loot) {
            text.add("Minimum items: " + loot.minItems);
            text.add("Maximum items: " + loot.maxItems);
         }

         if (loot.lockCode != 0) {
            text.add("Container will be locked");
            text.add("Lockpicking chance:" + loot.lockMod);
         }

         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add("Define loot crates/piles in .nbt structures");
      list.add(EnumChatFormatting.GOLD + "Use screwdriver to increase/decrease minimum loot");
      list.add(EnumChatFormatting.GOLD + "Use hand drill to increase/decrease maximum loot");
      list.add(EnumChatFormatting.GOLD + "Use defuser to cycle loot types");
      list.add(EnumChatFormatting.GOLD + "Use container block to set the block that spawns with loot inside");
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (!(te instanceof BlockWandLoot.TileEntityWandLoot)) {
         return false;
      } else {
         BlockWandLoot.TileEntityWandLoot loot = (BlockWandLoot.TileEntityWandLoot)te;
         if (!player.isSneaking()) {
            Block block = this.getLootableBlock(world, player.getHeldItem());
            if (block != null) {
               loot.replaceBlock = block;
               loot.replaceMeta = player.getHeldItem().getItemDamage();
               List<String> poolNames = loot.getPoolNames(block == ModBlocks.deco_loot);
               if (!poolNames.contains(loot.poolName)) {
                  loot.poolName = poolNames.get(0);
               }

               return true;
            }
         }

         ItemStack held = player.getHeldItem();
         if (held != null && held.getItem() instanceof ItemLock) {
            loot.lockMod = (float)((ItemLock)held.getItem()).lockMod;
            loot.lockCode = ItemLock.getPins(held);
         }

         return false;
      }
   }

   private Block getLootableBlock(World world, ItemStack stack) {
      Block block = ModBlocks.getBlockFromStack(stack);
      if (block == null) {
         return null;
      } else if (block == ModBlocks.deco_loot) {
         return block;
      } else {
         if (block instanceof ITileEntityProvider) {
            TileEntity te = ((ITileEntityProvider)block).createNewTileEntity(world, 12);
            if (te instanceof IInventory) {
               return block;
            }
         }

         return null;
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (!(te instanceof BlockWandLoot.TileEntityWandLoot)) {
         return false;
      } else {
         BlockWandLoot.TileEntityWandLoot loot = (BlockWandLoot.TileEntityWandLoot)te;
         switch (tool) {
            case SCREWDRIVER:
               if (player.isSneaking()) {
                  loot.minItems--;
                  if (loot.minItems < 0) {
                     loot.minItems = 0;
                  }
               } else {
                  loot.minItems++;
                  loot.maxItems = Math.max(loot.minItems, loot.maxItems);
               }

               return true;
            case HAND_DRILL:
               if (player.isSneaking()) {
                  loot.maxItems--;
                  if (loot.maxItems < 0) {
                     loot.maxItems = 0;
                  }

                  loot.minItems = Math.min(loot.minItems, loot.maxItems);
               } else {
                  loot.maxItems++;
               }

               return true;
            case DEFUSER:
               List<String> poolNames = loot.getPoolNames(loot.replaceBlock == ModBlocks.deco_loot);
               int index = poolNames.indexOf(loot.poolName);
               index += player.isSneaking() ? -1 : 1;
               index = MathHelper.clamp_int(index, 0, poolNames.size() - 1);
               loot.poolName = poolNames.get(index);
               return true;
            default:
               return false;
         }
      }
   }

   @Override
   public IBomb.BombReturnCode explode(World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (!(te instanceof BlockWandLoot.TileEntityWandLoot)) {
         return null;
      } else {
         ((BlockWandLoot.TileEntityWandLoot)te).triggerReplace = true;
         return IBomb.BombReturnCode.TRIGGERED;
      }
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockWandLoot.TileEntityWandLoot();
   }

   public static class TileEntityWandLoot extends TileEntityLoadedBase implements INBTTileEntityTransformable, ICopiable {
      private boolean triggerReplace;
      private Block replaceBlock = ModBlocks.deco_loot;
      private int replaceMeta;
      private String poolName = "LOOT_BOOKLET";
      private int minItems;
      private int maxItems = 1;
      private float placedRotation;
      private float lockMod = 0.0F;
      private int lockCode = 0;
      private boolean cheesable = true;
      private static final GameProfile FAKE_PROFILE = new GameProfile(UUID.fromString("839eb18c-50bc-400c-8291-9383f09763e7"), "[NTM]");
      private static FakePlayer fakePlayer;

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            if (this.triggerReplace) {
               this.replace();
            } else {
               this.networkPackNT(15);
            }
         }
      }

      private void replace() {
         if (!(this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord) instanceof BlockWandLoot)) {
            MainRegistry.logger
               .warn(
                  "Somehow the block at: "
                     + this.xCoord
                     + ", "
                     + this.yCoord
                     + ", "
                     + this.zCoord
                     + " isn't a loot block but we're doing a TE update as if it is, cancelling!"
               );
         } else {
            WeightedRandomChestContent[] pool = ItemPool.getPool(this.poolName);
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, this.replaceBlock, this.replaceMeta, 2);
            TileEntity te = this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord);
            if (te == null || te instanceof BlockWandLoot.TileEntityWandLoot) {
               MainRegistry.logger
                  .warn(
                     "TE set incorrectly at: "
                        + this.xCoord
                        + ", "
                        + this.yCoord
                        + ", "
                        + this.zCoord
                        + ". If you're using some sort of world generation mod, report it to the author!"
                  );
               te = this.replaceBlock.createTileEntity(this.worldObj, this.replaceMeta);
               this.worldObj.setTileEntity(this.xCoord, this.yCoord, this.zCoord, te);
            }

            if (te instanceof TileEntityLockableBase && this.lockCode != 0) {
               ((TileEntityLockableBase)te).setPins(this.lockCode);
               ((TileEntityLockableBase)te).setMod(this.lockMod);
               ((TileEntityLockableBase)te).cheesable = this.lockMod != 0.0F;
               ((TileEntityLockableBase)te).lock();
            }

            if (te instanceof IInventory) {
               int count = this.minItems;
               if (this.maxItems - this.minItems > 0) {
                  count += this.worldObj.rand.nextInt(this.maxItems - this.minItems);
               }

               WeightedRandomChestContent.generateChestContents(this.worldObj.rand, pool, (IInventory)te, count);
            } else if (te instanceof BlockLoot.TileEntityLoot) {
               LootGenerator.applyLoot(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.poolName);
            }

            if (this.worldObj instanceof WorldServer) {
               try {
                  if (fakePlayer == null || fakePlayer.worldObj != this.worldObj) {
                     fakePlayer = FakePlayerFactory.get((WorldServer)this.worldObj, FAKE_PROFILE);
                  }

                  fakePlayer.rotationYaw = fakePlayer.rotationYawHead = this.placedRotation;
                  ItemStack fakeStack = new ItemStack(this.replaceBlock, 1, this.replaceMeta);
                  this.replaceBlock.onBlockPlacedBy(this.worldObj, this.xCoord, this.yCoord, this.zCoord, fakePlayer, fakeStack);
               } catch (Exception var4) {
                  MainRegistry.logger.warn("Failed to correctly rotate loot block at: " + this.xCoord + ", " + this.yCoord + ", " + this.zCoord);
                  MainRegistry.logger.catching(var4);
               }
            }
         }
      }

      private List<String> getPoolNames(boolean loot) {
         if (loot) {
            return Arrays.asList(LootGenerator.getLootNames());
         } else {
            List<String> names = new ArrayList<>();
            names.addAll(ItemPool.pools.keySet());
            return names;
         }
      }

      @Override
      public void transformTE(World world, int coordBaseMode) {
         this.triggerReplace = !ServerConfig.STRUCTURE_DEBUG.get();
         this.placedRotation = MathHelper.wrapAngleTo180_float(this.placedRotation + coordBaseMode * 90);
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         Block writeBlock = this.replaceBlock == null ? ModBlocks.deco_loot : this.replaceBlock;
         nbt.setString("block", GameRegistry.findUniqueIdentifierFor(writeBlock).toString());
         nbt.setInteger("meta", this.replaceMeta);
         nbt.setInteger("min", this.minItems);
         nbt.setInteger("max", this.maxItems);
         nbt.setString("pool", this.poolName);
         nbt.setFloat("rot", this.placedRotation);
         nbt.setInteger("lockCode", this.lockCode);
         nbt.setFloat("lockMod", this.lockMod);
         nbt.setBoolean("cheesable", this.cheesable);
         nbt.setBoolean("trigger", this.triggerReplace);
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.replaceBlock = Block.getBlockFromName(nbt.getString("block"));
         this.replaceMeta = nbt.getInteger("meta");
         this.minItems = nbt.getInteger("min");
         this.maxItems = nbt.getInteger("max");
         this.poolName = nbt.getString("pool");
         this.placedRotation = nbt.getFloat("rot");
         if (this.replaceBlock == null) {
            this.replaceBlock = ModBlocks.deco_loot;
         }

         this.lockCode = nbt.getInteger("lockCode");
         this.lockMod = nbt.getFloat("lockMod");
         this.cheesable = nbt.getBoolean("cheesable");
         this.triggerReplace = nbt.getBoolean("trigger");
      }

      @Override
      public void serialize(ByteBuf buf) {
         buf.writeInt(Block.getIdFromBlock(this.replaceBlock));
         buf.writeInt(this.replaceMeta);
         buf.writeInt(this.minItems);
         buf.writeInt(this.maxItems);
         BufferUtil.writeString(buf, this.poolName);
         buf.writeInt(this.lockCode);
         buf.writeFloat(this.lockMod);
         buf.writeBoolean(this.cheesable);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.replaceBlock = Block.getBlockById(buf.readInt());
         this.replaceMeta = buf.readInt();
         this.minItems = buf.readInt();
         this.maxItems = buf.readInt();
         this.poolName = BufferUtil.readString(buf);
         this.lockCode = buf.readInt();
         this.lockMod = buf.readFloat();
         this.cheesable = buf.readBoolean();
      }

      @Override
      public NBTTagCompound getSettings(World world, int x, int y, int z) {
         NBTTagCompound nbt = new NBTTagCompound();
         Block block = this.replaceBlock != null ? this.replaceBlock : ModBlocks.deco_loot;
         nbt.setInteger("replaceBlock", Block.getIdFromBlock(block));
         nbt.setInteger("replaceMeta", this.replaceMeta);
         nbt.setInteger("minItems", this.minItems);
         nbt.setInteger("maxItems", this.maxItems);
         nbt.setString("poolName", this.poolName);
         nbt.setInteger("lockCode", this.lockCode);
         nbt.setFloat("lockMod", this.lockMod);
         nbt.setBoolean("cheesable", this.cheesable);
         return nbt;
      }

      @Override
      public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
         this.replaceBlock = Block.getBlockById(nbt.getInteger("replaceBlock"));
         this.replaceMeta = nbt.getInteger("replaceMeta");
         this.minItems = nbt.getInteger("minItems");
         this.maxItems = nbt.getInteger("maxItems");
         this.poolName = nbt.getString("poolName");
         this.lockCode = nbt.getInteger("lockCode");
         this.lockMod = nbt.getFloat("lockMod");
         this.cheesable = nbt.getBoolean("cheesable");
      }
   }
}
