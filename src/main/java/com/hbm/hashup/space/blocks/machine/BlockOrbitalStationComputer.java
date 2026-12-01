// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/BlockOrbitalStationComputer.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.hashup.space.api.tile.IPropulsion;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import com.hbm.hashup.space.handler.SpaceThreeInts;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.main.MainRegistry;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStationComputer;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class BlockOrbitalStationComputer extends BlockDummyable implements ILookOverlay {
   public BlockOrbitalStationComputer(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityOrbitalStationComputer();
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 0, 0, 0, 0, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!CelestialBody.inOrbit(world)) {
         return false;
      } else if (world.isRemote) {
         return true;
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(te instanceof TileEntityOrbitalStationComputer)) {
               return false;
            } else {
               TileEntityOrbitalStationComputer computer = (TileEntityOrbitalStationComputer)te;
               if (computer.isTravelling()) {
                  return false;
               } else {
                  ItemStack heldStack = player.getHeldItem();
                  if (heldStack != null && heldStack.getItem() instanceof ItemVOTVdrive) {
                     if (computer.slots[0] != null) {
                        return false;
                     }

                     ItemVOTVdrive.Destination destination = ItemVOTVdrive.getDestination(heldStack);
                     if (destination.body == SolarSystem.Body.ORBIT) {
                        return false;
                     }

                     if (!computer.travelTo(destination.body.getBody(), heldStack.copy())) {
                        return false;
                     }

                     heldStack.stackSize = 0;
                     world.playSoundEffect(x, y, z, "hbm:item.upgradePlug", 1.0F, 1.0F);
                  } else if (heldStack == null && computer.slots[0] != null) {
                     if (!player.inventory.addItemStackToInventory(computer.slots[0].copy())) {
                        player.dropPlayerItemWithRandomChoice(computer.slots[0].copy(), false);
                     }

                     computer.slots[0] = null;
                     computer.markChanged();
                  } else {
                     FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, pos[0], pos[1], pos[2]);
                  }

                  return true;
               }
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      if (!CelestialBody.inOrbit(world)) {
         List<String> text = new ArrayList<>();
         text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! " + I18nUtil.resolveKey("atmosphere.noOrbit") + " ! ! !");
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos != null) {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (te instanceof TileEntityOrbitalStationComputer) {
               TileEntityOrbitalStationComputer computer = (TileEntityOrbitalStationComputer)te;
               OrbitalStation station = OrbitalStation.clientStation;
               double progress = station.getUnscaledProgress(0.0F);
               List<String> text = new ArrayList<>();
               if (!station.hasEngines) {
                  text.add(EnumChatFormatting.RED + "No engines available");
               } else if (station.errorsAt.size() > 0) {
                  for (SpaceThreeInts errorAt : station.errorsAt) {
                     TileEntity error = world.getTileEntity(errorAt.x, errorAt.y, errorAt.z);
                     if (error != null && error instanceof IPropulsion) {
                        ((IPropulsion)error).addErrors(text);
                     }
                  }
               } else if (progress > 0.0) {
                  if (station.state == OrbitalStation.StationState.LEAVING) {
                     text.add(
                        EnumChatFormatting.AQUA
                           + I18nUtil.resolveKey("station.engage")
                           + ": "
                           + EnumChatFormatting.RESET
                           + I18nUtil.resolveKey("body." + station.target.name)
                     );
                  } else if (station.state == OrbitalStation.StationState.ARRIVING) {
                     text.add(EnumChatFormatting.AQUA + I18nUtil.resolveKey("station.disengage"));
                  } else {
                     text.add(
                        EnumChatFormatting.AQUA
                           + I18nUtil.resolveKey("station.travelling")
                           + ": "
                           + EnumChatFormatting.RESET
                           + I18nUtil.resolveKey("body." + station.target.name)
                     );
                  }

                  text.add(
                     EnumChatFormatting.AQUA
                        + I18nUtil.resolveKey("station.progress")
                        + ": "
                        + EnumChatFormatting.RESET
                        + ""
                        + Math.round(progress * 100.0)
                        + "%"
                  );
               } else if (computer.hasDrive) {
                  if (Minecraft.getMinecraft().thePlayer.getHeldItem() != null) {
                     text.add(I18nUtil.resolveKey("station.removeDrive"));
                  } else {
                     text.add(I18nUtil.resolveKey("station.interactDrive"));
                  }
               } else {
                  text.add(I18nUtil.resolveKey("station.insertDrive"));
               }

               ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
            }
         }
      }
   }

    /**
     * 中键拾取与掉落统一成 0 号变体：这类方块把朝向/状态写在元数据里，
     * 按元数据掉落会让同一个方块变成互不相堆的几堆（中键也只会拿到 1 个）。
     */
    @Override
    public int getDamageValue(net.minecraft.world.World world, int x, int y, int z) {
        return 0;
    }

    @Override
    public net.minecraft.item.ItemStack getPickBlock(net.minecraft.util.MovingObjectPosition target,
        net.minecraft.world.World world, int x, int y, int z, net.minecraft.entity.player.EntityPlayer player) {
        net.minecraft.item.Item item = net.minecraft.item.Item.getItemFromBlock(this);
        return item == null ? null : new net.minecraft.item.ItemStack(item, item.getItemStackLimit(), 0);
    }
}
