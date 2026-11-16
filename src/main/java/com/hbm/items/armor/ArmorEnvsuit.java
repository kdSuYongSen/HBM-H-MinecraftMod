package com.hbm.items.armor;

import com.google.common.collect.Multimap;
import com.hbm.handler.ArmorModHandler;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.model.ModelArmorEnvsuit;
import com.hbm.render.tileentity.IItemRendererProvider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class ArmorEnvsuit extends ArmorFSBPowered implements IItemRendererProvider {
   @SideOnly(Side.CLIENT)
   ModelArmorEnvsuit[] models;
   private static final UUID speed = UUID.fromString("6ab858ba-d712-485c-bae9-e5e765fc555a");

   public ArmorEnvsuit(ArmorMaterial material, int slot, String texture, long maxPower, long chargeRate, long consumption, long drain) {
      super(material, slot, texture, maxPower, chargeRate, consumption, drain);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this.models == null) {
         this.models = new ModelArmorEnvsuit[4];

         for (int i = 0; i < 4; i++) {
            this.models[i] = new ModelArmorEnvsuit(i);
         }
      }

      return this.models[armorSlot];
   }

   @Override
   public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
      super.onArmorTick(world, player, stack);
      if (this == ModItems.envsuit_plate) {
         Multimap multimap = super.getAttributeModifiers(stack);
         multimap.put(SharedMonsterAttributes.movementSpeed.getAttributeUnlocalizedName(), new AttributeModifier(speed, "SQUIRREL SPEED", 0.1, 0));
         player.getAttributeMap().removeAttributeModifiers(multimap);
         if (hasFSBArmor(player)) {
            if (player.isSprinting()) {
               player.getAttributeMap().applyAttributeModifiers(multimap);
            }

            if (player.isInWater()) {
               if (!world.isRemote) {
                  player.setAir(300);
                  player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 300, 0));
               }

               double mo = 0.1 * player.moveForward;
               Vec3 vec = player.getLookVec();
               vec.xCoord *= mo;
               vec.yCoord *= mo;
               vec.zCoord *= mo;
               player.motionX = player.motionX + vec.xCoord;
               player.motionY = player.motionY + vec.yCoord;
               player.motionZ = player.motionZ + vec.zCoord;
            } else {
               boolean canRemoveNightVision = true;
               ItemStack helmet = player.inventory.armorInventory[3];
               ItemStack helmetMod = ArmorModHandler.pryMod(helmet, 0);
               if (helmetMod != null && helmetMod.getItem() instanceof ItemModNightVision) {
                  canRemoveNightVision = false;
               }

               if (!world.isRemote && canRemoveNightVision) {
                  player.removePotionEffect(Potion.nightVision.id);
               }
            }
         }
      }
   }

   @Override
   public Item getItemForRenderer() {
      return this;
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            ArmorFSB.setupRenderInv();
         }

         @Override
         public void renderNonInv() {
            ArmorFSB.setupRenderNonInv();
         }

         @Override
         public void renderCommon() {
            if (ArmorEnvsuit.this.armorType == 0) {
               GL11.glScaled(0.3125, 0.3125, 0.3125);
               GL11.glTranslated(0.0, 1.0, 0.0);
               Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.envsuit_helmet);
               ResourceManager.armor_envsuit.renderPart("Helmet");
               GL11.glDisable(2896);
               GL11.glDisable(3553);
               GL11.glColor3f(1.0F, 1.0F, 0.8F);
               ResourceManager.armor_envsuit.renderPart("Lamps");
               GL11.glColor3f(1.0F, 1.0F, 1.0F);
               GL11.glEnable(3553);
               GL11.glEnable(2896);
            } else {
               ArmorFSB.renderStandard(
                  ResourceManager.armor_envsuit,
                  ArmorEnvsuit.this.armorType,
                  ResourceManager.envsuit_helmet,
                  ResourceManager.envsuit_chest,
                  ResourceManager.envsuit_arm,
                  ResourceManager.envsuit_leg,
                  "Helmet,Lamps",
                  "Chest",
                  "LeftArm",
                  "RightArm",
                  "LeftLeg",
                  "RightLeg",
                  "LeftFoot",
                  "RightFoot"
               );
            }
         }
      };
   }
}
