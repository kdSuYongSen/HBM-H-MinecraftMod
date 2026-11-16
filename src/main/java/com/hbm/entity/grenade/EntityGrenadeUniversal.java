package com.hbm.entity.grenade;

import com.hbm.config.GeneralConfig;
import com.hbm.entity.projectile.EntityThrowableInterp;
import com.hbm.items.weapon.grenade.ItemGrenadeExtra;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling;
import com.hbm.items.weapon.grenade.ItemGrenadeFuze;
import com.hbm.items.weapon.grenade.ItemGrenadeShell;
import com.hbm.items.weapon.grenade.ItemGrenadeUniversal;
import com.hbm.main.MainRegistry;
import com.hbm.util.TrackerUtil;
import com.hbm.util.Vec3NT;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import org.apache.logging.log4j.Level;

public class EntityGrenadeUniversal extends EntityThrowableInterp {
   public static final int DW_GRENADE = 3;
   public static final int DW_BOUNCES = 4;
   public static final int DW_TRAIL = 5;
   public static final int TRAIL_TRIPLET = 1;
   public double prevSpin;
   public double spin;

   public EntityGrenadeUniversal(World world) {
      super(world);
   }

   public EntityGrenadeUniversal(World world, ItemStack grenade) {
      super(world);
      ItemStack copy = grenade.copy();
      copy.stackSize = 1;
      this.dataWatcher.updateObject(3, copy);
   }

   public EntityGrenadeUniversal(World world, EntityPlayer thrower, ItemStack grenade) {
      super(world);
      this.setThrower(thrower);
      ItemStack copy = grenade.copy();
      copy.stackSize = 1;
      this.dataWatcher.updateObject(3, copy);
      Vec3NT offset = new Vec3NT(0.25, -0.25, 0.0).rotateAroundYDeg(-thrower.rotationYaw + 180.0F);
      this.setPosition(thrower.posX + offset.xCoord, thrower.posY + thrower.getEyeHeight() + offset.yCoord, thrower.posZ + offset.zCoord);
      ItemGrenadeShell.EnumGrenadeShell shell = ItemGrenadeUniversal.getShell(grenade);
      Vec3NT yeet = new Vec3NT(thrower.getLookVec()).normalizeSelf();
      this.setThrowableHeading(yeet.xCoord, yeet.yCoord, yeet.zCoord, (float)shell.getYeetForce(), 0.0F);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObjectByDataType(3, 5);
      this.dataWatcher.addObject(4, new Integer(0));
      this.dataWatcher.addObject(5, new Integer(0));
   }

   public EntityGrenadeUniversal setTrail(int trail) {
      this.dataWatcher.updateObject(5, trail);
      return this;
   }

   public ItemStack getGrenadeItem() {
      return this.dataWatcher.getWatchableObjectItemStack(3);
   }

   public int getBounces() {
      return this.dataWatcher.getWatchableObjectInt(4);
   }

   public int getTrail() {
      return this.dataWatcher.getWatchableObjectInt(5);
   }

   public ItemGrenadeShell.EnumGrenadeShell getShell() {
      return ItemGrenadeUniversal.getShell(this.getGrenadeItem());
   }

   public ItemGrenadeFilling.EnumGrenadeFilling getFilling() {
      return ItemGrenadeUniversal.getFilling(this.getGrenadeItem());
   }

   public ItemGrenadeFuze.EnumGrenadeFuze getFuze() {
      return ItemGrenadeUniversal.getFuze(this.getGrenadeItem());
   }

   public ItemGrenadeExtra.EnumGrenadeExtra getExtra() {
      return ItemGrenadeUniversal.getExtra(this.getGrenadeItem());
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      ItemGrenadeFuze.EnumGrenadeFuze fuze = this.getFuze();
      ItemGrenadeExtra.EnumGrenadeExtra extra = this.getExtra();
      if (fuze.updateTick != null) {
         fuze.updateTick.accept(this);
      }

      if (extra != null && extra.updateTick != null) {
         extra.updateTick.accept(this);
      }

      if (this.worldObj.isRemote) {
         this.prevSpin = this.spin;
         if (this.getBounces() <= 0) {
            this.spin += 15.0;
         } else {
            this.spin = this.spin + Math.min(15.0, new Vec3NT(this.lastTickPosX - this.posX, 0.0, this.lastTickPosZ - this.posZ).lengthVector() * 50.0);
         }

         if (this.spin >= 360.0) {
            this.prevSpin -= 360.0;
            this.spin -= 360.0;
         }

         if (this.getTrail() == 1) {
            NBTTagCompound data = new NBTTagCompound();
            data.setDouble("posX", this.posX);
            data.setDouble("posY", this.posY);
            data.setDouble("posZ", this.posZ);
            data.setString("type", "vanillaExt");
            data.setString("mode", "flame");
            MainRegistry.proxy.effectNT(data);
         }
      }
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      ItemGrenadeFuze.EnumGrenadeFuze fuze = this.getFuze();
      ItemGrenadeExtra.EnumGrenadeExtra extra = this.getExtra();
      if (fuze.onImpact != null) {
         fuze.onImpact.accept(this, mop);
      }

      if (extra != null && extra.onImpact != null) {
         extra.onImpact.accept(this, mop);
      }

      if (!this.isDead) {
         if (mop.typeOfHit == MovingObjectType.BLOCK) {
            ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
            this.setPosition(mop.hitVec.xCoord + dir.offsetX * 0.05, mop.hitVec.yCoord + dir.offsetY * 0.05, mop.hitVec.zCoord + dir.offsetZ * 0.05);
            ItemGrenadeShell.EnumGrenadeShell shell = this.getShell();
            Vec3NT vec = new Vec3NT(this.motionX, this.motionY, this.motionZ);
            if (vec.lengthVector() > 0.2) {
               this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:weapon.grenadeBounce", 1.0F, 1.0F);
            }

            if (dir.offsetX != 0) {
               this.motionX = this.motionX * -shell.getBounce();
            } else {
               this.motionX *= 0.8;
            }

            if (dir.offsetY != 0) {
               this.motionY = this.motionY * -shell.getBounce();
            } else {
               this.motionY *= 0.8;
            }

            if (dir.offsetZ != 0) {
               this.motionZ = this.motionZ * -shell.getBounce();
            } else {
               this.motionZ *= 0.8;
            }

            if (this.worldObj instanceof WorldServer) {
               TrackerUtil.sendTeleport((WorldServer)this.worldObj, this);
            }

            this.dataWatcher.updateObject(4, this.getBounces() + 1);
         }
      }
   }

   public void explode() {
      this.setDead();
      ItemGrenadeFilling.EnumGrenadeFilling filling = this.getFilling();
      if (filling.explode != null) {
         filling.explode.accept(this);
      }

      ItemGrenadeExtra.EnumGrenadeExtra extra = this.getExtra();
      if (extra != null && extra.onExplode != null) {
         extra.onExplode.accept(this);
      }

      if (GeneralConfig.enableExtendedLogging) {
         String s = "null";
         if (this.getThrower() != null && this.getThrower() instanceof EntityPlayer) {
            s = ((EntityPlayer)this.getThrower()).getDisplayName();
         }

         MainRegistry.logger
            .log(Level.INFO, "[GREN] Set off grenade at " + (int)this.posX + " / " + (int)this.posY + " / " + (int)this.posZ + " by " + s + "!");
      }
   }

   public int getTimer() {
      return this.ticksInAir + this.ticksInGround;
   }

   @Override
   protected int groundDespawn() {
      return 0;
   }

   @Override
   public boolean fullBlockCollisions() {
      return true;
   }
}
