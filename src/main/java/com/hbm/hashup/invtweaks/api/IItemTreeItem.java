package com.hbm.hashup.invtweaks.api;

public interface IItemTreeItem extends Comparable<IItemTreeItem> {
   String getName();

   String getId();

   int getDamage();

   int getOrder();
}
