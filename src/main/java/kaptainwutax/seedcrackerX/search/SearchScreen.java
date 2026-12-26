package kaptainwutax.seedcrackerX.search;

import kaptainwutax.seedcrackerX.config.Config;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Menu for choosing which blocks and mobs get highlighted: search line, dimension filter,
 * version filter and a paged list with check marks. Big buttons for touch screens.
 */
public class SearchScreen extends Screen {

    private static final String[] DIM_NAMES = {"Все миры", "Верхний мир", "Незер", "Энд"};

    private final Screen parent;
    private boolean mobTab = false;
    private int page = 0;
    private int pageCount = 1;
    private int dim = 0;
    private String query = "";

    private final List<GuiEventListener> gridWidgets = new ArrayList<>();
    private int gridTop, gridCols, gridColW, gridRows, gridLeft, gridGap;

    public SearchScreen(Screen parent) {
        super(Component.literal("Поиск блоков и мобов"));
        this.parent = parent;
    }

    private int bh() {
        return this.height < 250 ? 20 : 26;
    }

    @Override
    protected void init() {
        Config cfg = Config.get();
        int bh = bh();
        int gap = 4;
        this.gridGap = gap;
        int contentW = Math.min(this.width - 12, 480);
        int left = this.width / 2 - contentW / 2;
        this.gridLeft = left;

        // row 1: version, on/off, radius
        int colW3 = (contentW - gap * 2) / 3;
        int y = 28;
        this.addRenderableWidget(Button.builder(Component.literal("Версия: " + cfg.searchVersion), b -> {
            int idx = SearchCatalog.versionIndex(cfg.searchVersion);
            cfg.searchVersion = SearchCatalog.VERSIONS[(idx + 1) % SearchCatalog.VERSIONS.length];
            Config.save();
            this.page = 0;
            this.rebuildWidgets();
        }).bounds(left, y, colW3, bh).build());

        this.addRenderableWidget(Button.builder(Component.literal(cfg.searchEnabled ? "Поиск: ВКЛ" : "Поиск: ВЫКЛ"), b -> {
            cfg.searchEnabled = !cfg.searchEnabled;
            Config.save();
            this.rebuildWidgets();
        }).bounds(left + colW3 + gap, y, colW3, bh).build());

        this.addRenderableWidget(Button.builder(Component.literal("Дальность: " + cfg.searchRadius * 16), b -> {
            cfg.searchRadius = cfg.searchRadius >= 6 ? 2 : cfg.searchRadius + 1;
            Config.save();
            SearchHighlighter.get().clear();
            this.rebuildWidgets();
        }).bounds(left + (colW3 + gap) * 2, y, colW3, bh).build());

        // row 2: tabs
        y += bh + gap;
        int colW2 = (contentW - gap) / 2;
        this.addRenderableWidget(Button.builder(Component.literal(mobTab ? "Блоки" : "> Блоки <"), b -> {
            this.mobTab = false;
            this.page = 0;
            this.rebuildWidgets();
        }).bounds(left, y, colW2, bh).build());
        this.addRenderableWidget(Button.builder(Component.literal(mobTab ? "> Мобы <" : "Мобы"), b -> {
            this.mobTab = true;
            this.page = 0;
            this.rebuildWidgets();
        }).bounds(left + colW2 + gap, y, colW2, bh).build());

        // row 3: search line and dimension filter
        y += bh + gap;
        int dimW = Math.max(110, contentW / 3);
        EditBox box = new EditBox(this.font, left, y, contentW - dimW - gap, bh, Component.literal("Поиск"));
        box.setHint(Component.literal("Поиск по названию..."));
        box.setMaxLength(40);
        box.setValue(this.query);
        box.setResponder(text -> {
            this.query = text;
            this.page = 0;
            this.buildGrid();
        });
        this.addRenderableWidget(box);

        this.addRenderableWidget(Button.builder(Component.literal(DIM_NAMES[this.dim]), b -> {
            this.dim = (this.dim + 1) % DIM_NAMES.length;
            this.page = 0;
            this.rebuildWidgets();
        }).bounds(left + contentW - dimW, y, dimW, bh).build());

        // grid area
        y += bh + gap + 2;
        this.gridTop = y;
        this.gridCols = this.width >= 480 ? 3 : 2;
        this.gridColW = (contentW - gap * (this.gridCols - 1)) / this.gridCols;
        int bottomHeight = 2 * (bh + gap) + 4;
        this.gridRows = Math.max(1, (this.height - y - bottomHeight) / (bh + gap));

        // bottom rows: page arrows, clear + back
        int row2 = this.height - bh - 4;
        int row1 = row2 - bh - gap;
        int arrowW = Math.max(40, colW3 / 2);
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (this.page > 0) this.page--;
            this.buildGrid();
        }).bounds(left, row1, arrowW, bh).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            if (this.page < this.pageCount - 1) this.page++;
            this.buildGrid();
        }).bounds(left + contentW - arrowW, row1, arrowW, bh).build());

        this.addRenderableWidget(Button.builder(Component.literal("Очистить выбор"), b -> {
            Config.get().searchBlocks.clear();
            Config.get().searchMobs.clear();
            Config.save();
            this.rebuildWidgets();
        }).bounds(left, row2, colW2, bh).build());
        this.addRenderableWidget(Button.builder(Component.literal("Назад"), b -> this.onClose())
                .bounds(left + colW2 + gap, row2, colW2, bh).build());

        this.gridWidgets.clear();
        this.buildGrid();
    }

    /** (Re)creates the item buttons for the current page, search text and filters. */
    private void buildGrid() {
        Config cfg = Config.get();
        for (GuiEventListener widget : this.gridWidgets) {
            this.removeWidget(widget);
        }
        this.gridWidgets.clear();

        int bh = bh();
        int perPage = this.gridRows * this.gridCols;
        List<SearchCatalog.Item> items = SearchCatalog.items(this.mobTab, cfg.searchVersion, this.dim, this.query);
        this.pageCount = Math.max(1, (items.size() + perPage - 1) / perPage);
        if (this.page >= this.pageCount) this.page = this.pageCount - 1;

        Set<String> selected = this.mobTab ? cfg.searchMobs : cfg.searchBlocks;
        int start = this.page * perPage;
        for (int i = 0; i < perPage && start + i < items.size(); i++) {
            SearchCatalog.Item item = items.get(start + i);
            int cx = this.gridLeft + (i % this.gridCols) * (this.gridColW + this.gridGap);
            int cy = this.gridTop + (i / this.gridCols) * (bh + this.gridGap);
            Button button = Button.builder(itemLabel(item, selected), b -> {
                if (!selected.remove(item.id())) {
                    selected.add(item.id());
                }
                Config.save();
                b.setMessage(itemLabel(item, selected));
            }).bounds(cx, cy, this.gridColW, bh).build();
            this.gridWidgets.add(this.addRenderableWidget(button));
        }
    }

    private Component itemLabel(SearchCatalog.Item item, Set<String> selected) {
        return Component.literal((selected.contains(item.id()) ? "[+] " : "[ ] ") + item.name());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 6, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal("Только для одиночной игры: на серверах это может считаться читом"),
                this.width / 2, 17, 0xFFFFAA55);

        int bh = bh();
        int row1 = this.height - bh - 4 - bh - 4;
        Config cfg = Config.get();
        int count = cfg.searchBlocks.size() + cfg.searchMobs.size();
        graphics.centeredText(this.font,
                Component.literal("Страница " + (this.page + 1) + " / " + this.pageCount + "   Выбрано: " + count),
                this.width / 2, row1 + (bh - 8) / 2, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
