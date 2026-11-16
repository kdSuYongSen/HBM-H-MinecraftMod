package api.hbm.block;

import net.minecraft.world.World;

public interface IRadioControllable {
   String[] getVariables(World var1, int var2, int var3, int var4);

   void receiveSignal(World var1, int var2, int var3, int var4, String var5, String var6);
}
