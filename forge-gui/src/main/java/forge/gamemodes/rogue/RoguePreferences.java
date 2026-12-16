package forge.gamemodes.rogue;

import forge.localinstance.properties.ForgePreferences;
import forge.localinstance.properties.ForgePreferences.FPref;
import forge.model.FModel;

public final class RoguePreferences {
    private RoguePreferences() {
    }

    /** Restore hidden gameplay settings before standalone Rogue Commander initializes its rules. */
    public static void enforceDefaults() {
        final ForgePreferences preferences = FModel.getPreferences();
        final FPref[] hiddenSettings = {
            FPref.MULLIGAN_RULE,
            FPref.UI_CURRENT_AI_PROFILE,
            FPref.UI_ANTE,
            FPref.UI_ANTE_MATCH_RARITY,
            FPref.UI_ANTE_INCLUDE_BASIC_LANDS,
            FPref.UI_ENABLE_AI_CHEATS,
            FPref.LEGACY_MANABURN,
            FPref.LEGACY_ORDER_COMBATANTS,
            FPref.ENFORCE_DECK_LEGALITY,
            FPref.MATCH_AI_SIDEBOARDING_MODE,
            FPref.FILTERED_HANDS,
            FPref.MATCH_HOT_SEAT_MODE,
            FPref.UI_AUTO_AIDECK_SELECTION,
            FPref.DECKGEN_NOSMALL,
            FPref.DECKGEN_CARDBASED,
            FPref.DECKGEN_SINGLETONS,
            FPref.DECKGEN_ARTIFACTS,
            FPref.ALLOW_CUSTOM_CARDS_IN_DECKS_CONFORMANCE
        };
        boolean changed = false;
        for (final FPref setting : hiddenSettings) {
            final String defaultValue = setting.getDefault();
            if (!defaultValue.equals(preferences.getPref(setting))) {
                preferences.setPref(setting, defaultValue);
                changed = true;
            }
        }
        if (changed) {
            preferences.save();
        }
    }
}
