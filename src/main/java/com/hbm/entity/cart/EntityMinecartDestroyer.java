package com.hbm.entity.cart;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.container.ContainerCartDestroyer;
import com.hbm.inventory.gui.GUICartDestroyer;
import com.hbm.items.tool.ItemModMinecart;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.render.entity.item.RenderNeoCart;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.minecart.MinecartInteractEvent;

public class EntityMinecartDestroyer extends EntityMinecartContainerBase implements IGUIProvider {
   public EntityMinecartDestroyer(World world) {
      super(world);
   }

   public EntityMinecartDestroyer(World world, double x, double y, double z, ItemModMinecart.EnumCartBase type) {
      super(world, x, y, z, type);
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
      return ModBlocks.machine_shredder;
   }

   public int getSizeInventory() {
      return 18;
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return false;
   }

   @Override
   public boolean canBeCollidedWith() {
      return true;
   }

   @Override
   public AxisAlignedBB getCollisionBox(Entity entity) {
      return entity.boundingBox;
   }

   @Override
   public AxisAlignedBB getBoundingBox() {
      return this.boundingBox;
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote && this.ticksExisted % 5 == 0) {
         List<EntityItem> items = this.worldObj
            .getEntitiesWithinAABB(
               EntityItem.class,
               AxisAlignedBB.getBoundingBox(this.posX - 2.5, this.posY - 1.5, this.posZ - 2.5, this.posX + 2.5, this.posY + 2.0, this.posZ + 2.5)
            );
         boolean sound = false;

         label53:
         for (EntityItem item : items) {
            ItemStack stack = item.getEntityItem();

            for (int i = 0; i < 9; i++) {
               ItemStack match = this.slots[i];
               if (match != null && match.getItem() == stack.getItem() && match.getItemDamage() == stack.getItemDamage()) {
                  item.setDead();
                  sound = true;
                  continue label53;
               }
            }

            for (int ix = 9; ix < 18; ix++) {
               ItemStack match = this.slots[ix];
               if (match != null && match.getItem() == stack.getItem()) {
                  item.setDead();
                  sound = true;
                  break;
               }
            }
         }

         if (sound) {
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "mob.zombie.woodbreak", 0.5F, 0.5F + this.worldObj.rand.nextFloat() * 0.2F);
         }
      }

      if (this.worldObj.isRemote && this.ticksExisted % 5 == 0) {
         this.worldObj.spawnParticle("smoke", this.posX, this.posY + 0.75, this.posZ, 0.0, 0.01, 0.0);
      }
   }

   public ItemStack getCartItem() {
      return ItemModMinecart.createCartItem(this.getBase(), ItemModMinecart.EnumMinecart.DESTROYER);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void renderSpecialContent(RenderNeoCart renderer) {
      renderer.bindTexture(ResourceManager.cart_destroyer_tex);
      ResourceManager.cart_destroyer.renderAll();
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCartDestroyer(player.inventory, (EntityMinecartDestroyer)player.worldObj.getEntityByID(x));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICartDestroyer(player.inventory, (EntityMinecartDestroyer)player.worldObj.getEntityByID(x));
   }
}
