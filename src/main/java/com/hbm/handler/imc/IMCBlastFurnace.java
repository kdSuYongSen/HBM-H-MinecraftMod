package com.hbm.handler.imc;

import com.hbm.inventory.RecipesCommon;
import com.hbm.util.Tuple;
import cpw.mods.fml.common.event.FMLInterModComms.IMCMessage;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

@Deprecated
public class IMCBlastFurnace extends IMCHandler {
   public static final ArrayList<Tuple.Triplet<Object, Object, ItemStack>> buffer = new ArrayList<>();

   @Override
   public void process(IMCMessage message) {
      NBTTagCompound data = message.getNBTValue();
      NBTTagCompound outputData = data.getCompoundTag("output");
      ItemStack output = ItemStack.loadItemStackFromNBT(outputData);
      if (output == null) {
         this.printError(message, "Output stack could not be read!");
      } else {
         String var7 = data.getString("inputType1");
         Object input1;
         switch (var7) {
            case "ore":
               input1 = data.getString("input1");
               break;
            case "orelist":
               NBTTagList list = data.getTagList("input1", 8);
               ArrayList<String> ores = new ArrayList<>(list.tagCount());

               for (int i = 0; i < list.tagCount(); i++) {
                  ores.add(list.getStringTagAt(i));
               }

               input1 = ores;
               break;
            case "itemstack":
               input1 = new RecipesCommon.ComparableStack(ItemStack.loadItemStackFromNBT(data.getCompoundTag("input1")));
               break;
            default:
               this.printError(message, "Unhandled input type!");
               return;
         }

         var7 = data.getString("inputType2");
         Object input2;
         switch (var7) {
            case "ore":
               input2 = data.getString("input2");
               break;
            case "orelist":
               NBTTagList list = data.getTagList("input2", 9);
               ArrayList<String> ores = new ArrayList<>(list.tagCount());

               for (int i = 0; i < list.tagCount(); i++) {
                  ores.add(list.getStringTagAt(i));
               }

               input2 = ores;
               break;
            case "itemstack":
               input2 = new RecipesCommon.ComparableStack(ItemStack.loadItemStackFromNBT(data.getCompoundTag("input2")));
               break;
            default:
               this.printError(message, "Unhandled input type!");
               return;
         }

         buffer.add(new Tuple.Triplet<>(input1, input2, output));
      }
   }
}
