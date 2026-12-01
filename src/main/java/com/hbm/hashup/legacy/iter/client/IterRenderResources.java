package com.hbm.hashup.legacy.iter.client;

import com.hbm.render.loader.HFRWavefrontObject;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;

/**
 * ITER 用到的模型/贴图资源。
 *
 * <p>
 * 只加载 {@code iter.obj} 这一份（模型里含整个 ITER + 微波加热段），不碰 Space 的
 * 171 条资源表——那个类一旦初始化会把全部模型读进显存，在主世界右键机器时触发会很卡。
 * </p>
 *
 * <p>
 * X5863 的 {@code ResourceManager} 已经把 {@code iter_*} 那批常量随 ITER 一起删掉了，
 * 所以贴图用本工程 {@code textures/models/iter/*.png}（从上游复制）。
 * </p>
 */
public final class IterRenderResources {

    /** ITER 全家桶模型：Windows / Motors / Rails / Toroidal / Torus / Solenoid / Plasma / Microwave。 */
    public static final IModelCustom ITER_MODEL = new HFRWavefrontObject(
        new ResourceLocation("hbmhashup", "models/reactors/iter.obj")).asVBO();

    private static ResourceLocation tex(String name) {
        return new ResourceLocation("hbmhashup", "textures/models/iter/" + name + ".png");
    }

    public static final ResourceLocation GLASS = tex("glass");
    public static final ResourceLocation MOTOR = tex("motor");
    public static final ResourceLocation RAILS = tex("rails");
    public static final ResourceLocation TOROIDAL = tex("toroidal");
    public static final ResourceLocation TORUS = tex("torus");
    public static final ResourceLocation TORUS_TUNGSTEN = tex("torus_tungsten");
    public static final ResourceLocation TORUS_DESH = tex("torus_desh");
    public static final ResourceLocation TORUS_CHLOROPHYTE = tex("torus_chlorophyte");
    public static final ResourceLocation TORUS_VAPORWAVE = tex("torus_vaporwave");
    public static final ResourceLocation SOLENOID = tex("solenoid");
    public static final ResourceLocation PLASMA = tex("plasma");

    /** 等离子加热器的微波段。 */
    public static final ResourceLocation MICROWAVE_TEXTURE = tex("microwave");

    private IterRenderResources() {}
}
