package com.hbm.tileentity.machine;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.container.ContainerAshpit;
import com.hbm.inventory.gui.GUIAshpit;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileEntityAshpit extends TileEntityMachineBase implements IGUIProvider, IConfigurableMachine {
   private int playersUsing = 0;
   public float doorAngle = 0.0F;
   public float prevDoorAngle = 0.0F;
   public boolean isFull;
   public int ashLevelWood;
   public int ashLevelCoal;
   public int ashLevelMisc;
   public int ashLevelFly;
   public int ashLevelSoot;
   public static int thresholdWood = 2000;
   public static int thresholdCoal = 2000;
   public static int thresholdMisc = 2000;
   public static int thresholdFly = 2000;
   public static int thresholdSoot = 8000;
   AxisAlignedBB bb = null;

   public TileEntityAshpit() {
      super(5);
   }

   @Override
   public String getConfigName() {
      return "ashpit";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      thresholdWood = IConfigurableMachine.grab(obj, "I:thresholdWood", thresholdWood);
      thresholdCoal = IConfigurableMachine.grab(obj, "I:thresholdCoal", thresholdCoal);
      thresholdMisc = IConfigurableMachine.grab(obj, "I:thresholdMisc", thresholdMisc);
      thresholdFly = IConfigurableMachine.grab(obj, "I:thresholdFly", thresholdFly);
      thresholdSoot = IConfigurableMachine.grab(obj, "I:thresholdSoot", thresholdSoot);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:thresholdWood").value(thresholdWood);
      writer.name("I:thresholdCoal").value(thresholdCoal);
      writer.name("I:thresholdMisc").value(thresholdMisc);
      writer.name("I:thresholdFly").value(thresholdFly);
      writer.name("I:thresholdSoot").value(thresholdSoot);
   }

   @Override
   public void openInventory() {
      if (!this.worldObj.isRemote) {
         this.playersUsing++;
      }
   }

   @Override
   public void closeInventory() {
      if (!this.worldObj.isRemote) {
         this.playersUsing--;
      }
   }

   @Override
   public String getName() {
      return "container.ashpit";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.processAsh(this.ashLevelWood, ItemEnums.EnumAshType.WOOD, thresholdWood)) {
            this.ashLevelWood = this.ashLevelWood - thresholdWood;
         }

         if (this.processAsh(this.ashLevelCoal, ItemEnums.EnumAshType.COAL, thresholdCoal)) {
            this.ashLevelCoal = this.ashLevelCoal - thresholdCoal;
         }

         if (this.processAsh(this.ashLevelMisc, ItemEnums.EnumAshType.MISC, thresholdMisc)) {
            this.ashLevelMisc = this.ashLevelMisc - thresholdMisc;
         }

         if (this.processAsh(this.ashLevelFly, ItemEnums.EnumAshType.FLY, thresholdFly)) {
            this.ashLevelFly = this.ashLevelFly - thresholdFly;
         }

         if (this.processAsh(this.ashLevelSoot, ItemEnums.EnumAshType.SOOT, thresholdSoot)) {
            this.ashLevelSoot = this.ashLevelSoot - thresholdSoot;
         }

         this.isFull = false;

         for (int i = 0; i < 5; i++) {
            if (this.slots[i] != null) {
               this.isFull = true;
            }
         }

         this.networkPackNT(50);
      } else {
         this.prevDoorAngle = this.doorAngle;
         float swingSpeed = this.doorAngle / 10.0F + 3.0F;
         if (this.playersUsing > 0) {
            this.doorAngle += swingSpeed;
         } else {
            this.doorAngle -= swingSpeed;
         }

         this.doorAngle = MathHelper.clamp_float(this.doorAngle, 0.0F, 135.0F);
      }
   }

   protected boolean processAsh(int level, ItemEnums.EnumAshType type, int threshold) {
      if (level >= threshold) {
         for (int i = 0; i < 5; i++) {
            if (this.slots[i] == null) {
               this.slots[i] = OreDictManager.DictFrame.fromOne(ModItems.powder_ash, type);
               this.ashLevelWood -= threshold;
               return true;
            }

            if (this.slots[i].stackSize < this.slots[i].getMaxStackSize()
               && this.slots[i].getItem() == ModItems.powder_ash
               && this.slots[i].getItemDamage() == type.ordinal()) {
               this.slots[i].stackSize++;
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.playersUsing);
      buf.writeBoolean(this.isFull);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.playersUsing = buf.readInt();
      this.isFull = buf.readBoolean();
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int meta) {
      return new int[]{0, 1, 2, 3, 4};
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return true;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.ashLevelWood = nbt.getInteger("ashLevelWood");
      this.ashLevelCoal = nbt.getInteger("ashLevelCoal");
      this.ashLevelMisc = nbt.getInteger("ashLevelMisc");
      this.ashLevelFly = nbt.getInteger("ashLevelFly");
      this.ashLevelSoot = nbt.getInteger("ashLevelSoot");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("ashLevelWood", this.ashLevelWood);
      nbt.setInteger("ashLevelCoal", this.ashLevelCoal);
      nbt.setInteger("ashLevelMisc", this.ashLevelMisc);
      nbt.setInteger("ashLevelFly", this.ashLevelFly);
      nbt.setInteger("ashLevelSoot", this.ashLevelSoot);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 1, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerAshpit(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIAshpit(player.inventory, this);
   }
}
