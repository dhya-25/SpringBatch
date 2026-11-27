package com.stackwaze.exercice2.model;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Ligne transformée, prête à être insérée dans la table unemployment_rate. */
@Value
@Builder
public class UnemploymentRate {
    String countryCode;
    String countryName;
    String sex;
    int year;
    BigDecimal rate;
    String mode;
    LocalDateTime importedAt;
}
