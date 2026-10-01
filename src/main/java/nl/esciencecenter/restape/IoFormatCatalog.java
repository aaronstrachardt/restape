package nl.esciencecenter.restape;

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.UnaryOperator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import nl.esciencecenter.controller.dto.TaxonomyElem;

/**
 * Derives the formats a workflow input/output can be switched to from an APE tool
 * annotation file (tools.json): a workflow input only makes sense in a format some
 * tool consumes, a workflow output only in a format some tool produces.
 */
public final class IoFormatCatalog {

    private IoFormatCatalog() {
    }

    /** @return {@code {"inputs": [...], "outputs": [...]}}, each sorted by label */
    public static Map<String, List<TaxonomyElem>> fromToolAnnotations(InputStream toolsJson,
            UnaryOperator<String> labelResolver) throws IOException {
        JsonNode functions = new ObjectMapper().readTree(toolsJson).path("functions");
        if (!functions.isArray()) {
            throw new IllegalArgumentException("Tool annotation file has no 'functions' array");
        }
        Set<String> consumed = new TreeSet<>();
        Set<String> produced = new TreeSet<>();
        for (JsonNode tool : functions) {
            tool.path("inputs").forEach(port -> port.path("format_1915").forEach(f -> consumed.add(f.asText())));
            tool.path("outputs").forEach(port -> port.path("format_1915").forEach(f -> produced.add(f.asText())));
        }
        return Map.of("inputs", toTerms(consumed, labelResolver), "outputs", toTerms(produced, labelResolver));
    }

    private static List<TaxonomyElem> toTerms(Set<String> uris, UnaryOperator<String> labelResolver) {
        return uris.stream()
                .map(uri -> new TaxonomyElem(uri, labelResolver.apply(uri), null, null))
                .sorted(Comparator.comparing((TaxonomyElem t) -> t.label, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
