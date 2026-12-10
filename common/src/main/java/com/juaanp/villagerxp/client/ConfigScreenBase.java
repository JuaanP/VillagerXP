package com.juaanp.villagerxp.client;

import com.juaanp.villagerxp.Constants;
import com.juaanp.villagerxp.config.CommonConfig;
import com.juaanp.villagerxp.config.ConfigHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.CycleOption;
import net.minecraft.client.Options;
import net.minecraft.client.ProgressOption;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

import static com.juaanp.villagerxp.Constants.*;

public class ConfigScreenBase extends Screen {
    private static final Component TITLE = new TranslatableComponent("villagerxp.config.title");
    private static final Component RESET = new TranslatableComponent("villagerxp.config.reset");

    protected final Screen lastScreen;
    protected final Options options;
    protected Button resetButton;
    protected Button doneButton;
    protected OptionsList list;

    public ConfigScreenBase(Screen lastScreen, Options options) {
        super(TITLE);
        this.lastScreen = lastScreen;
        this.options = options;
    }

    @Override
    protected void init() {
        this.list = new OptionsList(this.minecraft, this.width, this.height, 32, this.height - 32, 25);

        this.resetButton = new Button(
                this.width / 2 - 155,
                this.height - 29,
                150,
                20,
                RESET,
                button -> resetToDefaults()
        );

        this.doneButton = new Button(
                this.width / 2 + 5,
                this.height - 29,
                150,
                20,
                CommonComponents.GUI_DONE,
                button -> onClose()
        );

        addOptions();

        this.addWidget(this.list);
        this.addRenderableWidget(this.resetButton);
        this.addRenderableWidget(this.doneButton);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        this.list.render(poseStack, mouseX, mouseY, partialTick);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 5, 16777215);

        setResetButtonState(isAnyNonDefault());

        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    protected void addOptions() {
        CycleOption<Boolean> orbToggle = CycleOption.createOnOff(
                "villagerxp.config.enableOrbs",
                opts -> getXpOrbsEnabled(),
                (opts, option, value) -> setXpOrbsEnabled(value)
        );

        ProgressOption orbMultiplier = new ProgressOption(
                "villagerxp.config.xpMultiplierOrbs",
                Constants.MIN_XP_MULTIPLIER_RANGE,
                Constants.MAX_XP_MULTIPLIER_RANGE,
                0.1F,
                opts -> (double) getOrbXpMultiplier(),
                (opts, value) -> setOrbXpMultiplier(value.floatValue()),
                (opts, option) -> formatFloatOption(
                        "villagerxp.config.xpMultiplierOrbs",
                        option.get(opts),
                        DEFAULT_ORBS_XP_MULTIPLIER
                )
        );

        ProgressOption orbAttractRangeOption = new ProgressOption(
                "villagerxp.config.orbAttractRange",
                Constants.MIN_ORB_ATTRACT_RANGE,
                Constants.MAX_ORB_ATTRACT_RANGE,
                0.1F,
                opts -> getOrbAttractRange(),
                (opts, value) -> setOrbAttractRange(value),
                (opts, option) -> formatFloatOption(
                        "villagerxp.config.orbAttractRange",
                        option.get(opts),
                        DEFAULT_ORB_ATTRACT_RANGE
                )
        );

        ProgressOption orbPickupRangeOption = new ProgressOption(
                "villagerxp.config.orbPickupRange",
                Constants.MIN_ORB_PICKUP_RANGE,
                Constants.MAX_ORB_PICKUP_RANGE,
                0.1F,
                opts -> getOrbPickupRange(),
                (opts, value) -> setOrbPickupRange(value),
                (opts, option) -> formatFloatOption(
                        "villagerxp.config.orbPickupRange",
                        option.get(opts),
                        DEFAULT_ORB_PICKUP_RANGE
                )
        );

        CycleOption<Boolean> bottleToggle = CycleOption.createOnOff(
                "villagerxp.config.enableBottles",
                opts -> getXpBottlesEnabled(),
                (opts, option, value) -> setXpBottlesEnabled(value)
        );

        ProgressOption bottleMultiplier = new ProgressOption(
                "villagerxp.config.xpMultiplierBottles",
                Constants.MIN_XP_MULTIPLIER_RANGE,
                Constants.MAX_XP_MULTIPLIER_RANGE,
                0.1F,
                opts -> (double) getBottleXpMultiplier(),
                (opts, value) -> setBottleXpMultiplier(value.floatValue()),
                (opts, option) -> formatFloatOption(
                        "villagerxp.config.xpMultiplierBottles",
                        option.get(opts),
                        DEFAULT_BOTTLE_XP_MULTIPLIER
                )
        );

        ProgressOption levelsPerBottleOption = new ProgressOption(
                "villagerxp.config.levelsPerBottle",
                Constants.MIN_LEVELS_PER_BOTTLE,
                Constants.MAX_LEVELS_PER_BOTTLE,
                1.0F,
                opts -> (double) getLevelsPerBottle(),
                (opts, value) -> setLevelsPerBottle((int) Math.round(value)),
                (opts, option) -> {
                    int value = (int) Math.round(option.get(opts));
                    Component display;
                    if (value == Constants.MIN_LEVELS_PER_BOTTLE) {
                        display = new TranslatableComponent("villagerxp.config.auto");
                    } else if (value == Constants.MAX_LEVELS_PER_BOTTLE) {
                        display = new TranslatableComponent("villagerxp.config.max");
                    } else {
                        display = new TextComponent(String.valueOf(value));
                    }
                    return new TranslatableComponent("villagerxp.config.levelsPerBottle")
                            .append(": ")
                            .append(display);
                }
        );

        CycleOption<Boolean> crouchToggle = CycleOption.createOnOff(
                "villagerxp.config.requireCtrl",
                opts -> getRequireCrouching(),
                (opts, option, value) -> setRequireCrouching(value)
        );

        this.list.addBig(orbToggle);
        this.list.addBig(orbMultiplier);
        this.list.addBig(orbAttractRangeOption);
        this.list.addBig(orbPickupRangeOption);

        this.list.addBig(bottleToggle);
        this.list.addBig(bottleMultiplier);
        this.list.addBig(levelsPerBottleOption);
        this.list.addBig(crouchToggle);
    }

    private static Component formatFloatOption(String key, double value, double defaultValue) {
        Component display = Math.abs(value - defaultValue) < Constants.FLOAT_COMPARISON_EPSILON
                ? new TranslatableComponent("villagerxp.config.default")
                : new TextComponent(String.format("%.1f", value));
        return new TranslatableComponent(key).append(": ").append(display);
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
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.lastScreen);
        }
    }

    @Override
    public void removed() {
        saveConfig();
        super.removed();
    }
}