package com.hbm.tileentity.network;

import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerDroneRequester;
import com.hbm.inventory.gui.GUIDroneRequester;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.IControlReceiverFilter;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityDroneRequester extends TileEntityRequestNetworkContainer implements IGUIProvider, IControlReceiverFilter {
   public ModulePatternMatcher matcher = new ModulePatternMatcher(9);

   public TileEntityDroneRequester() {
      super(18);
   }

   @Override
   public String getName() {
      return "container.droneRequester";
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         this.networkPackNT(15);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      this.matcher.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.matcher.deserialize(buf);
   }

   @Override
   public void nextMode(int i) {
      this.matcher.nextMode(this.worldObj, this.slots[i], i);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{9, 10, 11, 12, 13, 14, 15, 16, 17};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return false;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack stack, int j) {
      return true;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.matcher.readFromNBT(nbt);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.matcher.writeToNBT(nbt);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerDroneRequester(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIDroneRequester(player.inventory, this);
   }

   @Override
   public RequestNetwork.PathNode createNode(BlockPos pos) {
      List<RecipesCommon.AStack> request = new ArrayList<>();

      for (int i = 0; i < 9; i++) {
         ItemStack filter = this.slots[i];
         ItemStack stock = this.slots[i + 9];
         if (filter != null) {
            String mode = this.matcher.modes[i];
            RecipesCommon.AStack aStack = null;
            if ("exact".equals(mode)) {
               aStack = new RecipesCommon.ComparableStack(filter).makeSingular();
            } else if ("wildcard".equals(mode)) {
               aStack = new RecipesCommon.ComparableStack(filter.getItem(), 1, 32767);
            } else if (mode != null) {
               aStack = new RecipesCommon.OreDictStack(mode);
            }

            if (aStack != null && (stock == null || !this.matcher.isValidForFilter(filter, i, stock))) {
               request.add(aStack);
            }
         }
      }

      return new RequestNetwork.RequestNode(pos, this.reachableNodes, request);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public int[] getFilterSlots() {
      return new int[]{0, 9};
   }
}
