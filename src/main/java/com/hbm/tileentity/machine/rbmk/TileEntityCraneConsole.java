package com.hbm.tileentity.machine.rbmk;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.HbmKeybinds;
import com.hbm.items.machine.ItemRBMKRod;
import com.hbm.tileentity.TileEntityLoadedBase;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashMap;
import java.util.List;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityCraneConsole extends TileEntityLoadedBase implements SimpleComponent, CompatHandler.OCComponent {
   public int centerX;
   public int centerY;
   public int centerZ;
   public int spanF;
   public int spanB;
   public int spanL;
   public int spanR;
   public int height;
   public boolean setUpCrane = false;
   public int craneRotationOffset = 0;
   public double lastTiltFront = 0.0;
   public double lastTiltLeft = 0.0;
   public double tiltFront = 0.0;
   public double tiltLeft = 0.0;
   public double lastPosFront = 0.0;
   public double lastPosLeft = 0.0;
   public double posFront = 0.0;
   public double posLeft = 0.0;
   public double syncFront = 0.0;
   public double syncLeft = 0.0;
   private static final double speed = 0.05;
   private boolean goesDown = false;
   public double lastProgress = 1.0;
   public double progress = 1.0;
   public double syncProgress = 1.0;
   private ItemStack loadedItem;
   private boolean hasLoaded = false;
   public double loadedHeat;
   public double loadedEnrichment;
   private int turnProgress;

   public void updateEntity() {
      if (this.worldObj.isRemote) {
         this.lastTiltFront = this.tiltFront;
         this.lastTiltLeft = this.tiltLeft;
         this.lastPosFront = this.posFront;
         this.lastPosLeft = this.posLeft;
         this.lastProgress = this.progress;
         if (this.turnProgress > 0) {
            this.posFront = this.posFront + (this.syncFront - this.posFront) / this.turnProgress;
            this.posLeft = this.posLeft + (this.syncLeft - this.posLeft) / this.turnProgress;
            this.progress = this.progress + (this.syncProgress - this.progress) / this.turnProgress;
            this.turnProgress--;
         } else {
            this.posFront = this.syncFront;
            this.posLeft = this.syncLeft;
            this.progress = this.syncProgress;
         }
      }

      if (!this.worldObj.isRemote) {
         TileEntityRBMKBase aboveColumn = this.getColumnAtPos();
         if (aboveColumn != null) {
            aboveColumn.craneIndicator = 10;
         }

         if (this.goesDown) {
            if (this.progress > 0.0) {
               this.progress -= 0.04;
            } else {
               this.progress = 0.0;
               this.goesDown = false;
               if (aboveColumn instanceof IRBMKLoadable && this.canTargetInteract((IRBMKLoadable)aboveColumn)) {
                  IRBMKLoadable column = (IRBMKLoadable)aboveColumn;
                  if (column != null) {
                     if (this.loadedItem != null) {
                        column.load(this.loadedItem);
                        this.loadedItem = null;
                     } else {
                        this.loadedItem = column.provideNext();
                        column.unload();
                     }

                     this.markDirty();
                  }
               }
            }
         } else if (this.progress != 1.0) {
            this.progress += 0.04;
            if (this.progress > 1.0) {
               this.progress = 1.0;
            }
         }
      }

      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection side = dir.getRotation(ForgeDirection.UP);
      double minX = this.xCoord + 0.5 - side.offsetX * 1.5;
      double maxX = this.xCoord + 0.5 + side.offsetX * 1.5 + dir.offsetX * 2;
      double minZ = this.zCoord + 0.5 - side.offsetZ * 1.5;
      double maxZ = this.zCoord + 0.5 + side.offsetZ * 1.5 + dir.offsetZ * 2;
      List<EntityPlayer> players = this.worldObj
         .getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB.getBoundingBox(Math.min(minX, maxX), this.yCoord, Math.min(minZ, maxZ), Math.max(minX, maxX), this.yCoord + 2, Math.max(minZ, maxZ))
         );
      this.tiltFront = 0.0;
      this.tiltLeft = 0.0;
      if (players.size() > 0 && !this.isCraneLoading()) {
         EntityPlayer player = players.get(0);
         HbmPlayerProps props = HbmPlayerProps.getData(player);
         boolean up = props.getKeyPressed(HbmKeybinds.EnumKeybind.CRANE_UP);
         boolean down = props.getKeyPressed(HbmKeybinds.EnumKeybind.CRANE_DOWN);
         boolean left = props.getKeyPressed(HbmKeybinds.EnumKeybind.CRANE_LEFT);
         boolean right = props.getKeyPressed(HbmKeybinds.EnumKeybind.CRANE_RIGHT);
         if (up && !down) {
            this.tiltFront = 30.0;
            if (!this.worldObj.isRemote) {
               this.posFront += 0.05;
            }
         }

         if (!up && down) {
            this.tiltFront = -30.0;
            if (!this.worldObj.isRemote) {
               this.posFront -= 0.05;
            }
         }

         if (left && !right) {
            this.tiltLeft = 30.0;
            if (!this.worldObj.isRemote) {
               this.posLeft += 0.05;
            }
         }

         if (!left && right) {
            this.tiltLeft = -30.0;
            if (!this.worldObj.isRemote) {
               this.posLeft -= 0.05;
            }
         }

         if (props.getKeyPressed(HbmKeybinds.EnumKeybind.CRANE_LOAD)) {
            this.goesDown = true;
         }
      }

      this.posFront = MathHelper.clamp_double(this.posFront, -this.spanB, this.spanF);
      this.posLeft = MathHelper.clamp_double(this.posLeft, -this.spanR, this.spanL);
      if (!this.worldObj.isRemote) {
         if (this.loadedItem != null && this.loadedItem.getItem() instanceof ItemRBMKRod) {
            this.loadedHeat = ItemRBMKRod.getHullHeat(this.loadedItem);
            this.loadedEnrichment = ItemRBMKRod.getEnrichment(this.loadedItem);
         } else {
            this.loadedHeat = 0.0;
            this.loadedEnrichment = 0.0;
         }

         this.networkPackNT(250);
      }
   }

   public boolean hasItemLoaded() {
      return !this.worldObj.isRemote ? this.loadedItem != null : this.hasLoaded;
   }

   public boolean isCraneLoading() {
      return this.progress != 1.0;
   }

   public boolean isAboveValidTarget() {
      return this.getLoadableAtPos() != null;
   }

   public boolean canTargetInteract(IRBMKLoadable column) {
      if (column == null) {
         return false;
      } else {
         return this.hasItemLoaded() ? column.canLoad(this.loadedItem) : column.canUnload();
      }
   }

   public TileEntityRBMKBase getColumnAtPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection left = dir.getRotation(ForgeDirection.DOWN);
      int x = (int)Math.floor(this.centerX - dir.offsetX * this.posFront - left.offsetX * this.posLeft + 0.5);
      int y = this.centerY - 1;
      int z = (int)Math.floor(this.centerZ - dir.offsetZ * this.posFront - left.offsetZ * this.posLeft + 0.5);
      Block b = this.worldObj.getBlock(x, y, z);
      if (b instanceof RBMKBase) {
         int[] pos = ((BlockDummyable)b).findCore(this.worldObj, x, y, z);
         if (pos != null) {
            return (TileEntityRBMKBase)this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
         }
      }

      return null;
   }

   public IRBMKLoadable getLoadableAtPos() {
      TileEntityRBMKBase column = this.getColumnAtPos();
      return column instanceof IRBMKLoadable ? (IRBMKLoadable)column : null;
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.setUpCrane);
      if (this.setUpCrane) {
         buf.writeInt(this.craneRotationOffset);
         buf.writeInt(this.centerX);
         buf.writeInt(this.centerY);
         buf.writeInt(this.centerZ);
         buf.writeInt(this.spanF);
         buf.writeInt(this.spanB);
         buf.writeInt(this.spanL);
         buf.writeInt(this.spanR);
         buf.writeInt(this.height);
         buf.writeDouble(this.posFront);
         buf.writeDouble(this.posLeft);
         buf.writeDouble(this.progress);
         buf.writeBoolean(this.hasItemLoaded());
         buf.writeDouble(this.loadedHeat);
         buf.writeDouble(this.loadedEnrichment);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.setUpCrane = buf.readBoolean();
      if (this.setUpCrane) {
         this.craneRotationOffset = buf.readInt();
         this.centerX = buf.readInt();
         this.centerY = buf.readInt();
         this.centerZ = buf.readInt();
         this.spanF = buf.readInt();
         this.spanB = buf.readInt();
         this.spanL = buf.readInt();
         this.spanR = buf.readInt();
         this.height = buf.readInt();
         this.syncFront = buf.readDouble();
         this.syncLeft = buf.readDouble();
         this.syncProgress = buf.readDouble();
         this.hasLoaded = buf.readBoolean();
         this.loadedHeat = buf.readDouble();
         this.loadedEnrichment = buf.readDouble();
      }
   }

   public void setTarget(int x, int y, int z) {
      this.centerX = x;
      this.centerY = y + RBMKDials.getColumnHeight(this.worldObj) + 1;
      this.centerZ = z;
      int girderY = this.centerY + 6;
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
      this.spanF = this.findRoomExtent(x, girderY, z, dir, 16);
      dir = dir.getRotation(ForgeDirection.UP);
      this.spanR = this.findRoomExtent(x, girderY, z, dir, 16);
      dir = dir.getRotation(ForgeDirection.UP);
      this.spanB = this.findRoomExtent(x, girderY, z, dir, 16);
      dir = dir.getRotation(ForgeDirection.UP);
      this.spanL = this.findRoomExtent(x, girderY, z, dir, 16);
      this.height = 7;
      this.setUpCrane = true;
      this.markDirty();
   }

   private int findRoomExtent(int x, int y, int z, ForgeDirection dir, int max) {
      for (int i = 1; i < max; i++) {
         if (!this.worldObj.isAirBlock(x + dir.offsetX * i, y, z + dir.offsetZ * i)) {
            return i - 1;
         }
      }

      return max;
   }

   public void cycleCraneRotation() {
      this.craneRotationOffset = (this.craneRotationOffset + 90) % 360;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.setUpCrane = nbt.getBoolean("crane");
      this.craneRotationOffset = nbt.getInteger("craneRotationOffset");
      this.centerX = nbt.getInteger("centerX");
      this.centerY = nbt.getInteger("centerY");
      this.centerZ = nbt.getInteger("centerZ");
      this.spanF = nbt.getInteger("spanF");
      this.spanB = nbt.getInteger("spanB");
      this.spanL = nbt.getInteger("spanL");
      this.spanR = nbt.getInteger("spanR");
      this.height = nbt.getInteger("height");
      this.posFront = nbt.getDouble("posFront");
      this.posLeft = nbt.getDouble("posLeft");
      NBTTagCompound held = nbt.getCompoundTag("held");
      this.loadedItem = ItemStack.loadItemStackFromNBT(held);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("crane", this.setUpCrane);
      nbt.setInteger("craneRotationOffset", this.craneRotationOffset);
      nbt.setInteger("centerX", this.centerX);
      nbt.setInteger("centerY", this.centerY);
      nbt.setInteger("centerZ", this.centerZ);
      nbt.setInteger("spanF", this.spanF);
      nbt.setInteger("spanB", this.spanB);
      nbt.setInteger("spanL", this.spanL);
      nbt.setInteger("spanR", this.spanR);
      nbt.setInteger("height", this.height);
      nbt.setDouble("posFront", this.posFront);
      nbt.setDouble("posLeft", this.posLeft);
      if (this.loadedItem != null) {
         NBTTagCompound held = new NBTTagCompound();
         this.loadedItem.writeToNBT(held);
         nbt.setTag("held", held);
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_crane";
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] move(Context context, Arguments args) {
      if (this.setUpCrane) {
         String direction = args.checkString(0);
         switch (direction) {
            case "up":
               this.tiltFront = 30.0;
               if (!this.worldObj.isRemote) {
                  this.posFront += 0.05;
               }
               break;
            case "down":
               this.tiltFront = -30.0;
               if (!this.worldObj.isRemote) {
                  this.posFront -= 0.05;
               }
               break;
            case "left":
               this.tiltLeft = 30.0;
               if (!this.worldObj.isRemote) {
                  this.posLeft += 0.05;
               }
               break;
            case "right":
               this.tiltLeft = -30.0;
               if (!this.worldObj.isRemote) {
                  this.posLeft -= 0.05;
               }
         }

         return new Object[0];
      } else {
         return new Object[]{"Crane not found"};
      }
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] load(Context context, Arguments args) {
      if (this.setUpCrane) {
         this.goesDown = true;
         return new Object[0];
      } else {
         return new Object[]{"Crane not found"};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getRodInfo(Context context, Arguments args) {
      LinkedHashMap<String, Object> map = new LinkedHashMap<>();
      if (this.loadedItem != null && this.loadedItem.getItem() instanceof ItemRBMKRod) {
         map.put("coreSkinTemp", ItemRBMKRod.getHullHeat(this.loadedItem));
         map.put("coreTemp", ItemRBMKRod.getCoreHeat(this.loadedItem));
         map.put("enrichment", ItemRBMKRod.getEnrichment(this.loadedItem));
         map.put("xenon", ItemRBMKRod.getPoisonLevel(this.loadedItem));
         map.put("rodName", this.loadedItem.getItem().getUnlocalizedName());
         return new Object[]{map};
      } else {
         return new Object[]{false, "No rod loaded"};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getDepletion(Context context, Arguments args) {
      return this.loadedItem != null && this.loadedItem.getItem() instanceof ItemRBMKRod
         ? new Object[]{ItemRBMKRod.getEnrichment(this.loadedItem)}
         : new Object[]{"N/A"};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getXenonPoison(Context context, Arguments args) {
      return this.loadedItem != null && this.loadedItem.getItem() instanceof ItemRBMKRod
         ? new Object[]{ItemRBMKRod.getPoison(this.loadedItem)}
         : new Object[]{"N/A"};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCranePos(Context context, Arguments args) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection left = dir.getRotation(ForgeDirection.DOWN);
      int x = (int)Math.floor(this.centerX - dir.offsetX * this.posFront - left.offsetX * this.posLeft + 0.5);
      int z = (int)Math.floor(this.centerZ - dir.offsetZ * this.posFront - left.offsetZ * this.posLeft + 0.5);
      return new Object[]{x, z};
   }
}
