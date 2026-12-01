// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineDysonReceiver.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.items.ModItems;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityDysonReceiver;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineDysonReceiver extends BlockDummyable implements ILookOverlay, ITooltipProvider {
   public MachineDysonReceiver(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityDysonReceiver();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(false, false, false) : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else {
         if (!player.isSneaking()) {
            int[] pos = this.findCore(world, x, y, z);
            if (pos == null) {
               return false;
            }

            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(te instanceof TileEntityDysonReceiver)) {
               return false;
            }

            TileEntityDysonReceiver receiver = (TileEntityDysonReceiver)te;
            ItemStack heldStack = player.getHeldItem();
            if (heldStack != null && heldStack.getItem() == ModItems.sat_chip) {
               if (receiver.slots[0] != null) {
                  return false;
               }

               receiver.slots[0] = heldStack.copy();
               receiver.markChanged();
               heldStack.stackSize = 0;
               world.playSoundEffect(x, y, z, "hbm:item.upgradePlug", 1.0F, 1.0F);
            } else if (heldStack == null && receiver.slots[0] != null && player.inventory.addItemStackToInventory(receiver.slots[0].copy())) {
               receiver.slots[0] = null;
               receiver.markChanged();
               world.playSoundEffect(x, y, z, "hbm:item.upgradePlug", 1.0F, 1.0F);
            }
         }

         return true;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 0, 4, 2, 2, 2};
   }

   @Override
   public int getOffset() {
      return 2;
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{1, 0, 8, -4, 1, 1}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{4, 0, 4, 0, 1, 1}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y + 10, z, new int[]{1, 0, 6, 6, 6, 6}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{17, 0, 1, 1, 1, 1}, this, dir);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityDysonReceiver) {
            TileEntityDysonReceiver receiver = (TileEntityDysonReceiver)te;
            long energyOutput = 0L;
            if (receiver.isReceiving) {
               energyOutput = TileEntityDysonReceiver.getEnergyOutput(receiver.swarmCount) / receiver.swarmConsumers * 20L;
            }

            List<String> text = new ArrayList<>();
            if (receiver.swarmId > 0) {
               text.add("ID: " + receiver.swarmId);
               text.add("Swarm: " + receiver.swarmCount + " members");
               text.add("Consumers: " + receiver.swarmConsumers + " consumers");
               text.add("Power: " + SpaceMath.getShortNumber(energyOutput) + "HE/s");
            } else {
               text.add("No Satellite ID-Chip installed!");
            }

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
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
