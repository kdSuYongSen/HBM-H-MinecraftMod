package com.hbm.inventory.fluid.tank;

import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.gui.GuiInfoContainer;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.items.ModItems;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.util.BobMathUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class FluidTank implements Cloneable {
   public static final FluidTank NONE_TANK = new FluidTank(Fluids.NONE, 1000);
   public static final FluidTank[] EMPTY_ARRAY = new FluidTank[0];
   public static final List<FluidLoadingHandler> loadingHandlers = new ArrayList<>();
   public static final Set<Item> noDualUnload = new HashSet<>();
   protected FluidType type;
   protected int fluid;
   protected int maxFluid;
   protected int pressure = 0;

   public FluidTank(FluidType type, int maxFluid) {
      this.type = type;
      this.maxFluid = maxFluid;
   }

   public FluidTank withPressure(int pressure) {
      if (this.pressure != pressure) {
         this.setFill(0);
      }

      this.pressure = pressure;
      return this;
   }

   public void setFill(int i) {
      this.fluid = i;
   }

   public void setTankType(FluidType type) {
      if (type == null) {
         type = Fluids.NONE;
      }

      if (this.type != type) {
         this.type = type;
         this.setFill(0);
      }
   }

   public void resetTank() {
      this.type = Fluids.NONE;
      this.fluid = 0;
      this.pressure = 0;
   }

   public FluidTank conform(FluidStack stack) {
      this.setTankType(stack.type);
      this.withPressure(stack.pressure);
      return this;
   }

   public FluidType getTankType() {
      return this.type;
   }

   public int getFill() {
      return this.fluid;
   }

   public int getMaxFill() {
      return this.maxFluid;
   }

   public int getPressure() {
      return this.pressure;
   }

   public int changeTankSize(int size) {
      this.maxFluid = size;
      if (this.fluid > this.maxFluid) {
         int dif = this.fluid - this.maxFluid;
         this.fluid = this.maxFluid;
         return dif;
      } else {
         return 0;
      }
   }

   public boolean loadTank(int in, int out, ItemStack[] slots) {
      if (slots[in] == null) {
         return false;
      } else {
         boolean isInfiniteBarrel = slots[in].getItem() == ModItems.fluid_barrel_infinite;
         if (!isInfiniteBarrel && this.pressure != 0) {
            return false;
         } else {
            int prev = this.getFill();

            for (FluidLoadingHandler handler : loadingHandlers) {
               if (handler.emptyItem(slots, in, out, this)) {
                  break;
               }
            }

            return this.getFill() > prev;
         }
      }
   }

   public boolean unloadTank(int in, int out, ItemStack[] slots) {
      if (slots[in] == null) {
         return false;
      } else {
         int prev = this.getFill();

         for (FluidLoadingHandler handler : loadingHandlers) {
            if (handler.fillItem(slots, in, out, this)) {
               break;
            }
         }

         return this.getFill() < prev;
      }
   }

   public boolean setType(int in, ItemStack[] slots) {
      return this.setType(in, in, slots);
   }

   public boolean setType(int in, int out, ItemStack[] slots) {
      if (slots[in] != null && slots[in].getItem() instanceof IItemFluidIdentifier) {
         IItemFluidIdentifier id = (IItemFluidIdentifier)slots[in].getItem();
         if (in == out) {
            FluidType newType = id.getType(null, 0, 0, 0, slots[in]);
            if (this.type != newType) {
               this.type = newType;
               this.fluid = 0;
               return true;
            }
         } else if (slots[out] == null) {
            FluidType newType = id.getType(null, 0, 0, 0, slots[in]);
            if (this.type != newType) {
               this.type = newType;
               slots[out] = slots[in].copy();
               slots[in] = null;
               this.fluid = 0;
               return true;
            }
         }
      }

      return false;
   }

   @SideOnly(Side.CLIENT)
   public void renderTank(int x, int y, double z, int width, int height) {
      this.renderTank(x, y, z, width, height, 0);
   }

   @SideOnly(Side.CLIENT)
   public void renderTank(int x, int y, double z, int width, int height, int orientation) {
      GL11.glEnable(3042);
      int color = this.type.getTint();
      double r = ((color & 0xFF0000) >> 16) / 255.0;
      double g = ((color & 0xFF00) >> 8) / 255.0;
      double b = ((color & 0xFF) >> 0) / 255.0;
      GL11.glColor3d(r, g, b);
      y -= height;
      Minecraft.getMinecraft().getTextureManager().bindTexture(this.type.getTexture());
      int i = this.fluid * height / this.maxFluid;
      double minX = x;
      double maxX = x;
      double minY = y;
      double maxY = y;
      double minV = 1.0 - i / 16.0;
      double maxV = 1.0;
      double minU = 0.0;
      double maxU = width / 16.0;
      if (orientation == 0) {
         maxX += width;
         minY += height - i;
         maxY += height;
      }

      if (orientation == 1) {
         i = this.fluid * width / this.maxFluid;
         maxX += i;
         maxY += height;
         minV = 0.0;
         maxV = height / 16.0;
         minU = 1.0;
         maxU = 1.0 - i / 16.0;
      }

      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(minX, maxY, z, minU, maxV);
      tessellator.addVertexWithUV(maxX, maxY, z, maxU, maxV);
      tessellator.addVertexWithUV(maxX, minY, z, maxU, minV);
      tessellator.addVertexWithUV(minX, minY, z, minU, minV);
      tessellator.draw();
      GL11.glColor3d(1.0, 1.0, 1.0);
      GL11.glDisable(3042);
   }

   @SideOnly(Side.CLIENT)
   public void renderTankInfo(GuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height) {
      if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
         List<String> list = new ArrayList<>();
         list.add(this.type.getLocalizedName());
         list.add(this.fluid + "/" + this.maxFluid + "mB");
         if (this.pressure != 0) {
            list.add(EnumChatFormatting.RED + "Pressure: " + this.pressure + " PU");
            list.add((BobMathUtil.getBlink() ? EnumChatFormatting.RED : EnumChatFormatting.DARK_RED) + "Pressurized, use compressor!");
         }

         this.type.addInfo(list);
         GUIElements.drawHoveringTextFluid(list, mouseX, mouseY, gui.getFontRenderer(), gui.getItemRenderer(), gui.width, gui.height, this.type);
      }
   }

   public void writeToNBT(NBTTagCompound nbt, String s) {
      nbt.setInteger(s, this.fluid);
      nbt.setInteger(s + "_max", this.maxFluid);
      nbt.setInteger(s + "_type", this.type.getID());
      nbt.setShort(s + "_p", (short)this.pressure);
   }

   public void readFromNBT(NBTTagCompound nbt, String s) {
      this.fluid = nbt.getInteger(s);
      int max = nbt.getInteger(s + "_max");
      if (max > 0) {
         this.maxFluid = max;
      }

      this.fluid = MathHelper.clamp_int(this.fluid, 0, max);
      this.type = Fluids.fromNameCompat(nbt.getString(s + "_type"));
      if (this.type == Fluids.NONE) {
         this.type = Fluids.fromID(nbt.getInteger(s + "_type"));
      }

      this.pressure = nbt.getShort(s + "_p");
   }

   public void serialize(ByteBuf buf) {
      buf.writeInt(this.fluid);
      buf.writeInt(this.maxFluid);
      buf.writeInt(this.type.getID());
      buf.writeShort((short)this.pressure);
   }

   public void deserialize(ByteBuf buf) {
      this.fluid = buf.readInt();
      this.maxFluid = buf.readInt();
      this.type = Fluids.fromID(buf.readInt());
      this.pressure = buf.readShort();
   }

   static {
      loadingHandlers.add(new FluidLoaderStandard());
      loadingHandlers.add(new FluidLoaderFillableItem());
      loadingHandlers.add(new FluidLoaderInfinite());
   }
}
