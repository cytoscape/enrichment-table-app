package org.nrnb.gsoc.enrichment.utils;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.junit.Test;
import org.nrnb.gsoc.enrichment.model.EnrichmentTerm;

public class ModelUtilsTest {

    /** Parses a response with one term, and returns that term. */
    private static EnrichmentTerm getTerm(List<String> nodeNames, String intersections, String ensgs, String mapping)
            throws Exception {
        String json = "{\"result\":[{\"name\":\"term\",\"intersections\":" + intersections + "}],"
                + "\"meta\":{\"genes_metadata\":{\"query\":{\"query_1\":{\"ensgs\":" + ensgs
                + ",\"mapping\":" + mapping + "}}}}}";
        Map<String, Long> suids = new HashMap<>();
        for (int i = 0; i < nodeNames.size(); i++)
            suids.put(nodeNames.get(i), (long) i);

        return ModelUtils.getEnrichmentfromJSON((JSONObject) new JSONParser().parse(json), null, nodeNames, suids).get(0);
    }

    @Test
    public void testAllGenesRecognized() throws Exception {
        EnrichmentTerm term = getTerm(Arrays.asList("TP53", "BRCA1", "ATM"), "[[\"IDA\"],[],[\"IEA\"]]",
                "[\"E1\",\"E2\",\"E3\"]", "{\"TP53\":[\"E1\"],\"BRCA1\":[\"E2\"],\"ATM\":[\"E3\"]}");

        assertEquals(Arrays.asList("TP53", "ATM"), term.getGenes());
        assertEquals(Arrays.asList(0L, 2L), term.getNodesSUID());
    }

    @Test
    public void testUnrecognizedNameDoesNotShiftGenes() throws Exception {
        EnrichmentTerm term = getTerm(Arrays.asList("TP53", "unknown", "BRCA1", "ATM"), "[[\"IDA\"],[],[\"IEA\"]]",
                "[\"E1\",\"E2\",\"E3\"]", "{\"TP53\":[\"E1\"],\"BRCA1\":[\"E2\"],\"ATM\":[\"E3\"]}");

        assertEquals(Arrays.asList("TP53", "ATM"), term.getGenes());
        assertEquals(Arrays.asList(0L, 3L), term.getNodesSUID());
    }

    @Test
    public void testLowerCaseAndSpaces() throws Exception {
        EnrichmentTerm term = getTerm(Arrays.asList("Trp53", "Brca1 Brca2"), "[[\"IDA\"],[\"IDA\"],[\"IDA\"]]",
                "[\"E1\",\"E2\",\"E3\"]", "{\"TRP53\":[\"E1\"],\"BRCA1\":[\"E2\"],\"BRCA2\":[\"E3\"]}");

        assertEquals(Arrays.asList("Trp53", "Brca1 Brca2"), term.getGenes());
        assertEquals(Arrays.asList(0L, 1L), term.getNodesSUID());
    }

    @Test
    public void testNameWithTwoGenes() throws Exception {
        EnrichmentTerm term = getTerm(Arrays.asList("A", "B"), "[[\"IDA\"],[\"IDA\"],[\"IDA\"]]",
                "[\"E1\",\"E2\",\"E3\"]", "{\"A\":[\"E1\",\"E2\"],\"B\":[\"E3\"]}");

        assertEquals(Arrays.asList("A", "B"), term.getGenes());
        assertEquals(Arrays.asList(0L, 1L), term.getNodesSUID());
    }

    @Test
    public void testNoMetadata() throws Exception {
        EnrichmentTerm term = getTerm(Arrays.asList("TP53"), "[[\"IDA\"]]", "null", "null");

        assertEquals(Collections.emptyList(), term.getGenes());
    }
}
