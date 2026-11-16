package com.hbm.blocks;

import java.util.List;
import net.minecraft.world.World;

public interface IAnalyzable {
   List<String> getDebugInfo(World var1, int var2, int var3, int var4);
}
