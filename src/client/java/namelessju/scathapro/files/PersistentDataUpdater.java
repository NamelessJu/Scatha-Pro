package namelessju.scathapro.files;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import namelessju.scathapro.achievements.Achievement;
import namelessju.scathapro.achievements.UnlockedAchievement;
import namelessju.scathapro.files.framework.JsonFile;
import namelessju.scathapro.miscellaneous.data.enums.Rarity;
import namelessju.scathapro.util.JsonUtil;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.function.BiConsumer;

public class PersistentDataUpdater implements BiConsumer<@Nullable JsonElement, PersistentData>
{
    @Override
    public void accept(@Nullable JsonElement jsonElement, PersistentData persistentData)
    {
        HashMap<String, HashMap<String, ProfilePatchData>> profilePatchDataMap = new HashMap<>();

        if (jsonElement instanceof JsonObject jsonObject && jsonObject.get("players") instanceof JsonArray playersArray)
        {
            for (JsonElement playerElement : playersArray)
            {
                if (!(playerElement instanceof JsonObject playerObject)) continue;

                if (!(playerObject.get("playerUUID") instanceof JsonPrimitive playerUuidPrimitive)
                    || !playerUuidPrimitive.isString()) continue;
                if (!(playerObject.get("profiles") instanceof JsonArray profilesArray)) continue;

                HashMap<String, ProfilePatchData> profilesMap = new HashMap<>();
                profilePatchDataMap.put(playerUuidPrimitive.getAsString(), profilesMap);

                for (JsonElement profilesElement : profilesArray)
                {
                    if (!(profilesElement instanceof JsonObject profileObject)) continue;

                    String profileID = null;
                    if (profileObject.get("profileID") instanceof JsonPrimitive profileIdPrimitive && profileIdPrimitive.isString())
                    {
                        profileID = profileIdPrimitive.getAsString();
                    }
                    String environment = null;
                    if (profileObject.get("hypixelEnvironment") instanceof JsonPrimitive environmentPrimitive && environmentPrimitive.isString())
                    {
                        environment = environmentPrimitive.getAsString();
                    }
                    String profilePatchIdentifier = profileID + ":" + environment;

                    ProfilePatchData profilePatchData = new ProfilePatchData();
                    profilesMap.put(profilePatchIdentifier, profilePatchData);

                    Integer rareDropsOld = JsonUtil.getInt(profileObject, "petDrops.rare");
                    if (rareDropsOld != null) profilePatchData.rareDropsOld = rareDropsOld;
                    Integer epicDropsOld = JsonUtil.getInt(profileObject, "petDrops.epic");
                    if (epicDropsOld != null) profilePatchData.epicDropsOld = epicDropsOld;
                    Integer legendaryDropsOld = JsonUtil.getInt(profileObject, "petDrops.legendary");
                    if (legendaryDropsOld != null) profilePatchData.legendaryDropsOld = legendaryDropsOld;
                }
            }
        }

        for (PersistentData.PlayerData playerData : persistentData.players)
        {
            for (PersistentData.ProfileData profileData : playerData.profiles)
            {
                UnlockedAchievement ogMaxBestiaryUnlockedAchievement = profileData.unlockedAchievements.getFor(Achievement.worm_bestiary_max);
                if (ogMaxBestiaryUnlockedAchievement != null
                    && !profileData.unlockedAchievements.isUnlocked(Achievement.worm_bestiary_max_v2))
                {
                    profileData.unlockedAchievements.add(new UnlockedAchievement(
                        Achievement.worm_bestiary_max_v2,
                        ogMaxBestiaryUnlockedAchievement.unlockTimestamp,
                        ogMaxBestiaryUnlockedAchievement.getRepeatCount()
                    ));
                }

                if (playerData.playerUUID.get() != null)
                {
                    HashMap<String, ProfilePatchData> profilesMap = profilePatchDataMap.get(JsonFile.UUID_SERIALIZER.valueToString(playerData.playerUUID.get()));
                    if (profilesMap != null)
                    {
                        String profilePatchIdentifier
                            = (profileData.profileID.get() != null
                                ? JsonFile.UUID_SERIALIZER.valueToString(profileData.profileID.get())
                                : null)
                            + ":"
                            + (profileData.hypixelEnvironment.get() != null
                                ? PersistentData.ProfileData.HYPIXEL_ENVIRONMENT_SERIALIZER.valueToString(profileData.hypixelEnvironment.get())
                                : null);
                        ProfilePatchData patchData = profilesMap.get(profilePatchIdentifier);
                        if (patchData != null)
                        {
                            if (patchData.rareDropsOld > 0 && profileData.petDrops.get(Rarity.RARE) <= 0)
                            {
                                profileData.petDrops.set(Rarity.RARE, patchData.rareDropsOld);
                            }
                            if (patchData.epicDropsOld > 0 && profileData.petDrops.get(Rarity.EPIC) <= 0)
                            {
                                profileData.petDrops.set(Rarity.EPIC, patchData.epicDropsOld);
                            }
                            if (patchData.legendaryDropsOld > 0 && profileData.petDrops.get(Rarity.LEGENDARY) <= 0)
                            {
                                profileData.petDrops.set(Rarity.LEGENDARY, patchData.legendaryDropsOld);
                            }
                        }
                    }
                }
            }
        }

        // NO SAVING, gets called before backups are made
    }

    private static class ProfilePatchData
    {
        public int rareDropsOld = -1;
        public int epicDropsOld = -1;
        public int legendaryDropsOld = -1;
    }
}