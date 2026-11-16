package com.hbm.sound;

import com.hbm.items.machine.ItemCassette;
import com.hbm.tileentity.machine.TileEntityMachineSiren;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound.AttenuationType;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

public class SoundLoopSiren extends SoundLoopMachine {
   public static List<SoundLoopSiren> list = new ArrayList<>();
   public float intendedVolume;
   public ItemCassette.SoundType type;

   public SoundLoopSiren(ResourceLocation path, TileEntity te, ItemCassette.SoundType type) {
      super(path, te);
      list.add(this);
      this.intendedVolume = 10.0F;
      this.field_147666_i = AttenuationType.NONE;
      this.type = type;
   }

   @Override
   public void update() {
      super.update();
      EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
      float f = 0.0F;
      if (player != null) {
         f = (float)Math.sqrt(Math.pow(this.xPosF - player.posX, 2.0) + Math.pow(this.yPosF - player.posY, 2.0) + Math.pow(this.zPosF - player.posZ, 2.0));
         this.volume = this.func(f, this.intendedVolume);
      } else {
         this.volume = this.intendedVolume;
      }

      if (this.te instanceof TileEntityMachineSiren) {
         this.setRepeat(this.type.name().equals(ItemCassette.SoundType.LOOP.name()));
      } else {
         this.donePlaying = true;
      }
   }

   public TileEntity getTE() {
      return this.te;
   }

   public void endSound() {
      this.donePlaying = true;
   }

   public String getPath() {
      return this.field_147664_a.getResourceDomain() + ":" + this.field_147664_a.getResourcePath();
   }

   public void setRepeat(boolean b) {
      this.repeat = b;
   }

   public void setRepeatDelay(int i) {
      this.field_147665_h = i;
   }

   public float func(float f, float v) {
      return f / v * -2.0F + 2.0F;
   }
}
