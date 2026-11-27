package com.stackwaze.exercice2.dbnomics;

import tools.jackson.databind.JsonNode;

import java.util.Map;

/**
 * Une observation brute telle que renvoyée par DBnomics (une valeur d'une série pour une période).
 * Les maps de libellés sont partagées entre toutes les observations d'un même appel.
 */
public record RawObservation(
        String geo,
        String sex,
        String period,
        JsonNode value,
        Map<String, String> geoLabels,
        Map<String, String> sexLabels) {
}
