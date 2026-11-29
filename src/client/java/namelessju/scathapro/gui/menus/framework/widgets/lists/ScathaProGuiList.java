package namelessju.scathapro.gui.menus.framework.widgets.lists;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.apache.commons.compress.utils.Lists;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

public class ScathaProGuiList extends ContainerObjectSelectionList<ScathaProGuiList.Entry>
{
    public static final int DEFAULT_ENTRY_CONTENT_HEIGHT = 20;
    public static final int DEFAULT_ENTRY_PADDING_BOTTOM = 5;

    public ScathaProGuiList(Minecraft minecraft, Screen screen, HeaderAndFooterLayout layout)
    {
        this(minecraft, screen, layout.getHeaderHeight(), layout.getContentHeight(), DEFAULT_ENTRY_CONTENT_HEIGHT + DEFAULT_ENTRY_PADDING_BOTTOM);
    }

    public ScathaProGuiList(Minecraft minecraft, Screen screen, HeaderAndFooterLayout layout, int defaultEntryHeight)
    {
        this(minecraft, screen, layout.getHeaderHeight(), layout.getContentHeight(), defaultEntryHeight);
    }

    public ScathaProGuiList(Minecraft minecraft, Screen screen, int contentY, int contentHeight, int defaultEntryHeight)
    {
        super(minecraft, screen.width, contentHeight, contentY, defaultEntryHeight);
        this.centerListVertically = false;
    }

    @Override
    public int getRowWidth()
    {
        return 310;
    }

    @Override
    public int addEntry(@NonNull Entry entry)
    {
        return super.addEntry(entry);
    }

    @Override
    public int addEntry(@NonNull Entry entry, int height)
    {
        return super.addEntry(entry, height);
    }

    public <T extends AbstractWidget> T addCentered(T widget)
    {
        return addCentered(widget, defaultEntryHeight);
    }

    public <T extends AbstractWidget> T addCentered(T widget, int height)
    {
        addEntry(
            new Entry(new Entry.PositionedChild(widget, getRowWidth() / 2, widget.getY(), true)),
            height
        );
        return widget;
    }

    public MultiLineTextWidget addEmptyListHint(String text)
    {
        addEntry(new Entry());
        MultiLineTextWidget textWidget = new MultiLineTextWidget(
            Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.GRAY).withItalic(true)),
            minecraft.font
        ).setCentered(true);
        return addCentered(textWidget, textWidget.getHeight());
    }

    @Override
    public void sort(@NonNull Comparator<Entry> comparator)
    {
        super.sort(comparator);
    }

    public @Nullable Entry getHoveredEntry()
    {
        return getHovered();
    }

    @Override
    public void clearEntries()
    {
        super.clearEntries();
        setScrollAmount(0f);
    }

    public static class Entry extends ContainerObjectSelectionList.Entry<Entry>
    {
        private final List<PositionedChild> positionedChildren = Lists.newArrayList();
        private final List<AbstractWidget> widgets = Lists.newArrayList();

        public Entry() {}

        public Entry(@NonNull AbstractWidget... widgets)
        {
            for (AbstractWidget widget : widgets)
            {
                addChild(widget);
            }
        }

        public Entry(@NonNull PositionedChild... children)
        {
            for (PositionedChild child : children)
            {
                addPositionedChild(child);
            }
        }

        public void addChild(AbstractWidget widget)
        {
            addPositionedChild(new PositionedChild(widget, widget.getX(), widget.getY(), false));
        }

        public void addCenteredChild(AbstractWidget widget, int x)
        {
            addPositionedChild(new PositionedChild(widget, x, widget.getY(), true));
        }

        public void addPositionedChild(int x, int y, @NonNull AbstractWidget widget)
        {
            addPositionedChild(new PositionedChild(widget, x, y, false));
        }

        public void addPositionedChild(PositionedChild child)
        {
            positionedChildren.add(child);
            widgets.add(child.widget);
        }

        @Override
        public void extractContent(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean bl, float partialTicks)
        {
            for (PositionedChild child : positionedChildren)
            {
                child.widget.setPosition(
                    getX() + child.x + (child.isCentered ? -child.widget.getWidth()/2 : 0),
                    getContentY() + child.y
                );
                child.widget.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
            }
        }

        @Override
        public @NonNull List<? extends GuiEventListener> children()
        {
            return widgets;
        }

        @Override
        public @NonNull List<? extends NarratableEntry> narratables()
        {
            return widgets;
        }

        public record PositionedChild(@NonNull AbstractWidget widget, int x, int y, boolean isCentered) {}
    }
}