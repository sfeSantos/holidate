package io.github.sfesantos.holidays.data;

import static io.github.sfesantos.holidays.data.Observed.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Chile's legal holidays under Ley 2.977 and the laws that added to it: Ley
 * 20.148 (16 July, from 2007), Ley 20.299 (31 October, from 2008), Ley 20.983
 * (Friday 17 September when the 18th is a Saturday, Monday 2 January when the
 * 1st is a Sunday) and Ley 21.357 (the day of the winter solstice). Chile
 * publishes no yearly list, so the dates are derived from the laws as the
 * Biblioteca del Congreso Nacional prints them; the solstice falls on 20 June
 * in 2025 and on 21 June in 2026 and 2027.
 *
 * <p>Ley 19.668 moves San Pedro y San Pablo (29 June) and Encuentro de Dos
 * Mundos (12 October) to a Monday from Tuesday to Friday and leaves them
 * alone at the weekend, which no rule gives. The pack uses the Monday of a
 * seven-day window and lists the weekend years up to 2040 as dates. Ley
 * 20.299 moves 31 October to a Friday from Tuesday and Wednesday, written
 * the same way. The lists below are the legal holidays without election
 * days.
 */
class ChileHolidaysTest {

    @Test
    void national2025() {
        assertEquals(List.of(
                d(2025, 1, 1), d(2025, 4, 18), d(2025, 4, 19), d(2025, 5, 1), d(2025, 5, 21), d(2025, 6, 20),
                d(2025, 6, 29), d(2025, 7, 16), d(2025, 8, 15), d(2025, 9, 18), d(2025, 9, 19), d(2025, 10, 12),
                d(2025, 10, 31), d(2025, 11, 1), d(2025, 12, 8), d(2025, 12, 25)),
                Observed.datesIn("CL", 2025));
    }

    @Test
    void national2026() {
        assertEquals(List.of(
                d(2026, 1, 1), d(2026, 4, 3), d(2026, 4, 4), d(2026, 5, 1), d(2026, 5, 21), d(2026, 6, 21),
                d(2026, 6, 29), d(2026, 7, 16), d(2026, 8, 15), d(2026, 9, 18), d(2026, 9, 19), d(2026, 10, 12),
                d(2026, 10, 31), d(2026, 11, 1), d(2026, 12, 8), d(2026, 12, 25)),
                Observed.datesIn("CL", 2026));
    }

    @Test
    void national2027() {
        assertEquals(List.of(
                d(2027, 1, 1), d(2027, 3, 26), d(2027, 3, 27), d(2027, 5, 1), d(2027, 5, 21), d(2027, 6, 21),
                d(2027, 6, 28), d(2027, 7, 16), d(2027, 8, 15), d(2027, 9, 17), d(2027, 9, 18), d(2027, 9, 19),
                d(2027, 10, 11), d(2027, 10, 31), d(2027, 11, 1), d(2027, 12, 8), d(2027, 12, 25)),
                Observed.datesIn("CL", 2027));
    }

    @Test
    void sanPedroYSanPabloIsPinnedIn2025AndFollowsTheRuleFrom2026() {
        var chile = Observed.calendar("CL");

        assertTrue(chile.isHoliday(d(2025, 6, 29)));
        assertFalse(chile.isHoliday(d(2025, 6, 30)));
        assertFalse(chile.isBusinessDay(d(2026, 6, 29)));
        assertFalse(chile.isBusinessDay(d(2027, 6, 28)));
        assertFalse(chile.isHoliday(d(2027, 6, 29)));
        assertFalse(chile.isBusinessDay(d(2029, 7, 2)));
    }

    @Test
    void newYearOnASundayIsObservedOnMonday() {
        var chile = Observed.calendar("CL");

        assertTrue(chile.isHoliday(d(2023, 1, 2)));
        assertFalse(chile.isHoliday(d(2027, 1, 2)));
    }

    // Ley 20.983 was published on 30 December 2016
    @Test
    void newYearOnASundayHadNoMondayBefore2017() {
        var chile = Observed.calendar("CL");

        assertFalse(chile.isHoliday(d(2006, 1, 2)));
        assertFalse(chile.isHoliday(d(2012, 1, 2)));
        assertTrue(chile.isHoliday(d(2017, 1, 2)));
    }

    // Ley 19.668, in force from 2000
    @Test
    void mondayHolidaysMoveFromTuesdayToFridayAndStayAtTheWeekend() {
        var chile = Observed.calendar("CL");

        assertTrue(chile.isHoliday(d(2000, 6, 26)));
        assertFalse(chile.isHoliday(d(2000, 6, 29)));
        assertTrue(chile.isHoliday(d(2000, 10, 9)));
        assertTrue(chile.isHoliday(d(2001, 7, 2)));
        assertTrue(chile.isHoliday(d(2001, 10, 15)));
        assertTrue(chile.isHoliday(d(2024, 6, 29)));
        assertTrue(chile.isHoliday(d(2024, 10, 12)));
        assertTrue(chile.isHoliday(d(2030, 6, 29)));
        assertFalse(chile.isHoliday(d(2030, 7, 1)));
        assertTrue(chile.isHoliday(d(2031, 10, 12)));
        assertFalse(chile.isHoliday(d(2031, 10, 13)));
        assertTrue(chile.isHoliday(d(2036, 6, 29)));
    }

    // Ley 19.668 moved Corpus Christi to the Monday before; Ley 20.148 replaced it in 2007
    @Test
    void corpusChristiIsAMondayHolidayFrom2000To2006() {
        var chile = Observed.calendar("CL");

        assertTrue(chile.isHoliday(d(2000, 6, 19)));
        assertTrue(chile.isHoliday(d(2006, 6, 12)));
        assertFalse(chile.isHoliday(d(2007, 6, 4)));
    }

    // Ley 19.588, repealed by Ley 19.793 in March 2002
    @Test
    void nationalUnityDayIsTheFirstMondayOfSeptemberUntil2001() {
        var chile = Observed.calendar("CL");

        assertTrue(chile.isHoliday(d(2000, 9, 4)));
        assertTrue(chile.isHoliday(d(2001, 9, 3)));
        assertFalse(chile.isHoliday(d(2002, 9, 2)));
    }

    // Ley 19.790 makes the day of an official census a holiday
    @Test
    void censusDaysAreHolidays() {
        var chile = Observed.calendar("CL");

        assertTrue(chile.isHoliday(d(2002, 4, 24)));
        assertTrue(chile.isHoliday(d(2017, 4, 19)));
        assertFalse(chile.isHoliday(d(2018, 4, 19)));
    }

    // Ley 20.299, article 2
    @Test
    void evangelicalChurchesDayMovesToFridayFromTuesdayAndWednesday() {
        var chile = Observed.calendar("CL");

        assertTrue(chile.isHoliday(d(2012, 11, 2)));
        assertFalse(chile.isHoliday(d(2012, 10, 31)));
        assertTrue(chile.isHoliday(d(2017, 10, 27)));
        assertFalse(chile.isHoliday(d(2017, 10, 31)));
        assertTrue(chile.isHoliday(d(2019, 10, 31)));
        assertTrue(chile.isHoliday(d(2028, 10, 27)));
        assertTrue(chile.isHoliday(d(2040, 11, 2)));
    }

    // Ley 19.973 (2004), Ley 20.215 (Monday 17 or Friday 20), Ley 20.450 (2010), Ley 20.983
    // (Friday 17) and Ley 21.482 (2022)
    @Test
    void extraFiestasPatriasDaysFollowTheirLaws() {
        var chile = Observed.calendar("CL");

        assertEquals(List.of(d(2004, 9, 17), d(2004, 9, 18), d(2004, 9, 19)), septemberOf(2004));
        assertEquals(List.of(d(2007, 9, 17), d(2007, 9, 18), d(2007, 9, 19)), septemberOf(2007));
        assertEquals(List.of(d(2010, 9, 17), d(2010, 9, 18), d(2010, 9, 19), d(2010, 9, 20)), septemberOf(2010));
        assertEquals(List.of(d(2013, 9, 18), d(2013, 9, 19), d(2013, 9, 20)), septemberOf(2013));
        assertEquals(List.of(d(2021, 9, 17), d(2021, 9, 18), d(2021, 9, 19)), septemberOf(2021));
        assertEquals(List.of(d(2022, 9, 16), d(2022, 9, 18), d(2022, 9, 19)), septemberOf(2022));
        assertEquals(List.of(d(2023, 9, 18), d(2023, 9, 19)), septemberOf(2023));
        assertTrue(chile.isHoliday(d(2030, 9, 20)));
    }

    // Ley 21.357: 21 June in 2021 by its transitory article, then the solstice
    @Test
    void indigenousPeoplesDayStartsIn2021() {
        var chile = Observed.calendar("CL");

        assertFalse(chile.isHoliday(d(2020, 6, 21)));
        assertTrue(chile.isHoliday(d(2021, 6, 21)));
        assertTrue(chile.isHoliday(d(2024, 6, 20)));
        assertFalse(chile.isHoliday(d(2024, 6, 21)));
    }

    @Test
    void fridayBeforeFiestasPatriasIsAHolidayIn2027Only() {
        var chile = Observed.calendar("CL");

        assertFalse(chile.isBusinessDay(d(2027, 9, 17)));
        assertFalse(chile.isHoliday(d(2025, 9, 17)));
        assertFalse(chile.isHoliday(d(2026, 9, 17)));
    }

    @Test
    void holidaysAddedSince2000StartInTheirYear() {
        var chile = Observed.calendar("CL");

        assertFalse(chile.isHoliday(d(2006, 7, 16)));
        assertTrue(chile.isHoliday(d(2007, 7, 16)));
        assertFalse(chile.isHoliday(d(2007, 10, 31)));
        assertTrue(chile.isHoliday(d(2008, 10, 31)));
    }

    private static List<LocalDate> septemberOf(int year) {
        return Observed.datesIn("CL", year)
                .stream()
                .filter(date -> date.getMonth() == Month.SEPTEMBER)
                .toList();
    }
}
