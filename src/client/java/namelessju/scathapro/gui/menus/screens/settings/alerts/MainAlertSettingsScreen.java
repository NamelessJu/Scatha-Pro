package namelessju.scathapro.gui.menus.screens.settings.alerts;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.alerts.Alert;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import namelessju.scathapro.gui.menus.framework.widgets.lists.TwoColumnGuiList;
import namelessju.scathapro.gui.menus.screens.settings.alerts.customalertmode.CustomAlertModeScreen;
import namelessju.scathapro.gui.menus.widgets.SettingWidgets;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;

public class MainAlertSettingsScreen extends ConfigScreen
{
    private Button customModeButton;

    public MainAlertSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Alert Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        LinearLayout alertModeLayout = LinearLayout.horizontal().spacing(4);
        alertModeLayout.addChild(settingWidgets.alertMode.build());
        alertModeLayout.addChild(customModeButton = subScreenButton("...", CustomAlertModeScreen::new));
        customModeButton.setSize(20, 20);
        updateCustomModeButton();

        addTitleHeader(
            alertModeLayout,
            subScreenButton("Alert Title Position...", AlertTitleSettingsScreen::new)
        );


        TwoColumnGuiList list = addScrollList();
        for (Alert alert : scathaPro.alerts)
        {
            CycleButton<Boolean> enabledButton = booleanConfigButton(
                alert.alertName, alert.isEnabledConfigValue,
                _ -> alert.description != null ? tooltip(alert.description) : null,
                null
            );

            SettingWidgets.WidgetDefinition<?>[] settingsWidgets = settingWidgets.getAlertSpecificSettingsWidgets(alert);
            if (settingsWidgets != null && settingsWidgets.length > 0)
            {
                enabledButton.setRectangle(150 - 20 - 4, 20, 0, 0);
                Button configurationButton = subScreenButton("...",
                    (scathaPro, screen) -> new AlertConfigurationScreen(scathaPro, screen, alert,
                        Arrays.stream(settingsWidgets).map(SettingWidgets.WidgetDefinition::build).toArray(AbstractWidget[]::new)
                    )
                );
                configurationButton.setRectangle(20, 20, 150 - 20, 0);
                configurationButton.setTooltip(tooltip("Configure..."));
                list.addPositionedSingleColumn(enabledButton, configurationButton);
            }
            else list.addFilledSingleColumn(enabledButton);
        }


        addDoneButtonFooter();
    }

    private void updateCustomModeButton()
    {
        if (customModeButton == null) return;

        if (scathaPro.config.alerts.mode.get() == scathaPro.alertModeManager.customMode)
        {
            customModeButton.active = true;
            customModeButton.setTooltip(tooltip("Custom Alert Modes..."));
        }
        else
        {
            customModeButton.active = false;
            customModeButton.setTooltip(tooltip(
                Component.literal("Select \"Custom\" to access\ncustom alert mode settings").withColor(TextColor.YELLOW)
            ));
        }
    }
}