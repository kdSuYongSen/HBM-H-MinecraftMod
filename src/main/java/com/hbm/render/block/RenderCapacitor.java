package com.hbm.render.block;

import com.hbm.blocks.machine.MachineCapacitor;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.ObjUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderCapacitor implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      GL11.glPushMatrix();
      Tessellator tessellator = Tessellator.instance;
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      MachineCapacitor capacitor = (MachineCapacitor)block;
      tessellator.startDrawingQuads();
      ObjUtil.renderPartWithIcon(ResourceManager.capacitor, "Top", capacitor.iconTop, tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.capacitor, "Side", capacitor.iconSide, tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.capacitor, "Bottom", capacitor.iconBottom, tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.capacitor, "InnerTop", capacitor.iconInnerTop, tessellator, 0.0F, false);
      ObjUtil.renderPartWithIcon(ResourceManager.capacitor, "InnerSide", capacitor.iconInnerSide, tessellator, 0.0F, false);
      tessellator.draw();
      GL11.glPopMatrix();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      MachineCapacitor capacitor = (MachineCapacitor)block;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      float flip = 0.0F;
      float rotation = 0.0F;
      int meta = world.getBlockMetadata(x, y, z);
      if (meta == 0) {
         flip = (float) Math.PI;
      }

      if (meta == 2) {
         rotation = (float) (Math.PI / 2);
      }

      if (meta == 3) {
         rotation = (float) (Math.PI * 3.0 / 2.0);
      }

      if (meta == 4) {
         rotation = (float) Math.PI;
      }

      if (rotation != 0.0F || meta == 5) {
         flip = (float) (Math.PI / 2);
      }

      tessellator.addTranslation(x + 0.5F, y + 0.5F, z + 0.5F);
      ObjUtil.renderPartWithIcon(ResourceManager.capacitor, "Top", capacitor.iconTop, tessellator, rotation, flip, true);
      ObjUtil.renderPartWithIcon(ResourceManager.capacitor, "Side", capacitor.iconSide, tessellator, rotation, flip, true);
      ObjUtil.renderPartWithIcon(ResourceManager.capacitor, "Bottom", capacitor.iconBottom, tessellator, rotation, flip, true);
      ObjUtil.renderPartWithIcon(ResourceManager.capacitor, "InnerTop", capacitor.iconInnerTop, tessellator, rotation, flip, true);
      ObjUtil.renderPartWithIcon(ResourceManager.capacitor, "InnerSide", capacitor.iconInnerSide, tessellator, rotation, flip, true);
      tessellator.addTranslation(-x - 0.5F, -y - 0.5F, -z - 0.5F);
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return MachineCapacitor.renderID;
   }
}
