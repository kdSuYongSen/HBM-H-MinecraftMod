package com.hbm.blocks.generic;

import com.hbm.world.gen.util.LogicBlockActions;
import com.hbm.world.gen.util.LogicBlockConditions;
import com.hbm.world.gen.util.LogicBlockInteractions;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class LogicBlock extends BlockContainer {
   public LogicBlock() {
      super(Material.rock);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new LogicBlock.TileEntityLogicBlock();
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof LogicBlock.TileEntityLogicBlock) {
         LogicBlock.TileEntityLogicBlock logicBlock = (LogicBlock.TileEntityLogicBlock)tile;
         if (logicBlock.disguise != null) {
            return logicBlock.disguise.getIcon(side, logicBlock.disguiseMeta);
         }
      }

      return super.getIcon(world, x, y, z, side);
   }

   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      TileEntity te = worldIn.getTileEntity(x, y, z);
      if (te instanceof LogicBlock.TileEntityLogicBlock && ((LogicBlock.TileEntityLogicBlock)te).interaction != null) {
         ((LogicBlock.TileEntityLogicBlock)te).interaction.accept(new Object[]{worldIn, te, x, y, z, player, side, subX, subY, subZ});
         return true;
      } else {
         return super.onBlockActivated(worldIn, x, y, z, player, side, subX, subY, subZ);
      }
   }

   public static class TileEntityLogicBlock extends TileEntity {
      public int phase = 0;
      public int timer = 0;
      public Block disguise;
      public int disguiseMeta;
      public String conditionID = "PLAYER_CUBE_5";
      public String actionID = "FODDER_WAVE";
      public String interactionID;
      public Function<LogicBlock.TileEntityLogicBlock, Boolean> condition;
      public Consumer<LogicBlock.TileEntityLogicBlock> action;
      public Consumer<Object[]> interaction;
      public EntityPlayer player;
      public ForgeDirection direction = ForgeDirection.UNKNOWN;
      boolean disguised = false;

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            if (this.action == null) {
               this.action = LogicBlockActions.actions.get(this.actionID);
            }

            if (this.condition == null) {
               this.condition = LogicBlockConditions.conditions.get(this.conditionID);
            }

            if (this.interaction == null && this.interactionID != null) {
               this.interaction = LogicBlockInteractions.interactions.get(this.interactionID);
            }

            if (this.action == null || this.condition == null) {
               this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, Blocks.air);
               return;
            }

            this.action.accept(this);
            if (this.condition.apply(this)) {
               this.phase++;
               this.timer = 0;
            } else {
               this.timer++;
            }
         }

         if (!this.disguised) {
            this.markDirty();
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            this.disguised = true;
         }
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setInteger("phase", this.phase);
         nbt.setString("actionID", this.actionID);
         nbt.setString("conditionID", this.conditionID);
         if (this.interactionID != null) {
            nbt.setString("interactionID", this.interactionID);
         }

         nbt.setInteger("direction", this.direction.ordinal());
         if (this.disguise != null) {
            nbt.setInteger("disguiseMeta", this.disguiseMeta);
            nbt.setString("disguise", GameRegistry.findUniqueIdentifierFor(this.disguise).toString());
         }
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.phase = nbt.getInteger("phase");
         this.actionID = nbt.getString("actionID");
         this.conditionID = nbt.getString("conditionID");
         if (nbt.hasKey("interactionID")) {
            this.interactionID = nbt.getString("interactionID");
         }

         this.direction = ForgeDirection.getOrientation(nbt.getInteger("direction"));
         if (nbt.hasKey("disguise")) {
            this.disguiseMeta = nbt.getInteger("disguiseMeta");
            this.disguise = Block.getBlockFromName(nbt.getString("disguise"));
         }
      }

      public Packet getDescriptionPacket() {
         NBTTagCompound nbt = new NBTTagCompound();
         this.writeToNBT(nbt);
         return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
      }

      public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
         this.readFromNBT(pkt.func_148857_g());
         this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
      }
   }
}
