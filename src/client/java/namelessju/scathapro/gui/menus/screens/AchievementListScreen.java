package namelessju.scathapro.gui.menus.screens;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.events.framework.DataEvent;
import namelessju.scathapro.files.framework.JsonFile;
import namelessju.scathapro.gui.menus.framework.screens.ScathaProLayoutScreen;
import namelessju.scathapro.gui.menus.screens.settings.achievements.AchievementSettingsScreen;
import namelessju.scathapro.gui.menus.widgets.AchievementsList;
import namelessju.scathapro.miscellaneous.data.enums.AchievementsListFilter;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class AchievementListScreen extends ScathaProLayoutScreen
{
    private AchievementsList achievementsList = null;
    private final DataEvent.Listener<JsonFile.PrimitiveValueWithDefault<AchievementsListFilter>> listFilterChangeListener;

    public AchievementListScreen(ScathaPro scathaPro, Screen parentScreen)
    {
        super(scathaPro, Component.literal("Achievements"), true, parentScreen);

        scathaPro.config.achievements.listFilter.onValueChanged(listFilterChangeListener = _ -> {
            if (achievementsList != null) achievementsList.refresh();
        });
    }

    @Override
    protected void initLayout(@NonNull HeaderAndFooterLayout layout)
    {
        addTitleHeader();

        layout.addToContents(
            achievementsList = new AchievementsList(0, 0, width, 0, scathaPro),
            LayoutSettings::alignHorizontallyCenter
        );

        LinearLayout footerLayout = LinearLayout.vertical().spacing(4);
        LinearLayout extraWidgetsRow = footerLayout.addChild(
            LinearLayout.horizontal().spacing(10), LayoutSettings::alignHorizontallyCenter
        );
        extraWidgetsRow.addChild(scathaPro.settingWidgets.achievementsListFilter.build()).setSize(150, 20);
        extraWidgetsRow.addChild(
            subScreenButtonBuilder(Component.literal("Achievement Settings..."),
                () -> new AchievementSettingsScreen(scathaPro, this)
            ).size(150, 20).build()
        );
        footerLayout.addChild(doneButton(), LayoutSettings::alignHorizontallyCenter);
        addLayoutFooter(footerLayout);
    }

    private void updateListSize()
    {
        if (achievementsList == null) return;

        achievementsList.setWidth(width);
        int topPadding = 13;
        achievementsList.setY(getLayout().getHeaderHeight() + topPadding);
        achievementsList.setHeight(getLayout().getContentHeight() - topPadding);
    }

    @Override
    public void added()
    {
        super.added();

        if (achievementsList != null) achievementsList.added();
    }

    @Override
    protected void repositionElements()
    {
        super.repositionElements();
        updateListSize();
    }

    @Override
    public void removed()
    {
        super.removed();
        scathaPro.config.save();
    }

    @Override
    public void onClose()
    {
        super.onClose();
        scathaPro.config.achievements.listFilter.removeOnValueChanged(listFilterChangeListener);
    }
}