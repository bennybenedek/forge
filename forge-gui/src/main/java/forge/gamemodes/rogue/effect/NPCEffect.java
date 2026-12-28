package forge.gamemodes.rogue.effect;

import com.google.common.collect.ImmutableList;
import forge.game.player.RegisteredPlayer;
import forge.gamemodes.rogue.RogueRun;
import forge.gamemodes.rogue.RogueRun.CarryCardType;
import forge.gamemodes.rogue.TextHelper;
import forge.gamemodes.rogue.npc.NPC;
import forge.item.PaperCard;
import forge.item.PaperCardPredicates;
import forge.util.MyRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * NPC effects granted during run start encounters.
 * Each constant defines its own behavior explicitly.
 */
public enum NPCEffect implements RogueEffect {

    // Henzie effects
    HENZIE_CONTAINMENT("npc_henzie_containment", "Henzie's Containment",
        "Gain the {{Item}} [[%s]] and the {{Fellow}} [[%s]].", NPC.HENZIE,
        EffectType.ONESHOT, null, "Mana Vault|2X2|2", "Emrakul, the Aeons Torn|2X2|2") {
        @Override
        public String formatEffectCardDescription(String description) {
            if (getCardReferences().size() != 2) {
                throw new IllegalStateException("Expected an Item and a Fellow for " + getId());
            }
            return String.format(description, getCardReferences().toArray());
        }

        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, getCardReferences(), CarryCardType.ITEM);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, getReferencedCardNames());
        }
    },
    HENZIE_CONTRABAND("npc_henzie_contraband", "Henzie's Contraband",
        "Lose 3 {{Max. Life}}. Remove 3 random cards from your deck. Choose 3 out of 20 cards from the Commander Banlist to add to your deck.", NPC.HENZIE,
        EffectType.ONESHOT, null) {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            run.loseMaxLife(3);
            List<PaperCard> banlistCards = run.getBanlistCardsForActiveCommander();
            swapDeckCards(run, ctx, banlistCards);
        }
        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return run.getMaxLife() > 3;
        }
    },
    HENZIE_PRECIOUS("npc_henzie_precious", "Henzie's Precious",
        GAIN_ITEM_DESCRIPTION, NPC.HENZIE,
        EffectType.ONESHOT, "The One Ring|LTR|3") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, ImmutableList.of(getEffectCardReference()),
                CarryCardType.ITEM);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, ImmutableList.of(getEffectCardReference()));
        }
    },
    HENZIE_EXQUISITE_TRAITS("npc_henzie_exquisite_traits", "Exquisite Traits",
        "Gain 2 random Chest {{Traits}}.", NPC.HENZIE,
        EffectType.ONESHOT, null) {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            List<ChestEffect> chestTraits = ChestEffect.getAvailableEffects(run, EffectType.PERMANENT);
            Collections.shuffle(chestTraits, MyRandom.getRandom());
            for (int i = 0; i < Math.min(2, chestTraits.size()); i++) {
                run.addChestEffect(chestTraits.get(i));
            }
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return !ChestEffect.getAvailableEffects(run, EffectType.PERMANENT).isEmpty();
        }
    },
    HENZIE_GAMECHANGERS("npc_henzie_gamechangers", "Henzie's Gamechangers",
        "Remove 3 random cards from your deck. Choose 3 out of 20 cards from the Gamechanger list to add to your deck.", NPC.HENZIE,
        EffectType.ONESHOT, null) {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            List<PaperCard> gamechangerCards = run.getGamechangerCardsForActiveCommander();
            swapDeckCards(run, ctx, gamechangerCards);
        }
    },
    HENZIE_MYTHICS("npc_henzie_mythics", "Henzie's Mythics",
        "Gain 3 random mythic rare cards from your {{Reward Pool}}.", NPC.HENZIE,
        EffectType.ONESHOT, null) {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCardsFromCardRewardPool(run, ctx, 3, PaperCardPredicates.IS_MYTHIC_RARE);
        }
    },
    HENZIE_CHERISHED("npc_henzie_cherished", "Henzie's Cherished",
        ADD_CARDS_DESCRIPTION, NPC.HENZIE,
        EffectType.ONESHOT, null, "Mana Crypt|2XM|2", "Ugin, the Spirit Dragon|M21|2") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCardsToDeck(run, ctx, getCardReferences());
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAnyCardToDeck(run, getReferencedCardNames());
        }
    },
    HENZIE_CITY("npc_henzie_city", "Henzie's City",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.HENZIE,
        EffectType.PERMANENT, "Henzie Trait - Henzie's City", "City of Brass|2X2|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getCardReferences();
        }
    },
    HENZIE_FIELD("npc_henzie_field", "Henzie's Field",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.HENZIE,
        EffectType.PERMANENT, "Henzie Trait - Henzie's Field", "Field of the Dead|M20|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getCardReferences();
        }
    },
    HENZIE_DRAMATIC_ENTRANCE("npc_henzie_dramatic_entrance", "Dramatic Entrance",
        GAIN_TRAIT_DESCRIPTION, NPC.HENZIE,
        EffectType.PERMANENT, "Henzie Trait - Dramatic Entrance") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    HENZIE_STREET_SMART("npc_henzie_street_smart", "Street Smart",
        GAIN_TRAIT_DESCRIPTION, NPC.HENZIE,
        EffectType.PERMANENT, "Henzie Trait - Street Smart") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    HENZIE_SO_MODERATE("npc_henzie_so_moderate", "So Moderate",
        GAIN_TRAIT_DESCRIPTION, NPC.HENZIE,
        EffectType.PERMANENT, "Henzie Trait - So Moderate") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    HENZIE_TOMB("npc_henzie_tomb", "Henzie's Tomb",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.HENZIE,
        EffectType.PERMANENT, "Henzie Trait - Henzie's Tomb", "Ancient Tomb|UMA|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getCardReferences();
        }
    },
    HENZIE_TORMENTOR("npc_henzie_tormentor", "Tormentor",
        GAIN_TRAIT_DESCRIPTION, NPC.HENZIE,
        EffectType.PERMANENT, "Henzie Trait - Tormentor") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    HENZIE_CONNECTIONS("npc_henzie_connections", "Henzie's Connections",
        GAIN_TRAIT_DESCRIPTION, NPC.HENZIE,
        EffectType.PERMANENT, "Henzie Trait - Henzie's Connections") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },

    // Narset effects
    NARSET_SINS("npc_narset_sins", "Narset's Sins",
        GAIN_ITEM_DESCRIPTION, NPC.NARSET,
        EffectType.ONESHOT, null, "Narset Item - Corrupted Powerstone", "Narset Item - Chaos Capsule") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, getCardReferences(), CarryCardType.ITEM);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, getCardReferences());
        }
    },
    NARSET_UTENSILS("npc_narset_utensils", "Narset's Utensils",
        GAIN_ITEM_DESCRIPTION, NPC.NARSET,
        EffectType.ONESHOT, null, "Fractured Powerstone|MOC|1", "Ichor Elixir|MOC|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, getCardReferences(), CarryCardType.ITEM);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, getReferencedCardNames());
        }
    },
    NARSET_ESCORTS("npc_narset_escorts", "Narset's Escorts",
        GAIN_FELLOW_DESCRIPTION, NPC.NARSET,
        EffectType.ONESHOT, null, "Roaming Throne|LCI|1", "Walking Ballista|2XM|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, getCardReferences(), CarryCardType.FELLOW);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, getReferencedCardNames());
        }
    },
    NARSET_TRAVELOGUE("npc_narset_travelogue", "Narset's Travelogue",
        ADD_CARDS_DESCRIPTION, NPC.NARSET,
        EffectType.ONESHOT, null, "Horizon of Progress|M3C|1", "Talon Gates of Madara|M3C|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCardsToDeck(run, ctx, getCardReferences());
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAnyCardToDeck(run, getCardReferences());
        }
    },
    NARSET_FARSIGHT("npc_narset_farsight", "Farsight",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Farsight") {
        @Override
        public void onPathUpdate(PathUpdateContext ctx, RogueRun run) {
            ctx.additionalVisiblePlaneboundRows += 3;
        }
    },
    NARSET_PASSAGE("npc_narset_passage", "Narset's Passage",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Narset's Passage", "Rogue's Passage|FDC|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getCardReferences();
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAnyCardToDeck(run, getReferencedCardNames());
        }
    },
    NARSET_TOWER("npc_narset_tower", "Narset's Tower",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Narset's Tower", "Reliquary Tower|CMM|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getCardReferences();
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAnyCardToDeck(run, getReferencedCardNames());
        }
    },
    NARSET_VAULT("npc_narset_vault", "Narset's Vault",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Narset's Vault", "Vault of the Archangel|TDC|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getCardReferences();
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAnyCardToDeck(run, getReferencedCardNames());
        }
    },
    NARSET_WOLF_RUN("npc_narset_wolf_run", "Narset's Wolf Run",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Narset's Wolf Run", "Kessig Wolf Run|TDC|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getCardReferences();
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAnyCardToDeck(run, getReferencedCardNames());
        }
    },
    NARSET_CHAOSWALKER("npc_chaoswalker", "Chaoswalker",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Chaoswalker") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    NARSET_DARKWALKER("npc_narset_darkwalker", "Darkwalker",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Darkwalker") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    NARSET_LIGHTWALKER("npc_narset_lightwalker", "Lightwalker",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Lightwalker") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    NARSET_MATTERWALKER("npc_narset_matterwalker", "Matterwalker",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Matterwalker") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    NARSET_MINDWALKER("npc_narset_mindwalker", "Mindwalker",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Mindwalker") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    NARSET_CHAOSS_PROTECTION("npc_narset_chaoss_protection", "Chaos's Protection",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Chaos's Protection") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    NARSET_CHAOTIC_TITHE("npc_narset_chaotic_tithe", "Chaotic Tithe",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Chaotic Tithe") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    NARSET_CHAOTIC_TUTOR("npc_narset_chaotic_tutor", "Chaotic Tutor",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Chaotic Tutor") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    NARSET_NEGATION_OF_CHAOS("npc_narset_negation_of_chaos", "Negation of Chaos",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Negation of Chaos") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    NARSET_WRATH_OF_CHAOS("npc_narset_wrath_of_chaos", "Wrath of Chaos",
        GAIN_TRAIT_DESCRIPTION, NPC.NARSET,
        EffectType.PERMANENT, "Narset Trait - Wrath of Chaos") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },

    // Tyvar effects
    TYVAR_COMPANIONS("npc_tyvar_companions", "Tyvar's Companions",
        GAIN_FELLOW_DESCRIPTION, NPC.TYVAR,
        EffectType.ONESHOT, null, "Loyal Apprentice|CMM|1", "Loyal Unicorn|CMM|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, getCardReferences(), CarryCardType.FELLOW);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, getReferencedCardNames());
        }
    },
    TYVAR_FOLLOWERS("npc_tyvar_followers", "Tyvar's Followers",
        GAIN_FELLOW_DESCRIPTION, NPC.TYVAR,
        EffectType.ONESHOT, null, "Loyal Guardian|CMM|1", "Loyal Subordinate|CMM|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, getCardReferences(), CarryCardType.FELLOW);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, getReferencedCardNames());
        }
    },
    TYVAR_PETS("npc_tyvar_pets", "Tyvar's Pets",
        GAIN_FELLOW_DESCRIPTION, NPC.TYVAR,
        EffectType.ONESHOT, null, "Loyal Drake|CMM|1", "Loyal Unicorn|CMM|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, getCardReferences(), CarryCardType.FELLOW);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, getReferencedCardNames());
        }
    },
    TYVAR_ARMORY("npc_tyvar_armory", "Tyvar's Armory",
        GAIN_ITEM_DESCRIPTION, NPC.TYVAR,
        EffectType.ONESHOT, null, "Commander's Sphere|CMM|1", "Commander's Plate|CMR|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, getCardReferences(), CarryCardType.ITEM);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, getReferencedCardNames());
        }
    },
    TYVAR_LOADOUT("npc_tyvar_loadout", "Tyvar's Loadout",
        GAIN_ITEM_DESCRIPTION, NPC.TYVAR,
        EffectType.ONESHOT, null, "Skullclamp|MSC|2", "Swiftfoot Boots|FDN|2") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, getCardReferences(), CarryCardType.ITEM);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, getReferencedCardNames());
        }
    },
    TYVAR_RESPITE("npc_tyvar_respite", "Tyvar's Respite",
        GAIN_ITEM_DESCRIPTION, NPC.TYVAR,
        EffectType.ONESHOT, null, "Campfire|CMM|1", "Tome of Legends|MKC|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCarryCards(run, ctx, getCardReferences(), CarryCardType.ITEM);
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAllCarryCards(run, getCardReferences());
        }
    },
    TYVAR_STAPLES("npc_tyvar_staples", "Tyvar's Staples",
        "Add a %s to your deck.", NPC.TYVAR,
        EffectType.ONESHOT, null, "Sol Ring|CMM|2", "Arcane Signet|CMM|2") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            addCardsToDeck(run, ctx, getCardReferences());
        }

        @Override
        public boolean isChoiceAvailable(RogueRun run) {
            return canAddAnyCardToDeck(run, getReferencedCardNames());
        }
    },
    TYVAR_AUGMENTED("npc_tyvar_augmented_commander", "Augmented Commander",
        GAIN_TRAIT_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Augmented Commander") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    TYVAR_BASTION("npc_tyvar_bastion_commander", "Bastion Commander",
        GAIN_TRAIT_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Bastion Commander") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    TYVAR_BLOODSWORN("npc_tyvar_bloodsworn_commander", "Bloodsworn Commander",
        GAIN_TRAIT_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Bloodsworn Commander") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    TYVAR_BRAWLER("npc_tyvar_brawler_commander", "Brawler Commander",
        GAIN_TRAIT_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Brawler Commander") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    TYVAR_CHARLATAN("npc_tyvar_charlatan_commander", "Charlatan Commander",
        GAIN_TRAIT_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Charlatan Commander") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    TYVAR_CHEF("npc_tyvar_chef_commander", "Master Chef Commander",
        GAIN_TRAIT_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Master Chef Commander") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    TYVAR_CRIMINAL("npc_tyvar_criminal_commander", "Criminal Commander",
        GAIN_TRAIT_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Criminal Commander") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    TYVAR_CULTIST("npc_tyvar_cultist_commander", "Cultist Commander",
        GAIN_TRAIT_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Cultist Commander") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    TYVAR_FLAME("npc_tyvar_flame_commander", "Flame Commander",
        GAIN_TRAIT_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Flame Commander") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    TYVAR_SAGE("npc_tyvar_sage_commander", "Sage Commander",
        GAIN_TRAIT_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Sage Commander") {
        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
        }
    },
    TYVAR_BEACON("npc_tyvar_beacon", "Tyvar's Beacon",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Tyvar's Beacon", "Command Beacon|OTC|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getReferencedCardNames();
        }
    },
    TYVAR_PALACE("npc_tyvar_palace", "Tyvar's Palace",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Tyvar's Palace", "Opal Palace|SOC|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getReferencedCardNames();
        }
    },
    TYVAR_SANCTUM("npc_tyvar_sanctum", "Tyvar's Sanctum",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Tyvar's Sanctum", "Sanctum of Eternity|C19|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getReferencedCardNames();
        }
    },
    TYVAR_WAR_ROOM("npc_tyvar_war_room", "Tyvar's War Room",
        GAIN_TRAIT_DESCRIPTION + " " + GAIN_WOUND_DESCRIPTION, NPC.TYVAR,
        EffectType.PERMANENT, "Tyvar Trait - Tyvar's War Room", "War Room|FDC|1") {
        @Override
        public void applyEffect(RogueRun run, EffectResultContext ctx) {
            gainWound(run, ctx);
        }

        @Override
        public void onMatchStart(RegisteredPlayer human, RegisteredPlayer opponent, RogueRun run) {
            addEffectCardToCommandZone(human);
            RogueEffect.addCardToBattlefield(getCardReferences().get(0), human);
        }

        @Override
        public List<String> getDuplicateProtectedCardReferences() {
            return getReferencedCardNames();
        }
    };

    private final String id;
    private final String displayName;
    private final String description;
    private final NPC ownerNpc;
    private final EffectType effectType;
    private final String effectCardReference;
    private final List<String> cardReferences;

    NPCEffect(String id, String displayName, String description, NPC ownerNpc, EffectType effectType,
              String effectCardReference, String... cardReferences) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.ownerNpc = ownerNpc;
        this.effectType = effectType;
        this.effectCardReference = effectCardReference;
        this.cardReferences = ImmutableList.copyOf(cardReferences);
    }

    @Override
    public EffectType getEffectType() { return effectType; }

    @Override
    public String getId() { return id; }

    @Override
    public String getDisplayName() { return displayName; }

    @Override
    public String getRawDescription() { return formatEffectCardDescription(description); }

    @Override
    public String getEffectCardReference() { return effectCardReference; }

    @Override
    public List<String> getCardReferences() { return cardReferences; }

    final List<String> getReferencedCardNames() {
        return cardReferences.stream().map(TextHelper::extractCardNameFromReference).collect(Collectors.toList());
    }

    private static boolean canAddAnyCardToDeck(RogueRun run, List<String> references) {
        return references.stream().map(RogueEffect::resolveCardReference).anyMatch(run::canAddCardToDeck);
    }

    public NPC getOwnerNpc() { return ownerNpc; }

    public boolean isChoiceAvailable(RogueRun run) { return true; }

    public static List<NPCEffect> getEffectsForNpc(NPC npc, RogueRun run) {
        List<String> activeNpcEffectIds = run == null ? ImmutableList.of() : run.getActiveNPCEffects().stream()
            .map(RogueEffect::getId)
            .collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));
        List<NPCEffect> effects = new ArrayList<>();
        for (NPCEffect effect : values()) {
            if (effect.ownerNpc == npc
                && (effect.effectType != EffectType.PERMANENT || !activeNpcEffectIds.contains(effect.id))
                && (run == null || effect.isChoiceAvailable(run))) {
                effects.add(effect);
            }
        }
        return effects;
    }

    public static NPCEffect fromId(String id) {
        for (NPCEffect b : values())
            if (b.id.equals(id)) return b;
        return null;
    }
}
