package namelessju.scathapro.managers;

import com.mojang.blaze3d.platform.InputConstants;
import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.miscellaneous.data.enums.SecondaryWormStatsType;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

//? if <= 26.2
//import org.lwjgl.glfw.GLFW;

public class InputManager
{
    public final KeyMapping.Category mainCategory = KeyMapping.Category.register(ScathaPro.identifier("main"));
    public final KeyMapping.Category playerRotationCategory = KeyMapping.Category.register(ScathaPro.identifier("player_rotation"));
    public final KeyMapping.Category miscellaneousCategory = KeyMapping.Category.register(ScathaPro.identifier("miscellaneous"));


    private final List<KeyMapping> keyMappings = Lists.newArrayList();

    public final KeyMapping toggleOverlayKeyMapping
        = registerKeyMapping("toggleOverlay", mainCategory);
    public final KeyMapping toggleOverlayVisibilityKeyMapping
        = registerKeyMapping("toggleOverlayVisibility", mainCategory);
    public final KeyMapping cycleSelectedWormStatsTypeKeyMapping
        = registerKeyMapping("cycleSelectedWormStatsType", mainCategory);

    public final KeyMapping lockRotationKeyMapping
        = registerKeyMapping("lockRotation", playerRotationCategory);
    public final KeyMapping toggleRotationAnglesKeyMapping
        = registerKeyMapping("toggleRotationAngles", playerRotationCategory);
    public final KeyMapping alternativeSensitivityKeyMapping
        = registerKeyMapping("alternativeSensitivity", playerRotationCategory);

    public final KeyMapping skipGamblingReelKeyMapping
        = registerKeyMapping("cancelScathaDropsSlotMachine", miscellaneousCategory);
    public final KeyMapping markLocationKeyMapping
        = registerKeyMapping("markLocation", miscellaneousCategory);


    private final ScathaPro scathaPro;

    private boolean isRotationLocked = false;
    private int skipGamblingReelDoubleClickTickTimer = 0;

    public InputManager(ScathaPro scathaPro)
    {
        this.scathaPro = scathaPro;
    }

    public List<KeyMapping> getKeyMappings()
    {
        return Lists.newArrayList(keyMappings.iterator());
    }

    public void tick()
    {
        while (lockRotationKeyMapping.consumeClick())
        {
            isRotationLocked = !isRotationLocked;
        }

        while (toggleOverlayKeyMapping.consumeClick())
        {
            scathaPro.mainOverlay.toggleEnabled();
        }

        while (toggleOverlayVisibilityKeyMapping.consumeClick())
        {
            scathaPro.mainOverlay.toggleShown();
        }

        while (toggleOverlayKeyMapping.consumeClick())
        {
            if (scathaPro.mainOverlay.isVisible())
            {
                scathaPro.mainOverlay.toggleEnabled();
            }
        }

        while (toggleRotationAnglesKeyMapping.consumeClick())
        {
            boolean enabled = scathaPro.config.miscellaneous.rotationAnglesEnabled.get();
            scathaPro.config.miscellaneous.rotationAnglesEnabled.set(!enabled);
            scathaPro.config.save();
        }

        while (cycleSelectedWormStatsTypeKeyMapping.consumeClick())
        {
            SecondaryWormStatsType statsType = scathaPro.config.overlay.statsType.get();

            int statsTypeIndex = statsType.ordinal();
            statsTypeIndex = (statsTypeIndex + 1) % SecondaryWormStatsType.values().length;

            statsType = SecondaryWormStatsType.values()[statsTypeIndex];

            scathaPro.config.overlay.statsType.set(statsType);
            scathaPro.config.save();

            scathaPro.chatManager.sendChatMessage(
                Component.literal("Changed overlay worm stats to: Per " + statsType).withColor(TextColor.GRAY)
            );
        }

        if (skipGamblingReelDoubleClickTickTimer > 0) skipGamblingReelDoubleClickTickTimer--;
        while (skipGamblingReelKeyMapping.consumeClick())
        {
            if (skipGamblingReelDoubleClickTickTimer > 0)
            {
                scathaPro.scathaDropsGamblingReelManager.reset();
                skipGamblingReelDoubleClickTickTimer = 0;
            }
            else skipGamblingReelDoubleClickTickTimer = 20;
        }

        while (markLocationKeyMapping.consumeClick())
        {
            scathaPro.waypointsManager.markPosition();
        }
    }

    public void disableCameraRotationLock()
    {
        isRotationLocked = false;
    }

    public boolean isCameraRotationLocked()
    {
        return isRotationLocked;
    }

    public boolean isAlternativeSensitivityEnabled()
    {
        return alternativeSensitivityKeyMapping.isDown();
    }

    private KeyMapping registerKeyMapping(String keyID, KeyMapping.Category category)
    {
        return registerKeyMapping(
            keyID,
            //? if >=26.3 {
            InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(),
            //? } else {
            /*InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            *///? }
            category
        );
    }

    @SuppressWarnings("SameParameterValue")
    private KeyMapping registerKeyMapping(String keyID, InputConstants.Type type, int defaultKey, KeyMapping.Category category)
    {
        KeyMapping mapping = new KeyMapping(
            "key." + ScathaPro.MOD_ID + "." + keyID,
            type,
            defaultKey,
            category
        );
        keyMappings.add(mapping);
        return mapping;
    }
}