package com.stackwaze.exercice2.dbnomics;

import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

class DbnomicsClientUriTest {

    @Test
    void uri_encodesJsonDimensions() {
        DbnomicsClient client = new DbnomicsClient("https://api.db.nomics.world/v22", "Eurostat", "une_rt_a",
                "{\"unit\":[\"PC_ACT\"],\"age\":[\"Y15-74\"]}", 1000);

        URI uri = client.uri();

        assertThat(uri.getPath()).isEqualTo("/v22/series/Eurostat/une_rt_a");
        assertThat(uri.getRawQuery()).contains("dimensions=%7B%22unit%22");
        assertThat(uri.getQuery()).contains("dimensions={\"unit\":[\"PC_ACT\"],\"age\":[\"Y15-74\"]}");
    }
}
