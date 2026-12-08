package namelessju.scathapro.gui.menus.screens;

import namelessju.scathapro.Constants;
import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ScathaProLayoutScreen;
import namelessju.scathapro.util.TextUtil;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.NonNull;

import java.math.RoundingMode;
import java.util.concurrent.atomic.AtomicBoolean;

public class AverageMoneyCalculatorScreen extends ScathaProLayoutScreen
{
    private StringWidget resultLabel;
    private EditBox scathaPetPriceInput, magicFindInput, scathaRateInput;

    public AverageMoneyCalculatorScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, Component.literal("Average Scatha Money Calculator"), true, parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();

        gridBuilder.addSingleCell(new StringWidget(Component.literal("Scatha Kills Per Hour:").withColor(TextColor.RED), font), true, false);
        gridBuilder.addSingleCell(new StringWidget(Component.literal("Common Scatha Price (In M):").withColor(TextColor.YELLOW), font), true, false);
        gridBuilder.addSingleCell(scathaRateInput = makeEditBox(
            "Scatha Kills Per Hour", "...", Style.EMPTY.withColor(TextColor.RED)
        ));
        gridBuilder.addSingleCell(scathaPetPriceInput = makeEditBox(
            "Common Scatha Pet Price (In Million)", "...", Style.EMPTY
        ));
        gridBuilder.addAbsoluteGap(8);
        gridBuilder.addSingleCell(new StringWidget(Component.literal("Magic Find:").withColor(TextColor.AQUA), font), true, false);
        gridBuilder.addEmptyCell();
        gridBuilder.addSingleCell(magicFindInput = makeEditBox(
            "Magic Find", "0", Style.EMPTY.withColor(TextColor.AQUA)
        )).setTooltip(tooltip("Remember to add\nBestiary Magic Find!"));
        gridBuilder.addSingleCell(Button.builder(Component.literal("Import Saved MF"),
            _ -> setValue(magicFindInput, scathaPro.persistentDataProfileManager.getTotalMagicFind(null))
        ).build()).setTooltip(tooltip("Sets Magic Find from the saved\nScatha farming Magic Find value"));
        gridBuilder.addMultipliedGap(0.5f);
        gridBuilder.addFullWidth(resultLabel = new StringWidget(Component.empty(), font), false, false);
        gridBuilder.addFullWidth(new MultiLineTextWidget(Component.literal("""
                This is just the earned money from pet drops alone.
                Passive money from mined blocks & other drops isn't included
                in this calculation and gets added on top of this result!"""
            ).withColor(TextColor.GRAY), font
        ).setCentered(true), false, false);

        gridBuilder.applyToLayout(layout);

        addDoneButtonFooter();
    }

    @Override
    protected void init()
    {
        super.init();

        setValue(scathaPetPriceInput, scathaPro.coreManager.avgMoneyCalcScathaPrice);
        setValue(magicFindInput, scathaPro.coreManager.avgMoneyCalcMagicFind);
        setValue(scathaRateInput, scathaPro.coreManager.avgMoneyCalcScathaRate);

        calculate();
    }

    @Override
    public void removed()
    {
        super.removed();

        scathaPro.coreManager.avgMoneyCalcScathaPrice = getEditBoxNumberValue(scathaPetPriceInput, -1f);
        scathaPro.coreManager.avgMoneyCalcMagicFind = getEditBoxNumberValue(magicFindInput, -1f);
        scathaPro.coreManager.avgMoneyCalcScathaRate = getEditBoxNumberValue(scathaRateInput, -1f);

        scathaPro.persistentData.save();
    }

    private void calculate()
    {
        float price = getEditBoxNumberValue(scathaPetPriceInput, 0f);
        float scathaRate = getEditBoxNumberValue(scathaRateInput, 0f);

        float result = -1f;

        if (price > 0f && scathaRate > 0f)
        {
            float mf = getEditBoxNumberValue(magicFindInput, 0f);
            result = price / ((1f / (Constants.scathaPetBaseChance * (1f + mf / 100f))) / scathaRate);
        }

        resultLabel.setMessage(
            Component.literal("Average Scatha farming profit: ")
            .append(Component.empty().withStyle(Style.EMPTY.withUnderlined(true))
                .append(TextUtil.numberToComponentOrObf(result, 2, true, RoundingMode.HALF_UP))
                .append(" M coins/h")
            )
        );
        getLayout().arrangeElements();
    }

    private EditBox makeEditBox(String name, String hint, Style valueStyle)
    {
        AtomicBoolean isValid = new AtomicBoolean(true);
        EditBox editBox = new EditBox(font, 0, 0, Component.literal(name));
        if (hint != null) editBox.setHint(Component.literal(hint));
        // Keep first formatter so it takes priority
        editBox.addFormatter((text, _) -> {
            if (isValid.get()) return null;
            return Component.literal(text)
                .withStyle(Style.EMPTY.withColor(TextColor.RED).withItalic(true))
                .getVisualOrderText();
        });
        if (valueStyle != null) editBox.addFormatter(
            (string, _) -> FormattedCharSequence.forward(string, valueStyle)
        );
        editBox.setResponder(value -> {
            if (!value.isEmpty() && !value.equals("."))
            {
                value = value.trim();
                if (value.endsWith("d") || value.endsWith("f")) isValid.set(false);
                else
                {
                    try
                    {
                        float numberValue = Float.parseFloat(value);
                        isValid.set(numberValue >= 0f);
                    }
                    catch (NumberFormatException e)
                    {
                        isValid.set(false);
                    }
                }
            }
            else isValid.set(true);

            calculate();
        });
        return editBox;
    }

    private void setValue(EditBox editBox, Float initialValue)
    {
        if (initialValue != null && initialValue >= 0f)
        {
            editBox.setValue(TextUtil.numberToString(initialValue, 3, false));
        }
        else editBox.setValue("");
    }

    private Float getEditBoxNumberValue(EditBox editBox, Float defaultValue)
    {
        if (editBox.getValue().isBlank()) return defaultValue;
        try
        {
            return Float.parseFloat(editBox.getValue());
        }
        catch (Exception e)
        {
            return defaultValue;
        }
    }
}