package com.hbm.handler.guncfg;

import com.hbm.particle.SpentCasing;

public class GunDGKFactory {
   public static final SpentCasing CASINGDGK = new SpentCasing(SpentCasing.CasingType.STRAIGHT)
      .setScale(1.5F)
      .setBounceMotion(1.0F, 0.5F)
      .setColor(15450974)
      .register("DGK")
      .setupSmoke(0.02F, 0.5, 60, 20)
      .setMaxAge(60);
}
