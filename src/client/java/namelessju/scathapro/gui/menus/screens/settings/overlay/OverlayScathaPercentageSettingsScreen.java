package namelessju.scathapro.gui.menus.screens.settings.overlay;

import namelessju.scathapro.ScathaPro;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class OverlayScathaPercentageSettingsScreen extends OverlaySettingsScreen
{
    public OverlayScathaPercentageSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Overlay Scatha Percentage Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addSingleCell(settingWidgets.overlayScathaPercentageDecimalPlaces.build());
        gridBuilder.addSingleCell(settingWidgets.overlayScathaPercentageAltPosition.build());
        gridBuilder.addSingleCell(settingWidgets.overlayScathaPercentageAmountDuration.build());
        gridBuilder.addSingleCell(settingWidgets.overlayScathaPercentagePercentageDuration.build());
        addDoneButtonFooterWithWidget(gridBuilder.getGrid());
    }
}