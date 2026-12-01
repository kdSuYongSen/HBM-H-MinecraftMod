// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/Satellite.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

import com.hbm.items.ModItems;
import com.hbm.hashup.space.saveddata.SpaceSatelliteSavedData;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceItems;

public abstract class Satellite {
   public static final List<Class<? extends Satellite>> satellites = new ArrayList<>();
   public static final HashMap<Item, Class<? extends Satellite>> itemToClass = new HashMap<>();
   private static final ResourceLocation satelliteTexture = new ResourceLocation("hbmhashup", "textures/misc/space/satellite.png");
   public List<Satellite.InterfaceActions> ifaceAcs = new ArrayList<>();
   public List<Satellite.CoordActions> coordAcs = new ArrayList<>();
   public Satellite.Interfaces satIface = Satellite.Interfaces.NONE;

   public static void register() {
      registerSatellite(SatelliteMapper.class, ModItems.sat_mapper);
      registerSatellite(SatelliteScanner.class, ModItems.sat_scanner);
      registerSatellite(SatelliteRadar.class, ModItems.sat_radar);
      registerSatellite(SatelliteLaser.class, ModItems.sat_laser);
      registerSatellite(SatelliteResonator.class, ModItems.sat_resonator);
      registerSatellite(SatelliteRelay.class, ModItems.sat_foeq);
      registerSatellite(SatelliteMiner.class, ModItems.sat_miner);
      registerSatellite(SatelliteLunarMiner.class, ModItems.sat_lunar_miner);
      registerSatellite(SatelliteDysonRelay.class, SpaceItems.sat_dyson_relay);
      registerSatellite(SatelliteHorizons.class, ModItems.sat_gerald);
      registerSatellite(SatelliteRailgun.class, SpaceItems.sat_war);
   }

   public static void registerSatellite(Class<? extends Satellite> sat, Item item) {
      if (!itemToClass.containsKey(item) && !itemToClass.containsValue(sat)) {
         satellites.add(sat);
         itemToClass.put(item, sat);
      }
   }

   public static void orbit(World world, int id, int freq, double x, double y, double z) {
      if (!world.isRemote) {
         Satellite sat = create(id);
         if (sat != null) {
            SpaceSatelliteSavedData data = SpaceSatelliteSavedData.getData(world, (int)x, (int)z);
            data.sats.put(freq, sat);
            sat.onOrbit(world, x, y, z);
            data.markDirty();
         }
      }
   }

   public static Satellite create(int id) {
      Satellite sat = null;

      try {
         Class<? extends Satellite> c = satellites.get(id);
         sat = c.newInstance();
      } catch (Exception var3) {
         var3.printStackTrace();
      }

      return sat;
   }

   public static int getIDFromItem(Item item) {
      Class<? extends Satellite> sat = itemToClass.get(item);
      return satellites.indexOf(sat);
   }

   public int getID() {
      return satellites.indexOf(this.getClass());
   }

   public void writeToNBT(NBTTagCompound nbt) {
   }

   public void readFromNBT(NBTTagCompound nbt) {
   }

   public void serialize(ByteBuf buf) {
   }

   public void deserialize(ByteBuf buf) {
   }

   public void onOrbit(World world, double x, double y, double z) {
   }

   public void onClick(World world, int x, int z) {
   }

   public void onCoordAction(World world, EntityPlayer player, int x, int y, int z) {
   }

   protected abstract float[] getColor();

   public void render(float partialTicks, WorldClient world, Minecraft mc, float solarAngle, long id) {
      renderDefault(partialTicks, world, mc, solarAngle, id, this.getColor());
   }

   public static void renderDefault(float partialTicks, WorldClient world, Minecraft mc, float solarAngle, long seed, float[] color) {
      if (!(color[3] <= 0.0F)) {
         Tessellator tessellator = Tessellator.instance;
         double ticks = System.currentTimeMillis() % 30000L / 50.0;
         GL11.glPushMatrix();
         GL11.glRotatef(solarAngle * -360.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-40.0F + (float)(seed % 800L) * 0.1F - 5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef((float)(seed % 50L) * 0.1F - 20.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef((float)(seed % 80L) * 0.1F - 2.5F, 0.0F, 0.0F, 1.0F);
         GL11.glRotated(ticks / 600.0 * -360.0, 1.0, 0.0, 0.0);
         GL11.glColor4f(color[0], color[1], color[2], color[3]);
         mc.renderEngine.bindTexture(satelliteTexture);
         float size = 0.5F;
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(-size, 100.0, -size, 0.0, 0.0);
         tessellator.addVertexWithUV(size, 100.0, -size, 0.0, 1.0);
         tessellator.addVertexWithUV(size, 100.0, size, 1.0, 1.0);
         tessellator.addVertexWithUV(-size, 100.0, size, 1.0, 0.0);
         tessellator.draw();
         GL11.glPopMatrix();
      }
   }

   public float getInterp() {
      return 0.0F;
   }

   public static enum CoordActions {
      HAS_Y;
   }

   public static enum InterfaceActions {
      HAS_MAP,
      CAN_CLICK,
      SHOW_COORDS,
      HAS_RADAR,
      HAS_ORES;
   }

   public static enum Interfaces {
      NONE,
      SAT_PANEL,
      SAT_COORD;
   }
}
