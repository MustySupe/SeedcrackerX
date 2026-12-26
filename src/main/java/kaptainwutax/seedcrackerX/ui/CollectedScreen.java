package kaptainwutax.seedcrackerX.ui;

import com.seedfinding.mcfeature.Feature;
import kaptainwutax.seedcrackerX.SeedCracker;
import kaptainwutax.seedcrackerX.cracker.BiomeData;
import kaptainwutax.seedcrackerX.cracker.storage.DataStorage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Everything the cracker has already collected and how it is used. */
public class CollectedScreen extends Screen {

    private record Row(String text, int color) {
    }

    private final Screen parent;
    private int page = 0;
    private int pageCount = 1;

    public CollectedScreen(Screen parent) {
        super(Component.literal("Найденные данные"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int bh = this.height < 250 ? 20 : 26;
        int gap = 4;
        int bw = Math.min((this.width - 12 - gap * 3) / 4, 120);
        int left = this.width / 2 - (bw * 4 + gap * 3) / 2;
        int y = this.height - bh - 6;

        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> this.page = Math.max(0, this.page - 1))
                .bounds(left, y, bw, bh).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"),
                        b -> this.page = Math.min(this.pageCount - 1, this.page + 1))
                .bounds(left + bw + gap, y, bw, bh).build());
        this.addRenderableWidget(Button.builder(Component.literal("Копировать"), b -> {
            StringBuilder sb = new StringBuilder();
            for (Row row : rows()) sb.append(row.text()).append('\n');
            this.minecraft.keyboardHandler.setClipboard(sb.toString());
        }).bounds(left + (bw + gap) * 2, y, bw, bh).build());
        this.addRenderableWidget(Button.builder(Component.literal("Назад"), b -> this.onClose())
                .bounds(left + (bw + gap) * 3, y, bw, bh).build());
    }

    private List<Row> rows() {
        DataStorage storage = SeedCracker.get().getDataStorage();
        List<Row> rows = new ArrayList<>();

        List<DataStorage.Entry<Feature.Data<?>>> entries = storage.baseSeedData.snapshot();
        entries.sort(Comparator
                .<DataStorage.Entry<Feature.Data<?>>>comparingInt(e -> Collected.role(e.data).ordinal())
                .thenComparing(e -> Collected.name(e.data)));

        for (DataStorage.Entry<Feature.Data<?>> e : entries) {
            Collected.Role role = Collected.role(e.data);
            double bits = Collected.bits(e.data);
            String text = "[" + role.label + "] " + Collected.name(e.data)
                    + "  X " + (e.data.chunkX * 16 + 8) + "  Z " + (e.data.chunkZ * 16 + 8)
                    + (bits > 0 ? "  (+" + (int) Math.round(bits) + ")" : "");
            rows.add(new Row(text, role.color));
        }

        for (DataStorage.Entry<BiomeData> e : storage.getBiomeData()) {
            rows.add(new Row("[Шаг 2] Биом: " + e.data.biome.getName(), 0xFFFFFF55));
        }
        return rows;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);

        List<Row> rows = rows();
        int top = 36;
        int bottom = this.height - (this.height < 250 ? 20 : 26) - 12;
        int perPage = Math.max(1, (bottom - top) / 12);
        this.pageCount = Math.max(1, (rows.size() + perPage - 1) / perPage);
        this.page = Math.min(this.page, this.pageCount - 1);

        graphics.centeredText(this.font, Component.literal("Всего: " + rows.size()
                + "   Страница " + (this.page + 1) + " / " + this.pageCount), this.width / 2, 21, 0xFFAAAAAA);

        if (rows.isEmpty()) {
            graphics.centeredText(this.font, Component.literal("Пока пусто. Подойдите к храму, иглу или кораблю."),
                    this.width / 2, top + 10, 0xFFFFFF55);
            return;
        }

        int y = top;
        for (int i = this.page * perPage; i < rows.size() && i < (this.page + 1) * perPage; i++) {
            graphics.text(this.font, Component.literal(rows.get(i).text()), 12, y, rows.get(i).color());
            y += 12;
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
