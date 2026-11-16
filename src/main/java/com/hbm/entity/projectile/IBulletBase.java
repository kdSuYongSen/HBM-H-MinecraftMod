package com.hbm.entity.projectile;

import com.hbm.util.Tuple;
import java.util.List;
import net.minecraft.util.Vec3;

public interface IBulletBase {
   double prevX();

   double prevY();

   double prevZ();

   void prevX(double var1);

   void prevY(double var1);

   void prevZ(double var1);

   List<Tuple.Pair<Vec3, Double>> nodes();
}
