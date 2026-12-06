package vao.somethings.client.config;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

public class MobListSelectorScreen extends Screen {
    public enum FilterMode {
        ALL("All Mobs"),
        HOSTILE("Hostile"),
        NON_HOSTILE("Non-Hostile"),
        SELECTED("Selected");

        private final String label;

        FilterMode(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public FilterMode next() {
            FilterMode[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }

    private record MobInfo(String id, String displayName, boolean hostile) {
    }

    private final Screen parent;
    private final Set<String> selectedIds;
    private final Consumer<List<String>> onConfirm;
    private final List<MobInfo> allMobs;
    private FilterMode filterMode;

    private TextFieldWidget searchField;
    private ButtonWidget filterButton;
    private ButtonWidget selectVisibleButton;
    private ButtonWidget doneButton;
    private MobEntryListWidget listWidget;

    public MobListSelectorScreen(
            Screen parent,
            Text title,
            List<String> initialSelection,
            FilterMode defaultFilter,
            Consumer<List<String>> onConfirm
    ) {
        super(title);
        this.parent = parent;
        this.selectedIds = new LinkedHashSet<>(initialSelection);
        this.filterMode = defaultFilter;
        this.onConfirm = onConfirm;
        this.allMobs = collectLivingMobTypes();
    }

    private static List<MobInfo> collectLivingMobTypes() {
        List<MobInfo> result = new ArrayList<>();
        for (EntityType<?> type : Registries.ENTITY_TYPE) {
            if (type == EntityType.PLAYER || type == EntityType.ARMOR_STAND) {
                continue;
            }
            if (!DefaultAttributeRegistry.hasDefinitionFor(type)) {
                continue;
            }
            Identifier id = Registries.ENTITY_TYPE.getId(type);
            String name = type.getName().getString();
            boolean hostile = type.getSpawnGroup() == SpawnGroup.MONSTER;
            result.add(new MobInfo(id.toString(), name, hostile));
        }
        result.sort(Comparator.comparing(MobInfo::displayName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(MobInfo::id));
        return result;
    }

    @Override
    protected void init() {
        int topY = 28;
        int controlsWidth = Math.min(340, this.width - 24);
        int leftX = (this.width - controlsWidth) / 2;

        int filterWidth = 100;
        int searchWidth = controlsWidth - filterWidth - 6;

        String prevQuery = this.searchField != null ? this.searchField.getText() : "";
        this.searchField = new TextFieldWidget(
                this.textRenderer,
                leftX,
                topY,
                searchWidth,
                20,
                Text.literal("Search mobs...")
        );
        this.searchField.setPlaceholder(Text.literal("Search name or id (e.g. zombie, modid:)").formatted(Formatting.DARK_GRAY));
        this.searchField.setText(prevQuery);
        this.searchField.setChangedListener(text -> refreshList());
        this.addDrawableChild(this.searchField);

        this.filterButton = ButtonWidget.builder(getFilterLabel(), btn -> {
            this.filterMode = this.filterMode.next();
            btn.setMessage(getFilterLabel());
            refreshList();
        }).dimensions(leftX + searchWidth + 6, topY, filterWidth, 20).build();
        this.addDrawableChild(this.filterButton);

        int listTop = 56;
        int listBottom = this.height - 36;
        this.listWidget = new MobEntryListWidget(this.client, this.width, listBottom - listTop, listTop, 24);
        this.addDrawableChild(this.listWidget);

        int bottomY = this.height - 28;
        int btnWidth = 96;
        int gap = 6;
        int totalBottomWidth = btnWidth * 3 + gap * 2;
        int bottomStartX = (this.width - totalBottomWidth) / 2;

        this.selectVisibleButton = ButtonWidget.builder(Text.literal("Select Visible"), btn -> {
            for (MobInfo info : getFilteredMobs()) {
                selectedIds.add(info.id());
            }
            refreshList();
        }).dimensions(bottomStartX, bottomY, btnWidth, 20).build();
        this.addDrawableChild(this.selectVisibleButton);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Clear All"), btn -> {
            selectedIds.clear();
            refreshList();
        }).dimensions(bottomStartX + btnWidth + gap, bottomY, btnWidth, 20).build());

        this.doneButton = ButtonWidget.builder(Text.literal("Done (" + selectedIds.size() + ")"), btn -> {
            onConfirm.accept(new ArrayList<>(selectedIds));
            close();
        }).dimensions(bottomStartX + (btnWidth + gap) * 2, bottomY, btnWidth, 20).build();
        this.addDrawableChild(this.doneButton);

        refreshList();
        setInitialFocus(this.searchField);
    }

    private Text getFilterLabel() {
        return Text.literal("Filter: " + filterMode.getLabel());
    }

    private List<MobInfo> getFilteredMobs() {
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<MobInfo> filtered = new ArrayList<>();
        for (MobInfo info : allMobs) {
            boolean matchesFilter = switch (filterMode) {
                case ALL -> true;
                case HOSTILE -> info.hostile();
                case NON_HOSTILE -> !info.hostile();
                case SELECTED -> selectedIds.contains(info.id());
            };
            if (!matchesFilter) {
                continue;
            }
            if (!query.isEmpty()) {
                String nameLower = info.displayName().toLowerCase(Locale.ROOT);
                String idLower = info.id().toLowerCase(Locale.ROOT);
                if (!nameLower.contains(query) && !idLower.contains(query)) {
                    continue;
                }
            }
            filtered.add(info);
        }
        return filtered;
    }

    private void refreshList() {
        if (this.listWidget == null) return;
        this.listWidget.clearMobEntries();
        for (MobInfo info : getFilteredMobs()) {
            this.listWidget.addMobEntry(new MobEntry(info));
        }
        this.listWidget.setScrollAmount(0);
        updateDoneLabel();
    }

    private void updateDoneLabel() {
        if (this.doneButton != null) {
            this.doneButton.setMessage(Text.literal("Done (" + selectedIds.size() + ")"));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(this.title.getString() + " — Selected: " + selectedIds.size()),
                this.width / 2,
                10,
                0xFFFFFF
        );
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private class MobEntryListWidget extends ElementListWidget<MobEntry> {
        public MobEntryListWidget(MinecraftClient client, int width, int height, int y, int itemHeight) {
            super(client, width, height, y, itemHeight);
        }

        public void clearMobEntries() {
            this.clearEntries();
        }

        public void addMobEntry(MobEntry entry) {
            this.addEntry(entry);
        }

        @Override
        public int getRowWidth() {
            return Math.min(340, this.width - 32);
        }
    }

    private class MobEntry extends ElementListWidget.Entry<MobEntry> {
        private final MobInfo info;
        private final ButtonWidget toggleButton;

        public MobEntry(MobInfo info) {
            this.info = info;
            this.toggleButton = ButtonWidget.builder(getButtonText(), btn -> {
                if (selectedIds.contains(info.id())) {
                    selectedIds.remove(info.id());
                } else {
                    selectedIds.add(info.id());
                }
                btn.setMessage(getButtonText());
                updateDoneLabel();
                if (filterMode == FilterMode.SELECTED) {
                    refreshList();
                }
            }).dimensions(0, 0, 52, 18).build();
        }

        private Text getButtonText() {
            return selectedIds.contains(info.id())
                    ? Text.literal("[✓]").formatted(Formatting.GREEN)
                    : Text.literal("[ ]").formatted(Formatting.GRAY);
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
                           int mouseX, int mouseY, boolean hovered, float tickDelta) {
            boolean selected = selectedIds.contains(info.id());
            if (selected) {
                context.fill(x, y, x + entryWidth, y + entryHeight - 2, 0x3322AA44);
            } else if (hovered) {
                context.fill(x, y, x + entryWidth, y + entryHeight - 2, 0x22FFFFFF);
            }

            this.toggleButton.setX(x + 2);
            this.toggleButton.setY(y + 2);
            this.toggleButton.render(context, mouseX, mouseY, tickDelta);

            int textX = x + 60;
            int nameColor = selected ? 0x55FF55 : 0xFFFFFF;
            context.drawTextWithShadow(textRenderer, info.displayName(), textX, y + 2, nameColor);
            context.drawTextWithShadow(textRenderer, Text.literal(info.id()).formatted(Formatting.GRAY), textX, y + 12, 0xAAAAAA);

            Text badge = info.hostile()
                    ? Text.literal("Hostile").formatted(Formatting.RED)
                    : Text.literal("Passive/Other").formatted(Formatting.AQUA);
            int badgeWidth = textRenderer.getWidth(badge);
            context.drawTextWithShadow(textRenderer, badge, x + entryWidth - badgeWidth - 6, y + 6, 0xFFFFFF);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (this.toggleButton.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
            if (button == 0) {
                this.toggleButton.onPress();
                return true;
            }
            return false;
        }

        @Override
        public List<? extends Element> children() {
            return List.of(this.toggleButton);
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return List.of(this.toggleButton);
        }
    }
}
