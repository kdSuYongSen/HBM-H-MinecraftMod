package com.hbm.blocks.machine;

import api.hbm.block.IToolable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.machine.TileEntityMachineAutosaw;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class MachineAutosaw extends BlockContainer implements ILookOverlay, ITooltipProvider, IToolable {
   public MachineAutosaw() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityMachineAutosaw();
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isRemote && !player.isSneaking()) {
         if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof IItemFluidIdentifier) {
            TileEntityMachineAutosaw saw = (TileEntityMachineAutosaw)world.getTileEntity(x, y, z);
            FluidType type = ((IItemFluidIdentifier)player.getHeldItem().getItem()).getType(world, x, y, z, player.getHeldItem());
            if (TileEntityMachineAutosaw.acceptedFuels.contains(type)) {
               saw.tank.setTankType(type);
               saw.markDirty();
               player.addChatComponentMessage(
                  new ChatComponentText("Changed type to ")
                     .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
                     .appendSibling(new ChatComponentTranslation(type.getConditionalName(), new Object[0]))
                     .appendSibling(new ChatComponentText("!"))
               );
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.SCREWDRIVER) {
         return false;
      } else {
         TileEntity te = world.getTileEntity(x, y, z);
         if (!(te instanceof TileEntityMachineAutosaw)) {
            return false;
         } else {
            TileEntityMachineAutosaw saw = (TileEntityMachineAutosaw)te;
            saw.isSuspended = !saw.isSuspended;
            saw.markDirty();
            return true;
         }
      }
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityMachineAutosaw) {
         TileEntityMachineAutosaw saw = (TileEntityMachineAutosaw)te;
         List<String> text = new ArrayList<>();
         text.add(saw.tank.getTankType().getLocalizedName() + ": " + saw.tank.getFill() + "/" + saw.tank.getMaxFill() + "mB");
         if (saw.isSuspended) {
            text.add(EnumChatFormatting.RED + "! " + I18nUtil.resolveKey(this.getUnlocalizedName() + ".suspended") + " !");
         }

         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
