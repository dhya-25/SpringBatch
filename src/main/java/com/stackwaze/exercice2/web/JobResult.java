package com.stackwaze.exercice2.web;

import java.util.List;

/**
 * Résumé d'une exécution de job.
 *
 * @param transactions nombre de transactions métier committées (1 par ligne en séquentiel, 1 par chunk en mode chunk)
 */
public record JobResult(
        String job,
        String status,
        long readCount,
        long writeCount,
        long filterCount,
        long transactions,
        long durationMs,
        List<String> errors) {
}
