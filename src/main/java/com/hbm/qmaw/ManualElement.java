package com.hbm.qmaw;

public abstract class ManualElement {
   public abstract int getWidth();

   public abstract int getHeight();

   public abstract void render(boolean var1, int var2, int var3, int var4, int var5, GuiQMAW var6);

   public abstract void onClick(GuiQMAW var1);
}
