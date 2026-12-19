package com.seuprojeto.project.dashboard;

import com.seuprojeto.project.dashboard.DeliveryStats.Bar;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;
import java.util.List;

/**
 * Answers http://localhost:8080/ with the dashboard page (templates/dashboard.html).
 * Filters arrive in the URL, for example: /?state=SP&from=2017-01&to=2017-12
 */
@Controller
public class DashboardController {

    /** A category or seller only enters the ranking if it has at least this many orders. */
    static final int MIN_ORDERS_CATEGORY = 30;
    static final int MIN_ORDERS_SELLER = 20;
    /** Months with fewer orders than this are hidden in the monthly chart (too little data). */
    static final int MIN_ORDERS_MONTH = 30;

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(name = "state", required = false) String state,
                            @RequestParam(name = "category", required = false) String category,
                            @RequestParam(name = "from", required = false) String from,
                            @RequestParam(name = "to", required = false) String to,
                            Model model) {

        DashboardFilter filter = new DashboardFilter(
                blankToNull(state), blankToNull(category), toMonth(from), toMonth(to));
        List<DeliveryFact> all = service.allFacts();
        List<DeliveryFact> facts = service.filteredFacts(filter);

        // options for the drop-down lists
        model.addAttribute("states", all.stream().map(DeliveryFact::state).distinct().sorted().toList());
        model.addAttribute("categories", all.stream().map(DeliveryFact::category).distinct().sorted().toList());
        model.addAttribute("selState", filter.state());
        model.addAttribute("selCategory", filter.category());
        model.addAttribute("selFrom", from == null ? "" : from);
        model.addAttribute("selTo", to == null ? "" : to);

        // key numbers
        model.addAttribute("kpis", DeliveryStats.kpis(facts));

        // charts
        addChart(model, "byState", DeliveryStats.lateShareByState(facts));
        addChart(model, "byBand", DeliveryStats.reviewScoreByDelayBand(facts));
        addChart(model, "byCategory", DeliveryStats.topLateCategories(facts, MIN_ORDERS_CATEGORY, 10));
        addChart(model, "byMonth", DeliveryStats.lateShareByMonth(facts, MIN_ORDERS_MONTH));
        model.addAttribute("topSellers", DeliveryStats.topLateSellers(facts, MIN_ORDERS_SELLER, 10));
        model.addAttribute("minCategory", MIN_ORDERS_CATEGORY);
        model.addAttribute("minSeller", MIN_ORDERS_SELLER);

        return "dashboard";
    }

    /** Passes a chart to the page as simple lists: labels, values (1 decimal) and order counts. */
    private static void addChart(Model model, String name, List<Bar> bars) {
        model.addAttribute(name + "Labels", bars.stream().map(Bar::label).toList());
        model.addAttribute(name + "Values", bars.stream().map(b -> Math.round(b.value() * 10) / 10.0).toList());
        model.addAttribute(name + "Orders", bars.stream().map(Bar::orders).toList());
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    private static YearMonth toMonth(String s) {
        return s == null || s.isBlank() ? null : YearMonth.parse(s);
    }
}