package kaptainwutax.seedcrackerX.search;

import kaptainwutax.seedcrackerX.config.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Set;

/**
 * Menu for choosing which blocks and mobs get highlighted. Big buttons, paged list, version filter.
 */
public class SearchScreen extends Screen {

    private final Screen parent;
    private boolean mobTab = false;
    private int page = 0;
    private int pageCount = 1;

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
        int contentW = Math.min(this.width - 12, 480);
        int left = this.width / 2 - contentW / 2;

        // top row: version, on/off, radius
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

        // tabs
        y += bh + gap;
        int colW2 = (contentW - gap) / 2;
        Button blocksTab = this.addRenderableWidget(Button.builder(Component.literal(mobTab ? "Блоки" : "> Блоки <"), b -> {
            this.mobTab = false;
            this.page = 0;
            this.rebuildWidgets();
        }).bounds(left, y, colW2, bh).build());
        Button mobsTab = this.addRenderableWidget(Button.builder(Component.literal(mobTab ? "> Мобы <" : "Мобы"), b -> {
            this.mobTab = true;
            this.page = 0;
            this.rebuildWidgets();
        }).bounds(left + colW2 + gap, y, colW2, bh).build());

        // item grid
        y += bh + gap + 2;
        int bottomRows = 2;
        int bottomHeight = bottomRows * (bh + gap) + 4;
        int cols = this.width >= 480 ? 3 : 2;
        int colW = (contentW - gap * (cols - 1)) / cols;
        int rows = Math.max(1, (this.height - y - bottomHeight) / (bh + gap));
        int perPage = rows * cols;

        List<SearchCatalog.Item> items = SearchCatalog.items(mobTab, cfg.searchVersion);
        this.pageCount = Math.max(1, (items.size() + perPage - 1) / perPage);
        if (this.page >= this.pageCount) this.page = this.pageCount - 1;

        Set<String> selected = mobTab ? cfg.searchMobs : cfg.searchBlocks;
        int start = this.page * perPage;
        for (int i = 0; i < perPage && start + i < items.size(); i++) {
            SearchCatalog.Item item = items.get(start + i);
            int cx = left + (i % cols) * (colW + gap);
            int cy = y + (i / cols) * (bh + gap);
            this.addRenderableWidget(Button.builder(itemLabel(item, selected), b -> {
                if (!selected.remove(item.id())) {
                    selected.add(item.id());
                }
                Config.save();
                b.setMessage(itemLabel(item, selected));
            }).bounds(cx, cy, colW, bh).build());
        }

        // bottom rows: pages, clear + back
        int row2 = this.height - bh - 4;
        int row1 = row2 - bh - gap;
        int arrowW = Math.max(40, colW3 / 2);
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (this.page > 0) this.page--;
            this.rebuildWidgets();
        }).bounds(left, row1, arrowW, bh).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            if (this.page < this.pageCount - 1) this.page++;
            this.rebuildWidgets();
        }).bounds(left + contentW - arrowW, row1, arrowW, bh).build());

        this.addRenderableWidget(Button.builder(Component.literal("Очистить выбор"), b -> {
            Config.get().searchBlocks.clear();
            Config.get().searchMobs.clear();
            Config.save();
            this.rebuildWidgets();
        }).bounds(left, row2, colW2, bh).build());
        this.addRenderableWidget(Button.builder(Component.literal("Назад"), b -> this.onClose())
                .bounds(left + colW2 + gap, row2, colW2, bh).build());
    }

    private Component itemLabel(SearchCatalog.Item item, Set<String> selected) {
        return Component.literal((selected.contains(item.id()) ? "[+] " : "[ ] ") + item.name());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 6, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal("Только для одиночной игры: на серверах это может считаться читом"),
                this.width / 2, 17, 0xFFFFAA55);

        int bh = bh();
        int row1 = this.height - bh - 4 - bh - 4;
        graphics.drawCenteredString(this.font,
                Component.literal("Страница " + (this.page + 1) + " / " + this.pageCount),
                this.width / 2, row1 + (bh - 8) / 2, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
