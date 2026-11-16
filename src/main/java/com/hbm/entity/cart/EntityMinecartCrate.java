package com.hbm.entity.cart;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.container.ContainerCrateSteel;
import com.hbm.inventory.gui.GUICrateSteel;
import com.hbm.items.tool.ItemModMinecart;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.minecart.MinecartInteractEvent;

public class EntityMinecartCrate extends EntityMinecartContainerBase implements IGUIProvider {
   public EntityMinecartCrate(World world) {
      super(world);
   }

   public EntityMinecartCrate(World world, double x, double y, double z, ItemModMinecart.EnumCartBase type, ItemStack stack) {
      super(world, x, y, z, type);
      if (stack.hasTagCompound()) {
         for (int i = 0; i < this.getSizeInventory(); i++) {
            this.setInventorySlotContents(i, ItemStack.loadItemStackFromNBT(stack.stackTagCompound.getCompoundTag("slot" + i)));
         }
      }
   }

   public boolean interactFirst(EntityPlayer player) {
      if (MinecraftForge.EVENT_BUS.post(new MinecartInteractEvent(this, player))) {
         return true;
      } else {
         if (!this.worldObj.isRemote) {
            FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, this.worldObj, this.getEntityId(), 0, 0);
         }

         return true;
      }
   }

   public Block func_145817_o() {
      return ModBlocks.crate_steel;
   }

   public int getSizeInventory() {
      return 54;
   }

   @Override
   public void killMinecart(DamageSource p_94095_1_) {
      this.setDead();
      ItemStack itemstack = ItemModMinecart.createCartItem(ItemModMinecart.EnumCartBase.VANILLA, ItemModMinecart.EnumMinecart.CRATE);
      NBTTagCompound nbt = new NBTTagCompound();

      for (int i = 0; i < this.getSizeInventory(); i++) {
         ItemStack stack = this.getStackInSlot(i);
         if (stack != null) {
            NBTTagCompound slot = new NBTTagCompound();
            stack.writeToNBT(slot);
            nbt.setTag("slot" + i, slot);
         }
      }

      if (!nbt.hasNoTags()) {
         itemstack.stackTagCompound = nbt;
      }

      if (this.func_95999_t() != null) {
         itemstack.setStackDisplayName(this.func_95999_t());
      }

      try {
         byte[] abyte = CompressedStreamTools.compress(nbt);
         if (abyte.length > 6000) {
            this.worldObj.newExplosion(this, this.posX, this.posY, this.posZ, 2.0F, true, true);
            this.entityDropItem(ItemModMinecart.createCartItem(ItemModMinecart.EnumCartBase.VANILLA, ItemModMinecart.EnumMinecart.CRATE), 0.0F);
         }
      } catch (IOException var7) {
      }

      this.entityDropItem(itemstack, 0.0F);
   }

   public ItemStack getCartItem() {
      return ItemModMinecart.createCartItem(ItemModMinecart.EnumCartBase.VANILLA, ItemModMinecart.EnumMinecart.CRATE);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCrateSteel(player.inventory, (EntityMinecartCrate)player.worldObj.getEntityByID(x));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICrateSteel(player.inventory, (EntityMinecartCrate)player.worldObj.getEntityByID(x));
   }
}
