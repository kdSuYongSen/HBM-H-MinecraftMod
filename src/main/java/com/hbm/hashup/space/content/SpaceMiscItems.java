// 由 tools/gen_space_items.py 从 HBM: Space 1.0.27_X5645_H261 的 com/hbm/items/ModItems.java 生成。
// 内容：15 个零散物品（叶子、种子、碎片等）。
package com.hbm.hashup.space.content;

import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.hashup.space.items.tool.ItemTransporterLinker;
import com.hbm.items.ItemEnumMulti;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemSeedFood;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;

/** Space 的零散物品。 */
public final class SpaceMiscItems {

    public static Item divine_shard;
    public static Item saltleaf;
    public static Item leaf_rubber;
    public static Item leaf_pet;
    public static Item paraffin_seeds;
    public static Item teaseeds;
    public static Item strawberry;
    public static Item mint_leaves;
    public static Item bean_raw;
    public static Item tea_leaf;
    public static Item swarm_member;
    public static Item full_drive;
    public static Item hard_drive;
    public static Item woodemium_briquette;
    public static Item transporter_linker;

    private static boolean registered;

    private SpaceMiscItems() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        divine_shard = new Item().setUnlocalizedName("divine_shard").setCreativeTab(null).setTextureName("hbmhashup:divine_shard");
        GameRegistry.registerItem(divine_shard, "divine_shard");
        saltleaf = new Item().setUnlocalizedName("saltleaf").setCreativeTab(MainRegistry.partsTab).setTextureName("hbmhashup:salt_leaf");
        GameRegistry.registerItem(saltleaf, "saltleaf");
        leaf_rubber = new Item().setUnlocalizedName("rubber_leaves").setCreativeTab(MainRegistry.partsTab).setTextureName("hbmhashup:rubber_leaves");
        GameRegistry.registerItem(leaf_rubber, "leaf_rubber");
        leaf_pet = new Item().setUnlocalizedName("pet_leaves").setCreativeTab(MainRegistry.partsTab).setTextureName("hbmhashup:pet_leaves");
        GameRegistry.registerItem(leaf_pet, "leaf_pet");
        paraffin_seeds = new ItemSeedFood(1, 0.2F, SpacePlanetBlocks.crop_paraffin, SpacePlanetBlocks.rubber_farmland)
         .setUnlocalizedName("paraffin_seeds")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbmhashup:paraffin_seeds");
        GameRegistry.registerItem(paraffin_seeds, "paraffin_seeds");
        teaseeds = new ItemSeedFood(0, 0.0F, SpacePlanetBlocks.crop_tea, Blocks.farmland)
         .setUnlocalizedName("teaseeds")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbmhashup:teaseeds");
        GameRegistry.registerItem(teaseeds, "teaseeds");
        strawberry = new ItemSeedFood(3, 0.4F, SpacePlanetBlocks.crop_strawberry, Blocks.farmland)
         .setUnlocalizedName("strawberry")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbmhashup:strawberry");
        GameRegistry.registerItem(strawberry, "strawberry");
        mint_leaves = new ItemSeedFood(3, 0.4F, SpacePlanetBlocks.crop_mint, Blocks.farmland)
         .setUnlocalizedName("mint_leaves")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbmhashup:mint_leaves");
        GameRegistry.registerItem(mint_leaves, "mint_leaves");
        bean_raw = new ItemSeedFood(1, 0.2F, SpacePlanetBlocks.crop_coffee, Blocks.farmland)
         .setUnlocalizedName("bean_raw")
         .setCreativeTab(MainRegistry.consumableTab)
         .setTextureName("hbmhashup:coffeebeanraw");
        GameRegistry.registerItem(bean_raw, "bean_raw");
        tea_leaf = new Item().setUnlocalizedName("tea_leaf").setCreativeTab(MainRegistry.consumableTab).setTextureName("hbmhashup:tea_leaf");
        GameRegistry.registerItem(tea_leaf, "tea_leaf");
        swarm_member = new Item().setUnlocalizedName("swarm_member").setCreativeTab(MainRegistry.partsTab).setTextureName("hbmhashup:sat_base");
        GameRegistry.registerItem(swarm_member, "swarm_member");
        full_drive = (ItemEnumMulti)new ItemVOTVdrive()
         .setUnlocalizedName("hard_drive_full")
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbmhashup:votv_f");
        GameRegistry.registerItem(full_drive, "full_drive");
        hard_drive = new Item().setUnlocalizedName("hard_drive").setMaxStackSize(64).setCreativeTab(MainRegistry.partsTab).setTextureName("hbmhashup:votv_e");
        GameRegistry.registerItem(hard_drive, "hard_drive");
        woodemium_briquette = new Item()
         .setUnlocalizedName("woodemium_briquette")
         .setCreativeTab(MainRegistry.partsTab)
         .setTextureName("hbmhashup:briquette_woodemium");
        GameRegistry.registerItem(woodemium_briquette, "woodemium_briquette");
        transporter_linker = new ItemTransporterLinker()
         .setUnlocalizedName("transporter_linker")
         .setMaxStackSize(1)
         .setCreativeTab(MainRegistry.controlTab)
         .setTextureName("hbmhashup:transporter_linker");
        GameRegistry.registerItem(transporter_linker, "transporter_linker");
    }
}
