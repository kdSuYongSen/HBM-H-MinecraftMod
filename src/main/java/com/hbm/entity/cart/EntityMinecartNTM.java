package com.hbm.entity.cart;

import com.hbm.items.tool.ItemModMinecart;
import com.hbm.render.entity.item.RenderNeoCart;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public abstract class EntityMinecartNTM extends EntityMinecart {
   public static final int cart_base_id = 23;

   public EntityMinecartNTM(World p_i1712_1_) {
      super(p_i1712_1_);
   }

   public EntityMinecartNTM(World world, double x, double y, double z, ItemModMinecart.EnumCartBase type) {
      super(world, x, y, z);
      this.setBase(type);
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(23, new Integer(0));
   }

   public void setBase(ItemModMinecart.EnumCartBase type) {
      this.dataWatcher.updateObject(23, type.ordinal());
   }

   public ItemModMinecart.EnumCartBase getBase() {
      return ItemModMinecart.EnumCartBase.values()[this.dataWatcher.getWatchableObjectInt(23)];
   }

   public int getMinecartType() {
      return -1;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public AxisAlignedBB getCollisionBox(Entity entity) {
      return entity.boundingBox;
   }

   public AxisAlignedBB getBoundingBox() {
      return this.boundingBox;
   }

   public void killMinecart(DamageSource p_94095_1_) {
      this.setDead();
      ItemStack itemstack = this.getCartItem();
      if (this.func_95999_t() != null) {
         itemstack.setStackDisplayName(this.func_95999_t());
      }

      this.entityDropItem(itemstack, 0.0F);
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("base", this.dataWatcher.getWatchableObjectInt(23));
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.dataWatcher.updateObject(23, nbt.getInteger("base"));
   }

   @SideOnly(Side.CLIENT)
   public void renderSpecialContent(RenderNeoCart renderer) {
   }
}
