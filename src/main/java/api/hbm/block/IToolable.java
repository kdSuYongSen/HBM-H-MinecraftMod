package api.hbm.block;

import com.hbm.inventory.RecipesCommon;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface IToolable {
   boolean onScrew(World var1, EntityPlayer var2, int var3, int var4, int var5, int var6, float var7, float var8, float var9, IToolable.ToolType var10);

   public static enum ToolType {
      SCREWDRIVER,
      HAND_DRILL,
      DEFUSER,
      WRENCH,
      TORCH,
      BOLT;

      public List<ItemStack> stacksForDisplay = new ArrayList<>();
      private static HashMap<RecipesCommon.ComparableStack, IToolable.ToolType> map = new HashMap<>();

      public void register(ItemStack stack) {
         this.stacksForDisplay.add(stack);
      }

      public static IToolable.ToolType getType(ItemStack stack) {
         if (!map.isEmpty()) {
            return map.get(new RecipesCommon.ComparableStack(stack));
         } else {
            for (IToolable.ToolType type : values()) {
               for (ItemStack tool : type.stacksForDisplay) {
                  map.put(new RecipesCommon.ComparableStack(tool), type);
               }
            }

            return map.get(new RecipesCommon.ComparableStack(stack));
         }
      }
   }
}
