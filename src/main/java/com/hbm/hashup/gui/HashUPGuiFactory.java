package com.hbm.hashup.gui;

import java.util.Collections;
import java.util.Set;

import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

/**
 * 让原版主菜单 → Mods → 选中 HBM-HashUP → 「Config」按钮直接打开本模组的设置界面。
 *
 * <p>
 * Forge 1.7.10 的流程：{@code @Mod(guiFactory = ...)} → {@code FMLClientHandler} 实例化本类 →
 * {@code GuiModList} 在按下 Config 时调用 {@link #mainConfigGuiClass()} 并用
 * {@code (GuiScreen)} 构造器创建界面。所以要保证 {@link GuiHashUPSettings} 有公开的单参构造器。
 * </p>
 */
@SideOnly(Side.CLIENT)
public class HashUPGuiFactory implements IModGuiFactory {

    public HashUPGuiFactory() {
        // FML 在游戏启动时就会实例化一次；这条日志用来确认「Mods → Config」接线生效
        com.hbm.hashup.HashUP.LOG.info("[gui] HashUP config factory registered (Mods -> Config)");
    }
    @Override
    public void initialize(Minecraft minecraftInstance) {
        // 不需要持有 Minecraft 实例，设置界面自己从 mc 字段取
    }

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return GuiHashUPSettings.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        // 没有运行期分类；返回空集合而不是 null，避免其他调用方直接遍历时空指针
        return Collections.emptySet();
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }
}
