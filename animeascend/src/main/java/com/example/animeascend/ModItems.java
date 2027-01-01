package com.example.animeascend;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;

public final class ModItems {
    private static final List<Item> ALL = new ArrayList<>();
    private static final List<Item> WEAPONS = new ArrayList<>();
    private static final List<Item> OUTFIT = new ArrayList<>();

    public static void init() {
        weapon("zangetsu", ToolMaterial.NETHERITE, 5f, -2.8f);
        weapon("nichirin_blade", ToolMaterial.DIAMOND, 3f, -2.2f);
        weapon("power_pole", ToolMaterial.IRON, 3f, -2.0f);
        weapon("kunai", ToolMaterial.IRON, 1f, -1.4f);
        armor("training_headgear", ArmorType.HELMET);
        armor("training_top", ArmorType.CHESTPLATE);
        armor("training_trousers", ArmorType.LEGGINGS);
        armor("training_boots", ArmorType.BOOTS);

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(AnimeAscend.ID, "gear"),
            FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.animeascend"))
                .icon(() -> new ItemStack(ALL.get(0)))
                .displayItems((params, output) -> ALL.forEach(output::accept))
                .build());
    }

    private static void weapon(String name, ToolMaterial material, float damage, float speed) {
        WEAPONS.add(register(name, p -> new Item(p.sword(material, damage, speed))));
    }

    private static void armor(String name, ArmorType type) {
        // leather base, so players can dye each piece to any colour
        OUTFIT.add(register(name, p -> new Item(p.humanoidArmor(ArmorMaterials.LEATHER, type))));
    }

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(AnimeAscend.ID, name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
        ALL.add(item);
        return item;
    }

    public static boolean isWeapon(Item item) { return WEAPONS.contains(item); }

    public static boolean wearsFullOutfit(LivingEntity e) {
        return List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)
            .stream().allMatch(slot -> OUTFIT.contains(e.getItemBySlot(slot).getItem()));
    }
}
