package nl.esciencecenter.restape;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

import org.junit.jupiter.api.Test;

import nl.esciencecenter.controller.dto.TaxonomyElem;

class IoFormatCatalogTest {

    private static final String EDAM = "http://edamontology.org/";
    private static final UnaryOperator<String> LABELS = uri -> switch (uri) {
        case EDAM + "format_3244" -> "mzML";
        case EDAM + "format_3655" -> "pepXML";
        case EDAM + "format_1929" -> "FASTA";
        default -> uri;
    };

    private InputStream json(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    private static final String TOOLS = """
            {"functions": [
              {"label": "Comet",
               "inputs":  [{"data_0006": [], "format_1915": ["%1$sformat_3244"]},
                           {"data_0006": [], "format_1915": ["%1$sformat_1929"]}],
               "outputs": [{"data_0006": [], "format_1915": ["%1$sformat_3655"]}]},
              {"label": "PeptideProphet",
               "inputs":  [{"format_1915": ["%1$sformat_3655"]},
                           {"format_1915": ["%1$sformat_3244"]}],
               "outputs": [{"format_1915": ["%1$sformat_3655"]}]}
            ]}
            """.formatted(EDAM);

    private static List<String> labels(List<TaxonomyElem> terms) {
        return terms.stream().map(t -> t.label).toList();
    }

    @Test
    void testInputsAreConsumedFormatsDeduplicatedAndSortedByLabel() throws Exception {
        Map<String, List<TaxonomyElem>> result = IoFormatCatalog.fromToolAnnotations(json(TOOLS), LABELS);
        assertEquals(List.of("FASTA", "mzML", "pepXML"), labels(result.get("inputs")));
    }

    @Test
    void testOutputsAreProducedFormatsOnly() throws Exception {
        Map<String, List<TaxonomyElem>> result = IoFormatCatalog.fromToolAnnotations(json(TOOLS), LABELS);
        assertEquals(1, result.get("outputs").size());
        assertEquals(EDAM + "format_3655", result.get("outputs").get(0).id);
    }

    @Test
    void testMissingFunctionsFail() {
        assertThrows(IllegalArgumentException.class,
                () -> IoFormatCatalog.fromToolAnnotations(json("{\"tools\": []}"), LABELS));
    }
}
