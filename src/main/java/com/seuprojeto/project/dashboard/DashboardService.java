package com.seuprojeto.project.dashboard;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.RFC4180ParserBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the Olist CSV files once (on the first visit to the dashboard),
 * keeps the delivered orders in memory and applies the filters.
 */
@Service
public class DashboardService {

    private volatile List<DeliveryFact> facts;

    /** All delivered orders (loaded only once). */
    public List<DeliveryFact> allFacts() {
        if (facts == null) {
            synchronized (this) {
                if (facts == null) {
                    facts = loadFacts();
                }
            }
        }
        return facts;
    }

    /** The orders that match the selected filters. */
    public List<DeliveryFact> filteredFacts(DashboardFilter filter) {
        return allFacts().stream().filter(filter::matches).toList();
    }

    private List<DeliveryFact> loadFacts() {
        long start = System.currentTimeMillis();
        List<DeliveryFact> result = DeliveryFactBuilder.build(
                read("olist_customers_dataset.csv"),
                read("olist_orders_dataset.csv"),
                read("olist_order_items_dataset.csv"),
                read("olist_products_dataset.csv"),
                read("product_category_name_translation.csv"),
                read("olist_order_reviews_dataset.csv"));
        System.out.println("Dashboard: loaded " + result.size() + " delivered orders in "
                + (System.currentTimeMillis() - start) + " ms");
        return result;
    }

    /**
     * Reads a CSV from the resources/data folder and returns its rows without the header.
     * Uses the standard CSV rules (RFC 4180): OpenCSV's default parser treats a backslash as an
     * escape character, which breaks on review texts such as "... nada :\".
     */
    private static List<String[]> read(String fileName) {
        List<String[]> rows = new ArrayList<>();
        try (CSVReader reader = new CSVReaderBuilder(new InputStreamReader(
                new ClassPathResource("data/" + fileName).getInputStream(), StandardCharsets.UTF_8))
                .withCSVParser(new RFC4180ParserBuilder().build())
                .build()) {
            reader.readNext(); // skip header
            String[] row;
            while ((row = reader.readNext()) != null) {
                rows.add(row);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Could not read " + fileName, e);
        }
        return rows;
    }
}