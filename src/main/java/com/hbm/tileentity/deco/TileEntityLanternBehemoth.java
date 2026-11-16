package com.hbm.tileentity.deco;

import com.hbm.entity.missile.EntityBobmazon;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit;
import com.hbm.items.special.ItemKitCustom;
import com.hbm.tileentity.IRepairable;
import com.hbm.tileentity.TileEntityLoadedBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class TileEntityLanternBehemoth extends TileEntityLoadedBase implements IRepairable {
   public boolean isBroken = false;
   public int comTimer = -1;
   public int reputation = 0;
   List<RecipesCommon.AStack> repair = new ArrayList<>();
   AxisAlignedBB bb = null;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.comTimer == 360) {
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.hornNearSingle", 10.0F, 1.0F);
         }

         if (this.comTimer == 280) {
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.hornFarSingle", 10000.0F, 1.0F);
         }

         if (this.comTimer == 220) {
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.hornNearDual", 10.0F, 1.0F);
         }

         if (this.comTimer == 100) {
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.hornFarDual", 10000.0F, 1.0F);
         }

         if (this.comTimer == 0) {
            boolean bonus = this.reputation >= 10;
            EntityBobmazon shuttle = new EntityBobmazon(this.worldObj);
            shuttle.posX = this.xCoord + 0.5 + this.worldObj.rand.nextGaussian() * 10.0;
            shuttle.posY = 300.0;
            shuttle.posZ = this.zCoord + 0.5 + this.worldObj.rand.nextGaussian() * 10.0;
            ItemStack payload = ItemKitCustom.create(
               "Supplies",
               null,
               16777215,
               32768,
               OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.BASIC, 4 + this.worldObj.rand.nextInt(4)),
               OreDictManager.DictFrame.fromOne(ModItems.circuit, ItemCircuit.EnumCircuitType.ADVANCED, 4 + this.worldObj.rand.nextInt(2)),
               new ItemStack(ModItems.coin_token, Math.max(1, this.reputation)),
               bonus ? new ItemStack(ModItems.gem_alexandrite) : new ItemStack(Items.diamond, 6 + this.worldObj.rand.nextInt(6)),
               new ItemStack(Blocks.red_flower)
            );
            shuttle.payload = payload;
            this.worldObj.spawnEntityInWorld(shuttle);
         }

         if (this.comTimer >= 0) {
            this.comTimer--;
         }

         this.networkPackNT(250);
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();

      for (EntityPlayer player : this.worldObj
         .getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB.getBoundingBox(this.xCoord - 50, this.yCoord - 50, this.zCoord - 50, this.xCoord + 51, this.yCoord + 51, this.zCoord + 51)
         )) {
         HbmPlayerProps props = HbmPlayerProps.getData(player);
         if (props.reputation > -25) {
            props.reputation--;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.isBroken);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.isBroken = buf.readBoolean();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.isBroken = nbt.getBoolean("isBroken");
      this.comTimer = nbt.getInteger("comTimer");
      this.reputation = nbt.getInteger("reputation");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("isBroken", this.isBroken);
      nbt.setInteger("comTimer", this.comTimer);
      nbt.setInteger("reputation", this.reputation);
   }

   @Override
   public boolean isDamaged() {
      return this.isBroken;
   }

   @Override
   public List<RecipesCommon.AStack> getRepairMaterials() {
      if (!this.repair.isEmpty()) {
         return this.repair;
      } else {
         this.repair.add(new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 2));
         this.repair.add(new RecipesCommon.ComparableStack(ModItems.circuit, 1, ItemCircuit.EnumCircuitType.BASIC));
         return this.repair;
      }
   }

   @Override
   public void repair(EntityPlayer player) {
      this.isBroken = false;
      this.comTimer = 400;
      this.reputation = HbmPlayerProps.getData(player).reputation;
      this.markDirty();
   }

   @Override
   public void tryExtinguish(World world, int x, int y, int z, IRepairable.EnumExtinguishType type) {
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 6, this.zCoord + 1);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
