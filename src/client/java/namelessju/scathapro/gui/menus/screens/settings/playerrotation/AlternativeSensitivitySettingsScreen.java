package namelessju.scathapro.gui.menus.screens.settings.playerrotation;

import namelessju.scathapro.ScathaPro;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class AlternativeSensitivitySettingsScreen extends PlayerRotationSettingsScreen
{
    public AlternativeSensitivitySettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Alternative Sensitivity Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addFullWidth(settingWidgets.alternativeSensitivityKeyMapping.build());
        gridBuilder.addFullWidthWidget(settingWidgets.rotationAltSensitivity.build());
        addDoneButtonFooterWithWidget(gridBuilder.getGrid());
    }
}