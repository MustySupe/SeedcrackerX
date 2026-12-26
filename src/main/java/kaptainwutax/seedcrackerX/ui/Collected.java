package kaptainwutax.seedcrackerX.ui;

import com.seedfinding.mcfeature.Feature;
import com.seedfinding.mcfeature.structure.OldStructure;
import com.seedfinding.mcfeature.structure.PillagerOutpost;
import com.seedfinding.mcfeature.structure.Shipwreck;
import com.seedfinding.mcfeature.structure.UniformStructure;
import kaptainwutax.seedcrackerX.cracker.decorator.Decorator;
import kaptainwutax.seedcrackerX.cracker.storage.DataStorage;

import java.util.Map;

/** Describes how one collected structure takes part in the seed search. */
public final class Collected {

    public enum Role {
        STEP1("Шаг 1", 0xFF55FF55),
        CHECK("Проверка", 0xFF55FFFF),
        STEP2("Шаг 2", 0xFFFFFF55),
        UNUSED("Не влияет", 0xFF999999);

        public final String label;
        public final int color;

        Role(String label, int color) {
            this.label = label;
            this.color = color;
        }
    }

    private static final Map<String, String> NAMES = Map.ofEntries(
            Map.entry("DesertPyramid", "Пустынный храм"), Map.entry("JunglePyramid", "Храм в джунглях"),
            Map.entry("SwampHut", "Хижина ведьмы"), Map.entry("Igloo", "Иглу"),
            Map.entry("Shipwreck", "Кораблекрушение"), Map.entry("BuriedTreasure", "Клад"),
            Map.entry("Monument", "Подводная крепость"), Map.entry("EndCity", "Город Края"),
            Map.entry("PillagerOutpost", "Аванпост"), Map.entry("TrialChambers", "Камеры испытаний"),
            Map.entry("Dungeon", "Спаунер"), Map.entry("DeepDungeon", "Глубокий спаунер"),
            Map.entry("EmeraldOre", "Изумрудная руда"), Map.entry("EndGateway", "Портал Края"),
            Map.entry("DesertWell", "Колодец в пустыне"), Map.entry("WarpedFungus", "Искажённый гриб"));

    private Collected() {
    }

    public static String name(Feature.Data<?> data) {
        String key = data.feature.getClass().getSimpleName();
        return NAMES.getOrDefault(key, key);
    }

    public static Role role(Feature.Data<?> data) {
        if (data.feature instanceof PillagerOutpost) return Role.UNUSED;
        if (data.feature instanceof OldStructure || data.feature instanceof Shipwreck) return Role.STEP1;
        if (data.feature instanceof Decorator) return Role.STEP2;
        return Role.CHECK;
    }

    /** Bits this entry adds to the progress bar of its step. */
    public static double bits(Feature.Data<?> data) {
        Role role = role(data);
        if (role == Role.STEP1) {
            int offset = ((UniformStructure<?>) data.feature).getOffset();
            return Math.log(offset * offset) / Math.log(2);
        }
        if (role == Role.STEP2) {
            return DataStorage.getBits(data.feature, true);
        }
        return 0;
    }
}
