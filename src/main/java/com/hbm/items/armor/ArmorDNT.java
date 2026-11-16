package com.hbm.items.armor;

import com.google.common.collect.Multimap;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.model.ModelArmorDNT;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.util.ArmorUtil;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.lwjgl.opengl.GL11;

public class ArmorDNT extends ArmorFSBPowered implements IItemRendererProvider {
   @SideOnly(Side.CLIENT)
   ModelArmorDNT[] models;
   private static final UUID speed = UUID.fromString("6ab858ba-d712-485c-bae9-e5e765fc555a");

   public ArmorDNT(ArmorMaterial material, int slot, String texture, long maxPower, long chargeRate, long consumption, long drain) {
      super(material, slot, texture, maxPower, chargeRate, consumption, drain);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this.models == null) {
         this.models = new ModelArmorDNT[4];

         for (int i = 0; i < 4; i++) {
            this.models[i] = new ModelArmorDNT(i);
         }
      }

      return this.models[armorSlot];
   }

   @Override
   public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
      super.onArmorTick(world, player, stack);
      if (this == ModItems.dns_plate) {
         HbmPlayerProps props = HbmPlayerProps.getData(player);
         Multimap multimap = super.getAttributeModifiers(stack);
         multimap.put(SharedMonsterAttributes.movementSpeed.getAttributeUnlocalizedName(), new AttributeModifier(speed, "DNT SPEED", 0.25, 0));
         player.getAttributeMap().removeAttributeModifiers(multimap);
         if (player.isSprinting()) {
            player.getAttributeMap().applyAttributeModifiers(multimap);
         }

         if (!world.isRemote && hasFSBArmor(player) && (props.isJetpackActive() || !player.onGround && !player.isSneaking() && props.enableBackpack)) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "jetpack_dns");
            data.setInteger("player", player.getEntityId());
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, player.posX, player.posY, player.posZ),
               new TargetPoint(world.provider.dimensionId, player.posX, player.posY, player.posZ, 100.0)
            );
         }

         if (hasFSBArmor(player)) {
            ArmorUtil.resetFlightTime(player);
            if (props.isJetpackActive()) {
               if (player.motionY < 0.6) {
                  player.motionY += 0.2;
               }

               player.fallDistance = 0.0F;
               world.playSoundEffect(player.posX, player.posY, player.posZ, "hbm:weapon.immolatorShoot", 0.125F, 1.5F);
            } else if (!player.isSneaking() && !player.onGround && props.enableBackpack) {
               player.fallDistance = 0.0F;
               if (player.motionY < -1.0) {
                  player.motionY += 0.4;
               } else if (player.motionY < -0.1) {
                  player.motionY += 0.2;
               } else if (player.motionY < 0.0) {
                  player.motionY = 0.0;
               }

               player.motionX *= 1.05;
               player.motionZ *= 1.05;
               if (player.moveForward != 0.0F) {
                  player.motionX = player.motionX + player.getLookVec().xCoord * 0.25 * player.moveForward;
                  player.motionZ = player.motionZ + player.getLookVec().zCoord * 0.25 * player.moveForward;
               }

               world.playSoundEffect(player.posX, player.posY, player.posZ, "hbm:weapon.immolatorShoot", 0.125F, 1.5F);
            }

            if (player.isSneaking() && !player.onGround) {
               player.motionY -= 0.1;
            }
         }
      }
   }

   @Override
   public void handleAttack(LivingAttackEvent event) {
      EntityLivingBase e = event.entityLiving;
      if (e instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)e;
         if (ArmorFSB.hasFSBArmor(player)) {
            if (event.source.isExplosion()) {
               return;
            }

            HbmPlayerProps.plink(player, "random.break", 0.5F, 1.0F + e.getRNG().nextFloat() * 0.5F);
            event.setCanceled(true);
         }
      }
   }

   @Override
   public void handleHurt(LivingHurtEvent event) {
      EntityLivingBase e = event.entityLiving;
      if (e instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)e;
         if (ArmorFSB.hasFSBArmor(player)) {
            if (event.source.isExplosion()) {
               event.ammount *= 0.001F;
               return;
            }

            event.ammount = 0.0F;
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      list.add("Charge: " + BobMathUtil.getShortNumber(this.getCharge(stack)) + " / " + BobMathUtil.getShortNumber(this.getMaxCharge(stack)));
      list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("armor.fullSetBonus"));
      if (!this.effects.isEmpty()) {
         for (PotionEffect effect : this.effects) {
            list.add(EnumChatFormatting.AQUA + "  " + I18nUtil.format(Potion.potionTypes[effect.getPotionID()].getName()));
         }
      }

      list.add(EnumChatFormatting.RED + "  " + I18nUtil.resolveKey("armor.vats"));
      list.add(EnumChatFormatting.RED + "  " + I18nUtil.resolveKey("armor.thermal"));
      list.add(EnumChatFormatting.RED + "  " + I18nUtil.resolveKey("armor.hardLanding"));
      list.add(EnumChatFormatting.AQUA + "  " + I18nUtil.resolveKey("armor.rocketBoots"));
      list.add(EnumChatFormatting.AQUA + "  " + I18nUtil.resolveKey("armor.fastFall"));
      list.add(EnumChatFormatting.AQUA + "  " + I18nUtil.resolveKey("armor.sprintBoost"));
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
            if (ArmorDNT.this.armorType == 0) {
               GL11.glTranslated(0.0, -1.0, 0.0);
            }

            ArmorFSB.setupRenderInv();
         }

         @Override
         public void renderNonInv() {
            ArmorFSB.setupRenderNonInv();
         }

         @Override
         public void renderCommon() {
            ArmorFSB.renderStandard(
               ResourceManager.armor_dnt,
               ArmorDNT.this.armorType,
               ResourceManager.dnt_helmet,
               ResourceManager.dnt_chest,
               ResourceManager.dnt_arm,
               ResourceManager.dnt_leg,
               "Head",
               "Body",
               "LeftArm",
               "RightArm",
               "LeftLeg",
               "RightLeg",
               "LeftBoot",
               "RightBoot"
            );
         }
      };
   }
}
