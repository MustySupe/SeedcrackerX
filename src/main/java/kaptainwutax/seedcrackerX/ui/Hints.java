package kaptainwutax.seedcrackerX.ui;

import com.seedfinding.mcfeature.Feature;
import kaptainwutax.seedcrackerX.config.Config;
import kaptainwutax.seedcrackerX.cracker.storage.DataStorage;
import kaptainwutax.seedcrackerX.cracker.storage.TimeMachine;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Builds the "what to look for next" text from the data that is collected so far.
 *
 * In Minecraft 1.18 and newer the seed is found in two steps:
 * 1. Structure seed: needs about 40 bits from temples, igloos, witch huts and shipwrecks.
 *    Spawner rooms (dungeons) give nothing in this step.
 * 2. World seed: needs several spawner rooms (more than 32 bits) or at least 7 biome points.
 */
public class Hints {

    public static final double LIFTING_BITS = 40;
    public static final double DECORATOR_BITS = 32;
    public static final int BIOME_POINTS = 7;

    /** Simple class name of the feature -> name shown to the player (step 1). */
    private static final Map<String, String> STEP1 = new LinkedHashMap<>();

    static {
        STEP1.put("DesertPyramid", "пустынный храм");
        STEP1.put("JunglePyramid", "джунглевый храм");
        STEP1.put("SwampHut", "хижина ведьмы");
        STEP1.put("Igloo", "иглу");
        STEP1.put("Shipwreck", "кораблекрушение");
    }

    public static List<String> build(DataStorage storage) {
        List<String> lines = new ArrayList<>();
        TimeMachine tm = storage.getTimeMachine();
        int worldSeeds = tm.worldSeeds.size();
        int structureSeeds = tm.structureSeeds.size();

        if (worldSeeds == 1) {
            lines.add("Готово: мировой сид найден. Нажмите «Копировать сид».");
            return lines;
        }

        if (worldSeeds > 1) {
            lines.add("Найдено несколько мировых сидов (" + worldSeeds + "). Найдите ещё комнату со спаунером или новый биом, чтобы остался один.");
            return lines;
        }

        if (structureSeeds > 0) {
            lines.add("Шаг 1 готов: структурный сид найден. Осталось найти мировой.");
            double decorators = storage.getDecoratorBits();
            int biomes = storage.biomeSeedData.size();
            lines.add("Вариант А: комнаты со спаунерами в пещерах (собрано " + (int) decorators + " из " + (int) DECORATOR_BITS + " бит).");
            if (Config.get().biome.get()) {
                lines.add("Вариант Б: ходите по разным биомам (собрано " + biomes + " из " + BIOME_POINTS + ").");
            } else {
                lines.add("Вариант Б: включите кнопку «Биомы» и пройдите по " + BIOME_POINTS + " и более разным биомам.");
            }
            return lines;
        }

        // Step 1: only temples, igloos, huts and shipwrecks count.
        Set<String> foundTypes = new TreeSet<>();
        int spawners = 0;
        for (DataStorage.Entry<Feature.Data<?>> e : storage.baseSeedData) {
            String name = e.data.feature.getClass().getSimpleName();
            foundTypes.add(name);
            if (name.contains("Dungeon")) spawners++;
        }

        if (foundTypes.contains("Dungeon") || foundTypes.contains("DeepDungeon")) {
            lines.add("Спаунер сам по себе сид не даёт: в версиях с 1.18 он нужен только в конце, когда структурный сид уже найден.");
        }

        double lifting = storage.getLiftingBits();
        double missing = Math.max(0, LIFTING_BITS - lifting);

        if (missing > 0) {
            lines.add("Шаг 1: структурный сид. Не хватает примерно " + (int) Math.ceil(missing) + " бит из " + (int) LIFTING_BITS + ".");
            lines.add("Нужны храмы, иглу, хижины ведьм и кораблекрушения. Обычно хватает 4–5 таких построек.");
        } else {
            lines.add("Данных для шага 1 достаточно, идёт расчёт. Подождите немного.");
        }

        if (spawners > 0) {
            lines.add("Комнаты со спаунерами пока ничего не дают: они нужны только на шаге 2, после структурного сида.");
        }
        return lines;
    }
}
