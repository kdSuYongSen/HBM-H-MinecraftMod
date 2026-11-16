package api.hbm.conveyor;

import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public interface IConveyorBelt {
   boolean canItemStay(World var1, int var2, int var3, int var4, Vec3 var5);

   Vec3 getTravelLocation(World var1, int var2, int var3, int var4, Vec3 var5, double var6);

   Vec3 getClosestSnappingPosition(World var1, int var2, int var3, int var4, Vec3 var5);
}
