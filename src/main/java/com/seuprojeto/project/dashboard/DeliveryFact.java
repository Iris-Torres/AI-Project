package com.seuprojeto.project.dashboard;

import java.time.YearMonth;

/**
 * One delivered order, with everything the dashboard needs.
 *
 * @param orderId       order ID
 * @param state         customer state (e.g. "SP")
 * @param category      category of the order's first item, in English ("unknown" if missing)
 * @param sellerId      seller of the order's first item
 * @param purchaseMonth month of purchase
 * @param delayDays     days between the promised date and the delivery date (negative = early)
 * @param reviewScore   average review score from 1 to 5, or null if the order has no review
 */
public record DeliveryFact(
        String orderId,
        String state,
        String category,
        String sellerId,
        YearMonth purchaseMonth,
        long delayDays,
        Double reviewScore) {

    /** Late = delivered after the promised day. */
    public boolean isLate() {
        return delayDays > 0;
    }
}