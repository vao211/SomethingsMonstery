package vao.somethings.client.config;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import vao.somethings.config.ConfigManager;
import vao.somethings.config.ModConfig;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

public class MonsteryConfigScreen extends Screen {
    private enum Tab {
        GENERAL("General"),
        MOB_LISTS("Mob Lists"),
        ABILITIES("Abilities (15)");

        private final String label;

        Tab(String label) {
            this.label = label;
        }
    }

    private final Screen parent;
    private ModConfig draft;
    private Tab currentTab = Tab.GENERAL;
    private ConfigListWidget listWidget;

    public MonsteryConfigScreen(Screen parent) {
        super(Text.literal("SomethingsMonstery Config"));
        this.parent = parent;
        this.draft = ConfigManager.get().copy();
        this.draft.rebuildCaches();
    }

    @Override
    protected void init() {
        int tabWidth = 104;
        int tabGap = 6;
        int totalTabWidth = tabWidth * 3 + tabGap * 2;
        int tabStartX = (this.width - totalTabWidth) / 2;

        for (int i = 0; i < Tab.values().length; i++) {
            Tab tab = Tab.values()[i];
            ButtonWidget tabBtn = ButtonWidget.builder(Text.literal(tab.label), btn -> {
                this.currentTab = tab;
                clearAndInit();
            }).dimensions(tabStartX + i * (tabWidth + tabGap), 24, tabWidth, 20).build();
            tabBtn.active = (tab != this.currentTab);
            this.addDrawableChild(tabBtn);
        }

        int listTop = 50;
        int listBottom = this.height - 34;
        this.listWidget = new ConfigListWidget(this.client, this.width, listBottom - listTop, listTop, 26);
        populateTab();
        this.addDrawableChild(this.listWidget);

        int bottomY = this.height - 26;
        int btnWidth = 100;
        int gap = 8;
        int totalBottom = btnWidth * 3 + gap * 2;
        int startX = (this.width - totalBottom) / 2;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset Defaults"), btn -> {
            this.draft = new ModConfig();
            this.draft.rebuildCaches();
            clearAndInit();
        }).dimensions(startX, bottomY, btnWidth, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), btn -> close())
                .dimensions(startX + btnWidth + gap, bottomY, btnWidth, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Save & Done"), btn -> {
            ConfigManager.set(this.draft);
            ConfigManager.save();
            close();
        }).dimensions(startX + (btnWidth + gap) * 2, bottomY, btnWidth, 20).build());
    }

    private void populateTab() {
        switch (currentTab) {
            case GENERAL -> populateGeneralTab();
            case MOB_LISTS -> populateMobListsTab();
            case ABILITIES -> populateAbilitiesTab();
        }
    }

    private void populateGeneralTab() {
        addHeader("Activation Timing");
        addDouble("Activation Delay (Minutes)", () -> draft.activationDelayMinutes, v -> draft.activationDelayMinutes = Math.max(0.0, v));

        addHeader("Spawn Rates (0.0 - 1.0)");
        addDouble("Elite Spawn Rate", () -> draft.eliteSpawnRate, v -> draft.eliteSpawnRate = clamp01(v));
        addDouble("Ultra Spawn Rate", () -> draft.ultraSpawnRate, v -> draft.ultraSpawnRate = clamp01(v));
        addDouble("Eldritch Spawn Rate", () -> draft.eldritchSpawnRate, v -> draft.eldritchSpawnRate = clamp01(v));

        addHeader("Health Multipliers (Applied Late)");
        addDouble("Elite Health Multiplier", () -> draft.eliteHealthMultiplier, v -> draft.eliteHealthMultiplier = Math.max(1.0, v));
        addDouble("Ultra Health Multiplier", () -> draft.ultraHealthMultiplier, v -> draft.ultraHealthMultiplier = Math.max(1.0, v));
        addDouble("Eldritch Health Multiplier", () -> draft.eldritchHealthMultiplier, v -> draft.eldritchHealthMultiplier = Math.max(1.0, v));

        addHeader("XP Multipliers");
        addInt("Elite XP Multiplier", () -> draft.eliteXpMultiplier, v -> draft.eliteXpMultiplier = Math.max(1, v));
        addInt("Ultra XP Multiplier", () -> draft.ultraXpMultiplier, v -> draft.ultraXpMultiplier = Math.max(1, v));
        addInt("Eldritch XP Multiplier", () -> draft.eldritchXpMultiplier, v -> draft.eldritchXpMultiplier = Math.max(1, v));

        addHeader("Ability Counts (Min / Max)");
        addInt("Elite Min Modifiers", () -> draft.eliteMinModifiers, v -> draft.eliteMinModifiers = Math.max(0, v));
        addInt("Elite Max Modifiers", () -> draft.eliteMaxModifiers, v -> draft.eliteMaxModifiers = Math.max(0, v));
        addInt("Ultra Min Modifiers", () -> draft.ultraMinModifiers, v -> draft.ultraMinModifiers = Math.max(0, v));
        addInt("Ultra Max Modifiers", () -> draft.ultraMaxModifiers, v -> draft.ultraMaxModifiers = Math.max(0, v));
        addInt("Eldritch Min Modifiers", () -> draft.eldritchMinModifiers, v -> draft.eldritchMinModifiers = Math.max(0, v));
        addInt("Eldritch Max Modifiers", () -> draft.eldritchMaxModifiers, v -> draft.eldritchMaxModifiers = Math.max(0, v));

        addHeader("Display & Loot Options");
        addBool("Enhance Hostile Mobs", () -> draft.enhanceHostileMobs, v -> draft.enhanceHostileMobs = v);
        addBool("Enhance Neutral Mobs", () -> draft.enhanceNeutralMobs, v -> draft.enhanceNeutralMobs = v);
        addBool("Ignore Named Mobs", () -> draft.ignoreNamedMobs, v -> draft.ignoreNamedMobs = v);
        addBool("Turn Off Titles", () -> draft.turnOffTitles, v -> draft.turnOffTitles = v);
        addBool("Generic Titles (Rank Only)", () -> draft.genericTitles, v -> draft.genericTitles = v);
        addBool("Turn Off Boss Bars", () -> draft.turnOffBossBars, v -> draft.turnOffBossBars = v);
        addBool("Crosshair Boss Bars", () -> draft.crosshairBossBars, v -> draft.crosshairBossBars = v);
        addBool("Glowing After Damaged", () -> draft.turnOnGlowingMobs, v -> draft.turnOnGlowingMobs = v);
        addBool("Distant Visible Name Tags", () -> draft.distantVisibleNameTags, v -> draft.distantVisibleNameTags = v);
        addBool("Disable Bonus Loot", () -> draft.disableLootDrops, v -> draft.disableLootDrops = v);
        addBool("Loot Only If Killed By Player", () -> draft.onlyDropLootIfKilledByPlayers, v -> draft.onlyDropLootIfKilledByPlayers = v);
        addBool("Combined Lower-Tier Loot", () -> draft.combinedLootDrop, v -> draft.combinedLootDrop = v);
    }

    private void populateMobListsTab() {
        addHeader("Whitelist (Unaffected Mobs)");
        addAction(
                "Whitelist (" + draft.whitelist.size() + " mobs)",
                "Edit Whitelist",
                () -> {
                    if (this.client != null) {
                        this.client.setScreen(new MobListSelectorScreen(
                                this,
                                Text.literal("Whitelist (Excluded Mobs)"),
                                draft.whitelist,
                                MobListSelectorScreen.FilterMode.HOSTILE,
                                updated -> {
                                    draft.whitelist = updated;
                                    draft.rebuildCaches();
                                }
                        ));
                    }
                }
        );

        addHeader("Addition List (Non-Hostile Mobs Allowed)");
        addAction(
                "Addition List (" + draft.additionList.size() + " mobs)",
                "Edit Addition List",
                () -> {
                    if (this.client != null) {
                        this.client.setScreen(new MobListSelectorScreen(
                                this,
                                Text.literal("Addition List (Non-Hostile Mobs)"),
                                draft.additionList,
                                MobListSelectorScreen.FilterMode.NON_HOSTILE,
                                updated -> {
                                    draft.additionList = updated;
                                    draft.rebuildCaches();
                                }
                        ));
                    }
                }
        );
    }

    private void populateAbilitiesTab() {
        addHeader("Alchemist (Splash Potions)");
        addBool("Enabled", () -> !draft.alchemist.disabled, v -> draft.alchemist.disabled = !v);
        addLong("Cooldown (ticks)", () -> draft.alchemist.cooldown, v -> draft.alchemist.cooldown = Math.max(1, v));
        addBool("Use Strong Harming", () -> draft.alchemist.useStrongHarming, v -> draft.alchemist.useStrongHarming = v);
        addBool("Use Strong Healing", () -> draft.alchemist.useStrongHealing, v -> draft.alchemist.useStrongHealing = v);

        addHeader("Berserk (Strength + 2x Damage Taken)");
        addBool("Enabled", () -> !draft.berserk.disabled, v -> draft.berserk.disabled = !v);
        addInt("Strength Amplifier", () -> draft.berserk.amplifier, v -> draft.berserk.amplifier = Math.max(0, v));

        addHeader("Burning (Ignite Target)");
        addBool("Enabled", () -> !draft.burning.disabled, v -> draft.burning.disabled = !v);
        addLong("Cooldown (ticks)", () -> draft.burning.cooldown, v -> draft.burning.cooldown = Math.max(1, v));
        addInt("Fire Duration (seconds)", () -> draft.burning.fireDuration, v -> draft.burning.fireDuration = Math.max(1, v));

        addHeader("Deflector (Reflect Projectiles)");
        addBool("Enabled", () -> !draft.deflector.disabled, v -> draft.deflector.disabled = !v);

        addHeader("Drowning (Drown Target)");
        addBool("Enabled", () -> !draft.drowning.disabled, v -> draft.drowning.disabled = !v);
        addDouble("Drowning Damage / tick", () -> draft.drowning.drowningDamage, v -> draft.drowning.drowningDamage = (float) Math.max(0.0, v));
        addInt("Water Breathing On Hit (ticks)", () -> draft.drowning.waterBreathingDuration, v -> draft.drowning.waterBreathingDuration = Math.max(0, v));

        addHeader("Lethargic (Slowness)");
        addBool("Enabled", () -> !draft.lethargic.disabled, v -> draft.lethargic.disabled = !v);
        addLong("Cooldown (ticks)", () -> draft.lethargic.cooldown, v -> draft.lethargic.cooldown = Math.max(1, v));
        addInt("Duration (ticks)", () -> draft.lethargic.duration, v -> draft.lethargic.duration = Math.max(1, v));
        addInt("Amplifier", () -> draft.lethargic.amplifier, v -> draft.lethargic.amplifier = Math.max(0, v));

        addHeader("Lifesteal (Heal On Hit)");
        addBool("Enabled", () -> !draft.lifesteal.disabled, v -> draft.lifesteal.disabled = !v);
        addDouble("Heal Proportion", () -> draft.lifesteal.lifestealHealProportion, v -> draft.lifesteal.lifestealHealProportion = Math.max(0.0, v));

        addHeader("Regenerating (Passive Heal)");
        addBool("Enabled", () -> !draft.regenerating.disabled, v -> draft.regenerating.disabled = !v);
        addDouble("Heal Amount / tick", () -> draft.regenerating.healAmount, v -> draft.regenerating.healAmount = (float) Math.max(0.0, v));

        addHeader("Resistant (Damage Resistance)");
        addBool("Enabled", () -> !draft.resistant.disabled, v -> draft.resistant.disabled = !v);
        addInt("Resistance Amplifier", () -> draft.resistant.amplifier, v -> draft.resistant.amplifier = Math.max(0, v));

        addHeader("Rust (Armor Durability Damage)");
        addBool("Enabled", () -> !draft.rust.disabled, v -> draft.rust.disabled = !v);
        addInt("Equipment Damage", () -> draft.rust.equipmentDamage, v -> draft.rust.equipmentDamage = Math.max(0, v));

        addHeader("Speedster (Permanent Speed)");
        addBool("Enabled", () -> !draft.speedster.disabled, v -> draft.speedster.disabled = !v);
        addInt("Speed Amplifier", () -> draft.speedster.amplifier, v -> draft.speedster.amplifier = Math.max(0, v));

        addHeader("Sprinter (Burst Speed)");
        addBool("Enabled", () -> !draft.sprinter.disabled, v -> draft.sprinter.disabled = !v);
        addLong("Cooldown (ticks)", () -> draft.sprinter.cooldown, v -> draft.sprinter.cooldown = Math.max(1, v));
        addInt("Duration (ticks)", () -> draft.sprinter.duration, v -> draft.sprinter.duration = Math.max(1, v));
        addInt("Speed Amplifier", () -> draft.sprinter.amplifier, v -> draft.sprinter.amplifier = Math.max(0, v));

        addHeader("Starving (Hunger)");
        addBool("Enabled", () -> !draft.starving.disabled, v -> draft.starving.disabled = !v);
        addLong("Cooldown (ticks)", () -> draft.starving.cooldown, v -> draft.starving.cooldown = Math.max(1, v));
        addInt("Duration (ticks)", () -> draft.starving.duration, v -> draft.starving.duration = Math.max(1, v));
        addInt("Amplifier", () -> draft.starving.amplifier, v -> draft.starving.amplifier = Math.max(0, v));

        addHeader("Undying (Totem Revive at 50% HP)");
        addBool("Enabled", () -> !draft.undying.disabled, v -> draft.undying.disabled = !v);
        addInt("Regen Duration (ticks)", () -> draft.undying.regenerationDuration, v -> draft.undying.regenerationDuration = Math.max(0, v));
        addInt("Absorption Duration (ticks)", () -> draft.undying.absorptionDuration, v -> draft.undying.absorptionDuration = Math.max(0, v));

        addHeader("Withering (Wither Attacker On Hit)");
        addBool("Enabled", () -> !draft.withering.disabled, v -> draft.withering.disabled = !v);
        addInt("Duration (ticks)", () -> draft.withering.duration, v -> draft.withering.duration = Math.max(1, v));
        addInt("Amplifier", () -> draft.withering.amplifier, v -> draft.withering.amplifier = Math.max(0, v));
    }

    private static double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private void addHeader(String title) {
        listWidget.addConfigEntry(new HeaderEntry(title));
    }

    private void addBool(String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        listWidget.addConfigEntry(new BooleanEntry(label, getter, setter));
    }

    private void addInt(String label, IntSupplier getter, IntConsumer setter) {
        listWidget.addConfigEntry(new NumberEntry(label, String.valueOf(getter.getAsInt()), s -> {
            try {
                setter.accept(Integer.parseInt(s.trim()));
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }));
    }

    private void addLong(String label, LongSupplier getter, LongConsumer setter) {
        listWidget.addConfigEntry(new NumberEntry(label, String.valueOf(getter.getAsLong()), s -> {
            try {
                setter.accept(Long.parseLong(s.trim()));
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }));
    }

    private void addDouble(String label, DoubleSupplier getter, DoubleConsumer setter) {
        listWidget.addConfigEntry(new NumberEntry(label, String.valueOf(getter.getAsDouble()), s -> {
            try {
                setter.accept(Double.parseDouble(s.trim()));
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }));
    }

    private void addAction(String label, String buttonText, Runnable action) {
        listWidget.addConfigEntry(new ActionEntry(label, buttonText, action));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 8, 0xFFFFFF);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private static class ConfigListWidget extends ElementListWidget<ConfigEntry> {
        public ConfigListWidget(MinecraftClient client, int width, int height, int y, int itemHeight) {
            super(client, width, height, y, itemHeight);
        }

        public void addConfigEntry(ConfigEntry entry) {
            this.addEntry(entry);
        }

        @Override
        public int getRowWidth() {
            return Math.min(340, this.width - 32);
        }
    }

    private abstract static class ConfigEntry extends ElementListWidget.Entry<ConfigEntry> {
    }

    private class HeaderEntry extends ConfigEntry {
        private final Text text;

        public HeaderEntry(String title) {
            this.text = Text.literal(title).formatted(Formatting.GOLD, Formatting.BOLD);
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
                           int mouseX, int mouseY, boolean hovered, float tickDelta) {
            context.drawTextWithShadow(textRenderer, text, x + 2, y + 8, 0xFFAA00);
        }

        @Override
        public List<? extends Element> children() {
            return List.of();
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return List.of();
        }
    }

    private class BooleanEntry extends ConfigEntry {
        private final String label;
        private final ButtonWidget button;

        public BooleanEntry(String label, BooleanSupplier getter, Consumer<Boolean> setter) {
            this.label = label;
            this.button = ButtonWidget.builder(formatBool(getter.getAsBoolean()), btn -> {
                boolean next = !getter.getAsBoolean();
                setter.accept(next);
                btn.setMessage(formatBool(next));
            }).dimensions(0, 0, 72, 20).build();
        }

        private Text formatBool(boolean value) {
            return value
                    ? Text.literal("ON").formatted(Formatting.GREEN)
                    : Text.literal("OFF").formatted(Formatting.RED);
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
                           int mouseX, int mouseY, boolean hovered, float tickDelta) {
            context.drawTextWithShadow(textRenderer, label, x + 4, y + 6, 0xFFFFFF);
            button.setX(x + entryWidth - button.getWidth() - 4);
            button.setY(y + 2);
            button.render(context, mouseX, mouseY, tickDelta);
        }

        @Override
        public List<? extends Element> children() {
            return List.of(button);
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return List.of(button);
        }
    }

    private interface StringParser {
        boolean parse(String value);
    }

    private class NumberEntry extends ConfigEntry {
        private final String label;
        private final TextFieldWidget field;

        public NumberEntry(String label, String initialValue, StringParser parser) {
            this.label = label;
            this.field = new TextFieldWidget(textRenderer, 0, 0, 84, 18, Text.literal(label));
            this.field.setText(initialValue);
            this.field.setChangedListener(text -> {
                boolean valid = parser.parse(text);
                this.field.setEditableColor(valid ? 0xE0E0E0 : 0xFF5555);
            });
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
                           int mouseX, int mouseY, boolean hovered, float tickDelta) {
            context.drawTextWithShadow(textRenderer, label, x + 4, y + 6, 0xFFFFFF);
            field.setX(x + entryWidth - field.getWidth() - 4);
            field.setY(y + 3);
            field.render(context, mouseX, mouseY, tickDelta);
        }

        @Override
        public List<? extends Element> children() {
            return List.of(field);
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return List.of(field);
        }
    }

    private class ActionEntry extends ConfigEntry {
        private final String label;
        private final ButtonWidget button;

        public ActionEntry(String label, String buttonText, Runnable action) {
            this.label = label;
            this.button = ButtonWidget.builder(Text.literal(buttonText), btn -> action.run())
                    .dimensions(0, 0, 120, 20).build();
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
                           int mouseX, int mouseY, boolean hovered, float tickDelta) {
            context.drawTextWithShadow(textRenderer, label, x + 4, y + 6, 0xFFFFFF);
            button.setX(x + entryWidth - button.getWidth() - 4);
            button.setY(y + 2);
            button.render(context, mouseX, mouseY, tickDelta);
        }

        @Override
        public List<? extends Element> children() {
            return List.of(button);
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return List.of(button);
        }
    }
}
