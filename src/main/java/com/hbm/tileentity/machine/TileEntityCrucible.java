package com.hbm.tileentity.machine;

import api.hbm.block.ICrucibleAcceptor;
import api.hbm.tile.IHeatSource;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerCrucible;
import com.hbm.inventory.gui.GUICrucible;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.inventory.recipes.CrucibleRecipe;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IMetalCopiable;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.BobMathUtil;
import com.hbm.util.CrucibleUtil;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityCrucible extends TileEntityMachineBase implements IGUIProvider, ICrucibleAcceptor, IConfigurableMachine, IMetalCopiable, IControlReceiver {
   public int heat;
   public int progress;
   public String recipe = "null";
   public List<Mats.MaterialStack> recipeStack = new ArrayList<>();
   public List<Mats.MaterialStack> wasteStack = new ArrayList<>();
   public static int recipeZCapacity = MaterialShapes.BLOCK.q(16);
   public static int wasteZCapacity = MaterialShapes.BLOCK.q(16);
   public static int processTime = 20000;
   public static double diffusion = 0.25;
   public static int maxHeat = 100000;
   AxisAlignedBB bb = null;

   @Override
   public String getConfigName() {
      return "crucible";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      recipeZCapacity = IConfigurableMachine.grab(obj, "I:recipeCapacity", recipeZCapacity);
      wasteZCapacity = IConfigurableMachine.grab(obj, "I:wasteCapacity", wasteZCapacity);
      processTime = IConfigurableMachine.grab(obj, "I:processHeat", processTime);
      diffusion = IConfigurableMachine.grab(obj, "D:diffusion", diffusion);
      maxHeat = IConfigurableMachine.grab(obj, "I:heatCap", maxHeat);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:recipeCapacity").value(recipeZCapacity);
      writer.name("I:wasteCapacity").value(wasteZCapacity);
      writer.name("I:processHeat").value(processTime);
      writer.name("D:diffusion").value(diffusion);
      writer.name("I:heatCap").value(maxHeat);
   }

   public TileEntityCrucible() {
      super(10);
   }

   @Override
   public String getName() {
      return "container.machineCrucible";
   }

   @Override
   public int getInventoryStackLimit() {
      return 1;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.tryPullHeat();
         if (this.worldObj.getTotalWorldTime() % 5L == 0L) {
            for (EntityItem item : this.worldObj
               .getEntitiesWithinAABB(
                  EntityItem.class,
                  AxisAlignedBB.getBoundingBox(this.xCoord - 0.5, this.yCoord + 0.5, this.zCoord - 0.5, this.xCoord + 1.5, this.yCoord + 1, this.zCoord + 1.5)
               )) {
               if (!item.isDead) {
                  ItemStack stack = item.getEntityItem();
                  if (this.isItemSmeltable(stack)) {
                     for (int i = 1; i < 10; i++) {
                        if (this.slots[i] == null) {
                           if (stack.stackSize == 1) {
                              this.slots[i] = stack.copy();
                              item.setDead();
                              item.delayBeforeCanPickup = 60;
                              break;
                           }

                           this.slots[i] = stack.copy();
                           this.slots[i].stackSize = 1;
                           stack.stackSize--;
                           this.markChanged();
                        }
                     }
                  }
               }
            }
         }

         int totalCap = recipeZCapacity + wasteZCapacity;
         int totalMass = 0;

         for (Mats.MaterialStack stack : this.recipeStack) {
            totalMass += stack.amount;
         }

         for (Mats.MaterialStack stack : this.wasteStack) {
            totalMass += stack.amount;
         }

         double level = (double)totalMass / totalCap * 0.875;

         for (EntityLivingBase entity : this.worldObj
            .getEntitiesWithinAABB(
               EntityLivingBase.class,
               AxisAlignedBB.getBoundingBox(
                     this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5 + level, this.zCoord + 0.5
                  )
                  .expand(1.0, 0.0, 1.0)
            )) {
            entity.attackEntityFrom(DamageSource.lava, 5.0F);
            entity.setFire(5);
         }

         if (!this.trySmelt()) {
            this.progress = 0;
         }

         this.tryRecipe();
         if (!this.wasteStack.isEmpty()) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
            Vec3 impact = Vec3.createVectorHelper(0.0, 0.0, 0.0);
            Mats.MaterialStack didPour = CrucibleUtil.pourFullStack(
               this.worldObj,
               this.xCoord + 0.5 + dir.offsetX * 1.875,
               this.yCoord + 0.25,
               this.zCoord + 0.5 + dir.offsetZ * 1.875,
               6.0,
               true,
               this.wasteStack,
               MaterialShapes.NUGGET.q(3),
               impact
            );
            if (didPour != null) {
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "foundry");
               data.setInteger("color", didPour.material.moltenColor);
               data.setByte("dir", (byte)dir.ordinal());
               data.setFloat("off", 0.625F);
               data.setFloat("base", 0.625F);
               data.setFloat("len", Math.max(1.0F, this.yCoord - (float)(Math.ceil(impact.yCoord) - 0.875)));
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, this.xCoord + 0.5 + dir.offsetX * 1.875, this.yCoord, this.zCoord + 0.5 + dir.offsetZ * 1.875),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 50.0)
               );
            }

            PollutionHandler.incrementPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, 0.0019999999F);
         }

         if (!this.recipeStack.isEmpty()) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
            List<Mats.MaterialStack> toCast = new ArrayList<>();
            CrucibleRecipe recipe = this.getLoadedRecipe();
            if (recipe == null) {
               toCast.addAll(this.recipeStack);
            } else {
               for (Mats.MaterialStack stack : this.recipeStack) {
                  for (Mats.MaterialStack output : recipe.output) {
                     if (stack.material == output.material) {
                        toCast.add(stack);
                        break;
                     }
                  }
               }
            }

            Vec3 impact = Vec3.createVectorHelper(0.0, 0.0, 0.0);
            Mats.MaterialStack didPour = CrucibleUtil.pourFullStack(
               this.worldObj,
               this.xCoord + 0.5 + dir.offsetX * 1.875,
               this.yCoord + 0.25,
               this.zCoord + 0.5 + dir.offsetZ * 1.875,
               6.0,
               true,
               toCast,
               MaterialShapes.NUGGET.q(3),
               impact
            );
            if (didPour != null) {
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "foundry");
               data.setInteger("color", didPour.material.moltenColor);
               data.setByte("dir", (byte)dir.ordinal());
               data.setFloat("off", 0.625F);
               data.setFloat("base", 0.625F);
               data.setFloat("len", Math.max(1.0F, this.yCoord - (float)(Math.ceil(impact.yCoord) - 0.875)));
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, this.xCoord + 0.5 + dir.offsetX * 1.875, this.yCoord, this.zCoord + 0.5 + dir.offsetZ * 1.875),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 50.0)
               );
            }

            PollutionHandler.incrementPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, 0.0019999999F);
         }

         this.recipeStack.removeIf(o -> o.amount <= 0);
         this.wasteStack.removeIf(x -> x.amount <= 0);
         this.networkPackNT(25);
      } else if ((!this.recipeStack.isEmpty() || !this.wasteStack.isEmpty()) && this.worldObj.getTotalWorldTime() % 10L == 0L) {
         NBTTagCompound fx = new NBTTagCompound();
         fx.setString("type", "tower");
         fx.setFloat("lift", 10.0F);
         fx.setFloat("base", 0.75F);
         fx.setFloat("max", 3.5F);
         fx.setInteger("life", 100 + this.worldObj.rand.nextInt(20));
         fx.setInteger("color", 2105376);
         fx.setDouble("posX", this.xCoord + 0.5);
         fx.setDouble("posY", this.yCoord + 1);
         fx.setDouble("posZ", this.zCoord + 0.5);
         MainRegistry.proxy.effectNT(fx);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.progress);
      buf.writeInt(this.heat);
      ByteBufUtils.writeUTF8String(buf, this.recipe);
      buf.writeShort(this.recipeStack.size());

      for (Mats.MaterialStack sta : this.recipeStack) {
         if (sta.material == null) {
            buf.writeInt(-1);
         } else {
            buf.writeInt(sta.material.id);
         }

         buf.writeInt(sta.amount);
      }

      buf.writeShort(this.wasteStack.size());

      for (Mats.MaterialStack sta : this.wasteStack) {
         if (sta.material == null) {
            buf.writeInt(-1);
         } else {
            buf.writeInt(sta.material.id);
         }

         buf.writeInt(sta.amount);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.progress = buf.readInt();
      this.heat = buf.readInt();
      this.recipe = ByteBufUtils.readUTF8String(buf);
      this.recipeStack.clear();
      this.wasteStack.clear();
      int mats = buf.readShort();

      for (int i = 0; i < mats; i++) {
         int id = buf.readInt();
         if (id != -1) {
            this.recipeStack.add(new Mats.MaterialStack(Mats.matById.get(id), buf.readInt()));
         }
      }

      int var5 = buf.readShort();

      for (int ix = 0; ix < var5; ix++) {
         int id = buf.readInt();
         if (id != -1) {
            this.wasteStack.add(new Mats.MaterialStack(Mats.matById.get(id), buf.readInt()));
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.recipe = nbt.getString("recipe");
      int[] rec = nbt.getIntArray("rec");

      for (int i = 0; i < rec.length / 2; i++) {
         this.recipeStack.add(new Mats.MaterialStack(Mats.matById.get(rec[i * 2]), rec[i * 2 + 1]));
      }

      int[] was = nbt.getIntArray("was");

      for (int i = 0; i < was.length / 2; i++) {
         this.wasteStack.add(new Mats.MaterialStack(Mats.matById.get(was[i * 2]), was[i * 2 + 1]));
      }

      this.progress = nbt.getInteger("progress");
      this.heat = nbt.getInteger("heat");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setString("recipe", this.recipe);
      int[] rec = new int[this.recipeStack.size() * 2];
      int[] was = new int[this.wasteStack.size() * 2];

      for (int i = 0; i < this.recipeStack.size(); i++) {
         Mats.MaterialStack sta = this.recipeStack.get(i);
         rec[i * 2] = sta.material.id;
         rec[i * 2 + 1] = sta.amount;
      }

      for (int i = 0; i < this.wasteStack.size(); i++) {
         Mats.MaterialStack sta = this.wasteStack.get(i);
         was[i * 2] = sta.material.id;
         was[i * 2 + 1] = sta.amount;
      }

      nbt.setIntArray("rec", rec);
      nbt.setIntArray("was", was);
      nbt.setInteger("progress", this.progress);
      nbt.setInteger("heat", this.heat);
   }

   protected void tryPullHeat() {
      if (this.heat < maxHeat) {
         TileEntity con = this.worldObj.getTileEntity(this.xCoord, this.yCoord - 1, this.zCoord);
         if (con instanceof IHeatSource) {
            IHeatSource source = (IHeatSource)con;
            int diff = source.getHeatStored() - this.heat;
            if (diff == 0) {
               return;
            }

            diff = Math.min(diff, maxHeat - this.heat);
            if (diff > 0) {
               diff = (int)Math.ceil(diff * diffusion);
               source.useUpHeat(diff);
               this.heat += diff;
               if (this.heat > maxHeat) {
                  this.heat = maxHeat;
               }

               return;
            }
         }

         this.heat = Math.max(this.heat - Math.max(this.heat / 1000, 1), 0);
      }
   }

   protected boolean trySmelt() {
      if (this.heat < maxHeat / 2) {
         return false;
      } else {
         int slot = this.getFirstSmeltableSlot();
         if (slot == -1) {
            return false;
         } else {
            int delta = this.heat - maxHeat / 2;
            delta = (int)(delta * 0.05);
            this.progress += delta;
            this.heat -= delta;
            if (this.progress >= processTime) {
               this.progress = 0;
               List<Mats.MaterialStack> materials = Mats.getSmeltingMaterialsFromItem(this.slots[slot]);
               CrucibleRecipe recipe = this.getLoadedRecipe();

               for (Mats.MaterialStack material : materials) {
                  boolean recipeMaterial = recipe != null
                     && (this.getQuantaFromType(recipe.input, material.material) > 0 || this.getQuantaFromType(recipe.output, material.material) > 0);
                  if (recipeMaterial) {
                     this.addToStack(this.recipeStack, material);
                  } else {
                     this.addToStack(this.wasteStack, material);
                  }
               }

               this.decrStackSize(slot, 1);
            }

            return true;
         }
      }
   }

   protected void tryRecipe() {
      CrucibleRecipe recipe = this.getLoadedRecipe();
      if (recipe != null) {
         if (this.worldObj.getTotalWorldTime() % recipe.frequency <= 0L) {
            for (Mats.MaterialStack stack : recipe.input) {
               if (this.getQuantaFromType(this.recipeStack, stack.material) < stack.amount) {
                  return;
               }
            }

            for (Mats.MaterialStack stackx : this.recipeStack) {
               stackx.amount = stackx.amount - this.getQuantaFromType(recipe.input, stackx.material);
            }

            label41:
            for (Mats.MaterialStack out : recipe.output) {
               for (Mats.MaterialStack stackx : this.recipeStack) {
                  if (stackx.material == out.material) {
                     stackx.amount = stackx.amount + out.amount;
                     continue label41;
                  }
               }

               this.recipeStack.add(out.copy());
            }
         }
      }
   }

   protected int getFirstSmeltableSlot() {
      for (int i = 1; i < 10; i++) {
         ItemStack stack = this.slots[i];
         if (stack != null && this.isItemSmeltable(stack)) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return this.isItemSmeltable(stack);
   }

   public boolean isItemSmeltable(ItemStack stack) {
      List<Mats.MaterialStack> materials = Mats.getSmeltingMaterialsFromItem(stack);
      if (materials.isEmpty()) {
         return false;
      } else {
         CrucibleRecipe recipe = this.getLoadedRecipe();
         boolean matchesRecipe = recipe == null;
         int recipeContent = recipe != null ? recipe.getInputAmount() : 0;
         int recipeAmount = this.getQuantaFromType(this.recipeStack, null);
         int wasteAmount = this.getQuantaFromType(this.wasteStack, null);

         for (Mats.MaterialStack mat : materials) {
            int recipeInputRequired = recipe != null ? this.getQuantaFromType(recipe.input, mat.material) : 0;
            if (recipe != null && this.getQuantaFromType(recipe.output, mat.material) > 0) {
               recipeAmount += mat.amount;
               matchesRecipe = true;
            } else if (recipeInputRequired == 0) {
               wasteAmount += mat.amount;
            } else {
               int matMaximum = recipeInputRequired * recipeZCapacity / recipeContent;
               int amountStored = this.getQuantaFromType(this.recipeStack, mat.material);
               matchesRecipe = true;
               recipeAmount += mat.amount;
               if (recipe != null && amountStored + mat.amount > matMaximum) {
                  return false;
               }
            }
         }

         return recipeAmount <= recipeZCapacity && wasteAmount <= wasteZCapacity && matchesRecipe;
      }
   }

   public void addToStack(List<Mats.MaterialStack> stack, Mats.MaterialStack matStack) {
      for (Mats.MaterialStack mat : stack) {
         if (mat.material == matStack.material) {
            mat.amount = mat.amount + matStack.amount;
            return;
         }
      }

      stack.add(matStack.copy());
   }

   public CrucibleRecipe getLoadedRecipe() {
      return CrucibleRecipes.INSTANCE.recipeNameMap.get(this.recipe);
   }

   public int getQuantaFromType(Mats.MaterialStack[] stacks, NTMMaterial mat) {
      for (Mats.MaterialStack stack : stacks) {
         if (mat == null || stack.material == mat) {
            return stack.amount;
         }
      }

      return 0;
   }

   public int getQuantaFromType(List<Mats.MaterialStack> stacks, NTMMaterial mat) {
      int sum = 0;

      for (Mats.MaterialStack stack : stacks) {
         if (stack.material == mat) {
            return stack.amount;
         }

         if (mat == null) {
            sum += stack.amount;
         }
      }

      return sum;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int meta) {
      return new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCrucible(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICrucible(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean canAcceptPartialPour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      CrucibleRecipe recipe = this.getLoadedRecipe();
      if (recipe == null) {
         return this.getQuantaFromType(this.wasteStack, null) < wasteZCapacity;
      } else {
         int recipeContent = recipe.getInputAmount();
         int recipeInputRequired = this.getQuantaFromType(recipe.input, stack.material);
         int matMaximum = recipeInputRequired * recipeZCapacity / recipeContent;
         int amountStored = this.getQuantaFromType(this.recipeStack, stack.material);
         return amountStored < matMaximum && this.getQuantaFromType(this.recipeStack, null) < recipeZCapacity;
      }
   }

   @Override
   public Mats.MaterialStack pour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      CrucibleRecipe recipe = this.getLoadedRecipe();
      if (recipe == null) {
         int amount = this.getQuantaFromType(this.wasteStack, null);
         if (amount + stack.amount <= wasteZCapacity) {
            this.addToStack(this.wasteStack, stack.copy());
            return null;
         } else {
            int toAdd = wasteZCapacity - amount;
            this.addToStack(this.wasteStack, new Mats.MaterialStack(stack.material, toAdd));
            return new Mats.MaterialStack(stack.material, stack.amount - toAdd);
         }
      } else {
         int recipeContent = recipe.getInputAmount();
         int recipeInputRequired = this.getQuantaFromType(recipe.input, stack.material);
         int matMaximum = recipeInputRequired * recipeZCapacity / recipeContent;
         int amount = this.getQuantaFromType(this.recipeStack, stack.material);
         int amountTotal = this.getQuantaFromType(this.recipeStack, null);
         int toAdd = Math.min(matMaximum - amount, recipeZCapacity - amountTotal);
         toAdd = Math.min(toAdd, stack.amount);
         if (toAdd <= 0) {
            return stack;
         } else {
            this.addToStack(this.recipeStack, new Mats.MaterialStack(stack.material, toAdd));
            return toAdd < stack.amount ? new Mats.MaterialStack(stack.material, stack.amount - toAdd) : null;
         }
      }
   }

   @Override
   public boolean canAcceptPartialFlow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return false;
   }

   @Override
   public Mats.MaterialStack flow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return null;
   }

   @Override
   public int[] getMatsToCopy() {
      ArrayList<Integer> types = new ArrayList<>();

      for (Mats.MaterialStack stack : this.recipeStack) {
         types.add(stack.material.id);
      }

      for (Mats.MaterialStack stack : this.wasteStack) {
         types.add(stack.material.id);
      }

      return BobMathUtil.intCollectionToArray(types);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("index") && data.hasKey("selection")) {
         int index = data.getInteger("index");
         String selection = data.getString("selection");
         if (index == 0) {
            this.recipe = selection;
            this.markChanged();
         }
      }
   }
}
