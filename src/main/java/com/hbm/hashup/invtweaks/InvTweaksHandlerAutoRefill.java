package com.hbm.hashup.invtweaks;

import com.hbm.hashup.invtweaks.api.IItemTreeItem;
import com.hbm.hashup.invtweaks.api.container.ContainerSection;
import com.hbm.hashup.invtweaks.InvTweaksBridge;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;

public class InvTweaksHandlerAutoRefill extends InvTweaksObfuscation {
   private static final Logger log = InvTweaks.log;
   private InvTweaksConfig config = null;

   public InvTweaksHandlerAutoRefill(Minecraft mc, InvTweaksConfig config) {
      super(mc);
      this.setConfig(config);
   }

   public void setConfig(InvTweaksConfig config) {
      this.config = config;
   }

   public void autoRefillSlot(int slot, String wantedId, int wantedDamage) throws Exception {
      InvTweaksContainerSectionManager container = new InvTweaksContainerSectionManager(this.mc, ContainerSection.INVENTORY);
      ItemStack replacementStack = null;
      int replacementStackSlot = -1;
      boolean refillBeforeBreak = this.config.getProperty("autoRefillBeforeBreak").equals("true");
      boolean hasSubtypes = false;
      Item original = (Item)Item.itemRegistry.getObject(wantedId);
      if (original != null) {
         hasSubtypes = original.getHasSubtypes();
      }

      List<InvTweaksConfigSortingRule> matchingRules = new ArrayList<>();
      List<InvTweaksConfigSortingRule> rules = this.config.getRules();
      InvTweaksItemTree tree = this.config.getTree();
      if (!tree.isItemUnknown(wantedId, wantedDamage)) {
         for (IItemTreeItem item : tree.getItems(wantedId, wantedDamage)) {
            if (!hasSubtypes || item.getDamage() == wantedDamage || item.getDamage() == 32767) {
               matchingRules.add(new InvTweaksConfigSortingRule(tree, "D" + (slot - 26), item.getName(), 36, 9));
            }
         }

         for (InvTweaksConfigSortingRule rule : rules) {
            if (rule.getType() == InvTweaksConfigSortingRuleType.SLOT || rule.getType() == InvTweaksConfigSortingRuleType.COLUMN) {
               for (int preferredSlot : rule.getPreferredSlots()) {
                  if (slot == preferredSlot) {
                     matchingRules.add(rule);
                     break;
                  }
               }
            }
         }

         for (InvTweaksConfigSortingRule rulex : matchingRules) {
            for (int i = 0; i < 36; i++) {
               ItemStack candidateStack = container.getItemStack(i);
               if (candidateStack != null) {
                  List<IItemTreeItem> candidateItems = tree.getItems(
                     Item.itemRegistry.getNameForObject(candidateStack.getItem()), candidateStack.getItemDamage()
                  );
                  if (tree.matches(candidateItems, rulex.getKeyword())) {
                     if (candidateStack.getMaxStackSize() == 1) {
                        if ((replacementStack == null || candidateStack.getItemDamage() > replacementStack.getItemDamage())
                           && (
                              !refillBeforeBreak
                                 || candidateStack.getMaxDamage() - candidateStack.getItemDamage() > this.config.getIntProperty("autoRefillDamageThreshhold")
                           )) {
                           replacementStack = candidateStack;
                           replacementStackSlot = i;
                        }
                     } else if (replacementStack == null || candidateStack.stackSize < replacementStack.stackSize) {
                        replacementStack = candidateStack;
                        replacementStackSlot = i;
                     }
                  }
               }
            }
         }
      } else {
         for (int ix = 0; ix < 36; ix++) {
            ItemStack candidateStack = container.getItemStack(ix);
            if (candidateStack != null
               && ObjectUtils.equals(Item.itemRegistry.getNameForObject(candidateStack.getItem()), wantedId)
               && candidateStack.getItemDamage() == wantedDamage) {
               replacementStack = candidateStack;
               replacementStackSlot = ix;
               break;
            }
         }
      }

      if (replacementStack != null || refillBeforeBreak && container.getSlot(slot).getStack() != null) {
         log.info("Automatic stack replacement.");
         InvTweaks.getInstance()
            .addScheduledTask(
               this.mc.theWorld.getTotalWorldTime() + 1L,
               (new Runnable() {
                     private InvTweaksContainerSectionManager containerMgr;
                     private int targetedSlot;
                     private int i;
                     private String expectedItemId;
                     private boolean refillBeforeBreak;

                     public Runnable init(Minecraft mc, int ixx, int currentItem, boolean refillBeforeBreakx) throws Exception {
                        this.containerMgr = new InvTweaksContainerSectionManager(mc, ContainerSection.INVENTORY);
                        this.targetedSlot = currentItem;
                        if (ixx != -1) {
                           this.i = ixx;
                           this.expectedItemId = Item.itemRegistry.getNameForObject(this.containerMgr.getItemStack(ixx).getItem());
                        } else {
                           this.i = this.containerMgr.getFirstEmptyIndex();
                           this.expectedItemId = null;
                        }

                        this.refillBeforeBreak = refillBeforeBreakx;
                        return this;
                     }

                     @Override
                     public void run() {
                        ItemStack stack = this.containerMgr.getItemStack(this.i);
                        if (stack != null && StringUtils.equals(Item.itemRegistry.getNameForObject(stack.getItem()), this.expectedItemId)
                           || this.refillBeforeBreak) {
                           if (!this.containerMgr.move(this.targetedSlot, this.i) && !this.containerMgr.move(this.i, this.targetedSlot)) {
                              InvTweaksHandlerAutoRefill.log.warn("Failed to move stack for autoreplace, despite of prior tests.");
                           } else {
                              if (!InvTweaksHandlerAutoRefill.this.config.getProperty("enableSounds").equals("false")) {
                                 InvTweaksHandlerAutoRefill.this.mc
                                    .getSoundHandler()
                                    .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("mob.chicken.plop"), 1.0F));
                              }

                              if (this.containerMgr.getItemStack(this.i) != null && this.i >= 27) {
                                 for (int j = 0; j < 36; j++) {
                                    if (this.containerMgr.getItemStack(j) == null) {
                                       this.containerMgr.move(this.i, j);
                                       break;
                                    }
                                 }
                              }

                              InvTweaksBridge.INSTANCE.sortComplete();
                           }
                        }
                     }
                  })
                  .init(this.mc, replacementStackSlot, slot, refillBeforeBreak)
            );
      }
   }

   private static void trySleep(int delay) {
      try {
         Thread.sleep(delay);
      } catch (InterruptedException var2) {
      }
   }
}
