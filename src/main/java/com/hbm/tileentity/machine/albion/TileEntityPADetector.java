package com.hbm.tileentity.machine.albion;

import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.container.ContainerPADetector;
import com.hbm.inventory.gui.GUIPADetector;
import com.hbm.inventory.recipes.ParticleAcceleratorRecipes;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.satellites.SatelliteDetector;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TilePort;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityPADetector
   extends TileEntityCooledBase
   implements IGUIProvider,
   IParticleUser,
   SimpleComponent,
   CompatHandler.OCComponent,
   IRORValueProvider {
   public static final long usage = 100000L;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityPADetector() {
      super(5);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 4, this.yCoord, this.zCoord - rot.offsetZ * 4, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 4, this.yCoord + 1, this.zCoord - rot.offsetZ * 4, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 4, this.yCoord - 1, this.zCoord - rot.offsetZ * 4, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 4 + dir.offsetX, this.yCoord, this.zCoord - rot.offsetZ * 4 + dir.offsetZ, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 4 - dir.offsetX, this.yCoord, this.zCoord - rot.offsetZ * 4 - dir.offsetZ, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.paDetector";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.getMaxPower());
      }

      super.updateEntity();
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot == 1 || slot == 2;
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return slot == 3 || slot == 4;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1, 2, 3, 4};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 4, this.yCoord - 2, this.zCoord - 4, this.xCoord + 5, this.yCoord + 3, this.zCoord + 5);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerPADetector(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPADetector(player.inventory, this);
   }

   @Override
   public boolean canParticleEnter(TileEntityPASource.Particle particle, ForgeDirection dir, int x, int y, int z) {
      ForgeDirection detectorDir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
      BlockPos input = new BlockPos(this.xCoord, this.yCoord, this.zCoord).offset(detectorDir, -4);
      return input.compare(x, y, z) && detectorDir == dir;
   }

   @Override
   public void onEnter(TileEntityPASource.Particle particle, ForgeDirection dir) {
      particle.invalid = true;
      if (particle.defocus > 0) {
         particle.crash(TileEntityPASource.PAState.CRASH_DEFOCUS);
      } else if (this.power < 100000L) {
         particle.crash(TileEntityPASource.PAState.CRASH_NOPOWER);
      } else if (!this.isCool()) {
         particle.crash(TileEntityPASource.PAState.CRASH_NOCOOL);
      } else {
         this.power -= 100000L;

         for (ParticleAcceleratorRecipes.ParticleAcceleratorRecipe recipe : ParticleAcceleratorRecipes.recipes) {
            if (recipe.matchesRecipe(particle.input1, particle.input2)) {
               if (particle.momentum < recipe.momentum) {
                  particle.crash(TileEntityPASource.PAState.CRASH_UNDERSPEED);
                  return;
               }

               if (this.canAccept(recipe)) {
                  if (recipe.output1.getItem().hasContainerItem(recipe.output1)) {
                     this.decrStackSize(1, 1);
                  }

                  if (recipe.output2 != null && recipe.output2.getItem().hasContainerItem(recipe.output2)) {
                     this.decrStackSize(2, 1);
                  }

                  if (this.slots[3] == null) {
                     this.slots[3] = recipe.output1.copy();
                  } else {
                     this.slots[3].stackSize = this.slots[3].stackSize + recipe.output1.stackSize;
                  }

                  if (recipe.output2 != null) {
                     if (this.slots[4] == null) {
                        this.slots[4] = recipe.output2.copy();
                     } else {
                        this.slots[4].stackSize = this.slots[4].stackSize + recipe.output2.stackSize;
                     }
                  }
               }

               if (recipe.output1 != null && recipe.output1.getItem() == ModItems.particle_digamma
                  || recipe.output2 != null && recipe.output2.getItem() == ModItems.particle_digamma) {
                  for (EntityPlayer player : this.worldObj
                     .getEntitiesWithinAABB(
                        EntityPlayer.class,
                        AxisAlignedBB.getBoundingBox(
                              this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5
                           )
                           .expand(100.0, 50.0, 100.0)
                     )) {
                     player.triggerAchievement(MainRegistry.achOmega12);
                  }
               }

               SatelliteDetector.reportEvent(this.worldObj, 10, SatelliteDetector.BurstIntensity.MEDIUM, this.xCoord, this.zCoord);
               SatelliteRayScan.reportEvent(this.worldObj, this.xCoord, this.yCoord, this.zCoord, "HIGH_ENERGY_PARTICLES", 600);
               particle.crash(TileEntityPASource.PAState.SUCCESS);
               return;
            }
         }

         particle.crash(TileEntityPASource.PAState.CRASH_NORECIPE);
      }
   }

   public boolean canAccept(ParticleAcceleratorRecipes.ParticleAcceleratorRecipe recipe) {
      return this.checkSlot(recipe.output1, 1, 3) && this.checkSlot(recipe.output2, 2, 4);
   }

   public boolean checkSlot(ItemStack output, int containerSlot, int outputSlot) {
      if (output != null) {
         if (this.slots[outputSlot] != null
            && (
               this.slots[outputSlot].getItem() != output.getItem()
                  || this.slots[outputSlot].getItemDamage() != output.getItemDamage()
                  || this.slots[outputSlot].stackSize + output.stackSize > output.getMaxStackSize()
            )) {
            return false;
         }

         if (output.getItem().hasContainerItem(output)) {
            ItemStack container = output.getItem().getContainerItem(output);
            if (this.slots[containerSlot] == null
               || this.slots[containerSlot].getItem() != container.getItem()
               || this.slots[containerSlot].getItemDamage() != container.getItemDamage()) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:temperature", "VAL:pfmcold", "VAL:pfm"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:temperature".equals(name)) {
         return "" + (int)this.temperature;
      } else if ("VAL:pfmcold".equals(name)) {
         return "" + this.coolantTanks[0].getFill();
      } else {
         return "VAL:pfm".equals(name) ? "" + this.coolantTanks[1].getFill() : null;
      }
   }

   @Override
   public BlockPos getExitPos(TileEntityPASource.Particle particle) {
      return null;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_pa_detector";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoolant(Context context, Arguments args) {
      return new Object[]{this.coolantTanks[0].getFill(), this.coolantTanks[0].getMaxFill(), this.coolantTanks[1].getFill(), this.coolantTanks[1].getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCrafting(Context context, Arguments args) {
      Object[] items = new Object[]{"", 0, "", 0, "", 0, "", 0};

      for (int i = 0; i < 4; i++) {
         ItemStack slot = this.slots[i + 1];
         if (slot != null) {
            items[i * 2] = slot.getUnlocalizedName();
            items[i * 2 + 1] = slot.stackSize;
         }
      }

      return items;
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      Object[] items = new Object[]{"", 0, "", 0, "", 0, "", 0};

      for (int i = 0; i < 4; i++) {
         ItemStack slot = this.slots[i + 1];
         if (slot != null) {
            items[i * 2] = slot.getUnlocalizedName();
            items[i * 2 + 1] = slot.stackSize;
         }
      }

      return new Object[]{
         this.getPower(),
         this.getMaxPower(),
         this.coolantTanks[0].getFill(),
         this.coolantTanks[0].getMaxFill(),
         this.coolantTanks[1].getFill(),
         this.coolantTanks[1].getMaxFill(),
         items[0],
         items[1],
         items[2],
         items[3],
         items[4],
         items[5],
         items[6],
         items[7]
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getEnergyInfo", "getCoolant", "getCrafting", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getCoolant":
            return this.getCoolant(context, args);
         case "getCrafting":
            return this.getCrafting(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }
}
