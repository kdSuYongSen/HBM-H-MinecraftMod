package com.hbm.hashup.legacy;

import com.hbm.hashup.HashUP;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * 历史机器方块：一个定义（{@link LegacyMachineDef}）对应一个方块实例。
 *
 * <p>结构件（{@code STRUCTURE}）不创建 TileEntity、也没有 GUI；其余类型右键打开通用界面。</p>
 */
public class BlockLegacyMachine extends BlockContainer {

    public final LegacyMachineDef def;

    public BlockLegacyMachine(LegacyMachineDef def) {
        super(Material.iron);
        this.def = def;
        this.setBlockName("hbmhashup.legacy_" + def.id);
        this.setBlockTextureName("hbmhashup:legacy/" + def.id);
        this.setHardness(def.hardness);
        this.setResistance(def.resistance);
        this.setStepSound(Block.soundTypeMetal);
        this.setHarvestLevel("pickaxe", def.tier >= 2 ? 2 : 1);
        if (def.light > 0) {
            this.setLightLevel(def.light / 15.0F);
        }
        this.setCreativeTab(LegacyContent.creativeTab());
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        if (def.kind == LegacyMachineKind.STRUCTURE) {
            return null;
        }
        return new TileEntityLegacyMachine(def);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!def.hasGui()) {
            return false;
        }
        if (!world.isRemote) {
            player.openGui(HashUP.instance, HashUPGuiHandler.GUI_LEGACY_MACHINE, world, x, y, z);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof IInventory) {
            IInventory inv = (IInventory) te;
            for (int i = 0; i < inv.getSizeInventory(); i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack != null) {
                    dropBlockAsItem(world, x, y, z, stack);
                }
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }
}
