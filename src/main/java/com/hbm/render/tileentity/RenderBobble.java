package com.hbm.render.tileentity;

import com.hbm.blocks.generic.BlockBobble;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import com.hbm.main.ResourceManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderBobble extends TileEntitySpecialRenderer {
   public static RenderBobble instance = new RenderBobble();
   public static final IModelCustom bobble = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/trinkets/bobble.obj"));
   public static final ResourceLocation socket = new ResourceLocation("hbm", "textures/models/trinkets/socket.png");
   public static final ResourceLocation glow = new ResourceLocation("hbm", "textures/models/trinkets/glow.png");
   public static final ResourceLocation lamp = new ResourceLocation("hbm", "textures/blocks/fluorescent_lamp.png");
   public static final ResourceLocation bobble_vaultboy = new ResourceLocation("hbm", "textures/models/trinkets/vaultboy.png");
   public static final ResourceLocation bobble_hbm = new ResourceLocation("hbm", "textures/models/trinkets/hbm.png");
   public static final ResourceLocation bobble_pu238 = new ResourceLocation("hbm", "textures/models/trinkets/pellet.png");
   public static final ResourceLocation bobble_frizzle = new ResourceLocation("hbm", "textures/models/trinkets/frizzle.png");
   public static final ResourceLocation bobble_vt = new ResourceLocation("hbm", "textures/models/trinkets/vt.png");
   public static final ResourceLocation bobble_doc = new ResourceLocation("hbm", "textures/models/trinkets/doctor17ph.png");
   public static final ResourceLocation bobble_blue = new ResourceLocation("hbm", "textures/models/trinkets/thebluehat.png");
   public static final ResourceLocation bobble_pheo = new ResourceLocation("hbm", "textures/models/trinkets/pheo.png");
   public static final ResourceLocation bobble_adam = new ResourceLocation("hbm", "textures/models/trinkets/adam29.png");
   public static final ResourceLocation bobble_uffr = new ResourceLocation("hbm", "textures/models/trinkets/uffr.png");
   public static final ResourceLocation bobble_vaer = new ResourceLocation("hbm", "textures/models/trinkets/vaer.png");
   public static final ResourceLocation bobble_nos = new ResourceLocation("hbm", "textures/models/trinkets/nos.png");
   public static final ResourceLocation bobble_drillgon = new ResourceLocation("hbm", "textures/models/trinkets/drillgon200.png");
   public static final ResourceLocation bobble_cirno = new ResourceLocation("hbm", "textures/models/trinkets/cirno.png");
   public static final ResourceLocation bobble_microwave = new ResourceLocation("hbm", "textures/models/trinkets/microwave.png");
   public static final ResourceLocation bobble_peep = new ResourceLocation("hbm", "textures/models/trinkets/peep.png");
   public static final ResourceLocation bobble_mellow = new ResourceLocation("hbm", "textures/models/trinkets/mellowrpg8.png");
   public static final ResourceLocation bobble_mellow_glow = new ResourceLocation("hbm", "textures/models/trinkets/mellowrpg8_glow.png");
   public static final ResourceLocation bobble_abel = new ResourceLocation("hbm", "textures/models/trinkets/abel.png");
   public static final ResourceLocation bobble_abel_glow = new ResourceLocation("hbm", "textures/models/trinkets/abel_glow.png");
   private long time;
   public static double[] rotLeftArm = new double[]{0.0, 0.0, 0.0};
   public static double[] rotRightArm = new double[]{0.0, 0.0, 0.0};
   public static double[] rotLeftLeg = new double[]{0.0, 0.0, 0.0};
   public static double[] rotRightLeg = new double[]{0.0, 0.0, 0.0};
   public static double rotBody = 0.0;
   public static double[] rotHead = new double[]{0.0, 0.0, 0.0};
   private ResourceLocation shot_tex = new ResourceLocation("hbm:textures/models/ModelUboinik.png");

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float intero) {
      this.time = System.currentTimeMillis();
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      double scale = 0.25;
      GL11.glScaled(scale, scale, scale);
      BlockBobble.TileEntityBobble te = (BlockBobble.TileEntityBobble)tile;
      BlockBobble.BobbleType type = te.type;
      GL11.glRotated(22.5 * tile.getBlockMetadata() + 90.0, 0.0, -1.0, 0.0);
      this.renderBobble(type);
      GL11.glPopMatrix();
   }

   public void renderBobble(BlockBobble.BobbleType type) {
      GL11.glEnable(2896);
      GL11.glEnable(32826);
      this.bindTexture(socket);
      bobble.renderPart("Socket");
      switch (type) {
         case STRENGTH:
         case PERCEPTION:
         case ENDURANCE:
         case CHARISMA:
         case INTELLIGENCE:
         case AGILITY:
         case LUCK:
            this.bindTexture(bobble_vaultboy);
            break;
         case BOB:
            this.bindTexture(bobble_hbm);
            break;
         case PU238:
            this.bindTexture(bobble_pu238);
            break;
         case FRIZZLE:
            this.bindTexture(bobble_frizzle);
            break;
         case VT:
            this.bindTexture(bobble_vt);
            break;
         case DOC:
            this.bindTexture(bobble_doc);
            break;
         case BLUEHAT:
            this.bindTexture(bobble_blue);
            break;
         case PHEO:
            this.bindTexture(bobble_pheo);
            break;
         case CIRNO:
            this.bindTexture(bobble_cirno);
            break;
         case ADAM29:
            this.bindTexture(bobble_adam);
            break;
         case UFFR:
            this.bindTexture(bobble_uffr);
            break;
         case VAER:
            this.bindTexture(bobble_vaer);
            break;
         case NOS:
            this.bindTexture(bobble_nos);
            break;
         case DRILLGON:
            this.bindTexture(bobble_drillgon);
            break;
         case MICROWAVE:
            this.bindTexture(bobble_microwave);
            break;
         case PEEP:
            this.bindTexture(bobble_peep);
            break;
         case MELLOW:
            this.bindTexture(bobble_mellow);
            break;
         case ABEL:
            this.bindTexture(bobble_abel);
            break;
         default:
            this.bindTexture(ResourceManager.universal);
      }

      switch (type) {
         case PU238:
            this.renderPellet(type);
            break;
         case UFFR:
            this.renderFumo(type);
            break;
         case DRILLGON:
            this.renderDrillgon(type);
            break;
         default:
            this.renderGuy(type);
      }

      GL11.glPushMatrix();
      this.renderPost(type);
      GL11.glPopMatrix();
      this.renderSocket(type);
   }

   public void resetFigurineRotation() {
      rotLeftArm = new double[]{0.0, 0.0, 0.0};
      rotRightArm = new double[]{0.0, 0.0, 0.0};
      rotLeftLeg = new double[]{0.0, 0.0, 0.0};
      rotRightLeg = new double[]{0.0, 0.0, 0.0};
      rotBody = 0.0;
      rotHead = new double[]{0.0, 0.0, 0.0};
   }

   public void setupFigurineRotation(BlockBobble.BobbleType type) {
      switch (type) {
         case STRENGTH:
            rotLeftArm = new double[]{0.0, 25.0, 135.0};
            rotRightArm = new double[]{0.0, -45.0, 135.0};
            rotLeftLeg = new double[]{0.0, 0.0, -5.0};
            rotRightLeg = new double[]{0.0, 0.0, 5.0};
            rotHead = new double[]{15.0, 0.0, 0.0};
            break;
         case PERCEPTION:
            rotLeftArm = new double[]{0.0, -15.0, 135.0};
            rotRightArm = new double[]{-5.0, 0.0, 0.0};
            break;
         case ENDURANCE:
            rotBody = 45.0;
            rotLeftArm = new double[]{0.0, -25.0, 30.0};
            rotRightArm = new double[]{0.0, 45.0, 30.0};
            rotHead = new double[]{0.0, -45.0, 0.0};
            break;
         case CHARISMA:
            rotBody = 45.0;
            rotRightArm = new double[]{0.0, -45.0, 90.0};
            rotLeftLeg = new double[]{0.0, 0.0, -5.0};
            rotRightLeg = new double[]{0.0, 0.0, 5.0};
            rotHead = new double[]{-5.0, -45.0, 0.0};
            break;
         case INTELLIGENCE:
            rotHead = new double[]{0.0, 30.0, 0.0};
            rotLeftArm = new double[]{5.0, 0.0, 0.0};
            rotRightArm = new double[]{15.0, 0.0, 170.0};
            break;
         case AGILITY:
            rotLeftArm = new double[]{0.0, 0.0, 60.0};
            rotRightArm = new double[]{0.0, 0.0, -45.0};
            rotLeftLeg = new double[]{0.0, 0.0, -15.0};
            rotRightLeg = new double[]{0.0, 0.0, 45.0};
            break;
         case LUCK:
            rotLeftArm = new double[]{135.0, 45.0, 0.0};
            rotRightArm = new double[]{-135.0, -45.0, 0.0};
            rotRightLeg = new double[]{-5.0, 0.0, 0.0};
         case BOB:
         case PU238:
         case DOC:
         case CIRNO:
         case UFFR:
         case NOS:
         case DRILLGON:
         case MICROWAVE:
         default:
            break;
         case FRIZZLE:
            rotLeftArm = new double[]{0.0, 15.0, 45.0};
            rotRightArm = new double[]{0.0, 0.0, 80.0};
            rotLeftLeg = new double[]{0.0, 0.0, 2.0};
            rotRightLeg = new double[]{0.0, 0.0, -2.0};
            break;
         case VT:
            rotLeftArm = new double[]{0.0, -45.0, 60.0};
            rotRightArm = new double[]{0.0, 0.0, 45.0};
            rotLeftLeg = new double[]{2.0, 0.0, 0.0};
            rotRightLeg = new double[]{-2.0, 0.0, 0.0};
            break;
         case BLUEHAT:
            rotLeftArm = new double[]{0.0, 90.0, 60.0};
            break;
         case PHEO:
            rotLeftArm = new double[]{0.0, 0.0, 80.0};
            rotRightArm = new double[]{0.0, 0.0, 45.0};
            break;
         case ADAM29:
            rotRightArm = new double[]{0.0, 0.0, 60.0};
            break;
         case VAER:
            rotLeftArm = new double[]{0.0, -5.0, 45.0};
            rotRightArm = new double[]{0.0, 15.0, 45.0};
            break;
         case PEEP:
            rotLeftArm = new double[]{0.0, 0.0, 1.0};
            rotRightArm = new double[]{0.0, 0.0, 1.0};
            break;
         case MELLOW:
            rotLeftArm = new double[]{0.0, 10.0, 0.0};
            rotRightArm = new double[]{0.0, -10.0, 0.0};
            rotLeftLeg = new double[]{3.0, 5.0, 2.0};
            rotRightLeg = new double[]{-3.0, -5.0, 0.0};
            break;
         case ABEL:
            rotLeftArm = new double[]{0.0, 80.0, 90.0};
            rotRightArm = new double[]{0.0, -80.0, 90.0};
      }
   }

   public void renderGuy(BlockBobble.BobbleType type) {
      this.resetFigurineRotation();
      this.setupFigurineRotation(type);
      GL11.glPushMatrix();
      GL11.glRotated(rotBody, 0.0, 1.0, 0.0);
      if (type == BlockBobble.BobbleType.PEEP) {
         bobble.renderPart("PeepTail");
      }

      GL11.glDisable(2884);
      String suffix = type.skinLayers ? "" : "17";
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.0, -0.125);
      GL11.glRotated(rotLeftLeg[0], 1.0, 0.0, 0.0);
      GL11.glRotated(rotLeftLeg[1], 0.0, 1.0, 0.0);
      GL11.glRotated(rotLeftLeg[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.0, 0.125);
      bobble.renderPart("LL" + suffix);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.0, 0.125);
      GL11.glRotated(rotRightLeg[0], 1.0, 0.0, 0.0);
      GL11.glRotated(rotRightLeg[1], 0.0, 1.0, 0.0);
      GL11.glRotated(rotRightLeg[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.0, -0.125);
      bobble.renderPart("RL" + suffix);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.625, -0.25);
      GL11.glRotated(rotLeftArm[0], 1.0, 0.0, 0.0);
      GL11.glRotated(rotLeftArm[1], 0.0, 1.0, 0.0);
      GL11.glRotated(rotLeftArm[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.625, 0.25);
      bobble.renderPart("LA" + suffix);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.625, 0.25);
      GL11.glRotated(rotRightArm[0], 1.0, 0.0, 0.0);
      GL11.glRotated(rotRightArm[1], 0.0, 1.0, 0.0);
      GL11.glRotated(rotRightArm[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.625, -0.25);
      bobble.renderPart("RA" + suffix);
      GL11.glPopMatrix();
      bobble.renderPart("Body" + suffix);
      double speed = 0.005;
      double amplitude = 1.0;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.75, 0.0);
      GL11.glRotated(Math.sin(this.time * speed) * amplitude, 1.0, 0.0, 0.0);
      GL11.glRotated(Math.sin(this.time * speed + (Math.PI / 2)) * amplitude, 0.0, 0.0, 1.0);
      GL11.glRotated(rotHead[0], 1.0, 0.0, 0.0);
      GL11.glRotated(rotHead[1], 0.0, 1.0, 0.0);
      GL11.glRotated(rotHead[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.75, 0.0);
      bobble.renderPart("Head" + suffix);
      if (type == BlockBobble.BobbleType.VT) {
         bobble.renderPart("Horn");
      }

      if (type == BlockBobble.BobbleType.PEEP) {
         bobble.renderPart("PeepHat");
      }

      if (type == BlockBobble.BobbleType.VAER) {
         GL11.glTranslated(0.25, 1.9, 0.075);
         GL11.glRotated(-60.0, 0.0, 0.0, 1.0);
         GL11.glScaled(0.5, 0.5, 0.5);
         this.renderItem(new ItemStack(ModItems.cigarette));
      }

      if (type == BlockBobble.BobbleType.NOS) {
         GL11.glTranslated(0.0, 1.75, 0.0);
         GL11.glRotated(180.0, 1.0, 0.0, 0.0);
         double scale = 0.095;
         GL11.glScaled(scale, scale, scale);
         this.bindTexture(ResourceManager.hat);
         ResourceManager.armor_hat.renderAll();
      }

      GL11.glPopMatrix();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   public void renderPellet(BlockBobble.BobbleType type) {
      GL11.glEnable(2884);
      GL11.glPushMatrix();
      GL11.glPushAttrib(64);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      GL11.glDisable(2896);
      bobble.renderPart("Pellet");
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 0.0F, 0.1F + (float)Math.sin(this.time * 0.001) * 0.05F);
      bobble.renderPart("PelletShine");
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glEnable(2896);
      GL11.glPopAttrib();
      GL11.glPopMatrix();
   }

   public void renderFumo(BlockBobble.BobbleType type) {
      GL11.glEnable(2884);
      bobble.renderPart("Fumo");
      double speed = 0.005;
      double amplitude = 1.0;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.75, 0.0);
      GL11.glRotated(Math.sin(this.time * speed) * amplitude, 1.0, 0.0, 0.0);
      GL11.glRotated(Math.sin(this.time * speed + (Math.PI / 2)) * amplitude, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -0.75, 0.0);
      GL11.glDisable(2884);
      bobble.renderPart("FumoHead");
      GL11.glPopMatrix();
   }

   public void renderDrillgon(BlockBobble.BobbleType type) {
      bobble.renderPart("Drillgon");
   }

   public void renderPost(BlockBobble.BobbleType type) {
      switch (type) {
         case BOB:
            GL11.glShadeModel(7425);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.6875F, 0.625F);
            GL11.glRotated(-90.0, 1.0, 0.0, 0.0);
            GL11.glScaled(0.125, 0.125, 0.125);
            Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.fatman_mininuke_tex);
            GL11.glTranslatef(-6.0F, 0.0F, 0.0F);

            for (int i = -1; i <= 1; i++) {
               GL11.glTranslatef(3.0F, 0.0F, 0.0F);
               ResourceManager.fatman.renderPart("MiniNuke");
            }

            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glTranslatef(0.25F, 0.3125F, -0.5F);
            GL11.glRotated(-90.0, 1.0, 0.0, 0.0);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glScaled(0.1, 0.1, 0.1);
            Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.double_barrel_sacred_dragon_tex);
            ResourceManager.double_barrel.renderPart("Stock");
            ResourceManager.double_barrel.renderPart("BarrelShort");
            ResourceManager.double_barrel.renderPart("Buckle");
            ResourceManager.double_barrel.renderPart("Lever");
            GL11.glPopMatrix();
            GL11.glShadeModel(7424);
         case PU238:
         case VT:
         case DOC:
         case CIRNO:
         case UFFR:
         case NOS:
         case DRILLGON:
         case MICROWAVE:
         case PEEP:
         default:
            break;
         case FRIZZLE:
            GL11.glPushMatrix();
            GL11.glTranslated(0.8, 1.6, 0.4);
            GL11.glScaled(0.125, 0.125, 0.125);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glRotated(10.0, 1.0, 0.0, 0.0);
            this.bindTexture(ResourceManager.n_i_4_n_i_tex);
            GL11.glShadeModel(7425);
            ResourceManager.n_i_4_n_i.renderPart("FrameDark");
            ResourceManager.n_i_4_n_i.renderPart("Grip");
            ResourceManager.n_i_4_n_i.renderPart("FrameLight");
            ResourceManager.n_i_4_n_i.renderPart("Cylinder");
            ResourceManager.n_i_4_n_i.renderPart("Barrel");
            GL11.glShadeModel(7424);
            GL11.glPopMatrix();
            GL11.glTranslated(0.3, 1.4, -0.2);
            GL11.glRotated(-100.0, 1.0, 0.0, 0.0);
            GL11.glScaled(0.5, 0.5, 0.5);
            this.renderItem(new ItemStack(ModItems.weapon_mod_special, 1, GunFactory.EnumModSpecial.DOUBLOONS.ordinal()));
            break;
         case BLUEHAT:
            double scale = 0.0625;
            GL11.glTranslated(0.0, 0.875, -0.5);
            GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-160.0, 0.0, 0.0, 1.0);
            GL11.glScaled(scale, scale, scale);
            this.bindTexture(ResourceManager.hev_helmet);
            ResourceManager.armor_hev.renderPart("Head");
            break;
         case PHEO:
            GL11.glTranslated(0.5, 1.15, 0.45);
            GL11.glRotated(-60.0, 1.0, 0.0, 0.0);
            GL11.glScaled(2.0, 2.0, 2.0);
            this.bindTexture(ResourceManager.shimmer_axe_tex);
            ResourceManager.shimmer_axe.renderAll();
            break;
         case ADAM29:
            GL11.glTranslated(0.4, 1.15, 0.4);
            GL11.glScaled(0.5, 0.5, 0.5);
            this.renderItem(new ItemStack(ModItems.can_redbomb));
            break;
         case VAER:
            this.bindTexture(this.shot_tex);
            GL11.glTranslated(0.6, 1.5, 0.0);
            GL11.glRotated(140.0, 0.0, 0.0, 1.0);
            GL11.glRotated(-60.0, 0.0, 1.0, 0.0);
            GL11.glTranslated(-0.2, 0.0, 0.0);
            GL11.glScaled(0.5, 0.5, 0.5);
            break;
         case MELLOW:
            GL11.glPushAttrib(64);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            this.bindTexture(bobble_mellow_glow);
            this.renderGuy(type);
            GL11.glEnable(3042);
            GL11.glAlphaFunc(516, 0.0F);
            GL11.glBlendFunc(770, 1);
            this.bindTexture(lamp);
            bobble.renderPart("Fluoro");
            this.bindTexture(glow);
            bobble.renderPart("Glow");
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glDisable(3042);
            GL11.glPopAttrib();
            break;
         case ABEL:
            GL11.glPushAttrib(64);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            this.bindTexture(bobble_abel_glow);
            this.renderGuy(type);
            GL11.glPopAttrib();
      }
   }

   private void renderItem(ItemStack stack) {
      this.bindTexture(TextureMap.locationItemsTexture);
      IIcon icon = stack.getIconIndex();
      float f14 = icon.getMinU();
      float f15 = icon.getMaxU();
      float f4 = icon.getMinV();
      float f5 = icon.getMaxV();
      ItemRenderer.renderItemIn2D(Tessellator.instance, f15, f4, f14, f5, icon.getIconWidth(), icon.getIconHeight(), 0.0625F);
   }

   public void renderOrigin() {
      GL11.glDisable(2884);
      GL11.glDisable(3553);
      Tessellator tess = Tessellator.instance;
      tess.setColorOpaque_F(1.0F, 0.0F, 0.0F);
      tess.startDrawing(4);
      double d = 0.125;
      tess.addVertex(0.0, d, 0.0);
      tess.addVertex(d, 0.0, 0.0);
      tess.addVertex(0.0, 0.0, d);
      tess.addVertex(0.0, d, 0.0);
      tess.addVertex(-d, 0.0, 0.0);
      tess.addVertex(0.0, 0.0, d);
      tess.addVertex(0.0, d, 0.0);
      tess.addVertex(d, 0.0, 0.0);
      tess.addVertex(0.0, 0.0, -d);
      tess.addVertex(0.0, d, 0.0);
      tess.addVertex(-d, 0.0, 0.0);
      tess.addVertex(0.0, 0.0, -d);
      tess.addVertex(0.0, -d, 0.0);
      tess.addVertex(d, 0.0, 0.0);
      tess.addVertex(0.0, 0.0, d);
      tess.addVertex(0.0, -d, 0.0);
      tess.addVertex(d, 0.0, 0.0);
      tess.addVertex(0.0, 0.0, -d);
      tess.addVertex(0.0, -d, 0.0);
      tess.addVertex(-d, 0.0, 0.0);
      tess.addVertex(0.0, 0.0, d);
      tess.addVertex(0.0, -d, 0.0);
      tess.addVertex(-d, 0.0, 0.0);
      tess.addVertex(0.0, 0.0, -d);
      tess.draw();
      GL11.glEnable(3553);
   }

   public void renderSocket(BlockBobble.BobbleType type) {
      GL11.glDisable(2896);
      FontRenderer font = Minecraft.getMinecraft().fontRenderer;
      float f3 = 0.01F;
      GL11.glTranslated(0.63, 0.175F, 0.0);
      GL11.glScalef(f3, -f3, f3);
      GL11.glTranslated(0.0, 0.0, font.getStringWidth(type.label) * 0.5);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glDepthMask(false);
      GL11.glTranslatef(0.0F, 1.0F, 0.0F);
      font.drawString(type.label, 0, 0, type == BlockBobble.BobbleType.VT ? 16711680 : 16777215);
      GL11.glDepthMask(true);
      GL11.glEnable(2896);
   }

   protected void bindTexture(ResourceLocation loc) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(loc);
   }
}
