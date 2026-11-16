package com.hbm.blocks.generic;

public class LogicBlockInvis extends LogicBlock {
   public boolean isOpaqueCube() {
      return false;
   }

   public int getRenderType() {
      return -1;
   }
}
