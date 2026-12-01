// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/EntityCreeperFlesh.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob;

import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorBulkie;
import com.hbm.explosion.vanillant.standard.BlockMutatorBulkie;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorStandard;
import com.hbm.explosion.vanillant.standard.ExplosionEffectStandard;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class EntityCreeperFlesh extends EntityCreeper {
   public EntityCreeperFlesh(World world) {
      super(world);
   }

   public void func_146077_cc() {
      if (!this.worldObj.isRemote) {
         NBTTagCompound vdat = new NBTTagCompound();
         vdat.setString("type", "giblets");
         vdat.setInteger("ent", this.getEntityId());
         vdat.setInteger("cDiv", 2);
         PacketDispatcher.wrapper
            .sendToAllAround(
               new AuxParticlePacketNT(vdat, this.posX, this.posY + this.height * 0.5, this.posZ),
               new TargetPoint(this.dimension, this.posX, this.posY + this.height * 0.5, this.posZ, 150.0)
            );
         this.setDead();
         ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.posX, this.posY, this.posZ, this.getPowered() ? 7.0F : 4.0F, this);
         vnt.setBlockAllocator(new BlockAllocatorBulkie(30.0, this.getPowered() ? 16 : 8));
         vnt.setBlockProcessor(new BlockProcessorStandard().withBlockEffect(new BlockMutatorBulkie(SpacePlanetBlocks.tumor)));
         vnt.setEntityProcessor(new EntityProcessorStandard().withRangeMod(0.25F));
         vnt.setPlayerProcessor(new PlayerProcessorStandard());
         vnt.setSFX(new ExplosionEffectStandard());
         vnt.explode();
      }
   }
}
