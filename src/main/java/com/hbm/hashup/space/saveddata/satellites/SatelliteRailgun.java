// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteRailgun.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.trait.CBT_War;
import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.render.util.SpaceBeamPronter;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class SatelliteRailgun extends SatelliteWar {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/shockwave.png");
   private static final ResourceLocation flash = new ResourceLocation("hbmhashup:textures/misc/space/flare.png");
   private boolean canFire = false;
   private boolean hasTarget = false;
   public long lastOp;
   public float interp;
   public int cooldown;
   private CelestialBody target;

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setLong("lastOp", this.lastOp);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.lastOp = nbt.getLong("lastOp");
   }

   @Override
   public void onClick(World world, int x, int z) {
      this.fireAtTarget(this.target);
      if (!this.hasTarget) {
         this.canFire = false;
      } else {
         this.canFire = true;
      }
   }

   @Override
   public void fire() {
      if (this.canFire) {
         this.interp += 0.5F;
         this.interp = Math.min(100.0F, this.interp + 0.3F * (100.0F - this.interp) * 0.15F);
         if (this.interp >= 100.0F) {
            this.interp = 0.0F;
            this.canFire = false;
         }
      }
   }

   @Override
   public void setTarget(CelestialBody body) {
      this.target = CelestialBody.getBody(body.dimensionId);
      if (this.target != null) {
         this.hasTarget = true;
      }
   }

   @Override
   public void fireAtTarget(CelestialBody body) {
      if (this.hasTarget) {
         if (!this.target.hasTrait(CBT_War.class)) {
            this.target.modifyTraits(new CBT_War(100, 0));
         } else {
            CBT_War war = this.target.getTrait(CBT_War.class);
            if (war != null) {
               float rand = Minecraft.getMinecraft().theWorld.rand.nextFloat();
               CBT_War.Projectile projectile = new CBT_War.Projectile(
                  100.0F, 20, 50, 28.0F * rand * 5.0F, 55.0, 20.0, CBT_War.ProjectileType.SMALL, body.dimensionId
               );
               projectile.GUIangle = (int)(rand * 360.0F);
               war.launchProjectile(projectile);
               System.out.println(war.health);
            }
         }
      }
   }

   @Override
   public void playsound() {
      Minecraft.getMinecraft().thePlayer.playSound("hbmhashup:misc.fireflash", 10.0F, 1.0F);
   }

   @Override
   protected float[] getColor() {
      return new float[]{0.0F, 0.0F, 0.0F, 0.0F};
   }

   @Override
   public float getInterp() {
      return this.interp;
   }

   @Override
   public int magSize() {
      return 0;
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeFloat(this.interp);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.interp = buf.readFloat();
   }

   @Override
   public void render(float partialTicks, WorldClient world, Minecraft mc, float solarAngle, long id) {
      GL11.glPushMatrix();
      GL11.glScaled(5.0, 5.0, 5.0);
      double rounded = Math.round(id / 1000.0);
      double x = (id % 10L - 5L) * 2L;
      double y = (id / 10L % 10L - 5L) * 2L;
      double xPos = Math.min(Math.max(-rounded + 30.0 + x, -50.0), 50.0);
      double yPos = Math.min(Math.max(-rounded - 20.0 + y, -50.0), 50.0);
      GL11.glTranslated(xPos, yPos, 20.0);
      float fuck = this.getInterp();
      float alped = 1.0F - Math.min(1.0F, fuck / 100.0F);
      GL11.glPushMatrix();
      GL11.glColor4d(1.0, 1.0, 1.0, alped);
      GL11.glTranslated(1.0, 5.5, 0.0);
      GL11.glScaled(fuck * 0.2, fuck * 0.2, fuck * 0.2);
      mc.renderEngine.bindTexture(flash);
      SpaceResources.plane.renderAll();
      mc.renderEngine.bindTexture(texture);
      SpaceResources.plane.renderAll();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(1.0, 5.5, 0.0);
      SpaceBeamPronter.prontBeam(
         Vec3.createVectorHelper(0.0, fuck * 2.0F, 0.0),
         SpaceBeamPronter.EnumWaveType.SPIRAL,
         SpaceBeamPronter.EnumBeamType.SOLID,
         2105440,
         2105440,
         0,
         1,
         0.0F,
         6,
         1.9200001F * alped,
         alped * 0.2F
      );
      SpaceBeamPronter.prontBeam(
         Vec3.createVectorHelper(0.0, fuck * 2.0F, 0.0),
         SpaceBeamPronter.EnumWaveType.SPIRAL,
         SpaceBeamPronter.EnumBeamType.SOLID,
         2105440,
         2105440,
         0,
         1,
         0.0F,
         6,
         0.42000002F,
         alped * 0.6F
      );
      SpaceBeamPronter.prontBeam(
         Vec3.createVectorHelper(0.0, fuck * 2.0F, 0.0),
         SpaceBeamPronter.EnumWaveType.RANDOM,
         SpaceBeamPronter.EnumBeamType.SOLID,
         2105440,
         2105440,
         (int)(world.getTotalWorldTime() / 5L) % 1000,
         35,
         0.2F,
         6,
         0.020000001F,
         alped
      );
      GL11.glClear(256);
      GL11.glDisable(2896);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
      GL11.glEnable(2929);
      GL11.glDisable(3042);
      GL11.glRotated(-90.0, 0.0, 0.0, 1.0);
      GL11.glDepthRange(0.0, 1.0);
      mc.renderEngine.bindTexture(SpaceResources.sat_rail_tex);
      SpaceResources.sat_rail.renderAll();
      GL11.glClear(256);
      GL11.glEnable(3042);
      GL11.glPopMatrix();
   }
}
