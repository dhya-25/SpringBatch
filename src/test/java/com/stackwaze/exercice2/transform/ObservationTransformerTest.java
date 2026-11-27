package com.stackwaze.exercice2.transform;

import com.stackwaze.exercice2.dbnomics.RawObservation;
import com.stackwaze.exercice2.model.UnemploymentRate;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ObservationTransformerTest {

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final ObservationTransformer transformer = new ObservationTransformer();

    private RawObservation obs(String geo, Map<String, String> geoLabels, String json) {
        JsonNode value = mapper.readTree(json);
        return new RawObservation(geo, "F", "2020", value, geoLabels, Map.of("F", "Females"));
    }

    @Test
    void transform_mapsLabelsAndRate() {
        UnemploymentRate r = transformer.transform(obs("FR", Map.of("FR", "France"), "8.04"), "CHUNK");

        assertThat(r.getCountryCode()).isEqualTo("FR");
        assertThat(r.getCountryName()).isEqualTo("France");
        assertThat(r.getSex()).isEqualTo("Females");
        assertThat(r.getYear()).isEqualTo(2020);
        assertThat(r.getRate()).isEqualByComparingTo(new BigDecimal("8.04"));
        assertThat(r.getRate().scale()).isEqualTo(2);
        assertThat(r.getMode()).isEqualTo("CHUNK");
        assertThat(r.getImportedAt()).isNotNull();
    }

    @Test
    void transform_skipsNA() {
        assertThat(transformer.transform(obs("FR", Map.of(), "\"NA\""), "CHUNK")).isNull();
        assertThat(transformer.transform(obs("FR", Map.of(), "null"), "CHUNK")).isNull();
    }

    @Test
    void transform_labelFallsBackToCode() {
        UnemploymentRate r = transformer.transform(obs("XX", Map.of(), "5"), "SEQUENTIAL");

        assertThat(r.getCountryName()).isEqualTo("XX");
        assertThat(r.getRate()).isEqualByComparingTo("5.00");
    }
}
