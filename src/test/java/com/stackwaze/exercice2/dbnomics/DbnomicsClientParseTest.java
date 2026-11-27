package com.stackwaze.exercice2.dbnomics;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DbnomicsClientParseTest {

    private static final String JSON = """
            {
              "dataset": {
                "dimensions_values_labels": {
                  "geo": {"AT": "Austria"},
                  "sex": {"F": "Females"}
                }
              },
              "series": {
                "docs": [
                  {
                    "dimensions": {"geo": "AT", "sex": "F"},
                    "period": ["2009", "2010"],
                    "value": [5.3, "NA"]
                  }
                ]
              }
            }
            """;

    @Test
    void parse_flattensSeries() {
        List<RawObservation> result = DbnomicsClient.parse(JsonMapper.builder().build().readTree(JSON));

        assertThat(result).hasSize(2);
        RawObservation first = result.get(0);
        assertThat(first.geo()).isEqualTo("AT");
        assertThat(first.sex()).isEqualTo("F");
        assertThat(first.period()).isEqualTo("2009");
        assertThat(first.value().asDouble()).isEqualTo(5.3);
        assertThat(first.geoLabels()).containsEntry("AT", "Austria");
        assertThat(result.get(1).value().asString()).isEqualTo("NA");
    }
}
