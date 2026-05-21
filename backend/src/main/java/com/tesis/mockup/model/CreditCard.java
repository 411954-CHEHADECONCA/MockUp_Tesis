package com.tesis.mockup.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "credit_cards")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "closing_day", nullable = false)
    private Integer closingDay; // Día de cierre (ej: 20)

    @Column(name = "due_day", nullable = false)
    private Integer dueDay; // Día de vencimiento (ej: 3)

    @Column(name = "credit_limit", precision = 19, scale = 2)
    private BigDecimal creditLimit;
}
