package com.hbm.tileentity.turret;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FluidTraitSimple;
import com.hbm.inventory.gui.GUITurretFritz;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import com.hbm.items.weapon.sedna.factory.XFactoryFlamer;
import com.hbm.items.weapon.sedna.factory.XFactoryTurret;
import com.hbm.tileentity.IFluidCopiable;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityTurretFritz extends TileEntityTurretBaseNT implements IFluidStandardReceiverMK2, IFluidCopiable {
   public FluidTank tank = new FluidTank(Fluids.DIESEL, 16000);

   @Override
   public String getName() {
      return "container.turretFritz";
   }

   @Override
   protected List<Integer> getAmmoList() {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public List<ItemStack> getAmmoTypesForDisplay() {
      if (this.ammoStacks != null) {
         return this.ammoStacks;
      } else {
         this.ammoStacks = new ArrayList<>();
         this.ammoStacks.add(new ItemStack(ModItems.ammo_standard, 1, GunFactory.EnumAmmo.FLAME_DIESEL.ordinal()));

         for (FluidType type : Fluids.getInNiceOrder()) {
            if (type.hasTrait(FT_Combustible.class) && type.hasTrait(FluidTraitSimple.FT_Liquid.class)) {
               this.ammoStacks.add(new ItemStack(ModItems.fluid_icon, 1, type.getID()));
            }
         }

         return this.ammoStacks;
      }
   }

   @Override
   public double getDecetorRange() {
      return 48.0;
   }

   @Override
   public double getDecetorGrace() {
      return 2.0;
   }

   @Override
   public double getTurretElevation() {
      return 45.0;
   }

   @Override
   public long getMaxPower() {
      return 10000L;
   }

   @Override
   public double getBarrelLength() {
      return 2.25;
   }

   @Override
   public double getAcceptableInaccuracy() {
      return 15.0;
   }

   @Override
   public float getBaseDamage() {
      return XFactoryTurret.TURRET_FRITZ_DAMAGE.get();
   }

   @Override
   public void updateFiringTick() {
      if (this.tank.getTankType().hasTrait(FT_Flammable.class)
         && this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Liquid.class)
         && this.tank.getFill() >= 2) {
         FT_Flammable trait = this.tank.getTankType().getTrait(FT_Flammable.class);
         this.tank.setFill(this.tank.getFill() - 2);
         Vec3 pos = this.getTurretPos();
         Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
         vec.rotateAroundZ((float)(-this.rotationPitch));
         vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
         float damage = Math.min((float)trait.getHeatEnergy() / 500000.0F, 20.0F) * this.getBaseDamage();
         EntityBulletBaseMK4 proj = new EntityBulletBaseMK4(
            this.worldObj,
            this.tank.getTankType() == Fluids.BALEFIRE ? XFactoryFlamer.flame_nograv_bf : XFactoryFlamer.flame_nograv,
            damage,
            0.05F,
            (float)this.rotationYaw,
            (float)this.rotationPitch
         );
         proj.setPositionAndRotation(pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord, proj.rotationYaw, proj.rotationPitch);
         this.worldObj.spawnEntityInWorld(proj);
         this.worldObj
            .playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:weapon.flamethrowerShoot", 2.0F, 1.0F + this.worldObj.rand.nextFloat() * 0.5F);
      }
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         this.tank.setType(9, 9, this.slots);

         for (int i = 1; i < 9; i++) {
            this.tank.loadTank(i, 9, this.slots);
         }

         for (int i = 1; i < 10; i++) {
            if (this.slots[i] != null
               && this.slots[i].getItem() == ModItems.ammo_standard
               && this.slots[i].getItemDamage() == GunFactory.EnumAmmo.FLAME_DIESEL.ordinal()
               && this.tank.getTankType() == Fluids.DIESEL
               && this.tank.getFill() + 1000 <= this.tank.getMaxFill()) {
               this.tank.setFill(this.tank.getFill() + 1000);
               this.decrStackSize(i, 1);
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.tank.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "diesel");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tank.writeToNBT(nbt, "diesel");
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1, 2, 3, 4, 5, 6, 7, 8};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UP && dir != ForgeDirection.DOWN;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITurretFritz(player.inventory, this);
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tank;
   }
}
