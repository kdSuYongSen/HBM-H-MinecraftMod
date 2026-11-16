package com.hbm.packet.toserver;

import com.hbm.inventory.container.ContainerAnvil;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.util.AchievementHandler;
import com.hbm.util.InventoryUtil;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class AnvilCraftPacket implements IMessage {
   int recipeIndex;
   int mode;

   public AnvilCraftPacket() {
   }

   public AnvilCraftPacket(AnvilRecipes.AnvilConstructionRecipe recipe, int mode) {
      this.recipeIndex = AnvilRecipes.getConstruction().indexOf(recipe);
      this.mode = mode;
   }

   public void fromBytes(ByteBuf buf) {
      this.recipeIndex = buf.readInt();
      this.mode = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.recipeIndex);
      buf.writeInt(this.mode);
   }

   public static class Handler implements IMessageHandler<AnvilCraftPacket, IMessage> {
      public IMessage onMessage(AnvilCraftPacket m, MessageContext ctx) {
         if (m.recipeIndex >= 0 && m.recipeIndex < AnvilRecipes.getConstruction().size()) {
            EntityPlayer p = ctx.getServerHandler().playerEntity;
            if (!(p.openContainer instanceof ContainerAnvil)) {
               return null;
            } else {
               ContainerAnvil anvil = (ContainerAnvil)p.openContainer;
               AnvilRecipes.AnvilConstructionRecipe recipe = AnvilRecipes.getConstruction().get(m.recipeIndex);
               if (!recipe.isTierValid(anvil.tier)) {
                  return null;
               } else {
                  int count = m.mode == 1
                     ? (recipe.output.size() > 1 ? 64 : recipe.output.get(0).stack.getMaxStackSize() / recipe.output.get(0).stack.stackSize)
                     : 1;

                  for (int i = 0; i < count && InventoryUtil.doesPlayerHaveAStacks(p, recipe.input, true); i++) {
                     InventoryUtil.giveChanceStacksToPlayer(p, recipe.output);
                     AchievementHandler.fire(p, recipe.output.get(0).stack);
                  }

                  p.inventoryContainer.detectAndSendChanges();
                  return null;
               }
            }
         } else {
            return null;
         }
      }
   }
}
