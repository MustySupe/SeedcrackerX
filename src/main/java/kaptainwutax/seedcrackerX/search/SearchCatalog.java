package kaptainwutax.seedcrackerX.search;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * List of blocks and mobs that can be searched, with the Minecraft version in which each one was added.
 * The menu hides entries that do not exist in the chosen version.
 */
public final class SearchCatalog {

    public static final String[] VERSIONS = {
            "1.8.9", "1.12.2", "1.14.4", "1.16.5", "1.17.1", "1.18.2", "1.19.4", "1.20.1",
            "1.20.6", "1.21.1", "1.21.4", "1.21.5", "1.21.6", "1.21.9", "1.21.11", "26.3"
    };

    public record Item(String id, String name, int since, boolean mob, String dims) {
    }

    /** Dimensions where the thing can be found: o = overworld, n = nether, e = end. Default is the overworld only. */
    private static final Map<String, String> DIMS = Map.ofEntries(
            Map.entry("nether_quartz_ore", "n"), Map.entry("nether_gold_ore", "n"), Map.entry("ancient_debris", "n"),
            Map.entry("nether_portal", "on"), Map.entry("crying_obsidian", "on"), Map.entry("respawn_anchor", "n"),
            Map.entry("obsidian", "one"), Map.entry("lodestone", "on"), Map.entry("spawner", "on"),
            Map.entry("chest", "one"), Map.entry("end_portal", "oe"), Map.entry("dried_ghast", "n"),
            Map.entry("zombified_piglin", "on"), Map.entry("ghast", "n"), Map.entry("blaze", "n"),
            Map.entry("magma_cube", "n"), Map.entry("wither_skeleton", "n"), Map.entry("piglin", "n"),
            Map.entry("piglin_brute", "n"), Map.entry("hoglin", "n"), Map.entry("zoglin", "n"),
            Map.entry("strider", "n"), Map.entry("skeleton", "on"), Map.entry("enderman", "one"),
            Map.entry("wither", "on"), Map.entry("ender_dragon", "e"), Map.entry("shulker", "e"),
            Map.entry("endermite", "oe"), Map.entry("happy_ghast", "on")
    );

    private static final List<Item> BLOCKS = new ArrayList<>();
    private static final List<Item> MOBS = new ArrayList<>();

    private static Set<String> blockIds;
    private static Set<String> mobIds;

    private SearchCatalog() {
    }

    public static int versionIndex(String version) {
        for (int i = 0; i < VERSIONS.length; i++) {
            if (VERSIONS[i].equals(version)) return i;
        }
        return VERSIONS.length - 1;
    }

    private static void block(String id, String name, String since) {
        BLOCKS.add(new Item(id, name, versionIndex(since), false, DIMS.getOrDefault(id, "o")));
    }

    private static void mob(String id, String name, String since) {
        MOBS.add(new Item(id, name, versionIndex(since), true, DIMS.getOrDefault(id, "o")));
    }

    static {
        // ores
        block("coal_ore", "Угольная руда", "1.8.9");
        block("iron_ore", "Железная руда", "1.8.9");
        block("gold_ore", "Золотая руда", "1.8.9");
        block("redstone_ore", "Редстоуновая руда", "1.8.9");
        block("lapis_ore", "Лазуритовая руда", "1.8.9");
        block("diamond_ore", "Алмазная руда", "1.8.9");
        block("emerald_ore", "Изумрудная руда", "1.8.9");
        block("nether_quartz_ore", "Кварцевая руда", "1.8.9");
        block("nether_gold_ore", "Незер. золотая руда", "1.16.5");
        block("ancient_debris", "Древние обломки", "1.16.5");
        block("copper_ore", "Медная руда", "1.17.1");
        block("deepslate_coal_ore", "Глубинная угольная руда", "1.17.1");
        block("deepslate_iron_ore", "Глубинная железная руда", "1.17.1");
        block("deepslate_gold_ore", "Глубинная золотая руда", "1.17.1");
        block("deepslate_redstone_ore", "Глубинная редстоун. руда", "1.17.1");
        block("deepslate_lapis_ore", "Глубинная лазурит. руда", "1.17.1");
        block("deepslate_diamond_ore", "Глубинная алмазная руда", "1.17.1");
        block("deepslate_emerald_ore", "Глубинная изумрудная руда", "1.17.1");
        block("deepslate_copper_ore", "Глубинная медная руда", "1.17.1");
        // containers and structure blocks
        block("spawner", "Спаунер", "1.8.9");
        block("chest", "Сундук", "1.8.9");
        block("trapped_chest", "Сундук-ловушка", "1.8.9");
        block("ender_chest", "Сундук Края", "1.8.9");
        block("barrel", "Бочка", "1.14.4");
        block("end_portal_frame", "Рамка портала Края", "1.8.9");
        block("end_portal", "Портал Края", "1.8.9");
        block("nether_portal", "Портал в Незер", "1.8.9");
        block("beacon", "Маяк", "1.8.9");
        block("tnt", "Динамит", "1.8.9");
        block("obsidian", "Обсидиан", "1.8.9");
        block("crying_obsidian", "Плачущий обсидиан", "1.16.5");
        block("lodestone", "Магнетит", "1.16.5");
        block("respawn_anchor", "Якорь возрождения", "1.16.5");
        block("bee_nest", "Пчелиное гнездо", "1.16.5");
        block("budding_amethyst", "Растущий аметист", "1.17.1");
        block("amethyst_cluster", "Аметистовые друзы", "1.17.1");
        block("sculk_shrieker", "Скалк-крикун", "1.19.4");
        block("sculk_catalyst", "Скалк-катализатор", "1.19.4");
        block("reinforced_deepslate", "Укреплённый глубинный сланец", "1.19.4");
        block("suspicious_sand", "Подозрительный песок", "1.20.1");
        block("suspicious_gravel", "Подозрительный гравий", "1.20.1");
        block("trial_spawner", "Спаунер испытаний", "1.21.1");
        block("vault", "Хранилище", "1.21.1");
        block("crafter", "Крафтер", "1.21.1");
        block("heavy_core", "Тяжёлое ядро", "1.21.1");
        block("creaking_heart", "Сердце скрипуна", "1.21.4");
        block("dried_ghast", "Высушенный гаст", "1.21.6");
        block("copper_chest", "Медный сундук", "1.21.9");

        // hostile mobs
        mob("zombie", "Зомби", "1.8.9");
        mob("skeleton", "Скелет", "1.8.9");
        mob("creeper", "Крипер", "1.8.9");
        mob("spider", "Паук", "1.8.9");
        mob("cave_spider", "Пещерный паук", "1.8.9");
        mob("enderman", "Странник Края", "1.8.9");
        mob("witch", "Ведьма", "1.8.9");
        mob("slime", "Слизень", "1.8.9");
        mob("silverfish", "Чешуйница", "1.8.9");
        mob("endermite", "Эндермит", "1.8.9");
        mob("guardian", "Страж", "1.8.9");
        mob("elder_guardian", "Древний страж", "1.8.9");
        mob("ghast", "Гаст", "1.8.9");
        mob("blaze", "Ифрит", "1.8.9");
        mob("magma_cube", "Магмовый куб", "1.8.9");
        mob("wither_skeleton", "Скелет-иссушитель", "1.8.9");
        mob("zombified_piglin", "Зомби-свинолюд", "1.8.9");
        mob("wither", "Иссушитель", "1.8.9");
        mob("ender_dragon", "Дракон Края", "1.8.9");
        mob("shulker", "Шалкер", "1.12.2");
        mob("husk", "Кадавр", "1.12.2");
        mob("stray", "Зимогор", "1.12.2");
        mob("evoker", "Заклинатель", "1.12.2");
        mob("vindicator", "Поборник", "1.12.2");
        mob("vex", "Досадник", "1.12.2");
        mob("illusioner", "Иллюзионист", "1.12.2");
        mob("phantom", "Фантом", "1.14.4");
        mob("drowned", "Утопленник", "1.14.4");
        mob("pillager", "Разбойник", "1.14.4");
        mob("ravager", "Разоритель", "1.14.4");
        mob("piglin", "Пиглин", "1.16.5");
        mob("piglin_brute", "Пиглин-громила", "1.16.5");
        mob("hoglin", "Хоглин", "1.16.5");
        mob("zoglin", "Зоглин", "1.16.5");
        mob("warden", "Хранитель", "1.19.4");
        mob("breeze", "Вихрь", "1.21.1");
        mob("bogged", "Болотник", "1.21.1");
        mob("creaking", "Скрипун", "1.21.4");
        // friendly and neutral mobs
        mob("villager", "Житель", "1.8.9");
        mob("wandering_trader", "Странствующий торговец", "1.14.4");
        mob("iron_golem", "Железный голем", "1.8.9");
        mob("snow_golem", "Снежный голем", "1.8.9");
        mob("horse", "Лошадь", "1.8.9");
        mob("donkey", "Осёл", "1.8.9");
        mob("llama", "Лама", "1.12.2");
        mob("parrot", "Попугай", "1.12.2");
        mob("panda", "Панда", "1.14.4");
        mob("fox", "Лиса", "1.14.4");
        mob("cat", "Кот", "1.14.4");
        mob("turtle", "Черепаха", "1.14.4");
        mob("dolphin", "Дельфин", "1.14.4");
        mob("bee", "Пчела", "1.16.5");
        mob("strider", "Лавовый ходок", "1.16.5");
        mob("axolotl", "Аксолотль", "1.17.1");
        mob("glow_squid", "Светящийся спрут", "1.17.1");
        mob("goat", "Козёл", "1.17.1");
        mob("allay", "Тихоня", "1.19.4");
        mob("frog", "Лягушка", "1.19.4");
        mob("camel", "Верблюд", "1.20.1");
        mob("sniffer", "Нюхач", "1.20.1");
        mob("armadillo", "Броненосец", "1.20.6");
        mob("happy_ghast", "Счастливый гаст", "1.21.6");
        mob("copper_golem", "Медный голем", "1.21.9");
        mob("nautilus", "Наутилус", "1.21.11");
        mob("zombie_nautilus", "Зомби-наутилус", "1.21.11");
        mob("parched", "Иссушенный скелет", "1.21.11");
        mob("camel_husk", "Верблюд-кадавр", "1.21.11");
    }

    /**
     * Items that exist in the chosen version and also in the game that is running now.
     */
    public static List<Item> items(boolean mobs, String version, int dimension, String query) {
        int idx = versionIndex(version);
        String dimChar = dimension == 1 ? "o" : dimension == 2 ? "n" : dimension == 3 ? "e" : "";
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Item> result = new ArrayList<>();
        for (Item item : mobs ? MOBS : BLOCKS) {
            if (item.since() > idx) continue;
            if (!dimChar.isEmpty() && !item.dims().contains(dimChar)) continue;
            if (!q.isEmpty() && !item.name().toLowerCase(Locale.ROOT).contains(q) && !item.id().contains(q)) continue;
            if (existsInGame(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public static boolean existsInGame(Item item) {
        if (item.mob()) {
            if (mobIds == null) {
                mobIds = new HashSet<>();
                for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
                    mobIds.add(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(type)));
                }
            }
            return mobIds.contains("minecraft:" + item.id());
        }
        if (blockIds == null) {
            blockIds = new HashSet<>();
            for (Block block : BuiltInRegistries.BLOCK) {
                blockIds.add(String.valueOf(BuiltInRegistries.BLOCK.getKey(block)));
            }
        }
        return blockIds.contains("minecraft:" + item.id());
    }
}
