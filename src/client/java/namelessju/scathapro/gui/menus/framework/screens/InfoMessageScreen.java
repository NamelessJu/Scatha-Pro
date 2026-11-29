package namelessju.scathapro.gui.menus.framework.screens;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class InfoMessageScreen extends Screen
{
    private final Screen parentScreen;

    private LinearLayout layout;
    private final Component description;
    private Button okButton;
    private AbstractWidget[] extraWidgets = null;

    private int uncloseableTicksRemaining = 0;

    public InfoMessageScreen(Screen parent, Component title, Component description)
    {
        super(title);
        this.parentScreen = parent;
        this.description = description;
    }

    public InfoMessageScreen withExtraWidgets(AbstractWidget... extraWidgets)
    {
        this.extraWidgets = extraWidgets;
        return this;
    }

    public InfoMessageScreen withUncloseableTicks(int ticks)
    {
        uncloseableTicksRemaining = ticks;
        updateOkButtonActive();
        return this;
    }

    @Override
    protected void init()
    {
        layout = LinearLayout.vertical().spacing(8);
        layout.defaultCellSetting().alignHorizontallyCenter();

        layout.addChild(new StringWidget(getTitle(), font));
        layout.addChild(new MultiLineTextWidget(description, font).setMaxWidth(310).setCentered(true));
        if (extraWidgets != null)
        {
            for (AbstractWidget widget : extraWidgets)
            {
                layout.addChild(widget);
            }
        }

        LinearLayout buttonLayout = this.layout.addChild(LinearLayout.horizontal().spacing(4));
        buttonLayout.defaultCellSetting().paddingTop(16);
        buttonLayout.addChild(
            okButton = Button.builder(CommonComponents.GUI_OK, _ -> onClose()).width(100).build()
        );
        updateOkButtonActive();

        layout.visitWidgets(this::addRenderableWidget);

        repositionElements();
    }

    @Override
    protected void repositionElements()
    {
        if (layout != null)
        {
            layout.arrangeElements();
            FrameLayout.centerInRectangle(layout, getRectangle());
        }
    }

    @Override
    public void tick()
    {
        if (uncloseableTicksRemaining > 0)
        {
            uncloseableTicksRemaining--;
            if (uncloseableTicksRemaining == 0)
            {
                updateOkButtonActive();
            }
        }
    }

    @Override
    public boolean shouldCloseOnEsc()
    {
        return canClose();
    }

    @Override
    public void onClose()
    {
        minecraft.gui.setScreen(parentScreen);
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    private boolean canClose()
    {
        return uncloseableTicksRemaining <= 0;
    }

    private void updateOkButtonActive()
    {
        if (okButton == null) return;
        okButton.active = canClose();
    }
}