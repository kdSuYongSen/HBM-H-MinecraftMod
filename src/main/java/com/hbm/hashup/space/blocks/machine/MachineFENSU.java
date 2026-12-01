// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineFENSU.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.IPersistentInfoProvider;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.hashup.space.tileentity.machine.storage.SpaceTileEntityMachineBattery;
import com.hbm.hashup.space.tileentity.machine.storage.TileEntityMachineFENSU;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class MachineFENSU extends BlockDummyable implements ILookOverlay, IPersistentInfoProvider {
   public MachineFENSU(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 12 ? new TileEntityMachineFENSU() : null;
   }

   @Override
   public int[] getDimensions() {
      return new int[]{4, 0, 1, 1, 2, 2};
   }

   @Override
   public int getOffset() {
      return 1;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, 0);
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
      return IPersistentNBT.getDrops(world, x, y, z, this);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof SpaceTileEntityMachineBattery) {
            SpaceTileEntityMachineBattery battery = (SpaceTileEntityMachineBattery)te;
            List<String> text = new ArrayList<>();
            text.add(SpaceMath.getShortNumber(battery.getPower()) + " / " + SpaceMath.getShortNumber(battery.getMaxPower()) + "HE");
            double percent = (double)battery.getPower() / battery.getMaxPower();
            int charge = (int)Math.floor(percent * 10000.0);
            int color = (int)(255.0 - 255.0 * percent) << 16 | (int)(255.0 * percent) << 8;
            text.add("&[" + color + "&]" + charge / 100.0 + "%");
            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public void addInformation(ItemStack stack, NBTTagCompound persistentTag, EntityPlayer player, List list, boolean ext) {
      list.add(
         EnumChatFormatting.YELLOW + "" + SpaceMath.getShortNumber(persistentTag.getLong("power")) + "/" + SpaceMath.getShortNumber(Long.MAX_VALUE) + "HE"
      );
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
