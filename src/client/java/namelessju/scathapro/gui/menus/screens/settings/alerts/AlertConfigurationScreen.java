package namelessju.scathapro.gui.menus.screens.settings.alerts;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.alerts.Alert;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import namelessju.scathapro.gui.menus.framework.widgets.lists.TwoColumnGuiList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class AlertConfigurationScreen extends ConfigScreen
{
    private final AbstractWidget[] configWidgets;

    public AlertConfigurationScreen(ScathaPro scathaPro, Screen parentScreen, Alert alert, AbstractWidget[] configWidgets)
    {
        super(scathaPro, alert.alertName + " Configuration", parentScreen);
        this.configWidgets = configWidgets;
    }

    @Override
    protected void initLayout(HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        TwoColumnGuiList list = addScrollList();
        if (configWidgets.length == 1)
        {
            list.addFilledCentered(configWidgets[0]);
        }
        else for (AbstractWidget widget : configWidgets)
        {
            widget.setRectangle(150, 20, 0, 0);
            list.addFilledSingleColumn(widget);
        }

        addDoneButtonFooter();
    }
}