package namelessju.scathapro.gui.menus.framework.widgets.sliders;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;

public class IntegerSlider extends ScathaProSlider<Integer, IntegerSlider>
{
    public static final Function<Integer, Component> COMPONENT_SUPPLIER = value -> Component.literal(Integer.toString(value));
    public static final Function<Integer, Component> SECONDS_COMPONENT_SUPPLIER
        = value -> Component.empty().append(COMPONENT_SUPPLIER.apply(value)).append("s");
    public static final Function<Integer, Component> SECONDS_COMPONENT_SUPPLIER_WITH_OFF
        = value -> value > 0 ? SECONDS_COMPONENT_SUPPLIER.apply(value) : CommonComponents.OPTION_OFF;
    public static final Function<Integer, Component> MINUTES_COMPONENT_SUPPLIER
        = value -> Component.empty().append(COMPONENT_SUPPLIER.apply(value)).append(" min");

    private final int min;
    private final int max;
    private int stepSize = 1;

    public IntegerSlider(
        int x, int y, int width, int height,
        @NotNull Component name,
        int min, int max, int initialValue,
        @NotNull ValueChangeListener<Integer, IntegerSlider> valueChangeListener
    )
    {
        super(x, y, width, height, name, COMPONENT_SUPPLIER, valueChangeListener);
        this.min = min;
        this.max = max;
        setMappedValue(initialValue);
    }

    @Override
    protected IntegerSlider self()
    {
        return this;
    }

    public IntegerSlider setStepSize(int stepSize)
    {
        this.stepSize = Math.max(1, stepSize);
        return this;
    }

    @Override
    protected Integer progressToValue()
    {
        return (min + (int) Math.round((max - min) * value));
    }

    @Override
    protected double valueToProgress(Integer value)
    {
        return (double) (value - min) / (max - min);
    }

    @Override
    protected void snapProgress()
    {
        int intRange = (max - min);
        double relativeInt = intRange * value;
        relativeInt = Math.round(relativeInt / stepSize) * stepSize;
        value = relativeInt / intRange;
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent keyEvent)
    {
        double valueBefore = value;
        if (super.keyPressed(keyEvent))
        {
            value = valueBefore;
            if (keyEvent.isLeft() || keyEvent.isRight())
            {
                setMappedValue(progressToValue() + (keyEvent.isLeft() ? -stepSize : stepSize));
            }

            return true;
        }

        return false;
    }
}