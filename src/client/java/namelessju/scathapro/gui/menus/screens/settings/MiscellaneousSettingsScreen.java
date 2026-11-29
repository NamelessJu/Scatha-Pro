package namelessju.scathapro.gui.menus.screens.settings;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import namelessju.scathapro.gui.menus.framework.widgets.lists.TwoColumnGuiList;
import namelessju.scathapro.util.TextUtil;
import namelessju.scathapro.util.TimeUtil;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import org.apache.commons.compress.utils.Lists;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class MiscellaneousSettingsScreen extends ConfigScreen
{
    private CycleButton<Boolean> googlyEyesButton;

    public MiscellaneousSettingsScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, "Miscellaneous Settings", parentScreen);
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        TwoColumnGuiList list = addScrollList();
        AtomicBoolean isEmpty = new AtomicBoolean(true);

        if (scathaPro.getProfileData().lastAprilFoolsJokeShownYear.getOr(-1) >= 0)
        {
            list.addFilledDoubleColumn(booleanConfigButton(
                "April Fools Fake Drop", config.miscellaneous.aprilFoolsFakeDropEnabled
            ));
            isEmpty.set(false);
        }

        // Unlockables
        OptionalCategoryBuilder unlockables = new OptionalCategoryBuilder("Unlockables", list);

        if (scathaPro.getProfileData().scappaModeUnlocked.get())
        {
            unlockables.addEntry(() -> {
                Button scappaModeButton = Button.builder(Component.empty(), button -> {
                        if (scathaPro.coreManager.scappaModeActiveTemp)
                        {
                            scathaPro.coreManager.scappaModeActiveTemp = false;
                        }
                        else config.unlockables.scappaModeEnabled.set(!config.unlockables.scappaModeEnabled.get());

                        scathaPro.mainOverlay.updateScappaMode();

                        updateScappaModeButtonText(button);
                        updateGooglyEyesButtonEnabled();
                        updateTitleWidget();
                        repositionElements();
                    })
                    .tooltip(tooltip(TextUtil.getRainbowText("Scappa")))
                    .build();
                updateScappaModeButtonText(scappaModeButton);
                list.addFilledDoubleColumn(scappaModeButton);
                isEmpty.set(false);
            });
        }

        if (scathaPro.getProfileData().overlayIconGooglyEyesUnlocked.get())
        {
            unlockables.addEntry(() -> {
                list.addFilledDoubleColumn(googlyEyesButton = booleanConfigButton(
                    "Overlay Icon Googly Eyes", config.unlockables.overlayIconGooglyEyesEnabled,
                    null, (_, _) -> updateGooglyEyesButtonEnabled()
                ));
                updateGooglyEyesButtonEnabled();
                isEmpty.set(false);
            });
        }

        unlockables.addAllToList();

        if (isEmpty.get())
        {
            MultiLineTextWidget textWidget = list.addEmptyListHint("Nothing here yet...");
            textWidget.setTooltip(tooltip("Some things show up here after certain conditions have been met"));
        }

        addDoneButtonFooter();
    }

    private void updateScappaModeButtonText(Button scappaModeButton)
    {
        MutableComponent component = Component.empty().append("Scappa Mode: ");
        if (scathaPro.coreManager.scappaModeActiveTemp)
        {
            component.append("Temporary");
        }
        else
        {
            boolean enabled = config.unlockables.scappaModeEnabled.get();
            component.append(enabled ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
        }
        scappaModeButton.setMessage(component);
    }

    private void updateGooglyEyesButtonEnabled()
    {
        if (googlyEyesButton == null) return;

        if (TimeUtil.isAprilFools())
        {
            googlyEyesButton.active = false;
            googlyEyesButton.setTooltip(tooltip(
                Component.literal("Googly eyes are always\nenabled on april fools day").withColor(TextColor.YELLOW)
            ));
            return;
        }

        if (scathaPro.coreManager.isScappaModeActive())
        {
            googlyEyesButton.active = false;
            googlyEyesButton.setTooltip(tooltip(
                Component.literal("Googly eyes don't apply\nto the Scappa mode icon").withColor(TextColor.YELLOW)
            ));
            return;
        }

        googlyEyesButton.active = true;
        googlyEyesButton.setTooltip(null);
    }

    private static class OptionalCategoryBuilder
    {
        private final TwoColumnGuiList list;
        private final String categoryText;
        private final List<Runnable> entries = Lists.newArrayList();

        public OptionalCategoryBuilder(String categoryText, TwoColumnGuiList list)
        {
            this.list = list;
            this.categoryText = categoryText;
        }

        public void addEntry(Runnable entry)
        {
            entries.add(entry);
        }

        public void addAllToList()
        {
            if (entries.isEmpty()) return;
            list.addTitle(Component.literal(categoryText));
            for (Runnable entry : entries) entry.run();
        }
    }
}