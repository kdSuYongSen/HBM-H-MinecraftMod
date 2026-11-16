package com.hbm.util.i18n;

import java.util.List;

public interface ITranslate {
   String resolveKey(String var1, Object... var2);

   String[] resolveKeyArray(String var1, Object... var2);

   List<String> autoBreakWithParagraphs(Object var1, String var2, int var3);

   List<String> autoBreak(Object var1, String var2, int var3);
}
