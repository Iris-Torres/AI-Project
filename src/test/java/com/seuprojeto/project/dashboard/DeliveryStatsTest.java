package com.seuprojeto.project.dashboard;

import org.junit.jupiter.api.Test;

import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests with 10 made-up orders. The expected results were calculated by hand
 * (the arithmetic is in the comments), so they do not depend on the code under test.
 */
class DeliveryStatsTest {

    private static final YearMonth JAN = YearMonth.of(2017, 1);
    private static final YearMonth FEB = YearMonth.of(2017, 2);

    //                        id     state  category  seller  month  delay  score
    private static final List<DeliveryFact> FACTS = List.of(
            new DeliveryFact("o1", "SP", "toys", "s1", JAN, -5, 5.0),
            new DeliveryFact("o2", "SP", "toys", "s1", JAN, 0, 4.0),
            new DeliveryFact("o3", "SP", "toys", "s1", JAN, 2, 4.0),
            new DeliveryFact("o4", "SP", "audio", "s2", JAN, 5, 2.0),
            new DeliveryFact("o5", "SP", "audio", "s2", JAN, 10, 1.0),
            new DeliveryFact("o6", "RJ", "toys", "s1", FEB, -1, 5.0),
            new DeliveryFact("o7", "RJ", "toys", "s1", FEB, 1, null),
            new DeliveryFact("o8", "RJ", "audio", "s2", FEB, -3, 5.0),
            new DeliveryFact("o9", "RJ", "audio", "s2", FEB, 8, 1.0),
            new DeliveryFact("o10", "RJ", "audio", "s2", FEB, -2, null));

    @Test
    void kpis() {
        DeliveryStats.Kpis k = DeliveryStats.kpis(FACTS);
        assertEquals(10, k.orders());
        // late (delay > 0): o3, o4, o5, o7, o9 = 5 of 10
        assertEquals(50.0, k.lateSharePct(), 1e-9);
        // average delay of late orders: (2 + 5 + 10 + 1 + 8) / 5 = 5.2
        assertEquals(5.2, k.avgDelayOfLateDays(), 1e-9);
        // average score of the 8 reviewed orders: (5+4+4+2+1+5+5+1) / 8 = 3.375
        assertEquals(3.375, k.avgReviewScore(), 1e-9);
    }

    @Test
    void onTimeIsNotLate() {
        // arriving on the promised day (delay 0) does not count as late
        assertEquals(false, FACTS.get(1).isLate());
    }

    @Test
    void lateShareByStateWorstFirst() {
        List<DeliveryStats.Bar> bars = DeliveryStats.lateShareByState(FACTS);
        // SP: o3, o4, o5 late = 3 of 5 = 60 %; RJ: o7, o9 = 2 of 5 = 40 %
        assertEquals("SP", bars.get(0).label());
        assertEquals(60.0, bars.get(0).value(), 1e-9);
        assertEquals("RJ", bars.get(1).label());
        assertEquals(40.0, bars.get(1).value(), 1e-9);
    }

    @Test
    void reviewScoreByDelayBand() {
        List<DeliveryStats.Bar> bars = DeliveryStats.reviewScoreByDelayBand(FACTS);
        // on time (o1, o2, o6, o8; o10 has no score): (5 + 4 + 5 + 5) / 4 = 4.75
        assertEquals(4.75, bars.get(0).value(), 1e-9);
        // 1-3 days (o3; o7 has no score): 4.0
        assertEquals(4.0, bars.get(1).value(), 1e-9);
        // 4-7 days (o4): 2.0
        assertEquals(2.0, bars.get(2).value(), 1e-9);
        // 8+ days (o5, o9): 1.0
        assertEquals(1.0, bars.get(3).value(), 1e-9);
    }

    @Test
    void categoriesRespectMinimumOrders() {
        // audio: o4, o5, o9 late of 5 = 60 %; toys: o3, o7 of 5 = 40 %
        List<DeliveryStats.Bar> bars = DeliveryStats.topLateCategories(FACTS, 5, 10);
        assertEquals("audio", bars.get(0).label());
        assertEquals(60.0, bars.get(0).value(), 1e-9);
        // with a minimum of 6 orders no category qualifies
        assertEquals(0, DeliveryStats.topLateCategories(FACTS, 6, 10).size());
    }

    @Test
    void lateShareByMonth() {
        List<DeliveryStats.Bar> bars = DeliveryStats.lateShareByMonth(FACTS, 1);
        // January = SP (60 %), February = RJ (40 %), in time order
        assertEquals("2017-01", bars.get(0).label());
        assertEquals(60.0, bars.get(0).value(), 1e-9);
        assertEquals("2017-02", bars.get(1).label());
        assertEquals(40.0, bars.get(1).value(), 1e-9);
    }

    @Test
    void filterByStateAndMonth() {
        DashboardFilter onlySp = new DashboardFilter("SP", null, null, null);
        assertEquals(5, FACTS.stream().filter(onlySp::matches).count());
        DashboardFilter onlyFeb = new DashboardFilter(null, null, FEB, FEB);
        assertEquals(5, FACTS.stream().filter(onlyFeb::matches).count());
        assertEquals(10, FACTS.stream().filter(DashboardFilter.none()::matches).count());
    }

    @Test
    void builderJoinsTablesAndKeepsOnlyDelivered() {
        List<String[]> customers = List.<String[]>of(new String[]{"c1", "u1", "01000", "sao paulo", "SP"});
        List<String[]> orders = List.of(
                // delivered 2 days after the promised date
                new String[]{"o1", "c1", "delivered", "2017-01-05 10:00:00", "", "", "2017-01-20 18:30:00", "2017-01-18 00:00:00"},
                // canceled: excluded
                new String[]{"o2", "c1", "canceled", "2017-01-06 10:00:00", "", "", "", "2017-01-25 00:00:00"});
        List<String[]> items = List.of(
                new String[]{"o1", "1", "p1", "s1"},
                new String[]{"o1", "2", "p2", "s2"});
        List<String[]> products = List.of(new String[]{"p1", "brinquedos"}, new String[]{"p2", "audio"});
        List<String[]> translations = List.<String[]>of(new String[]{"brinquedos", "toys"});
        List<String[]> reviews = List.of(new String[]{"r1", "o1", "4"}, new String[]{"r2", "o1", "1"});

        List<DeliveryFact> facts = DeliveryFactBuilder.build(customers, orders, items, products, translations, reviews);

        assertEquals(1, facts.size());
        DeliveryFact f = facts.get(0);
        assertEquals("SP", f.state());
        assertEquals("toys", f.category());   // first item, translated
        assertEquals("s1", f.sellerId());
        assertEquals(2, f.delayDays());       // 20 Jan - 18 Jan
        assertEquals(2.5, f.reviewScore(), 1e-9); // average of 4 and 1
        assertEquals(JAN, f.purchaseMonth());
    }

    @Test
    void orderWithoutReviewHasNoScore() {
        List<DeliveryFact> facts = DeliveryFactBuilder.build(
                List.<String[]>of(new String[]{"c1", "u1", "01000", "x", "RJ"}),
                List.<String[]>of(new String[]{"o1", "c1", "delivered", "2017-02-01 10:00:00", "", "", "2017-02-05 10:00:00", "2017-02-10 00:00:00"}),
                List.of(), List.of(), List.of(), List.of());
        assertNull(facts.get(0).reviewScore());
        assertEquals("unknown", facts.get(0).category());
        assertEquals(-5, facts.get(0).delayDays());
    }
}