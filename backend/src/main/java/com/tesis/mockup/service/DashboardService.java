package com.tesis.mockup.service;

import com.tesis.mockup.model.*;
import com.tesis.mockup.model.Currency;
import com.tesis.mockup.repository.CardTransactionRepository;
import com.tesis.mockup.repository.InvestmentRepository;
import com.tesis.mockup.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final InvestmentRepository investmentRepository;
    private final CardTransactionRepository cardTransactionRepository;
    private final CreditCardService creditCardService;
    private final MacroService macroService;

    // Métricas del Dashboard (4 KPIs principales)
    public Map<String, Object> getMetrics(Currency currency) {
        LocalDate today = LocalDate.now();
        BigDecimal mepRate = macroService.getMepRate();

        // 1. Calcular Saldo de Caja (Incomes - Expenses)
        List<Transaction> allTx = transactionRepository.findAll();
        BigDecimal cashBalance = BigDecimal.ZERO;
        for (Transaction tx : allTx) {
            BigDecimal amountInTarget = convertCurrency(tx.getAmount(), tx.getCurrency(), currency, mepRate);
            if (tx.getCategory().getType() == CategoryType.INCOME) {
                cashBalance = cashBalance.add(amountInTarget);
            } else {
                cashBalance = cashBalance.subtract(amountInTarget);
            }
        }

        // 2. Calcular Valor de Portafolio de Inversión
        List<Investment> investments = investmentRepository.findAll();
        BigDecimal investmentValue = BigDecimal.ZERO;
        BigDecimal totalPurchaseValue = BigDecimal.ZERO;
        for (Investment inv : investments) {
            BigDecimal curValue = inv.getQuantity().multiply(inv.getCurrentPrice());
            BigDecimal purValue = inv.getQuantity().multiply(inv.getPurchasePrice());

            investmentValue = investmentValue.add(convertCurrency(curValue, inv.getCurrency(), currency, mepRate));
            totalPurchaseValue = totalPurchaseValue.add(convertCurrency(purValue, inv.getCurrency(), currency, mepRate));
        }

        // 3. Deuda de Tarjeta (Cuotas a vencer en el futuro: vencimiento >= hoy)
        Map<LocalDate, BigDecimal> cardProjections = creditCardService.getProjectedCardDebt(currency, today);
        BigDecimal totalFutureCardDebt = cardProjections.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Patrimonio Neto = Caja + Inversiones - Deuda Tarjeta
        BigDecimal netEquity = cashBalance.add(investmentValue).subtract(totalFutureCardDebt);

        // 4. Flujo de Caja Mensual (Ingresos - Egresos del mes actual)
        LocalDate startOfMonth = today.withDayOfMonth(1);
        LocalDate endOfMonth = today.withDayOfMonth(today.lengthOfMonth());
        List<Transaction> currentMonthTx = transactionRepository.findAllByDateBetween(startOfMonth, endOfMonth);

        BigDecimal monthlyIncome = BigDecimal.ZERO;
        BigDecimal monthlyExpense = BigDecimal.ZERO;
        for (Transaction tx : currentMonthTx) {
            BigDecimal amountInTarget = convertCurrency(tx.getAmount(), tx.getCurrency(), currency, mepRate);
            if (tx.getCategory().getType() == CategoryType.INCOME) {
                monthlyIncome = monthlyIncome.add(amountInTarget);
            } else {
                monthlyExpense = monthlyExpense.add(amountInTarget);
            }
        }
        BigDecimal monthlyCashFlow = monthlyIncome.subtract(monthlyExpense);

        // 5. Próximo vencimiento de tarjeta (Próximo mes en proyección)
        LocalDate nextMonthKey = today.withDayOfMonth(1).plusMonths(1);
        BigDecimal nextCardPayment = cardProjections.getOrDefault(nextMonthKey, BigDecimal.ZERO);
        if (nextCardPayment.compareTo(BigDecimal.ZERO) == 0) {
            // Si el próximo mes no hay cuotas, busca el vencimiento del mes corriente
            nextCardPayment = cardProjections.getOrDefault(today.withDayOfMonth(1), BigDecimal.ZERO);
        }

        // 6. Rendimiento vs Benchmark
        // Rendimiento portafolio = ((Valor Actual - Valor Compra) / Valor Compra) * 100
        BigDecimal realReturnVsBenchmark = BigDecimal.ZERO;
        if (totalPurchaseValue.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal portfolioReturn = investmentValue.subtract(totalPurchaseValue)
                    .divide(totalPurchaseValue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            // Restamos la inflación mensual simulada acumulada (estimamos 3 meses de tenencia promedio = 7.5% inflación acumulada)
            BigDecimal simulatedInflation = BigDecimal.valueOf(7.5);
            realReturnVsBenchmark = portfolioReturn.subtract(simulatedInflation).setScale(2, RoundingMode.HALF_UP);
        } else {
            // Mock default
            realReturnVsBenchmark = BigDecimal.valueOf(3.85); // Rentabilidad real por defecto
        }

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("netEquity", netEquity.setScale(2, RoundingMode.HALF_UP));
        metrics.put("monthlyCashFlow", monthlyCashFlow.setScale(2, RoundingMode.HALF_UP));
        metrics.put("nextCardPayment", nextCardPayment.setScale(2, RoundingMode.HALF_UP));
        metrics.put("realReturnVsBenchmark", realReturnVsBenchmark);

        return metrics;
    }

    // Histórico de Cash Flow (Últimos 6 meses)
    public Map<String, Object> getCashFlowChart(Currency currency) {
        LocalDate today = LocalDate.now();
        BigDecimal mepRate = macroService.getMepRate();

        List<String> categories = new ArrayList<>();
        List<BigDecimal> incomes = new ArrayList<>();
        List<BigDecimal> expenses = new ArrayList<>();

        // Obtener últimos 6 meses cronológicos
        for (int i = 5; i >= 0; i--) {
            LocalDate monthDate = today.minusMonths(i);
            LocalDate start = monthDate.withDayOfMonth(1);
            LocalDate end = monthDate.withDayOfMonth(monthDate.lengthOfMonth());

            String monthName = monthDate.getMonth().getDisplayName(TextStyle.SHORT, new Locale("es", "AR"));
            monthName = monthName.substring(0, 1).toUpperCase() + monthName.substring(1);
            categories.add(monthName + " " + monthDate.getYear());

            List<Transaction> txs = transactionRepository.findAllByDateBetween(start, end);
            BigDecimal incSum = BigDecimal.ZERO;
            BigDecimal expSum = BigDecimal.ZERO;

            for (Transaction tx : txs) {
                BigDecimal amt = convertCurrency(tx.getAmount(), tx.getCurrency(), currency, mepRate);
                if (tx.getCategory().getType() == CategoryType.INCOME) {
                    incSum = incSum.add(amt);
                } else {
                    expSum = expSum.add(amt);
                }
            }

            incomes.add(incSum.setScale(2, RoundingMode.HALF_UP));
            expenses.add(expSum.setScale(2, RoundingMode.HALF_UP));
        }

        Map<String, Object> chartData = new HashMap<>();
        chartData.put("categories", categories);
        chartData.put("incomes", incomes);
        chartData.put("expenses", expenses);
        return chartData;
    }

    // Composición de Inversiones (Gráfico de Dona)
    public Map<String, Object> getInvestmentsChart(Currency currency) {
        BigDecimal mepRate = macroService.getMepRate();
        List<Investment> investments = investmentRepository.findAll();

        Map<InvestmentType, BigDecimal> allocation = new HashMap<>();
        // Inicializar tipos
        for (InvestmentType t : InvestmentType.values()) {
            allocation.put(t, BigDecimal.ZERO);
        }

        for (Investment inv : investments) {
            BigDecimal value = inv.getQuantity().multiply(inv.getCurrentPrice());
            BigDecimal valInTarget = convertCurrency(value, inv.getCurrency(), currency, mepRate);
            allocation.put(inv.getType(), allocation.get(inv.getType()).add(valInTarget));
        }

        List<String> labels = new ArrayList<>();
        List<BigDecimal> series = new ArrayList<>();

        for (Map.Entry<InvestmentType, BigDecimal> entry : allocation.entrySet()) {
            labels.add(entry.getKey().name());
            series.add(entry.getValue().setScale(2, RoundingMode.HALF_UP));
        }

        Map<String, Object> chartData = new HashMap<>();
        chartData.put("labels", labels);
        chartData.put("series", series);
        return chartData;
    }

    // Línea de tiempo de deuda en cuotas
    public Map<String, Object> getCardDebtChart(Currency currency) {
        LocalDate today = LocalDate.now();
        Map<LocalDate, BigDecimal> projections = creditCardService.getProjectedCardDebt(currency, today);

        List<String> categories = new ArrayList<>();
        List<BigDecimal> series = new ArrayList<>();

        for (Map.Entry<LocalDate, BigDecimal> entry : projections.entrySet()) {
            String monthName = entry.getKey().getMonth().getDisplayName(TextStyle.SHORT, new Locale("es", "AR"));
            monthName = monthName.substring(0, 1).toUpperCase() + monthName.substring(1);
            categories.add(monthName + " " + entry.getKey().getYear());
            series.add(entry.getValue());
        }

        Map<String, Object> chartData = new HashMap<>();
        chartData.put("categories", categories);
        chartData.put("series", series);
        return chartData;
    }

    // Evolución Patrimonial vs. IPC vs. Dólar MEP (Gráfico de Líneas)
    public Map<String, Object> getPerformanceChart(Currency currency) {
        LocalDate today = LocalDate.now();
        BigDecimal mepRate = macroService.getMepRate();

        List<String> categories = new ArrayList<>();
        List<BigDecimal> equityEvolution = new ArrayList<>();
        List<BigDecimal> ipcEvolution = new ArrayList<>();
        List<BigDecimal> mepEvolution = new ArrayList<>();

        // Simularemos el histórico de los últimos 6 meses para mostrar las líneas
        // Patrimonio inicial de base, indexado mes a mes
        BigDecimal baseEquity = currency == Currency.ARS ? BigDecimal.valueOf(10000000) : BigDecimal.valueOf(10000000).divide(mepRate, 2, RoundingMode.HALF_UP);
        BigDecimal ipcCum = BigDecimal.valueOf(100); // 100% de base indexada
        BigDecimal mepCum = BigDecimal.valueOf(100);

        BigDecimal monthlyIpcRate = macroService.getIpcRate(); // 2.5%
        BigDecimal monthlyIpcMultiplier = BigDecimal.ONE.add(monthlyIpcRate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));

        // Asumimos devaluación del MEP del 2.0% mensual para contrastar
        BigDecimal monthlyMepMultiplier = BigDecimal.valueOf(1.02);

        for (int i = 5; i >= 0; i--) {
            LocalDate monthDate = today.minusMonths(i);
            String monthName = monthDate.getMonth().getDisplayName(TextStyle.SHORT, new Locale("es", "AR"));
            monthName = monthName.substring(0, 1).toUpperCase() + monthName.substring(1);
            categories.add(monthName + " " + monthDate.getYear());

            // Simulamos crecimiento real del portafolio (ej. 3.2% mensual)
            BigDecimal growthFactor = BigDecimal.valueOf(1.032).pow(5 - i);
            BigDecimal currentEquity = baseEquity.multiply(growthFactor).setScale(2, RoundingMode.HALF_UP);
            equityEvolution.add(currentEquity);

            // IPC acumulativo
            BigDecimal currentIpc = ipcCum.multiply(BigDecimal.valueOf(1.025).pow(5 - i)).setScale(2, RoundingMode.HALF_UP);
            ipcEvolution.add(currentIpc);

            // MEP acumulativo
            BigDecimal currentMep = mepCum.multiply(BigDecimal.valueOf(1.02).pow(5 - i)).setScale(2, RoundingMode.HALF_UP);
            mepEvolution.add(currentMep);
        }

        Map<String, Object> chartData = new HashMap<>();
        chartData.put("categories", categories);
        chartData.put("equity", equityEvolution);
        chartData.put("ipc", ipcEvolution);
        chartData.put("mep", mepEvolution);
        return chartData;
    }

    private BigDecimal convertCurrency(BigDecimal amount, Currency source, Currency target, BigDecimal mepRate) {
        if (source == target) {
            return amount;
        }
        if (source == Currency.USD && target == Currency.ARS) {
            return amount.multiply(mepRate).setScale(2, RoundingMode.HALF_UP);
        } else {
            return amount.divide(mepRate, 2, RoundingMode.HALF_UP);
        }
    }
}
