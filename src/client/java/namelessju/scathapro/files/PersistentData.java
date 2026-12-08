package namelessju.scathapro.files;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import namelessju.scathapro.ScathaPro;
import namelessju.scathapro.achievements.PinnedAchievements;
import namelessju.scathapro.achievements.UnlockedAchievements;
import namelessju.scathapro.events.framework.DataEvent;
import namelessju.scathapro.files.framework.JsonFile;
import namelessju.scathapro.files.framework.ObjectRootJsonFile;
import namelessju.scathapro.miscellaneous.data.MagicFindSource;
import namelessju.scathapro.miscellaneous.data.enums.HypixelEnvironment;
import namelessju.scathapro.miscellaneous.data.enums.Rarity;
import namelessju.scathapro.miscellaneous.data.enums.ShardsAttribute;
import namelessju.scathapro.miscellaneous.data.enums.WitchesStew;
import namelessju.scathapro.util.JsonUtil;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class PersistentData extends ObjectRootJsonFile<PersistentData>
{
    public PersistentData(ScathaPro scathaPro)
    {
        super(scathaPro, scathaPro.getSaveDirectoryPath().resolve("persistentDataV2.json").toFile(), false);
        this.postLoadConsumer = new PersistentDataUpdater();
    }

    @Override
    protected @NonNull PersistentData self()
    {
        return this;
    }


    public final JsonValueArrayValue<PlayerData> players = root.addValue("players", new JsonValueArrayValue<>(() -> new PlayerData(null)));
    public final static class PlayerData extends ObjectValue
    {
        public PlayerData(UUID playerUUID)
        {
            this.playerUUID.set(playerUUID);
        }

        public final PrimitiveValueNullable<UUID> playerUUID = addPrimitiveNullable("playerUUID", UUID_SERIALIZER);
        public final PrimitiveValueNullable<UUID> lastUsedProdProfileId = addPrimitiveNullable("lastUsedProdProfileId", UUID_SERIALIZER);

        public final JsonValueArrayValue<ProfileData> profiles = addValue("profiles", new JsonValueArrayValue<>(() -> new ProfileData(null, null)));
    }

    public final static class ProfileData extends ObjectValue
    {
        public final static EnumSerializer<HypixelEnvironment> HYPIXEL_ENVIRONMENT_SERIALIZER = new EnumSerializer<>(HypixelEnvironment.class);

        public ProfileData(UUID profileID, HypixelEnvironment environment)
        {
            this.profileID.set(profileID);
            this.hypixelEnvironment.set(environment);
        }

        public boolean isDummy()
        {
            return profileID.get() == null || hypixelEnvironment.get() == null;
        }

        public final PrimitiveValueNullable<UUID> profileID = addPrimitiveNullable("profileID", UUID_SERIALIZER);
        public final PrimitiveValueNullable<HypixelEnvironment> hypixelEnvironment
            = addPrimitiveNullable("hypixelEnvironment", HYPIXEL_ENVIRONMENT_SERIALIZER);
        public final BooleanValue unconnectedDataImportShown
            = addBoolean("unconnectedDataImportShown", false);


        public final PrimitiveValueWithDefault<Integer> stonewormKills
            = addPrimitiveWithDefault("wormKills.regularWorms", INTEGER_SERIALIZER, 0);
        public final PrimitiveValueWithDefault<Integer> scathaKills
            = addPrimitiveWithDefault("wormKills.scathas", INTEGER_SERIALIZER, 0);
        public final PrimitiveValueWithDefault<Integer> bestiaryRank
            = addPrimitiveWithDefault("wormKills.bestiaryRank", INTEGER_SERIALIZER, -1);

        public final PetDropsValue petDrops = addValue("petDrops", new PetDropsValue());

        public final PrimitiveValueWithDefault<Integer> blockBransDropped
            = addPrimitiveWithDefault("extraDrops.blockBrans", INTEGER_SERIALIZER, 0);

        public final PrimitiveValueNullable<Integer> scathaKillsAtLastDrop
            = addPrimitiveNullable("dryStreak.scathaKillsAtLastDrop", INTEGER_SERIALIZER);
        public final BooleanValue isPetDropDryStreakInvalidated
            = addValue("dryStreak.isDryStreakInvalidated", new BooleanValue(false));

        public final PrimitiveValueNullable<LocalDate> lastPlayedDate = addPrimitiveNullable("realTime.lastPlayedDate", DATE_SERIALIZER);
        public final StatsToday statsToday = addValue("realTime.wormStatsToday", new StatsToday());
        public static class StatsToday extends ObjectValue
        {
            private StatsToday() {}
            public final PrimitiveValueWithDefault<Integer> stonewormKills
                = addPrimitiveWithDefault("wormKills.regularWorms", INTEGER_SERIALIZER, 0);
            public final PrimitiveValueWithDefault<Integer> scathaKills
                = addPrimitiveWithDefault("wormKills.scathas", INTEGER_SERIALIZER, 0);
            public final PrimitiveValueWithDefault<Integer> scathaSpawnStreak
                = addPrimitiveWithDefault("scathaSpawnStreak", INTEGER_SERIALIZER, 0);
            public final PrimitiveValueWithDefault<Integer> blockBransDropped
                = addPrimitiveWithDefault("blockBransDropped", INTEGER_SERIALIZER, 0);
        }
        public final PrimitiveValueNullable<LocalDate> lastScathaFarmedDate
            = addPrimitiveNullable("realTime.lastScathaFarmedDate", DATE_SERIALIZER);
        public final PrimitiveValueWithDefault<Integer> scathaFarmingStreak
            = addPrimitiveWithDefault("realTime.scathaFarmingStreak.current", INTEGER_SERIALIZER, 0);
        public final PrimitiveValueWithDefault<Integer> scathaFarmingStreakHighScore
            = addPrimitiveWithDefault("realTime.scathaFarmingStreak.highscore", INTEGER_SERIALIZER, 0);

        public final PrimitiveValueNullable<Float> globalMagicFind
            = addPrimitiveNullable("profileStats.magicFind", FLOAT_SERIALIZER);
        public final PrimitiveValueNullable<Float> wormBestiaryMagicFind
            = addPrimitiveNullable("profileStats.wormBestiaryMagicFind", FLOAT_SERIALIZER);

        public final MagicFindSourceValue<WitchesStew> witchesStewsEaten
            = addValue("profileStats.witchesStewsEaten", new MagicFindSourceValue<>(WitchesStew.class, false));
        public final MagicFindSourceValue<ShardsAttribute> attributes
            = addValue("profileStats.attributes", new MagicFindSourceValue<>(ShardsAttribute.class, true));

        public final BooleanValue scappaModeUnlocked = addBoolean("misc.unlockables.scappaModeUnlocked", false);
        public final BooleanValue overlayIconGooglyEyesUnlocked = addBoolean("misc.unlockables.overlayIconGooglyEyesUnlocked", false);

        public final PrimitiveValueNullable<Integer> lastAprilFoolsJokeShownYear
            = addPrimitiveNullable("misc.lastAprilFoolsJokeShownYear", INTEGER_SERIALIZER);

        public final UnlockedAchievements unlockedAchievements
            = addValue("unlockedAchievements", new UnlockedAchievements());
        public final PinnedAchievements pinnedAchievements
            = addValue("pinnedAchievements", new PinnedAchievements());

        public final PrimitiveValueWithDefault<Integer> wrongAxisNotificationsShown
            = addPrimitiveWithDefault("wrongAxisNotificationsShown", INTEGER_SERIALIZER, 0);
    }


    public final PrimitiveValueNullable<String> lastUsedModVersion
        = root.addPrimitiveNullable("lastUsedModVersion", STRING_SERIALIZER);


    private static final JsonValue.Serializer<LocalDate, JsonPrimitive> DATE_SERIALIZER = new JsonValue.Serializer<>()
    {
        @Override
        public @Nullable LocalDate jsonToValue(@NonNull JsonPrimitive jsonPrimitive)
        {
            if (jsonPrimitive.isString())
            {
                try
                {
                    return LocalDate.parse(jsonPrimitive.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE);
                }
                catch (DateTimeParseException ignored) {}
            }
            return null;
        }

        @Override
        public @NonNull JsonPrimitive valueToJson(@NonNull LocalDate value)
        {
            return new JsonPrimitive(value.format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
    };

    @NullMarked
    public static final class PetDropsValue implements JsonValue, ValueWithEvents
    {
        private static final EnumSerializer<Rarity> RARITY_SERIALIZER = new EnumSerializer<>(Rarity.class);

        private final EnumMap<Rarity, Integer> amountsPerRarity = new EnumMap<>(Rarity.class);

        private @Nullable DataEvent<PetDropsValue> amountsChangedEvent = null;

        public void set(Rarity rarity, int amount)
        {
            Objects.requireNonNull(rarity);
            if (amount < 0) amount = 0;
            if (amount > 0) amountsPerRarity.put(rarity, amount);
            else amountsPerRarity.remove(rarity);

            if (amountsChangedEvent != null) amountsChangedEvent.trigger(this);
        }

        public int get(Rarity rarity)
        {
            Integer amount = amountsPerRarity.get(rarity);
            if (amount == null || amount < 0) return 0;
            return amount;
        }

        public int getTotal()
        {
            int total = 0;
            for (int value : amountsPerRarity.values())
            {
                if (value <= 0) continue;
                total += value;
            }
            return total;
        }

        @Override
        public void reset()
        {
            amountsPerRarity.clear();
            if (amountsChangedEvent != null) amountsChangedEvent.trigger(this);
        }

        @Override
        public boolean hasValue()
        {
            return !amountsPerRarity.isEmpty();
        }

        @Override
        public void loadFromJson(@Nullable JsonElement jsonElement)
        {
            amountsPerRarity.clear();

            if (jsonElement instanceof JsonObject jsonObject)
            {
                for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet())
                {
                    if (entry.getValue() instanceof JsonPrimitive valueJsonPrimitive)
                    {
                        Rarity rarity = RARITY_SERIALIZER.stringToValue(entry.getKey());
                        Integer amount = INTEGER_SERIALIZER.jsonToValue(valueJsonPrimitive);
                        if (rarity != null && amount != null) amountsPerRarity.put(rarity, amount);
                    }
                }
            }

            if (amountsChangedEvent != null) amountsChangedEvent.trigger(this);
        }

        @Override
        public JsonElement getAsJson(JsonFile<?, ?> jsonFile)
        {
            JsonObject jsonObject = new JsonObject();
            for (Map.Entry<Rarity, Integer> entry : amountsPerRarity.entrySet())
            {
                jsonObject.add(RARITY_SERIALIZER.valueToString(entry.getKey()), new JsonPrimitive(entry.getValue()));
            }
            return jsonObject;
        }

        public Set<Map.Entry<Rarity, Integer>> entrySet()
        {
            return amountsPerRarity.entrySet();
        }

        public void onAmountsChanged(DataEvent.Listener<PetDropsValue> listener)
        {
            if (amountsChangedEvent == null) amountsChangedEvent = new DataEvent<>();
            amountsChangedEvent.addListener(listener);
        }

        public void removeOnAmountsChanged(DataEvent.Listener<PetDropsValue> listener)
        {
            amountsChangedEvent = JsonValue.handleNullableEventRemoveListener(amountsChangedEvent, listener);
        }

        @Override
        public void clearAllListeners()
        {
            amountsChangedEvent = null;
        }
    }

    @NullMarked
    public static final class MagicFindSourceValue<T extends Enum<T> & MagicFindSource> implements JsonValue
    {
        private final JsonFile.EnumSerializer<T> valueSerializer;
        private final boolean hasLevels;
        private final Map<T, Integer> unlockedValues = new HashMap<>();
        private float magicFind = -1;

        public MagicFindSourceValue(Class<T> type, boolean hasLevels)
        {
            valueSerializer = new EnumSerializer<>(type);
            this.hasLevels = hasLevels;
        }

        public float getMagicFind()
        {
            return magicFind;
        }

        private void updateMagicFind()
        {
            if (!hasValue())
            {
                magicFind = -1;
                return;
            }

            magicFind = 0;
            for (Map.Entry<T, Integer> entry : unlockedValues.entrySet())
            {
                if (hasLevels)
                {
                    if (entry.getValue() < 1) continue;
                    magicFind += entry.getKey().getMagicFind(entry.getValue());
                }
                else magicFind += entry.getKey().getMagicFind(1);
            }
        }

        public void setUnlocked(T value)
        {
            if (hasLevels) throw new IllegalStateException("Cannot set value as unlocked without setting a level for a magic find source that has levels");
            unlockedValues.put(value, -1);
            updateMagicFind();
        }

        public void setUnlocked(T value, int level)
        {
            if (!hasLevels) throw new IllegalStateException("Cannot set a level for a magic find source that has no levels");
            if (level < 1) throw new IllegalArgumentException("Magic find source level cannot be less than 1");
            int currentLevel = unlockedValues.getOrDefault(value, -1);
            if (level <= currentLevel) return;
            unlockedValues.put(value, level);
            updateMagicFind();
        }

        public void removeUnlocked(T value)
        {
            unlockedValues.remove(value);
            updateMagicFind();
        }

        public @Nullable Integer getLevel(T value)
        {
            return unlockedValues.get(value);
        }

        @Override
        public void reset()
        {
            unlockedValues.clear();
            updateMagicFind();
        }

        @Override
        public boolean hasValue()
        {
            return !unlockedValues.isEmpty();
        }

        @Override
        public void loadFromJson(@Nullable JsonElement jsonElement)
        {
            unlockedValues.clear();

            if (jsonElement instanceof JsonArray jsonArray)
            {
                for (JsonElement arrayElement : jsonArray)
                {
                    if (hasLevels)
                    {
                        if (arrayElement instanceof JsonObject jsonObject)
                        {
                            JsonPrimitive valuePrimitive = JsonUtil.getJsonPrimitive(jsonObject, "type");
                            if (valuePrimitive == null) continue;
                            T value = valueSerializer.jsonToValue(valuePrimitive);
                            if (value == null) continue;
                            Integer level = JsonUtil.getInt(jsonObject, "level");
                            if (level == null) continue;
                            unlockedValues.put(value, level);
                        }
                    }
                    else
                    {
                        if (arrayElement instanceof JsonPrimitive jsonPrimitive)
                        {
                            T value = valueSerializer.jsonToValue(jsonPrimitive);
                            if (value != null) unlockedValues.put(value, -1);
                        }
                    }
                }
            }

            updateMagicFind();
        }

        @Override
        public JsonElement getAsJson(JsonFile<?, ?> jsonFile)
        {
            if (!hasValue()) return JsonNull.INSTANCE;

            JsonArray jsonArray = new JsonArray();
            for (Map.Entry<T, Integer> entry : unlockedValues.entrySet())
            {
                if (hasLevels)
                {
                    JsonObject object = new JsonObject();
                    object.add("type", valueSerializer.valueToJson(entry.getKey()));
                    object.add("level", new JsonPrimitive(entry.getValue()));
                    jsonArray.add(object);
                }
                else jsonArray.add(valueSerializer.valueToJson(entry.getKey()));
            }
            return jsonArray;
        }
    }
}