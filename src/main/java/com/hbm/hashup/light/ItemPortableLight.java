package com.hbm.hashup.light;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/**
 * 移动光源（手持照明灯）。
 *
 * <p>
 * 拿在手里时，{@link PortableLightTracker} 会把持有者登记成一个光源，
 * 再由两个 Mixin（方块光 / 实体亮度）在渲染时把附近的光照抬上去，
 * 效果等同于「提着一盏灯在矿洞里走」。
 * </p>
 *
 * <p>
 * 纯客户端视觉效果：不写方块、不改服务端光照数据，因此不会让刷怪点消失，
 * 也不会让机器因为「太亮」而停机。
 * </p>
 */
public class ItemPortableLight extends Item {

    public ItemPortableLight() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabTools);
        this.setUnlocalizedName("hbmhashup.portable_light");
        this.setTextureName("hbmhashup:portable_light");
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        String desc = StatCollector.translateToLocal(this.getUnlocalizedName() + ".desc");
        if (desc != null && !desc.isEmpty() && !desc.equals(this.getUnlocalizedName() + ".desc")) {
            for (String line : desc.split("\\$")) {
                list.add(EnumChatFormatting.GRAY + line);
            }
        }
    }
}
