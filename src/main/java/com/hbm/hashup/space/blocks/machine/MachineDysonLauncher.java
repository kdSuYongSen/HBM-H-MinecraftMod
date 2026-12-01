// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineDysonLauncher.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.items.ModItems;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityDysonLauncher;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineDysonLauncher extends BlockDummyable implements ILookOverlay, ITooltipProvider {
   public MachineDysonLauncher(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityDysonLauncher();
      } else if (meta == 6) {
         return new TileEntityProxyCombo(true, false, false);
      } else {
         return meta >= 7 ? new TileEntityProxyCombo(false, true, false) : null;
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
            if (!(te instanceof TileEntityDysonLauncher)) {
               return false;
            }

            TileEntityDysonLauncher launcher = (TileEntityDysonLauncher)te;
            ItemStack heldStack = player.getHeldItem();
            if (heldStack != null && heldStack.getItem() == ModItems.sat_chip) {
               if (launcher.slots[1] != null) {
                  return false;
               }

               launcher.slots[1] = heldStack.copy();
               heldStack.stackSize = 0;
               world.playSoundEffect(x, y, z, "hbm:item.upgradePlug", 1.0F, 1.0F);
            } else if (heldStack == null && launcher.slots[1] != null && player.inventory.addItemStackToInventory(launcher.slots[1].copy())) {
               launcher.slots[1] = null;
               launcher.markChanged();
               world.playSoundEffect(x, y, z, "hbm:item.upgradePlug", 1.0F, 1.0F);
            }
         }

         return true;
      }
   }

   @Override
   protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
      int ox = dir.offsetX;
      int oz = dir.offsetZ;
      x += ox * o;
      z += oz * o;
      if (!MultiblockHandlerXR.checkSpace(world, x + ox * 6, y + 14, z + oz * 6, new int[]{0, 14, 1, 0, 6, -5}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x + ox * 6, y + 14, z + oz * 6, new int[]{0, 14, 1, 0, -5, 6}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x + ox * 2, y + 7, z + oz * 2, new int[]{2, 0, 0, 3, 2, 2}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x + ox * 1, y + 6, z + oz * 1, new int[]{2, 0, 0, 3, 3, 3}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 0, y + 5, z - oz * 0, new int[]{2, 0, 0, 3, 3, 3}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 1, y + 4, z - oz * 1, new int[]{2, 0, 0, 3, 3, 3}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 2, y + 3, z - oz * 2, new int[]{2, 0, 0, 3, 2, 2}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x + ox * 6, y + 14, z + oz * 6, new int[]{2, 0, 0, 0, 3, 3}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x + ox * 6, y + 14, z + oz * 6, new int[]{0, 0, 0, 2, 3, 3}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x + ox * 5, y + 13, z + oz * 5, new int[]{2, 0, 0, 2, 10, 5}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x + ox * 4, y + 12, z + oz * 4, new int[]{2, 0, 0, 2, 10, 7}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x + ox * 3, y + 11, z + oz * 3, new int[]{2, 0, 0, 2, 10, 8}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x + ox * 2, y + 10, z + oz * 2, new int[]{2, 0, 0, 2, 10, 9}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x + ox * 1, y + 9, z + oz * 1, new int[]{2, 0, 0, 2, 10, 10}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 0, y + 8, z - oz * 0, new int[]{2, 0, 0, 2, 10, 10}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 1, y + 7, z - oz * 1, new int[]{2, 0, 0, 2, 10, 10}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 2, y + 6, z - oz * 2, new int[]{2, 0, 0, 2, 10, 10}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 3, y + 5, z - oz * 3, new int[]{2, 0, 0, 2, 10, 10}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 4, y + 4, z - oz * 4, new int[]{2, 0, 0, 2, 9, 9}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 3, y + 3, z - oz * 3, new int[]{2, 0, 2, 0, 8, 8}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 4, y + 2, z - oz * 4, new int[]{2, 0, 2, 0, 7, 7}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 7, y + 2, z - oz * 7, new int[]{1, 0, 0, 0, 6, 6}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x, y + 2, z, new int[]{0, 0, 8, -8, 3, 3}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x, y + 1, z, new int[]{1, 1, 8, -8, 1, 1}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 7, y, z - oz * 7, new int[]{1, 0, 0, 0, 4, 4}, x, y, z, dir)) {
         return false;
      } else if (!MultiblockHandlerXR.checkSpace(world, x - ox * 6, y, z - oz * 6, new int[]{1, 0, 0, 0, 5, 5}, x, y, z, dir)) {
         return false;
      } else {
         return !MultiblockHandlerXR.checkSpace(world, x - ox * 5, y, z - oz * 5, new int[]{1, 0, 0, 0, 6, 6}, x, y, z, dir)
            ? false
            : MultiblockHandlerXR.checkSpace(world, x, y, z, new int[]{3, 0, 7, 0, 2, 2}, x, y, z, dir);
      }
   }

   @Override
   protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      int ox = dir.offsetX;
      int oz = dir.offsetZ;
      int rx = rot.offsetX;
      int rz = rot.offsetZ;
      x += ox * o;
      z += oz * o;
      MultiblockHandlerXR.fillSpace(world, x + ox * 6, y + 14, z + oz * 6, new int[]{0, 14, 1, 0, 6, -5}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + ox * 6, y + 14, z + oz * 6, new int[]{0, 14, 1, 0, -5, 6}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + ox * 2, y + 7, z + oz * 2, new int[]{2, 0, 0, 3, 2, 2}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + ox * 1, y + 6, z + oz * 1, new int[]{2, 0, 0, 3, 3, 3}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 0, y + 5, z - oz * 0, new int[]{2, 0, 0, 3, 3, 3}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 1, y + 4, z - oz * 1, new int[]{2, 0, 0, 3, 3, 3}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 2, y + 3, z - oz * 2, new int[]{2, 0, 0, 3, 2, 2}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + ox * 6, y + 14, z + oz * 6, new int[]{2, 0, 0, 0, 3, 3}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + ox * 6, y + 14, z + oz * 6, new int[]{0, 0, 0, 2, 3, 3}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + ox * 5, y + 13, z + oz * 5, new int[]{2, 0, 0, 2, 10, 5}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + ox * 4, y + 12, z + oz * 4, new int[]{2, 0, 0, 2, 10, 7}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + ox * 3, y + 11, z + oz * 3, new int[]{2, 0, 0, 2, 10, 8}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + ox * 2, y + 10, z + oz * 2, new int[]{2, 0, 0, 2, 10, 9}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + ox * 1, y + 9, z + oz * 1, new int[]{2, 0, 0, 2, 10, 10}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 0, y + 8, z - oz * 0, new int[]{2, 0, 0, 2, 10, 10}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 1, y + 7, z - oz * 1, new int[]{2, 0, 0, 2, 10, 10}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 2, y + 6, z - oz * 2, new int[]{2, 0, 0, 2, 10, 10}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 3, y + 5, z - oz * 3, new int[]{2, 0, 0, 2, 10, 10}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 4, y + 4, z - oz * 4, new int[]{2, 0, 0, 2, 9, 9}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 3, y + 3, z - oz * 3, new int[]{2, 0, 2, 0, 8, 8}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 4, y + 2, z - oz * 4, new int[]{2, 0, 2, 0, 7, 7}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 7, y + 2, z - oz * 7, new int[]{1, 0, 0, 0, 6, 6}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y + 2, z, new int[]{0, 0, 8, -8, 3, 3}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y + 1, z, new int[]{1, 1, 8, -8, 1, 1}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 7, y, z - oz * 7, new int[]{1, 0, 0, 0, 4, 4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 6, y, z - oz * 6, new int[]{1, 0, 0, 0, 5, 5}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - ox * 5, y, z - oz * 5, new int[]{1, 0, 0, 0, 6, 6}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{3, 0, 7, 0, 2, 2}, this, dir);
      this.makeExtra(world, x - ox * 0 - rx * 2, y, z - oz * 0 - rz * 2);
      this.makeExtra(world, x - ox * 1 - rx * 2, y, z - oz * 1 - rz * 2);
      this.makeExtra(world, x - ox * 2 - rx * 2, y, z - oz * 2 - rz * 2);
      this.makeExtra(world, x - ox * 3 - rx * 2, y, z - oz * 3 - rz * 2);
      this.makeExtra(world, x - ox * 4 - rx * 2, y, z - oz * 4 - rz * 2);
      this.makeExtra(world, x - ox * 8, y, z - oz * 8);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{16, 0, 8, 0, 0, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityDysonLauncher) {
            TileEntityDysonLauncher launcher = (TileEntityDysonLauncher)te;
            List<String> text = new ArrayList<>();
            if (launcher.swarmId > 0) {
               text.add("ID: " + launcher.swarmId);
               text.add("Swarm: " + launcher.swarmCount + " members");
               text.add(
                  (launcher.power < 20000000L ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                     + "Power: "
                     + SpaceMath.getShortNumber(launcher.power)
                     + "HE"
               );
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
