package namelessju.scathapro.gui.menus.framework.widgets.sliders;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.Function;

public abstract class ScathaProSlider<T, S extends ScathaProSlider<T, S>> extends AbstractSliderButton
{
    private final @NonNull Component name;
    private @NonNull Function<T, Component> valueComponentSupplier;
    private final @NonNull ValueChangeListener<T, S> valueChangeListener;
    private @Nullable BiConsumer<S, T> clickListener = null;

    private double previousProgress = -1D;

    public ScathaProSlider(int x, int y, int width, int height,
                           @NonNull Component name, @NonNull Function<T, Component> valueComponentSupplier,
                           @NonNull ValueChangeListener<T, S> valueChangeListener
    )
    {
        super(x, y, width, height, Component.empty(), 0);
        this.name = name;
        this.valueComponentSupplier = valueComponentSupplier;
        this.valueChangeListener = valueChangeListener;
    }

    protected abstract S self();

    public S setValueComponentSupplier(@NonNull Function<T, Component> valueComponentSupplier)
    {
        this.valueComponentSupplier = valueComponentSupplier;
        updateMessage();
        return self();
    }

    public S setClickListener(@Nullable BiConsumer<S, T> clickListener)
    {
        this.clickListener = clickListener;
        return self();
    }

    public S setSliderTooltip(Tooltip tooltip)
    {
        setTooltip(tooltip);
        return self();
    }

    @Override
    protected void applyValue()
    {
        handleUpdate(true);
    }

    @Override
    public void updateMessage()
    {
        this.setMessage(Component.empty()
            .append(name)
            .append(Component.literal(": "))
            .append(valueComponentSupplier.apply(getMappedValue()))
        );
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent mouseButtonEvent, boolean bl)
    {
        super.onClick(mouseButtonEvent, bl);
        if (clickListener != null) clickListener.accept(self(), getMappedValue());
    }

    private void handleUpdate(boolean allowValueUpdates)
    {
        snapProgress();
        value = Mth.clamp(value, 0D, 1D);
        if (previousProgress >= 0D && !Mth.equal(value, previousProgress))
        {
            valueChangeListener.handle(self(), getMappedValue(), allowValueUpdates);
        }
        previousProgress = value;
    }

    public T getMappedValue()
    {
        return progressToValue();
    }

    public void setMappedValue(T mappedValue)
    {
        setMappedValue(mappedValue, true);
    }

    public void setMappedValue(T mappedValue, boolean allowValueUpdates)
    {
        this.value = Mth.clamp(valueToProgress(mappedValue), 0D, 1D);
        handleUpdate(allowValueUpdates);
        updateMessage();
    }

    protected abstract T progressToValue();
    protected abstract double valueToProgress(T floatValue);
    protected abstract void snapProgress();


    @FunctionalInterface
    public interface ValueChangeListener<T, S extends ScathaProSlider<T, S>>
    {
        void handle(S slider, T value, boolean allowValueUpdates);
    }
}