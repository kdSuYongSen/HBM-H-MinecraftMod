package com.hbm.items.armor;

import com.hbm.render.model.ModelBackTesla;
import com.hbm.tileentity.machine.TileEntityTesla;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderPlayerEvent.SetArmorModel;

public class ItemModTesla extends ItemArmorMod {
   private ModelBackTesla modelTesla;
   public List<double[]> targets = new ArrayList<>();

   public ItemModTesla() {
      super(1, false, true, false, false);
   }

   @Override
   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.YELLOW + "Zaps nearby entities (requires full electric set)");
      list.add("");
      super.addInformation(itemstack, player, list, bool);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addDesc(List list, ItemStack stack, ItemStack armor) {
      list.add(EnumChatFormatting.YELLOW + stack.getDisplayName() + " (zaps nearby entities)");
   }

   @Override
   public void modUpdate(EntityLivingBase entity, ItemStack armor) {
      if (!entity.worldObj.isRemote
         && entity instanceof EntityPlayer
         && armor.getItem() instanceof ArmorFSBPowered
         && ArmorFSBPowered.hasFSBArmor((EntityPlayer)entity)) {
         this.targets = TileEntityTesla.zap(entity.worldObj, entity.posX, entity.posY + 1.25, entity.posZ, 5.0, entity);
         if (this.targets != null && !this.targets.isEmpty() && entity.getRNG().nextInt(5) == 0) {
            armor.damageItem(1, entity);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void modRender(SetArmorModel event, ItemStack armor) {
      if (this.modelTesla == null) {
         this.modelTesla = new ModelBackTesla();
      }

      RenderPlayer renderer = event.renderer;
      ModelBiped model = renderer.modelArmor;
      EntityPlayer player = event.entityPlayer;
      this.modelTesla.isSneak = model.isSneak;
      float interp = event.partialRenderTick;
      float yawHead = player.prevRotationYawHead + (player.rotationYawHead - player.prevRotationYawHead) * interp;
      float yawOffset = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * interp;
      float yaw = yawHead - yawOffset;
      float yawWrapped = MathHelper.wrapAngleTo180_float(yawHead - yawOffset);
      float pitch = player.rotationPitch;
      this.modelTesla.render(event.entityPlayer, 0.0F, 0.0F, yawWrapped, yaw, pitch, 0.0625F);
   }
}
