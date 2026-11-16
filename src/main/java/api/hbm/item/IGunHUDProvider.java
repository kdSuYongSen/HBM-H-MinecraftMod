package api.hbm.item;

import com.hbm.util.Tuple;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public interface IGunHUDProvider {
   List<Tuple.Triplet<Double, Integer, Integer>> getStatusBars(ItemStack var1, EntityPlayer var2);

   List<Tuple.Pair<IIcon, String>> getAmmoInfo(ItemStack var1, EntityPlayer var2);
}
