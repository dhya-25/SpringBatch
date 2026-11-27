package com.stackwaze.exercice2.dbnomics;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Récupère les séries d'un dataset DBnomics et les "aplatit" en observations unitaires.
 */
@Slf4j
@Component
public class DbnomicsClient {

    private final RestClient restClient = RestClient.create();
    private final URI uri;

    public DbnomicsClient(@Value("${dbnomics.base-url}") String baseUrl,
                          @Value("${dbnomics.provider}") String provider,
                          @Value("${dbnomics.dataset}") String dataset,
                          @Value("${dbnomics.dimensions}") String dimensions,
                          @Value("${dbnomics.limit}") int limit) {
        this.uri = UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment("series", provider, dataset)
                .queryParam("observations", 1)
                .queryParam("limit", limit)
                .queryParam("dimensions", dimensions)
                .build()   // build() puis encode() : les accolades du JSON ne sont pas prises
                .encode()  // pour des variables de template et sont bien encodées (%7B ...)
                .toUri();
    }

    URI uri() {
        return uri;
    }

    public List<RawObservation> fetchObservations() {
        log.info("Appel DBnomics : {}", uri);
        JsonNode root = restClient.get().uri(uri).retrieve().body(JsonNode.class);
        List<RawObservation> observations = parse(root);
        log.info("{} observations récupérées", observations.size());
        return observations;
    }

    static List<RawObservation> parse(JsonNode root) {
        JsonNode labels = root.path("dataset").path("dimensions_values_labels");
        Map<String, String> geoLabels = toMap(labels.path("geo"));
        Map<String, String> sexLabels = toMap(labels.path("sex"));

        List<RawObservation> result = new ArrayList<>();
        for (JsonNode series : root.path("series").path("docs")) {
            String geo = series.path("dimensions").path("geo").asString();
            String sex = series.path("dimensions").path("sex").asString();
            JsonNode periods = series.path("period");
            JsonNode values = series.path("value");
            for (int i = 0; i < periods.size(); i++) {
                result.add(new RawObservation(geo, sex, periods.get(i).asString(), values.get(i),
                        geoLabels, sexLabels));
            }
        }
        return result;
    }

    private static Map<String, String> toMap(JsonNode node) {
        Map<String, String> map = new HashMap<>();
        node.properties().forEach(e -> map.put(e.getKey(), e.getValue().asString()));
        return map;
    }
}
