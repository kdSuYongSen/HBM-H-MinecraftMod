package com.hbm.handler.ability;

import com.hbm.util.i18n.I18nUtil;

public interface IBaseAbility extends Comparable<IBaseAbility> {
   String getName();

   default String getExtension(int level) {
      return "";
   }

   default String getFullName(int level) {
      return I18nUtil.format(this.getName()) + this.getExtension(level);
   }

   default boolean isAllowed() {
      return true;
   }

   default int levels() {
      return 1;
   }

   default int sortOrder() {
      return this.hashCode();
   }

   default int compareTo(IBaseAbility o) {
      return this.sortOrder() - o.sortOrder();
   }
}
