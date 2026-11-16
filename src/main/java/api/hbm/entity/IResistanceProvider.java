package api.hbm.entity;

import net.minecraft.util.DamageSource;

public interface IResistanceProvider {
   float[] getCurrentDTDR(DamageSource var1, float var2, float var3, float var4);

   void onDamageDealt(DamageSource var1, float var2);
}
