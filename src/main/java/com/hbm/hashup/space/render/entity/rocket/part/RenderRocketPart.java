// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/rocket/part/RenderRocketPart.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.rocket.part;

import com.hbm.hashup.space.entity.missile.EntityRideableRocket;
import net.minecraft.client.renderer.texture.TextureManager;

public abstract class RenderRocketPart {
   public abstract void render(TextureManager var1, EntityRideableRocket var2, float var3);
}
