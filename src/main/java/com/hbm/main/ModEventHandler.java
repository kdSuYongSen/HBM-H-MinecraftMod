package com.hbm.main;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.hbm.blocks.IStepTickReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockAshes;
import com.hbm.blocks.generic.BlockPedestal;
import com.hbm.config.GeneralConfig;
import com.hbm.config.MobConfig;
import com.hbm.config.RadiationConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.mob.EntityCreeperTainted;
import com.hbm.entity.mob.EntityCyberCrab;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBurningFOEQ;
import com.hbm.entity.train.EntityRailCarBase;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.ArmorModHandler;
import com.hbm.handler.BobmazonOfferFactory;
import com.hbm.handler.BossSpawnHandler;
import com.hbm.handler.EntityEffectHandler;
import com.hbm.handler.HTTPHandler;
import com.hbm.handler.HbmKeybinds;
import com.hbm.handler.neutron.NeutronNodeWorld;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.hazard.HazardSystem;
import com.hbm.interfaces.IBomb;
import com.hbm.interfaces.Spaghetti;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.IEquipReceiver;
import com.hbm.items.ModItems;
import com.hbm.items.armor.ArmorFSB;
import com.hbm.items.armor.IAttackHandler;
import com.hbm.items.armor.IDamageHandler;
import com.hbm.items.armor.ItemArmorMod;
import com.hbm.items.armor.ItemModDefuser;
import com.hbm.items.armor.ItemModRevive;
import com.hbm.items.armor.ItemModShackles;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.factory.XFactory12ga;
import com.hbm.lib.ModDamageSource;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PermaSyncPacket;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.packet.toclient.SerializableRecipePacket;
import com.hbm.particle.helper.BlackPowderCreator;
import com.hbm.potion.HbmPotion;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.SatelliteBase;
import com.hbm.saveddata.satellites.SatelliteDetector;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.tileentity.machine.TileEntityMachineRadarNT;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.tileentity.network.RequestNetwork;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.AchievementHandler;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorUtil;
import com.hbm.util.InventoryUtil;
import com.hbm.util.MobUtil;
import com.hbm.util.ShadyUtil;
import com.hbm.util.WeightedRandomObject;
import com.hbm.world.generator.TimedGenerator;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemCraftedEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemPickupEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemSmeltedEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.PooledByteBufAllocator;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.command.CommandGameRule;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent.Action;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.FoodStats;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityEvent.EnteringChunk;
import net.minecraftforge.event.entity.EntityEvent.EntityConstructing;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.AnvilRepairEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerFlyableFallEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent.Finish;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.logging.log4j.Level;

@Spaghetti("fuck")
public class ModEventHandler {
   private static Random rand = new Random();
   public static boolean didSit = false;
   public static Field reference = null;
   private static final UUID fopSpeed = UUID.fromString("e5a8c95d-c7a0-4ecf-8126-76fb8c949389");

   @SubscribeEvent
   public void onPlayerLogin(PlayerLoggedInEvent event) {
      if (!event.player.worldObj.isRemote) {
         if (GeneralConfig.enableMOTD) {
            event.player.addChatMessage(new ChatComponentText("Loaded world with Hbm's Nuclear Tech Mod 1.0.27 BETA (5863) for Minecraft 1.7.10!"));
            if (HTTPHandler.newVersion) {
               event.player
                  .addChatMessage(
                     new ChatComponentText("New version " + HTTPHandler.versionNumber + " is available! Click ")
                        .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
                        .appendSibling(
                           new ChatComponentText("[here]")
                              .setChatStyle(
                                 new ChatStyle()
                                    .setChatClickEvent(new ClickEvent(Action.OPEN_URL, "https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/releases"))
                                    .setUnderlined(true)
                                    .setColor(EnumChatFormatting.RED)
                              )
                        )
                        .appendSibling(new ChatComponentText(" to download!").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW)))
                  );
            }
         }

         if (MobConfig.enableDucks
            && event.player instanceof EntityPlayerMP
            && !event.player.getEntityData().getCompoundTag("PlayerPersisted").getBoolean("hasDucked")) {
            PacketDispatcher.wrapper.sendTo(new PlayerInformPacket("Press O to Duck!", 0, 30000), (EntityPlayerMP)event.player);
         }

         if (GeneralConfig.enableServerRecipeSync && FMLCommonHandler.instance().getSide() == Side.SERVER && event.player instanceof EntityPlayerMP) {
            File recDir = new File(MainRegistry.configDir.getAbsolutePath() + File.separatorChar + "hbmRecipes");
            MainRegistry.logger.info("Sending recipes to client!");
            boolean hasSent = false;

            for (SerializableRecipe recipe : SerializableRecipe.recipeHandlers) {
               File recFile = new File(recDir.getAbsolutePath() + File.separatorChar + recipe.getFileName());
               if (recFile.exists() && recFile.isFile()) {
                  MainRegistry.logger.info("Sending recipe file: " + recFile.getName());
                  PacketDispatcher.wrapper.sendTo(new SerializableRecipePacket(recFile), (EntityPlayerMP)event.player);
                  hasSent = true;
               }
            }

            if (hasSent) {
               PacketDispatcher.wrapper.sendTo(new SerializableRecipePacket(true), (EntityPlayerMP)event.player);
            }
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLeftClient(ClientDisconnectionFromServerEvent event) {
      SerializableRecipe.clearReceivedRecipes();
   }

   @SubscribeEvent
   public void onPlayerRespawn(PlayerRespawnEvent event) {
      EntityPlayer player = event.player;
      if ((player.getUniqueID().toString().equals(ShadyUtil.Dr_Nostalgia) || player.getDisplayName().equals("Dr_Nostalgia")) && !player.worldObj.isRemote) {
         if (!player.inventory.hasItem(ModItems.hat)) {
            player.inventory.addItemStackToInventory(new ItemStack(ModItems.hat));
         }

         if (!player.inventory.hasItem(ModItems.beta)) {
            player.inventory.addItemStackToInventory(new ItemStack(ModItems.beta));
         }
      }
   }

   @SubscribeEvent
   public void onEntityConstructing(EntityConstructing event) {
      if (event.entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.entity;
         HbmPlayerProps.getData(player);
         if (event.entity == MainRegistry.proxy.me()) {
            BlockAshes.ashes = 0;
         }
      }

      if (event.entity instanceof EntityLivingBase) {
         EntityLivingBase living = (EntityLivingBase)event.entity;
         HbmLivingProps.getData(living);
      }
   }

   @SubscribeEvent
   public void onPlayerChangeDimension(PlayerChangedDimensionEvent event) {
      EntityPlayer player = event.player;
      HbmPlayerProps data = HbmPlayerProps.getData(player);
      data.setKeyPressed(HbmKeybinds.EnumKeybind.JETPACK, false);
      data.setKeyPressed(HbmKeybinds.EnumKeybind.DASH, false);
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public void onEntityDeathFirst(LivingDeathEvent event) {
      for (int i = 1; i < 5; i++) {
         ItemStack stack = event.entityLiving.getEquipmentInSlot(i);
         if (stack != null && stack.getItem() instanceof ItemArmor && ArmorModHandler.hasMods(stack)) {
            ItemStack revive = ArmorModHandler.pryMods(stack)[7];
            if (revive != null) {
               if (revive.getItem() instanceof ItemModRevive) {
                  revive.setItemDamage(revive.getItemDamage() + 1);
                  if (revive.getItemDamage() >= revive.getMaxDamage()) {
                     ArmorModHandler.removeMod(stack, 7);
                  } else {
                     ArmorModHandler.applyMod(stack, revive);
                  }

                  event.entityLiving.setHealth(event.entityLiving.getMaxHealth());
                  event.entityLiving.addPotionEffect(new PotionEffect(Potion.resistance.id, 60, 99));
                  event.setCanceled(true);
                  return;
               }

               if (revive.getItem() instanceof ItemModShackles && HbmLivingProps.getRadiation(event.entityLiving) < 1000.0F) {
                  revive.setItemDamage(revive.getItemDamage() + 1);
                  int dmg = revive.getItemDamage();
                  ArmorModHandler.applyMod(stack, revive);
                  event.entityLiving.setHealth(event.entityLiving.getMaxHealth());
                  HbmLivingProps.incrementRadiation(event.entityLiving, dmg * dmg);
                  event.setCanceled(true);
                  return;
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onEntityDeath(LivingDeathEvent event) {
      HbmLivingProps.setRadiation(event.entityLiving, 0.0F);
      if (!event.entity.worldObj.isRemote) {
         if (GeneralConfig.enableCataclysm) {
            EntityBurningFOEQ foeq = new EntityBurningFOEQ(event.entity.worldObj);
            foeq.setPositionAndRotation(event.entity.posX, 500.0, event.entity.posZ, 0.0F, 0.0F);
            event.entity.worldObj.spawnEntityInWorld(foeq);
         }

         if (event.entity.getUniqueID().toString().equals(ShadyUtil.HbMinecraft) || event.entity.getCommandSenderName().equals("HbMinecraft")) {
            event.entity.dropItem(ModItems.book_of_, 1);
         }

         if (event.entity instanceof EntityCreeperTainted && event.source == ModDamageSource.boxcar) {
            for (Object o : event.entity.worldObj.getEntitiesWithinAABB(EntityPlayer.class, event.entity.boundingBox.expand(50.0, 50.0, 50.0))) {
               EntityPlayer player = (EntityPlayer)o;
               player.triggerAchievement(MainRegistry.bobHidden);
            }
         }

         if (!event.entityLiving.worldObj.isRemote
            && event.entityLiving.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")
            && event.source instanceof EntityDamageSource
            && ((EntityDamageSource)event.source).getEntity() instanceof EntityPlayer
            && !(((EntityDamageSource)event.source).getEntity() instanceof FakePlayer)) {
            Random rng = event.entityLiving.getRNG();
            if (event.entityLiving instanceof EntitySpider && rng.nextInt(500) == 0) {
               event.entityLiving.dropItem(ModItems.spider_milk, 1);
            }

            if (event.entityLiving instanceof EntityCaveSpider && rng.nextInt(100) == 0) {
               event.entityLiving.dropItem(ModItems.serum, 1);
            }

            if (event.entityLiving instanceof EntityAnimal && rng.nextInt(500) == 0) {
               event.entityLiving.dropItem(ModItems.bandaid, 1);
            }

            if (event.entityLiving instanceof IMob) {
               if (rng.nextInt(1000) == 0) {
                  event.entityLiving.dropItem(ModItems.heart_piece, 1);
               }

               if (rng.nextInt(250) == 0) {
                  event.entityLiving.dropItem(ModItems.key_red_cracked, 1);
               }

               if (rng.nextInt(250) == 0) {
                  event.entityLiving.dropItem(ModItems.launch_code_piece, 1);
               }
            }

            if (event.entityLiving instanceof EntityCyberCrab && rng.nextInt(500) == 0) {
               event.entityLiving.dropItem(ModItems.wd40, 1);
            }

            if (event.entityLiving instanceof EntityZombie) {
               if (rng.nextInt(200) == 0) {
                  event.entityLiving.dropItem(ModItems.ingot_copper, 1);
               }

               if (rng.nextInt(200) == 0) {
                  event.entityLiving.dropItem(ModItems.ingot_aluminium, 1);
               }

               if (rng.nextInt(200) == 0) {
                  event.entityLiving.dropItem(ModItems.ingot_titanium, 1);
               }
            }
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public void onEntityDeathLast(LivingDeathEvent event) {
      if (event.entityLiving instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.entityLiving;

         for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() == ModItems.detonator_deadman && stack.stackTagCompound != null) {
               int x = stack.stackTagCompound.getInteger("x");
               int y = stack.stackTagCompound.getInteger("y");
               int z = stack.stackTagCompound.getInteger("z");
               if (!player.worldObj.isRemote && player.worldObj.getBlock(x, y, z) instanceof IBomb) {
                  ((IBomb)player.worldObj.getBlock(x, y, z)).explode(player.worldObj, x, y, z);
                  if (GeneralConfig.enableExtendedLogging) {
                     MainRegistry.logger
                        .log(
                           Level.INFO,
                           "[DET] Tried to detonate block at " + x + " / " + y + " / " + z + " by dead man's switch from " + player.getDisplayName() + "!"
                        );
                  }
               }

               player.inventory.setInventorySlotContents(i, null);
            }
         }
      }
   }

   @SubscribeEvent
   public void decorateMob(LivingSpawnEvent event) {
      EntityLivingBase entity = event.entityLiving;
      World world = event.world;
      if (MobConfig.enableMobGear && !entity.isChild() && !world.isRemote) {
         Map<Integer, List<WeightedRandomObject>> slotPools = new HashMap<>();
         float soot = PollutionHandler.getPollution(
            entity.worldObj,
            MathHelper.floor_double(event.x),
            MathHelper.floor_double(event.y),
            MathHelper.floor_double(event.z),
            PollutionHandler.PollutionType.SOOT
         );
         if (entity instanceof EntityZombie) {
            if (world.rand.nextFloat() < 0.005F && soot > 2.0F) {
               MobUtil.equipFullSet(entity, ModItems.hazmat_helmet, ModItems.hazmat_plate, ModItems.hazmat_legs, ModItems.hazmat_boots);
               return;
            }

            slotPools = MobUtil.slotPoolCommonS;
         } else if (entity instanceof EntitySkeleton) {
            slotPools = MobUtil.slotPoolRangedS;
            ItemStack bowReplacement = getSkelegun(soot, world.rand);
            slotPools.put(0, this.createSlotPool(50, bowReplacement != null ? new Object[][]{{bowReplacement, 1}} : new Object[0][]));
         }

         MobUtil.assignItemsToEntity(entity, slotPools, rand);
      }
   }

   private List<WeightedRandomObject> createSlotPool(int nullWeight, Object[][] items) {
      List<WeightedRandomObject> pool = new ArrayList<>();
      pool.add(new WeightedRandomObject(null, nullWeight));

      for (Object[] item : items) {
         Object obj = item[0];
         int weight = (Integer)item[1];
         if (obj instanceof Item) {
            pool.add(new WeightedRandomObject(new ItemStack((Item)obj), weight));
         } else if (obj instanceof ItemStack) {
            pool.add(new WeightedRandomObject(obj, weight));
         }
      }

      return pool;
   }

   private static ItemStack getSkelegun(float soot, Random rand) {
      if (!MobConfig.enableMobWeapons) {
         return null;
      } else {
         soot = (float)(soot - MobConfig.mobWeaponSootReduction);
         if (rand.nextDouble() > Math.log(soot) * 0.25) {
            return null;
         } else {
            ArrayList<WeightedRandomObject> pool = new ArrayList<>();
            if (soot < 0.3) {
               pool.add(new WeightedRandomObject(new ItemStack(ModItems.gun_pepperbox), 5));
               pool.add(new WeightedRandomObject(null, 20));
            } else if (soot > 0.3 && soot < 1.0F) {
               pool.addAll(MobUtil.slotPoolGuns.get(0.3));
            } else if (soot < 3.0F) {
               pool.addAll(MobUtil.slotPoolGuns.get(1.0));
            } else if (soot < 5.0F) {
               pool.addAll(MobUtil.slotPoolGuns.get(3.0));
            } else {
               pool.addAll(MobUtil.slotPoolGuns.get(5.0));
            }

            WeightedRandomObject selected = (WeightedRandomObject)WeightedRandom.getRandomItem(rand, pool);
            return selected.asStack();
         }
      }
   }

   @SubscribeEvent
   public void addAITasks(EntityJoinWorldEvent event) {
      if (!event.world.isRemote && event.entity instanceof EntityLiving) {
         EntityLiving living = (EntityLiving)event.entity;
         ItemStack held = living.getHeldItem();
         if (held != null && held.getItem() instanceof ItemGunBaseNT) {
            MobUtil.addFireTask(living);
         }
      }
   }

   @SubscribeEvent
   public void onItemToss(ItemTossEvent event) {
      ItemStack yeet = event.entityItem.getEntityItem();
      if (yeet.getItem() instanceof ItemArmor && ArmorModHandler.hasMods(yeet)) {
         ItemStack[] mods = ArmorModHandler.pryMods(yeet);
         ItemStack cladding = mods[5];
         if (cladding != null && cladding.getItem() == ModItems.cladding_obsidian) {
            ReflectionHelper.setPrivateValue(
               Entity.class, event.entityItem, true, new String[]{"field_149119_a", "field_83001_bt", "field_149500_a", "invulnerable"}
            );
         }
      }

      if (yeet.getItem() == ModItems.bismuth_tool) {
         ReflectionHelper.setPrivateValue(
            Entity.class, event.entityItem, true, new String[]{"field_149119_a", "field_83001_bt", "field_149500_a", "invulnerable"}
         );
      }
   }

   @SubscribeEvent
   public void onLivingDrop(LivingDropsEvent event) {
      if (!event.entityLiving.worldObj.isRemote) {
         boolean contaminated = HbmLivingProps.getContagion(event.entityLiving) > 0;
         if (contaminated) {
            for (EntityItem item : event.drops) {
               ItemStack stack = item.getEntityItem();
               if (!stack.hasTagCompound()) {
                  stack.stackTagCompound = new NBTTagCompound();
               }

               stack.stackTagCompound.setBoolean("ntmContagion", true);
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingUpdate(LivingUpdateEvent event) {
      if (event.entityLiving instanceof EntityCreeper && event.entityLiving.getEntityData().getBoolean("hfr_defused")) {
         ItemModDefuser.castrateCreeper((EntityCreeper)event.entityLiving, null, false);
      }

      ItemStack[] prevArmor = event.entityLiving.previousEquipment;
      if (event.entityLiving instanceof EntityPlayerMP
         && prevArmor != null
         && event.entityLiving.getHeldItem() != null
         && (prevArmor[0] == null || prevArmor[0].getItem() != event.entityLiving.getHeldItem().getItem())
         && event.entityLiving.getHeldItem().getItem() instanceof IEquipReceiver) {
         ((IEquipReceiver)event.entityLiving.getHeldItem().getItem()).onEquip((EntityPlayer)event.entityLiving, event.entityLiving.getHeldItem());
      }

      for (int i = 1; i < 5; i++) {
         ItemStack prev = prevArmor != null ? prevArmor[i] : null;
         ItemStack armor = event.entityLiving.getEquipmentInSlot(i);
         boolean reapply = prevArmor != null && !ItemStack.areItemStacksEqual(prev, armor);
         if (reapply && prev != null && ArmorModHandler.hasMods(prev)) {
            for (ItemStack mod : ArmorModHandler.pryMods(prev)) {
               if (mod != null && mod.getItem() instanceof ItemArmorMod) {
                  Multimap map = ((ItemArmorMod)mod.getItem()).getModifiers(prev);
                  if (map != null) {
                     event.entityLiving.getAttributeMap().removeAttributeModifiers(map);
                  }
               }
            }
         }

         if (armor != null && ArmorModHandler.hasMods(armor)) {
            for (ItemStack modx : ArmorModHandler.pryMods(armor)) {
               if (modx != null && modx.getItem() instanceof ItemArmorMod) {
                  ((ItemArmorMod)modx.getItem()).modUpdate(event.entityLiving, armor);
                  HazardSystem.applyHazards(modx, event.entityLiving);
                  if (reapply) {
                     Multimap map = ((ItemArmorMod)modx.getItem()).getModifiers(armor);
                     if (map != null) {
                        event.entityLiving.getAttributeMap().applyAttributeModifiers(map);
                     }
                  }
               }
            }
         }
      }

      EntityEffectHandler.onUpdate(event.entityLiving);
      if (!event.entity.worldObj.isRemote && !(event.entityLiving instanceof EntityPlayer)) {
         HazardSystem.updateLivingInventory(event.entityLiving);
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public void onLoad(Load event) {
      BobmazonOfferFactory.init();
   }

   @SubscribeEvent
   public void onUnload(Unload event) {
      NeutronNodeWorld.streamWorlds.remove(event.world);
   }

   @SubscribeEvent
   public void worldTick(WorldTickEvent event) {
      World world = event.world;
      long time = world.getTotalWorldTime();
      if (world != null && !world.isRemote) {
         if (reference != null) {
            for (Object player : world.playerEntities) {
               if (((EntityPlayer)player).ridingEntity != null && time % 1200L == 0L) {
                  ((EntityPlayer)player).mountEntity(null);
                  didSit = true;
               }
            }
         }

         if (event.phase == Phase.END) {
            int tickrate = Math.max(1, ServerConfig.ITEM_HAZARD_DROP_TICKRATE.get());
            if (time % tickrate == 0L) {
               List loadedEntityList = new ArrayList();
               loadedEntityList.addAll(event.world.loadedEntityList);

               for (Object e : loadedEntityList) {
                  if (e instanceof EntityItem) {
                     EntityItem item = (EntityItem)e;
                     HazardSystem.updateDroppedItem(item);
                  }
               }
            }

            EntityRailCarBase.updateMotion(world);
         }

         if (time % 20L == 0L) {
            BlockPedestal.checkPedestalEntries(world.provider.dimensionId, time);
         }
      }

      if (event.phase == Phase.START) {
         BossSpawnHandler.rollTheDice(world);
         TimedGenerator.automaton(world, 100);
         SatelliteDetector.updateSystem(world);
         SatelliteSavedData dat = SatelliteSavedData.getData(world);
         if (dat != null) {
            boolean dirty = false;

            for (SatelliteBase sat : dat.sats.values()) {
               sat.onUpdateTick(world);
               if (sat.isDirty) {
                  sat.isDirty = false;
                  dirty = true;
               }
            }

            if (dirty) {
               dat.markDirty();
            }
         }

         if (world.getTotalWorldTime() % 20L == 10L) {
            SatelliteRayScan.updateSystem(world);
         }
      }
   }

   @SubscribeEvent
   public void onEntityAttacked(LivingAttackEvent event) {
      EntityLivingBase e = event.entityLiving;
      if (e instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)e;
         if (ArmorUtil.checkArmor(player, ModItems.euphemium_helmet, ModItems.euphemium_plate, ModItems.euphemium_legs, ModItems.euphemium_boots)) {
            HbmPlayerProps.plink(player, "random.break", 0.5F, 1.0F + e.getRNG().nextFloat() * 0.5F);
            event.setCanceled(true);
         }

         if (player.inventory.armorInventory[2] != null && player.inventory.armorInventory[2].getItem() instanceof ArmorFSB) {
            ((ArmorFSB)player.inventory.armorInventory[2].getItem()).handleAttack(event);
         }

         for (ItemStack stack : player.inventory.armorInventory) {
            if (stack != null && stack.getItem() instanceof IAttackHandler) {
               ((IAttackHandler)stack.getItem()).handleAttack(event, stack);
            }
         }
      }
   }

   @SubscribeEvent
   public void onEntityDamaged(LivingHurtEvent event) {
      EntityLivingBase e = event.entityLiving;
      if (e instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)e;
         HbmPlayerProps props = HbmPlayerProps.getData(player);
         if (props.shield > 0.0F) {
            float reduce = Math.min(props.shield, event.ammount);
            props.shield -= reduce;
            event.ammount -= reduce;
         }

         props.lastDamage = player.ticksExisted;
      }

      if (HbmLivingProps.getContagion(e) > 0 && event.ammount < 100.0F) {
         event.ammount *= 2.0F;
      }

      for (int i = 1; i < 5; i++) {
         ItemStack armor = e.getEquipmentInSlot(i);
         if (armor != null && ArmorModHandler.hasMods(armor)) {
            for (ItemStack mod : ArmorModHandler.pryMods(armor)) {
               if (mod != null && mod.getItem() instanceof ItemArmorMod) {
                  ((ItemArmorMod)mod.getItem()).modDamage(event, armor);
               }
            }
         }
      }

      if (e instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)e;
         if (player.inventory.armorInventory[2] != null && player.inventory.armorInventory[2].getItem() instanceof ArmorFSB) {
            ((ArmorFSB)player.inventory.armorInventory[2].getItem()).handleHurt(event);
         }

         for (ItemStack stack : player.inventory.armorInventory) {
            if (stack != null && stack.getItem() instanceof IDamageHandler) {
               ((IDamageHandler)stack.getItem()).handleDamage(event, stack);
            }
         }
      }
   }

   @SubscribeEvent
   public void onPlayerFall(PlayerFlyableFallEvent event) {
      EntityPlayer e = event.entityPlayer;
      if (e.inventory.armorInventory[2] != null && e.inventory.armorInventory[2].getItem() instanceof ArmorFSB) {
         ((ArmorFSB)e.inventory.armorInventory[2].getItem()).handleFall(e);
      }
   }

   @SubscribeEvent
   public void onPlayerPunch(AttackEntityEvent event) {
      EntityPlayer player = event.entityPlayer;
      ItemStack chestplate = player.inventory.armorInventory[2];
      if (!player.worldObj.isRemote && chestplate != null && ArmorModHandler.hasMods(chestplate)) {
         if (player.getHeldItem() != null
            && player.getHeldItem().getAttributeModifiers().containsKey(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName())) {
            return;
         }

         ItemStack[] mods = ArmorModHandler.pryMods(chestplate);
         ItemStack servo = mods[4];
         if (servo != null && servo.getItem() == ModItems.ballistic_gauntlet) {
            BulletConfig firedConfig = null;
            BulletConfig[] gauntletConfigs = new BulletConfig[]{
               XFactory12ga.g12_bp,
               XFactory12ga.g12_bp_magnum,
               XFactory12ga.g12_bp_slug,
               XFactory12ga.g12,
               XFactory12ga.g12_slug,
               XFactory12ga.g12_flechette,
               XFactory12ga.g12_magnum,
               XFactory12ga.g12_explosive,
               XFactory12ga.g12_phosphorus
            };

            for (BulletConfig config : gauntletConfigs) {
               if (InventoryUtil.doesPlayerHaveAStack(player, config.ammo, true, true)) {
                  firedConfig = config;
                  break;
               }
            }

            if (firedConfig != null) {
               int bullets = firedConfig.projectilesMin;
               if (firedConfig.projectilesMax > firedConfig.projectilesMin) {
                  bullets += player.getRNG().nextInt(firedConfig.projectilesMax - firedConfig.projectilesMin);
               }

               for (int i = 0; i < bullets; i++) {
                  EntityBulletBaseMK4 mk4 = new EntityBulletBaseMK4(player, firedConfig, 15.0F, 0.0F, -0.1875, -0.0625, 0.5);
                  player.worldObj.spawnEntityInWorld(mk4);
                  if (i == 0 && firedConfig.blackPowder) {
                     BlackPowderCreator.composeEffect(
                        player.worldObj, mk4.posX, mk4.posY, mk4.posZ, mk4.motionX, mk4.motionY, mk4.motionZ, 10, 0.25F, 0.5F, 10, 0.25F
                     );
                  }
               }

               player.worldObj.playSoundAtEntity(player, "hbm:weapon.shotgunShoot", 1.0F, 1.0F);
            }
         }
      }
   }

   @SubscribeEvent
   public void onEntityJump(LivingJumpEvent event) {
      EntityLivingBase e = event.entityLiving;
      if (e instanceof EntityPlayer
         && ((EntityPlayer)e).inventory.armorInventory[2] != null
         && ((EntityPlayer)e).inventory.armorInventory[2].getItem() instanceof ArmorFSB) {
         ((ArmorFSB)((EntityPlayer)e).inventory.armorInventory[2].getItem()).handleJump((EntityPlayer)e);
      }
   }

   @SubscribeEvent
   public void onEntityFall(LivingFallEvent event) {
      EntityLivingBase e = event.entityLiving;
      if (e instanceof EntityPlayer
         && ((EntityPlayer)e).inventory.armorInventory[2] != null
         && ((EntityPlayer)e).inventory.armorInventory[2].getItem() instanceof ArmorFSB) {
         ((ArmorFSB)((EntityPlayer)e).inventory.armorInventory[2].getItem()).handleFall((EntityPlayer)e);
      }
   }

   @SubscribeEvent
   public void onWingFlop(PlayerTickEvent event) {
      EntityPlayer player = event.player;
      if (event.phase == Phase.START) {
         if (player.getCurrentArmor(2) == null && !player.onGround) {
            if (player.getUniqueID().toString().equals(ShadyUtil.Barnaby99_x) || player.getDisplayName().equals("pheo7")) {
               ArmorUtil.resetFlightTime(player);
               HbmPlayerProps props = HbmPlayerProps.getData(player);
               if (props.isJetpackActive()) {
                  if (player.motionY < 0.4) {
                     player.motionY += 0.1;
                  }

                  Vec3 look = player.getLookVec();
                  if (Vec3.createVectorHelper(player.motionX, player.motionY, player.motionZ).lengthVector() < 2.0) {
                     player.motionX = player.motionX + look.xCoord * 0.2;
                     player.motionY = player.motionY + look.yCoord * 0.2;
                     player.motionZ = player.motionZ + look.zCoord * 0.2;
                     if (look.yCoord > 0.0) {
                        player.fallDistance = 0.0F;
                     }
                  }
               } else if (props.enableBackpack && !player.isSneaking()) {
                  if (player.motionY < -0.2) {
                     player.motionY += 0.075;
                  }

                  if (player.fallDistance > 0.0F) {
                     player.fallDistance = 0.0F;
                  }
               }
            }

            boolean isBob = player.getUniqueID().toString().equals(ShadyUtil.HbMinecraft) || player.getDisplayName().equals("HbMinecraft");
            boolean isOther = player.getUniqueID().toString().equals(ShadyUtil.the_NCR) || player.getDisplayName().equals("the_NCR");
            if (isBob || isOther) {
               ArmorUtil.resetFlightTime(player);
               if (player.fallDistance > 0.0F) {
                  player.fallDistance = 0.0F;
               }

               if (player.motionY < -0.4) {
                  player.motionY = -0.4;
               }

               HbmPlayerProps props = HbmPlayerProps.getData(player);
               if (isBob || player.getFoodStats().getFoodLevel() > 6) {
                  if (props.isJetpackActive()) {
                     double cap = isBob ? 0.8 : 0.4;
                     if (player.motionY < cap) {
                        player.motionY += 0.15;
                     } else {
                        player.motionY = cap + 0.15;
                     }

                     if (isOther) {
                        if (player.getFoodStats().getSaturationLevel() > 0.0F) {
                           player.addExhaustion(4.0F);
                        } else {
                           player.addExhaustion(0.2F);
                        }
                     }
                  } else if (props.enableBackpack && !player.isSneaking()) {
                     if (player.motionY < -1.0) {
                        player.motionY += 0.4;
                     } else if (player.motionY < -0.1) {
                        player.motionY += 0.2;
                     } else if (player.motionY < 0.0) {
                        player.motionY = 0.0;
                     }

                     if (isOther && !player.onGround) {
                        if (player.getFoodStats().getSaturationLevel() > 0.0F) {
                           player.addExhaustion(4.0F);
                        } else {
                           player.addExhaustion(0.04F);
                        }
                     }
                  } else if (!props.enableBackpack && player.isSneaking() && player.motionY < -0.08) {
                     double mo = player.motionY * (isBob ? -0.6 : -0.4);
                     player.motionY += mo;
                     Vec3 vec = player.getLookVec();
                     vec.xCoord *= mo;
                     vec.yCoord *= mo;
                     vec.zCoord *= mo;
                     player.motionX = player.motionX + vec.xCoord;
                     player.motionY = player.motionY + vec.yCoord;
                     player.motionZ = player.motionZ + vec.zCoord;
                  }
               }

               Vec3 orig = player.getLookVec();
               Vec3 look = Vec3.createVectorHelper(orig.xCoord, 0.0, orig.zCoord).normalize();
               double mod = props.enableBackpack ? (isBob ? 0.5 : 0.25) : 0.125;
               if (player.moveForward != 0.0F) {
                  player.motionX = player.motionX + look.xCoord * 0.35 * player.moveForward * mod;
                  player.motionZ = player.motionZ + look.zCoord * 0.35 * player.moveForward * mod;
               }

               if (player.moveStrafing != 0.0F) {
                  look.rotateAroundY((float) (Math.PI / 2));
                  player.motionX = player.motionX + look.xCoord * 0.15 * player.moveStrafing * mod;
                  player.motionZ = player.motionZ + look.zCoord * 0.15 * player.moveStrafing * mod;
               }
            }
         }

         if (player.getUniqueID().toString().equals(ShadyUtil.LePeeperSauvage) || player.getDisplayName().equals("LePeeperSauvage")) {
            Multimap multimap = HashMultimap.create();
            multimap.put(SharedMonsterAttributes.movementSpeed.getAttributeUnlocalizedName(), new AttributeModifier(fopSpeed, "FOP SPEED", 0.5, 1));
            player.getAttributeMap().removeAttributeModifiers(multimap);
            if (player.isSprinting()) {
               player.getAttributeMap().applyAttributeModifiers(multimap);
            }
         }
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent event) {
      EntityPlayer player = event.player;
      if (player.inventory.armorInventory[2] != null && player.inventory.armorInventory[2].getItem() instanceof ArmorFSB) {
         ((ArmorFSB)player.inventory.armorInventory[2].getItem()).handleTick(event);
      }

      if (player.ticksExisted == 100 || player.ticksExisted == 200) {
         CraftingManager.crumple();
      }

      if (event.phase == Phase.START) {
         int x = MathHelper.floor_double(player.posX);
         int y = MathHelper.floor_double(player.posY - player.yOffset - 0.01);
         int z = MathHelper.floor_double(player.posZ);
         Block b = player.worldObj.getBlock(x, y, z);
         if (b instanceof IStepTickReceiver && !player.capabilities.isFlying) {
            IStepTickReceiver step = (IStepTickReceiver)b;
            step.onPlayerStep(player.worldObj, x, y, z, player);
         }
      }

      if (!player.worldObj.isRemote && event.phase == Phase.START) {
         if (!Float.isFinite(player.getHealth()) || !Float.isFinite(player.getAbsorptionAmount())) {
            player.addChatComponentMessage(new ChatComponentText("Your health has been restored!"));
            player.worldObj.playSoundAtEntity(player, "hbm:item.syringe", 1.0F, 1.0F);
            player.setHealth(player.getMaxHealth());
            player.setAbsorptionAmount(0.0F);
         }

         if (player.inventory.hasItem(ModItems.beta)) {
            if (player.getFoodStats().getFoodLevel() > 10) {
               player.heal(player.getFoodStats().getFoodLevel() - 10);
            }

            if (player.getFoodStats().getFoodLevel() != 10) {
               try {
                  Field food = ReflectionHelper.findField(FoodStats.class, new String[]{"field_75127_a", "foodLevel"});
                  food.setInt(player.getFoodStats(), 10);
               } catch (Exception var8) {
               }
            }
         }

         if (player.getUniqueID().toString().equals(ShadyUtil.Pu_238)) {
            for (EntityLivingBase e : player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, player.boundingBox.expand(3.0, 3.0, 3.0))) {
               if (e != player) {
                  e.addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 300, 2));
               }
            }
         }

         HazardSystem.updatePlayerInventory(player);
         if (!player.worldObj.isRemote && player instanceof EntityPlayerMP) {
            PacketDispatcher.wrapper.sendTo(new PermaSyncPacket((EntityPlayerMP)player), (EntityPlayerMP)player);
         }
      }

      if (player.worldObj.isRemote
         && event.phase == Phase.START
         && !player.isInvisible()
         && !player.isSneaking()
         && player.getUniqueID().toString().equals(ShadyUtil.Pu_238)) {
         Vec3 vec = Vec3.createVectorHelper(3.0 * rand.nextDouble(), 0.0, 0.0);
         vec.rotateAroundZ((float)(rand.nextDouble() * Math.PI));
         vec.rotateAroundY((float)(rand.nextDouble() * Math.PI * 2.0));
         player.worldObj.spawnParticle("townaura", player.posX + vec.xCoord, player.posY + 1.0 + vec.yCoord, player.posZ + vec.zCoord, 0.0, 0.0, 0.0);
      }
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent event) {
      if (event.phase == Phase.START) {
         RTTYSystem.updateBroadcastQueue();
         RequestNetwork.updateEntries();
         TileEntityMachineRadarNT.updateSystem();
         UniNodespace.updateNodespace();
      }

      if (event.phase == Phase.END) {
         PacketThreading.waitUntilThreadFinished();
         NetworkHandler.flush();
      }
   }

   @SubscribeEvent
   public void commandEvent(CommandEvent event) {
      ICommand command = event.command;
      ICommandSender sender = event.sender;
      if (command instanceof CommandGameRule && command.canCommandSenderUseCommand(sender)) {
         command.processCommand(sender, event.parameters);
         RBMKDials.refresh(sender.getEntityWorld());
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void enteringChunk(EnteringChunk evt) {
   }

   @SubscribeEvent
   public void onChunkLoad(net.minecraftforge.event.world.ChunkEvent.Load event) {
   }

   @SubscribeEvent
   public void onPlayerClone(Clone event) {
      ByteBuf buf = PooledByteBufAllocator.DEFAULT.buffer();
      HbmPlayerProps.getData(event.original).serialize(buf);
      HbmPlayerProps.getData(event.entityPlayer).deserialize(buf);
      buf.release();
   }

   @SubscribeEvent
   public void itemCrafted(ItemCraftedEvent e) {
      AchievementHandler.fire(e.player, e.crafting);
   }

   @SubscribeEvent
   public void itemSmelted(ItemSmeltedEvent e) {
      AchievementHandler.fire(e.player, e.smelting);
      if (!e.player.worldObj.isRemote && e.smelting.getItem() == Items.iron_ingot && e.player.getRNG().nextInt(64) == 0) {
         if (!e.player.inventory.addItemStackToInventory(new ItemStack(ModItems.lodestone))) {
            e.player.dropPlayerItemWithRandomChoice(new ItemStack(ModItems.lodestone), false);
         } else {
            e.player.inventoryContainer.detectAndSendChanges();
         }
      }

      if (!e.player.worldObj.isRemote && e.smelting.getItem() == ModItems.ingot_uranium && e.player.getRNG().nextInt(64) == 0) {
         if (!e.player.inventory.addItemStackToInventory(new ItemStack(ModItems.quartz_plutonium))) {
            e.player.dropPlayerItemWithRandomChoice(new ItemStack(ModItems.quartz_plutonium), false);
         } else {
            e.player.inventoryContainer.detectAndSendChanges();
         }
      }
   }

   @SubscribeEvent
   public void onItemPickup(ItemPickupEvent event) {
      if (event.pickedUp.getEntityItem().getItem() == Items.slime_ball) {
         event.player.triggerAchievement(MainRegistry.achSlimeball);
      }
   }

   @SubscribeEvent
   public void onBlockBreak(BreakEvent event) {
      EntityPlayer player = event.getPlayer();
      if (player instanceof EntityPlayerMP) {
         if (event.block == ModBlocks.stone_gneiss && !((EntityPlayerMP)player).func_147099_x().hasAchievementUnlocked(MainRegistry.achStratum)) {
            event.getPlayer().triggerAchievement(MainRegistry.achStratum);
            event.setExpToDrop(500);
         }

         if (event.block == Blocks.coal_ore || event.block == Blocks.coal_block || event.block == ModBlocks.ore_lignite) {
            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
               int x = event.x + dir.offsetX;
               int y = event.y + dir.offsetY;
               int z = event.z + dir.offsetZ;
               if (event.world.rand.nextInt(2) == 0 && event.world.getBlock(x, y, z) == Blocks.air) {
                  event.world.setBlock(x, y, z, ModBlocks.gas_coal);
               }
            }
         }

         if (RadiationConfig.enablePollution
            && RadiationConfig.enableLeadFromBlocks
            && !ArmorRegistry.hasProtection(player, 3, ArmorRegistry.HazardClass.PARTICLE_FINE)) {
            float metal = PollutionHandler.getPollution(player.worldObj, event.x, event.y, event.z, PollutionHandler.PollutionType.HEAVYMETAL);
            if (metal < 5.0F) {
               return;
            }

            if (metal < 10.0F) {
               player.addPotionEffect(new PotionEffect(HbmPotion.lead.id, 100, 0));
            } else if (metal < 25.0F) {
               player.addPotionEffect(new PotionEffect(HbmPotion.lead.id, 100, 1));
            } else {
               player.addPotionEffect(new PotionEffect(HbmPotion.lead.id, 100, 2));
            }
         }
      }
   }

   @SubscribeEvent
   public void onAnvilRepair(AnvilRepairEvent event) {
      if (event.left == null && event.right != null && event.output != null) {
         int oldRepairCost = event.output.getRepairCost();
         if (oldRepairCost > 0) {
            event.right.setRepairCost(oldRepairCost);
         } else if (event.right.hasTagCompound()) {
            NBTTagCompound nbt = event.right.getTagCompound();
            nbt.removeTag("RepairCost");
            if (nbt.hasNoTags()) {
               event.right.setTagCompound(null);
            }
         }
      }
   }

   @SubscribeEvent
   public void onClickBlock(PlayerInteractEvent event) {
      int x = event.x;
      int y = event.y;
      int z = event.z;
      World world = event.world;
      if (GeneralConfig.enable528ExplosiveEnergistics
         && !world.isRemote
         && event.action == net.minecraftforge.event.entity.player.PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
         Block b = world.getBlock(x, y, z);
         String name = Block.blockRegistry.getNameForObject(b);
         if (name != null && name.startsWith("appliedenergistics2")) {
            world.func_147480_a(x, y, z, false);
            ExplosionVNT vnt = new ExplosionVNT(world, x + 0.5, y + 0.5, z + 0.5, 5.0F, null);
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 20.0F).setupPiercing(5.0F, 0.2F));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
            vnt.explode();
            event.setCanceled(true);
         }
      }

      x = event.x;
      y = event.z;
      z = event.y;
      if (!world.isRemote
         && event.action == net.minecraftforge.event.entity.player.PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
         && world.getTileEntity(x, y, z) instanceof TileEntitySign) {
         TileEntitySign sign = (TileEntitySign)world.getTileEntity(x, y, z);
         String result = ShadyUtil.smoosh(sign.signText[0], sign.signText[1], sign.signText[2], sign.signText[3]);
         if (ShadyUtil.hashes.contains(result)) {
            world.func_147480_a(x, y, z, false);
            EntityItem entityitem = new EntityItem(world, x, y, z, new ItemStack(ModItems.bobmazon_hidden));
            entityitem.delayBeforeCanPickup = 10;
            world.spawnEntityInWorld(entityitem);
         }
      }
   }

   @SubscribeEvent
   public void chatEvent(ServerChatEvent event) {
      EntityPlayerMP player = event.player;
      String message = event.message;
      if (GeneralConfig.enableDebugMode && player.getUniqueID().toString().equals(ShadyUtil.HbMinecraft) && message.startsWith("!")) {
         String[] msg = message.split(" ");
         String m = msg[0].substring(1, msg[0].length()).toLowerCase(Locale.US);
         if ("gv".equals(m)) {
            int id = 0;
            int size = 1;
            int meta = 0;
            if (msg.length > 1 && NumberUtils.isNumber(msg[1])) {
               id = (int)NumberUtils.createDouble(msg[1]).doubleValue();
            }

            if (msg.length > 2 && NumberUtils.isNumber(msg[2])) {
               size = (int)NumberUtils.createDouble(msg[2]).doubleValue();
            }

            if (msg.length > 3 && NumberUtils.isNumber(msg[3])) {
               meta = (int)NumberUtils.createDouble(msg[3]).doubleValue();
            }

            Item item = Item.getItemById(id);
            if (item != null && size > 0 && meta >= 0) {
               player.inventory.addItemStackToInventory(new ItemStack(item, size, meta));
            }
         }

         player.inventoryContainer.detectAndSendChanges();
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onFoodEaten(Finish event) {
      ItemStack stack = event.item;
      if (stack != null && stack.getItem() instanceof ItemFood && stack.hasTagCompound()) {
         if (stack.getTagCompound().getBoolean("ntmCyanide")) {
            for (int i = 0; i < 10; i++) {
               event.entityPlayer.attackEntityFrom(rand.nextBoolean() ? ModDamageSource.euthanizedSelf : ModDamageSource.euthanizedSelf2, 1000.0F);
            }
         }

         if (stack.getTagCompound().getBoolean("ntmRedPill")) {
            for (int i = 0; i < 10; i++) {
               event.entityPlayer.addPotionEffect(new PotionEffect(HbmPotion.death.id, 72000, 0));
            }
         }
      }
   }

   @SubscribeEvent
   public void filterBrokenEntity(EntityJoinWorldEvent event) {
      Entity entity = event.entity;
      Entity[] parts = entity.getParts();
      if (parts != null) {
         for (int i = 0; i < parts.length; i++) {
            if (parts[i] == null) {
               MainRegistry.logger.error("Prevented spawning of multipart entity " + entity.getClass().getCanonicalName() + " due to parts being null!");
               event.setCanceled(true);
               return;
            }
         }
      }
   }
}
