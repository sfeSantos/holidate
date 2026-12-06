package io.github.sfesantos.holidays.data;

import static io.github.sfesantos.holidays.data.Observed.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.sfesantos.holidays.HolidayType;

/**
 * Guatemala's paid holidays under Código de Trabajo art. 127, with the dates
 * derived from the law since no yearly list is published. Decreto 42-2010 as
 * amended by Decreto 19-2018, in force since 18 October 2018, moves the 30
 * June holiday to a Monday: the one before when it falls on a Tuesday or
 * Wednesday, the one after from Thursday to Sunday. The Corte de
 * Constitucionalidad (expediente 5536-2018, 17 March 2020) took 1 May and 20
 * October out of that rule, so nothing else moves from 2020 on. 24 and 31
 * December are holidays from noon.
 */
class GuatemalaHolidaysTest {

    @Test
    void labourCode2025() {
        assertEquals(List.of(
                d(2025, 1, 1), d(2025, 4, 17), d(2025, 4, 18), d(2025, 4, 19), d(2025, 5, 1), d(2025, 6, 30),
                d(2025, 9, 15), d(2025, 10, 20), d(2025, 11, 1), d(2025, 12, 24), d(2025, 12, 25), d(2025, 12, 31)),
                Observed.datesIn("GT", 2025));
    }

    @Test
    void labourCode2026() {
        assertEquals(List.of(
                d(2026, 1, 1), d(2026, 4, 2), d(2026, 4, 3), d(2026, 4, 4), d(2026, 5, 1), d(2026, 6, 29),
                d(2026, 9, 15), d(2026, 10, 20), d(2026, 11, 1), d(2026, 12, 24), d(2026, 12, 25), d(2026, 12, 31)),
                Observed.datesIn("GT", 2026));
    }

    @Test
    void labourCode2027() {
        assertEquals(List.of(
                d(2027, 1, 1), d(2027, 3, 25), d(2027, 3, 26), d(2027, 3, 27), d(2027, 5, 1), d(2027, 6, 28),
                d(2027, 9, 15), d(2027, 10, 20), d(2027, 11, 1), d(2027, 12, 24), d(2027, 12, 25), d(2027, 12, 31)),
                Observed.datesIn("GT", 2027));
    }

    @Test
    void armyDayIsTakenOnTheNearestMonday() {
        var guatemala = Observed.calendar("GT");

        assertTrue(guatemala.isHoliday(d(2026, 6, 29)));
        assertFalse(guatemala.isHoliday(d(2026, 6, 30)));
        assertTrue(guatemala.isHoliday(d(2028, 7, 3)));
        assertTrue(guatemala.isHoliday(d(2030, 7, 1)));
    }

    // Before the 2018 reform, article 2 of Decreto 42-2010 moved a Tuesday
    // holiday to the Monday before and a Wednesday or Thursday one to the
    // Friday after. The Ministerio de Trabajo applied it to 30 June in 2011,
    // 2015 and 2016. The decree dates from November 2010.
    @Test
    void armyDayBeforeThe2018Reform() {
        var guatemala = Observed.calendar("GT");

        assertTrue(guatemala.isHoliday(d(2009, 6, 30)));
        assertFalse(guatemala.isHoliday(d(2009, 6, 29)));
        assertTrue(guatemala.isHoliday(d(2011, 7, 1)));
        assertTrue(guatemala.isHoliday(d(2015, 6, 29)));
        assertTrue(guatemala.isHoliday(d(2016, 7, 1)));
        assertFalse(guatemala.isHoliday(d(2016, 6, 30)));
        assertTrue(guatemala.isHoliday(d(2018, 6, 30)));
        assertTrue(guatemala.isHoliday(d(2019, 7, 1)));
    }

    // Decreto 19-2018 also moved 1 May and 20 October until the Corte de
    // Constitucionalidad struck them out in 2020, with no provisional
    // suspension in between.
    @Test
    void labourDayAndRevolutionDayMovedIn2018And2019() {
        var guatemala = Observed.calendar("GT");

        assertTrue(guatemala.isHoliday(d(2018, 5, 1)));
        assertTrue(guatemala.isHoliday(d(2018, 10, 22)));
        assertTrue(guatemala.isHoliday(d(2019, 4, 29)));
        assertFalse(guatemala.isHoliday(d(2019, 5, 1)));
        assertTrue(guatemala.isHoliday(d(2019, 10, 21)));
        assertTrue(guatemala.isHoliday(d(2020, 5, 1)));
        assertTrue(guatemala.isHoliday(d(2020, 10, 20)));
    }

    @Test
    void revolutionDayStaysOnItsDate() {
        var guatemala = Observed.calendar("GT");

        assertTrue(guatemala.isHoliday(d(2026, 10, 20)));
        assertFalse(guatemala.isHoliday(d(2026, 10, 19)));
    }

    @Test
    void christmasEveAndNewYearsEveAreHalfDays() {
        var guatemala = Observed.calendar("GT");

        assertEquals(HolidayType.HALF_DAY, guatemala.holidayOn(d(2026, 12, 24)).orElseThrow().type());
        assertEquals(HolidayType.HALF_DAY, guatemala.holidayOn(d(2026, 12, 31)).orElseThrow().type());
    }

    @Test
    void armyDayMovedToMondayKeepsItsDate() {
        var guatemala = Observed.calendar("GT");
        var armyDay = guatemala.holidayOn(d(2026, 6, 29)).orElseThrow();

        assertEquals(d(2026, 6, 30), armyDay.original());
        assertTrue(armyDay.isMoved());
        assertFalse(guatemala.isHoliday(d(2026, 6, 30)));
    }
}
