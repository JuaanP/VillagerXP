package com.juaanp.villagerxp.client;

import com.juaanp.villagerxp.Constants;
import com.juaanp.villagerxp.config.CommonConfig;
import com.juaanp.villagerxp.config.ConfigHelper;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import static com.juaanp.villagerxp.Constants.*;

public class ConfigScreenBase extends OptionsSubScreen {
    private static final Component TITLE = Component.translatable("villagerxp.config.title");
    private static final Component RESET = Component.translatable("villagerxp.config.reset");
    private static final Component ORBS_CATEGORY = Component.translatable("villagerxp.config.category.orbs");
    private static final Component BOTTLES_CATEGORY = Component.translatable("villagerxp.config.category.bottles");

    protected Button resetButton;
    protected Button doneButton;

    public ConfigScreenBase(Screen lastScreen, Options options) {
        super(lastScreen, options, TITLE);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        setResetButtonState(isAnyNonDefault());
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    protected void setResetButtonState(boolean state) {
        if (resetButton != null) {
            resetButton.active = state;
        }
    }

    protected boolean isAnyNonDefault() {
        return getXpAmount() != CommonConfig.getDefaultXpAmount() ||
                getXpBottlesEnabled() != CommonConfig.getDefaultXpBottlesEnabled() ||
                getXpOrbsEnabled() != CommonConfig.getDefaultXpOrbsEnabled() ||
                getRequireCrouching() != CommonConfig.getDefaultRequiresCrouching() ||
                getBottleXpMultiplier() != CommonConfig.getDefaultBottleXpMultiplier() ||
                getOrbXpMultiplier() != CommonConfig.getDefaultOrbXpMultiplier() ||
                getOrbAttractRange() != CommonConfig.getDefaultOrbAttractRange() ||
                getOrbPickupRange() != CommonConfig.getDefaultOrbPickupRange() ||
                getLevelsPerBottle() != CommonConfig.getDefaultLevelsPerBottle();
    }

    private void resetToDefaults() {
        CommonConfig.getInstance().setOrbRanges(
                CommonConfig.getDefaultOrbPickupRange(),
                CommonConfig.getDefaultOrbAttractRange()
        );

        setXpAmount(CommonConfig.getDefaultXpAmount());
        setXpBottlesEnabled(CommonConfig.getDefaultXpBottlesEnabled());
        setXpOrbsEnabled(CommonConfig.getDefaultXpOrbsEnabled());
        setRequireCrouching(CommonConfig.getDefaultRequiresCrouching());
        setBottleXpMultiplier(CommonConfig.getDefaultBottleXpMultiplier());
        setOrbXpMultiplier(CommonConfig.getDefaultOrbXpMultiplier());
        setLevelsPerBottle(CommonConfig.getDefaultLevelsPerBottle());

        saveConfig();

        if (this.minecraft != null) {
            this.minecraft.setScreen(new ConfigScreenBase(this.lastScreen, this.options));
        }
    }

    @Override
    protected void addOptions() {
        if (this.list == null) {
            return;
        }

        OptionInstance<Boolean> bottleToggle = OptionInstance.createBoolean(
                "villagerxp.config.enable",
                getXpBottlesEnabled(),
                this::setXpBottlesEnabled
        );

        OptionInstance<Boolean> orbToggle = OptionInstance.createBoolean(
                "villagerxp.config.enable",
                getXpOrbsEnabled(),
                this::setXpOrbsEnabled
        );

        OptionInstance<Boolean> crouchToggle = OptionInstance.createBoolean(
                "villagerxp.config.requireCtrl",
                getRequireCrouching(),
                this::setRequireCrouching
        );

        OptionInstance<Double> bottleMultiplier = new OptionInstance<>(
                "villagerxp.config.xpMultiplier",
                OptionInstance.noTooltip(),
                (prefix, value) -> prefix.copy()
                        .append(": ")
                        .append(Math.abs(value - DEFAULT_BOTTLE_XP_MULTIPLIER) < Constants.FLOAT_COMPARISON_EPSILON
                                ? Component.translatable("villagerxp.config.default")
                                : Component.literal(String.format("%.1f", value))),
                OptionInstance.UnitDouble.INSTANCE.xmap(
                        value -> Constants.MIN_XP_MULTIPLIER_RANGE + value * (Constants.MAX_XP_MULTIPLIER_RANGE - Constants.MIN_XP_MULTIPLIER_RANGE),
                        value -> (value - Constants.MIN_XP_MULTIPLIER_RANGE) / (Constants.MAX_XP_MULTIPLIER_RANGE - Constants.MIN_XP_MULTIPLIER_RANGE)
                ),
                (double) getBottleXpMultiplier(),
                value -> setBottleXpMultiplier(value.floatValue())
        );

        OptionInstance<Double> orbMultiplier = new OptionInstance<>(
                "villagerxp.config.xpMultiplier",
                OptionInstance.noTooltip(),
                (prefix, value) -> prefix.copy()
                        .append(": ")
                        .append(Math.abs(value - DEFAULT_ORBS_XP_MULTIPLIER) < Constants.FLOAT_COMPARISON_EPSILON
                                ? Component.translatable("villagerxp.config.default")
                                : Component.literal(String.format("%.1f", value))),
                OptionInstance.UnitDouble.INSTANCE.xmap(
                        value -> Constants.MIN_XP_MULTIPLIER_RANGE + value * (Constants.MAX_XP_MULTIPLIER_RANGE - Constants.MIN_XP_MULTIPLIER_RANGE),
                        value -> (value - Constants.MIN_XP_MULTIPLIER_RANGE) / (Constants.MAX_XP_MULTIPLIER_RANGE - Constants.MIN_XP_MULTIPLIER_RANGE)
                ),
                (double) getOrbXpMultiplier(),
                value -> setOrbXpMultiplier(value.floatValue())
        );

        OptionInstance<Double> orbAttractRangeOption = new OptionInstance<>(
                "villagerxp.config.orbAttractRange",
                OptionInstance.noTooltip(),
                (component, value) -> component.copy()
                        .append(": ")
                        .append(Math.abs(value - DEFAULT_ORB_ATTRACT_RANGE) < Constants.FLOAT_COMPARISON_EPSILON
                                ? Component.translatable("villagerxp.config.default")
                                : Component.literal(String.format("%.1f", value))),
                OptionInstance.UnitDouble.INSTANCE.xmap(
                        value -> Constants.MIN_ORB_ATTRACT_RANGE + value * (Constants.MAX_ORB_ATTRACT_RANGE - Constants.MIN_ORB_ATTRACT_RANGE),
                        value -> (value - Constants.MIN_ORB_ATTRACT_RANGE) / (Constants.MAX_ORB_ATTRACT_RANGE - Constants.MIN_ORB_ATTRACT_RANGE)
                ),
                getOrbAttractRange(),
                this::setOrbAttractRange
        );

        OptionInstance<Double> orbPickupRangeOption = new OptionInstance<>(
                "villagerxp.config.orbPickupRange",
                OptionInstance.noTooltip(),
                (component, value) -> component.copy()
                        .append(": ")
                        .append(Math.abs(value - DEFAULT_ORB_PICKUP_RANGE) < Constants.FLOAT_COMPARISON_EPSILON
                                ? Component.translatable("villagerxp.config.default")
                                : Component.literal(String.format("%.1f", value))),
                OptionInstance.UnitDouble.INSTANCE.xmap(
                        value -> Constants.MIN_ORB_PICKUP_RANGE + value * (Constants.MAX_ORB_PICKUP_RANGE - Constants.MIN_ORB_PICKUP_RANGE),
                        value -> (value - Constants.MIN_ORB_PICKUP_RANGE) / (Constants.MAX_ORB_PICKUP_RANGE - Constants.MIN_ORB_PICKUP_RANGE)
                ),
                getOrbPickupRange(),
                this::setOrbPickupRange
        );

        OptionInstance<Integer> levelsPerBottleOption = new OptionInstance<>(
                "villagerxp.config.levelsPerBottle",
                OptionInstance.noTooltip(),
                (component, value) -> {
                    Component display;
                    if (value == Constants.MIN_LEVELS_PER_BOTTLE) {
                        display = Component.translatable("villagerxp.config.auto");
                    } else if (value == Constants.MAX_LEVELS_PER_BOTTLE) {
                        display = Component.translatable("villagerxp.config.max");
                    } else {
                        display = Component.literal(String.valueOf(value));
                    }
                    return component.copy().append(": ").append(display);
                },
                new OptionInstance.IntRange(Constants.MIN_LEVELS_PER_BOTTLE, Constants.MAX_LEVELS_PER_BOTTLE),
                getLevelsPerBottle(),
                this::setLevelsPerBottle
        );

        StringWidget orbsHeader = new StringWidget(ORBS_CATEGORY, this.font);
        StringWidget bottlesHeader = new StringWidget(BOTTLES_CATEGORY, this.font);

        this.list.addSmall(new EmptyWidget(10, 8), new EmptyWidget(10, 8));

        this.list.addSmall(orbsHeader, null);
        this.list.addBig(orbToggle);
        this.list.addBig(orbMultiplier);
        this.list.addBig(orbAttractRangeOption);
        this.list.addBig(orbPickupRangeOption);

        this.list.addSmall(new EmptyWidget(10, 16), new EmptyWidget(10, 16));

        this.list.addSmall(bottlesHeader, null);
        this.list.addBig(bottleToggle);
        this.list.addBig(bottleMultiplier);
        this.list.addBig(levelsPerBottleOption);
        this.list.addBig(crouchToggle);
    }

    @Override
    protected void addFooter() {
        LinearLayout linearLayout = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        this.resetButton = linearLayout.addChild(
                Button.builder(RESET, button -> resetToDefaults())
                        .width(Button.SMALL_WIDTH)
                        .build()
        );
        this.doneButton = linearLayout.addChild(
                Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                        .width(Button.SMALL_WIDTH)
                        .build()
        );
    }

    private static class EmptyWidget extends AbstractWidget {
        public EmptyWidget(int width, int height) {
            super(0, 0, width, height, Component.empty());
        }

        @Override
        public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}
    }

    protected int getXpAmount() {
        return CommonConfig.getInstance().getXpAmount();
    }

    protected void setXpAmount(int amount) {
        CommonConfig.getInstance().setXpAmount(amount);
    }

    protected boolean getXpBottlesEnabled() {
        return CommonConfig.getInstance().isXpBottlesEnabled();
    }

    protected void setXpBottlesEnabled(boolean enabled) {
        CommonConfig.getInstance().setXpBottlesEnabled(enabled);
    }

    protected boolean getXpOrbsEnabled() {
        return CommonConfig.getInstance().isXpOrbsEnabled();
    }

    protected void setXpOrbsEnabled(boolean enabled) {
        CommonConfig.getInstance().setXpOrbsEnabled(enabled);
    }

    protected boolean getRequireCrouching() {
        return CommonConfig.getInstance().requiresCrouching();
    }

    protected void setRequireCrouching(boolean require) {
        CommonConfig.getInstance().setRequiresCrouching(require);
    }

    protected float getBottleXpMultiplier() {
        return CommonConfig.getInstance().getBottleXpMultiplier();
    }

    protected void setBottleXpMultiplier(float multiplier) {
        CommonConfig.getInstance().setBottleXpMultiplier(multiplier);
    }

    protected float getOrbXpMultiplier() {
        return CommonConfig.getInstance().getOrbXpMultiplier();
    }

    protected void setOrbXpMultiplier(float multiplier) {
        CommonConfig.getInstance().setOrbXpMultiplier(multiplier);
    }

    protected double getOrbAttractRange() {
        return CommonConfig.getInstance().getOrbAttractRange();
    }

    protected void setOrbAttractRange(double orbAttractRange) {
        CommonConfig.getInstance().setOrbAttractRange(orbAttractRange);
    }

    protected double getOrbPickupRange() {
        return CommonConfig.getInstance().getOrbPickupRange();
    }

    protected void setOrbPickupRange(double orbPickupRange) {
        CommonConfig.getInstance().setOrbPickupRange(orbPickupRange);
    }

    protected int getLevelsPerBottle() {
        return CommonConfig.getInstance().getLevelsPerBottle();
    }

    protected void setLevelsPerBottle(int levels) {
        CommonConfig.getInstance().setLevelsPerBottle(levels);
    }

    protected void saveConfig() {
        ConfigHelper.save();
    }

    @Override
    public void onClose() {
        saveConfig();
        super.onClose();
    }

    @Override
    public void removed() {
        saveConfig();
        super.removed();
    }
}