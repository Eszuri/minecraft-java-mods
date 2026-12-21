package com.lieval.xrayspyglass.client.gui;

import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class XRaySpyglassConfigScreen extends Screen {
    private final Screen parent;
    private final XRaySpyglassConfig config;

    private boolean enabled;
    private boolean fullbright;
    private boolean noZoom;
    private boolean clearSpyglassOverlay;
    private boolean showEntities;
    private boolean glowEntities;
    private boolean showChests;
    private boolean showOres;
    private boolean showStructures;

    private final List<Button> featureButtons = new ArrayList<>();
    private Button glowEntitiesBtn;

    public XRaySpyglassConfigScreen(Screen parent) {
        super(Component.literal("X-Ray Spyglass Settings"));
        this.parent = parent;
        this.config = XRaySpyglassConfig.getInstance();

        this.enabled = this.config.enabled;
        this.fullbright = this.config.fullbright;
        this.noZoom = this.config.noZoom;
        this.clearSpyglassOverlay = this.config.clearSpyglassOverlay;
        this.showEntities = this.config.showEntities;
        this.glowEntities = this.config.glowEntities;
        this.showChests = this.config.showChests;
        this.showOres = this.config.showOres;
        this.showStructures = this.config.showStructures;
    }

    @Override
    protected void init() {
        this.featureButtons.clear();

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int btnWidth = 150;
        int btnHeight = 20;
        int leftX = centerX - 155;
        int rightX = centerX + 5;
        int startY = centerY - 65;
        int rowGap = 24;

        Button enabledBtn = Button.builder(
                getEnabledComponent(),
                btn -> {
                    this.enabled = !this.enabled;
                    btn.setMessage(getEnabledComponent());
                    updateButtonStates();
                })
                .bounds(leftX, startY, btnWidth, btnHeight)
                .tooltip(Tooltip.create(Component.literal("Enable or disable all X-Ray Spyglass mod features.")))
                .build();
        addRenderableWidget(enabledBtn);

        Button fullbrightBtn = Button.builder(
                getFullbrightComponent(),
                btn -> {
                    this.fullbright = !this.fullbright;
                    btn.setMessage(getFullbrightComponent());
                })
                .bounds(rightX, startY, btnWidth, btnHeight)
                .tooltip(Tooltip.create(Component.literal("Enable night vision / maximum brightness while scoping with the spyglass.")))
                .build();
        this.featureButtons.add(addRenderableWidget(fullbrightBtn));

        Button noZoomBtn = Button.builder(
                getNoZoomComponent(),
                btn -> {
                    this.noZoom = !this.noZoom;
                    btn.setMessage(getNoZoomComponent());
                })
                .bounds(leftX, startY + rowGap, btnWidth, btnHeight)
                .tooltip(Tooltip.create(Component.literal("Switch between standard normal spyglass zoom and no zoom (wide FOV view).")))
                .build();
        this.featureButtons.add(addRenderableWidget(noZoomBtn));

        Button clearOverlayBtn = Button.builder(
                getClearOverlayComponent(),
                btn -> {
                    this.clearSpyglassOverlay = !this.clearSpyglassOverlay;
                    btn.setMessage(getClearOverlayComponent());
                })
                .bounds(rightX, startY + rowGap, btnWidth, btnHeight)
                .tooltip(Tooltip.create(Component.literal("Remove the dark circular spyglass vignette for an unobstructed clear view.")))
                .build();
        this.featureButtons.add(addRenderableWidget(clearOverlayBtn));

        Button showEntitiesBtn = Button.builder(
                getShowEntitiesComponent(),
                btn -> {
                    this.showEntities = !this.showEntities;
                    btn.setMessage(getShowEntitiesComponent());
                    updateButtonStates();
                })
                .bounds(leftX, startY + rowGap * 2, btnWidth, btnHeight)
                .tooltip(Tooltip.create(Component.literal("Show monsters, players, animals, and dropped items while X-Ray is active.")))
                .build();
        this.featureButtons.add(addRenderableWidget(showEntitiesBtn));

        this.glowEntitiesBtn = Button.builder(
                getGlowEntitiesComponent(),
                btn -> {
                    this.glowEntities = !this.glowEntities;
                    btn.setMessage(getGlowEntitiesComponent());
                })
                .bounds(rightX, startY + rowGap * 2, btnWidth, btnHeight)
                .tooltip(Tooltip.create(Component.literal("Make visible monsters, players, and animals glow through walls. Requires Show Entities.")))
                .build();
        this.featureButtons.add(addRenderableWidget(this.glowEntitiesBtn));

        Button showChestsBtn = Button.builder(
                getShowChestsComponent(),
                btn -> {
                    this.showChests = !this.showChests;
                    btn.setMessage(getShowChestsComponent());
                })
                .bounds(leftX, startY + rowGap * 3, btnWidth, btnHeight)
                .tooltip(Tooltip.create(Component.literal("Show chests, barrels, shulker boxes, and ender chests through walls.")))
                .build();
        this.featureButtons.add(addRenderableWidget(showChestsBtn));

        Button showOresBtn = Button.builder(
                getShowOresComponent(),
                btn -> {
                    this.showOres = !this.showOres;
                    btn.setMessage(getShowOresComponent());
                })
                .bounds(rightX, startY + rowGap * 3, btnWidth, btnHeight)
                .tooltip(Tooltip.create(Component.literal("Show ores (Diamond, Ancient Debris, Gold, Iron, etc.) through walls.")))
                .build();
        this.featureButtons.add(addRenderableWidget(showOresBtn));

        Button showStructuresBtn = Button.builder(
                getShowStructuresComponent(),
                btn -> {
                    this.showStructures = !this.showStructures;
                    btn.setMessage(getShowStructuresComponent());
                })
                .bounds(leftX, startY + rowGap * 4, btnWidth, btnHeight)
                .tooltip(Tooltip.create(Component.literal("Show generated world structures (villages, temples, strongholds, etc.) through walls. Requires the mod on the server.")))
                .build();
        this.featureButtons.add(addRenderableWidget(showStructuresBtn));

        Button applyBtn = Button.builder(
                Component.literal("§aApply"),
                btn -> saveAndClose())
                .bounds(leftX, startY + rowGap * 5 + 10, btnWidth * 2 + 10, btnHeight)
                .build();
        addRenderableWidget(applyBtn);

        updateButtonStates();
    }

    private void updateButtonStates() {
        for (Button button : this.featureButtons) {
            button.active = this.enabled;
        }
        this.glowEntitiesBtn.active = this.enabled && this.showEntities;
    }

    private Component getEnabledComponent() {
        return Component.literal("Mod Active: " + (this.enabled ? "§aON" : "§cOFF"));
    }

    private Component getFullbrightComponent() {
        return Component.literal("Fullbright: " + (this.fullbright ? "§aON" : "§cOFF"));
    }

    private Component getNoZoomComponent() {
        return Component.literal("Zoom: " + (this.noZoom ? "§aNo Zoom" : "§eNormal Zoom"));
    }

    private Component getClearOverlayComponent() {
        return Component.literal("Clear Scope: " + (this.clearSpyglassOverlay ? "§aON" : "§cOFF"));
    }

    private Component getShowEntitiesComponent() {
        return Component.literal("Show Entities: " + (this.showEntities ? "§aON" : "§cOFF"));
    }

    private Component getGlowEntitiesComponent() {
        return Component.literal("Glow Entities: " + (this.glowEntities ? "§aON" : "§cOFF"));
    }

    private Component getShowChestsComponent() {
        return Component.literal("Show Chests: " + (this.showChests ? "§aON" : "§cOFF"));
    }

    private Component getShowOresComponent() {
        return Component.literal("Show Ores: " + (this.showOres ? "§aON" : "§cOFF"));
    }

    private Component getShowStructuresComponent() {
        return Component.literal("Show Structures: " + (this.showStructures ? "§aON" : "§cOFF"));
    }

    private void saveAndClose() {
        this.config.enabled = this.enabled;
        this.config.fullbright = this.fullbright;
        this.config.noZoom = this.noZoom;
        this.config.clearSpyglassOverlay = this.clearSpyglassOverlay;
        this.config.showEntities = this.showEntities;
        this.config.glowEntities = this.glowEntities;
        this.config.showChests = this.showChests;
        this.config.showOres = this.showOres;
        this.config.showStructures = this.showStructures;
        this.config.showSpawners = true; // Always ON
        this.config.classicXRay = true;
        this.config.wireframe = false;
        this.config.showRealOreLabel = false;
        this.config.save();

        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.levelExtractor != null) {
            mc.levelExtractor.allChanged();
        }

        onClose();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null && this.minecraft.gui != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, Component.literal("§b§lX-Ray Spyglass Settings"), this.width / 2, this.height / 2 - 88, 0xFFFFFF);
    }
}
