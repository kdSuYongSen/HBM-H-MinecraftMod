package com.hbm.tileentity;

public class TileEntityProxyDyn extends TileEntityProxyCombo {
   @Override
   public Object getCoreObject() {
      Object o = super.getCoreObject();
      if (o instanceof TileEntityProxyDyn.IProxyDelegateProvider) {
         Object delegate = ((TileEntityProxyDyn.IProxyDelegateProvider)o).getDelegateForPosition(this.xCoord, this.yCoord, this.zCoord);
         if (delegate != null) {
            return delegate;
         }
      }

      return o;
   }

   public interface IProxyDelegateProvider {
      Object getDelegateForPosition(int var1, int var2, int var3);
   }
}
