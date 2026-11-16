package com.hbm.render.item;

import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.NotableComments;
import com.hbm.main.ResourceManager;
import com.hbm.tileentity.DoorDecl;
import com.hbm.util.Clock;
import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@NotableComments
public class ItemRenderLibraryDoors {
   public static void init() {
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.vault_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(3.5, 3.5, 3.5);
         }

         @Override
         public void renderCommon() {
            GL11.glTranslated(0.0, -1.0, 0.0);
            int index = (int)(Clock.get_ms() % (DoorDecl.VAULT_DOOR.getSkinCount() * 1000) / 1000L);
            ResourceLocation doorTex = ResourceManager.pheo_vault_door_3;
            ResourceLocation labelTex = ResourceManager.pheo_label_101;
            switch (index) {
               case 1:
                  labelTex = ResourceManager.pheo_label_87;
                  break;
               case 2:
                  labelTex = ResourceManager.pheo_label_106;
                  break;
               case 3:
                  doorTex = ResourceManager.pheo_vault_door_4;
                  labelTex = ResourceManager.pheo_label_81;
                  break;
               case 4:
                  doorTex = ResourceManager.pheo_vault_door_4;
                  labelTex = ResourceManager.pheo_label_111;
                  break;
               case 5:
                  doorTex = ResourceManager.pheo_vault_door_s;
                  labelTex = ResourceManager.pheo_label_2;
                  break;
               case 6:
                  doorTex = ResourceManager.pheo_vault_door_s;
                  labelTex = ResourceManager.pheo_label_99;
            }

            ItemRenderLibraryDoors.bindTexture(doorTex);
            ResourceManager.pheo_vault_door.renderPart("Door");
            ItemRenderLibraryDoors.bindTexture(labelTex);
            ResourceManager.pheo_vault_door.renderPart("Label");
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.secure_access_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.75, 0.0);
            GL11.glScaled(2.4, 2.4, 2.4);
         }

         @Override
         public void renderCommon() {
            GL11.glTranslated(0.0, 1.0, 0.0);
            Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.SECURE_ACCESS_DOOR.getCyclingSkins());
            GL11.glShadeModel(7425);
            ResourceManager.pheo_secure_door.renderAll();
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.fire_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(3.5, 3.5, 3.5);
         }

         @Override
         public void renderCommon() {
            Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.FIRE_DOOR.getCyclingSkins());
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glShadeModel(7425);
            ResourceManager.pheo_fire_door.renderAll();
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.sliding_blast_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.75, 0.0);
            GL11.glScaled(2.5, 2.5, 2.5);
         }

         @Override
         public void renderCommon() {
            Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.SLIDE_DOOR.getCyclingSkins());
            GL11.glShadeModel(7425);
            ResourceManager.pheo_blast_door.renderAll();
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.large_vehicle_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.0, 0.0);
            GL11.glScaled(1.8, 1.8, 1.8);
         }

         @Override
         public void renderCommon() {
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.LARGE_VEHICLE_DOOR.getCyclingSkins());
            GL11.glShadeModel(7425);
            ResourceManager.pheo_vehicle_door.renderAll();
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.water_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.0, 0.0);
            GL11.glScaled(4.0, 4.0, 4.0);
         }

         @Override
         public void renderCommon() {
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.WATER_DOOR.getCyclingSkins());
            GL11.glShadeModel(7425);
            ResourceManager.pheo_water_door.renderAll();
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.silo_hatch), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.0, 0.0);
            GL11.glScaled(2.0, 2.0, 2.0);
         }

         @Override
         public void renderCommon() {
            ItemRenderLibraryDoors.bindTexture(ResourceManager.silo_hatch_tex);
            GL11.glShadeModel(7425);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            ResourceManager.silo_hatch.renderPart("Frame");
            GL11.glTranslated(0.0, 0.875, -1.875);
            GL11.glRotated(-120.0, 1.0, 0.0, 0.0);
            GL11.glTranslated(0.0, -0.875, 1.875);
            GL11.glTranslated(0.0, 0.25, 0.0);
            ResourceManager.silo_hatch.renderPart("Hatch");
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.silo_hatch_large), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.0, 0.0);
            GL11.glScaled(1.5, 1.5, 1.5);
         }

         @Override
         public void renderCommon() {
            ItemRenderLibraryDoors.bindTexture(ResourceManager.silo_hatch_large_tex);
            GL11.glShadeModel(7425);
            GL11.glTranslated(1.0, 0.0, 0.0);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            ResourceManager.silo_hatch_large.renderPart("Frame");
            GL11.glTranslated(0.0, 0.875, -2.875);
            GL11.glRotated(-120.0, 1.0, 0.0, 0.0);
            GL11.glTranslated(0.0, -0.875, 2.875);
            GL11.glTranslated(0.0, 0.25, 0.0);
            ResourceManager.silo_hatch_large.renderPart("Hatch");
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.qe_containment), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.5, 0.0);
            GL11.glScaled(3.8, 3.8, 3.8);
         }

         @Override
         public void renderCommon() {
            Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.QE_CONTAINMENT.getCyclingSkins());
            GL11.glShadeModel(7425);
            ResourceManager.pheo_containment_door.renderAll();
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.qe_sliding_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(5.0, 5.0, 5.0);
         }

         @Override
         public void renderCommon() {
            Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.QE_SLIDING.getCyclingSkins());
            GL11.glShadeModel(7425);
            ResourceManager.pheo_sliding_door.renderAll();
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.round_airlock_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.75, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommon() {
            Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.ROUND_AIRLOCK_DOOR.getCyclingSkins());
            GL11.glShadeModel(7425);
            ResourceManager.pheo_airlock_door.renderAll();
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.sliding_seal_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -5.0, 0.0);
            GL11.glScaled(7.0, 7.0, 7.0);
         }

         @Override
         public void renderCommon() {
            Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.SLIDING_SEAL_DOOR.getCyclingSkins());
            GL11.glShadeModel(7425);
            ResourceManager.pheo_seal_door.renderAll();
            GL11.glShadeModel(7424);
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.blast_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommon() {
            ItemRenderLibraryDoors.bindTexture(ResourceManager.blast_door_base_tex);
            ResourceManager.blast_door_base.renderAll();
            ItemRenderLibraryDoors.bindTexture(ResourceManager.blast_door_tooth_tex);
            ResourceManager.blast_door_tooth.renderAll();
            ItemRenderLibraryDoors.bindTexture(ResourceManager.blast_door_slider_tex);
            ResourceManager.blast_door_slider.renderAll();
            ItemRenderLibraryDoors.bindTexture(ResourceManager.blast_door_block_tex);
            ResourceManager.blast_door_block.renderAll();
         }
      });
      ItemRenderLibrary.renderers.put(Item.getItemFromBlock(ModBlocks.cargo_door), new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.0, 0.0);
            GL11.glScaled(4.0, 4.0, 4.0);
         }

         @Override
         public void renderCommon() {
            ItemRenderLibraryDoors.bindTexture(ResourceManager.pheo_cargo_door_tex);
            GL11.glShadeModel(7425);
            GL11.glScaled(0.9, 0.9, 0.9);
            GL11.glTranslated(0.0, 0.3, 0.0);
            ResourceManager.pheo_cargo_door.renderPart("Frame");
            ResourceManager.pheo_cargo_door.renderPart("DoorTop");
            ResourceManager.pheo_cargo_door.renderPart("DoorBot");
            GL11.glShadeModel(7424);
         }
      });
   }

   private static void bindTexture(ResourceLocation res) {
      Minecraft.getMinecraft().renderEngine.bindTexture(res);
   }
}
