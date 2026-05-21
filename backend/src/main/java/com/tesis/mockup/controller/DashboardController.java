package com.tesis.mockup.controller;

import com.tesis.mockup.model.Currency;
import com.tesis.mockup.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/metrics")
    public Map<String, Object> getMetrics(@RequestParam(defaultValue = "ARS") Currency currency) {
        return dashboardService.getMetrics(currency);
    }

    @GetMapping("/charts/cashflow")
    public Map<String, Object> getCashFlowChart(@RequestParam(defaultValue = "ARS") Currency currency) {
        return dashboardService.getCashFlowChart(currency);
    }

    @GetMapping("/charts/investments")
    public Map<String, Object> getInvestmentsChart(@RequestParam(defaultValue = "ARS") Currency currency) {
        return dashboardService.getInvestmentsChart(currency);
    }

    @GetMapping("/charts/card-debt")
    public Map<String, Object> getCardDebtChart(@RequestParam(defaultValue = "ARS") Currency currency) {
        return dashboardService.getCardDebtChart(currency);
    }

    @GetMapping("/charts/performance")
    public Map<String, Object> getPerformanceChart(@RequestParam(defaultValue = "ARS") Currency currency) {
        return dashboardService.getPerformanceChart(currency);
    }
}
