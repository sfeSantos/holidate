package io.github.sfesantos.holidays.data;

import static io.github.sfesantos.holidays.data.Observed.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Guyana's public holidays under the Public Holidays Act, Cap. 19:07, as
 * the Ministry of Home Affairs notifies them: its "National Holidays" list
 * for 2025, 2026 and 2027 and the Minister's notice for each day, which
 * wins where the two differ (Eid-ul-Adha 2025, Youman Nabi 2026). A
 * holiday on a Sunday gives the Monday; one on a Saturday stays.
 *
 * <p>The 2027 list marks Eid-ul-Adha and Youman Nabi as tentative and gives
 * no substitute days, so the Mondays of 2027 follow from the Act. Monday
 * 1 September 2025 was a holiday for the general and regional elections.
 */
class GuyanaPublicHolidaysTest {

    @Test
    void notified2025() {
        assertEquals(List.of(
                d(2025, 1, 1), d(2025, 2, 24), d(2025, 3, 14), d(2025, 4, 18), d(2025, 4, 21), d(2025, 5, 1),
                d(2025, 5, 5), d(2025, 5, 26), d(2025, 6, 7), d(2025, 7, 7), d(2025, 8, 1), d(2025, 9, 1),
                d(2025, 9, 5), d(2025, 10, 20), d(2025, 12, 25), d(2025, 12, 26)),
                Observed.datesIn("GY", 2025));
    }

    @Test
    void notified2026() {
        assertEquals(List.of(
                d(2026, 1, 1), d(2026, 2, 23), d(2026, 3, 3), d(2026, 4, 3), d(2026, 4, 6), d(2026, 5, 1),
                d(2026, 5, 5), d(2026, 5, 26), d(2026, 5, 27), d(2026, 7, 6), d(2026, 8, 1), d(2026, 8, 25),
                d(2026, 11, 9), d(2026, 12, 25), d(2026, 12, 26)),
                Observed.datesIn("GY", 2026));
    }

    @Test
    void notified2027() {
        assertEquals(List.of(
                d(2027, 1, 1), d(2027, 2, 23), d(2027, 3, 22), d(2027, 3, 26), d(2027, 3, 29), d(2027, 5, 1),
                d(2027, 5, 5), d(2027, 5, 17), d(2027, 5, 26), d(2027, 7, 5), d(2027, 8, 2), d(2027, 8, 16),
                d(2027, 10, 28), d(2027, 12, 25), d(2027, 12, 27)),
                Observed.datesIn("GY", 2027));
    }

    @Test
    void sundayHolidayGivesTheMonday() {
        var guyana = Observed.calendar("GY");
        var republicDay = guyana.holidayOn(d(2025, 2, 24)).orElseThrow();
        var deepavali = guyana.holidayOn(d(2026, 11, 9)).orElseThrow();

        assertEquals(d(2025, 2, 23), republicDay.original());
        assertEquals(d(2026, 11, 8), deepavali.original());
    }

    @Test
    void saturdayHolidayGivesNoWeekdayOff() {
        var guyana = Observed.calendar("GY");

        assertTrue(guyana.isHoliday(d(2026, 8, 1)));
        assertTrue(guyana.isBusinessDay(d(2026, 7, 31)));
        assertTrue(guyana.isBusinessDay(d(2026, 8, 3)));
    }

    @Test
    void noticeWinsOverTheLunarTables() {
        var guyana = Observed.calendar("GY");

        assertFalse(guyana.isHoliday(d(2025, 6, 6)));
        assertTrue(guyana.isHoliday(d(2025, 6, 7)));
        assertFalse(guyana.isHoliday(d(2025, 9, 4)));
        assertTrue(guyana.isHoliday(d(2025, 9, 5)));
    }

    // National Assembly resolution of 29 April 2004: the first Arrival Day holiday was 5 May 2004.
    @Test
    void arrivalDayStartsIn2004() {
        var guyana = Observed.calendar("GY");

        assertFalse(guyana.isHoliday(d(2003, 5, 5)));
        assertTrue(guyana.isHoliday(d(2004, 5, 5)));
    }

    // Section 3(1) of the Act: when Christmas Day is a Sunday it moves to the Monday and
    // 26 December to the Tuesday, as the Government announced for 2022.
    @Test
    void christmasOnSundayGivesMondayAndTuesday() {
        var guyana = Observed.calendar("GY");

        assertEquals("Christmas Day", guyana.holidayOn(d(2022, 12, 26)).orElseThrow().name());
        assertEquals("Boxing Day", guyana.holidayOn(d(2022, 12, 27)).orElseThrow().name());
        assertEquals("Boxing Day", guyana.holidayOn(d(2033, 12, 27)).orElseThrow().name());
        assertTrue(guyana.isBusinessDay(d(2023, 12, 27)));
    }

    // Polling days declared public holidays under section 6: 2006 and 2011 as Stabroek News
    // reported them, 2015 by the Ministry's notice, 2020 in the Gazette of 27 February 2020.
    @Test
    void pollingDaysWereHolidays() {
        var guyana = Observed.calendar("GY");

        assertTrue(guyana.isHoliday(d(2006, 8, 28)));
        assertTrue(guyana.isHoliday(d(2011, 11, 28)));
        assertTrue(guyana.isHoliday(d(2015, 5, 11)));
        assertTrue(guyana.isHoliday(d(2020, 3, 2)));
    }

    // Gazette notices under sections 3(1) and 3(2): Phagwah 17 March 2014, Deepavali
    // 10 November 2015, Eid-ul-Adha 24 September 2015, Youman Nabi 10 November 2019
    // with the Monday after, Deepavali 12 November 2023 with the Monday after.
    @Test
    void gazettedFestivalsOfEarlierYears() {
        var guyana = Observed.calendar("GY");

        assertEquals("Phagwah", guyana.holidayOn(d(2014, 3, 17)).orElseThrow().name());
        assertEquals("Deepavali", guyana.holidayOn(d(2015, 11, 10)).orElseThrow().name());
        assertFalse(guyana.isHoliday(d(2015, 11, 11)));
        assertEquals("Eid-ul-Adha", guyana.holidayOn(d(2015, 9, 24)).orElseThrow().name());
        assertEquals(d(2019, 11, 10), guyana.holidayOn(d(2019, 11, 11)).orElseThrow().original());
        assertEquals(d(2023, 11, 12), guyana.holidayOn(d(2023, 11, 13)).orElseThrow().original());
    }

    // Before the dated entries start, the two Islamic days follow the lunar tables.
    @Test
    void islamicDaysBeforeTheNoticesFollowTheLunarTables() {
        var guyana = Observed.calendar("GY");

        assertEquals("Eid-ul-Adha", guyana.holidayOn(d(2009, 11, 27)).orElseThrow().name());
        assertEquals("Youman Nabi", guyana.holidayOn(d(2006, 4, 10)).orElseThrow().name());
    }
}
