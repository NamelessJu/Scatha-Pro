package namelessju.scathapro.gui.menus.framework.screens;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.files.Config;
import namelessju.scathapro.files.framework.JsonFile;
import namelessju.scathapro.gui.menus.framework.widgets.sliders.FloatSlider;
import namelessju.scathapro.gui.menus.framework.widgets.sliders.IntegerSlider;
import namelessju.scathapro.gui.menus.framework.widgets.sliders.ScathaProSlider;
import namelessju.scathapro.gui.menus.widgets.SettingWidgets;
import namelessju.scathapro.miscellaneous.data.DisplayNameProvider;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public abstract class ConfigScreen extends ScathaProLayoutScreen
{
    protected final Config config;
    protected final SettingWidgets settingWidgets;

    public ConfigScreen(ScathaPro scathaPro, String title, Screen parentScreen)
    {
        super(scathaPro, Component.literal(title), true, parentScreen);
        config = scathaPro.config;
        settingWidgets = scathaPro.settingWidgets;
    }

    @Override
    public void removed()
    {
        config.save();
    }


    public static CycleButton<Boolean> booleanConfigButton(String text, JsonFile.BooleanValue booleanValue)
    {
        return booleanConfigButton(text, booleanValue, null, null);
    }

    public static CycleButton<Boolean> booleanConfigButton(String text, JsonFile.BooleanValue booleanValue,
                                                           OptionInstance.@Nullable TooltipSupplier<Boolean> tooltipSupplier,
                                                           CycleButton.@Nullable OnValueChange<Boolean> onValueChanged)
    {
        CycleButton.Builder<Boolean> builder = booleanButtonBuilder(booleanValue.get());
        if (tooltipSupplier != null) builder.withTooltip(tooltipSupplier);
        return builder.create(Component.literal(text),
            (button, value) -> {
                booleanValue.set(value);
                if (onValueChanged != null) onValueChanged.onValueChange(button, value);
                // re-update tooltip because CycleButton updates it before this handler,
                // which is a problem if the tooltip depends on the new setting value
                button.updateTooltip();
            }
        );
    }

    public static FloatSlider floatConfigSlider(String text, float min, float max,
                                                JsonFile.PrimitiveValueWithDefault<Float> configValue,
                                                ScathaProSlider.@Nullable ValueChangeListener<Float, FloatSlider> valueChangeListener)
    {
        return new FloatSlider(
            0, 0, 150, 20,
            Component.literal(text),
            min, max, configValue.get(),
            (slider, value, allowValueUpdates) -> {
                if (allowValueUpdates) configValue.set(value);
                if (valueChangeListener != null) valueChangeListener.handle(slider, value, allowValueUpdates);
            }
        );
    }

    public static IntegerSlider integerConfigSlider(String text, int min, int max,
                                                    JsonFile.PrimitiveValueWithDefault<Integer> configValue,
                                                    ScathaProSlider.@Nullable ValueChangeListener<Integer, IntegerSlider> valueChangeListener)
    {
        return new IntegerSlider(
            0, 0, 150, 20,
            Component.literal(text),
            min, max, configValue.get(),
            (slider, value, allowValueUpdates) -> {
                if (allowValueUpdates) configValue.set(value);
                if (valueChangeListener != null) valueChangeListener.handle(slider, value, allowValueUpdates);
            }
        );
    }

    public static <T extends Enum<T> & @NonNull DisplayNameProvider> CycleButton<T> enumCycleButton(
        @NonNull Class<T> enumClass, @NonNull String text,
        JsonFile.@NonNull PrimitiveValueWithDefault<T> configValue,
        OptionInstance.@Nullable TooltipSupplier<T> tooltipSupplier,
        CycleButton.@Nullable OnValueChange<T> onValueChange
    )
    {
        return CycleButton
            .builder(value -> Component.literal(value.getDisplayName()), configValue.get())
            .withValues(enumClass.getEnumConstants())
            .withTooltip(tooltipSupplier != null ? tooltipSupplier : _ -> null)
            .create(
                Component.literal(text),
                (button, value) -> {
                    configValue.set(value);
                    if (onValueChange != null) onValueChange.onValueChange(button, value);
                }
            );
    }

    public static <T extends Enum<T> & @NonNull DisplayNameProvider> CycleButton<Optional<@Nullable T>> nullableEnumCycleButton(
        @NonNull Class<@Nullable T> enumClass, @NonNull String text,
        JsonFile.@NonNull PrimitiveValueNullable<T> configValue, @Nullable String nullText,
        OptionInstance.@Nullable TooltipSupplier<Optional<@Nullable T>> tooltipSupplier,
        CycleButton.@Nullable OnValueChange<Optional<@Nullable T>> onValueChange
    )
    {
        return CycleButton
            .builder(
                optionalValue -> {
                    if (optionalValue.isPresent()) return Component.literal(optionalValue.get().getDisplayName());
                    else if (nullText != null) return Component.literal(nullText);
                    return CommonComponents.OPTION_OFF;
                },
                Optional.ofNullable(configValue.get())
            )
            .withValues(getNullableOptions(enumClass.getEnumConstants()))
            .withTooltip(tooltipSupplier != null ? tooltipSupplier : _ -> null)
            .create(
                Component.literal(text),
                (button, optionalValue) -> {
                    configValue.set(optionalValue.orElse(null));
                    if (onValueChange != null) onValueChange.onValueChange(button, optionalValue);
                }
            );
    }
}