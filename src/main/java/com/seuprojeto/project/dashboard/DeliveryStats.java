package com.seuprojeto.project.dashboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * All dashboard calculations. Takes lists of {@link DeliveryFact} and returns numbers,
 * so each method can be tested with a few hand-made records.
 */
public final class DeliveryStats {

    /** The key numbers shown at the top. */
    public record Kpis(long orders, double lateSharePct, double avgDelayOfLateDays, double avgReviewScore) {
    }

    /** One bar or point of a chart: label, value and the number of orders behind it. */
    public record Bar(String label, double value, long orders) {
    }

    /** Delay bands for the "how much does a delay hurt" chart. */
    public static final List<String> DELAY_BANDS = List.of("On time", "1-3 days late", "4-7 days late", "8+ days late");

    private DeliveryStats() {
    }

    public static Kpis kpis(List<DeliveryFact> facts) {
        long n = facts.size();
        long late = facts.stream().filter(DeliveryFact::isLate).count();
        double avgDelay = facts.stream().filter(DeliveryFact::isLate)
                .mapToLong(DeliveryFact::delayDays).average().orElse(0);
        double avgScore = facts.stream().filter(f -> f.reviewScore() != null)
                .mapToDouble(DeliveryFact::reviewScore).average().orElse(0);
        return new Kpis(n, n == 0 ? 0 : 100.0 * late / n, avgDelay, avgScore);
    }

    /** % of late orders by state, worst first. */
    public static List<Bar> lateShareByState(List<DeliveryFact> facts) {
        return lateShareBy(facts, DeliveryFact::state, 1, Integer.MAX_VALUE);
    }

    /** Categories with the highest % late (only those with at least minOrders orders). */
    public static List<Bar> topLateCategories(List<DeliveryFact> facts, int minOrders, int limit) {
        return lateShareBy(facts, DeliveryFact::category, minOrders, limit);
    }

    /** Sellers with the highest % late (only those with at least minOrders orders). */
    public static List<Bar> topLateSellers(List<DeliveryFact> facts, int minOrders, int limit) {
        return lateShareBy(facts, DeliveryFact::sellerId, minOrders, limit);
    }

    /** % late per month, in time order (only months with at least minOrders orders). */
    public static List<Bar> lateShareByMonth(List<DeliveryFact> facts, int minOrders) {
        Map<String, long[]> byMonth = new TreeMap<>();
        for (DeliveryFact f : facts) {
            long[] acc = byMonth.computeIfAbsent(f.purchaseMonth().toString(), k -> new long[2]);
            acc[0]++;
            if (f.isLate()) {
                acc[1]++;
            }
        }
        List<Bar> result = new ArrayList<>();
        byMonth.forEach((month, acc) -> {
            if (acc[0] >= minOrders) {
                result.add(new Bar(month, 100.0 * acc[1] / acc[0], acc[0]));
            }
        });
        return result;
    }

    /** Average review score per delay band (only orders with a review). */
    public static List<Bar> reviewScoreByDelayBand(List<DeliveryFact> facts) {
        Map<String, double[]> byBand = new LinkedHashMap<>();
        DELAY_BANDS.forEach(b -> byBand.put(b, new double[2]));
        for (DeliveryFact f : facts) {
            if (f.reviewScore() == null) {
                continue;
            }
            double[] acc = byBand.get(delayBand(f.delayDays()));
            acc[0] += f.reviewScore();
            acc[1]++;
        }
        List<Bar> result = new ArrayList<>();
        byBand.forEach((band, acc) -> result.add(new Bar(band, acc[1] == 0 ? 0 : acc[0] / acc[1], (long) acc[1])));
        return result;
    }

    public static String delayBand(long delayDays) {
        if (delayDays <= 0) {
            return DELAY_BANDS.get(0);
        } else if (delayDays <= 3) {
            return DELAY_BANDS.get(1);
        } else if (delayDays <= 7) {
            return DELAY_BANDS.get(2);
        }
        return DELAY_BANDS.get(3);
    }

    private static List<Bar> lateShareBy(List<DeliveryFact> facts, Function<DeliveryFact, String> key,
                                         int minOrders, int limit) {
        Map<String, long[]> groups = new TreeMap<>();
        for (DeliveryFact f : facts) {
            long[] acc = groups.computeIfAbsent(key.apply(f), k -> new long[2]);
            acc[0]++;
            if (f.isLate()) {
                acc[1]++;
            }
        }
        return groups.entrySet().stream()
                .filter(e -> e.getValue()[0] >= minOrders)
                .map(e -> new Bar(e.getKey(), 100.0 * e.getValue()[1] / e.getValue()[0], e.getValue()[0]))
                .sorted(Comparator.comparingDouble(Bar::value).reversed().thenComparing(Bar::label))
                .limit(limit)
                .toList();
    }
}