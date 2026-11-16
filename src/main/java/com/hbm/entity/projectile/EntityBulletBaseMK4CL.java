package com.hbm.entity.projectile;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.hbm.entity.logic.IChunkLoader;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.main.MainRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import net.minecraftforge.common.ForgeChunkManager.Type;

public class EntityBulletBaseMK4CL extends EntityBulletBaseMK4 implements IChunkLoader {
   private Ticket loaderTicket;
   private List<ChunkCoordIntPair> loadedChunks = new ArrayList<>();

   public EntityBulletBaseMK4CL(World world) {
      super(world);
   }

   public EntityBulletBaseMK4CL(
      EntityLivingBase entity, BulletConfig config, float damage, float spread, double sideOffset, double heightOffset, double forwardOffset
   ) {
      super(entity, config, damage, spread, sideOffset, heightOffset, forwardOffset);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.init(ForgeChunkManager.requestTicket(MainRegistry.instance, this.worldObj, Type.ENTITY));
   }

   @Override
   public void init(Ticket ticket) {
      if (!this.worldObj.isRemote && ticket != null) {
         if (this.loaderTicket == null) {
            this.loaderTicket = ticket;
            this.loaderTicket.bindEntity(this);
            this.loaderTicket.getModData();
         }

         ForgeChunkManager.forceChunk(this.loaderTicket, new ChunkCoordIntPair(this.chunkCoordX, this.chunkCoordZ));
      }
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote) {
         this.loadNeighboringChunks((int)Math.floor(this.posX / 16.0), (int)Math.floor(this.posZ / 16.0));
      }
   }

   @Override
   public void setDead() {
      super.setDead();
      this.clearChunkLoader();
   }

   public void clearChunkLoader() {
      if (!this.worldObj.isRemote && this.loaderTicket != null) {
         ForgeChunkManager.releaseTicket(this.loaderTicket);
         this.loaderTicket = null;
      }
   }

   public void loadNeighboringChunks(int newChunkX, int newChunkZ) {
      if (!this.worldObj.isRemote && this.loaderTicket != null) {
         UnmodifiableIterator var3 = ImmutableSet.copyOf(this.loaderTicket.getChunkList()).iterator();

         while (var3.hasNext()) {
            ChunkCoordIntPair chunk = (ChunkCoordIntPair)var3.next();
            ForgeChunkManager.unforceChunk(this.loaderTicket, chunk);
         }

         this.loadedChunks.clear();
         this.loadedChunks.add(new ChunkCoordIntPair(newChunkX, newChunkZ));

         for (ChunkCoordIntPair chunk : this.loadedChunks) {
            ForgeChunkManager.forceChunk(this.loaderTicket, chunk);
         }
      }
   }
}
