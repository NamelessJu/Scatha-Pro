package namelessju.scathapro.gui.menus.screens.settings.overlay;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import namelessju.scathapro.gui.menus.framework.widgets.HoverArea;
import namelessju.scathapro.gui.menus.framework.widgets.lists.TwoColumnGuiList;
import namelessju.scathapro.gui.menus.framework.widgets.sliders.FloatSlider;
import namelessju.scathapro.gui.overlay.MainOverlay;
import namelessju.scathapro.gui.overlay.elements.OverlayElement;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.MenuTooltipPositioner;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.apache.commons.compress.utils.Lists;
import org.joml.Vector2i;
import org.joml.Vector2ic;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class OverlayContentScreen extends ConfigScreen
{
    private final List<ClientTooltipComponent> fullPreviewTooltipComponents;
    private HoverArea previewHoverArea;
    private @Nullable Runnable deferredTooltip = null;

    public OverlayContentScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Overlay Content", parentScreen);
        fullPreviewTooltipComponents = List.of(
            new GuiElementTooltip(scathaPro, scathaPro.mainOverlay.getMainElement(), true)
        );
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader(previewHoverArea = new HoverArea(0, 0, 200, 20, Component.literal("[Hover] Full Preview")));

        TwoColumnGuiList list = addScrollList();
        list.addFilledSingleColumn(
            ConfigScreen.floatConfigSlider(
                "Background Opacity", 0f, 1f,
                scathaPro.config.overlay.backgroundOpacity, null
            ).setStepSize(0.01f).setValueComponentSupplier(FloatSlider.PERCENTAGE_COMPONENT_SUPPLIER_WITH_OFF)
        );
        list.addFilledSingleColumn(ConfigScreen.booleanConfigButton(
            "Text Icons", scathaPro.config.overlay.iconsEnabled
        ));
        for (MainOverlay.ToggleableOverlayElement toggleableElement : scathaPro.mainOverlay.toggleableElements)
        {
            list.addFilledSingleColumn(
                new ToggleableElementButton(scathaPro, toggleableElement)
            );
        }

        addDoneButtonFooter();
    }

    @Override
    public void tick()
    {
        super.tick();

        scathaPro.mainOverlay.requestUpdateTick();
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks)
    {
        deferredTooltip = null;

        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);

        if (previewHoverArea.isHovered())
        {
            deferTooltip(guiGraphics, mouseX, mouseY, scathaPro.minecraft.font, fullPreviewTooltipComponents, new BelowWidgetTooltipPositioner(previewHoverArea.getRectangle()));
        }
        if (deferredTooltip != null) deferredTooltip.run();
    }

    private void deferTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, Font font, List<ClientTooltipComponent> tooltipComponents, ClientTooltipPositioner positioner)
    {
        deferredTooltip = () -> guiGraphics.tooltip(font, tooltipComponents, mouseX, mouseY, positioner, null
            //? if >= 26.3
            , false
        );
    }

    private class ToggleableElementButton extends CycleButton<Boolean>
    {
        private final Font font;
        private final List<ClientTooltipComponent> tooltipComponents;

        public ToggleableElementButton(ScathaPro scathaPro, MainOverlay.ToggleableOverlayElement toggleableElement)
        {
            Component message = Component.literal(toggleableElement.elementName());
            ValueListSupplier<Boolean> valuesSupplier = ConfigScreen.BOOLEAN_VALUES_SUPPLIER;
            Function<Boolean, Component> valueStringifier = value -> value ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
            Supplier<Boolean> defaultValueSupplier = () -> toggleableElement.configValue().get();
            OnValueChange<Boolean> valueChangeListener = (_, value) -> toggleableElement.configValue().set(value);

            List<Boolean> values = valuesSupplier.getDefaultList();
            Boolean initialValue = defaultValueSupplier.get();
            int initialIndex = values.indexOf(initialValue);
            Component valueText = CommonComponents.optionNameValue(message, valueStringifier.apply(initialValue));
            super(0, 0, 150, 20, valueText, message, initialIndex, initialValue, defaultValueSupplier, valuesSupplier, valueStringifier, CycleButton::createDefaultNarrationMessage, valueChangeListener, _ -> null, DisplayState.NAME_AND_VALUE, (_, _) -> null);

            font = scathaPro.minecraft.font;
            tooltipComponents = Lists.newArrayList();
            tooltipComponents.add(new GuiElementTooltip(scathaPro, toggleableElement.element(), false));
            if (toggleableElement.description() != null)
            {
                tooltipComponents.addAll(
                    tooltip(Component.empty().append("\n").append(toggleableElement.description()))
                        .toCharSequence(scathaPro.minecraft)
                        .stream()
                        .map(ClientTooltipComponent::create)
                        .toList()
                );
            }
        }

        @Override
        protected void extractTooltipForNextRenderPass(final @NonNull GuiGraphicsExtractor graphics, final int mouseX, final int mouseY)
        {
            if (!isHovered) return;
            deferTooltip(graphics, mouseX, mouseY, font, tooltipComponents, new MenuTooltipPositioner(getRectangle()));
        }
    }

    private static class GuiElementTooltip implements ClientTooltipComponent
    {
        private final Identifier tooltipBackgroundIdentifier = Identifier.withDefaultNamespace("textures/block/stone.png");
        @SuppressWarnings("FieldCanBeLocal")
        private final int tooltipBackgroundTextureWidth = 16;
        @SuppressWarnings("FieldCanBeLocal")
        private final int tooltipBackgroundTextureHeight = 16;

        private final int tooltipBackgroundPaddingHorizontal = 6;
        private final int tooltipBackgroundPaddingVertical = 5;


        private final ScathaPro scathaPro;

        private OverlayElement overlayElement;
        private boolean hasBackgroundTexture;

        public GuiElementTooltip(ScathaPro scathaPro, OverlayElement overlayElement, boolean hasBackgroundTexture)
        {
            this.scathaPro = scathaPro;
            setContent(overlayElement, hasBackgroundTexture);
        }

        public void setContent(OverlayElement overlayElement, boolean hasBackgroundTexture)
        {
            this.hasBackgroundTexture = hasBackgroundTexture;
            if (overlayElement == this.overlayElement) return;
            this.overlayElement = overlayElement;
        }

        @Override
        public int getWidth(@NonNull Font font)
        {
            return overlayElement.getWidth() + (hasBackgroundTexture ? tooltipBackgroundPaddingHorizontal * 2 : 0);
        }

        @Override
        public int getHeight(@NonNull Font font)
        {
            return overlayElement.getHeight() + (hasBackgroundTexture ? tooltipBackgroundPaddingVertical * 2 : 0) + 1;
        }

        @Override
        public void extractImage(@NonNull Font font, int x, int y, int width, int height, @NonNull GuiGraphicsExtractor guiGraphics)
        {
            if (overlayElement == null) return;

            if (hasBackgroundTexture)
            {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, tooltipBackgroundIdentifier,
                    x - 1, y - 1, 0f, 0f,
                    width + 2, height + 2,
                    width / 2 - 1, height / 2 - 1,
                    tooltipBackgroundTextureWidth, tooltipBackgroundTextureHeight
                );
            }

            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(x, y);
            if (hasBackgroundTexture) guiGraphics.pose().translate(tooltipBackgroundPaddingHorizontal, tooltipBackgroundPaddingVertical);
            overlayElement.extractRenderState(guiGraphics, scathaPro.minecraft.getDeltaTracker(), false, false, null);
            guiGraphics.pose().popMatrix();
        }
    }

    private record BelowWidgetTooltipPositioner(ScreenRectangle widgetRectangle) implements ClientTooltipPositioner
    {
        @Override
        public @NonNull Vector2ic positionTooltip(int screenWidth, int screenHeight, int mouseX, int mouseY, int tooltipWidth, int tooltipHeight)
        {
            return new Vector2i(widgetRectangle.getCenterInAxis(ScreenAxis.HORIZONTAL) - tooltipWidth / 2, widgetRectangle.bottom() + 5);
        }
    }
}