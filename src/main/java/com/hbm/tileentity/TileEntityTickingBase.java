package com.hbm.tileentity;

import com.hbm.interfaces.NotableComments;

@NotableComments
public abstract class TileEntityTickingBase extends TileEntityLoadedBase {
   public abstract void updateEntity();
}
