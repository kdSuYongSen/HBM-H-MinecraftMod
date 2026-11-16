package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;

public class ItemArcElectrodeBurnt extends ItemEnumMulti {
   public ItemArcElectrodeBurnt() {
      super(ItemArcElectrode.EnumElectrodeType.class, true, true);
      this.setFull3D();
   }
}
