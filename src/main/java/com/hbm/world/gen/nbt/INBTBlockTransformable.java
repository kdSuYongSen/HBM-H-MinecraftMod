package com.hbm.world.gen.nbt;

import net.minecraft.block.Block;

public interface INBTBlockTransformable {
   int transformMeta(int var1, int var2);

   default Block transformBlock(Block block) {
      return block;
   }

   static int transformMetaDeco(int meta, int coordBaseMode) {
      if (coordBaseMode == 0) {
         return meta;
      } else {
         switch (coordBaseMode) {
            case 1:
               switch (meta) {
                  case 2:
                     return 5;
                  case 3:
                     return 4;
                  case 4:
                     return 2;
                  case 5:
                     return 3;
               }
            case 2:
               switch (meta) {
                  case 2:
                     return 3;
                  case 3:
                     return 2;
                  case 4:
                     return 5;
                  case 5:
                     return 4;
               }
            case 3:
               switch (meta) {
                  case 2:
                     return 4;
                  case 3:
                     return 5;
                  case 4:
                     return 3;
                  case 5:
                     return 2;
               }
            default:
               return meta;
         }
      }
   }

   static int transformMetaDecoModel(int meta, int coordBaseMode) {
      if (coordBaseMode == 0) {
         return meta;
      } else {
         int rot = (meta + coordBaseMode) % 4;
         int type = meta / 4 * 4;
         return rot | type;
      }
   }

   static int transformMetaStairs(int meta, int coordBaseMode) {
      if (coordBaseMode == 0) {
         return meta;
      } else {
         switch (coordBaseMode) {
            case 1:
               if ((meta & 3) < 2) {
                  meta ^= 2;
               } else {
                  meta ^= 3;
               }
               break;
            case 2:
               meta ^= 1;
               break;
            case 3:
               if ((meta & 3) < 2) {
                  meta ^= 3;
               } else {
                  meta ^= 2;
               }
         }

         return meta;
      }
   }

   static int transformMetaTrapdoor(int meta, int coordBaseMode) {
      if (coordBaseMode == 0) {
         return meta;
      } else {
         switch (coordBaseMode) {
            case 1:
               if ((meta & 3) < 2) {
                  meta ^= 3;
               } else {
                  meta ^= 2;
               }
               break;
            case 2:
               meta ^= 1;
               break;
            case 3:
               if ((meta & 3) < 2) {
                  meta ^= 2;
               } else {
                  meta ^= 3;
               }
         }

         return meta;
      }
   }

   static int transformMetaPillar(int meta, int coordBaseMode) {
      if (coordBaseMode != 0 && coordBaseMode != 2) {
         int type = meta & 3;
         int rot = meta & 12;
         if (rot == 4) {
            return type | 8;
         } else {
            return rot == 8 ? type | 4 : meta;
         }
      } else {
         return meta;
      }
   }

   static int transformMetaDirectional(int meta, int coordBaseMode) {
      if (coordBaseMode == 0) {
         return meta;
      } else {
         int rot = meta & 3;
         int other = meta & 12;
         switch (coordBaseMode) {
            case 1:
               rot = (rot + 1) % 4;
               break;
            case 2:
               rot ^= 2;
               break;
            case 3:
               rot = (rot + 3) % 4;
         }

         return other | rot;
      }
   }

   static int transformMetaTorch(int meta, int coordBaseMode) {
      if (coordBaseMode == 0) {
         return meta;
      } else {
         switch (coordBaseMode) {
            case 1:
               switch (meta) {
                  case 1:
                     return 3;
                  case 2:
                     return 4;
                  case 3:
                     return 2;
                  case 4:
                     return 1;
               }
            case 2:
               switch (meta) {
                  case 1:
                     return 2;
                  case 2:
                     return 1;
                  case 3:
                     return 4;
                  case 4:
                     return 3;
               }
            case 3:
               switch (meta) {
                  case 1:
                     return 4;
                  case 2:
                     return 3;
                  case 3:
                     return 1;
                  case 4:
                     return 2;
               }
            default:
               return meta;
         }
      }
   }

   static int transformMetaDoor(int meta, int coordBaseMode) {
      if (coordBaseMode == 0) {
         return meta;
      } else {
         return meta != 8 && meta != 9 ? transformMetaDirectional(meta, coordBaseMode) : meta;
      }
   }

   static int transformMetaLever(int meta, int coordBaseMode) {
      if (coordBaseMode == 0) {
         return meta;
      } else {
         if (meta <= 0 || meta >= 7) {
            switch (coordBaseMode) {
               case 1:
               case 3:
                  meta ^= 7;
            }
         } else if (meta >= 5) {
            switch (coordBaseMode) {
               case 1:
               case 3:
                  meta = (meta + 1) % 2 + 5;
            }
         } else {
            meta = transformMetaTorch(meta, coordBaseMode);
         }

         return meta;
      }
   }

   static int transformMetaVine(int meta, int coordBaseMode) {
      int result = 0;

      for (int i = 0; i < 4; i++) {
         int bit = 1 << i;
         if ((meta & bit) != 0) {
            result |= rotateVineBit(bit, coordBaseMode);
         }
      }

      return result;
   }

   static int rotateVineBit(int bit, int coordBaseMode) {
      int index = -1;
      byte var4;
      switch (bit) {
         case 1:
            var4 = 0;
            break;
         case 2:
            var4 = 1;
            break;
         case 3:
         case 5:
         case 6:
         case 7:
         default:
            return 0;
         case 4:
            var4 = 2;
            break;
         case 8:
            var4 = 3;
      }

      int rotated = var4;
      switch (coordBaseMode) {
         case 1:
            rotated = (var4 + 1) % 4;
            break;
         case 2:
            rotated = (var4 + 2) % 4;
            break;
         case 3:
            rotated = (var4 + 3) % 4;
      }

      switch (rotated) {
         case 0:
            return 1;
         case 1:
            return 2;
         case 2:
            return 4;
         case 3:
            return 8;
         default:
            return 0;
      }
   }
}
