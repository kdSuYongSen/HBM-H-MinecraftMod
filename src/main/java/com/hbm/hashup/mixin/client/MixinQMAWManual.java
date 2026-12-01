package com.hbm.hashup.mixin.client;

import com.google.gson.JsonObject;
import com.hbm.hashup.manual.ManualZhTable;
import com.hbm.qmaw.QMAWLoader;
import com.hbm.qmaw.QuickManualAndWiki;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/**
 * 给 HBM 的 F1 手册注入多语言正文。
 *
 * <p>{@code QMAWLoader.registerJson(String, JsonObject)} 解析 jar 内的 manual JSON 后，
 * 用 {@code json["name"]} 作为 key 存入 {@code QMAWLoader.qmaw}。这里在方法末尾
 * 查 {@link ManualZhTable}，把该条目已收录的<b>所有语言</b>的标题与正文写进刚注册的条目。</p>
 *
 * <p>{@code GuiQMAW} 渲染时按当前游戏语言取 {@code contents}，所以一次注入全部语言即可
 * 跟随游戏设置切换，无需监听语言变更事件。</p>
 *
 * <p><b>不覆盖 HBM 原生已有语言</b>：只在条目缺少该语言字段时写入，
 * 保护原生 en_US / ru_RU 的完整文案，以及原生自带的 zh_CN / uk_UA 条目。</p>
 *
 * <p>目标为 HBM 自有类、自有方法，不在 Minecraft 混淆表内，故 {@code remap=false}。</p>
 */
@Mixin(value = QMAWLoader.class, remap = false)
public abstract class MixinQMAWManual {

    @Inject(method = "registerJson", at = @At("TAIL"))
    private static void hbmhashup$injectManualTranslations(String file, JsonObject json, CallbackInfo ci) {
        if (json == null || !json.has("name")) return;

        String name = json.get("name").getAsString();
        Map<String, String> titles = ManualZhTable.titles(name);
        Map<String, String> contents = ManualZhTable.contents(name);
        if (titles == null && contents == null) return;

        QuickManualAndWiki page = QMAWLoader.qmaw.get(name);
        if (page == null) return;

        if (titles != null) {
            for (Map.Entry<String, String> e : titles.entrySet()) {
                if (!page.title.containsKey(e.getKey())) page.addTitle(e.getKey(), e.getValue());
            }
        }
        if (contents != null) {
            for (Map.Entry<String, String> e : contents.entrySet()) {
                if (!page.contents.containsKey(e.getKey())) page.addLang(e.getKey(), e.getValue());
            }
        }
    }
}
