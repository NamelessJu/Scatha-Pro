package namelessju.scathapro.gui.menus.screens.settings;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class WaypointSettingsScreen extends ConfigScreen
{
    public WaypointSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Waypoint Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        GridBuilder gridBuilder = new GridBuilder();
        gridBuilder.addFullWidth(settingWidgets.waypointsScale.build());
        gridBuilder.addSingleCell(settingWidgets.markLocationKeyMapping.build());
        gridBuilder.addSingleCell(settingWidgets.removeReachedMarkedLocation.build());
        gridBuilder.applyToLayout(layout);

        addDoneButtonFooter();
    }
}