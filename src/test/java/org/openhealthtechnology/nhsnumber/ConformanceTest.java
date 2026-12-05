// SPDX-FileCopyrightText: 2026 Open Health Technology Foundation contributors
// SPDX-License-Identifier: MIT

package org.openhealthtechnology.nhsnumber;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

final class ConformanceTest {
    private static final Map<String, Consumer<JsonNode>> CHECKS = Map.of(
        "calculate_checksum", c -> assertChecksum(c, NhsNumber.calculateChecksum(c.required("identifier").stringValue())),
        "calculate_checksum_mod10", c -> assertChecksum(c, NhsNumber.calculateChecksumMod10(c.required("identifier").stringValue())),
        "standardise", c -> assertEquals(c.required("output").stringValue(), NhsNumber.standardiseFormat(c.required("input").stringValue()).orElse("")),
        "standardise_from_int", c -> assertEquals(c.required("output").stringValue(), NhsNumber.standardiseFormat(c.required("input").longValue()).orElse("")),
        "is_valid", c -> assertValid(c, null),
        "is_valid_for_region", c -> assertValid(c, Region.valueOf(c.required("region").stringValue())),
        "region_of", c -> assertEquals(region(c.required("region")), NhsNumber.regionOf(c.required("number").stringValue()).orElse(null)),
        "range_boundaries", c -> {
            NumberRange range = NumberRange.valueOf(c.required("range").stringValue());
            assertEquals(c.required("start").longValue(), range.start(), "start");
            assertEquals(c.required("end").longValue(), range.end(), "end");
        });

    @TestFactory
    Stream<DynamicTest> sharedVectors() throws IOException {
        JsonNode vectors = readVectors();
        return CHECKS.keySet().stream().sorted().flatMap(section -> {
            JsonNode cases = vectors.required(section);
            assertTrue(cases.isArray() && !cases.isEmpty(), section);
            return IntStream.range(0, cases.size()).mapToObj(index -> DynamicTest.dynamicTest(
                section + " #" + (index + 1), () -> CHECKS.get(section).accept(cases.required(index))));
        });
    }

    @Test
    void harnessCoversAllSectionsAndPublicRanges() throws IOException {
        JsonNode vectors = readVectors();
        var actual = vectors.propertyNames().stream().filter(name -> !name.startsWith("_"))
            .collect(Collectors.toSet());
        assertEquals(CHECKS.keySet(), actual);

        var ranges = new HashSet<NumberRange>();
        vectors.required("range_boundaries").forEach(c ->
            assertTrue(ranges.add(NumberRange.valueOf(c.required("range").stringValue()))));
        assertEquals(new HashSet<>(Arrays.asList(NumberRange.values())), ranges);
    }

    private static JsonNode readVectors() throws IOException {
        try (var stream = Objects.requireNonNull(
                ConformanceTest.class.getResourceAsStream("/conformance/nhs_number_cases.json"))) {
            return JsonMapper.shared().readTree(stream);
        }
    }

    private static void assertChecksum(JsonNode vector, OptionalInt actual) {
        JsonNode expected = vector.required("checksum");
        assertEquals(expected.isNull() ? OptionalInt.empty() : OptionalInt.of(expected.intValue()), actual);
    }

    private static void assertValid(JsonNode vector, Region region) {
        JsonNode input = vector.required("input");
        assertTrue(input.isIntegralNumber() || input.isString(), "unexpected vector input type");
        boolean actual;
        if (region == null && !vector.has("check_mod10")) {
            actual = input.isString() ? NhsNumber.isValid(input.stringValue()) : NhsNumber.isValid(input.longValue());
        } else {
            boolean checkMod10 = !vector.has("check_mod10") || vector.required("check_mod10").booleanValue();
            ValidationOptions options = new ValidationOptions(region, checkMod10);
            actual = input.isString() ? NhsNumber.isValid(input.stringValue(), options)
                : NhsNumber.isValid(input.longValue(), options);
        }
        assertEquals(vector.required("valid").booleanValue(), actual);
    }

    private static Region region(JsonNode node) {
        return node.isNull() ? null : Region.valueOf(node.stringValue());
    }
}
