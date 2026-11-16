package com.hbm.entity.item;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockSupplyCrate;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public class EntityParachuteCrate extends Entity {
   public List<ItemStack> items = new ArrayList<>();

   public EntityParachuteCrate(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
   }

   public void onUpdate() {
      this.lastTickPosX = this.prevPosX = this.posX;
      this.lastTickPosY = this.prevPosY = this.posY;
      this.lastTickPosZ = this.prevPosZ = this.posZ;
      this.setPosition(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      if (this.motionY > -0.2) {
         this.motionY -= 0.02;
      }

      if (this.posY > 600.0) {
         this.posY = 600.0;
      }

      if (this.worldObj.getBlock((int)Math.floor(this.posX), (int)Math.floor(this.posY), (int)Math.floor(this.posZ)) != Blocks.air) {
         this.setDead();
         if (!this.worldObj.isRemote) {
            this.worldObj.setBlock((int)Math.floor(this.posX), (int)Math.floor(this.posY + 1.0), (int)Math.floor(this.posZ), ModBlocks.crate_supply);
            BlockSupplyCrate.TileEntitySupplyCrate crate = (BlockSupplyCrate.TileEntitySupplyCrate)this.worldObj
               .getTileEntity((int)Math.floor(this.posX), (int)Math.floor(this.posY + 1.0), (int)Math.floor(this.posZ));
            if (crate != null) {
               crate.items.addAll(this.items);
            }
         }
      }
   }

   protected void entityInit() {
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return true;
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      this.items.clear();
      NBTTagList list = nbt.getTagList("items", 10);

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         this.items.add(ItemStack.loadItemStackFromNBT(nbt1));
      }
   }

   public void writeEntityToNBT(NBTTagCompound nbt) {
      NBTTagList list = new NBTTagList();

      for (int i = 0; i < this.items.size(); i++) {
         NBTTagCompound nbt1 = new NBTTagCompound();
         this.items.get(i).writeToNBT(nbt1);
         list.appendTag(nbt1);
      }

      nbt.setTag("items", list);
   }
}
