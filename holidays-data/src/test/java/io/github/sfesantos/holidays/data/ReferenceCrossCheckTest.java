package io.github.sfesantos.holidays.data;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Every country pack against python-holidays, for each year the reference
 * covers between 2000 and 2040. The per-year tests against official sources
 * stay the authority; this one catches what three years cannot show. A
 * difference is either fixed in the pack or recorded with its reason in
 * {@code reference/known-disagreements.txt}.
 */
class ReferenceCrossCheckTest {

    private static final KnownDisagreements KNOWN = KnownDisagreements.load();

    static Stream<String> countries() {
        return new BundledDataProvider().layerIds()
                .stream()
                .filter(id -> !id.contains("-"))
                .sorted();
    }

    @ParameterizedTest
    @MethodSource("countries")
    void agreesWithTheReference(String country) {
        var differences = CrossCheck.compare(country, Observed.calendar(country), ReferenceDates.load(country));
        var unexplained = KNOWN.unexplained(differences);
        var unused = KNOWN.unused(country, differences);

        assertTrue(unexplained.isEmpty(), () -> unexplained.size() + " differences with the reference:\n"
                + lines(unexplained));
        assertTrue(unused.isEmpty(), () -> "known disagreements that no longer apply:\n" + lines(unused));
    }

    private static String lines(List<?> items) {
        return items.stream()
                .map(String::valueOf)
                .collect(Collectors.joining("\n"));
    }
}
