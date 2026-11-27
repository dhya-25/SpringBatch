package com.stackwaze.exercice2.transform;

import com.stackwaze.exercice2.dbnomics.RawObservation;
import com.stackwaze.exercice2.model.UnemploymentRate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;


@Component
public class ObservationTransformer {

    public UnemploymentRate transform(RawObservation o, String mode) {
        BigDecimal rate = toRate(o.value());
        if (rate == null) {
            return null;
        }
        return UnemploymentRate.builder()
                .countryCode(o.geo())
                .countryName(o.geoLabels().getOrDefault(o.geo(), o.geo()))
                .sex(o.sexLabels().getOrDefault(o.sex(), o.sex()))
                .year(Integer.parseInt(o.period().substring(0, 4)))
                .rate(rate)
                .mode(mode)
                .importedAt(LocalDateTime.now())
                .build();
    }

    private BigDecimal toRate(JsonNode value) {
        if (value == null || !value.isNumber()) {
            return null;
        }
        return new BigDecimal(value.asString()).setScale(2, RoundingMode.HALF_UP);
    }
}
