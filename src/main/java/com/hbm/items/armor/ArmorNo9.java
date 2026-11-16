package com.hbm.items.armor;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.lib.Library;
import com.hbm.render.model.ModelNo9;
import com.hbm.util.Tuple;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class ArmorNo9 extends ArmorModel implements IAttackHandler, IDamageHandler {
   protected ModelNo9 model;
   public static Set<BlockPos> breadcrumb = new HashSet<>();
   public static HashMap<World, Long> lastChecks = new HashMap<>();
   public static HashMap<Tuple.Pair<World, BlockPos>, Long> lightCheck = new HashMap<>();

   public ArmorNo9(ArmorMaterial armorMaterial, int armorType) {
      super(armorMaterial, armorType);
      this.setMaxDamage(0);
   }

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.BLUE + "+0.5 DT");
      list.add(EnumChatFormatting.YELLOW + "Lets you breathe coal, neat!");
   }

   @Override
   public void handleDamage(LivingHurtEvent event, ItemStack stack) {
      if (!event.source.isUnblockable()) {
         event.ammount -= 0.5F;
         if (event.ammount < 0.0F) {
            event.ammount = 0.0F;
         }
      }
   }

   @Override
   public void handleAttack(LivingAttackEvent event, ItemStack armor) {
      if (!event.source.isUnblockable()) {
         if (event.ammount <= 0.5F) {
            event.setCanceled(true);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this.model == null) {
         this.model = new ModelNo9(0);
      }

      return this.model;
   }

   public void onArmorTick(World world, EntityPlayer player, ItemStack armor) {
      if (!world.isRemote) {
         if (!armor.hasTagCompound()) {
            armor.stackTagCompound = new NBTTagCompound();
         }

         boolean turnOn = HbmPlayerProps.getData(player).enableHUD;
         boolean wasOn = armor.getTagCompound().getBoolean("isOn");
         if (turnOn && !wasOn) {
            world.playSoundAtEntity(player, "fire.ignite", 1.0F, 1.5F);
         }

         if (!turnOn && wasOn) {
            world.playSoundAtEntity(player, "random.fizz", 0.5F, 2.0F);
         }

         armor.getTagCompound().setBoolean("isOn", turnOn);
         if (HbmLivingProps.getBlackLung(player) > 129600.0) {
            HbmLivingProps.setBlackLung(player, 129600);
         }

         if (HbmLivingProps.getBlackLung(player) >= 36000.0) {
            HbmLivingProps.setBlackLung(player, HbmLivingProps.getBlackLung(player) - 1);
         }
      }

      if (world.isRemote && world.getTotalWorldTime() % 2L == 0L && armor.hasTagCompound() && armor.getTagCompound().getBoolean("isOn")) {
         checkLights(world, false);
         float range = 50.0F;
         MovingObjectPosition mop = Library.rayTrace(player, range, 0.0F, false, true, false);
         if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
            Vec3 look = Vec3.createVectorHelper(
               player.posX - mop.hitVec.xCoord, player.posY + player.getEyeHeight() - mop.hitVec.yCoord, player.posZ - mop.hitVec.zCoord
            );
            ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
            int level = Math.min(15, (int)(25.0 - look.lengthVector() * 25.0 / range));
            lightUpRecursively(world, mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ, level);
            breadcrumb.clear();
         }
      }
   }

   public static void lightUpRecursively(World world, int x, int y, int z, int light) {
      if (light > 0) {
         BlockPos pos = new BlockPos(x, y, z);
         if (!breadcrumb.contains(pos)) {
            breadcrumb.add(pos);
            int existingLight = world.getSavedLightValue(EnumSkyBlock.Block, x, y, z);
            int occupancy = world.getBlockLightOpacity(x, y, z);
            if (occupancy < 255) {
               int newLight = Math.min(15, Math.max(existingLight, light));
               world.setLightValue(EnumSkyBlock.Block, x, y, z, newLight);
               lightCheck.put(new Tuple.Pair<>(world, pos), world.getTotalWorldTime() + 5L);
               lightUpRecursively(world, x + 1, y, z, light - 1);
               lightUpRecursively(world, x - 1, y, z, light - 1);
               lightUpRecursively(world, x, y + 1, z, light - 1);
               lightUpRecursively(world, x, y - 1, z, light - 1);
               lightUpRecursively(world, x, y, z + 1, light - 1);
               lightUpRecursively(world, x, y, z - 1, light - 1);
            }
         }
      }
   }

   public static void checkLights(World world, boolean force) {
      Iterator it = lightCheck.entrySet().iterator();

      while (it.hasNext()) {
         Entry<Tuple.Pair<World, BlockPos>, Long> entry = (Entry<Tuple.Pair<World, BlockPos>, Long>)it.next();
         if (entry.getKey().getKey() == world && (world.getTotalWorldTime() > entry.getValue() || force)) {
            BlockPos pos = entry.getKey().getValue();
            world.updateLightByType(EnumSkyBlock.Block, pos.getX(), pos.getY(), pos.getZ());
            it.remove();
         }
      }

      lastChecks.put(world, world.getTotalWorldTime());
   }

   public static void updateWorldHook(World world) {
      if (world != null && world.isRemote) {
         Long last = lastChecks.get(world);
         if (last != null && last < world.getTotalWorldTime() + 15L) {
            checkLights(world, false);
         }
      }
   }
}
