package namelessju.scathapro.gui.menus.screens.settings;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class AccessibilitySettingsScreen extends ConfigScreen
{
    public AccessibilitySettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Accessibility Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addSingleCell(settingWidgets.timeFormat.build());
        gridBuilder.addSingleCell(settingWidgets.dateFormat.build());
        gridBuilder.addFullWidth(settingWidgets.highContrastColors.build());
        gridBuilder.applyToLayout(layout);

        addDoneButtonFooter();
    }
}