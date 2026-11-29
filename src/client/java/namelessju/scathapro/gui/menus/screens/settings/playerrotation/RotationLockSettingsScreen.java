package namelessju.scathapro.gui.menus.screens.settings.playerrotation;

import namelessju.scathapro.ScathaPro;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class RotationLockSettingsScreen extends PlayerRotationSettingsScreen
{
    public RotationLockSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Rotation Lock Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addFullWidth(settingWidgets.lockRotationKeyMapping.build());
        gridBuilder.addSingleCell(settingWidgets.rotationLockIconOffsetX.build());
        gridBuilder.addSingleCell(settingWidgets.rotationLockIconOffsetY.build());
        addDoneButtonFooterWithWidget(gridBuilder.getGrid());
    }
}