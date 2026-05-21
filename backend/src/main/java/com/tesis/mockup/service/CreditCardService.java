package com.tesis.mockup.service;

import com.tesis.mockup.model.CardTransaction;
import com.tesis.mockup.model.Currency;
import com.tesis.mockup.repository.CardTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class CreditCardService {

    private final CardTransactionRepository cardTransactionRepository;
    private final MacroService macroService;

    /**
     * Calcula la fecha de vencimiento de una cuota específica para un gasto de tarjeta.
     * 1-indexed installmentNumber
     */
    public LocalDate getInstallmentDueDate(CardTransaction tx, int installmentNumber) {
        int closingDay = tx.getCreditCard().getClosingDay();
        int dueDay = tx.getCreditCard().getDueDay();
        LocalDate purchaseDate = tx.getDate();

        // Determinar la fecha de cierre de este ciclo
        LocalDate cycleClosingDate;
        if (purchaseDate.getDayOfMonth() <= closingDay) {
            cycleClosingDate = LocalDate.of(purchaseDate.getYear(), purchaseDate.getMonthValue(), closingDay);
        } else {
            // Cierra el mes siguiente
            LocalDate nextMonth = purchaseDate.plusMonths(1);
            // Ajustar por si el mes siguiente tiene menos días, aunque los días de cierre suelen ser <= 28
            int actualClosingDay = Math.min(closingDay, nextMonth.lengthOfMonth());
            cycleClosingDate = LocalDate.of(nextMonth.getYear(), nextMonth.getMonthValue(), actualClosingDay);
        }

        // El vencimiento de este ciclo es el mes siguiente al cierre, en el día de vencimiento especificado
        LocalDate firstInstallmentDueDate = cycleClosingDate.plusMonths(1);
        int actualDueDay = Math.min(dueDay, firstInstallmentDueDate.lengthOfMonth());
        firstInstallmentDueDate = LocalDate.of(firstInstallmentDueDate.getYear(), firstInstallmentDueDate.getMonthValue(), actualDueDay);

        // Cada cuota subsiguiente se incrementa en 1 mes
        return firstInstallmentDueDate.plusMonths(installmentNumber - 1);
    }

    /**
     * Proyecta los pagos mensuales de tarjetas de crédito para los próximos 12 meses a partir de hoy.
     * Retorna un mapa ordenado cronológicamente por la fecha de vencimiento (primer día de cada mes para agrupar).
     */
    public Map<LocalDate, BigDecimal> getProjectedCardDebt(Currency targetCurrency, LocalDate referenceDate) {
        List<CardTransaction> transactions = cardTransactionRepository.findAll();
        BigDecimal mepRate = macroService.getMepRate();

        // Usamos un TreeMap para que las claves (fechas de vencimiento) estén ordenadas
        Map<LocalDate, BigDecimal> projections = new TreeMap<>();

        // Inicializamos los próximos 12 meses con 0.00
        LocalDate startMonth = referenceDate.withDayOfMonth(1);
        for (int i = 0; i < 12; i++) {
            projections.put(startMonth.plusMonths(i), BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }

        for (CardTransaction tx : transactions) {
            int installments = tx.getInstallments();
            BigDecimal totalAmount = tx.getTotalAmount();
            // Monto por cuota
            BigDecimal installmentAmount = totalAmount.divide(BigDecimal.valueOf(installments), 2, RoundingMode.HALF_UP);

            for (int i = 1; i <= installments; i++) {
                LocalDate dueDate = getInstallmentDueDate(tx, i);
                LocalDate dueMonthKey = dueDate.withDayOfMonth(1); // Agrupamos por mes (primer día del mes)

                if (projections.containsKey(dueMonthKey)) {
                    // Convertir el monto de la cuota si es necesario
                    BigDecimal convertedAmount = convertCurrency(installmentAmount, tx.getCurrency(), targetCurrency, mepRate);
                    BigDecimal currentSum = projections.get(dueMonthKey);
                    projections.put(dueMonthKey, currentSum.add(convertedAmount));
                }
            }
        }

        return projections;
    }

    private BigDecimal convertCurrency(BigDecimal amount, Currency source, Currency target, BigDecimal mepRate) {
        if (source == target) {
            return amount;
        }
        if (source == Currency.USD && target == Currency.ARS) {
            return amount.multiply(mepRate).setScale(2, RoundingMode.HALF_UP);
        } else {
            // ARS a USD
            return amount.divide(mepRate, 2, RoundingMode.HALF_UP);
        }
    }
}
