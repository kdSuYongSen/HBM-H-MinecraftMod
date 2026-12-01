package com.hbm.hashup.invtweaks.containers;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.ContainerBrewingStand;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ContainerDispenser;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.ContainerHopper;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.inventory.Slot;

import com.hbm.hashup.HashUP;
import com.hbm.hashup.invtweaks.api.container.ChestContainer;
import com.hbm.hashup.invtweaks.api.container.ContainerSection;
import com.hbm.hashup.invtweaks.api.container.ContainerSectionCallback;
import com.hbm.hashup.invtweaks.api.container.IgnoreContainer;
import com.hbm.hashup.invtweaks.api.container.InventoryContainer;

/**
 * 容器识别层。
 *
 * <p>上游 Inventory Tweaks 用 coremod（{@code ContainerTransformer}）在类加载期给每个
 * {@code Container} 子类生成 {@code invtweaks$validChest} 之类的常量方法，再把
 * {@code InvTweaksObfuscation} 里的静态桩替换成按容器类分发的版本。本移植不引入 coremod
 * （与项目的 Mixin 架构冲突，且会拖入 FMLPlugin / 访问转换器），改为**运行期反射 + 缓存**
 * 实现同样的语义：
 *
 * <ol>
 *   <li>容器类标注了 {@link IgnoreContainer}：完全不处理；</li>
 *   <li>容器类标注了 {@link InventoryContainer} / {@link ChestContainer}：按注解（含
 *       {@code RowSizeCallback} / {@code IsLargeCallback} / {@link ContainerSectionCallback}）
 *       反射取值；</li>
 *   <li>原版已知容器：照上游 ASM 转换器里那张表逐条对齐；</li>
 *   <li>其余容器（HBM 的各种机器 GUI 都在这里）：走通用回退 —— 末 36 格若是玩家背包，
 *       就认为背包段可整理；末 36 格之前的额外格子若全是普通 {@link Slot}，再认为它们是
 *       箱子段。上游对未知容器一律「不可整理」，这里放宽是有意的适配：
 *       本项目是 HBM 附属，HBM 的机器容器全是未知容器，不放宽就等于在这个整合里没用。</li>
 * </ol>
 */
public final class ContainerSupport {

    private ContainerSupport() {}

    /** 每个容器类只解析一次注解/回调方法，槽位范围按实例现算。 */
    private static final Map<Class<?>, Plan> PLANS = new HashMap<>();

    private static final class Plan {

        boolean ignore;
        boolean validInventory;
        boolean validChest;
        boolean showButtons;
        boolean largeChest;
        int rowSize = 9;
        /** 返回 Map&lt;ContainerSection, List&lt;Slot&gt;&gt; 的注解方法。 */
        Method sectionCallback;
        Method rowSizeCallback;
        Method largeChestCallback;
        /** 原版表里写死的槽位映射（按实例取 subList）。 */
        String vanillaMap;
    }

    public static boolean isValidChest(Container container) {
        if (container == null) return false;
        Plan plan = planFor(container);
        if (plan.ignore) return false;
        if (plan.validChest) return true;
        return plan.vanillaMap == null && genericChestRange(container) != null;
    }

    public static boolean isValidInventory(Container container) {
        if (container == null) return false;
        Plan plan = planFor(container);
        if (plan.ignore) return false;
        if (plan.validInventory) return true;
        return plan.vanillaMap == null && playerRange(container) != null;
    }

    public static boolean showButtons(Container container) {
        if (container == null) return false;
        Plan plan = planFor(container);
        if (plan.ignore) return false;
        if (plan.showButtons) return true;
        return plan.vanillaMap == null && playerRange(container) != null;
    }

    public static boolean isLargeChest(Container container) {
        if (container == null) return false;
        Plan plan = planFor(container);
        if (plan.ignore) return false;
        if (plan.largeChestCallback != null) {
            try {
                Object value = plan.largeChestCallback.invoke(container);
                if (value instanceof Boolean) return (Boolean) value;
            } catch (Exception e) {
                HashUP.LOG.warn("[invtweaks] isLargeChest callback failed for {}", container.getClass(), e);
            }
        }
        if (plan.largeChest) return true;
        int[] chest = genericChestRange(container);
        return chest != null && chest[1] - chest[0] >= 54;
    }

    public static int getRowSize(Container container) {
        if (container == null) return 9;
        Plan plan = planFor(container);
        if (plan.rowSizeCallback != null) {
            try {
                Object value = plan.rowSizeCallback.invoke(container);
                if (value instanceof Integer && (Integer) value > 0) return (Integer) value;
            } catch (Exception e) {
                HashUP.LOG.warn("[invtweaks] rowSize callback failed for {}", container.getClass(), e);
            }
        }
        return plan.rowSize;
    }

    /** 与上游 {@code getContainerSlotMap} 等价；未知的补充段在这里补齐。 */
    public static Map<ContainerSection, List<Slot>> getSlotMap(Container container) {
        if (container == null) return null;
        Plan plan = planFor(container);
        if (plan.ignore) return null;

        if (plan.sectionCallback != null) {
            try {
                Object value = plan.sectionCallback.invoke(container);
                if (value instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<ContainerSection, List<Slot>> map = (Map<ContainerSection, List<Slot>>) value;
                    return map;
                }
            } catch (Exception e) {
                HashUP.LOG.warn("[invtweaks] section callback failed for {}", container.getClass(), e);
            }
            return null;
        }

        if (plan.vanillaMap != null) return vanillaMap(container, plan.vanillaMap);

        Map<ContainerSection, List<Slot>> map = new HashMap<>();
        int[] chest = genericChestRange(container);
        if (chest != null) map.put(ContainerSection.CHEST, container.inventorySlots.subList(chest[0], chest[1]));
        int[] player = playerRange(container);
        if (player != null) {
            map.put(ContainerSection.INVENTORY, container.inventorySlots.subList(player[0], player[1]));
            map.put(ContainerSection.INVENTORY_NOT_HOTBAR, container.inventorySlots.subList(player[0], player[1] - 9));
            map.put(ContainerSection.INVENTORY_HOTBAR, container.inventorySlots.subList(player[1] - 9, player[1]));
        }
        return map.isEmpty() ? null : map;
    }

    public static boolean isIgnored(Container container) {
        return container == null || planFor(container).ignore;
    }

    /** 创造模式物品栏：原版中键＝复制物品，必须让位（见章程的中键优先级）。 */
    public static boolean isCreativeInventory(Object screen) {
        return screen != null && screen.getClass() == GuiContainerCreative.class;
    }

    // ---------------------------------------------------------------- internals

    private static Map<ContainerSection, List<Slot>> vanillaMap(Container container, String kind) {
        List<Slot> slots = container.inventorySlots;
        Map<ContainerSection, List<Slot>> map = new HashMap<>();
        switch (kind) {
            case "player":
                map.put(ContainerSection.CRAFTING_OUT, slots.subList(0, 1));
                map.put(ContainerSection.CRAFTING_IN, slots.subList(1, 5));
                map.put(ContainerSection.ARMOR, slots.subList(5, 9));
                break;
            case "chest":
                map.put(ContainerSection.CHEST, slots.subList(0, slots.size() - 36));
                break;
            case "furnace":
                map.put(ContainerSection.FURNACE_IN, slots.subList(0, 1));
                map.put(ContainerSection.FURNACE_FUEL, slots.subList(1, 2));
                map.put(ContainerSection.FURNACE_OUT, slots.subList(2, 3));
                break;
            case "workbench":
                map.put(ContainerSection.CRAFTING_OUT, slots.subList(0, 1));
                map.put(ContainerSection.CRAFTING_IN, slots.subList(1, 10));
                break;
            case "enchantment":
                map.put(ContainerSection.ENCHANTMENT, slots.subList(0, 1));
                break;
            case "brewing":
                map.put(ContainerSection.BREWING_BOTTLES, slots.subList(0, 3));
                map.put(ContainerSection.BREWING_INGREDIENT, slots.subList(3, 4));
                break;
            default:
                break;
        }
        return map;
    }

    /** 玩家背包段 [start, end)；末 36 格必须都是玩家背包槽。 */
    private static int[] playerRange(Container container) {
        List<Slot> slots = container.inventorySlots;
        int size = slots.size();
        if (size < 36) return null;
        for (int i = size - 36; i < size; i++) {
            Slot slot = slots.get(i);
            if (slot == null || !(slot.inventory instanceof InventoryPlayer)) return null;
        }
        return new int[] { size - 36, size };
    }

    /** 箱子段 [start, end)：背包段之前的额外格子，且必须是普通 Slot。 */
    private static int[] genericChestRange(Container container) {
        int[] player = playerRange(container);
        if (player == null || player[0] <= 0) return null;
        List<Slot> slots = container.inventorySlots;
        for (int i = 0; i < player[0]; i++) {
            Slot slot = slots.get(i);
            if (slot == null || slot.getClass() != Slot.class) return null;
        }
        return new int[] { 0, player[0] };
    }

    private static Plan planFor(Container container) {
        Class<?> key = container.getClass();
        Plan plan = PLANS.get(key);
        if (plan == null) {
            plan = build(key);
            PLANS.put(key, plan);
        }
        return plan;
    }

    private static Plan build(Class<?> containerClass) {
        Plan plan = new Plan();

        if (containerClass.isAnnotationPresent(IgnoreContainer.class)) {
            plan.ignore = true;
            return plan;
        }

        // 1) 原版表（与上游 ContainerTransformer.lateInit 的 standardClasses 逐条对齐）
        if (containerClass == ContainerPlayer.class) return vanilla(plan, "player", true, false);
        if (containerClass == ContainerMerchant.class) return vanilla(plan, null, true, false);
        if (containerClass == ContainerRepair.class) return vanilla(plan, "player", true, false);
        if (containerClass == ContainerHopper.class) return vanilla(plan, null, true, false);
        if (containerClass == ContainerBeacon.class) return vanilla(plan, null, true, false);
        if (containerClass == ContainerBrewingStand.class) return vanilla(plan, "brewing", true, false);
        if (containerClass == ContainerWorkbench.class) return vanilla(plan, "workbench", true, false);
        if (containerClass == ContainerEnchantment.class) return vanilla(plan, "enchantment", true, false);
        if (containerClass == ContainerFurnace.class) return vanilla(plan, "furnace", true, false);
        if (containerClass == ContainerDispenser.class) {
            Plan p = vanilla(plan, "chest", false, true);
            p.rowSize = 3;
            return p;
        }
        if (containerClass == ContainerChest.class) return vanilla(plan, "chest", false, true);

        // 2) 注解（IT API）
        ChestContainer chest = containerClass.getAnnotation(ChestContainer.class);
        InventoryContainer inventory = containerClass.getAnnotation(InventoryContainer.class);

        if (chest != null || inventory != null) {
            plan.validInventory = inventory != null;
            plan.showButtons = chest != null ? chest.showButtons() : inventory.showOptions();
            if (chest != null) {
                plan.validChest = true;
                plan.rowSize = chest.rowSize();
                plan.largeChest = chest.isLargeChest();
            }
            for (Method method : containerClass.getDeclaredMethods()) {
                Annotation[] annotations = method.getAnnotations();
                for (Annotation annotation : annotations) {
                    if (annotation.annotationType() == ContainerSectionCallback.class) {
                        plan.sectionCallback = accessible(method);
                    } else if (annotation.annotationType() == ChestContainer.RowSizeCallback.class) {
                        plan.rowSizeCallback = accessible(method);
                    } else if (annotation.annotationType() == ChestContainer.IsLargeCallback.class) {
                        plan.largeChestCallback = accessible(method);
                    }
                }
            }
            return plan;
        }

        // 3) 未知容器：交给通用回退（见 isValidChest / getSlotMap）
        plan.validInventory = false;
        plan.validChest = false;
        plan.showButtons = false;
        return plan;
    }

    private static Plan vanilla(Plan plan, String map, boolean validInventory, boolean validChest) {
        plan.vanillaMap = map;
        plan.validInventory = validInventory;
        plan.validChest = validChest;
        plan.showButtons = true;
        plan.rowSize = 9;
        return plan;
    }

    private static Method accessible(Method method) {
        try {
            method.setAccessible(true);
        } catch (Exception ignored) {
            // 拿不到访问权就让调用处 catch 掉
        }
        return method;
    }

    /** 调试用：列出某容器解析出来的段大小。 */
    public static List<String> describe(Container container) {
        List<String> lines = new ArrayList<>();
        if (container == null) return lines;
        Map<ContainerSection, List<Slot>> map = getSlotMap(container);
        lines.add(container.getClass().getName() + " slots=" + container.inventorySlots.size());
        if (map != null) {
            for (Map.Entry<ContainerSection, List<Slot>> entry : map.entrySet()) {
                lines.add("  " + entry.getKey() + " -> " + entry.getValue().size());
            }
        }
        lines.add(
            "  chest=" + isValidChest(container)
                + " inventory=" + isValidInventory(container)
                + " buttons=" + showButtons(container)
                + " rowSize=" + getRowSize(container)
                + " large=" + isLargeChest(container));
        return lines;
    }
}
