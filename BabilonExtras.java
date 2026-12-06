package de.babilon;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Zusatz-Inhalte: Ingo, Discord, Chips, Ingolodon, Babilon Inversion (Raid),
 * Gobi (Tanz), Babilodon-Ruestung und bessere Burger.
 * Wird als zweiter "main"-Entrypoint in der fabric.mod.json eingetragen.
 */
public class BabilonExtras implements ModInitializer {
    public static final String ID = "babilon";

    // ---------- Ruestungsmaterial (muss vor den Ruestungsteilen stehen) ----------
    public static final RegistryEntry<ArmorMaterial> BABILODON = registerArmorMaterial();

    // ---------- Items ----------
    public static final Item DISCORD = reg("discord", new DiscordItem(new Item.Settings().maxCount(16)));

    public static final Item CHIPS = reg("chips", new ChipsItem(new Item.Settings().food(
            new FoodComponent.Builder()
                    .nutrition(3)
                    .saturationModifier(0.3f)
                    .alwaysEdible()
                    .statusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 0), 1.0f)
                    .build())));

    public static final Item INGOLODON = reg("ingolodon", new PickaxeItem(IngolodonMaterial.INSTANCE,
            new Item.Settings()
                    .attributeModifiers(PickaxeItem.createAttributeModifiers(IngolodonMaterial.INSTANCE, 1.0f, -2.8f))
                    .rarity(Rarity.EPIC)
                    .component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)));

    public static final Item BABILON_INVERSION = reg("babilon_inversion",
            new RaidTicketItem(new Item.Settings().maxCount(16).rarity(Rarity.RARE)));

    public static final Item GOBI = reg("gobi",
            new GobiItem(new Item.Settings().maxCount(16).rarity(Rarity.EPIC)));

    public static final Item BABILODON_HELMET = reg("babilodon_helmet", armor(ArmorItem.Type.HELMET));
    public static final Item BABILODON_CHESTPLATE = reg("babilodon_chestplate", armor(ArmorItem.Type.CHESTPLATE));
    public static final Item BABILODON_LEGGINGS = reg("babilodon_leggings", armor(ArmorItem.Type.LEGGINGS));
    public static final Item BABILODON_BOOTS = reg("babilodon_boots", armor(ArmorItem.Type.BOOTS));

    // Bessere Burger fuer den Babilon Shop
    public static final Item GOLDBURGER = reg("goldburger", new Item(new Item.Settings().food(
            new FoodComponent.Builder().nutrition(10).saturationModifier(1.0f).alwaysEdible()
                    .statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 1), 1.0f)
                    .statusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 1200, 1), 1.0f)
                    .build())));
    public static final Item MEGABURGER = reg("megaburger", new Item(new Item.Settings().food(
            new FoodComponent.Builder().nutrition(14).saturationModifier(1.2f).alwaysEdible()
                    .statusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 1200, 0), 1.0f)
                    .statusEffect(new StatusEffectInstance(StatusEffects.SPEED, 1200, 0), 1.0f)
                    .build())));
    public static final Item ULTRABURGER = reg("ultraburger", new Item(new Item.Settings().rarity(Rarity.EPIC).food(
            new FoodComponent.Builder().nutrition(20).saturationModifier(1.5f).alwaysEdible()
                    .statusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 2400, 1), 1.0f)
                    .statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 400, 2), 1.0f)
                    .statusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 3), 1.0f)
                    .build())));

    // ---------- Entities ----------
    public static final EntityType<ShopkeeperEntity> INGO = entity("ingo", IngoEntity::new);
    public static final EntityType<ShopkeeperEntity> INGO_BOSS = entity("ingo_boss", RaidMobEntity::new);
    public static final EntityType<ShopkeeperEntity> RAID_DIETER = entity("raid_dieter", RaidMobEntity::new);
    public static final EntityType<ShopkeeperEntity> RAID_GABI = entity("raid_gabi", RaidMobEntity::new);

    public static final Item INGO_SPAWN_EGG = reg("ingo_spawn_egg",
            new SpawnEggItem(INGO, 0x5865F2, 0xFFFFFF, new Item.Settings()));

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(INGO, ShopkeeperEntity.attributes());
        FabricDefaultAttributeRegistry.register(RAID_DIETER, RaidMobEntity.raidAttributes(24.0, 1.0, 0.30));
        FabricDefaultAttributeRegistry.register(RAID_GABI, RaidMobEntity.raidAttributes(30.0, 1.0, 0.32));
        FabricDefaultAttributeRegistry.register(INGO_BOSS, RaidMobEntity.raidAttributes(120.0, 1.0, 0.34)
                .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.5));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(e -> {
            e.add(CHIPS);
            e.add(GOLDBURGER);
            e.add(MEGABURGER);
            e.add(ULTRABURGER);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> e.add(INGOLODON));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> {
            e.add(BABILODON_HELMET);
            e.add(BABILODON_CHESTPLATE);
            e.add(BABILODON_LEGGINGS);
            e.add(BABILODON_BOOTS);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(e -> {
            e.add(DISCORD);
            e.add(BABILON_INVERSION);
            e.add(GOBI);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(e -> e.add(INGO_SPAWN_EGG));

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            InversionShopBuilder.tick(world);
            BabilonRaid.tick(world);
            BabilonDance.tick(world);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> BabilonRaid.clearAll());

        // Neue, bessere Items bei den bestehenden Haendlern ergaenzen
        // (auch bei schon existierenden Haendlern in alten Welten).
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof ShopkeeperEntity keeper && !(entity instanceof RaidMobEntity)) {
                addBetterOffers(keeper);
            }
        });
    }

    private static void addBetterOffers(ShopkeeperEntity keeper) {
        EntityType<?> type = keeper.getType();
        if (type == BabilonMod.DIETER) {
            ensureOffer(keeper, 12, GOLDBURGER);
        } else if (type == BabilonMod.GABI) {
            ensureOffer(keeper, 18, MEGABURGER);
        } else if (type == BabilonMod.DIETER_ULTRA) {
            ensureOffer(keeper, 30, ULTRABURGER);
        }
    }

    private static void ensureOffer(ShopkeeperEntity keeper, int emeralds, Item result) {
        for (TradeOffer offer : keeper.getOffers()) {
            if (offer.getSellItem().isOf(result)) {
                return;
            }
        }
        keeper.getOffers().add(new TradeOffer(new TradedItem(Items.EMERALD, emeralds), Optional.empty(),
                new net.minecraft.item.ItemStack(result), 999999, 0, 0.0f));
    }

    // ---------- Helfer ----------
    private static <T extends Item> T reg(String name, T item) {
        return Registry.register(Registries.ITEM, Identifier.of(ID, name), item);
    }

    private static EntityType<ShopkeeperEntity> entity(String name, EntityType.EntityFactory<ShopkeeperEntity> factory) {
        EntityType<ShopkeeperEntity> type = EntityType.Builder.create(factory, SpawnGroup.CREATURE)
                .dimensions(0.8f, 1.9f)
                .build(name);
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of(ID, name), type);
    }

    private static ArmorItem armor(ArmorItem.Type type) {
        return new ArmorItem(BABILODON, type, new Item.Settings()
                .maxDamage(type.getMaxDamage(42))
                .rarity(Rarity.EPIC));
    }

    private static RegistryEntry<ArmorMaterial> registerArmorMaterial() {
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, 4);
        defense.put(ArmorItem.Type.LEGGINGS, 7);
        defense.put(ArmorItem.Type.CHESTPLATE, 9);
        defense.put(ArmorItem.Type.HELMET, 4);
        defense.put(ArmorItem.Type.BODY, 11);
        List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(Identifier.of(ID, "babilodon")));
        ArmorMaterial material = new ArmorMaterial(defense, 22, SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
                () -> Ingredient.ofItems(Items.EMERALD_BLOCK), layers, 3.5f, 0.1f);
        return Registry.registerReference(Registries.ARMOR_MATERIAL, Identifier.of(ID, "babilodon"), material);
    }
}
