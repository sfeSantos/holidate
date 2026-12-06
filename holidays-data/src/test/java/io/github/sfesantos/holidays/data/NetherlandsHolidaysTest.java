package io.github.sfesantos.holidays.data;

import static io.github.sfesantos.holidays.data.Observed.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.sfesantos.holidays.HolidayType;

/**
 * The Netherlands as the Rijksoverheid lists its official holidays for 2026
 * and 2027 ("Wanneer zijn de officiële feestdagen in Nederland?"), backed by
 * Article 3 of the Algemene termijnenwet; 2025 is derived from the same
 * rules. Koningsdag is 27 April, or Saturday 26 April when the 27th is a
 * Sunday, as in 2025; until 2013 it was Koninginnedag on 30 April, or
 * Saturday 29 April: the {@code SUNDAY_TO_SATURDAY} observance.
 * Goede Vrijdag is only equated with a holiday by Article
 * 3(2) and is a normal working day for most people, so it is an
 * {@code OBSERVANCE}. Bevrijdingsdag is named in Article 3(1) and is kept
 * {@code PUBLIC}, although whether it is a day off depends on the contract.
 */
class NetherlandsHolidaysTest {

    @Test
    void rijksoverheid2025() {
        assertEquals(List.of(
                d(2025, 1, 1), d(2025, 4, 18), d(2025, 4, 20), d(2025, 4, 21), d(2025, 4, 26), d(2025, 5, 5),
                d(2025, 5, 29), d(2025, 6, 8), d(2025, 6, 9), d(2025, 12, 25), d(2025, 12, 26)),
                Observed.datesIn("NL", 2025));
    }

    @Test
    void rijksoverheid2026() {
        assertEquals(List.of(
                d(2026, 1, 1), d(2026, 4, 3), d(2026, 4, 5), d(2026, 4, 6), d(2026, 4, 27), d(2026, 5, 5),
                d(2026, 5, 14), d(2026, 5, 24), d(2026, 5, 25), d(2026, 12, 25), d(2026, 12, 26)),
                Observed.datesIn("NL", 2026));
    }

    @Test
    void rijksoverheid2027() {
        assertEquals(List.of(
                d(2027, 1, 1), d(2027, 3, 26), d(2027, 3, 28), d(2027, 3, 29), d(2027, 4, 27), d(2027, 5, 5),
                d(2027, 5, 6), d(2027, 5, 16), d(2027, 5, 17), d(2027, 12, 25), d(2027, 12, 26)),
                Observed.datesIn("NL", 2027));
    }

    @Test
    void goodFridayStaysABusinessDay() {
        var netherlands = Observed.calendar("NL");

        assertEquals(HolidayType.OBSERVANCE, netherlands.holidayOn(d(2026, 4, 3)).orElseThrow().type());
        assertTrue(netherlands.isBusinessDay(d(2026, 4, 3)));
        assertFalse(netherlands.isBusinessDay(d(2026, 5, 5)));
    }

    @Test
    void koningsdagIsSaturday26AprilIn2025AndMonday27AprilIn2026() {
        var netherlands = Observed.calendar("NL");

        assertEquals(DayOfWeek.SATURDAY, d(2025, 4, 26).getDayOfWeek());
        assertTrue(netherlands.isHoliday(d(2025, 4, 26)));
        assertEquals("Koningsdag", netherlands.holidayOn(d(2025, 4, 26)).orElseThrow().name());
        assertFalse(netherlands.isHoliday(d(2025, 4, 27)));
        assertEquals(DayOfWeek.MONDAY, d(2026, 4, 27).getDayOfWeek());
        assertEquals("Koningsdag", netherlands.holidayOn(d(2026, 4, 27)).orElseThrow().name());
        assertFalse(netherlands.isBusinessDay(d(2026, 4, 27)));
    }

    // Rijksoverheid: a Koningsdag on a Sunday is held on the Saturday; 30 April until 2013
    @Test
    void koningsdagWas30AprilUntil2013AndNeverFallsOnASunday() {
        var netherlands = Observed.calendar("NL");

        assertTrue(netherlands.isHoliday(d(2013, 4, 30)));
        assertFalse(netherlands.isHoliday(d(2013, 4, 27)));
        assertEquals(DayOfWeek.SUNDAY, d(2006, 4, 30).getDayOfWeek());
        assertTrue(netherlands.isHoliday(d(2006, 4, 29)));
        assertFalse(netherlands.isHoliday(d(2006, 4, 30)));
        assertTrue(netherlands.isHoliday(d(2000, 4, 29)));
        assertEquals("Koningsdag", netherlands.holidayOn(d(2014, 4, 26)).orElseThrow().name());
        assertFalse(netherlands.isHoliday(d(2014, 4, 30)));
        assertTrue(netherlands.isHoliday(d(2015, 4, 27)));
        assertTrue(netherlands.isHoliday(d(2031, 4, 26)));
        assertFalse(netherlands.isHoliday(d(2031, 4, 27)));
        assertTrue(netherlands.isHoliday(d(2036, 4, 26)));
    }

    @Test
    void koningsdagMovedToSaturdayKeepsItsOriginalDate() {
        var netherlands = Observed.calendar("NL");
        var moved = netherlands.holidayOn(d(2053, 4, 26)).orElseThrow();

        assertEquals("Koningsdag", moved.name());
        assertEquals(d(2053, 4, 27), moved.original());
        assertTrue(moved.isMoved());
        assertFalse(netherlands.isHoliday(d(2053, 4, 27)));
        assertFalse(netherlands.holidayOn(d(2026, 4, 27)).orElseThrow().isMoved());
    }
}
