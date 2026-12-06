package io.github.sfesantos.holidays.data;

import static io.github.sfesantos.holidays.data.Observed.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import io.github.sfesantos.holidays.HolidayCalendar;
import io.github.sfesantos.holidays.data.CrossCheck.Difference;
import io.github.sfesantos.holidays.data.CrossCheck.Side;
import io.github.sfesantos.holidays.format.HolidayFormat;

class CrossCheckTest {

    private static final String WRONG_EASTER_OFFSET = """
            { "layers": [ { "id": "ES", "holidays": [
                { "name": "Viernes Santo", "rule": { "easter": -3 } } ] } ] }
            """;

    private static final String WRONG_FROM_YEAR = """
            { "layers": [ { "id": "ES", "holidays": [
                { "name": "Día de la Constitución", "rule": { "fixed": "12-06" }, "from": 2030 } ] } ] }
            """;

    private static final String MOVED = """
            { "layers": [ { "id": "XX", "observance": "SATURDAY_TO_FRIDAY_SUNDAY_TO_MONDAY", "holidays": [
                { "name": "Independence Day", "rule": { "fixed": "07-04" } } ] } ] }
            """;

    @Test
    void aWrongEasterOffsetNamesTheLayerTheDateAndTheSide() {
        var differences = CrossCheck.compare("ES", calendar(WRONG_EASTER_OFFSET), ReferenceDates.load("ES"));

        assertTrue(differences.contains(new Difference("ES", d(2030, 4, 18), Side.PACK, "Viernes Santo")));
        assertTrue(differences.contains(new Difference("ES", d(2030, 4, 19), Side.REFERENCE, "Good Friday")));
        assertEquals("ES 2030-04-18 only in the pack (Viernes Santo)",
                new Difference("ES", d(2030, 4, 18), Side.PACK, "Viernes Santo").toString());
    }

    @Test
    void aWrongFromYearLeavesTheEarlierYearsOnlyInTheReference() {
        var differences = CrossCheck.compare("ES", calendar(WRONG_FROM_YEAR), ReferenceDates.load("ES"));

        assertTrue(differences.contains(new Difference("ES", d(2029, 12, 6), Side.REFERENCE, "Constitution Day")));
        assertTrue(differences.stream()
                .noneMatch(difference -> difference.date().equals(d(2030, 12, 6))));
    }

    @Test
    void theWeekendDateOfAMovedHolidayIsNotADifference() {
        var names = new TreeMap<>(Map.of(
                d(2026, 7, 3), "Independence Day (observed)",
                d(2026, 7, 4), "Independence Day"));
        var reference = new ReferenceDates("XX", Set.of(2026), names);

        assertEquals(List.of(), CrossCheck.compare("XX", calendar(MOVED), reference));
    }

    @Test
    void aHolidayObservedJustBeforeTheFirstYearIsNotADifference() {
        var names = new TreeMap<>(Map.of(d(2000, 1, 1), "New Year's Day"));
        var reference = new ReferenceDates("XX", Set.of(2000), names);

        assertEquals(List.of(), CrossCheck.compare("XX", calendar(MOVED.replace("07-04", "01-01")), reference));
    }

    @Test
    void yearsTheReferenceDoesNotCoverAreNotCompared() {
        var differences = CrossCheck.compare("ES", calendar(WRONG_EASTER_OFFSET), ReferenceDates.load("ES"));

        assertTrue(differences.stream()
                .noneMatch(difference -> difference.date().getYear() < 2008));
    }

    @Test
    void aKnownDisagreementMatchesByDayByNameOrAnyDay() throws IOException {
        var known = KnownDisagreements.parse(new StringReader("""
                # layer | side | years | day | reason
                GB | reference | 2002 | 06-03 | one-off holiday
                BE | reference | 2000..2040 | Easter Sunday | Sundays are not listed
                HU | reference | 2001..2026 | * | swapped working days
                """));
        var jubilee = new Difference("GB", d(2002, 6, 3), Side.REFERENCE, "Golden Jubilee of Elizabeth II");
        var easter = new Difference("BE", d(2024, 3, 31), Side.REFERENCE, "Easter Sunday");
        var swapped = new Difference("HU", d(2015, 1, 2), Side.REFERENCE, "Day off");
        var wrongSide = new Difference("GB", d(2002, 6, 3), Side.PACK, "Spring bank holiday");
        var wrongYear = new Difference("GB", d(2003, 6, 3), Side.REFERENCE, "Other");

        assertEquals(List.of(wrongSide, wrongYear),
                known.unexplained(List.of(jubilee, easter, swapped, wrongSide, wrongYear)));
    }

    @Test
    void aKnownDisagreementThatExplainsNothingIsReported() throws IOException {
        var known = KnownDisagreements.parse(new StringReader("""
                GB | reference | 2002 | 06-03 | one-off holiday
                GB | pack | 2020 | 05-04 | moved for VE Day
                """));
        var jubilee = new Difference("GB", d(2002, 6, 3), Side.REFERENCE, "Golden Jubilee of Elizabeth II");
        var unused = known.unused("GB", List.of(jubilee));

        assertEquals(1, unused.size());
        assertEquals("GB | pack | 2020 | 05-04 | moved for VE Day", unused.get(0).toString());
        assertEquals(List.of(), known.unused("FR", List.of(jubilee)));
    }

    @Test
    void aKnownDisagreementNeedsAReason() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> KnownDisagreements.parse(new StringReader("GB | reference | 2002 | 06-03\n")));

        assertTrue(error.getMessage().contains("line 1"));
    }

    private static HolidayCalendar calendar(String json) {
        return HolidayCalendar.builder()
                .layers(HolidayFormat.json().parse(json))
                .build();
    }
}
