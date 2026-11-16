package com.hbm.tileentity.machine.rbmk;

import api.hbm.fluidmk2.FluidNetMK2;
import api.hbm.fluidmk2.FluidNode;
import api.hbm.fluidmk2.IFluidReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.entity.effect.EntitySpear;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.handler.neutron.NeutronNodeWorld;
import com.hbm.handler.neutron.RBMKNeutronHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IOverpressurable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Compat;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public abstract class TileEntityRBMKBase extends TileEntityLoadedBase {
   public double heat;
   public int reasimWater;
   public static final int maxWater = 16000;
   public int reasimSteam;
   public static final int maxSteam = 16000;
   public int craneIndicator;
   public static boolean explodeOnBroken = true;
   public static final ForgeDirection[] neighborDirs = new ForgeDirection[]{
      ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.SOUTH, ForgeDirection.WEST
   };
   protected TileEntityRBMKBase[] neighborCache = new TileEntityRBMKBase[4];
   protected static boolean diag = false;
   public static HashSet<TileEntityRBMKBase> columns = new HashSet<>();
   public static HashSet<FluidNetMK2> pipes = new HashSet<>();
   protected TilePort.PortDef[] portShapeNoLoader;
   protected TilePort.PortDef[] portShapeCloseLoader;
   protected TilePort.PortDef[] portShapeClassicLoader;

   public boolean hasLid() {
      return !this.isLidRemovable() ? true : this.getBlockMetadata() != RBMKBase.DIR_NO_LID.ordinal() + 10;
   }

   public boolean isLidRemovable() {
      return true;
   }

   public double maxHeat() {
      return 1500.0;
   }

   public double passiveCooling(int neighbors) {
      double min = RBMKDials.getPassiveCoolingInner(this.worldObj);
      double max = RBMKDials.getPassiveCooling(this.worldObj);
      return min + (max - min) * ((4 - MathHelper.clamp_int(neighbors, 0, 4)) / 4.0);
   }

   public boolean shouldUpdate() {
      return true;
   }

   public int trackingRange() {
      return 15;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.craneIndicator > 0) {
            this.craneIndicator--;
         }

         this.worldObj.theProfiler.startSection("rbmkBase_heat_movement");
         this.moveHeat();
         if (RBMKDials.getReasimBoilers(this.worldObj)) {
            this.worldObj.theProfiler.endStartSection("rbmkBase_reasim_boilers");
            this.boilWater();
         }

         this.networkPackNT(this.trackingRange());
      }
   }

   private void boilWater() {
      if (!(this.heat < 100.0)) {
         double heatConsumption = RBMKDials.getBoilerHeatConsumption(this.worldObj);
         double availableHeat = (this.heat - 100.0) / heatConsumption;
         double availableWater = this.reasimWater;
         double availableSpace = 16000 - this.reasimSteam;
         int processedWater = (int)Math.floor(
            BobMathUtil.min(availableHeat, availableWater, availableSpace) * MathHelper.clamp_double(RBMKDials.getReaSimBoilerSpeed(this.worldObj), 0.0, 1.0)
         );
         if (processedWater > 0) {
            this.reasimWater -= processedWater;
            this.reasimSteam += processedWater;
            this.heat -= processedWater * heatConsumption;
         }
      }
   }

   private void moveHeat() {
      boolean reasim = RBMKDials.getReasimBoilers(this.worldObj);
      List<TileEntityRBMKBase> rec = new ArrayList<>();
      rec.add(this);
      double heatTot = this.heat;
      int waterTot = this.reasimWater;
      int steamTot = this.reasimSteam;
      int index = 0;

      for (ForgeDirection dir : neighborDirs) {
         if (this.neighborCache[index] != null && this.neighborCache[index].isInvalid()) {
            this.neighborCache[index] = null;
         }

         if (this.neighborCache[index] == null) {
            TileEntity te = Compat.getTileStandard(this.worldObj, this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ);
            if (te instanceof TileEntityRBMKBase) {
               TileEntityRBMKBase base = (TileEntityRBMKBase)te;
               this.neighborCache[index] = base;
            }
         }

         index++;
      }

      for (TileEntityRBMKBase base : this.neighborCache) {
         if (base != null) {
            rec.add(base);
            heatTot += base.heat;
            if (reasim) {
               waterTot += base.reasimWater;
               steamTot += base.reasimSteam;
            }
         }
      }

      int members = rec.size();
      double stepSize = RBMKDials.getColumnHeatFlow(this.worldObj);
      if (members > 1) {
         double targetHeat = heatTot / members;
         int tWater = waterTot / members;
         int rWater = waterTot % members;
         int tSteam = steamTot / members;
         int rSteam = steamTot % members;

         for (TileEntityRBMKBase rbmk : rec) {
            double delta = targetHeat - rbmk.heat;
            rbmk.heat += delta * stepSize;
            if (reasim) {
               rbmk.reasimWater = tWater;
               rbmk.reasimSteam = tSteam;
            }
         }

         if (reasim) {
            this.reasimWater += rWater;
            this.reasimSteam += rSteam;
         }

         this.markDirty();
      }

      this.worldObj.theProfiler.endStartSection("rbmkBase_rpassive_cooling");
      this.coolPassively(members - 1);
      this.worldObj.theProfiler.endSection();
   }

   @Override
   public void invalidate() {
      super.invalidate();
      NeutronNodeWorld.removeNode(this.worldObj, new BlockPos(this));
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      NeutronNodeWorld.removeNode(this.worldObj, new BlockPos(this));
   }

   public void markDirty() {
      if (this.worldObj != null) {
         this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
      }
   }

   protected void coolPassively(int neighbors) {
      this.heat = this.heat - this.passiveCooling(neighbors);
      if (this.heat < 20.0) {
         this.heat = 20.0;
      }
   }

   public RBMKNeutronHandler.RBMKType getRBMKType() {
      return RBMKNeutronHandler.RBMKType.OTHER;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      if (!diag) {
         super.readFromNBT(nbt);
      }

      this.heat = nbt.getDouble("heat");
      this.reasimWater = nbt.getInteger("reasimWater");
      this.reasimSteam = nbt.getInteger("reasimSteam");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      if (!diag) {
         super.writeToNBT(nbt);
      }

      nbt.setDouble("heat", this.heat);
      nbt.setInteger("reasimWater", this.reasimWater);
      nbt.setInteger("reasimSteam", this.reasimSteam);
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeDouble(this.heat);
      buf.writeInt(this.reasimWater);
      buf.writeInt(this.reasimSteam);
      buf.writeByte((byte)this.craneIndicator);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.heat = buf.readDouble();
      this.reasimWater = buf.readInt();
      this.reasimSteam = buf.readInt();
      this.craneIndicator = buf.readByte();
   }

   public void getDiagData(NBTTagCompound nbt) {
      diag = true;
      this.writeToNBT(nbt);
      diag = false;
   }

   @SideOnly(Side.CLIENT)
   public static void diagnosticPrintHook(Pre event, World world, int x, int y, int z) {
      Minecraft mc = Minecraft.getMinecraft();
      ScaledResolution resolution = event.resolution;
      RBMKBase rbmk = (RBMKBase)world.getBlock(x, y, z);
      int[] pos = rbmk.findCore(world, x, y, z);
      if (pos != null) {
         TileEntityRBMKBase te = (TileEntityRBMKBase)world.getTileEntity(pos[0], pos[1], pos[2]);
         NBTTagCompound flush = new NBTTagCompound();
         te.getDiagData(flush);
         Set<String> keys = flush.func_150296_c();
         GL11.glPushMatrix();
         int pX = resolution.getScaledWidth() / 2 + 8;
         int pZ = resolution.getScaledHeight() / 2;
         List<String> exceptions = new ArrayList<>();
         exceptions.add("x");
         exceptions.add("y");
         exceptions.add("z");
         exceptions.add("items");
         exceptions.add("id");
         exceptions.add("muffled");
         String title = "Dump of Ordered Data Diagnostic (DODD)";
         mc.fontRenderer.drawString(title, pX + 1, pZ - 19, 24576);
         mc.fontRenderer.drawString(title, pX, pZ - 20, 65280);
         mc.fontRenderer.drawString(I18nUtil.resolveKey(rbmk.getUnlocalizedName() + ".name"), pX + 1, pZ - 9, 6316032);
         mc.fontRenderer.drawString(I18nUtil.resolveKey(rbmk.getUnlocalizedName() + ".name"), pX, pZ - 10, 16776960);
         String[] ents = new String[keys.size()];
         keys.toArray(ents);
         Arrays.sort((Object[])ents);

         for (String key : ents) {
            if (!exceptions.contains(key)) {
               String value = flush.getTag(key).toString();
               if (!value.isEmpty()) {
                  char lastChar = value.charAt(value.length() - 1);
                  if (lastChar == 'd' || lastChar == 's' || lastChar == 'b') {
                     value = value.substring(0, value.length() - 1);
                  }
               }

               mc.fontRenderer.drawString(I18nUtil.resolveKey("tile.rbmk.dodd." + key) + ": " + value, pX, pZ, 16777215);
               pZ += 10;
            }
         }

         GL11.glDisable(3042);
         GL11.glPopMatrix();
         Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
      }
   }

   public void onOverheat() {
      for (int i = 0; i < 4; i++) {
         this.worldObj.setBlock(this.xCoord, this.yCoord + i, this.zCoord, Blocks.lava);
      }
   }

   public void onMelt(int reduce) {
      this.standardMelt(reduce);
      if (this.getBlockMetadata() == RBMKBase.DIR_NORMAL_LID.ordinal() + 10) {
         this.spawnDebris(EntityRBMKDebris.DebrisType.LID);
      }
   }

   protected void standardMelt(int reduce) {
      int h = RBMKDials.getColumnHeight(this.worldObj);
      reduce = MathHelper.clamp_int(reduce, 1, h);
      if (this.worldObj.rand.nextInt(3) == 0) {
         reduce++;
      }

      for (int i = h; i >= 0; i--) {
         if (i <= h + 1 - reduce) {
            if (reduce > 1 && i == h + 1 - reduce) {
               this.worldObj.setBlock(this.xCoord, this.yCoord + i, this.zCoord, ModBlocks.pribris_burning);
            } else {
               this.worldObj.setBlock(this.xCoord, this.yCoord + i, this.zCoord, ModBlocks.pribris);
            }
         } else {
            this.worldObj.setBlock(this.xCoord, this.yCoord + i, this.zCoord, Blocks.air);
         }

         this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord + i, this.zCoord);
      }
   }

   protected void spawnDebris(EntityRBMKDebris.DebrisType type) {
      EntityRBMKDebris debris = new EntityRBMKDebris(this.worldObj, this.xCoord + 0.5, this.yCoord + 4.0, this.zCoord + 0.5, type);
      debris.motionX = this.worldObj.rand.nextGaussian() * 0.25;
      debris.motionZ = this.worldObj.rand.nextGaussian() * 0.25;
      debris.motionY = 0.25 + this.worldObj.rand.nextDouble() * 1.25;
      if (type == EntityRBMKDebris.DebrisType.LID) {
         debris.motionX *= 0.5;
         debris.motionY += 0.5;
         debris.motionZ *= 0.5;
      }

      this.worldObj.spawnEntityInWorld(debris);
   }

   public void meltdown() {
      RBMKBase.dropLids = false;
      columns.clear();
      pipes.clear();
      this.getFF(this.xCoord, this.yCoord, this.zCoord);
      int minX = this.xCoord;
      int maxX = this.xCoord;
      int minZ = this.zCoord;
      int maxZ = this.zCoord;

      for (TileEntityRBMKBase rbmk : columns) {
         if (rbmk.xCoord < minX) {
            minX = rbmk.xCoord;
         }

         if (rbmk.xCoord > maxX) {
            maxX = rbmk.xCoord;
         }

         if (rbmk.zCoord < minZ) {
            minZ = rbmk.zCoord;
         }

         if (rbmk.zCoord > maxZ) {
            maxZ = rbmk.zCoord;
         }
      }

      for (TileEntityRBMKBase rbmk : columns) {
         int distFromMinX = rbmk.xCoord - minX;
         int distFromMaxX = maxX - rbmk.xCoord;
         int distFromMinZ = rbmk.zCoord - minZ;
         int distFromMaxZ = maxZ - rbmk.zCoord;
         int minDist = Math.min(distFromMinX, Math.min(distFromMaxX, Math.min(distFromMinZ, distFromMaxZ)));
         rbmk.onMelt(minDist + 1);
      }

      for (TileEntityRBMKBase rbmk : columns) {
         if (rbmk instanceof TileEntityRBMKRod && this.worldObj.getBlock(rbmk.xCoord, rbmk.yCoord, rbmk.zCoord) == ModBlocks.corium_block) {
            for (int x = rbmk.xCoord - 1; x <= rbmk.xCoord + 1; x++) {
               for (int y = rbmk.yCoord - 1; y <= rbmk.yCoord + 1; y++) {
                  for (int z = rbmk.zCoord - 1; z <= rbmk.zCoord + 1; z++) {
                     Block b = this.worldObj.getBlock(x, y, z);
                     if (this.worldObj.rand.nextInt(3) == 0 && (b == ModBlocks.pribris || b == ModBlocks.pribris_burning)) {
                        if (RBMKBase.digamma) {
                           this.worldObj.setBlock(x, y, z, ModBlocks.pribris_digamma);
                        } else {
                           this.worldObj.setBlock(x, y, z, ModBlocks.pribris_radiating);
                        }
                     }
                  }
               }
            }
         }
      }

      if (RBMKDials.getOverpressure(this.worldObj) && !pipes.isEmpty()) {
         HashSet<FluidNode> pipeBlocks = new HashSet<>();
         HashSet<IFluidReceiverMK2> pipeReceivers = new HashSet<>();
         pipes.forEach(xx -> {
            pipeBlocks.addAll(xx.links);
            pipeReceivers.addAll(xx.receiverEntries);
         });
         int count = 0;
         int max = Math.min(pipeBlocks.size() / 5, 100);
         Iterator<FluidNode> itPipes = pipeBlocks.iterator();

         Iterator<IFluidReceiverMK2> itReceivers;
         for (itReceivers = pipeReceivers.iterator(); itPipes.hasNext() && count < max; count++) {
            FluidNode node = itPipes.next();

            for (BlockPos pos : node.positions) {
               int x = pos.getX();
               int y = pos.getY();
               int zx = pos.getZ();
               if (this.worldObj.getTileEntity(x, y, zx) != null) {
                  this.worldObj.setBlock(x, y, zx, Blocks.air);
               }
            }
         }

         while (itReceivers.hasNext()) {
            IFluidReceiverMK2 con = itReceivers.next();
            if (con instanceof TileEntity) {
               TileEntity tile = (TileEntity)con;
               if (con instanceof IOverpressurable) {
                  ((IOverpressurable)con).explode(this.worldObj, tile.xCoord, tile.yCoord, tile.zCoord);
               } else {
                  this.worldObj.setBlock(tile.xCoord, tile.yCoord, tile.zCoord, Blocks.air);
                  this.worldObj.newExplosion(null, tile.xCoord + 0.5, tile.yCoord + 0.5, tile.zCoord + 0.5, 5.0F, false, false);
               }
            }
         }
      }

      int smallDim = Math.min(maxX - minX, maxZ - minZ);
      int avgX = minX + (maxX - minX) / 2;
      int avgZ = minZ + (maxZ - minZ) / 2;
      NBTTagCompound data = new NBTTagCompound();
      data.setString("type", "rbmkmush");
      data.setFloat("scale", smallDim);
      PacketThreading.createAllAroundThreadedPacket(
         new AuxParticlePacketNT(data, avgX + 0.5, this.yCoord + 1, avgZ + 0.5),
         new TargetPoint(this.worldObj.provider.dimensionId, avgX + 0.5, this.yCoord + 1, avgZ + 0.5, 250.0)
      );
      MainRegistry.proxy.effectNT(data);
      this.worldObj.playSoundEffect(avgX + 0.5, this.yCoord + 1, avgZ + 0.5, "hbm:block.rbmk_explosion", 50.0F, 1.0F);

      for (EntityPlayer player : this.worldObj
         .getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5)
               .expand(50.0, 50.0, 50.0)
         )) {
         player.triggerAchievement(MainRegistry.achRBMKBoom);
      }

      if (RBMKBase.digamma) {
         EntitySpear spear = new EntitySpear(this.worldObj);
         spear.posX = avgX + 0.5;
         spear.posZ = avgZ + 0.5;
         spear.posY = this.yCoord + 100;
         this.worldObj.spawnEntityInWorld(spear);
      }

      RBMKBase.dropLids = true;
      RBMKBase.digamma = false;
      columns.clear();
      pipes.clear();
   }

   private void getFF(int x, int y, int z) {
      TileEntity te = Compat.getTileStandard(this.worldObj, x, y, z);
      if (te instanceof TileEntityRBMKBase) {
         TileEntityRBMKBase rbmk = (TileEntityRBMKBase)te;
         if (!columns.contains(rbmk)) {
            columns.add(rbmk);
            this.getFF(x + 1, y, z);
            this.getFF(x - 1, y, z);
            this.getFF(x, y, z + 1);
            this.getFF(x, y, z - 1);
         }
      }
   }

   public boolean isModerated() {
      return false;
   }

   public abstract TileEntityRBMKConsole.ColumnType getConsoleType();

   public NBTTagCompound getNBTForConsole() {
      return null;
   }

   public static List<String> getFancyStats(NBTTagCompound nbt) {
      return null;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 17, this.zCoord + 1);
   }

   public TilePort.PortDef[] getPortsNoLoader() {
      if (this.portShapeNoLoader == null) {
         this.portShapeNoLoader = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord, this.yCoord + RBMKDials.getColumnHeight(this.worldObj), this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, Library.NEG_Y)
         };
      }

      return this.portShapeNoLoader;
   }

   public TilePort.PortDef[] getPortsCloseLoader() {
      if (this.portShapeCloseLoader == null) {
         this.portShapeCloseLoader = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord, this.yCoord + RBMKDials.getColumnHeight(this.worldObj), this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord - 1, this.zCoord, ForgeDirection.VALID_DIRECTIONS)
         };
      }

      return this.portShapeCloseLoader;
   }

   public TilePort.PortDef[] getPortsClassicLoader() {
      if (this.portShapeClassicLoader == null) {
         this.portShapeClassicLoader = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord, this.yCoord + RBMKDials.getColumnHeight(this.worldObj), this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord - 2, this.zCoord, ForgeDirection.VALID_DIRECTIONS)
         };
      }

      return this.portShapeClassicLoader;
   }
}
