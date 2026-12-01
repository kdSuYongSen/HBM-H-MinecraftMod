// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/BlockAtmosphereEditor.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import api.hbm.block.IToolable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.orbit.WorldProviderOrbit;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Gaseous;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.BufPacket;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import com.hbm.hashup.space.content.SpaceFluids;

public class BlockAtmosphereEditor extends BlockContainer implements IToolable, ITooltipProvider, ILookOverlay {
   public BlockAtmosphereEditor(Material material) {
      super(material);
   }

   public TileEntity createNewTileEntity(World world, int metadata) {
      return new BlockAtmosphereEditor.TileEntityAtmosphereEditor();
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add(EnumChatFormatting.GOLD + "Use screwdriver to turn on and off");
      list.add(EnumChatFormatting.GOLD + "Use hand drill to increase/decrease throughput");
      list.add(EnumChatFormatting.GOLD + "Use defuser to switch emission/capture mode");
      list.add(EnumChatFormatting.GOLD + "Use fluid identifier to change fluid");
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      if (!(world.provider instanceof WorldProviderOrbit)) {
         TileEntity te = world.getTileEntity(x, y, z);
         if (te instanceof BlockAtmosphereEditor.TileEntityAtmosphereEditor) {
            BlockAtmosphereEditor.TileEntityAtmosphereEditor editor = (BlockAtmosphereEditor.TileEntityAtmosphereEditor)te;
            CBT_Atmosphere atmosphere = CelestialBody.getTrait(world, CBT_Atmosphere.class);
            double pressure = atmosphere != null ? atmosphere.getPressure(editor.fluid) : 0.0;
            if (pressure < 1.0E-4) {
               pressure = 0.0;
            }

            pressure = Math.round(pressure * 1000.0) / 1000.0;
            List<String> text = new ArrayList<>();
            text.add("State: " + (editor.isOn ? "RUNNING" : "OFF"));
            text.add("Current gas: " + editor.fluid.getLocalizedName() + " - " + pressure);
            text.add("Current mode: " + (editor.isEmitting ? "EMITTING" : "CAPTURING"));
            text.add("Current throughput: " + Math.pow(10.0, editor.throughputFactor) / 1.0E12);
            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (!(te instanceof BlockAtmosphereEditor.TileEntityAtmosphereEditor)) {
         return false;
      } else {
         BlockAtmosphereEditor.TileEntityAtmosphereEditor editor = (BlockAtmosphereEditor.TileEntityAtmosphereEditor)te;
         if (tool == IToolable.ToolType.SCREWDRIVER) {
            editor.isOn = !editor.isOn;
            editor.markDirty();
            return true;
         } else if (tool == IToolable.ToolType.HAND_DRILL) {
            editor.throughputFactor = editor.throughputFactor + (player.isSneaking() ? -1 : 1);
            editor.markDirty();
            return true;
         } else if (tool == IToolable.ToolType.DEFUSER) {
            editor.isEmitting = !editor.isEmitting;
            editor.markDirty();
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof IItemFluidIdentifier) {
         TileEntity te = world.getTileEntity(x, y, z);
         if (!(te instanceof BlockAtmosphereEditor.TileEntityAtmosphereEditor)) {
            return false;
         } else {
            BlockAtmosphereEditor.TileEntityAtmosphereEditor editor = (BlockAtmosphereEditor.TileEntityAtmosphereEditor)te;
            FluidType type = ((IItemFluidIdentifier)player.getHeldItem().getItem()).getType(world, x, y, z, player.getHeldItem());
            editor.fluid = type;
            editor.markDirty();
            player.addChatComponentMessage(
               new ChatComponentText("Changed type to ")
                  .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
                  .appendSibling(new ChatComponentTranslation(type.getConditionalName(), new Object[0]))
                  .appendSibling(new ChatComponentText("!"))
            );
            return true;
         }
      } else {
         return false;
      }
   }

   public static class TileEntityAtmosphereEditor extends TileEntity implements IBufPacketReceiver {
      private boolean isOn = false;
      private int throughputFactor = 10;
      private FluidType fluid = SpaceFluids.EARTHAIR;
      private boolean isEmitting = true;

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            if (this.isOn && this.worldObj.getTotalWorldTime() % 5L == 0L) {
               if (this.isEmitting) {
                  FT_Gaseous.release(this.worldObj, this.fluid, Math.pow(10.0, this.throughputFactor));
               } else {
                  FT_Gaseous.capture(this.worldObj, this.fluid, Math.pow(10.0, this.throughputFactor));
               }
            }

            PacketDispatcher.wrapper
               .sendToAllAround(
                  new BufPacket(this.xCoord, this.yCoord, this.zCoord, this),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 25.0)
               );
         }
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.isOn = nbt.getBoolean("isOn");
         this.throughputFactor = nbt.getInteger("throughput");
         this.fluid = Fluids.fromID(nbt.getInteger("fluid"));
         this.isEmitting = nbt.getBoolean("emit");
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setBoolean("isOn", this.isOn);
         nbt.setInteger("throughput", this.throughputFactor);
         nbt.setInteger("fluid", this.fluid.getID());
         nbt.setBoolean("emit", this.isEmitting);
      }

      @Override
      public void serialize(ByteBuf buf) {
         buf.writeBoolean(this.isOn);
         buf.writeInt(this.throughputFactor);
         buf.writeInt(this.fluid.getID());
         buf.writeBoolean(this.isEmitting);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.isOn = buf.readBoolean();
         this.throughputFactor = buf.readInt();
         this.fluid = Fluids.fromID(buf.readInt());
         this.isEmitting = buf.readBoolean();
      }
   }
}
