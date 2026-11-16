package com.hbm.tileentity.machine;

import api.hbm.tile.IHeatSource;
import com.hbm.blocks.BlockDummyable;
import com.hbm.entity.projectile.EntitySawblade;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.RecipesCommon;
import com.hbm.items.ModItems;
import com.hbm.lib.ModDamageSource;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.ItemStackUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntitySawmill extends TileEntityMachineBase {
   public int heat;
   public static final double diffusion = 0.1;
   private int warnCooldown = 0;
   private int overspeed = 0;
   public boolean hasBlade = true;
   public int progress = 0;
   public static final int processingTime = 600;
   public float spin;
   public float lastSpin;
   protected TileEntityMachineAutocrafter.InventoryCraftingAuto craftingInventory = new TileEntityMachineAutocrafter.InventoryCraftingAuto(1, 1);
   AxisAlignedBB bb = null;

   public TileEntitySawmill() {
      super(3);
   }

   @Override
   public String getName() {
      return "";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.hasBlade) {
            this.tryPullHeat();
            if (this.warnCooldown > 0) {
               this.warnCooldown--;
            }

            if (this.heat >= 100) {
               ItemStack result = this.getOutput(this.slots[0]);
               if (result != null) {
                  this.progress = this.progress + this.heat / 10;
                  if (this.progress >= 600) {
                     this.progress = 0;
                     this.slots[0] = null;
                     this.slots[1] = result;
                     if (result.getItem() != ModItems.powder_sawdust) {
                        float chance = result.getItem() == Items.stick ? 0.1F : 0.5F;
                        if (this.worldObj.rand.nextFloat() < chance) {
                           this.slots[2] = new ItemStack(ModItems.powder_sawdust);
                        }
                     }

                     this.markDirty();
                  }
               } else {
                  this.progress = 0;
               }

               AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(-1.0, 0.375, -1.0, -0.875, 2.375, 1.0);
               aabb = BlockDummyable.getAABBRotationOffset(
                  aabb,
                  this.xCoord + 0.5,
                  this.yCoord,
                  this.zCoord + 0.5,
                  ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP)
               );

               for (Object o : this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, aabb)) {
                  EntityLivingBase e = (EntityLivingBase)o;
                  if (e.isEntityAlive() && e.attackEntityFrom(ModDamageSource.turbofan, 100.0F)) {
                     this.worldObj.playSoundEffect(e.posX, e.posY, e.posZ, "mob.zombie.woodbreak", 2.0F, 0.95F + this.worldObj.rand.nextFloat() * 0.2F);
                     int count = Math.min((int)Math.ceil(e.getMaxHealth() / 4.0F), 250);
                     NBTTagCompound data = new NBTTagCompound();
                     data.setString("type", "vanillaburst");
                     data.setInteger("count", count * 4);
                     data.setDouble("motion", 0.1);
                     data.setString("mode", "blockdust");
                     data.setInteger("block", Block.getIdFromBlock(Blocks.redstone_block));
                     PacketThreading.createAllAroundThreadedPacket(
                        new AuxParticlePacketNT(data, e.posX, e.posY + e.height * 0.5, e.posZ), new TargetPoint(e.dimension, e.posX, e.posY, e.posZ, 50.0)
                     );
                  }
               }
            } else {
               this.progress = 0;
            }

            if (this.heat > 300) {
               this.overspeed++;
               if (this.overspeed > 60 && this.warnCooldown == 0) {
                  this.warnCooldown = 100;
                  this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, "hbm:block.warnOverspeed", 2.0F, 1.0F);
               }

               if (this.overspeed > 300) {
                  this.hasBlade = false;
                  this.worldObj.newExplosion(null, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 5.0F, false, false);
                  int orientation = this.getBlockMetadata() - 10;
                  ForgeDirection dir = ForgeDirection.getOrientation(orientation);
                  EntitySawblade cog = new EntitySawblade(this.worldObj, this.xCoord + 0.5 + dir.offsetX, this.yCoord + 1, this.zCoord + 0.5 + dir.offsetZ)
                     .setOrientation(orientation);
                  ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
                  cog.motionX = rot.offsetX;
                  cog.motionY = 1.0 + (this.heat - 100) * 1.0E-4;
                  cog.motionZ = rot.offsetZ;
                  this.worldObj.spawnEntityInWorld(cog);
                  this.markDirty();
               }
            } else {
               this.overspeed = 0;
            }
         } else {
            this.overspeed = 0;
            this.warnCooldown = 0;
         }

         this.networkPackNT(150);
         this.heat = 0;
      } else {
         float momentum = this.heat * 25.0F / 300.0F;
         this.lastSpin = this.spin;
         this.spin += momentum;
         if (this.spin >= 360.0F) {
            this.spin -= 360.0F;
            this.lastSpin -= 360.0F;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeInt(this.heat);
      buf.writeInt(this.progress);
      buf.writeBoolean(this.hasBlade);

      for (ItemStack slot : this.slots) {
         BufferUtil.writeItemStack(buf, slot);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.heat = buf.readInt();
      this.progress = buf.readInt();
      this.hasBlade = buf.readBoolean();

      for (int i = 0; i < this.slots.length; i++) {
         this.slots[i] = BufferUtil.readItemStack(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.hasBlade = nbt.getBoolean("hasBlade");
      this.progress = nbt.getInteger("progress");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("hasBlade", this.hasBlade);
      nbt.setInteger("progress", this.progress);
   }

   protected void tryPullHeat() {
      TileEntity con = this.worldObj.getTileEntity(this.xCoord, this.yCoord - 1, this.zCoord);
      if (con instanceof IHeatSource) {
         IHeatSource source = (IHeatSource)con;
         int heatSrc = (int)(source.getHeatStored() * 0.1);
         if (heatSrc > 0) {
            source.useUpHeat(heatSrc);
            this.heat += heatSrc;
            return;
         }
      }

      this.heat = Math.max(this.heat - Math.max(this.heat / 1000, 1), 0);
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return i == 0 && this.slots[0] == null && this.slots[1] == null && this.slots[2] == null && stack.stackSize == 1 && this.getOutput(stack) != null;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i > 0;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 1, 2};
   }

   public ItemStack getOutput(ItemStack input) {
      if (input == null) {
         return null;
      } else {
         this.craftingInventory.setInventorySlotContents(0, input);
         List<String> names = ItemStackUtil.getOreDictNames(input);
         if (names.contains("stickWood")) {
            return new ItemStack(ModItems.powder_sawdust);
         } else {
            if (names.contains("logWood")) {
               for (Object o : CraftingManager.getInstance().getRecipeList()) {
                  IRecipe recipe = (IRecipe)o;
                  if (recipe.matches(this.craftingInventory, this.worldObj)) {
                     ItemStack out = recipe.getCraftingResult(this.craftingInventory);
                     if (out != null) {
                        out = out.copy();
                        out.stackSize = out.stackSize * 6 / 4;
                        return out;
                     }
                  }
               }
            }

            if (names.contains("plankWood")) {
               return new ItemStack(Items.stick, 6);
            } else {
               return names.contains("treeSapling") ? new ItemStack(Items.stick, 1) : null;
            }
         }
      }
   }

   public static HashMap getRecipes() {
      HashMap<Object, Object[]> recipes = new HashMap<>();
      recipes.put(
         new RecipesCommon.OreDictStack("logWood"),
         new ItemStack[]{
            new ItemStack(Blocks.planks, 6), ItemStackUtil.addTooltipToStack(new ItemStack(ModItems.powder_sawdust), EnumChatFormatting.RED + "50%")
         }
      );
      recipes.put(
         new RecipesCommon.OreDictStack("plankWood"),
         new ItemStack[]{
            new ItemStack(Items.stick, 6), ItemStackUtil.addTooltipToStack(new ItemStack(ModItems.powder_sawdust), EnumChatFormatting.RED + "10%")
         }
      );
      recipes.put(new RecipesCommon.OreDictStack("stickWood"), new ItemStack[]{new ItemStack(ModItems.powder_sawdust)});
      recipes.put(
         new RecipesCommon.OreDictStack("treeSapling"),
         new ItemStack[]{
            new ItemStack(Items.stick, 1), ItemStackUtil.addTooltipToStack(new ItemStack(ModItems.powder_sawdust), EnumChatFormatting.RED + "10%")
         }
      );
      return recipes;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
