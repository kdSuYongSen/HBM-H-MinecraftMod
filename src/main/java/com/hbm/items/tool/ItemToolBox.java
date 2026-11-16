package com.hbm.items.tool;

import com.hbm.inventory.container.ContainerToolBox;
import com.hbm.inventory.gui.GUIToolBox;
import com.hbm.items.ItemInventory;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.ItemStackUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemToolBox extends Item implements IGUIProvider {
   @SideOnly(Side.CLIENT)
   protected IIcon iconOpen;
   @SideOnly(Side.CLIENT)
   protected IIcon iconClosed;

   public ItemToolBox() {
      this.setMaxStackSize(1);
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 1;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.iconOpen = iconRegister.registerIcon("hbm:kit_toolbox_empty");
      this.iconClosed = iconRegister.registerIcon("hbm:kit_toolbox");
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(ItemStack stack, int renderPass) {
      if (stack.getTagCompound() != null && stack.getTagCompound().getBoolean("isOpen") && renderPass == 1) {
         return this.iconOpen;
      } else {
         return renderPass == 1 ? this.iconClosed : this.getIconFromDamageForRenderPass(stack.getItemDamage(), renderPass);
      }
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      list.add("Click with the toolbox to swap hotbars in/out of the toolbox.");
      list.add("Shift-click with the toolbox to open the toolbox.");
   }

   public List<Integer> getActiveRows(ItemStack box) {
      ItemStack[] stacks = ItemStackUtil.readStacksFromNBT(box, 24);
      if (stacks == null) {
         return new ArrayList<>();
      } else {
         List<Integer> activeRows = new ArrayList<>();

         for (int row = 0; row < 3; row++) {
            for (int slot = 0; slot < 8; slot++) {
               if (stacks[row * 8 + slot] != null) {
                  activeRows.add(row);
                  break;
               }
            }
         }

         return activeRows;
      }
   }

   public void moveRows(ItemStack box, EntityPlayer player) {
      ItemStack[] endingHotBar = new ItemStack[9];
      ItemStack[] stacksToTransferToBox = new ItemStack[8];
      boolean hasToolbox = false;
      int extraToolboxes = 0;

      for (int i = 0; i < 9; i++) {
         ItemStack slot = player.inventory.getStackInSlot(i);
         if (slot != null && slot.getItem() == ModItems.toolbox && i != player.inventory.currentItem) {
            extraToolboxes++;
            player.dropPlayerItemWithRandomChoice(slot, true);
            player.inventory.setInventorySlotContents(i, null);
         } else if (i == player.inventory.currentItem) {
            hasToolbox = true;
            endingHotBar[i] = slot;
         } else {
            stacksToTransferToBox[i - (hasToolbox ? 1 : 0)] = slot;
         }
      }

      if (extraToolboxes > 0) {
         if (extraToolboxes == 1) {
            player.addChatComponentMessage(
               new ChatComponentText("You can't toolbox a toolbox... ").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
            );
         } else {
            player.addChatComponentMessage(
               new ChatComponentText("You can't toolbox a toolbox... (x" + extraToolboxes + ")").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
            );
         }
      }

      ItemStack[] stacks = ItemStackUtil.readStacksFromNBT(box, 24);
      ItemStack[] endingStacks = new ItemStack[24];
      int lowestActiveIndex = Integer.MAX_VALUE;
      int lowestInactiveIndex = Integer.MAX_VALUE;
      if (stacks != null) {
         List<Integer> activeRows = this.getActiveRows(box);

         for (int ix = 0; ix < 3; ix++) {
            if (activeRows.contains(ix)) {
               lowestActiveIndex = Math.min(ix, lowestActiveIndex);
            } else {
               lowestInactiveIndex = Math.min(ix, lowestInactiveIndex);
            }
         }

         if (lowestInactiveIndex > 2) {
            lowestInactiveIndex = 2;
         } else {
            lowestInactiveIndex = Math.max(0, lowestInactiveIndex - 1);
         }

         for (Integer activeRowIndex : activeRows) {
            int activeIndex = 8 * activeRowIndex;
            if (activeRowIndex == lowestActiveIndex) {
               hasToolbox = false;

               for (int ixx = 0; ixx < 9; ixx++) {
                  if (ixx == player.inventory.currentItem) {
                     hasToolbox = true;
                  } else {
                     endingHotBar[ixx] = stacks[activeIndex + ixx - (hasToolbox ? 1 : 0)];
                  }
               }
            } else {
               int targetIndex = 8 * (activeRowIndex - 1);
               System.arraycopy(stacks, activeIndex, endingStacks, targetIndex, 8);
            }
         }
      }

      if (stacks == null) {
         lowestInactiveIndex = 0;
      }

      System.arraycopy(stacksToTransferToBox, 0, endingStacks, lowestInactiveIndex * 8, 8);

      for (int ixxx = 0; ixxx < endingHotBar.length; ixxx++) {
         player.inventory.setInventorySlotContents(ixxx, endingHotBar[ixxx]);
      }

      box.setTagCompound(new NBTTagCompound());
      ItemStackUtil.addStacksToNBT(box, endingStacks);
      NBTTagCompound nbt = box.getTagCompound();
      if (!nbt.hasNoTags()) {
         Random random = new Random();

         try {
            byte[] abyte = CompressedStreamTools.compress(nbt);
            if (abyte.length > 6000) {
               player.addChatComponentMessage(new ChatComponentText(EnumChatFormatting.RED + "Warning: Container NBT exceeds 6kB, contents will be ejected!"));
               ItemStack[] stacks1 = ItemStackUtil.readStacksFromNBT(box, 24);
               if (stacks1 == null) {
                  return;
               }

               for (ItemStack itemstack : stacks1) {
                  if (itemstack != null) {
                     float f = random.nextFloat() * 0.8F + 0.1F;
                     float f1 = random.nextFloat() * 0.8F + 0.1F;
                     float f2 = random.nextFloat() * 0.8F + 0.1F;

                     while (itemstack.stackSize > 0) {
                        int j1 = random.nextInt(21) + 10;
                        if (j1 > itemstack.stackSize) {
                           j1 = itemstack.stackSize;
                        }

                        itemstack.stackSize -= j1;
                        EntityItem entityitem = new EntityItem(
                           player.worldObj,
                           player.posX + f,
                           player.posY + f1,
                           player.posZ + f2,
                           new ItemStack(itemstack.getItem(), j1, itemstack.getItemDamage())
                        );
                        if (itemstack.hasTagCompound()) {
                           entityitem.getEntityItem().setTagCompound((NBTTagCompound)itemstack.getTagCompound().copy());
                        }

                        float f3 = 0.05F;
                        entityitem.motionX = (float)random.nextGaussian() * f3 + player.motionX;
                        entityitem.motionY = (float)random.nextGaussian() * f3 + 0.2F + player.motionY;
                        entityitem.motionZ = (float)random.nextGaussian() * f3 + player.motionZ;
                        player.worldObj.spawnEntityInWorld(entityitem);
                     }
                  }
               }

               box.setTagCompound(new NBTTagCompound());
            }
         } catch (IOException var25) {
         }
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         if (!player.isSneaking()) {
            this.moveRows(stack, player);
            player.inventoryContainer.detectAndSendChanges();
         } else {
            if (stack.getTagCompound() == null) {
               stack.setTagCompound(new NBTTagCompound());
            }

            stack.getTagCompound().setBoolean("isOpen", true);
            player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
         }
      }

      return stack;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerToolBox(player.inventory, new ItemToolBox.InventoryToolBox(player, player.getHeldItem()));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIToolBox(player.inventory, new ItemToolBox.InventoryToolBox(player, player.getHeldItem()));
   }

   public static class InventoryToolBox extends ItemInventory {
      public InventoryToolBox(EntityPlayer player, ItemStack box) {
         this.player = player;
         this.target = box;
         this.slots = new ItemStack[this.getSizeInventory()];
         if (!box.hasTagCompound()) {
            box.setTagCompound(new NBTTagCompound());
         }

         ItemStack[] fromNBT = ItemStackUtil.readStacksFromNBT(box, this.slots.length);
         if (fromNBT != null) {
            System.arraycopy(fromNBT, 0, this.slots, 0, this.slots.length);
         }
      }

      public int getSizeInventory() {
         return 24;
      }

      public String getInventoryName() {
         return "container.toolBox";
      }

      public boolean hasCustomInventoryName() {
         return this.target.hasDisplayName();
      }

      @Override
      public void closeInventory() {
         super.closeInventory();
         this.target.getTagCompound().removeTag("isOpen");
         this.target.getTagCompound().setInteger("rand", this.player.worldObj.rand.nextInt());
         this.player.inventoryContainer.detectAndSendChanges();
      }

      @Override
      public boolean isItemValidForSlot(int slot, ItemStack stack) {
         return stack.getItem() != ModItems.toolbox;
      }
   }
}
