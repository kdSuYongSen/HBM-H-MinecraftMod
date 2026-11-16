package com.hbm.entity.mob;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.XFactory762mm;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.potion.HbmPotion;
import com.hbm.tileentity.machine.TileEntityTesla;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityTaintCrab extends EntityCyberCrab {
   public List<double[]> targets = new ArrayList<>();

   public EntityTaintCrab(World p_i1733_1_) {
      super(p_i1733_1_);
      this.setSize(1.25F, 1.25F);
      this.ignoreFrustumCheck = true;
   }

   @Override
   protected EntityAIArrowAttack arrowAI() {
      return new EntityAIArrowAttack(this, 0.5, 5, 5, 50.0F);
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(25.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5);
   }

   public void onLivingUpdate() {
      this.targets = TileEntityTesla.zap(this.worldObj, this.posX, this.posY + 1.25, this.posZ, 10.0, this);

      for (EntityLivingBase e : this.worldObj
         .getEntitiesWithinAABB(
            EntityLivingBase.class,
            AxisAlignedBB.getBoundingBox(this.posX - 5.0, this.posY - 5.0, this.posZ - 5.0, this.posX + 5.0, this.posY + 5.0, this.posZ + 5.0)
         )) {
         if (!(e instanceof EntityCyberCrab)) {
            e.addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 10, 15));
         }
      }

      super.onLivingUpdate();
   }

   protected Item getDropItem() {
      return ModItems.coil_copper;
   }

   protected void dropRareDrop(int p_70600_1_) {
      this.dropItem(ModItems.coil_magnetized_tungsten, 1);
   }

   @Override
   public void attackEntityWithRangedAttack(EntityLivingBase entity, float f) {
      EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(this, XFactory762mm.r762_fmj, 10.0F, 0.0F, 0.0, 0.0, 0.0);
      Vec3 motion = Vec3.createVectorHelper(this.posX - entity.posX, this.posY - entity.posZ - entity.height / 2.0F, this.posZ - entity.posZ);
      motion = motion.normalize();
      NBTTagCompound data = new NBTTagCompound();
      data.setString("type", "vanilla");
      data.setString("mode", "flame");
      data.setDouble("mX", bullet.motionX * 0.3);
      data.setDouble("mY", bullet.motionY * 0.3);
      data.setDouble("mZ", bullet.motionZ * 0.3);
      PacketThreading.createAllAroundThreadedPacket(
         new AuxParticlePacketNT(data, bullet.posX, bullet.posY, bullet.posZ), new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 50.0)
      );
      this.worldObj.spawnEntityInWorld(bullet);
      this.playSound("hbm:weapon.sawShoot", 1.0F, 0.5F);
   }
}
