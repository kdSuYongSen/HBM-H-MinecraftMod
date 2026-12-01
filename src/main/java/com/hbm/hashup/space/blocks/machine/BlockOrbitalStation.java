// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/BlockOrbitalStation.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.handler.RocketStruct;
import com.hbm.hashup.space.handler.atmosphere.IBlockSealable;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ModItems;
import com.hbm.hashup.space.items.weapon.ItemCustomRocket;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStation;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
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
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceItems;
import com.hbm.hashup.space.content.SpaceBlocks;
import com.hbm.hashup.space.content.SpaceMissileParts;

public class BlockOrbitalStation extends BlockDummyable implements IBlockSealable, ILookOverlay {
   public BlockOrbitalStation(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityOrbitalStation();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(true, false, true) : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{1, 0, 2, 2, 2, 2};
   }

   @Override
   public int getOffset() {
      return 2;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!CelestialBody.inOrbit(world)) {
         return false;
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else if (Math.abs(pos[0] - x) >= 2 || Math.abs(pos[2] - z) >= 2) {
            return false;
         } else if (world.isRemote) {
            return true;
         } else {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(te instanceof TileEntityOrbitalStation)) {
               return false;
            } else {
               TileEntityOrbitalStation station = (TileEntityOrbitalStation)te;
               if (station.hasStoredItems()) {
                  station.giveStoredItems(player);
               } else if (station.hasDocked) {
                  if (!station.hasRider) {
                     if (player.isSneaking()) {
                        if (player.getHeldItem() == null) {
                           station.despawnRocket();
                           station.giveStoredItems(player);
                        }
                     } else {
                        station.enterCapsule(player);
                     }
                  }
               } else {
                  ItemStack held = player.getHeldItem();
                  if (held != null) {
                     if (held.getItem() == SpaceItems.rocket_custom && ItemCustomRocket.hasFuel(held)) {
                        station.spawnRocket(held);
                        held.stackSize--;
                     }

                     if (held.getItem() == SpaceMissileParts.rp_capsule_20 || held.getItem() == SpaceMissileParts.rp_pod_20) {
                        station.spawnRocket(ItemCustomRocket.build(new RocketStruct(held)));
                        held.stackSize--;
                     }
                  }
               }

               return true;
            }
         }
      }
   }

   @Override
   public boolean isSealed(World world, int x, int y, int z) {
      return true;
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      this.makeExtra(world, x + 2, y + 1, z - 1);
      this.makeExtra(world, x + 2, y + 1, z + 0);
      this.makeExtra(world, x + 2, y + 1, z + 1);
      this.makeExtra(world, x - 2, y + 1, z - 1);
      this.makeExtra(world, x - 2, y + 1, z + 0);
      this.makeExtra(world, x - 2, y + 1, z + 1);
      this.makeExtra(world, x - 1, y + 1, z + 2);
      this.makeExtra(world, x + 0, y + 1, z + 2);
      this.makeExtra(world, x + 1, y + 1, z + 2);
      this.makeExtra(world, x - 1, y + 1, z - 2);
      this.makeExtra(world, x + 0, y + 1, z - 2);
      this.makeExtra(world, x + 1, y + 1, z - 2);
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
            if (Math.abs(pos[0] - x) < 2 && Math.abs(pos[2] - z) < 2) {
               TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
               if (te instanceof TileEntityOrbitalStation) {
                  TileEntityOrbitalStation station = (TileEntityOrbitalStation)te;
                  EntityPlayer player = Minecraft.getMinecraft().thePlayer;
                  List<String> text = new ArrayList<>();

                  for (int i = 0; i < station.slots.length; i++) {
                     if (station.slots[i] != null) {
                        text.add(EnumChatFormatting.RED + "<- " + EnumChatFormatting.RESET + station.slots[i].getDisplayName());
                     }
                  }

                  if (!text.isEmpty()) {
                     text.add(I18nUtil.resolveKey("station.retrieveRocket"));
                  } else if (station.hasDocked) {
                     if (!station.hasRider) {
                        if (player.isSneaking()) {
                           if (player.getHeldItem() == null) {
                              text.add(I18nUtil.resolveKey("station.removeRocket"));
                           }
                        } else {
                           text.add(I18nUtil.resolveKey("station.enterRocket"));
                        }
                     } else {
                        text.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("station.occupiedRocket"));
                     }

                     if (station.needsFuel) {
                        for (FluidTank tank : station.getReceivingTanks()) {
                           text.add(
                              EnumChatFormatting.GREEN
                                 + "-> "
                                 + EnumChatFormatting.RESET
                                 + tank.getTankType().getLocalizedName()
                                 + ": "
                                 + tank.getFill()
                                 + "/"
                                 + tank.getMaxFill()
                                 + "mB"
                           );
                        }

                        if (!station.hasFuel) {
                           text.add(EnumChatFormatting.RED + I18nUtil.resolveKey("station.emptyRocket"));
                        }
                     }
                  } else if (!player.isSneaking()) {
                     ItemStack held = player.getHeldItem();
                     if (held != null) {
                        if (held.getItem() == SpaceItems.rocket_custom && ItemCustomRocket.hasFuel(held)) {
                           text.add(I18nUtil.resolveKey("station.placeRocket"));
                        }

                        if (held.getItem() == SpaceMissileParts.rp_capsule_20 || held.getItem() == SpaceMissileParts.rp_pod_20) {
                           text.add(I18nUtil.resolveKey("station.placeRocket"));
                        }
                     }
                  }

                  if (!text.isEmpty()) {
                     ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
                  }
               }
            }
         }
      }
   }

   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return this == SpaceBlocks.orbital_station ? false : super.canPlaceBlockAt(worldIn, x, y, z);
   }

   public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
      return this == SpaceBlocks.orbital_station ? false : super.removedByPlayer(world, player, x, y, z, willHarvest);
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
