package com.hbm.items.tool;

import api.hbm.item.IDepthRockTool;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.ClientConfig;
import com.hbm.handler.HbmKeybinds;
import com.hbm.handler.ability.AvailableAbilities;
import com.hbm.handler.ability.IBaseAbility;
import com.hbm.handler.ability.IToolAreaAbility;
import com.hbm.handler.ability.IToolHarvestAbility;
import com.hbm.handler.ability.ToolPreset;
import com.hbm.interfaces.IItemHUD;
import com.hbm.inventory.gui.GUIScreenToolAbility;
import com.hbm.items.IItemControlReceiver;
import com.hbm.items.IKeybindReceiver;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.EntityDamageUtil;
import com.hbm.util.Tuple;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import org.lwjgl.opengl.GL11;

public class ItemToolAbility extends ItemTool implements IDepthRockTool, IGUIProvider, IItemControlReceiver, IKeybindReceiver, IItemHUD {
   protected boolean isShears = false;
   protected ItemToolAbility.EnumToolType toolType;
   protected EnumRarity rarity = EnumRarity.common;
   protected float damage;
   protected double movement;
   protected AvailableAbilities availableAbilities = new AvailableAbilities().addToolAbilities();
   protected boolean rockBreaker = false;
   public static int dropX;
   public static int dropY;
   public static int dropZ;
   private static Method blockCaptureDrops = ReflectionHelper.findMethod(Block.class, null, new String[]{"captureDrops"}, new Class[]{boolean.class});
   private static final Map<IBaseAbility, Tuple.Pair<Integer, Integer>> abilityGui = new HashMap<>();

   public ItemToolAbility setShears() {
      this.isShears = true;
      return this;
   }

   public ItemToolAbility(float damage, double movement, ToolMaterial material, ItemToolAbility.EnumToolType type) {
      super(0.0F, material, type.blocks);
      this.damage = damage;
      this.movement = movement;
      this.toolType = type;
      if (type == ItemToolAbility.EnumToolType.MINER) {
         this.setHarvestLevel("pickaxe", material.getHarvestLevel());
         this.setHarvestLevel("shovel", material.getHarvestLevel());
      } else {
         this.setHarvestLevel(type.toString().toLowerCase(Locale.US), material.getHarvestLevel());
      }
   }

   public ItemToolAbility addAbility(IBaseAbility ability, int level) {
      this.availableAbilities.addAbility(ability, level);
      return this;
   }

   public ItemToolAbility setDepthRockBreaker() {
      this.rockBreaker = true;
      return this;
   }

   public ItemToolAbility setRarity(EnumRarity rarity) {
      this.rarity = rarity;
      return this;
   }

   public EnumRarity getRarity(ItemStack stack) {
      return this.rarity != EnumRarity.common ? this.rarity : super.getRarity(stack);
   }

   public boolean hitEntity(ItemStack stack, EntityLivingBase victim, EntityLivingBase attacker) {
      if (!attacker.worldObj.isRemote && attacker instanceof EntityPlayer && this.canOperate(stack)) {
         this.availableAbilities
            .getWeaponAbilities()
            .forEach((ability, level) -> ability.onHit(level, attacker.worldObj, (EntityPlayer)attacker, victim, this));
      }

      stack.damageItem(1, attacker);
      return true;
   }

   public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
      World world = player.worldObj;
      Block block = world.getBlock(x, y, z);
      if (block != ModBlocks.stone_keyhole && block != ModBlocks.stone_keyhole_meta) {
         if (!world.isRemote && (this.canHarvestBlock(block, stack) || this.canShearBlock(block, stack, world, x, y, z)) && this.canOperate(stack)) {
            ItemToolAbility.Configuration config = this.getConfiguration(stack);
            ToolPreset preset = config.getActivePreset();
            dropX = x;
            dropY = y;
            dropZ = z;
            preset.harvestAbility.preHarvestAll(preset.harvestAbilityLevel, world, player);
            boolean skipRef = preset.areaAbility.onDig(preset.areaAbilityLevel, world, x, y, z, player, this);
            if (!skipRef) {
               this.breakExtraBlock(world, x, y, z, player, x, y, z);
            }

            preset.harvestAbility.postHarvestAll(preset.harvestAbilityLevel, world, player);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase player) {
      return super.onBlockDestroyed(stack, world, block, x, y, z, player);
   }

   public float getDigSpeed(ItemStack stack, Block block, int meta) {
      if (!this.canOperate(stack)) {
         return 1.0F;
      } else if (this.toolType == null) {
         return super.getDigSpeed(stack, block, meta);
      } else {
         return !this.toolType.blocks.contains(block) && !this.toolType.materials.contains(block.getMaterial())
            ? super.getDigSpeed(stack, block, meta)
            : this.efficiencyOnProperMaterial;
      }
   }

   public boolean canOperate(ItemStack stack) {
      return true;
   }

   public boolean canHarvestBlock(Block block, ItemStack stack) {
      if (!this.canOperate(stack)) {
         return false;
      } else {
         return this.getConfiguration(stack).getActivePreset().harvestAbility == IToolHarvestAbility.SILK ? true : this.getDigSpeed(stack, block, 0) > 1.0F;
      }
   }

   @Override
   public boolean canBreakRock(World world, EntityPlayer player, ItemStack tool, Block block, int x, int y, int z) {
      return this.canOperate(tool) && this.rockBreaker;
   }

   public boolean canShearBlock(Block block, ItemStack stack, World world, int x, int y, int z) {
      return this.isShears(stack) && block instanceof IShearable && ((IShearable)block).isShearable(stack, world, x, y, z);
   }

   public boolean isShears(ItemStack stack) {
      return this.isShears;
   }

   public Multimap getItemAttributeModifiers() {
      Multimap multimap = HashMultimap.create();
      multimap.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e, "Tool modifier", this.damage, 0));
      multimap.put(
         SharedMonsterAttributes.movementSpeed.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e, "Tool modifier", this.movement, 1)
      );
      return multimap;
   }

   @SideOnly(Side.CLIENT)
   public boolean hasEffect(ItemStack stack) {
      return stack.isItemEnchanted() || !this.getConfiguration(stack).getActivePreset().isNone();
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.availableAbilities.addInformation(list);
      if (this.rockBreaker) {
         list.add("");
         list.add(EnumChatFormatting.RED + "Can break depth rock!");
      }
   }

   public void breakExtraBlock(World world, int x, int y, int z, EntityPlayer playerEntity, int refX, int refY, int refZ) {
      if (!world.isAirBlock(x, y, z)) {
         if (playerEntity instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP)playerEntity;
            ItemStack stack = player.getHeldItem();
            if (stack != null) {
               Block block = world.getBlock(x, y, z);
               int meta = world.getBlockMetadata(x, y, z);
               if ((this.canHarvestBlock(block, stack) || this.canShearBlock(block, stack, world, x, y, z))
                  && (block.getBlockHardness(world, x, y, z) != -1.0F || block.getPlayerRelativeBlockHardness(player, world, x, y, z) != 0.0F)
                  && block != ModBlocks.stone_keyhole) {
                  Block refBlock = world.getBlock(refX, refY, refZ);
                  float refStrength = ForgeHooks.blockStrength(refBlock, player, world, refX, refY, refZ);
                  float strength = ForgeHooks.blockStrength(block, player, world, x, y, z);
                  if (ForgeHooks.canHarvestBlock(block, player, meta)
                     && !(refStrength / strength > 10.0F)
                     && !(refBlock.getPlayerRelativeBlockHardness(player, world, refX, refY, refZ) < 0.0F)) {
                     BreakEvent event = ForgeHooks.onBlockBreakEvent(world, player.theItemInWorldManager.getGameType(), player, x, y, z);
                     if (!event.isCanceled()) {
                        ItemToolAbility.Configuration config = this.getConfiguration(stack);
                        ToolPreset preset = config.getActivePreset();
                        preset.harvestAbility.onHarvestBlock(preset.harvestAbilityLevel, world, x, y, z, player, block, meta);
                     }
                  }
               }
            }
         }
      }
   }

   public static void shearBlock(World world, int x, int y, int z, Block block, EntityPlayer player) {
      ItemStack held = player.getHeldItem();
      IShearable target = (IShearable)block;
      if (target.isShearable(held, player.worldObj, x, y, z)) {
         ArrayList<ItemStack> drops = target.onSheared(
            held, player.worldObj, x, y, z, EnchantmentHelper.getEnchantmentLevel(Enchantment.fortune.effectId, held)
         );
         Random rand = new Random();

         for (ItemStack stack : drops) {
            float f = 0.7F;
            double d = rand.nextFloat() * f + (1.0F - f) * 0.5;
            double d1 = rand.nextFloat() * f + (1.0F - f) * 0.5;
            double d2 = rand.nextFloat() * f + (1.0F - f) * 0.5;
            EntityItem entityitem = new EntityItem(player.worldObj, dropX + d, dropY + d1, dropZ + d2, stack);
            entityitem.delayBeforeCanPickup = 10;
            player.worldObj.spawnEntityInWorld(entityitem);
         }

         held.damageItem(1, player);
         player.addStat(StatList.mineBlockStatArray[Block.getIdFromBlock(block)], 1);
      }
   }

   public static void standardDigPost(World world, int x, int y, int z, EntityPlayerMP player) {
      Block block = world.getBlock(x, y, z);
      int l = world.getBlockMetadata(x, y, z);
      world.playAuxSFXAtEntity(player, 2001, x, y, z, Block.getIdFromBlock(block) + (world.getBlockMetadata(x, y, z) << 12));
      boolean removedByPlayer = false;
      if (player.capabilities.isCreativeMode) {
         removedByPlayer = removeBlock(world, x, y, z, false, player);
         player.playerNetServerHandler.sendPacket(new S23PacketBlockChange(x, y, z, world));
      } else {
         ItemStack itemstack = player.getCurrentEquippedItem();
         boolean canHarvest = block.canHarvestBlock(player, l);
         removedByPlayer = removeBlock(world, x, y, z, canHarvest, player);
         if (itemstack != null) {
            itemstack.func_150999_a(world, block, x, y, z, player);
            if (itemstack.stackSize == 0) {
               player.destroyCurrentEquippedItem();
            }
         }

         if (removedByPlayer && canHarvest) {
            try {
               blockCaptureDrops.invoke(block, true);
               block.harvestBlock(world, player, x, y, z, l);

               for (ItemStack stack : (List<ItemStack>)blockCaptureDrops.invoke(block, false)) {
                  block.dropBlockAsItem(world, dropX, dropY, dropZ, stack);
               }
            } catch (IllegalAccessException var13) {
               MainRegistry.logger.error("Failed to capture drops for block " + block, var13);
            } catch (InvocationTargetException var14) {
               MainRegistry.logger.error("Failed to capture drops for block " + block, var14);
            }
         }
      }
   }

   public static boolean removeBlock(World world, int x, int y, int z, boolean canHarvest, EntityPlayerMP player) {
      Block block = world.getBlock(x, y, z);
      int l = world.getBlockMetadata(x, y, z);
      block.onBlockHarvested(world, x, y, z, l, player);
      boolean flag = block.removedByPlayer(world, player, x, y, z, canHarvest);
      if (flag) {
         block.onBlockDestroyedByPlayer(world, x, y, z, l);
      }

      return flag;
   }

   public ItemToolAbility.Configuration getConfiguration(ItemStack stack) {
      ItemToolAbility.Configuration config = new ItemToolAbility.Configuration();
      if (stack != null && stack.hasTagCompound() && stack.stackTagCompound.hasKey("ability") && stack.stackTagCompound.hasKey("abilityPresets")) {
         config.readFromNBT(stack.stackTagCompound);
         config.restrictTo(this.availableAbilities);
         return config;
      } else {
         config.reset(this.availableAbilities);
         return config;
      }
   }

   public void setConfiguration(ItemStack stack, ItemToolAbility.Configuration config) {
      if (stack != null) {
         if (!stack.hasTagCompound()) {
            stack.stackTagCompound = new NBTTagCompound();
         }

         config.writeToNBT(stack.stackTagCompound);
      }
   }

   @Override
   public void receiveControl(EntityPlayer player, ItemStack stack, NBTTagCompound data) {
      ItemToolAbility.Configuration config = new ItemToolAbility.Configuration();
      config.readFromNBT(data);
      config.restrictTo(this.availableAbilities);
      this.setConfiguration(stack, config);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenToolAbility(this.availableAbilities);
   }

   @Override
   public boolean canHandleKeybind(EntityPlayer player, ItemStack stack, HbmKeybinds.EnumKeybind keybind) {
      return player.worldObj.isRemote ? keybind == HbmKeybinds.EnumKeybind.ABILITY_ALT : keybind == HbmKeybinds.EnumKeybind.ABILITY_CYCLE;
   }

   @Override
   public void handleKeybind(EntityPlayer player, ItemStack stack, HbmKeybinds.EnumKeybind keybind, boolean state) {
      if (keybind == HbmKeybinds.EnumKeybind.ABILITY_CYCLE && state) {
         World world = player.worldObj;
         if (!this.canOperate(stack)) {
            return;
         }

         EntityPlayerMP playerMP = (EntityPlayerMP)player;
         MovingObjectPosition mop = EntityDamageUtil.getMouseOver(playerMP, playerMP.theItemInWorldManager.getBlockReachDistance());
         if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
            Block b = world.getBlock(mop.blockX, mop.blockY, mop.blockZ);

            try {
               Method m0 = b.getClass()
                  .getMethod(
                     "onBlockActivated", World.class, int.class, int.class, int.class, EntityPlayer.class, int.class, float.class, float.class, float.class
                  );
               Method m1 = Block.class
                  .getMethod(
                     "onBlockActivated", World.class, int.class, int.class, int.class, EntityPlayer.class, int.class, float.class, float.class, float.class
                  );
               if (m0.getDeclaringClass() != m1.getDeclaringClass()) {
                  return;
               }
            } catch (Throwable var12) {
            }

            try {
               Method m0 = b.getClass()
                  .getMethod(
                     "func_149727_a", World.class, int.class, int.class, int.class, EntityPlayer.class, int.class, float.class, float.class, float.class
                  );
               Method m1 = Block.class
                  .getMethod(
                     "func_149727_a", World.class, int.class, int.class, int.class, EntityPlayer.class, int.class, float.class, float.class, float.class
                  );
               if (m0.getDeclaringClass() != m1.getDeclaringClass()) {
                  return;
               }
            } catch (Throwable var11) {
            }
         }

         ItemToolAbility.Configuration config = this.getConfiguration(stack);
         if (config.presets.size() < 2 || world.isRemote) {
            return;
         }

         if (player.isSneaking()) {
            config.currentPreset = 0;
         } else {
            config.currentPreset = (config.currentPreset + 1) % config.presets.size();
         }

         this.setConfiguration(stack, config);
         PacketDispatcher.wrapper.sendTo(new PlayerInformPacket(config.getActivePreset().getMessage(), 11), playerMP);
         world.playSoundAtEntity(player, "random.orb", 0.25F, config.getActivePreset().isNone() ? 0.75F : 1.25F);
      }
   }

   @Override
   public void handleKeybindClient(EntityPlayer player, ItemStack stack, HbmKeybinds.EnumKeybind keybind, boolean state) {
      if (state) {
         player.openGui(MainRegistry.instance, 0, player.worldObj, 0, 0, 0);
      }
   }

   @Override
   public void renderHUD(Pre event, ElementType type, EntityPlayer player, ItemStack stack) {
      if (type == ElementType.CROSSHAIRS) {
         ItemToolAbility.Configuration config = this.getConfiguration(stack);
         ToolPreset preset = config.getActivePreset();
         Tuple.Pair<Integer, Integer> uv = abilityGui.get(preset.areaAbility);
         if (uv != null) {
            GuiIngame gui = Minecraft.getMinecraft().ingameGUI;
            int size = 16;
            int ox = ClientConfig.TOOL_HUD_INDICATOR_X.get();
            int oy = ClientConfig.TOOL_HUD_INDICATOR_Y.get();
            GL11.glPushMatrix();
            Minecraft.getMinecraft().renderEngine.bindTexture(GUIScreenToolAbility.texture);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(775, 769, 1, 0);
            gui.drawTexturedModalRect(
               event.resolution.getScaledWidth() / 2 - size - 8 + ox, event.resolution.getScaledHeight() / 2 + 8 + oy, uv.key, uv.value, size, size
            );
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glDisable(3042);
            GL11.glPopMatrix();
            Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
         }
      }
   }

   static {
      abilityGui.put(IToolAreaAbility.RECURSION, new Tuple.Pair<>(0, 138));
      abilityGui.put(IToolAreaAbility.HAMMER, new Tuple.Pair<>(16, 138));
      abilityGui.put(IToolAreaAbility.HAMMER_FLAT, new Tuple.Pair<>(32, 138));
      abilityGui.put(IToolAreaAbility.EXPLOSION, new Tuple.Pair<>(48, 138));
   }

   public static class Configuration {
      public List<ToolPreset> presets;
      public int currentPreset;

      public Configuration() {
         this.presets = null;
         this.currentPreset = 0;
      }

      public Configuration(List<ToolPreset> presets, int currentPreset) {
         this.presets = presets;
         this.currentPreset = currentPreset;
      }

      public void writeToNBT(NBTTagCompound nbt) {
         nbt.setInteger("ability", this.currentPreset);
         NBTTagList nbtPresets = new NBTTagList();

         for (ToolPreset preset : this.presets) {
            NBTTagCompound nbtPreset = new NBTTagCompound();
            preset.writeToNBT(nbtPreset);
            nbtPresets.appendTag(nbtPreset);
         }

         nbt.setTag("abilityPresets", nbtPresets);
      }

      public void readFromNBT(NBTTagCompound nbt) {
         this.currentPreset = nbt.getInteger("ability");
         NBTTagList nbtPresets = nbt.getTagList("abilityPresets", 10);
         int numPresets = Math.min(nbtPresets.tagCount(), 99);
         this.presets = new ArrayList<>(numPresets);

         for (int i = 0; i < numPresets; i++) {
            NBTTagCompound nbtPreset = nbtPresets.getCompoundTagAt(i);
            ToolPreset preset = new ToolPreset();
            preset.readFromNBT(nbtPreset);
            this.presets.add(preset);
         }

         this.currentPreset = Math.max(0, Math.min(this.currentPreset, this.presets.size() - 1));
      }

      public void reset(AvailableAbilities availableAbilities) {
         this.currentPreset = 0;
         this.presets = new ArrayList<>(availableAbilities.size());
         this.presets.add(new ToolPreset());
         availableAbilities.getToolAreaAbilities().forEach((ability, level) -> {
            if (ability != IToolAreaAbility.NONE) {
               this.presets.add(new ToolPreset(ability, level, IToolHarvestAbility.NONE, 0));
            }
         });
         availableAbilities.getToolHarvestAbilities().forEach((ability, level) -> {
            if (ability != IToolHarvestAbility.NONE) {
               this.presets.add(new ToolPreset(IToolAreaAbility.NONE, 0, ability, level));
            }
         });
         this.presets
            .sort(
               Comparator.<ToolPreset, IToolHarvestAbility>comparing(p -> p.harvestAbility)
                  .thenComparingInt(p -> p.harvestAbilityLevel)
                  .thenComparing(p -> p.areaAbility)
                  .thenComparingInt(p -> p.areaAbilityLevel)
            );
      }

      public void restrictTo(AvailableAbilities availableAbilities) {
         for (ToolPreset preset : this.presets) {
            preset.restrictTo(availableAbilities);
         }
      }

      public ToolPreset getActivePreset() {
         return this.presets.get(this.currentPreset);
      }
   }

   public static enum EnumToolType {
      PICKAXE(
         Sets.newHashSet(new Material[]{Material.iron, Material.anvil, Material.rock, Material.glass}),
         Sets.newHashSet(
            new Block[]{
               Blocks.cobblestone,
               Blocks.double_stone_slab,
               Blocks.stone_slab,
               Blocks.stone,
               Blocks.sandstone,
               Blocks.mossy_cobblestone,
               Blocks.iron_ore,
               Blocks.iron_block,
               Blocks.coal_ore,
               Blocks.gold_block,
               Blocks.gold_ore,
               Blocks.diamond_ore,
               Blocks.diamond_block,
               Blocks.ice,
               Blocks.netherrack,
               Blocks.lapis_ore,
               Blocks.lapis_block,
               Blocks.redstone_ore,
               Blocks.lit_redstone_ore,
               Blocks.rail,
               Blocks.detector_rail,
               Blocks.golden_rail,
               Blocks.activator_rail
            }
         )
      ),
      AXE(
         Sets.newHashSet(new Material[]{Material.wood, Material.plants, Material.vine}),
         Sets.newHashSet(new Block[]{Blocks.planks, Blocks.bookshelf, Blocks.log, Blocks.log2, Blocks.chest, Blocks.pumpkin, Blocks.lit_pumpkin})
      ),
      SHOVEL(
         Sets.newHashSet(new Material[]{Material.clay, Material.sand, Material.ground, Material.snow, Material.craftedSnow}),
         Sets.newHashSet(
            new Block[]{
               Blocks.grass,
               Blocks.dirt,
               Blocks.sand,
               Blocks.gravel,
               Blocks.snow_layer,
               Blocks.snow,
               Blocks.clay,
               Blocks.farmland,
               Blocks.soul_sand,
               Blocks.mycelium
            }
         )
      ),
      MINER(
         Sets.newHashSet(
            new Material[]{
               Material.grass,
               Material.iron,
               Material.anvil,
               Material.glass,
               Material.rock,
               Material.clay,
               Material.sand,
               Material.ground,
               Material.snow,
               Material.craftedSnow
            }
         )
      );

      public Set<Material> materials = new HashSet<>();
      public Set<Block> blocks = new HashSet<>();

      private EnumToolType(Set<Material> materials) {
         this.materials = materials;
      }

      private EnumToolType(Set<Material> materials, Set<Block> blocks) {
         this.materials = materials;
         this.blocks = blocks;
      }
   }
}
