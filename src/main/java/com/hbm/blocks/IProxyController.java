package com.hbm.blocks;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public interface IProxyController {
   TileEntity getCore(World var1, int var2, int var3, int var4);
}
