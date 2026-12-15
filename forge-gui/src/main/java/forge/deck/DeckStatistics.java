package forge.deck;

import java.util.EnumMap;
import java.util.Map;
import java.util.Map.Entry;

import com.google.common.collect.Iterables;

import forge.card.CardRules;
import forge.card.CardType;
import forge.card.CardType.CoreType;
import forge.card.ColorSet;
import forge.card.MagicColor;
import forge.card.mana.ManaCost;
import forge.game.GameFormat;
import forge.item.PaperCard;
import forge.item.PaperCardPredicates;
import forge.model.FModel;
import forge.util.Localizer;

/**
 * Deck summary and mana charts.
 * Colour arrays are indexed in WUBRG + colourless order.
 */
public class DeckStatistics {
    public static final int CURVE_BUCKETS = 9; //0, 1, 2, ... 7, 8+
    public static final int COLOR_COUNT = 6;   //W U B R G C
    public static final byte[] COLOR_ORDER = {
            MagicColor.WHITE, MagicColor.BLUE, MagicColor.BLACK, MagicColor.RED, MagicColor.GREEN, MagicColor.COLORLESS
    };
    public static final String[] COLOR_SYMBOLS = {"W", "U", "B", "R", "G", "C"};

    public final int[] permanentCurve = new int[CURVE_BUCKETS];
    public final int[] spellCurve = new int[CURVE_BUCKETS];
    public final int[] pips = new int[COLOR_COUNT];
    public final int[] landSources = new int[COLOR_COUNT];

    public record Summary(int totalCards, int landCount, long totalManaCost, double expectedLands,
                          Map<CoreType, Integer> typeCounts, int otherTypes) {
        public int typeCount(CoreType type) {
            return typeCounts.getOrDefault(type, 0);
        }

        public double averageManaCost() {
            return Math.round((double) totalManaCost / Math.max(1, totalCards) * 100) / 100.0;
        }

        public double averageManaCostWithoutLands() {
            return Math.round((double) totalManaCost / Math.max(1, totalCards - landCount) * 100) / 100.0;
        }
    }

    public Summary summary = new Summary(0, 0, 0, 0, Map.of(), 0);

    public int totalPips;
    public int totalLandSources;
    /** One line per format with a points list that the cards use points in, or null when there is none. */
    public String pointsSummary;

    /** Deck composition includes commanders. Only the main deck supplies the opening hand. */
    public static DeckStatistics fromDeck(Deck deck) {
        DeckStatistics stats = new DeckStatistics();
        if (deck == null) {
            return stats;
        }
        CardPool main = deck.getMain();
        Iterable<Entry<PaperCard, Integer>> cards = deck.has(DeckSection.Commander)
                ? Iterables.concat(main, deck.get(DeckSection.Commander)) : main;
        stats.summary = collect(cards, main, stats);
        stats.finish();
        stats.pointsSummary = pointsSummary(deck);
        return stats;
    }

    /**
     * For example "Canadian Highlander points: 7 / 10". Counts every section of the deck, as the format's
     * legality check does.
     */
    public static String pointsSummary(final Deck deck) {
        final CardPool cards = deck.getAllCardsInASinglePool();
        final StringBuilder sb = new StringBuilder();
        for (final GameFormat format : FModel.getFormats()) {
            if (format.getMaxPoints() == 0) {
                continue;
            }
            final int points = format.getDeckPoints(cards);
            if (points > 0) {
                if (sb.length() > 0) {
                    sb.append("\n");
                }
                sb.append(Localizer.getInstance().getMessage("lblFormatPoints", format.getName(), points, format.getMaxPoints()));
            }
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    public static DeckStatistics fromPool(Iterable<Entry<PaperCard, Integer>> pool) {
        DeckStatistics stats = new DeckStatistics();
        stats.summary = collect(pool, null, stats);
        stats.finish();
        return stats;
    }

    public static boolean isOrHasLandFace(final CardRules rules) {
        if (rules.getType().isLand()) return true;
        return rules.getOtherPart() != null && rules.getOtherPart().getType().isLand();
    }

    /** Supply the main deck separately when the analyzed pool differs from the opening-hand pool. */
    public static Summary calculateSummary(Iterable<Entry<PaperCard, Integer>> pool, CardPool mainDeck) {
        return collect(pool, mainDeck, null);
    }

    private static Summary collect(Iterable<Entry<PaperCard, Integer>> pool, CardPool mainDeck, DeckStatistics charts) {
        if (pool == null) { return new Summary(0, 0, 0, 0, Map.of(), 0); }
        int total = 0;
        long totalManaCost = 0;
        int lands = 0;
        Map<CoreType, Integer> typeCounts = new EnumMap<>(CoreType.class);
        int otherTypes = 0;
        for (Entry<PaperCard, Integer> entry : pool) {
            PaperCard card = entry.getKey();
            int qty = entry.getValue();
            CardRules rules = card.getRules();
            if (rules == null || qty <= 0) { continue; }
            total += qty;
            totalManaCost += (long) rules.getManaCost().getCMC() * qty;
            if (isOrHasLandFace(rules)) {
                lands += qty;
            }
            // Count every matching type, but only count a card once in the deck total.
            boolean matched = false;
            for (CoreType type : rules.getType().getCoreTypes()) {
                if (type.isPermanent || CoreType.spellTypes.contains(type)) {
                    typeCounts.merge(type, qty, Integer::sum);
                    matched = true;
                }
            }
            if (!matched) {
                otherTypes += qty;
            }
            if (charts != null) {
                charts.addCard(rules, qty);
            }
        }

        int librarySize = total;
        int libraryLands = lands;
        if (mainDeck != null && mainDeck != pool) {
            librarySize = mainDeck.countAll();
            libraryLands = mainDeck.countAll(PaperCardPredicates.fromRules(DeckStatistics::isOrHasLandFace));
        }
        double expected = librarySize == 0 ? 0 : 7 * ((double) libraryLands / librarySize);
        return new Summary(total, lands, totalManaCost, Math.round(expected * 100) / 100.0, typeCounts, otherTypes);
    }

    private void addCard(CardRules rules, int qty) {
        CardType type = rules.getType();
        if (type.isLand()) {
            addLandSources(rules, qty);
            return;
        }

        ManaCost cost = rules.getManaCost();
        int bucket = Math.min(cost.getCMC(), CURVE_BUCKETS - 1);
        if (type.isInstant() || type.isSorcery()) {
            spellCurve[bucket] += qty;
        } else {
            permanentCurve[bucket] += qty;
        }

        int[] shards = cost.getColorShardCounts();
        for (int i = 0; i < COLOR_COUNT; i++) {
            pips[i] += shards[i] * qty;
        }
    }

    private void addLandSources(CardRules rules, int qty) {
        ColorSet identity = rules.getColorIdentity();
        boolean any = false;
        for (int i = 0; i < 5; i++) {
            if (identity.hasAnyColor(COLOR_ORDER[i])) {
                landSources[i] += qty;
                any = true;
            }
        }
        if (!any) {
            landSources[5] += qty; //colourless land
        }
    }

    private void finish() {
        totalPips = 0;
        totalLandSources = 0;
        for (int i = 0; i < COLOR_COUNT; i++) {
            totalPips += pips[i];
            totalLandSources += landSources[i];
        }
    }

    public int maxCurveValue() {
        int max = 1;
        for (int i = 0; i < CURVE_BUCKETS; i++) {
            max = Math.max(max, permanentCurve[i] + spellCurve[i]);
        }
        return max;
    }

    public static String formatCount(int value, int total) {
        return value + " (" + percent(value, total) + "%)";
    }

    public static int percent(int value, int total) {
        return total <= 0 ? 0 : (int) Math.round(value * 100.0 / total);
    }
}
