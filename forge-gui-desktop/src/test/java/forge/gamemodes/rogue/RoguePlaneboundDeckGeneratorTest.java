package forge.gamemodes.rogue;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

import forge.StaticData;
import forge.card.CardMockTestCase;
import forge.card.CardRarity;
import forge.deck.CardRelationMatrixGenerator;
import forge.deck.Deck;
import forge.deck.DeckFormat;
import forge.deck.DeckSection;
import forge.deck.DeckgenUtil;
import forge.gamemodes.rogue.RoguePlaneboundDeckGenerator.ActConfiguration;
import forge.gamemodes.rogue.RoguePlaneboundDeckGenerator.GeneratedDeck;
import forge.item.PaperCard;
import forge.model.FModel;
import forge.util.MyRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class RoguePlaneboundDeckGeneratorTest extends CardMockTestCase {
    private StaticData testData;
    private Predicate<PaperCard> previousCommanderPredicate;
    private Random previousRandom;
    private HashMap<String, List<Map.Entry<PaperCard, Integer>>> previousMatrix;

    @BeforeMethod
    public void prepareGeneration() {
        testData = FModel.getMagicDb();
        previousCommanderPredicate = testData.getCommanderPredicate();
        testData.setCommanderPredicate(card -> true);
        previousRandom = MyRandom.getRandom();
        MyRandom.setRandom(new Random(0));
        previousMatrix = CardRelationMatrixGenerator.cardPools.put(
            DeckFormat.Commander.toString(), new HashMap<>());
    }

    @AfterMethod(alwaysRun = true)
    public void restoreGeneration() {
        if (testData != null) {
            testData.setCommanderPredicate(previousCommanderPredicate);
        }
        MyRandom.setRandom(previousRandom);
        if (previousMatrix == null) {
            CardRelationMatrixGenerator.cardPools.remove(DeckFormat.Commander.toString());
        } else {
            CardRelationMatrixGenerator.cardPools.put(DeckFormat.Commander.toString(), previousMatrix);
        }
    }

    @Test
    public void actOneOmitsRestrictedCards() {
        List<PaperCard> restrictedCards = List.of(getCard("Sol Ring"), getCard("Arcane Signet"),
            getCard("Path to Exile"), getCard("Swords to Plowshares"));
        Deck source = createSourceDeck(restrictedCards);
        PaperCard commander = source.getCommanders().get(0);
        PaperCard plains = getCard("Plains");
        List<PaperCard> candidates = new ArrayList<>(source.getMain().toFlatList());
        GeneratedDeck generated;

        try (MockedStatic<RogueConfig> config = Mockito.mockStatic(RogueConfig.class);
                MockedStatic<DeckgenUtil> deckgen = Mockito.mockStatic(DeckgenUtil.class)) {
            config.when(() -> RogueConfig.getRandomCardsForEdition(Mockito.any(),
                Mockito.eq(commander.getEdition()))).thenAnswer(invocation -> {
                    Predicate<PaperCard> eligible = invocation.getArgument(0);
                    return candidates.stream().filter(eligible).distinct().toList();
                });
            config.when(() -> RogueConfig.getBasicLandEdition(null, commander)).thenReturn(plains.getEdition());
            config.when(() -> RogueConfig.getBasicLandPrint("Plains", plains.getEdition())).thenReturn(plains);
            config.when(() -> RogueConfig.getEligiblePlanes(Set.of())).thenReturn(List.of());
            deckgen.when(() -> DeckgenUtil.generateRandomCommanderDeck(Mockito.eq(commander),
                Mockito.eq(DeckFormat.Commander), Mockito.eq(false), Mockito.eq(false), Mockito.eq(2)))
                .thenReturn(source);

            generated = RoguePlaneboundDeckGenerator.generate(List.of(commander), ActConfiguration.ACT_1);
        }

        assertNotNull(generated);
        Deck deck = generated.deck();
        assertEquals(deck.getCommanders(), List.of(commander));
        assertEquals(deck.getMain().countAll(), 42);
        assertEquals(deck.getMain().countAll(card -> card.getRules().getType().isLand()), 18);
        for (PaperCard restricted : restrictedCards) {
            assertFalse(deck.getMain().toFlatList().stream()
                .anyMatch(card -> card.getName().equals(restricted.getName())), restricted.getName());
        }
    }

    private Deck createSourceDeck(List<PaperCard> restrictedCards) {
        Deck deck = new Deck("Controlled Planebound");
        deck.getOrCreate(DeckSection.Commander).add(getCard("Giada, Font of Hope"));
        for (String name : List.of("Savannah Lions", "Elite Vanguard", "Suntail Hawk", "Soul Warden",
            "Soul's Attendant", "Mother of Runes", "White Knight", "Silver Knight", "Youthful Valkyrie",
            "Serra Avenger", "Leonin Skyhunter", "Knight of Meadowgrain", "Ajani's Pridemate",
            "Lone Missionary", "Stormfront Pegasus", "Inspiring Overseer", "Angel of Vitality", "Fiend Hunter",
            "Banisher Priest", "Benalish Marshal", "Mentor of the Meek", "Aven Riftwatcher", "Kor Sanctifiers",
            "Kor Hookmaster", "Restoration Angel", "Angel of Condemnation", "Angel of Finality", "Seraph of Dawn",
            "Loxodon Gatekeeper", "Inspiring Captain", "Serra Angel", "Angel of Mercy", "Dawnstrike Paladin")) {
            deck.getMain().add(getCard(name));
        }
        deck.getMain().addAllFlat(restrictedCards);
        deck.getMain().add(getCard("Plains"), 18);
        return deck;
    }

    private PaperCard getCard(String name) {
        PaperCard card = testData.getCommonCards().getAllCards(name).stream()
            .filter(candidate -> candidate.getRarity() != CardRarity.MythicRare).findFirst().orElse(null);
        assertNotNull(card, "Missing fixture card " + name);
        return card;
    }
}
