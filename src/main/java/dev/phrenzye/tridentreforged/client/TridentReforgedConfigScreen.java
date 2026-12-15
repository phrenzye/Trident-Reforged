package dev.phrenzye.tridentreforged.client;

import dev.phrenzye.tridentreforged.config.TridentReforgedConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class TridentReforgedConfigScreen extends Screen {
    private final Screen parent;

    public TridentReforgedConfigScreen(Screen parent) {
        super(Component.literal("Trident Reforged"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(340, this.width - 40);
        int x = (this.width - buttonWidth) / 2;
        int y = Math.max(38, this.height / 2 - 91);
        int step = 25;

        addRenderableWidget(Button.builder(damageLabel(), button -> {
            TridentReforgedConfig.cycleImpalingDamage();
            button.setMessage(damageLabel());
        }).bounds(x, y, buttonWidth, 20).build());
        y += step;

        addRenderableWidget(Button.builder(targetLabel(), button -> {
            TridentReforgedConfig.toggleImpalingTargetMode();
            button.setMessage(targetLabel());
        }).bounds(x, y, buttonWidth, 20).build());
        y += step;

        addRenderableWidget(Button.builder(voidproofLabel(), button -> {
            TridentReforgedConfig.toggleLoyaltyVoidproof();
            button.setMessage(voidproofLabel());
        }).bounds(x, y, buttonWidth, 20).build());
        y += step;

        addRenderableWidget(Button.builder(accelerationLabel(), button -> {
            TridentReforgedConfig.toggleAcceleratedReturn();
            button.setMessage(accelerationLabel());
            refreshVoidAccelerationButton();
        }).bounds(x, y, buttonWidth, 20).build());
        y += step;

        addRenderableWidget(Button.builder(voidAccelerationLabel(), button -> {
            TridentReforgedConfig.toggleAcceleratedReturnAfterVoid();
            button.setMessage(voidAccelerationLabel());
        }).bounds(x, y, buttonWidth, 20).build());
        y += step + 4;

        addRenderableWidget(Button.builder(Component.literal("Reset to Defaults"), button -> {
            TridentReforgedConfig.reset();
            rebuildWidgets();
        }).bounds(x, y, buttonWidth, 20).build());
        y += step;

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> this.onClose())
            .bounds(x, y, buttonWidth, 20).build());

        refreshVoidAccelerationButton();
    }

    private void refreshVoidAccelerationButton() {
        for (var child : children()) {
            if (child instanceof Button button && button.getMessage().getString().startsWith("Accelerated return after entering the void")) {
                button.setMessage(voidAccelerationLabel());
                button.active = !TridentReforgedConfig.isAcceleratedReturnEnabled();
            }
        }
    }

    private static Component damageLabel() {
        return Component.literal("Impaling damage per level: +" + TridentReforgedConfig.getImpalingDamagePerLevel());
    }

    private static Component targetLabel() {
        return Component.literal("Impaling targets: " + (TridentReforgedConfig.doesImpalingAffectAllEntities() ? "All entities" : "Vanilla behavior"));
    }

    private static Component voidproofLabel() {
        return Component.literal("Loyalty void protection: " + onOff(TridentReforgedConfig.isLoyaltyVoidproofEnabled()));
    }

    private static Component accelerationLabel() {
        return Component.literal("Accelerated Loyalty return (2x): " + onOff(TridentReforgedConfig.isAcceleratedReturnEnabled()));
    }

    private static Component voidAccelerationLabel() {
        String state = TridentReforgedConfig.isAcceleratedReturnEnabled()
            ? "Unavailable while general acceleration is enabled"
            : onOff(TridentReforgedConfig.isAcceleratedReturnAfterVoidEnabled());
        return Component.literal("Accelerated return after entering the void (2x): " + state);
    }

    private static String onOff(boolean enabled) { return enabled ? "ON" : "OFF"; }


    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 18, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
