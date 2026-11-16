package com.hbm.tileentity.bomb;

import api.hbm.item.IDesignatorItem;
import com.hbm.entity.missile.EntityMissileBaseNT;
import com.hbm.entity.missile.EntityMissileTier4;
import com.hbm.interfaces.IBomb;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerLaunchPadRusted;
import com.hbm.inventory.gui.GUILaunchPadRusted;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.TrackerUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityLaunchPadRusted extends TileEntityMachineBase implements IGUIProvider, IControlReceiver {
   public int prevRedstonePower;
   public int redstonePower;
   public Set<BlockPos> activatedBlocks = new HashSet<>(4);
   public boolean missileLoaded;
   AxisAlignedBB bb = null;

   public TileEntityLaunchPadRusted() {
      super(4);
   }

   @Override
   public String getName() {
      return "container.launchPadRusted";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.redstonePower > 0 && this.prevRedstonePower <= 0) {
            this.launch();
         }

         this.prevRedstonePower = this.redstonePower;
         this.networkPackNT(250);
      } else {
         List<EntityMissileBaseNT> entities = this.worldObj
            .getEntitiesWithinAABB(
               EntityMissileBaseNT.class,
               AxisAlignedBB.getBoundingBox(this.xCoord - 0.5, this.yCoord, this.zCoord - 0.5, this.xCoord + 1.5, this.yCoord + 10, this.zCoord + 1.5)
            );
         if (!entities.isEmpty()) {
            for (int i = 0; i < 15; i++) {
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               if (this.worldObj.rand.nextBoolean()) {
                  dir = dir.getOpposite();
               }

               if (this.worldObj.rand.nextBoolean()) {
                  dir = dir.getRotation(ForgeDirection.UP);
               }

               float moX = (float)(this.worldObj.rand.nextGaussian() * 0.15F + 0.75) * dir.offsetX;
               float moZ = (float)(this.worldObj.rand.nextGaussian() * 0.15F + 0.75) * dir.offsetZ;
               NBTTagCompound data = new NBTTagCompound();
               data.setDouble("posX", this.xCoord + 0.5);
               data.setDouble("posY", this.yCoord + 0.25);
               data.setDouble("posZ", this.zCoord + 0.5);
               data.setString("type", "launchSmoke");
               data.setDouble("moX", moX);
               data.setDouble("moY", 0.0);
               data.setDouble("moZ", moZ);
               MainRegistry.proxy.effectNT(data);
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.missileLoaded);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.missileLoaded = buf.readBoolean();
   }

   public IBomb.BombReturnCode launch() {
      if (this.slots[1] != null
         && this.slots[2] != null
         && this.slots[3] != null
         && this.missileLoaded
         && this.slots[1].getItem() == ModItems.launch_code
         && this.slots[2].getItem() == ModItems.launch_key
         && this.slots[3] != null
         && this.slots[3].getItem() instanceof IDesignatorItem) {
         IDesignatorItem designator = (IDesignatorItem)this.slots[3].getItem();
         if (!designator.isReady(this.worldObj, this.slots[3], this.xCoord, this.yCoord, this.zCoord)) {
            return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
         } else {
            Vec3 coords = designator.getCoords(this.worldObj, this.slots[3], this.xCoord, this.yCoord, this.zCoord);
            int targetX = (int)Math.floor(coords.xCoord);
            int targetZ = (int)Math.floor(coords.zCoord);
            EntityMissileTier4.EntityMissileDoomsdayRusted missile = new EntityMissileTier4.EntityMissileDoomsdayRusted(
               this.worldObj, this.xCoord + 0.5F, this.yCoord + 1.0F, this.zCoord + 0.5F, targetX, targetZ
            );
            this.worldObj.spawnEntityInWorld(missile);
            TrackerUtil.setTrackingRange(this.worldObj, missile, 500);
            this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord, this.zCoord + 0.5, "hbm:weapon.missileTakeOff", 2.0F, 1.0F);
            this.missileLoaded = false;
            this.decrStackSize(1, 1);
            this.markDirty();
            return IBomb.BombReturnCode.LAUNCHED;
         }
      } else {
         return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.missileLoaded = nbt.getBoolean("missileLoaded");
      this.redstonePower = nbt.getInteger("redstonePower");
      this.prevRedstonePower = nbt.getInteger("prevRedstonePower");
      NBTTagCompound activatedBlocks = nbt.getCompoundTag("activatedBlocks");
      this.activatedBlocks.clear();

      for (int i = 0; i < activatedBlocks.func_150296_c().size() / 3; i++) {
         this.activatedBlocks.add(new BlockPos(activatedBlocks.getInteger("x" + i), activatedBlocks.getInteger("y" + i), activatedBlocks.getInteger("z" + i)));
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("missileLoaded", this.missileLoaded);
      nbt.setInteger("redstonePower", this.redstonePower);
      nbt.setInteger("prevRedstonePower", this.prevRedstonePower);
      NBTTagCompound activatedBlocks = new NBTTagCompound();
      int i = 0;

      for (BlockPos p : this.activatedBlocks) {
         activatedBlocks.setInteger("x" + i, p.getX());
         activatedBlocks.setInteger("y" + i, p.getY());
         activatedBlocks.setInteger("z" + i, p.getZ());
         i++;
      }

      nbt.setTag("activatedBlocks", activatedBlocks);
   }

   public void updateRedstonePower(int x, int y, int z) {
      BlockPos pos = new BlockPos(x, y, z);
      boolean powered = this.worldObj.isBlockIndirectlyGettingPowered(x, y, z);
      boolean contained = this.activatedBlocks.contains(pos);
      if (!contained && powered) {
         this.activatedBlocks.add(pos);
         if (this.redstonePower == -1) {
            this.redstonePower = 0;
         }

         this.redstonePower++;
      } else if (contained && !powered) {
         this.activatedBlocks.remove(pos);
         this.redstonePower--;
         if (this.redstonePower == 0) {
            this.redstonePower = -1;
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 15, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerLaunchPadRusted(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUILaunchPadRusted(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("release") && this.missileLoaded && this.slots[0] == null) {
         this.missileLoaded = false;
         this.slots[0] = new ItemStack(ModItems.missile_doomsday_rusted);
         this.markDirty();
      }
   }
}
