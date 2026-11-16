package com.hbm.blocks.fluid;

import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

public class GenericFluidBlock extends BlockFluidClassic {
   @SideOnly(Side.CLIENT)
   public static IIcon stillIcon;
   @SideOnly(Side.CLIENT)
   public static IIcon flowingIcon;
   public Random rand = new Random();
   private String stillName;
   private String flowingName;
   public float damage;
   public DamageSource damageSource;

   public GenericFluidBlock(Fluid fluid, Material material, String still, String flowing) {
      super(fluid, material);
      this.setCreativeTab(null);
      this.stillName = still;
      this.flowingName = flowing;
      this.displacements.put(this, false);
   }

   public GenericFluidBlock setDamage(DamageSource source, float amount) {
      this.damageSource = source;
      this.damage = amount;
      return this;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return side != 0 && side != 1 ? flowingIcon : stillIcon;
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister register) {
      stillIcon = register.registerIcon("hbm:" + this.stillName);
      flowingIcon = register.registerIcon("hbm:" + this.flowingName);
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      if (this.damageSource != null) {
         if (!(entity instanceof EntityItem)) {
            if (entity.motionY < -0.2) {
               entity.motionY *= 0.5;
            }

            if (!world.isRemote) {
               entity.attackEntityFrom(this.damageSource, this.damage);
            }
         } else {
            entity.motionX = 0.0;
            entity.motionY = 0.0;
            entity.motionZ = 0.0;
            if (entity.ticksExisted % 20 == 0 && !world.isRemote) {
               entity.attackEntityFrom(this.damageSource, this.damage * 0.1F);
               if (entity.isDead && ((EntityItem)entity).getEntityItem().getItem() == Items.slime_ball) {
                  for (EntityPlayer player : world.getEntitiesWithinAABB(EntityPlayer.class, entity.boundingBox.expand(10.0, 10.0, 10.0))) {
                     player.triggerAchievement(MainRegistry.achSulfuric);
                  }
               }
            }

            if (entity.ticksExisted % 5 == 0) {
               world.spawnParticle("cloud", entity.posX, entity.posY, entity.posZ, 0.0, 0.0, 0.0);
            }
         }

         if (entity.ticksExisted % 5 == 0) {
            world.playSoundAtEntity(entity, "random.fizz", 0.2F, 1.0F);
         }
      }
   }
}
