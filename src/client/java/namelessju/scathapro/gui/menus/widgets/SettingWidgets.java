package namelessju.scathapro.gui.menus.widgets;

import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.alerts.Alert;
import namelessju.scathapro.files.framework.JsonFile;
import namelessju.scathapro.gui.menus.framework.screens.ConfigScreen;
import namelessju.scathapro.gui.menus.framework.widgets.KeyMappingButton;
import namelessju.scathapro.gui.menus.framework.widgets.sliders.FloatSlider;
import namelessju.scathapro.gui.menus.framework.widgets.sliders.IntegerSlider;
import namelessju.scathapro.gui.overlay.elements.OverlayElement;
import namelessju.scathapro.miscellaneous.data.enums.AchievementsListFilter;
import namelessju.scathapro.miscellaneous.data.enums.ChatCopyButtonMode;
import namelessju.scathapro.miscellaneous.data.enums.ChatPrefixType;
import namelessju.scathapro.miscellaneous.data.enums.DateFormat;
import namelessju.scathapro.miscellaneous.data.enums.DropMessageRarityMode;
import namelessju.scathapro.miscellaneous.data.enums.DropMessageStatMode;
import namelessju.scathapro.miscellaneous.data.enums.MaxGamblingReelFakeScathaRarity;
import namelessju.scathapro.miscellaneous.data.enums.OldLobbyAlertTriggerMode;
import namelessju.scathapro.miscellaneous.data.enums.ScathaCoordsAction;
import namelessju.scathapro.miscellaneous.data.enums.SecondaryWormStatsType;
import namelessju.scathapro.miscellaneous.data.enums.TimeFormat;
import namelessju.scathapro.sounds.instances.VolumePreviewSound;
import namelessju.scathapro.util.TextUtil;
import namelessju.scathapro.util.TimeUtil;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

@SuppressWarnings("unused")
public class SettingWidgets
{
    private static final Function<Integer, Component> TICKS_TO_SECONDS_COMPONENT_SUPPLIER
        = integer -> IntegerSlider.SECONDS_COMPONENT_SUPPLIER.apply(Math.round(integer / 20f));

    private final ScathaPro scathaPro;
    private final List<WidgetsSection> widgetSections = new ArrayList<>();



    private final WidgetsSection uncategorizedSection = new WidgetsSection(
        null, null, new String[0]
    );
    private final WidgetsSection chatSection = new WidgetsSection(
        null, "Chat Messages", new String[] {"chat", "messages"}
    );
    private final WidgetsSection soundSection = new WidgetsSection(
        null, "Sounds", new String[] {"sounds", "audio"}
    );
    private final WidgetsSection overlaySection = new WidgetsSection(
        null, "UI Overlay", new String[] {"scatha", "farming", "main", "ui", "gui", "overlay"}
    );
    private final WidgetsSection overlayPositionSection = new WidgetsSection(
        overlaySection, "Position", new String[] {"transformation"}
    );
    private final WidgetsSection overlayScathaPercentageSection = new WidgetsSection(
        overlaySection, "Scatha Percentage", new String[] {"scatha", "kills", "percentage"}
    );
    private final WidgetsSection alertsSection = new WidgetsSection(
        null, "Alerts", new String[] {"alerts", "notifications"}
    );
    private final WidgetsSection wormsSection = new WidgetsSection(
        null, "Worms", new String[] {"worms"}
    );
    private final WidgetsSection wormTexturesSection = new WidgetsSection(
        wormsSection, "Worm Textures", new String[] {"textures", "skins"}
    ).makeHeading();
    private final WidgetsSection petDropsSection = new WidgetsSection(
        null, "Scatha Pet Drop", new String[] {"scatha", "pet", "drops"}
    );
    private final WidgetsSection petDropsMessageExtensionSection = new WidgetsSection(
        petDropsSection, "Drop Message Extension", new String[] {"message", "extend", "extension", "modify", "modification"}
    );
    private final WidgetsSection petDropItemPopupSection = new WidgetsSection(
        petDropsSection, "Scatha Pet Item Popup", new String[] {"item", "popup"}
    ).makeHeading();
    private final WidgetsSection rotationSection = new WidgetsSection(
        null, "Player Rotation", new String[] {"player", "camera", "rotation"}
    );
    private final WidgetsSection rotationDisplaySection = new WidgetsSection(
        rotationSection, "Pitch/Yaw Display", new String[] {"pitch", "yaw", "display"}
    );
    private final WidgetsSection rotationLockSection = new WidgetsSection(
        rotationSection, "Rotation Lock", new String[] {"lock"}
    );
    private final WidgetsSection rotationAltSensitivitySection = new WidgetsSection(
        rotationSection, "Alternative Sensitivity", new String[] {"alternative", "sensitivity"}
    );
    private final WidgetsSection lootsharingSection = new WidgetsSection(
        null, "Loot Sharing", new String[] {"lootsharing", "sharing"}
    );
    private final WidgetsSection waypointsSection = new WidgetsSection(
        null, "Waypoints", new String[] {"waypoints", "marker"}
    );
    private final WidgetsSection gamblingReelSection = new WidgetsSection(
        null, "Scatha Gambling Reel", new String[] {"scatha", "drops", "gambling", "reel", "slot", "machine"}
    );
    private final WidgetsSection achievementsSection = new WidgetsSection(
        null, "Achievements", new String[] {"achievements"}
    );
    private final WidgetsSection achievementPinsSection = new WidgetsSection(
        achievementsSection, "Pinned Achievements", new String[] {"pinned", "pins"}
    );
    private final WidgetsSection achievementsListSection = new WidgetsSection(
        achievementsSection, "Achievements List", new String[] {"list"}
    ).makeHeading();
    private final WidgetsSection keyBindsSection = new WidgetsSection(
        null, "Key Binds", new String[] {"keybinds", "binds", "bindings", "mappings", "controls"}
    );
    private final WidgetsSection accessibilitySection = new WidgetsSection(
        null, "Accessibility", new String[] {"accessibility"}
    );
    private final WidgetsSection backupsSection = new WidgetsSection(
        null, "Backups", new String[] {"backups"}
    );



    public final WidgetDefinition<CycleButton<Boolean>> injectMenuButtons = uncategorizedSection.add(new WidgetDefinition<>(
        scathaPro -> {
            String modName = scathaPro.getModDisplayName();
            return ConfigScreen.booleanConfigButton(
                "Inject Menu Buttons", scathaPro.config.miscellaneous.showScathaProMenuButtons,
                enabled -> tooltip(
                    "Whether the " + modName + " settings & achievement buttons should be added to the vanilla menus"
                        + (!enabled ? "\n\nOFF: the menus can still be accessed using /" + scathaPro.mainCommand.getCommandName() : "")
                ),
                null
            );
        },
        new String[] {"show", "inject", "add", "menu", "buttons"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> automaticUpdateChecks = uncategorizedSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Autom. Update Checks", scathaPro.config.miscellaneous.automaticUpdateCheckEnabled,
            _ -> tooltip("Checks Modrinth for new mod versions once per game start"),
            null
        ),
        new String[] {"automatic", "update", "checks", "version"}
    ));


    public final WidgetDefinition<CycleButton<?>> chatCopyButton = chatSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.nullableEnumCycleButton(ChatCopyButtonMode.class,
            "Chat Message Copy Button", scathaPro.config.miscellaneous.chatCopyButtonMode, null,
            _ -> tooltip("Adds a clickable icon behind each chat message that copies the message content"),
            null
        ),
        new String[] {"show", "inject", "add", "menu", "buttons"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> hideWormApproachingMessage = chatSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Hide Worm Approaching Message", scathaPro.config.miscellaneous.hideWormSpawnMessage,
            _ -> tooltip("Hides Hypixel's chat message that appears when a worm is about to spawn"),
            null
        ),
        new String[] {"hide", "worm", "approaching"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> hideChestUncoveredMessage = chatSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Hide Chest Uncovered Message", scathaPro.config.miscellaneous.hideUncoveredChestMessage,
            _ -> tooltip("Hides Hypixel's chat message that appears when you uncover a treasure chest"),
            null
        ),
        new String[] {"hide", "chest", "uncovered"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> compactChestLockpickMessages = chatSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Compact Chest Lockpick Messages", scathaPro.config.miscellaneous.compactLockpickMessagesEnabled,
            _ -> tooltip("Turns Hypixel's chat messages that appear when a chest is lockpicked into a single, one-line message"),
            null
        ),
        new String[] {"compacter", "compacted", "chest", "lockpicked"}
    ));
    public final WidgetDefinition<CycleButton<?>> messagePrefix = chatSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.enumCycleButton(ChatPrefixType.class,
            scathaPro.getModDisplayName() + " Message Prefix", scathaPro.config.miscellaneous.chatPrefixType,
            value -> tooltip(Component.empty()
                .append(value.getPrefix(scathaPro))
                .append(Component.literal("Example message").withColor(TextColor.YELLOW))
            ),
            null
        ),
        new String[] {"prefix"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> dryStreakMessage = chatSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton("Dry Streak Message On Drop", scathaPro.config.miscellaneous.dryStreakMessageEnabled),
        new String[] {"dry", "streak", "on", "drop"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> wormSpawnTimerMessage = chatSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Worm Spawn Timer Message", scathaPro.config.miscellaneous.wormSpawnTimerMessageEnabled,
            _ -> tooltip("Sends a message with the elapsed time since the previous worm spawn when you spawn one"),
            null
        ),
        new String[] {"worm", "spawn", "timer"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> scathaFarmingStreakMessages = chatSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Daily Scatha Farming Streak Messages", scathaPro.config.miscellaneous.dailyStreakMessagesEnabled,
            _ -> tooltip("Sends messages when your daily Scatha farming streak changes"),
            null
        ),
        new String[] {"daily", "scatha", "farming", "streak"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> savedValueUpdateMessages = chatSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Saved Value Update Messages", scathaPro.config.miscellaneous.valueUpdatedMessagesEnabled,
            _ -> tooltip("Whether to send messages when the mod updates it's stored values by reading them from various UI elements (e.g. worm kills from bestiary)"),
            null
        ),
        new String[] {"saved", "value", "updated"}
    ));


    public final WidgetDefinition<FloatSlider> soundsVolume = soundSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.floatConfigSlider(
                scathaPro.getModDisplayName() + " Sounds Volume", 0f, 1f, scathaPro.config.sounds.volume,
                (_, value, allowValueUpdates) -> {
                    if (!allowValueUpdates) return;
                    scathaPro.config.sounds.volume.set(value);
                    playVolumePreviewSound();
                }
            )
            .setStepSize(0.01f)
            .setClickListener((_, _) -> playVolumePreviewSound())
            .setValueComponentSupplier(FloatSlider.PERCENTAGE_COMPONENT_SUPPLIER_WITH_OFF),
        new String[] {"volume", "loudness"}
    ));
    private final VolumePreviewSound volumePreviewSound;
    private void playVolumePreviewSound()
    {
        if (scathaPro.soundManager.isPlaying(volumePreviewSound)) return;
        scathaPro.soundManager.play(volumePreviewSound);
    }
    public final WidgetDefinition<CycleButton<Boolean>> muteCrystalHollowsSounds = soundSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton("Mute Crystal Hollows Sounds", scathaPro.config.sounds.muteCrystalHollowsSounds),
        new String[] {"mute", "silent", "silence", "crystal", "hollows", "cn"}
    ));
    private final BiConsumer<ScathaPro, AbstractWidget> updateKeepDragonLairSoundsConsumer = (scathaPro, widget) -> {
        if (scathaPro.config.sounds.muteCrystalHollowsSounds.get())
        {
            widget.active = true;
            widget.setTooltip(null);
        }
        else
        {
            widget.active = false;
            widget.setTooltip(Tooltip.create(
                Component.literal("Applies only when Crystal\nHollows sounds are muted").withColor(TextColor.YELLOW)
            ));
        }
    };
    public final WidgetDefinition<CycleButton<Boolean>> keepDragonsLairSounds = soundSection.add(new WidgetDefinition<>(
        scathaPro -> {
            CycleButton<Boolean> button = ConfigScreen.booleanConfigButton(
                "Keep Golden Dragon's Lair Sounds", scathaPro.config.sounds.keepDragonLairSounds
            );
            updateKeepDragonLairSoundsConsumer.accept(scathaPro, button);
            return button;
        },
        new String[] {"keep", "dragons", "dragon's", "lair"}
    ));


    public final WidgetDefinition<CycleButton<Boolean>> automaticBackups = backupsSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Automatic Backups", scathaPro.config.miscellaneous.automaticBackupsEnabled,
            _ -> tooltip("Creates a full backup of this mod's save files when a new version is installed"),
            null
        ),
        new String[] {"automatic"}
    ));
    public final WidgetDefinition<IntegerSlider> maxFullBackups = backupsSection.add(new WidgetDefinition<>(
        scathaPro -> new IntegerSlider(
                0, 0, 150, 20,
                Component.literal("Max. Full Backups"),
                2, 25, scathaPro.config.miscellaneous.fullBackupsLimit.get(),
                (_, value, allowValueUpdates) -> {
                    if (allowValueUpdates) scathaPro.config.miscellaneous.fullBackupsLimit.set(value > 2 ? value : 0);
                }
            )
            .setValueComponentSupplier(
                integer -> integer > 2 ? IntegerSlider.COMPONENT_SUPPLIER.apply(integer) : Component.literal("No Limit")
            )
            .setSliderTooltip(tooltip(
                "Deletes the oldest full backup(s) once the total amount of full backups exceeds this limit\n"
                + "(Changing this setting doesn't immediately trigger deletions, it takes effect whenever the next full backup is made)"
            )),
        new String[] {"maximum", "maximal", "full", "limit"}
    ));


    public final WidgetDefinition<CycleButton<Boolean>> overlayEnabled = overlaySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton("Scatha Farming Overlay", scathaPro.config.overlay.enabled),
        new String[] {"enabled", "visible", "visibility"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> overlayShowImmediately = overlaySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton("Show Immediately", scathaPro.config.overlay.showImmediately,
            _ -> tooltip("Usually the overlay is hidden until you spawn the first worm of a lobby.\n"
                + "Enabling this will show it immediately upon entering the Crystal Hollows."),
            (_, isEnabled) -> {
                if (isEnabled) scathaPro.mainOverlay.setShown(true);
            }
        ),
        new String[] {"shown", "visible", "visibility", "immediately"}
    ));
    public final WidgetDefinition<CycleButton<?>> overlayWormStatsType = overlaySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.enumCycleButton(
            SecondaryWormStatsType.class, "Worm Stats Per", scathaPro.config.overlay.statsType, null, null
        ),
        new String[] {"secondary", "worm", "stats", "type", "per"}
    ));


    public final WidgetDefinition<FloatSlider> overlayPositionX = overlayPositionSection.add(new WidgetDefinition<>(
        scathaPro -> screenPositionSlider("X Position", scathaPro.config.overlay.positionX),
        new String[] {"position", "location", "x", "horizontal"}
    ));
    public final WidgetDefinition<FloatSlider> overlayPositionY = overlayPositionSection.add(new WidgetDefinition<>(
        scathaPro -> screenPositionSlider("Y Position", scathaPro.config.overlay.positionY),
        new String[] {"position", "location", "y", "vertical"}
    ));
    public final WidgetDefinition<FloatSlider> overlayScale = overlayPositionSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.floatConfigSlider("Scale", 0.25f, 1.75f, scathaPro.config.overlay.scale, null)
            .setStepSize(0.05f).setValueComponentSupplier(FloatSlider.PERCENTAGE_COMPONENT_SUPPLIER),
        new String[] {"scale", "size", "zoom"}
    ));
    public final WidgetDefinition<CycleButton<?>> overlayAlignment = overlayPositionSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.nullableEnumCycleButton(
            OverlayElement.Alignment.class, "Alignment", scathaPro.config.overlay.alignmentOverride,
            "Automatic", null, null
        ),
        new String[] {"alignment"}
    ));


    public final WidgetDefinition<IntegerSlider> overlayScathaPercentageDecimalPlaces = overlayScathaPercentageSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.integerConfigSlider(
            "Decimal Places", 0, 3, scathaPro.config.overlay.scathaPercentageDecimalPlaces, null
        ),
        new String[] {"decimal", "places"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> overlayScathaPercentageAltPosition = overlayScathaPercentageSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Move Behind Total Kills", scathaPro.config.overlay.scathaPercentageAlternativePositionEnabled
        ),
        new String[] {"alternative", "position", "move", "behind", "total", "kills"}
    ));
    private final BiConsumer<ScathaPro, AbstractWidget> updateOverlayScathaPercentageNonAltPosConsumer = (scathaPro, widget) -> {
        if (scathaPro.config.overlay.scathaPercentageAlternativePositionEnabled.get())
        {
            widget.active = false;
            widget.setTooltip(tooltip(
                Component.literal("Doesn't apply when displayed behind total kills").withColor(TextColor.YELLOW)
            ));
        }
        else
        {
            widget.active = true;
            widget.setTooltip(null);
        }
    };
    public final WidgetDefinition<IntegerSlider> overlayScathaPercentageAmountDuration = overlayScathaPercentageSection.add(new WidgetDefinition<>(
        scathaPro -> {
            IntegerSlider slider = ConfigScreen.integerConfigSlider(
                "Amount Duration", 1, 10, scathaPro.config.overlay.scathaPercentageCycleAmountDuration, null
            ).setValueComponentSupplier(IntegerSlider.SECONDS_COMPONENT_SUPPLIER_WITH_OFF);
            updateOverlayScathaPercentageNonAltPosConsumer.accept(scathaPro, slider);
            return slider;
        },
        new String[] {"amount", "duration", "length", "time", "seconds"}
    ));
    public final WidgetDefinition<IntegerSlider> overlayScathaPercentagePercentageDuration = overlayScathaPercentageSection.add(new WidgetDefinition<>(
        scathaPro ->
        {
            IntegerSlider slider = ConfigScreen.integerConfigSlider(
                "Percentage Duration", 0, 10, scathaPro.config.overlay.scathaPercentageCyclePercentageDuration, null
            ).setValueComponentSupplier(IntegerSlider.SECONDS_COMPONENT_SUPPLIER_WITH_OFF);
            updateOverlayScathaPercentageNonAltPosConsumer.accept(scathaPro, slider);
            return slider;
        },
        new String[] {"percentage", "duration", "length", "time", "seconds"}
    ));


    public final WidgetDefinition<CycleButton<?>> alertMode = alertsSection.add(new WidgetDefinition<>(
        scathaPro -> CycleButton.builder(value -> Component.literal(value.name), scathaPro.config.alerts.mode.get())
            .withValues(scathaPro.alertModeManager.getAllModes())
            .withTooltip(_ -> tooltip("Plays different sounds\n(and titles in custom mode)"))
            .create(
                0, 0, 150 - 4 - 20, 20, Component.literal("Alert Mode"),
                (_, value) -> scathaPro.config.alerts.mode.set(value)
            ),
        new String[] {"mode", "sounds"}
    ));

    public final WidgetDefinition<IntegerSlider> bedrockWallAlertTriggerDistance = new WidgetDefinition<>(
        scathaPro -> ConfigScreen.integerConfigSlider(
                "Trigger Distance", 0, 50, scathaPro.config.alerts.bedrockWallAlertTriggerDistance, null
            )
            .setValueComponentSupplier(
                value -> Component.empty()
                    .append(IntegerSlider.COMPONENT_SUPPLIER.apply(value))
                    .append(value == 1 ? " Block" : " Blocks")
            ),
        new String[] {"bedrock", "wall", "alert", "trigger", "distance", "blocks"}
    );
    public final WidgetDefinition<IntegerSlider> crawlingAlertTriggerDelay = new WidgetDefinition<>(
        scathaPro -> new IntegerSlider(
                0, 0, 150, 20,
                Component.literal("Trigger Delay"),
                0, 10, Math.round(scathaPro.config.alerts.crawlingAlertTriggerDelayTicks.get() / 20f),
                (_, value, allowValueUpdates) -> {
                    if (allowValueUpdates) scathaPro.config.alerts.crawlingAlertTriggerDelayTicks.set(value * 20);
                }
            ).setValueComponentSupplier(IntegerSlider.SECONDS_COMPONENT_SUPPLIER),
        new String[] {"crawling", "alert", "trigger", "delay", "seconds"}
    );
    public final WidgetDefinition<IntegerSlider> crawlingAlertTriggerInterval = new WidgetDefinition<>(
        scathaPro -> new IntegerSlider(
                0, 0, 150, 20,
                Component.literal("Trigger Interval"),
                1, 10, Math.round(scathaPro.config.alerts.crawlingAlertTriggerIntervalTicks.get() / 20f),
                (_, value, allowValueUpdates) -> {
                    if (allowValueUpdates) scathaPro.config.alerts.crawlingAlertTriggerIntervalTicks.set(value * 20);
                }
            ).setValueComponentSupplier(IntegerSlider.SECONDS_COMPONENT_SUPPLIER),
        new String[] {"crawling", "alert", "trigger", "interval", "repeat", "seconds"}
    );
    public final WidgetDefinition<IntegerSlider> oldLobbyAlertTriggerDay = new WidgetDefinition<>(
        scathaPro -> ConfigScreen.integerConfigSlider(
            "Trigger Day", 1, 30, scathaPro.config.alerts.oldLobbyAlertTriggerDay, null
        ),
        new String[] {"old", "lobby", "alert", "trigger", "day"}
    );
    public final WidgetDefinition<CycleButton<?>> oldLobbyAlertTriggerMode = new WidgetDefinition<>(
        scathaPro -> ConfigScreen.enumCycleButton(
            OldLobbyAlertTriggerMode.class, "Trigger On", scathaPro.config.alerts.oldLobbyAlertTriggerMode,
            null, null
        ),
        new String[] {"old", "lobby", "alert", "trigger", "on"}
    );
    public final WidgetDefinition<IntegerSlider> highHeatAlertTriggerValue = new WidgetDefinition<>(
        scathaPro -> ConfigScreen.integerConfigSlider(
            "Trigger Heat Value", 90, 100, scathaPro.config.alerts.highHeatAlertTriggerValue, null
        ),
        new String[] {"high", "heat", "alert", "trigger", "value", "threshold"}
    );
    public final WidgetDefinition<IntegerSlider> antiSleepAlertIntervalMin = new WidgetDefinition<>(
        scathaPro -> new IntegerSlider(
                0, 0, 150, 20,
                Component.literal("Interval Minimum"),
                0, 60, scathaPro.config.alerts.antiSleepAlertIntervalMinutes.min(),
                (_, value, allowValueUpdates) -> {
                    if (allowValueUpdates) scathaPro.config.alerts.antiSleepAlertIntervalMinutes.setMin(value);
                }
            ).setValueComponentSupplier(IntegerSlider.MINUTES_COMPONENT_SUPPLIER),
        new String[] {"anti", "sleep", "alert", "trigger", "interval", "repeat", "minutes", "minimum"}
    );
    public final WidgetDefinition<IntegerSlider> antiSleepAlertIntervalMax = new WidgetDefinition<>(
        scathaPro -> new IntegerSlider(
                0, 0, 150, 20,
                Component.literal("Interval Maximum"),
                1, 60, scathaPro.config.alerts.antiSleepAlertIntervalMinutes.max(),
                (_, value, allowValueUpdates) -> {
                    if (allowValueUpdates) scathaPro.config.alerts.antiSleepAlertIntervalMinutes.setMax(value);
                }
            ).setValueComponentSupplier(IntegerSlider.MINUTES_COMPONENT_SUPPLIER),
        new String[] {"anti", "sleep", "alert", "trigger", "interval", "repeat", "minutes", "maximum"}
    );


    public final WidgetDefinition<CycleButton<Boolean>> wormsShowLifetimeLeft = wormsSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Show Lifetime Left", scathaPro.config.worms.showLifetimeLeft,
            _ -> tooltip("Displays the amount of seconds left before a worm will despawn above it's nametag"),
            null
        ),
        new String[] {"show", "lifetime", "despawn", "timer", "left", "remaining"}
    ));

    public final WidgetDefinition<CycleButton<Boolean>> wormsRevertStonewormTexture = wormTexturesSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Revert Stoneworm", scathaPro.config.worms.revertStonewormTexture,
            _ -> tooltip("Replaces the new Stoneworm texture with the old one (= the same as Scathas)"),
            null
        ),
        new String[] {"revert", "stoneworm", "regular", "old"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> wormsSeasonalWormTextures = wormTexturesSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Seasonal Worm Textures", scathaPro.config.worms.seasonalWormTexturesEnabled,
            _ -> tooltip("Replaces the textures for Stoneworms and Scathas with seasonal variants on certain dates, along with some matching particle effects"),
            null
        ),
        new String[] {"seasonal", "christmas", "xmas", "halloween", "particles"}
    ));


    public final WidgetDefinition<CycleButton<Boolean>> petDropFirework = petDropsSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Firework Explosion", scathaPro.config.petDrop.fireworkEnabled,
            _ -> tooltip("Explodes a firework in front of you, colored to match the dropped rarity"),
            null
        ),
        new String[] {"firework", "explosion", "sparkle", "effect"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> petDropAutoScreenshot = petDropsSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton("Automatic Screenshot", scathaPro.config.petDrop.automaticScreenshotEnabled),
        new String[] {"automatic", "screenshot"}
    ));

    public final WidgetDefinition<CycleButton<?>> petDropMessageExtensionAddRarity = petDropsMessageExtensionSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.nullableEnumCycleButton(
            DropMessageRarityMode.class, "Add Scatha Rarity Text",
            scathaPro.config.miscellaneous.dropMessageRarityMode, null,
            null, null
        ),
        new String[] {"add", "scatha", "rarity", "text"}
    ));
    private final BiConsumer<ScathaPro, AbstractWidget> updateDropMessageColoredRarityConsumer = (scathaPro, widget) -> {
        if (scathaPro.config.miscellaneous.dropMessageRarityMode.get() != null)
        {
            widget.active = true;
            widget.setTooltip(null);
        }
        else
        {
            widget.active = false;
            widget.setTooltip(tooltip(
                Component.literal("Applies only when the rarity text is added").withColor(TextColor.YELLOW)
            ));
        }
    };
    public final WidgetDefinition<CycleButton<Boolean>> petDropMessageExtensionColoredRarity = petDropsMessageExtensionSection.add(new WidgetDefinition<>(
        scathaPro -> {
            CycleButton<Boolean> button = ConfigScreen.booleanConfigButton(
                "Colored Rarity", scathaPro.config.miscellaneous.dropMessageRarityColored
            );
            updateDropMessageColoredRarityConsumer.accept(scathaPro, button);
            return button;
        },
        new String[] {"colored", "rarity"}
    ));
    private final BiConsumer<ScathaPro, AbstractWidget> updateDropMessageEmphasizedRarityConsumer = (scathaPro, widget) -> {
        if (scathaPro.config.miscellaneous.dropMessageRarityMode.get() != null)
        {
            widget.active = true;
            widget.setTooltip(null);
        }
        else
        {
            widget.active = false;
            widget.setTooltip(tooltip(
                Component.literal("Applies only when the rarity text is added").withColor(TextColor.YELLOW)
            ));
        }
    };
    public final WidgetDefinition<CycleButton<Boolean>> petDropMessageExtensionEmphasizedRarity = petDropsMessageExtensionSection.add(new WidgetDefinition<>(
        scathaPro -> {
            CycleButton<Boolean> button = ConfigScreen.booleanConfigButton(
                "Emphasized Rarity", scathaPro.config.miscellaneous.dropMessageRarityUppercase
            );
            updateDropMessageEmphasizedRarityConsumer.accept(scathaPro, button);
            return button;
        },
        new String[] {"emphasized", "bold", "uppercase", "rarity"}
    ));
    public final WidgetDefinition<CycleButton<?>> petDropMessageExtensionMagicFindMode = petDropsMessageExtensionSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.nullableEnumCycleButton(
            DropMessageStatMode.class, "Add Magic Find",
            scathaPro.config.miscellaneous.dropMessageMagicFindMode, null,
            null, null
        ),
        new String[] {"add", "magic", "find", "mf"}
    ));
    public final WidgetDefinition<CycleButton<?>> petDropMessageExtensionPetLuckMode = petDropsMessageExtensionSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.nullableEnumCycleButton(
            DropMessageStatMode.class, "Add Pet Luck",
            scathaPro.config.miscellaneous.dropMessagePetLuckMode, null,
            null, null
        ),
        new String[] {"add", "pet", "luck", "pl"}
    ));
    public final WidgetDefinition<CycleButton<?>> petDropMessageExtensionEMFMode = petDropsMessageExtensionSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.nullableEnumCycleButton(
            DropMessageStatMode.class, "Add Effective Magic Find",
            scathaPro.config.miscellaneous.dropMessageEmfMode, null,
            _ -> tooltip("EMF (\"Effective Magic Find\"):\nMagic Find + Pet Luck combined"),
            null
        ),
        new String[] {"add", "effective", "magic", "find", "emf"}
    ));

    public final WidgetDefinition<CycleButton<Boolean>> petDropItemPopupEnabled = petDropItemPopupSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Scatha Pet Item Popup", scathaPro.config.petDrop.itemPopupEnabled,
            _ -> tooltip("Pops up the Scatha pet item when you drop one, similar to Totems of Undying"),
            null
        ),
        new String[] {"totem", "of", "undying", "enabled"}
    ));
    public final WidgetDefinition<IntegerSlider> petDropItemPopupAnimationDuration = petDropItemPopupSection.add(new WidgetDefinition<>(
        scathaPro -> new IntegerSlider(
            0, 0, 150, 20,
            Component.literal("Popup Animation Length"),
            1, 10, Math.round(scathaPro.config.petDrop.itemPopupAnimationTicks.get() / 20f),
            (_, value, allowValueUpdates) -> {
                if (allowValueUpdates) scathaPro.config.petDrop.itemPopupAnimationTicks.set(value * 20);
            }
        ).setValueComponentSupplier(IntegerSlider.SECONDS_COMPONENT_SUPPLIER),
        new String[] {"animation", "length", "duration", "time", "seconds"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> petDropItemPopupAlrRotAnimCurve = petDropItemPopupSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Slower Popup Rotation", scathaPro.config.petDrop.itemPopupUseAltRotAnimCurve,
            _ -> tooltip("Rotates the item more evenly instead of rapidly speeding up and slowing down at the start and end"),
            null
        ),
        new String[] {"totem", "slower", "rotation"}
    ));


    public final WidgetDefinition<CycleButton<Boolean>> altCrosshairLayout = rotationSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Alternative Layout", scathaPro.config.miscellaneous.alternativeCrosshairLayoutEnabled,
            _ -> tooltip("Makes space for the attack indicator"),
            null
        ),
        new String[] {"alternative", "crosshair", "overlay", "layout"}
    ));

    public final WidgetDefinition<CycleButton<Boolean>> rotationDisplayEnabled = rotationDisplaySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton("Pitch/Yaw Display", scathaPro.config.miscellaneous.rotationAnglesEnabled),
        new String[] {"pitch", "yaw", "display"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> rotationDisplayYawOnly = rotationDisplaySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Show Yaw Only", scathaPro.config.miscellaneous.rotationAnglesYawOnly,
            _ -> tooltip("Yaw = left/right rotation"),
            null
        ),
        new String[] {"yaw", "only", "horizontal", "left", "right"}
    ));
    public final WidgetDefinition<IntegerSlider> rotationDisplayDecimalPlaces = rotationDisplaySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.integerConfigSlider(
            "Decimal Places", 0, 3,
            scathaPro.config.miscellaneous.rotationAnglesDecimalPlaces, null
        ),
        new String[] {"decimal", "places"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> rotationDisplayMinimalYaw = rotationDisplaySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Shorter Yaw", scathaPro.config.miscellaneous.rotationAnglesMinimalYawEnabled,
            _ -> tooltip("Hides the tens and hundreds places of the yaw value"),
            null
        ),
        new String[] {"minimal", "reduced", "shortened", "abbreviated", "yaw"}
    ));

    public final WidgetDefinition<IntegerSlider> rotationLockIconOffsetX = rotationLockSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.integerConfigSlider(
            "Lock Offset X", -50, 50, scathaPro.config.miscellaneous.rotationLockIconOffsetX, null
        ),
        new String[] {"lock", "icon", "symbol", "offset", "x", "horizontal"}
    ));
    public final WidgetDefinition<IntegerSlider> rotationLockIconOffsetY = rotationLockSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.integerConfigSlider(
            "Lock Offset Y", -50, 50, scathaPro.config.miscellaneous.rotationLockIconOffsetY, null
        ),
        new String[] {"lock", "icon", "symbol", "offset", "y", "horizontal"}
    ));

    public final WidgetDefinition<FloatSlider> rotationAltSensitivity = rotationAltSensitivitySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.floatConfigSlider(
                "Alternative Sensitivity", 0f, 1f,
                scathaPro.config.miscellaneous.alternativeSensitivity, null
            )
            .setStepSize(0.005f)
            .setValueComponentSupplier(value -> {
                if (value <= 0f) return Component.translatable("options.sensitivity.min");
                if (value >= 1f) return Component.translatable("options.sensitivity.max");
                return FloatSlider.PERCENTAGE_COMPONENT_SUPPLIER.apply(value * 2f);
            })
            .setSliderTooltip(tooltip(
                "The key binding of the same name replaces the main sensitivity with this one while the key is being held"
            )),
        new String[] {"alternative", "sensitivity"}
    ));

    public final WidgetDefinition<CycleButton<?>> partyChatScathaCoordsAction = lootsharingSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.nullableEnumCycleButton(
            ScathaCoordsAction.class, "Party Chat Scatha Coords Action",
            scathaPro.config.lootSharing.partyChatScathaCoordsAction, null,
            newValue -> {
                MutableComponent component = Component.literal("An action to trigger on Scatha spawn for sharing it's coordinates");
                if (newValue.isPresent())
                {
                    ScathaCoordsAction action = newValue.get();
                    if (action.explanation != null) component.append("\n\n" + action.getDisplayName() + ": ").append(action.explanation);
                }
                return tooltip(component);
            },
            null
        ),
        new String[] {"party", "chat", "scatha", "coords", "coordinates", "action"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> partyChatScathaCoordsWaypoint = lootsharingSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Party Chat Scatha Coords Waypoint", scathaPro.config.lootSharing.partyChatScathaCoordsWaypointEnabled,
            _ -> tooltip("Creates a waypoint to Scatha coordinates sent to the party chat"),
            null
        ),
        new String[] {"party", "chat", "scatha", "coords", "waypoint", "marker"}
    ));


    public final WidgetDefinition<FloatSlider> waypointsScale = waypointsSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.floatConfigSlider(
                "Scale", 0.25f, 1.75f, scathaPro.config.waypoints.scale, null
            )
            .setStepSize(0.05f).setValueComponentSupplier(FloatSlider.PERCENTAGE_COMPONENT_SUPPLIER)
            .setSliderTooltip(tooltip("A multiplier applied on top of the GUI scale")),
        new String[] {"scale", "size"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> removeReachedMarkedLocation = waypointsSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton("Remove Reached Marker", scathaPro.config.waypoints.removeReachedMarkedLocation),
        new String[] {"remove", "delete", "reached", "marker", "marked", "location", "position"}
    ));


    public final WidgetDefinition<CycleButton<Boolean>> gamblingReelEnabled = gamblingReelSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Gambling Reel Enabled", scathaPro.config.miscellaneous.dropsGamblingReelEnabled,
            _ -> tooltip(Component.empty()
                .append("Shows a gambling reel overlay when killing a Scatha that rolls for the drops.\n(Lands on an actual item you dropped)")
                .append(Component.literal("\n\nNote: I discourage from real gambling with money!").withColor(TextColor.YELLOW))
            ),
            null
        ),
        new String[] {"remove", "delete", "reached", "marker", "marked", "location", "position"}
    ));
    public final WidgetDefinition<FloatSlider> gamblingReelScale = gamblingReelSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.floatConfigSlider(
                "Scale", 0.5f, 1.5f, scathaPro.config.miscellaneous.dropsGamblingReelScaleMultiplier, null
            )
            .setStepSize(0.01f)
            .setValueComponentSupplier(FloatSlider.PERCENTAGE_COMPONENT_SUPPLIER),
        new String[] {"scale", "size"}
    ));
    public final WidgetDefinition<IntegerSlider> gamblingReelDurationMin = gamblingReelSection.add(new WidgetDefinition<>(
        scathaPro -> new IntegerSlider(
            0, 0, 150, 20,
            Component.literal("Animation Duration Min"),
            1, 10*20, scathaPro.config.miscellaneous.dropsGamblingReelAnimationTicks.min(),
            (_, value, allowValueUpdates) -> {
                if (allowValueUpdates) scathaPro.config.miscellaneous.dropsGamblingReelAnimationTicks.setMin(value);
            }
        ).setStepSize(20).setValueComponentSupplier(TICKS_TO_SECONDS_COMPONENT_SUPPLIER),
        new String[] {"animation", "duration", "length", "time", "minimum", "seconds"}
    ));
    public final WidgetDefinition<IntegerSlider> gamblingReelDurationMax = gamblingReelSection.add(new WidgetDefinition<>(
        scathaPro -> new IntegerSlider(
            0, 0, 150, 20,
            Component.literal("Animation Duration Max"),
            1, 10*20, scathaPro.config.miscellaneous.dropsGamblingReelAnimationTicks.max(),
            (_, value, allowValueUpdates) -> {
                if (allowValueUpdates) scathaPro.config.miscellaneous.dropsGamblingReelAnimationTicks.setMax(value);
            }
        ).setStepSize(20).setValueComponentSupplier(TICKS_TO_SECONDS_COMPONENT_SUPPLIER),
        new String[] {"animation", "duration", "length", "time", "maximum", "seconds"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> gamblingReelRandomOffset = gamblingReelSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Apply Random Offset", scathaPro.config.miscellaneous.dropsGamblingReelApplyRandomOffset,
            _ -> tooltip("""
                When enabled, the selector bar will end up at a random position on the winning slot.
                When disabled, it will always stop exactly in the middle of the slot."""
            ),
            null
        ),
        new String[] {"apply", "random", "offset"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> gamblingReelHideRarity = gamblingReelSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Hide Pet Rarity", scathaPro.config.miscellaneous.dropsGamblingReelHidePetRarity,
            _ -> tooltip("Hides the rarities of any pet on the wheel (including the winning slot!)"),
            null
        ),
        new String[] {"hide", "pet", "rarity"}
    ));
    public final WidgetDefinition<CycleButton<?>> gamblingReelMaxFakeRarity = gamblingReelSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.enumCycleButton(
            MaxGamblingReelFakeScathaRarity.class, "Maximum Fake Pet Rarity",
            scathaPro.config.miscellaneous.dropsGamblingReelMaxFakeScathaRarity,
            _ -> tooltip("The highest rarity of Scatha pets that may be used to fill the non-winning slots that are scrolled past"),
            null
        ),
        new String[] {"maximum", "fake", "pet", "rarity"}
    ));


    public final WidgetDefinition<CycleButton<Boolean>> achievementsUnlockAlerts = achievementsSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton("Unlock Alerts", scathaPro.config.achievements.playAlerts),
        new String[] {"unlock", "alerts", "notifications"}
    ));
    private final BiConsumer<ScathaPro, CycleButton<Boolean>> updateAchievementsRepeatedUnlockAlertsConsumer = (scathaPro, button) -> {
        if (scathaPro.config.achievements.playAlerts.get())
        {
            button.active = true;
            button.setTooltip(tooltip("Whether to play unlock alerts for achievements getting repeated"));
        }
        else
        {
            button.active = false;
            button.setTooltip(tooltip(
                Component.literal("Applies only when achievement unlock alerts are enabled in general").withColor(TextColor.YELLOW)
            ));
        }
    };
    public final WidgetDefinition<CycleButton<Boolean>> achievementsRepeatedUnlockAlerts = achievementsSection.add(new WidgetDefinition<>(
        scathaPro -> {
            CycleButton<Boolean> button = ConfigScreen.booleanConfigButton(
                "Repeated Unlock Alerts", scathaPro.config.achievements.playRepeatAlerts, null, null
            );
            updateAchievementsRepeatedUnlockAlertsConsumer.accept(scathaPro, button);
            return button;
        },
        new String[] {"repeated", "unlock", "alerts", "notifications"}
    ));

    public final WidgetDefinition<FloatSlider> achievementPinsPositionX = achievementPinsSection.add(new WidgetDefinition<>(
        scathaPro -> screenPositionSlider("X Position", scathaPro.config.achievements.pinsOverlayPositionX),
        new String[] {"position", "location", "x", "horizontal"}
    ));
    public final WidgetDefinition<FloatSlider> achievementPinsPositionY = achievementPinsSection.add(new WidgetDefinition<>(
        scathaPro -> screenPositionSlider("Y Position", scathaPro.config.achievements.pinsOverlayPositionY),
        new String[] {"position", "location", "y", "vertical"}
    ));
    public final WidgetDefinition<FloatSlider> achievementPinsScale = achievementPinsSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.floatConfigSlider(
            "Scale",
            0.25f, 1.75f, scathaPro.config.achievements.pinsOverlayScale,
            null
        ).setStepSize(0.01f).setValueComponentSupplier(FloatSlider.PERCENTAGE_COMPONENT_SUPPLIER),
        new String[] {"scale", "size", "zoom"}
    ));
    public final WidgetDefinition<IntegerSlider> achievementPinsNameSeconds = achievementPinsSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.integerConfigSlider(
            "Name Duration", 0, 10, scathaPro.config.achievements.pinsTextCycleNameSeconds, null
        ).setValueComponentSupplier(IntegerSlider.SECONDS_COMPONENT_SUPPLIER_WITH_OFF),
        new String[] {"name", "duration", "length", "time", "seconds"}
    ));
    public final WidgetDefinition<IntegerSlider> achievementPinsDescriptionSeconds = achievementPinsSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.integerConfigSlider(
                "Description Duration", 1, 10, scathaPro.config.achievements.pinsTextCycleDescriptionSeconds, null
            )
            .setValueComponentSupplier(IntegerSlider.SECONDS_COMPONENT_SUPPLIER_WITH_OFF)
            .setSliderTooltip(tooltip("Note: the description is never shown for locked secret achievements")),
        new String[] {"description", "duration", "length", "time", "seconds"}
    ));

    public final WidgetDefinition<CycleButton<AchievementsListFilter>> achievementsListFilter = achievementsListSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.enumCycleButton(
            AchievementsListFilter.class, "Show", scathaPro.config.achievements.listFilter,
            null, null
        ),
        new String[] {"show"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> achievementsListPreOpenCategories = achievementsListSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "Pre-Open List Categories", scathaPro.config.achievements.listPreOpenCategories,
            _ -> tooltip("Automatically opens all categories when opening the achievement list"),
            null
        ),
        new String[] {"pre-open", "open", "list", "categories", "sections"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> achievementsListShowNonUnlockedBonusAchievements = achievementsListSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton("Show Locked Bonus Achievements", scathaPro.config.achievements.listShowBonusAchievements),
        new String[] {"show", "display", "hide", "locked", "non-unlocked", "non", "unlocked", "bonus"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> achievementsListShowRepeatCounts = achievementsListSection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton("Show Repeat Counts And Progress", scathaPro.config.achievements.listShowRepeatCounts),
        new String[] {"show", "display", "hide", "repeat", "counts", "amounts", "and", "progress"}
    ));


    public final WidgetDefinition<KeyMappingButton> toggleOverlayKeyMapping = keyBindsSection.add(new WidgetDefinition<>(
        scathaPro -> new KeyMappingButton(0, 0, 150, 20, scathaPro.inputManager.toggleOverlayKeyMapping),
        new String[] {"toggle", "scatha", "farming", "main", "ui", "gui", "overlay", "enabled"}
    ));
    public final WidgetDefinition<KeyMappingButton> toggleOverlayVisibilityKeyMapping = keyBindsSection.add(new WidgetDefinition<>(
        scathaPro -> new KeyMappingButton(0, 0, 150, 20, scathaPro.inputManager.toggleOverlayVisibilityKeyMapping),
        new String[] {"toggle", "scatha", "farming", "main", "ui", "gui", "overlay", "visibility", "visible"}
    ));
    public final WidgetDefinition<KeyMappingButton> cycleSelectedWormStatsTypeKeyMapping = keyBindsSection.add(new WidgetDefinition<>(
        scathaPro -> new KeyMappingButton(0, 0, 150, 20, scathaPro.inputManager.cycleSelectedWormStatsTypeKeyMapping),
        new String[] {"cycle", "worm", "stats", "type"}
    ));
    public final WidgetDefinition<KeyMappingButton> lockRotationKeyMapping = keyBindsSection.add(new WidgetDefinition<>(
        scathaPro -> new KeyMappingButton(0, 0, 150, 20, scathaPro.inputManager.lockRotationKeyMapping),
        new String[] {"lock", "camera", "rotation"}
    ));
    public final WidgetDefinition<KeyMappingButton> toggleRotationAnglesKeyMapping = keyBindsSection.add(new WidgetDefinition<>(
        scathaPro -> new KeyMappingButton(0, 0, 150, 20, scathaPro.inputManager.toggleRotationAnglesKeyMapping),
        new String[] {"toggle", "pitch", "yaw", "display", "ui", "gui", "overlay", "rotation", "angles"}
    ));
    public final WidgetDefinition<KeyMappingButton> alternativeSensitivityKeyMapping = keyBindsSection.add(new WidgetDefinition<>(
        scathaPro -> new KeyMappingButton(0, 0, 150, 20, scathaPro.inputManager.alternativeSensitivityKeyMapping),
        new String[] {"alternative", "sensitivity"}
    ));
    public final WidgetDefinition<KeyMappingButton> skipGamblingReelKeyMapping = keyBindsSection.add(new WidgetDefinition<>(
        scathaPro -> new KeyMappingButton(0, 0, 150, 20, scathaPro.inputManager.skipGamblingReelKeyMapping),
        new String[] {"skip", "scatha", "drops", "gambling", "reel", "slot", "machine"}
    ));
    public final WidgetDefinition<KeyMappingButton> markLocationKeyMapping = keyBindsSection.add(new WidgetDefinition<>(
        scathaPro -> new KeyMappingButton(0, 0, 150, 20, scathaPro.inputManager.markLocationKeyMapping),
        new String[] {"create", "marker", "location", "position"}
    ));


    public final WidgetDefinition<CycleButton<?>> timeFormat = accessibilitySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.enumCycleButton(
            TimeFormat.class, "Time Format", scathaPro.config.accessibility.timeFormat,
            value -> tooltip("Example: " + value.format(LocalTime.now(), false)),
            null
        ),
        new String[] {"time", "format"}
    ));
    public final WidgetDefinition<CycleButton<?>> dateFormat = accessibilitySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.enumCycleButton(
            DateFormat.class, "Date Format", scathaPro.config.accessibility.dateFormat,
            value -> tooltip("Example: " + value.format(TimeUtil.today())),
            null
        ),
        new String[] {"date", "format"}
    ));
    public final WidgetDefinition<CycleButton<Boolean>> highContrastColors = accessibilitySection.add(new WidgetDefinition<>(
        scathaPro -> ConfigScreen.booleanConfigButton(
            "High Contrast Colors", scathaPro.config.accessibility.useHighContrastColors,
            _ -> tooltip("Turns a bunch of\ngray text to white"),
            null
        ),
        new String[] {"time", "format"}
    ));


    private FloatSlider screenPositionSlider(String text, JsonFile.PrimitiveValueNullable<Float> configValue)
    {
        return new FloatSlider(
                0, 0, 150, 20,
                Component.literal(text),
                -0.01f, 1f, configValue.getOptional().isPresent() ? configValue.getOptional().get() : -1,
                (_, value, allowValueUpdates) -> {
                    if (!allowValueUpdates) return;
                    if (value >= 0f) configValue.set(value);
                    else configValue.set(null);
                }
            )
            .setStepSize(0.01f)
            .setValueComponentSupplier(value -> {
                if (value >= 0) return FloatSlider.PERCENTAGE_COMPONENT_SUPPLIER.apply(value);
                return Component.literal("Default");
            });
    }



    public SettingWidgets(ScathaPro scathaPro)
    {
        this.scathaPro = scathaPro;
        volumePreviewSound = new VolumePreviewSound(scathaPro);
        registerSections();
        registerEventListeners();
    }

    public @Nullable WidgetDefinition<?>[] getAlertSpecificSettingsWidgets(Alert alert)
    {
        if (alert == scathaPro.alerts.bedrockWallAlert)
        {
            return new WidgetDefinition<?>[] { bedrockWallAlertTriggerDistance };
        }
        if (alert == scathaPro.alerts.crawlingAlert)
        {
            return new WidgetDefinition<?>[] { crawlingAlertTriggerDelay, crawlingAlertTriggerInterval };
        }
        if (alert == scathaPro.alerts.oldLobbyAlert)
        {
            return new WidgetDefinition<?>[] { oldLobbyAlertTriggerDay, oldLobbyAlertTriggerMode };
        }
        if (alert == scathaPro.alerts.highHeatAlert)
        {
            return new WidgetDefinition<?>[] { highHeatAlertTriggerValue };
        }
        if (alert == scathaPro.alerts.antiSleepAlert)
        {
            return new WidgetDefinition<?>[] { antiSleepAlertIntervalMin, antiSleepAlertIntervalMax };
        }
        return null;
    }

    private void registerEventListeners()
    {
        scathaPro.config.sounds.muteCrystalHollowsSounds.onValueChanged(
            _ -> keepDragonsLairSounds.forEach(cycleButton -> updateKeepDragonLairSoundsConsumer.accept(scathaPro, cycleButton))
        );
        scathaPro.config.overlay.scathaPercentageAlternativePositionEnabled.onValueChanged(_ -> {
            Consumer<IntegerSlider> consumer = intSlider -> updateOverlayScathaPercentageNonAltPosConsumer.accept(scathaPro, intSlider);
            overlayScathaPercentageAmountDuration.forEach(consumer);
            overlayScathaPercentagePercentageDuration.forEach(consumer);
        });
        scathaPro.config.alerts.antiSleepAlertIntervalMinutes.onMinClamped(
            minMaxValue -> antiSleepAlertIntervalMin.forEach(intSlider -> intSlider.setMappedValue(minMaxValue.min(), false))
        );
        scathaPro.config.alerts.antiSleepAlertIntervalMinutes.onMaxClamped(
            minMaxValue -> antiSleepAlertIntervalMax.forEach(intSlider -> intSlider.setMappedValue(minMaxValue.max(), false))
        );
        scathaPro.config.miscellaneous.dropMessageRarityColored.onValueChanged(
            _ -> petDropMessageExtensionColoredRarity.forEach(cycleButton -> updateDropMessageColoredRarityConsumer.accept(scathaPro, cycleButton))
        );
        scathaPro.config.miscellaneous.dropMessageRarityUppercase.onValueChanged(
            _ -> petDropMessageExtensionEmphasizedRarity.forEach(cycleButton -> updateDropMessageEmphasizedRarityConsumer.accept(scathaPro, cycleButton))
        );
        scathaPro.config.miscellaneous.dropsGamblingReelAnimationTicks.onMinClamped(
            minMaxValue -> gamblingReelDurationMin.forEach(intSlider -> intSlider.setMappedValue(minMaxValue.min(), false))
        );
        scathaPro.config.miscellaneous.dropsGamblingReelAnimationTicks.onMaxClamped(
            minMaxValue -> gamblingReelDurationMax.forEach(intSlider -> intSlider.setMappedValue(minMaxValue.max(), false))
        );
        scathaPro.config.achievements.playAlerts.onValueChanged(
            _ -> achievementsRepeatedUnlockAlerts.forEach(cycleButton -> updateAchievementsRepeatedUnlockAlertsConsumer.accept(scathaPro, cycleButton))
        );
    }

    private void registerSections()
    {
        registerSection(uncategorizedSection);
        registerSection(chatSection);
        registerSection(soundSection);
        registerSection(overlaySection);
        registerSection(overlayPositionSection);
        registerSection(overlayScathaPercentageSection);
        registerAlertsSections();
        registerSection(wormsSection);
        registerSection(wormTexturesSection);
        registerSection(petDropsSection);
        registerSection(petDropsMessageExtensionSection);
        registerSection(petDropItemPopupSection);
        registerSection(rotationSection);
        registerSection(rotationDisplaySection);
        registerSection(rotationLockSection);
        registerSection(rotationAltSensitivitySection);
        registerSection(lootsharingSection);
        registerSection(waypointsSection);
        registerSection(gamblingReelSection);
        registerSection(achievementsSection);
        registerSection(achievementPinsSection);
        registerSection(achievementsListSection);
        registerSection(keyBindsSection);
        registerSection(accessibilitySection);
        registerSection(backupsSection);
    }

    private void registerAlertsSections()
    {
        registerSection(alertsSection);

        for (Alert alert : scathaPro.alerts)
        {
            String[] alertTags = Arrays.stream(alert.alertName.split(" +"))
                .map(value -> value.toLowerCase(Locale.ROOT))
                .toArray(String[]::new);

            alertsSection.add(new WidgetDefinition<AbstractWidget>(
                _ -> ConfigScreen.booleanConfigButton(alert.alertName, alert.isEnabledConfigValue),
                alertTags
            ));

            WidgetDefinition<?>[] extraWidgets = getAlertSpecificSettingsWidgets(alert);
            if (extraWidgets != null)
            {
                WidgetsSection section = registerSection(new WidgetsSection(alertsSection, alert.alertName, alertTags));
                for (WidgetDefinition<?> widgetDefinition : extraWidgets) section.add(widgetDefinition);
            }
        }
    }

    private WidgetsSection registerSection(WidgetsSection section)
    {
        widgetSections.add(section);
        return section;
    }

    public void tick()
    {
        clearEmptyReferences();
    }

    private void clearEmptyReferences()
    {
        for (WidgetsSection section : widgetSections)
        {
            for (WidgetDefinition<?> widgetDefinition : section)
            {
                widgetDefinition.activeWidgets.removeIf(entry -> entry.get() == null);
            }
        }
    }

    public List<WidgetsSection> search(String input)
    {
        String[] searchTokens = input.trim().split(" +");
        for (int i = 0; i < searchTokens.length; i++)
        {
            searchTokens[i] = searchTokens[i].toLowerCase(Locale.ROOT);
        }

        List<WidgetsSection> results = new ArrayList<>();
        for (WidgetsSection section : widgetSections)
        {
            WidgetsSection resultsSection = new WidgetsSection(null, section.getSectionName(), new String[0]);
            for (WidgetDefinition<?> widgetDefinition : section)
            {
                int matchedTokens = 0;
                for (String token : searchTokens)
                {
                    if (token.equals("*"))
                    {
                        matchedTokens = searchTokens.length;
                        break;
                    }
                    for (String tag : widgetDefinition.tags)
                    {
                        if (tag.toLowerCase(Locale.ROOT).startsWith(token))
                        {
                            matchedTokens++;
                            break;
                        }
                    }
                }
                if (matchedTokens == searchTokens.length)
                {
                    resultsSection.add(widgetDefinition);
                }
            }
            if (!resultsSection.isEmpty()) results.add(resultsSection);
        }
        return results;
    }

    private Tooltip tooltip(String text)
    {
        return TextUtil.tooltip(scathaPro, text);
    }

    private Tooltip tooltip(Component component)
    {
        return TextUtil.tooltip(scathaPro, component);
    }

    public class WidgetDefinition<T extends AbstractWidget>
    {
        private final Function<ScathaPro, T> widgetBuilder;
        private String[] tags;

        private final List<WeakReference<T>> activeWidgets = new ArrayList<>();

        public WidgetDefinition(Function<ScathaPro, T> widgetBuilder, String[] tags)
        {
            this.widgetBuilder = widgetBuilder;
            this.tags = tags;
        }

        public T build()
        {
            T widget = widgetBuilder.apply(scathaPro);
            activeWidgets.add(new WeakReference<>(widget));
            return widget;
        }

        private void addTags(String[] tags)
        {
            this.tags = combineTags(this.tags, tags);
        }

        public void forEach(Consumer<T> consumer)
        {
            activeWidgets.forEach(entry -> {
                if (entry.get() != null) consumer.accept(entry.get());
            });
        }
    }

    public static class WidgetsSection implements Iterable<WidgetDefinition<?>>
    {
        private final @Nullable WidgetsSection parent;
        private final String nameNode;
        private final List<WidgetDefinition<?>> widgetDefinitions = new ArrayList<>();
        private final String[] tags;
        private boolean isHeading = false;

        public WidgetsSection(@Nullable WidgetsSection parent, String nameNode, String[] tags)
        {
            this.parent = parent;
            this.nameNode = nameNode;
            this.tags = parent != null ? combineTags(parent.tags, tags) : tags;
        }

        public WidgetsSection makeHeading()
        {
            isHeading = true;
            return this;
        }

        public @Nullable String getSectionName()
        {
            if (parent != null)
            {
                String parentName = parent.getSectionName();
                return parentName != null
                    ? parentName + (
                        isHeading
                        ? " (# " + nameNode + ")"
                        : " > " + nameNode
                    )
                    : null;
            }
            else return nameNode != null
                ? (isHeading ? "# " : "") + nameNode
                : null;
        }

        public <T extends AbstractWidget> WidgetDefinition<T> add(WidgetDefinition<T> widget)
        {
            widgetDefinitions.add(widget);
            widget.addTags(tags);
            return widget;
        }

        public boolean isEmpty()
        {
            return widgetDefinitions.isEmpty();
        }

        @Override
        public @NotNull Iterator<WidgetDefinition<?>> iterator()
        {
            return widgetDefinitions.iterator();
        }
    }

    private static String[] combineTags(String[] a, String[] b)
    {
        String[] c = new String[a.length + b.length];
        System.arraycopy(a, 0, c, 0, a.length);
        System.arraycopy(b, 0, c, a.length, b.length);
        return c;
    }
}