package com.hbm.tileentity.machine;

import api.hbm.entity.RadarEntry;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityMachineRadarScreen extends TileEntityLoadedBase implements IBufPacketReceiver {
   public List<RadarEntry> entries = new ArrayList<>();
   public int refX;
   public int refY;
   public int refZ;
   public int range;
   public boolean linked;
   AxisAlignedBB bb = null;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.networkPackNT(100);
         this.entries.clear();
         this.linked = false;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.linked);
      buf.writeInt(this.refX);
      buf.writeInt(this.refY);
      buf.writeInt(this.refZ);
      buf.writeInt(this.range);
      buf.writeInt(this.entries.size());

      for (RadarEntry entry : this.entries) {
         entry.toBytes(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.linked = buf.readBoolean();
      this.refX = buf.readInt();
      this.refY = buf.readInt();
      this.refZ = buf.readInt();
      this.range = buf.readInt();
      int count = buf.readInt();
      this.entries.clear();

      for (int i = 0; i < count; i++) {
         RadarEntry entry = new RadarEntry();
         entry.fromBytes(buf);
         this.entries.add(entry);
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
