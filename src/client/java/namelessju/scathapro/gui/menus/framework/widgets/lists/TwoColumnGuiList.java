package namelessju.scathapro.gui.menus.framework.widgets.lists;

import namelessju.scathapro.gui.menus.framework.screens.ScathaProScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public final class TwoColumnGuiList extends ScathaProGuiList
{
    private final static int GAP = 10;

    private final Screen screen;
    private Entry currentSingleColumnEntry = null;

    public TwoColumnGuiList(Minecraft minecraft, Screen screen, HeaderAndFooterLayout layout)
    {
        super(minecraft, screen, layout);
        this.screen = screen;
    }

    @SuppressWarnings("UnusedReturnValue")
    public <T extends AbstractWidget> T addFilledSingleColumn(T widget)
    {
        widget.setRectangle((getRowWidth() - GAP) / 2, DEFAULT_ENTRY_CONTENT_HEIGHT, 0, 0);
        addPositionedSingleColumn(widget);
        return widget;
    }

    public void addPositionedSingleColumn(AbstractWidget... widgets)
    {
        if (currentSingleColumnEntry == null)
        {
            currentSingleColumnEntry = new Entry(widgets);
            addEntry(currentSingleColumnEntry);
        }
        else
        {
            int startX = (getRowWidth() + GAP)/2;
            for (AbstractWidget widget : widgets)
            {
                widget.setX(startX + widget.getX());
                currentSingleColumnEntry.addChild(widget);
            }
            currentSingleColumnEntry = null;
        }
    }

    @SuppressWarnings("UnusedReturnValue")
    public <T extends AbstractWidget> T addFilledDoubleColumn(T widget)
    {
        widget.setRectangle(getRowWidth(), DEFAULT_ENTRY_CONTENT_HEIGHT, 0, 0);
        addPositionedDoubleColumn(widget);
        return widget;
    }

    @SuppressWarnings("UnusedReturnValue")
    public void addPositionedDoubleColumn(AbstractWidget... widgets)
    {
        addEntry(new Entry(widgets));
    }

    @SuppressWarnings("UnusedReturnValue")
    public <T extends AbstractWidget> T addFilledCentered(T widget)
    {
        widget.setRectangle(200, 20, 0, 0);
        return addCentered(widget);
    }

    @SuppressWarnings("UnusedReturnValue")
    public StringWidget addTitle(Component component)
    {
        component = ScathaProScreen.sectionHeaderStyle(component);
        return addCentered(new StringWidget(
            0, DEFAULT_ENTRY_CONTENT_HEIGHT /2 - screen.getFont().lineHeight/2,
            screen.getFont().width(component.getVisualOrderText()), screen.getFont().lineHeight,
            component, screen.getFont()
        ));
    }

    @Override
    public int addEntry(@NonNull Entry entry, int i)
    {
        if (entry != currentSingleColumnEntry) currentSingleColumnEntry = null;
        return super.addEntry(entry, i);
    }
}