package com.magicstorage.client.ui;

import com.magicstorage.config.MagicStorageConfig;
import com.magicstorage.config.MagicStorageConfigManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Native Minecraft 26.3 live configuration screen for Magic Storage.
 */
public final class MagicStorageConfigScreen extends Screen {
    private static final int VALID_TEXT_COLOR = 0xFFE0E0E0;
    private static final int INVALID_TEXT_COLOR = 0xFFFF5555;
    private static final int COLUMN_WIDTH = 176;
    private static final int ROW_HEIGHT = 20;

    private final @Nullable Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private MagicStorageConfig working;

    private EditBox radiusBox;
    private EditBox colorBox;
    private Button saveButton;
    private boolean radiusValid = true;
    private boolean colorValid = true;

    public MagicStorageConfigScreen(@Nullable Screen parent) {
        super(Component.translatable("screen.magic_storage.config.title"));
        this.parent = parent;
        this.working = MagicStorageConfigManager.get().copy();
    }

    @Override
    protected void init() {
        layout.addTitleHeader(this.title, this.font);

        GridLayout grid = new GridLayout();
        grid.defaultCellSetting().paddingHorizontal(6).paddingBottom(6).alignVerticallyMiddle();
        GridLayout.RowHelper rows = grid.createRowHelper(2);

        // Row 1: Search Radius [1..32] | Highlight Color (#RRGGBB)
        LinearLayout radiusCell = LinearLayout.vertical().spacing(2);
        radiusCell.addChild(new StringWidget(
            COLUMN_WIDTH,
            10,
            Component.translatable("config.magic_storage.radius", MagicStorageConfig.MIN_RADIUS, MagicStorageConfig.MAX_RADIUS),
            this.font
        ));
        this.radiusBox = new EditBox(this.font, COLUMN_WIDTH, ROW_HEIGHT, Component.translatable("config.magic_storage.radius.narrate"));
        this.radiusBox.setValue(Integer.toString(working.radius));
        this.radiusBox.setTooltip(Tooltip.create(Component.translatable(
            "config.magic_storage.radius.tooltip",
            MagicStorageConfig.MIN_RADIUS,
            MagicStorageConfig.MAX_RADIUS
        )));
        this.radiusBox.setResponder(this::onRadiusChanged);
        radiusCell.addChild(this.radiusBox);
        rows.addChild(radiusCell);

        LinearLayout colorCell = LinearLayout.vertical().spacing(2);
        colorCell.addChild(new StringWidget(
            COLUMN_WIDTH,
            10,
            Component.translatable("config.magic_storage.highlight_color"),
            this.font
        ));
        this.colorBox = new EditBox(this.font, COLUMN_WIDTH, ROW_HEIGHT, Component.translatable("config.magic_storage.highlight_color.narrate"));
        this.colorBox.setMaxLength(7);
        this.colorBox.setValue("#" + working.formatHighlightColorHex());
        this.colorBox.setTooltip(Tooltip.create(Component.translatable("config.magic_storage.highlight_color.tooltip")));
        this.colorBox.setResponder(this::onColorChanged);
        colorCell.addChild(this.colorBox);
        rows.addChild(colorCell);

        // Row 2: Protect Hotbar | Highlight Nearby Chests
        rows.addChild(CycleButton.onOffBuilder(working.excludeHotbar)
            .withTooltip(val -> Tooltip.create(Component.translatable("config.magic_storage.exclude_hotbar.tooltip")))
            .create(0, 0, COLUMN_WIDTH, ROW_HEIGHT, Component.translatable("config.magic_storage.exclude_hotbar"),
                (btn, value) -> working.excludeHotbar = value));

        rows.addChild(CycleButton.onOffBuilder(working.highlightEnabled)
            .withTooltip(val -> Tooltip.create(Component.translatable("config.magic_storage.highlight_enabled.tooltip")))
            .create(0, 0, COLUMN_WIDTH, ROW_HEIGHT, Component.translatable("config.magic_storage.highlight_enabled.short"),
                (btn, value) -> working.highlightEnabled = value));

        // Row 3: Feedback Sound | Copper Chests
        rows.addChild(CycleButton.onOffBuilder(working.playFeedbackSound)
            .withTooltip(val -> Tooltip.create(Component.translatable("config.magic_storage.play_sound.tooltip")))
            .create(0, 0, COLUMN_WIDTH, ROW_HEIGHT, Component.translatable("config.magic_storage.play_sound"),
                (btn, value) -> working.playFeedbackSound = value));

        rows.addChild(CycleButton.onOffBuilder(working.enableCopperChests)
            .withTooltip(val -> Tooltip.create(Component.translatable("config.magic_storage.enable_copper_chests.tooltip")))
            .create(0, 0, COLUMN_WIDTH, ROW_HEIGHT, Component.translatable("config.magic_storage.enable_copper_chests"),
                (btn, value) -> working.enableCopperChests = value));

        // Row 4: Barrels | Shulker Boxes
        rows.addChild(CycleButton.onOffBuilder(working.enableBarrels)
            .withTooltip(val -> Tooltip.create(Component.translatable("config.magic_storage.enable_barrels.tooltip")))
            .create(0, 0, COLUMN_WIDTH, ROW_HEIGHT, Component.translatable("config.magic_storage.enable_barrels"),
                (btn, value) -> working.enableBarrels = value));

        rows.addChild(CycleButton.onOffBuilder(working.enableShulkerBoxes)
            .withTooltip(val -> Tooltip.create(Component.translatable("config.magic_storage.enable_shulker_boxes.tooltip")))
            .create(0, 0, COLUMN_WIDTH, ROW_HEIGHT, Component.translatable("config.magic_storage.enable_shulker_boxes"),
                (btn, value) -> working.enableShulkerBoxes = value));

        layout.addToContents(grid);

        LinearLayout footer = LinearLayout.horizontal().spacing(8);
        this.saveButton = footer.addChild(Button.builder(Component.translatable("gui.magic_storage.save"), btn -> {
            MagicStorageConfigManager.updateAndSave(working);
            onClose();
        }).width(100).build());

        footer.addChild(Button.builder(Component.translatable("gui.magic_storage.reset"), btn -> {
            this.working = MagicStorageConfig.defaults();
            rebuildWidgets();
        }).width(100).build());

        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, btn -> onClose()).width(100).build());
        layout.addToFooter(footer);

        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
        validateAll();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    private void onRadiusChanged(String raw) {
        try {
            int parsed = Integer.parseInt(raw.trim());
            if (parsed >= MagicStorageConfig.MIN_RADIUS && parsed <= MagicStorageConfig.MAX_RADIUS) {
                working.radius = parsed;
                radiusValid = true;
                radiusBox.setTextColor(VALID_TEXT_COLOR);
            } else {
                radiusValid = false;
                radiusBox.setTextColor(INVALID_TEXT_COLOR);
            }
        } catch (NumberFormatException ignored) {
            radiusValid = false;
            radiusBox.setTextColor(INVALID_TEXT_COLOR);
        }
        updateSaveButtonState();
    }

    private void onColorChanged(String raw) {
        Integer parsed = MagicStorageConfig.parseHexRgb(raw);
        if (parsed != null) {
            working.highlightColorRgb = parsed;
            colorValid = true;
            colorBox.setTextColor(VALID_TEXT_COLOR);
        } else {
            colorValid = false;
            colorBox.setTextColor(INVALID_TEXT_COLOR);
        }
        updateSaveButtonState();
    }

    private void validateAll() {
        onRadiusChanged(radiusBox.getValue());
        onColorChanged(colorBox.getValue());
    }

    private void updateSaveButtonState() {
        if (saveButton != null) {
            saveButton.active = radiusValid && colorValid;
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
