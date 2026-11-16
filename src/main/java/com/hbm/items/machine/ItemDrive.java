package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;

public class ItemDrive extends ItemEnumMulti {
   public ItemDrive() {
      super(ItemDrive.EnumDriveType.class, true, true);
   }

   public static enum EnumDriveType {
      FLASH_EMPTY,
      DISK_EMPTY,
      FLASH_BROKEN,
      DISK_BROKEN,
      FLASH_FLIGHTSIM,
      FLASH_PARTICLESIM,
      DISK_FLIGHTDATA,
      DISK_FLIGHTDATA_PROCESSED,
      DISK_ORBITDATA,
      DISK_ORBITDATA_PROCESSED,
      KLAUS;
   }
}
