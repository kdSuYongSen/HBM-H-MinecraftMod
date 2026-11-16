package com.hbm.tileentity;

import com.hbm.animloader.AnimatedModel;
import com.hbm.animloader.Animation;
import com.hbm.lib.Library;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.render.loader.IModelCustomNamed;
import com.hbm.render.tileentity.door.IRenderDoors;
import com.hbm.render.tileentity.door.RenderAirlockDoor;
import com.hbm.render.tileentity.door.RenderCargoDoor;
import com.hbm.render.tileentity.door.RenderContainmentDoor;
import com.hbm.render.tileentity.door.RenderFireDoor;
import com.hbm.render.tileentity.door.RenderSealDoor;
import com.hbm.render.tileentity.door.RenderSecureDoor;
import com.hbm.render.tileentity.door.RenderSlidingBlastDoor;
import com.hbm.render.tileentity.door.RenderSlidingDoor;
import com.hbm.render.tileentity.door.RenderVaultDoor;
import com.hbm.render.tileentity.door.RenderVehicleDoor;
import com.hbm.render.tileentity.door.RenderWaterDoor;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Clock;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.function.Consumer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public abstract class DoorDecl {
   public static final DoorDecl TRANSITION_SEAL = new DoorDecl() {
      @Override
      public String getOpenSoundStart() {
         return "hbm:door.TransitionSealOpen";
      }

      @Override
      public float getSoundVolume() {
         return 6.0F;
      }

      @SideOnly(Side.CLIENT)
      @Override
      public void getTranslation(String partName, float openTicks, boolean child, float[] trans) {
         if (!partName.equals("base")) {
            this.set(trans, 0.0F, 3.5F * this.getNormTime(openTicks), 0.0F);
         } else {
            super.getTranslation(partName, openTicks, child, trans);
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public void doOffsetTransform() {
         GL11.glTranslated(0.0, 0.0, 0.5);
      }

      @SideOnly(Side.CLIENT)
      @Override
      public double[][] getClippingPlanes() {
         return super.getClippingPlanes();
      }

      @Override
      public int timeToOpen() {
         return 480;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{-9, 2, 0, 20, 20, 1}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{23, 0, 0, 0, 13, 12};
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         return super.getBlockBound(x, y, z, open, forCollision);
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation getTextureForPart(int skinIndex, String partName) {
         return ResourceManager.transition_seal_tex;
      }

      @SideOnly(Side.CLIENT)
      @Override
      public Animation getAnim() {
         return ResourceManager.transition_seal_anim;
      }

      @SideOnly(Side.CLIENT)
      @Override
      public AnimatedModel getAnimatedModel() {
         return ResourceManager.transition_seal;
      }

      @SideOnly(Side.CLIENT)
      @Override
      public IModelCustomNamed getModel() {
         return null;
      }
   };
   public static final DoorDecl VAULT_DOOR = new DoorDecl() {
      public Consumer<TileEntityDoorGeneric> onUpdate = door -> {
         if (!door.getWorldObj().isRemote) {
            if (door.state == 3) {
               if (door.openTicks == 0) {
                  door.getWorldObj().playSoundEffect(door.xCoord, door.yCoord, door.zCoord, "hbm:block.vaultScrapeNew", 1.0F, 1.0F);
               }

               for (int i = 45; i <= 115; i += 10) {
                  if (door.openTicks == i) {
                     door.getWorldObj().playSoundEffect(door.xCoord, door.yCoord, door.zCoord, "hbm:block.vaultThudNew", 1.0F, 1.0F);
                  }
               }
            } else if (door.state == 2) {
               if (door.openTicks == 30) {
                  door.getWorldObj().playSoundEffect(door.xCoord, door.yCoord, door.zCoord, "hbm:block.vaultScrapeNew", 1.0F, 1.0F);
               }

               for (int ix = 45; ix <= 115; ix += 10) {
                  if (door.openTicks == ix) {
                     door.getWorldObj().playSoundEffect(door.xCoord, door.yCoord, door.zCoord, "hbm:block.vaultThudNew", 1.0F, 1.0F);
                  }
               }
            }
         }
      };

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderVaultDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         if (state == 3) {
            return new BusAnimation()
               .addBus("PULL", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 0.0, 1.0, 2000, BusAnimationKeyframe.IType.SIN_FULL))
               .addBus("SLIDE", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 2000).addPos(1.0, 0.0, 0.0, 4000));
         } else {
            return state == 2
               ? new BusAnimation()
                  .addBus(
                     "PULL",
                     new BusAnimationSequence()
                        .setPos(0.0, 0.0, 1.0)
                        .addPos(0.0, 0.0, 1.0, 4000)
                        .addPos(0.0, 0.0, 0.0, 2000, BusAnimationKeyframe.IType.SIN_FULL)
                  )
                  .addBus("SLIDE", new BusAnimationSequence().setPos(1.0, 0.0, 0.0).addPos(0.0, 0.0, 0.0, 4000))
               : null;
         }
      }

      @Override
      public int getSkinCount() {
         return 7;
      }

      @Override
      public int timeToOpen() {
         return 120;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{-1, 1, 0, 3, 3, 2}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{4, 0, 0, 0, 2, 2};
      }

      @Override
      public int[][] getExtraDimensions() {
         return new int[][]{{0, 0, 1, -1, 2, 2}};
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         return open && y != 0 ? super.getBlockBound(x, y, z, open, forCollision) : AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      }

      @Override
      public Consumer<TileEntityDoorGeneric> onDoorUpdate() {
         return this.onUpdate;
      }
   };
   public static final DoorDecl FIRE_DOOR = new DoorDecl() {
      public ResourceLocation[] skins;

      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.wghStop";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.wghStart";
      }

      @Override
      public String getSoundLoop2() {
         return "hbm:door.alarm6";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderFireDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         if (state == 3) {
            return new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 1.0, 0.0, this.timeToOpen() * 50));
         } else {
            return state == 2
               ? new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 0.0, 0.0, this.timeToOpen() * 50))
               : null;
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation[] getSEDNASkins() {
         if (this.skins == null) {
            this.skins = new ResourceLocation[]{
               ResourceManager.pheo_fire_door_tex,
               ResourceManager.pheo_fire_door_black_tex,
               ResourceManager.pheo_fire_door_orange_tex,
               ResourceManager.pheo_fire_door_yellow_tex,
               ResourceManager.pheo_fire_door_trefoil_tex
            };
         }

         return this.skins;
      }

      @Override
      public int getSkinCount() {
         return 5;
      }

      @Override
      public int timeToOpen() {
         return 160;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{-1, 0, 0, 3, 4, 1}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{2, 0, 0, 0, 2, 1};
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         if (!open) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
         } else if (z == 1) {
            return AxisAlignedBB.getBoundingBox(0.5, 0.0, 0.0, 1.0, 1.0, 1.0);
         } else if (z == -2) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 0.5, 1.0, 1.0);
         } else if (y > 1) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
         } else {
            return y == 0 ? AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, forCollision ? 0.0 : 0.1, 1.0) : super.getBlockBound(x, y, z, open, forCollision);
         }
      }
   };
   public static final DoorDecl SLIDE_DOOR = new DoorDecl() {
      public ResourceLocation[] skins;

      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.sliding_door_opened";
      }

      @Override
      public String getCloseSoundEnd() {
         return "hbm:door.sliding_door_shut";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.sliding_door_opening";
      }

      @Override
      public String getSoundLoop2() {
         return "hbm:door.sliding_door_opening";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderSlidingBlastDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         if (state == 3) {
            return new BusAnimation()
               .addBus("LOCK", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(1.0, 0.0, 0.0, 200))
               .addBus(
                  "DOOR",
                  new BusAnimationSequence()
                     .setPos(0.0, 0.0, 0.0)
                     .addPos(0.0, 0.0, 0.0, 350)
                     .addPos(0.0, 0.05, 0.0, 200)
                     .addPos(0.0, 1.0, 0.0, 650, BusAnimationKeyframe.IType.SIN_UP)
               );
         } else {
            return state == 2
               ? new BusAnimation()
                  .addBus("LOCK", new BusAnimationSequence().setPos(1.0, 0.0, 0.0).addPos(1.0, 0.0, 0.0, 1000).addPos(0.0, 0.0, 0.0, 200))
                  .addBus(
                     "DOOR",
                     new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 0.05, 0.0, 650, BusAnimationKeyframe.IType.SIN_UP).addPos(0.0, 0.0, 0.0, 200)
                  )
               : null;
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation[] getSEDNASkins() {
         if (this.skins == null) {
            this.skins = new ResourceLocation[]{ResourceManager.pheo_blast_door_tex, ResourceManager.pheo_blast_door_industrial_tex};
         }

         return this.skins;
      }

      @Override
      public int getSkinCount() {
         return 2;
      }

      @Override
      public int timeToOpen() {
         return 24;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{-2, 0, 0, 4, 5, 1}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{3, 0, 0, 0, 3, 3};
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         if (open) {
            if (y == 3) {
               return AxisAlignedBB.getBoundingBox(0.0, 0.5, 0.0, 1.0, 1.0, 1.0);
            }

            if (y == 0) {
               return AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, forCollision ? 0.0 : 0.08, 1.0);
            }
         }

         return super.getBlockBound(x, y, z, open, forCollision);
      }
   };
   public static final DoorDecl SLIDING_SEAL_DOOR = new DoorDecl() {
      public ResourceLocation[] skins;

      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.sliding_seal_stop";
      }

      @Override
      public String getOpenSoundStart() {
         return "hbm:door.sliding_seal_open";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderSealDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         if (state == 3) {
            return new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 1.0, 0.0, this.timeToOpen() * 50));
         } else {
            return state == 2
               ? new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 0.0, 0.0, this.timeToOpen() * 50))
               : null;
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation[] getSEDNASkins() {
         if (this.skins == null) {
            this.skins = new ResourceLocation[]{
               ResourceManager.pheo_seal_door_tex, ResourceManager.pheo_seal_door_clean_tex, ResourceManager.pheo_seal_door_trefoil_tex
            };
         }

         return this.skins;
      }

      @Override
      public int getSkinCount() {
         return 3;
      }

      @Override
      public int timeToOpen() {
         return 20;
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         return forCollision && open ? AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 0.0, 0.0, 0.0) : AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{0, 0, 0, 1, 2, 2}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{1, 0, 0, 0, 0, 0};
      }
   };
   public static final DoorDecl SECURE_ACCESS_DOOR = new DoorDecl() {
      public ResourceLocation[] skins;

      @Override
      public String getCloseSoundLoop() {
         return "hbm:door.garage_move";
      }

      @Override
      public String getCloseSoundEnd() {
         return "hbm:door.garage_stop";
      }

      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.garage_stop";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.garage_move";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderSecureDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         if (state == 3) {
            return new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 1.0, 0.0, this.timeToOpen() * 50));
         } else {
            return state == 2
               ? new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 0.0, 0.0, this.timeToOpen() * 50))
               : null;
         }
      }

      @Override
      public int timeToOpen() {
         return 120;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{-2, 1, 0, 4, 5, 1}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{4, 0, 0, 0, 2, 2};
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         if (!open) {
            return y > 0 ? AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.375, 1.0, 1.0, 0.625) : AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
         } else if (y == 1) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, forCollision ? 0.0 : 0.0625, 1.0);
         } else if (y == 4) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.5, 0.15, 1.0, 1.0, 0.85);
         } else {
            return y == 0 ? AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : super.getBlockBound(x, y, z, open, forCollision);
         }
      }

      @Override
      public ResourceLocation[] getSEDNASkins() {
         if (this.skins == null) {
            this.skins = new ResourceLocation[]{
               ResourceManager.pheo_secure_door_tex,
               ResourceManager.pheo_secure_door_grey_tex,
               ResourceManager.pheo_secure_door_black_tex,
               ResourceManager.pheo_secure_door_yellow_tex
            };
         }

         return this.skins;
      }

      @Override
      public int getSkinCount() {
         return 4;
      }
   };
   public static final DoorDecl ROUND_AIRLOCK_DOOR = new DoorDecl() {
      public ResourceLocation[] skins;

      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.garage_stop";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.garage_move";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderAirlockDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         if (state == 3) {
            return new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 1.0, 0.0, this.timeToOpen() * 50));
         } else {
            return state == 2
               ? new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 0.0, 0.0, this.timeToOpen() * 50))
               : null;
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation[] getSEDNASkins() {
         if (this.skins == null) {
            this.skins = new ResourceLocation[]{
               ResourceManager.pheo_airlock_door_tex, ResourceManager.pheo_airlock_door_clean_tex, ResourceManager.pheo_airlock_door_green_tex
            };
         }

         return this.skins;
      }

      @Override
      public int getSkinCount() {
         return 3;
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         if (!open) {
            return super.getBlockBound(x, y, z, open, forCollision);
         } else if (z == 1) {
            return AxisAlignedBB.getBoundingBox(0.4, 0.0, 0.0, 1.0, 1.0, 1.0);
         } else if (z == -2) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 0.6, 1.0, 1.0);
         } else if (y == 3) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.5, 0.0, 1.0, 1.0, 1.0);
         } else {
            return y == 0
               ? AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, forCollision ? 0.0 : 0.0625, 1.0)
               : super.getBlockBound(x, y, z, open, forCollision);
         }
      }

      @Override
      public int timeToOpen() {
         return 60;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{0, 0, 0, -2, 4, 2}, {0, 0, 0, 3, 4, 2}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{3, 0, 0, 0, 2, 1};
      }
   };
   public static final DoorDecl QE_SLIDING = new DoorDecl() {
      public ResourceLocation[] skins;

      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.qe_sliding_opened";
      }

      @Override
      public String getCloseSoundEnd() {
         return "hbm:door.qe_sliding_shut";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.qe_sliding_opening";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public int timeToOpen() {
         return 10;
      }

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderSlidingDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         if (state == 3) {
            return new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 1.0, 0.0, this.timeToOpen() * 50));
         } else {
            return state == 2
               ? new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 0.0, 0.0, this.timeToOpen() * 50))
               : null;
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation[] getSEDNASkins() {
         if (this.skins == null) {
            this.skins = new ResourceLocation[]{
               ResourceManager.pheo_sliding_door_tex,
               ResourceManager.pheo_sliding_door_black_tex,
               ResourceManager.pheo_sliding_door_grid_tex,
               ResourceManager.pheo_sliding_door_plate_tex,
               ResourceManager.pheo_sliding_door_white_tex
            };
         }

         return this.skins;
      }

      @Override
      public int getSkinCount() {
         return 5;
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         if (!forCollision || !open) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);
         } else {
            return z == 0 ? AxisAlignedBB.getBoundingBox(0.875, 0.0, 0.8125, 1.0, 1.0, 1.0) : AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.8125, 0.125, 1.0, 1.0);
         }
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{0, 0, 0, 2, 2, 2}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{1, 0, 0, 0, 1, 0};
      }
   };
   public static final DoorDecl QE_CONTAINMENT = new DoorDecl() {
      public ResourceLocation[] skins;

      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.wgh_stop";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.wgh_start";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderContainmentDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         if (state == 3) {
            return new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 1.0, 0.0, this.timeToOpen() * 50));
         } else {
            return state == 2
               ? new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 0.0, 0.0, this.timeToOpen() * 50))
               : null;
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation[] getSEDNASkins() {
         if (this.skins == null) {
            this.skins = new ResourceLocation[]{
               ResourceManager.pheo_containment_door_tex,
               ResourceManager.pheo_containment_door_trefoil_tex,
               ResourceManager.pheo_containment_door_trefoil_yellow_tex
            };
         }

         return this.skins;
      }

      @Override
      public int getSkinCount() {
         return 3;
      }

      @Override
      public int timeToOpen() {
         return 160;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{-1, 0, 0, 3, 3, 1}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{2, 0, 0, 0, 1, 1};
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         if (!open) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.5, 1.0, 1.0, 1.0);
         } else if (y > 1) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.25, 0.5, 1.0, 1.0, 1.0);
         } else {
            return y == 0
               ? AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.5, 1.0, forCollision ? 0.0 : 0.125, 1.0)
               : super.getBlockBound(x, y, z, open, forCollision);
         }
      }
   };
   public static final DoorDecl WATER_DOOR = new DoorDecl() {
      public ResourceLocation[] skins;

      @Override
      public boolean neverDemandRedstone() {
         return true;
      }

      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.wgh_big_stop";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.wgh_big_start";
      }

      @Override
      public String getOpenSoundStart() {
         return "hbm:door.lever";
      }

      @Override
      public String getCloseSoundStart() {
         return null;
      }

      @Override
      public String getCloseSoundEnd() {
         return "hbm:door.lever";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderWaterDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         if (state == 3) {
            return new BusAnimation()
               .addBus(
                  "DOOR",
                  new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 0.0, 0.0, 1500).addPos(0.0, 1.0, 0.0, 1500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("BOLT", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 0.0, 1.0, 1500, BusAnimationKeyframe.IType.SIN_FULL));
         } else {
            return state == 2
               ? new BusAnimation()
                  .addBus("DOOR", new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 0.0, 0.0, 1500, BusAnimationKeyframe.IType.SIN_FULL))
                  .addBus(
                     "BOLT",
                     new BusAnimationSequence()
                        .setPos(0.0, 0.0, 1.0)
                        .addPos(0.0, 0.0, 1.0, 1200)
                        .addPos(0.0, 0.0, 0.0, 1500, BusAnimationKeyframe.IType.SIN_FULL)
                  )
               : null;
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation[] getSEDNASkins() {
         if (this.skins == null) {
            this.skins = new ResourceLocation[]{ResourceManager.pheo_water_door_tex, ResourceManager.pheo_water_door_clean_tex};
         }

         return this.skins;
      }

      @Override
      public int getSkinCount() {
         return 2;
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         if (!open) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
         } else if (y > 1) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.85, 0.75, 1.0, 1.0, 1.0);
         } else {
            return y == 0
               ? AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.75, 1.0, forCollision ? 0.0 : 0.15, 1.0)
               : super.getBlockBound(x, y, z, open, forCollision);
         }
      }

      @Override
      public int timeToOpen() {
         return 60;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{1, 0, 0, -3, 3, 2}};
      }

      @Override
      public float getDoorRangeOpenTime(int ticks, int idx) {
         return this.getNormTime(ticks, 35.0F, 40.0F);
      }

      @Override
      public int[] getDimensions() {
         return new int[]{2, 0, 0, 0, 1, 1};
      }
   };
   public static final DoorDecl SILO_HATCH = new DoorDecl() {
      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.wgh_big_stop";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.wgh_big_start";
      }

      @Override
      public String getOpenSoundStart() {
         return null;
      }

      @Override
      public String getCloseSoundStart() {
         return null;
      }

      @Override
      public String getCloseSoundEnd() {
         return "hbm:door.wgh_big_stop";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public boolean remoteControllable() {
         return true;
      }

      @SideOnly(Side.CLIENT)
      @Override
      public void getTranslation(String partName, float openTicks, boolean child, float[] trans) {
         if ("Hatch".equals(partName)) {
            this.set(trans, 0.0F, 0.25F * Library.smoothstep(this.getNormTime(openTicks, 0.0F, 10.0F), 0.0F, 1.0F), 0.0F);
         } else {
            this.set(trans, 0.0F, 0.0F, 0.0F);
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public void getOrigin(String partName, float[] orig) {
         if ("Hatch".equals(partName)) {
            this.set(orig, 0.0F, 0.875F, -1.875F);
         } else {
            this.set(orig, 0.0F, 0.0F, 0.0F);
            super.getOrigin(partName, orig);
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public void getRotation(String partName, float openTicks, float[] rot) {
         if ("Hatch".equals(partName)) {
            this.set(rot, Library.smoothstep(this.getNormTime(openTicks, 20.0F, 100.0F), 0.0F, 1.0F) * -240.0F, 0.0F, 0.0F);
         } else {
            super.getRotation(partName, openTicks, rot);
         }
      }

      @Override
      public int timeToOpen() {
         return 60;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{1, 0, 1, -3, 3, 0}, {0, 0, 1, -3, 3, 0}, {-1, 0, 1, -3, 3, 0}};
      }

      @Override
      public float getDoorRangeOpenTime(int ticks, int idx) {
         return this.getNormTime(ticks, 20.0F, 20.0F);
      }

      @Override
      public int getBlockOffset() {
         return 2;
      }

      @Override
      public int[] getDimensions() {
         return new int[]{0, 0, 2, 2, 2, 2};
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation getTextureForPart(String partName) {
         return ResourceManager.silo_hatch_tex;
      }

      @Override
      public ResourceLocation getTextureForPart(int skinIndex, String partName) {
         return ResourceManager.silo_hatch_tex;
      }

      @SideOnly(Side.CLIENT)
      @Override
      public IModelCustomNamed getModel() {
         return ResourceManager.silo_hatch;
      }
   };
   public static final DoorDecl SILO_HATCH_LARGE = new DoorDecl() {
      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.wgh_big_stop";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.wgh_big_start";
      }

      @Override
      public String getOpenSoundStart() {
         return null;
      }

      @Override
      public String getCloseSoundStart() {
         return null;
      }

      @Override
      public String getCloseSoundEnd() {
         return "hbm:door.wgh_big_stop";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public boolean remoteControllable() {
         return true;
      }

      @SideOnly(Side.CLIENT)
      @Override
      public void getTranslation(String partName, float openTicks, boolean child, float[] trans) {
         if ("Hatch".equals(partName)) {
            this.set(trans, 0.0F, 0.25F * Library.smoothstep(this.getNormTime(openTicks, 0.0F, 10.0F), 0.0F, 1.0F), 0.0F);
         } else {
            this.set(trans, 0.0F, 0.0F, 0.0F);
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public void getOrigin(String partName, float[] orig) {
         if ("Hatch".equals(partName)) {
            this.set(orig, 0.0F, 0.875F, -2.875F);
         } else {
            this.set(orig, 0.0F, 0.0F, 0.0F);
            super.getOrigin(partName, orig);
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public void getRotation(String partName, float openTicks, float[] rot) {
         if ("Hatch".equals(partName)) {
            this.set(rot, Library.smoothstep(this.getNormTime(openTicks, 20.0F, 100.0F), 0.0F, 1.0F) * -240.0F, 0.0F, 0.0F);
         } else {
            super.getRotation(partName, openTicks, rot);
         }
      }

      @Override
      public int timeToOpen() {
         return 60;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{2, 0, 1, -3, 3, 0}, {1, 0, 2, -5, 3, 0}, {0, 0, 2, -5, 3, 0}, {-1, 0, 2, -5, 3, 0}, {-2, 0, 1, -3, 3, 0}};
      }

      @Override
      public float getDoorRangeOpenTime(int ticks, int idx) {
         return this.getNormTime(ticks, 20.0F, 20.0F);
      }

      @Override
      public int getBlockOffset() {
         return 3;
      }

      @Override
      public int[] getDimensions() {
         return new int[]{0, 0, 3, 3, 3, 3};
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation getTextureForPart(String partName) {
         return ResourceManager.silo_hatch_large_tex;
      }

      @Override
      public ResourceLocation getTextureForPart(int skinIndex, String partName) {
         return ResourceManager.silo_hatch_large_tex;
      }

      @SideOnly(Side.CLIENT)
      @Override
      public IModelCustomNamed getModel() {
         return ResourceManager.silo_hatch_large;
      }
   };
   public static final DoorDecl LARGE_VEHICLE_DOOR = new DoorDecl() {
      public ResourceLocation[] skins;

      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.garage_stop";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.garage_move";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderVehicleDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         if (state == 3) {
            return new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 1.0, 0.0, this.timeToOpen() * 50));
         } else {
            return state == 2
               ? new BusAnimation().addBus("DOOR", new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 0.0, 0.0, this.timeToOpen() * 50))
               : null;
         }
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         if (!open) {
            return super.getBlockBound(x, y, z, open, forCollision);
         } else if (z == 3) {
            return AxisAlignedBB.getBoundingBox(0.4, 0.0, 0.0, 1.0, 1.0, 1.0);
         } else if (z == -3) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 0.6, 1.0, 1.0);
         } else {
            return y == 0
               ? AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, forCollision ? 0.0 : 0.0625, 1.0)
               : super.getBlockBound(x, y, z, open, forCollision);
         }
      }

      @SideOnly(Side.CLIENT)
      @Override
      public ResourceLocation[] getSEDNASkins() {
         if (this.skins == null) {
            this.skins = new ResourceLocation[]{
               ResourceManager.pheo_vehicle_door_tex,
               ResourceManager.pheo_vehicle_door_black_tex,
               ResourceManager.pheo_vehicle_door_blue_tex,
               ResourceManager.pheo_vehicle_door_red_tex
            };
         }

         return this.skins;
      }

      @Override
      public int getSkinCount() {
         return 4;
      }

      @Override
      public int timeToOpen() {
         return 60;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{0, 0, 0, -4, 6, 2}, {0, 0, 0, 4, 6, 2}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{5, 0, 0, 0, 3, 3};
      }
   };
   public static final DoorDecl CARGO_DOOR = new DoorDecl() {
      public ResourceLocation[] skins;

      @Override
      public String getCloseSoundLoop() {
         return "hbm:door.garage_move";
      }

      @Override
      public String getCloseSoundEnd() {
         return "hbm:door.garage_stop";
      }

      @Override
      public String getOpenSoundEnd() {
         return "hbm:door.garage_stop";
      }

      @Override
      public String getOpenSoundLoop() {
         return "hbm:door.garage_move";
      }

      @Override
      public float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public IRenderDoors getSEDNARenderer() {
         return RenderCargoDoor.INSTANCE;
      }

      @Override
      public BusAnimation getBusAnimation(byte state, byte skinIndex) {
         int half = this.timeToOpen() * 25;
         if (state == 3) {
            return new BusAnimation()
               .addBus("BOT", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 1.0, 0.0, half * 2))
               .addBus("TOP", new BusAnimationSequence().setPos(0.0, 0.0, 0.0).addPos(0.0, 0.0, 0.0, half).addPos(0.0, 1.0, 0.0, half));
         } else {
            return state == 2
               ? new BusAnimation()
                  .addBus("BOT", new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 0.0, 0.0, half * 2))
                  .addBus("TOP", new BusAnimationSequence().setPos(0.0, 1.0, 0.0).addPos(0.0, 1.0, 0.0, half).addPos(0.0, 0.0, 0.0, half))
               : null;
         }
      }

      @Override
      public int timeToOpen() {
         return 60;
      }

      @Override
      public int[][] getDoorOpenRanges() {
         return new int[][]{{-1, -1, 0, 3, 3, 1}};
      }

      @Override
      public int[] getDimensions() {
         return new int[]{2, 0, 0, 0, 1, 1};
      }

      @Override
      public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
         if (!open) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.375, 1.0, 1.0, 0.625);
         } else if (y > 1) {
            return AxisAlignedBB.getBoundingBox(0.0, 0.25, 0.375, 1.0, 1.0, 0.625);
         } else {
            return y == 0
               ? AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.375, 1.0, forCollision ? 0.0 : 0.125, 0.625)
               : super.getBlockBound(x, y, z, open, forCollision);
         }
      }

      @Override
      public ResourceLocation[] getSEDNASkins() {
         if (this.skins == null) {
            this.skins = new ResourceLocation[]{ResourceManager.pheo_cargo_door_tex};
         }

         return this.skins;
      }

      @Override
      public int getSkinCount() {
         return 1;
      }
   };
   private static final String[] nothing = new String[0];

   public abstract int[][] getDoorOpenRanges();

   public abstract int[] getDimensions();

   public int[][] getExtraDimensions() {
      return (int[][])null;
   }

   public int getBlockOffset() {
      return 0;
   }

   public boolean remoteControllable() {
      return false;
   }

   public float getDoorRangeOpenTime(int ticks, int idx) {
      return this.getNormTime(ticks);
   }

   public int timeToOpen() {
      return 20;
   }

   public float getNormTime(float time) {
      return this.getNormTime(time, 0.0F, this.timeToOpen());
   }

   public float getNormTime(float time, float min, float max) {
      return BobMathUtil.remap01_clamp(time, min, max);
   }

   @SideOnly(Side.CLIENT)
   public ResourceLocation getTextureForPart(String partName) {
      return this.getTextureForPart(0, partName);
   }

   @SideOnly(Side.CLIENT)
   public ResourceLocation getTextureForPart(int skinIndex, String partName) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public IModelCustomNamed getModel() {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public AnimatedModel getAnimatedModel() {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public Animation getAnim() {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public void getTranslation(String partName, float openTicks, boolean child, float[] trans) {
      this.set(trans, 0.0F, 0.0F, 0.0F);
   }

   @SideOnly(Side.CLIENT)
   public void getRotation(String partName, float openTicks, float[] rot) {
      this.set(rot, 0.0F, 0.0F, 0.0F);
   }

   @SideOnly(Side.CLIENT)
   public void getOrigin(String partName, float[] orig) {
      this.set(orig, 0.0F, 0.0F, 0.0F);
   }

   @SideOnly(Side.CLIENT)
   public boolean doesRender(String partName, boolean child) {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public String[] getChildren(String partName) {
      return nothing;
   }

   @SideOnly(Side.CLIENT)
   public double[][] getClippingPlanes() {
      return new double[0][];
   }

   @SideOnly(Side.CLIENT)
   public void doOffsetTransform() {
   }

   public AxisAlignedBB getBlockBound(int x, int y, int z, boolean open, boolean forCollision) {
      return open ? AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 0.0, 0.0, 0.0) : AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
   }

   public boolean neverDemandRedstone() {
      return false;
   }

   public boolean isLadder(boolean open) {
      return false;
   }

   public String getOpenSoundLoop() {
      return null;
   }

   public String getSoundLoop2() {
      return null;
   }

   public String getCloseSoundLoop() {
      return this.getOpenSoundLoop();
   }

   public String getOpenSoundStart() {
      return null;
   }

   public String getCloseSoundStart() {
      return this.getOpenSoundStart();
   }

   public String getOpenSoundEnd() {
      return null;
   }

   public String getCloseSoundEnd() {
      return this.getOpenSoundEnd();
   }

   public float getSoundVolume() {
      return 1.0F;
   }

   public float[] set(float[] f, float x, float y, float z) {
      f[0] = x;
      f[1] = y;
      f[2] = z;
      return f;
   }

   public ResourceLocation[] getSEDNASkins() {
      return null;
   }

   public boolean hasSkins() {
      return this.getSkinCount() > 0;
   }

   public int getSkinCount() {
      return 0;
   }

   public ResourceLocation getCyclingSkins() {
      ResourceLocation[] skins = this.getSEDNASkins();
      int index = (int)(Clock.get_ms() % (skins.length * 1000) / 1000L);
      return skins[index];
   }

   public ResourceLocation getSkinFromIndex(int index) {
      ResourceLocation[] skins = this.getSEDNASkins();
      return skins[Math.abs(index) % skins.length];
   }

   public IRenderDoors getSEDNARenderer() {
      return null;
   }

   public BusAnimation getBusAnimation(byte state, byte skinIndex) {
      return null;
   }

   public HbmAnimations.Animation getSEDNAAnim(byte state, byte skinIndex) {
      BusAnimation anim = this.getBusAnimation(state, skinIndex);
      return anim != null ? new HbmAnimations.Animation("DOOR_ANIM", System.currentTimeMillis(), anim) : null;
   }

   public Consumer<TileEntityDoorGeneric> onDoorUpdate() {
      return null;
   }
}
