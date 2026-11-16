package com.hbm.extprop;

import com.hbm.config.RadiationConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.mob.EntityDuck;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.util.ChatBuilder;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

public class HbmLivingProps implements IExtendedEntityProperties {
   public static final String key = "NTM_EXT_LIVING";
   public static final UUID digamma_UUID = UUID.fromString("2a3d8aec-5ab9-4218-9b8b-ca812bdf378b");
   public EntityLivingBase entity;
   private float radiation;
   private float digamma;
   private int asbestos;
   public static final int maxAsbestos = 72000;
   private int blacklung;
   public static final int maxBlacklung = 144000;
   private float radEnv;
   private float radBuf;
   private int contagion;
   private int oil;
   public int fire;
   public int phosphorus;
   public int balefire;
   public int blackFire;
   private List<HbmLivingProps.ContaminationEffect> contamination = new ArrayList<>();

   public HbmLivingProps(EntityLivingBase entity) {
      this.entity = entity;
   }

   public static HbmLivingProps registerData(EntityLivingBase entity) {
      entity.registerExtendedProperties("NTM_EXT_LIVING", new HbmLivingProps(entity));
      return (HbmLivingProps)entity.getExtendedProperties("NTM_EXT_LIVING");
   }

   public static HbmLivingProps getData(EntityLivingBase entity) {
      HbmLivingProps props = (HbmLivingProps)entity.getExtendedProperties("NTM_EXT_LIVING");
      return props != null ? props : registerData(entity);
   }

   public static float getRadiation(EntityLivingBase entity) {
      return !RadiationConfig.enableContamination ? 0.0F : getData(entity).radiation;
   }

   public static void setRadiation(EntityLivingBase entity, float rad) {
      if (RadiationConfig.enableContamination) {
         getData(entity).radiation = rad;
      }
   }

   public static void incrementRadiation(EntityLivingBase entity, float rad) {
      if (RadiationConfig.enableContamination) {
         HbmLivingProps data = getData(entity);
         float radiation = getData(entity).radiation + rad;
         if (radiation > 2500.0F) {
            radiation = 2500.0F;
         }

         if (radiation < 0.0F) {
            radiation = 0.0F;
         }

         setRadiation(entity, radiation);
      }
   }

   public static float getRadEnv(EntityLivingBase entity) {
      return getData(entity).radEnv;
   }

   public static void setRadEnv(EntityLivingBase entity, float rad) {
      getData(entity).radEnv = rad;
   }

   public static float getRadBuf(EntityLivingBase entity) {
      return getData(entity).radBuf;
   }

   public static void setRadBuf(EntityLivingBase entity, float rad) {
      getData(entity).radBuf = rad;
   }

   public static List<HbmLivingProps.ContaminationEffect> getCont(EntityLivingBase entity) {
      return getData(entity).contamination;
   }

   public static void addCont(EntityLivingBase entity, HbmLivingProps.ContaminationEffect cont) {
      getData(entity).contamination.add(cont);
   }

   public static float getDigamma(EntityLivingBase entity) {
      return getData(entity).digamma;
   }

   public static void setDigamma(EntityLivingBase entity, float digamma) {
      if (!entity.worldObj.isRemote) {
         if (entity instanceof EntityDuck) {
            digamma = 0.0F;
         }

         getData(entity).digamma = digamma;
         float healthMod = (float)Math.pow(0.5, digamma) - 1.0F;
         IAttributeInstance attributeinstance = entity.getAttributeMap().getAttributeInstance(SharedMonsterAttributes.maxHealth);

         try {
            attributeinstance.removeModifier(attributeinstance.getModifier(digamma_UUID));
         } catch (Exception var5) {
         }

         attributeinstance.applyModifier(new AttributeModifier(digamma_UUID, "digamma", healthMod, 2));
         if (entity.getHealth() > entity.getMaxHealth() && entity.getMaxHealth() > 0.0F) {
            entity.setHealth(entity.getMaxHealth());
         }

         if ((entity.getMaxHealth() <= 0.0F || digamma >= 10.0F) && entity.isEntityAlive()) {
            entity.setAbsorptionAmount(0.0F);
            entity.attackEntityFrom(ModDamageSource.digamma, 500.0F);
            entity.setHealth(0.0F);
            entity.onDeath(ModDamageSource.digamma);
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "sweat");
            data.setInteger("count", 50);
            data.setInteger("block", Block.getIdFromBlock(Blocks.soul_sand));
            data.setInteger("entity", entity.getEntityId());
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, 0.0, 0.0, 0.0), new TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, 50.0)
            );
         }

         if (entity instanceof EntityPlayer) {
            float di = getData(entity).digamma;
            if (di > 0.0F) {
               ((EntityPlayer)entity).triggerAchievement(MainRegistry.digammaSee);
            }

            if (di >= 2.0F) {
               ((EntityPlayer)entity).triggerAchievement(MainRegistry.digammaFeel);
            }

            if (di >= 10.0F) {
               ((EntityPlayer)entity).triggerAchievement(MainRegistry.digammaKnow);
            }
         }
      }
   }

   public static void incrementDigamma(EntityLivingBase entity, float digamma) {
      if (entity instanceof EntityDuck) {
         digamma = 0.0F;
      }

      HbmLivingProps data = getData(entity);
      float dRad = getDigamma(entity) + digamma;
      if (dRad > 10.0F) {
         dRad = 10.0F;
      }

      if (dRad < 0.0F) {
         dRad = 0.0F;
      }

      setDigamma(entity, dRad);
   }

   public static int getAsbestos(EntityLivingBase entity) {
      return RadiationConfig.disableAsbestos ? 0 : getData(entity).asbestos;
   }

   public static void setAsbestos(EntityLivingBase entity, int asbestos) {
      if (!RadiationConfig.disableAsbestos) {
         getData(entity).asbestos = asbestos;
         if (asbestos >= 72000) {
            getData(entity).asbestos = 0;
            entity.attackEntityFrom(ModDamageSource.asbestos, 1000.0F);
         }
      }
   }

   public static void incrementAsbestos(EntityLivingBase entity, int asbestos) {
      if (!RadiationConfig.disableAsbestos) {
         setAsbestos(entity, getAsbestos(entity) + asbestos);
         if (entity instanceof EntityPlayerMP) {
            PacketDispatcher.wrapper
               .sendTo(
                  new PlayerInformPacket(ChatBuilder.start("").nextTranslation("info.asbestos").color(EnumChatFormatting.RED).flush(), 12, 3000),
                  (EntityPlayerMP)entity
               );
         }
      }
   }

   public static int getBlackLung(EntityLivingBase entity) {
      return RadiationConfig.disableCoal ? 0 : getData(entity).blacklung;
   }

   public static void setBlackLung(EntityLivingBase entity, int blacklung) {
      if (!RadiationConfig.disableCoal) {
         getData(entity).blacklung = blacklung;
         if (blacklung >= 144000) {
            getData(entity).blacklung = 0;
            entity.attackEntityFrom(ModDamageSource.blacklung, 1000.0F);
         }
      }
   }

   public static void incrementBlackLung(EntityLivingBase entity, int blacklung) {
      if (!RadiationConfig.disableCoal) {
         setBlackLung(entity, getBlackLung(entity) + blacklung);
         if (entity instanceof EntityPlayerMP) {
            PacketDispatcher.wrapper
               .sendTo(
                  new PlayerInformPacket(ChatBuilder.start("").nextTranslation("info.coaldust").color(EnumChatFormatting.RED).flush(), 12, 3000),
                  (EntityPlayerMP)entity
               );
         }
      }
   }

   public static int getContagion(EntityLivingBase entity) {
      return !ServerConfig.ENABLE_MKU.get() ? 0 : getData(entity).contagion;
   }

   public static void setContagion(EntityLivingBase entity, int contageon) {
      getData(entity).contagion = contageon;
   }

   public static int getOil(EntityLivingBase entity) {
      return getData(entity).oil;
   }

   public static void setOil(EntityLivingBase entity, int oil) {
      getData(entity).oil = oil;
   }

   public void init(Entity entity, World world) {
   }

   public void serialize(ByteBuf buf) {
      buf.writeFloat(this.radiation);
      buf.writeFloat(this.digamma);
      buf.writeInt(this.asbestos);
      buf.writeInt(this.contagion);
      buf.writeInt(this.blacklung);
      buf.writeInt(this.oil);
      buf.writeInt(this.contamination.size());

      for (HbmLivingProps.ContaminationEffect contaminationEffect : this.contamination) {
         contaminationEffect.serialize(buf);
      }
   }

   public void deserialize(ByteBuf buf) {
      if (buf.readableBytes() > 0) {
         this.radiation = buf.readFloat();
         this.digamma = buf.readFloat();
         this.asbestos = buf.readInt();
         this.contagion = buf.readInt();
         this.blacklung = buf.readInt();
         this.oil = buf.readInt();
         int size = buf.readInt();

         for (int i = 0; i < size; i++) {
            this.contamination.add(HbmLivingProps.ContaminationEffect.deserialize(buf));
         }
      }
   }

   @Deprecated
   public void saveNBTData(NBTTagCompound nbt) {
      NBTTagCompound props = new NBTTagCompound();
      props.setFloat("hfr_radiation", this.radiation);
      props.setFloat("hfr_digamma", this.digamma);
      props.setInteger("hfr_asbestos", this.asbestos);
      if (ServerConfig.ENABLE_MKU.get()) {
         props.setInteger("hfr_contagion", this.contagion);
      }

      props.setInteger("hfr_blacklung", this.blacklung);
      props.setInteger("hfr_oil", this.oil);
      props.setInteger("hfr_fire", this.fire);
      props.setInteger("hfr_phosphorus", this.phosphorus);
      props.setInteger("hfr_balefire", this.balefire);
      props.setInteger("hfr_blackfire", this.blackFire);
      props.setInteger("hfr_cont_count", this.contamination.size());

      for (int i = 0; i < this.contamination.size(); i++) {
         this.contamination.get(i).save(props, i);
      }

      nbt.setTag("HbmLivingProps", props);
   }

   @Deprecated
   public void loadNBTData(NBTTagCompound nbt) {
      NBTTagCompound props = (NBTTagCompound)nbt.getTag("HbmLivingProps");
      if (props != null) {
         this.radiation = props.getFloat("hfr_radiation");
         this.digamma = props.getFloat("hfr_digamma");
         this.asbestos = props.getInteger("hfr_asbestos");
         if (ServerConfig.ENABLE_MKU.get()) {
            this.contagion = props.getInteger("hfr_contagion");
         }

         this.blacklung = props.getInteger("hfr_blacklung");
         this.oil = props.getInteger("hfr_oil");
         this.fire = props.getInteger("hfr_fire");
         this.phosphorus = props.getInteger("hfr_phosphorus");
         this.balefire = props.getInteger("hfr_balefire");
         this.blackFire = props.getInteger("hfr_blackfire");
         int cont = props.getInteger("hfr_cont_count");

         for (int i = 0; i < cont; i++) {
            this.contamination.add(HbmLivingProps.ContaminationEffect.load(props, i));
         }
      }
   }

   public static class ContaminationEffect {
      public float maxRad;
      public int maxTime;
      public int time;
      public boolean ignoreArmor;

      public ContaminationEffect(float rad, int time, boolean ignoreArmor) {
         this.maxRad = rad;
         this.maxTime = this.time = time;
         this.ignoreArmor = ignoreArmor;
      }

      public float getRad() {
         return this.maxRad * ((float)this.time / this.maxTime);
      }

      public void serialize(ByteBuf buf) {
         buf.writeFloat(this.maxRad);
         buf.writeInt(this.maxTime);
         buf.writeInt(this.time);
         buf.writeBoolean(this.ignoreArmor);
      }

      public static HbmLivingProps.ContaminationEffect deserialize(ByteBuf buf) {
         float maxRad = buf.readFloat();
         int maxTime = buf.readInt();
         int time = buf.readInt();
         boolean ignoreArmor = buf.readBoolean();
         HbmLivingProps.ContaminationEffect effect = new HbmLivingProps.ContaminationEffect(maxRad, maxTime, ignoreArmor);
         effect.time = time;
         return effect;
      }

      public void save(NBTTagCompound nbt, int index) {
         NBTTagCompound me = new NBTTagCompound();
         me.setFloat("maxRad", this.maxRad);
         me.setInteger("maxTime", this.maxTime);
         me.setInteger("time", this.time);
         me.setBoolean("ignoreArmor", this.ignoreArmor);
         nbt.setTag("cont_" + index, me);
      }

      public static HbmLivingProps.ContaminationEffect load(NBTTagCompound nbt, int index) {
         NBTTagCompound me = (NBTTagCompound)nbt.getTag("cont_" + index);
         float maxRad = me.getFloat("maxRad");
         int maxTime = nbt.getInteger("maxTime");
         int time = nbt.getInteger("time");
         boolean ignoreArmor = nbt.getBoolean("ignoreArmor");
         HbmLivingProps.ContaminationEffect effect = new HbmLivingProps.ContaminationEffect(maxRad, maxTime, ignoreArmor);
         effect.time = time;
         return effect;
      }
   }
}
