package namelessju.scathapro.achievements;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.events.framework.DatalessEvent;
import namelessju.scathapro.files.framework.JsonFile;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

@NullMarked
public class PinnedAchievements implements JsonFile.JsonValue, JsonFile.ValueWithEvents, Iterable<Achievement>
{
    public static boolean canPin(ScathaPro scathaPro, Achievement achievement)
    {
        return !scathaPro.getProfileData().unlockedAchievements.isUnlocked(achievement) || achievement.isRepeatable;
    }

    private @Nullable DatalessEvent pinsChangeEvent = null;

    private final Set<Achievement> pins = new HashSet<>();

    public void pin(Achievement achievement)
    {
        if (!pins.add(achievement)) return;
        if (pinsChangeEvent != null) pinsChangeEvent.trigger();
    }

    public void unpin(Achievement achievement)
    {
        if (!pins.remove(achievement)) return;
        if (pinsChangeEvent != null) pinsChangeEvent.trigger();
    }

    public boolean isPinned(Achievement achievement)
    {
        return pins.contains(achievement);
    }

    @Override
    public void reset()
    {
        pins.clear();
        if (pinsChangeEvent != null) pinsChangeEvent.trigger();
    }

    @Override
    public boolean hasValue()
    {
        return !pins.isEmpty();
    }

    public void onAchievementUnlocked(ScathaPro scathaPro, Achievement achievement)
    {
        if (isPinned(achievement) && !canPin(scathaPro, achievement))
        {
            unpin(achievement);
        }
    }

    @Override
    public void loadFromJson(@Nullable JsonElement jsonElement)
    {
        pins.clear();

        if (jsonElement instanceof JsonArray jsonArray)
        {
            for (JsonElement childElement : jsonArray)
            {
                if (childElement instanceof JsonPrimitive jsonPrimitive)
                {
                    Achievement achievement = Achievement.SERIALIZER.jsonToValue(jsonPrimitive);
                    if (achievement != null) pins.add(achievement);
                }
            }
        }

        if (pinsChangeEvent != null) pinsChangeEvent.trigger();
    }

    @Override
    public JsonElement getAsJson(JsonFile<?, ?> jsonFile)
    {
        JsonArray jsonArray = new JsonArray();
        for (Achievement achievement : pins) jsonArray.add(Achievement.SERIALIZER.valueToJson(achievement));
        return jsonArray;
    }

    @Override
    public Iterator<Achievement> iterator()
    {
        return pins.stream()
            .sorted(Comparator.comparingInt(Enum::ordinal))
            .iterator();
    }

    public void onPinsChanged(DatalessEvent.Listener listener)
    {
        if (pinsChangeEvent == null) pinsChangeEvent = new DatalessEvent();
        pinsChangeEvent.addListener(listener);
    }

    public void removeOnPinsChanged(DatalessEvent.Listener listener)
    {
        pinsChangeEvent = JsonFile.JsonValue.handleNullableEventRemoveListener(pinsChangeEvent, listener);
    }

    @Override
    public void clearAllListeners()
    {
        pinsChangeEvent = null;
    }
}