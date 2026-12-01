package com.hbm.hashup.invtweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import com.hbm.hashup.invtweaks.api.IItemTreeListener;
import com.hbm.hashup.invtweaks.api.SortingMethod;
import com.hbm.hashup.invtweaks.api.container.ContainerSection;
import com.hbm.hashup.invtweaks.containers.ContainerSupport;

/**
 * 上游 {@code CommonProxy} / {@code ClientProxy} 的合并替代。
 *
 * <p>上游把这两层拆开是因为它要区分客户端与服务端、并且实现了「服务器协作」通道
 * （{@code InventoryTweaks} 频道 + 服务端直接改容器槽位）。本移植**不移植服务器协作**：
 * 排序一律走原版 {@code windowClick}，也就是上游在没有服务端支持时的默认路径，
 * 玩家可见行为一致（上游那条路径只影响大批量整理的包量与顺序，不影响结果）。
 * 因此这里 `sortComplete` 与 `setServerAssistEnabled` 都是空实现，注释保留调用点以便对照。
 */
@SideOnly(Side.CLIENT)
public final class InvTweaksBridge {

    public static final InvTweaksBridge INSTANCE = new InvTweaksBridge();

    private InvTweaksBridge() {}

    /** 走原版窗口点击：与上游非服务器协作路径完全一致。 */
    public void slotClick(PlayerControllerMP playerController, int windowId, int slot, int data, int action,
        EntityPlayer player) {
        if (playerController != null && player != null) {
            playerController.windowClick(windowId, slot, data, action, player);
        }
    }

    /** 上游用于在「服务器协作」模式下通知服务端整理结束；本移植无此通道。 */
    public void sortComplete() {}

    /** 同上：没有服务器协作通道，开关只影响上游自己的包发送。 */
    public void setServerAssistEnabled(boolean enabled) {}

    public void addOnLoadListener(IItemTreeListener listener) {
        InvTweaksItemTreeLoader.addOnLoadListener(listener);
    }

    public boolean removeOnLoadListener(IItemTreeListener listener) {
        return InvTweaksItemTreeLoader.removeOnLoadListener(listener);
    }

    public void setSortKeyEnabled(boolean enabled) {
        InvTweaks instance = InvTweaks.getInstance();
        if (instance != null) instance.setSortKeyEnabled(enabled);
    }

    public void setTextboxMode(boolean enabled) {
        InvTweaks instance = InvTweaks.getInstance();
        if (instance != null) instance.setTextboxMode(enabled);
    }

    public int compareItems(ItemStack i, ItemStack j) {
        InvTweaks instance = InvTweaks.getInstance();
        return instance == null ? 0 : instance.compareItems(i, j);
    }

    public void sort(ContainerSection section, SortingMethod method) {
        InvTweaks instance = InvTweaks.getInstance();
        if (instance == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        Container currentContainer = mc.thePlayer != null ? mc.thePlayer.openContainer : null;
        if (mc.currentScreen instanceof GuiContainer) {
            currentContainer = ((GuiContainer) mc.currentScreen).inventorySlots;
        }
        try {
            new InvTweaksHandlerSorting(
                mc,
                InvTweaks.getConfigManager()
                    .getConfig(),
                section,
                method,
                InvTweaksObfuscation.getSpecialChestRowSize(currentContainer)).sort();
        } catch (Exception e) {
            InvTweaks.logInGameErrorStatic("invtweaks.sort.chest.error", e);
        }
    }

    /**
     * 中键「复制优先」判定（章程要求）。
     *
     * <p>原版 1.7.10 里中键只有创造模式物品栏 {@link GuiContainerCreative} 有含义（复制物品），
     * 其他 GUI 的中键本来是空操作 —— 也就是说整理功能只在这两处会和「复制」抢：
     * <ul>
     *   <li>创造模式物品栏：整个界面让位，中键保持原版复制；</li>
     *   <li>创造模式下、鼠标下的槽里有物品：让位，中键复制该物品而不是整理；</li>
     *   <li>其余情况（生存模式、空格子、没有物品）：中键整理。</li>
     * </ul>
     */
    public static boolean shouldYieldMiddleClick(GuiScreen screen) {
        if (screen == null) return false;
        Minecraft mc = Minecraft.getMinecraft();
        boolean creative = mc.thePlayer != null && mc.thePlayer.capabilities.isCreativeMode;

        boolean hoveredHasStack = false;
        if (screen instanceof GuiContainer) {
            Slot slot = InvTweaksObfuscation.getSlotAtMousePosition((GuiContainer) screen);
            hoveredHasStack = slot != null && slot.getHasStack();
        }
        return decideYield(screen, creative, hoveredHasStack);
    }

    /**
     * 纯函数版本的判定（不读鼠标/玩家状态），供自检脚本直接打真值表。
     *
     * @param screen         当前界面
     * @param creative       玩家是否创造模式
     * @param hoveredHasStack 鼠标下的槽是否有物品
     */
    public static boolean decideYield(GuiScreen screen, boolean creative, boolean hoveredHasStack) {
        if (!InvTweaksOptions.middleClickCopyPriority) return false;
        if (screen == null) return false;
        // 创造模式物品栏：原版中键＝复制，整屏让位
        if (ContainerSupport.isCreativeInventory(screen)) return true;
        // 创造模式下鼠标指着有物品的槽：让位（复制优先）
        return creative && hoveredHasStack;
    }

    /**
     * 测试用：强制把中键视为按下。
     *
     * <p>只在自检脚本里打开（{@code config/hbmhashup/middleclick-test.txt} 存在时），
     * 正常情况下恒为 false，不影响玩家输入。
     */
    public static boolean forceMiddleDownForTest = false;

    /**
     * 中键真正放行并开始整理的次数（只给自检脚本用）。
     *
     * <p>有些用例里背包本来就有序，光看布局分不清「没整理」和「整理了但结果一样」，
     * 用这个计数才能确认中键到底有没有被让位逻辑拦住。
     */
    public static int middleClickSortCount = 0;
}

