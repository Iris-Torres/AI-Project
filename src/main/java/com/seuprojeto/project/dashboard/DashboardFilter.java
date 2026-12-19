package com.seuprojeto.project.dashboard;

import java.time.YearMonth;

/**
 * What the manager selected in the filters. A null value means "all".
 */
public record DashboardFilter(String state, String category, YearMonth from, YearMonth to) {

    public static DashboardFilter none() {
        return new DashboardFilter(null, null, null, null);
    }

    public boolean matches(DeliveryFact f) {
        return (state == null || state.equals(f.state()))
                && (category == null || category.equals(f.category()))
                && (from == null || !f.purchaseMonth().isBefore(from))
                && (to == null || !f.purchaseMonth().isAfter(to));
    }
}