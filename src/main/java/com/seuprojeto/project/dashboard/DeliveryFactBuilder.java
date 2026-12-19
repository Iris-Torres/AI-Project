package com.seuprojeto.project.dashboard;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Joins the Olist tables into a list of {@link DeliveryFact}.
 * Uses no Spring and no files: it receives rows that were already read (without header), so it is easy to test.
 *
 * Rules (also documented in docs/dashboard.md):
 * - Only orders with status "delivered" and with both a delivery date and a promised date are included.
 * - Delay in days = delivery day - promised day (only the day counts, not the time).
 * - If an order has several reviews, we use the average.
 * - Category and seller come from the order's first item (order_item_id = 1).
 */
public final class DeliveryFactBuilder {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DeliveryFactBuilder() {
    }

    public static List<DeliveryFact> build(
            List<String[]> customers,     // customer_id, customer_unique_id, zip, city, state
            List<String[]> orders,        // order_id, customer_id, status, purchase, approved, carrier, delivered, estimated
            List<String[]> items,         // order_id, order_item_id, product_id, seller_id, ...
            List<String[]> products,      // product_id, product_category_name, ...
            List<String[]> translations,  // product_category_name, product_category_name_english
            List<String[]> reviews) {     // review_id, order_id, review_score, ...

        Map<String, String> stateByCustomer = new HashMap<>();
        for (String[] c : customers) {
            stateByCustomer.put(c[0], c[4]);
        }

        Map<String, String> english = new HashMap<>();
        for (String[] t : translations) {
            english.put(t[0].strip(), t[1].strip());
        }

        Map<String, String> categoryByProduct = new HashMap<>();
        for (String[] p : products) {
            String name = p[1].isBlank() ? null : p[1];
            categoryByProduct.put(p[0], name == null ? "unknown" : english.getOrDefault(name, name));
        }

        // first item of each order
        Map<String, String[]> firstItem = new HashMap<>();
        for (String[] i : items) {
            if ("1".equals(i[1].strip())) {
                firstItem.put(i[0], i);
            }
        }

        // average review score per order
        Map<String, double[]> scoreSumAndCount = new HashMap<>();
        for (String[] r : reviews) {
            double[] acc = scoreSumAndCount.computeIfAbsent(r[1], k -> new double[2]);
            acc[0] += Integer.parseInt(r[2].strip());
            acc[1] += 1;
        }

        List<DeliveryFact> facts = new ArrayList<>();
        for (String[] o : orders) {
            if (!"delivered".equals(o[2]) || o[6].isBlank() || o[7].isBlank()) {
                continue;
            }
            LocalDate delivered = LocalDateTime.parse(o[6], FORMAT).toLocalDate();
            LocalDate promised = LocalDateTime.parse(o[7], FORMAT).toLocalDate();
            long delayDays = ChronoUnit.DAYS.between(promised, delivered);

            String[] item = firstItem.get(o[0]);
            String category = item == null ? "unknown" : categoryByProduct.getOrDefault(item[2], "unknown");
            String seller = item == null ? "unknown" : item[3];

            double[] acc = scoreSumAndCount.get(o[0]);
            Double score = acc == null ? null : acc[0] / acc[1];

            facts.add(new DeliveryFact(
                    o[0],
                    stateByCustomer.getOrDefault(o[1], "unknown"),
                    category,
                    seller,
                    YearMonth.from(LocalDateTime.parse(o[3], FORMAT)),
                    delayDays,
                    score));
        }
        return facts;
    }
}