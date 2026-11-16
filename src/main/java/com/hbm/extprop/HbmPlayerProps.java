package com.hbm.extprop;

import com.hbm.entity.train.EntityRailCarBase;
import com.hbm.handler.ArmorModHandler;
import com.hbm.handler.HbmKeybinds;
import com.hbm.items.armor.ItemModShield;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

public class HbmPlayerProps implements IExtendedEntityProperties {
   public static final String key = "NTM_EXT_PLAYER";
   public EntityPlayer player;
   public boolean enableHUD = true;
   public boolean enableBackpack = true;
   public boolean enableMagnet = true;
   private boolean[] keysPressed = new boolean[HbmKeybinds.EnumKeybind.values().length];
   public boolean dashActivated = true;
   public int dashCooldown = 0;
   public int totalDashCount = 0;
   public int stamina = 0;
   public static final int dashCooldownLength = 5;
   public int plinkCooldown = 0;
   public static final int plinkCooldownLength = 10;
   public float shield = 0.0F;
   public float maxShield = 0.0F;
   public int lastDamage = 0;
   public static final float shieldCap = 100.0F;
   public int reputation;
   public boolean isOnLadder = false;
   public int grenadeDeployment;
   public int maskManTimer = 0;

   public HbmPlayerProps(EntityPlayer player) {
      this.player = player;
   }

   public static HbmPlayerProps registerData(EntityPlayer player) {
      player.registerExtendedProperties("NTM_EXT_PLAYER", new HbmPlayerProps(player));
      return (HbmPlayerProps)player.getExtendedProperties("NTM_EXT_PLAYER");
   }

   public static HbmPlayerProps getData(EntityPlayer player) {
      HbmPlayerProps props = (HbmPlayerProps)player.getExtendedProperties("NTM_EXT_PLAYER");
      return props != null ? props : registerData(player);
   }

   public boolean getKeyPressed(HbmKeybinds.EnumKeybind key) {
      return this.keysPressed[key.ordinal()];
   }

   public boolean isJetpackActive() {
      return this.enableBackpack && this.getKeyPressed(HbmKeybinds.EnumKeybind.JETPACK);
   }

   public boolean isMagnetActive() {
      return this.enableMagnet;
   }

   public void setKeyPressed(HbmKeybinds.EnumKeybind key, boolean pressed) {
      if (!this.getKeyPressed(key) && pressed) {
         if (key == HbmKeybinds.EnumKeybind.TOGGLE_JETPACK && !this.player.worldObj.isRemote) {
            this.enableBackpack = !this.enableBackpack;
            if (this.enableBackpack) {
               PacketDispatcher.wrapper.sendTo(new PlayerInformPacket(EnumChatFormatting.GREEN + "Jetpack ON", 5, 1000), (EntityPlayerMP)this.player);
            } else {
               PacketDispatcher.wrapper.sendTo(new PlayerInformPacket(EnumChatFormatting.RED + "Jetpack OFF", 5, 1000), (EntityPlayerMP)this.player);
            }
         }

         if (key == HbmKeybinds.EnumKeybind.TOGGLE_MAGNET && !this.player.worldObj.isRemote) {
            this.enableMagnet = !this.enableMagnet;
            if (this.enableMagnet) {
               PacketDispatcher.wrapper.sendTo(new PlayerInformPacket(EnumChatFormatting.GREEN + "Magnet ON", 6, 1000), (EntityPlayerMP)this.player);
            } else {
               PacketDispatcher.wrapper.sendTo(new PlayerInformPacket(EnumChatFormatting.RED + "Magnet OFF", 6, 1000), (EntityPlayerMP)this.player);
            }
         }

         if (key == HbmKeybinds.EnumKeybind.TOGGLE_HEAD && !this.player.worldObj.isRemote) {
            this.enableHUD = !this.enableHUD;
            if (this.enableHUD) {
               PacketDispatcher.wrapper.sendTo(new PlayerInformPacket(EnumChatFormatting.GREEN + "HUD ON", 7, 1000), (EntityPlayerMP)this.player);
            } else {
               PacketDispatcher.wrapper.sendTo(new PlayerInformPacket(EnumChatFormatting.RED + "HUD OFF", 7, 1000), (EntityPlayerMP)this.player);
            }
         }

         if (key == HbmKeybinds.EnumKeybind.TRAIN
            && !this.player.worldObj.isRemote
            && this.player.ridingEntity != null
            && this.player.ridingEntity instanceof EntityRailCarBase
            && this.player.ridingEntity instanceof IGUIProvider) {
            FMLNetworkHandler.openGui(this.player, MainRegistry.instance, 0, this.player.worldObj, this.player.ridingEntity.getEntityId(), 0, 0);
         }
      }

      this.keysPressed[key.ordinal()] = pressed;
   }

   public void setDashCooldown(int cooldown) {
      this.dashCooldown = cooldown;
   }

   public int getDashCooldown() {
      return this.dashCooldown;
   }

   public void setStamina(int stamina) {
      this.stamina = stamina;
   }

   public int getStamina() {
      return this.stamina;
   }

   public void setDashCount(int count) {
      this.totalDashCount = count;
   }

   public int getDashCount() {
      return this.totalDashCount;
   }

   public static void plink(EntityPlayer player, String sound, float volume, float pitch) {
      HbmPlayerProps props = getData(player);
      if (props.plinkCooldown <= 0) {
         player.worldObj.playSoundAtEntity(player, sound, volume, pitch);
         props.plinkCooldown = 10;
      }
   }

   public float getEffectiveMaxShield() {
      float max = this.maxShield;
      if (this.player.getCurrentArmor(2) != null) {
         ItemStack[] mods = ArmorModHandler.pryMods(this.player.getCurrentArmor(2));
         if (mods[6] != null && mods[6].getItem() instanceof ItemModShield) {
            ItemModShield mod = (ItemModShield)mods[6].getItem();
            max += mod.shield;
         }
      }

      return max;
   }

   public void init(Entity entity, World world) {
   }

   public void serialize(ByteBuf buf) {
      buf.writeFloat(this.shield);
      buf.writeFloat(this.maxShield);
      buf.writeBoolean(this.enableBackpack);
      buf.writeBoolean(this.enableHUD);
      buf.writeInt(this.reputation);
      buf.writeBoolean(this.isOnLadder);
      buf.writeBoolean(this.enableMagnet);
   }

   public void deserialize(ByteBuf buf) {
      if (buf.readableBytes() > 0) {
         this.shield = buf.readFloat();
         this.maxShield = buf.readFloat();
         this.enableBackpack = buf.readBoolean();
         this.enableHUD = buf.readBoolean();
         this.reputation = buf.readInt();
         this.isOnLadder = buf.readBoolean();
         this.enableMagnet = buf.readBoolean();
      }
   }

   @Deprecated
   public void saveNBTData(NBTTagCompound nbt) {
      NBTTagCompound props = new NBTTagCompound();
      props.setFloat("shield", this.shield);
      props.setFloat("maxShield", this.maxShield);
      props.setBoolean("enableBackpack", this.enableBackpack);
      props.setBoolean("enableMagnet", this.enableMagnet);
      props.setBoolean("enableHUD", this.enableHUD);
      props.setInteger("reputation", this.reputation);
      props.setBoolean("isOnLadder", this.isOnLadder);
      props.setInteger("maskManTimer", this.maskManTimer);
      nbt.setTag("HbmPlayerProps", props);
   }

   @Deprecated
   public void loadNBTData(NBTTagCompound nbt) {
      NBTTagCompound props = (NBTTagCompound)nbt.getTag("HbmPlayerProps");
      if (props != null) {
         this.shield = props.getFloat("shield");
         this.maxShield = props.getFloat("maxShield");
         this.enableBackpack = props.getBoolean("enableBackpack");
         this.enableMagnet = props.getBoolean("enableMagnet");
         this.enableHUD = props.getBoolean("enableHUD");
         this.reputation = props.getInteger("reputation");
         this.isOnLadder = props.getBoolean("isOnLadder");
         this.maskManTimer = props.getInteger("maskManTimer");
      }
   }
}
