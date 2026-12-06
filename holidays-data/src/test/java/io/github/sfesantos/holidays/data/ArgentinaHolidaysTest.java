package io.github.sfesantos.holidays.data;

import static io.github.sfesantos.holidays.data.Observed.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.sfesantos.holidays.HolidayType;

/**
 * Argentina's national holidays under Ley 27.399, checked against the
 * calendar the Ministerio del Interior publishes at argentina.gob.ar/feriados
 * for 2025 and 2026. The 2027 calendar is not published yet, so that year is
 * derived from the law. Jueves Santo and the "días no laborables con fines
 * turísticos" (Decreto 1027/2024 for 2025, Resolución 164/2025 for 2026) are
 * non-working days at the employer's choice, kept as {@code OBSERVANCE}. 9
 * November 2026 is the national holiday of Decreto 1103/2026.
 *
 * <p>Article 6 moves a "feriado trasladable" to the Monday before from
 * Tuesday or Wednesday and to the Monday after from Thursday or Friday, and
 * leaves it alone at the weekend. The pack writes that as a table of moves by
 * weekday. Güemes has no move for Friday: the Monday after 17 June is always
 * Belgrano's 20 June, and the 2022 calendar kept the Friday. 12 October 2025,
 * a Sunday the government moved to Friday 10, is the one dated entry. The
 * lists below are the official ones without the days that bind one religious
 * community only.
 *
 * <p>The years before 2025 follow the laws of their time: Ley 23.555,
 * Ley 24.445 and Ley 26.416 until 2010, Decreto 1584/2010 from 2011 to 2016,
 * and the decrees that moved or added a holiday for one year.
 */
class ArgentinaHolidaysTest {

    @Test
    void national2025() {
        assertEquals(List.of(
                d(2025, 1, 1), d(2025, 3, 3), d(2025, 3, 4), d(2025, 3, 24), d(2025, 4, 2), d(2025, 4, 17),
                d(2025, 4, 18), d(2025, 5, 1), d(2025, 5, 2), d(2025, 5, 25), d(2025, 6, 16), d(2025, 6, 20),
                d(2025, 7, 9), d(2025, 8, 15), d(2025, 8, 17), d(2025, 10, 10), d(2025, 11, 21), d(2025, 11, 24),
                d(2025, 12, 8), d(2025, 12, 25)),
                Observed.datesIn("AR", 2025));
    }

    @Test
    void national2026() {
        assertEquals(List.of(
                d(2026, 1, 1), d(2026, 2, 16), d(2026, 2, 17), d(2026, 3, 23), d(2026, 3, 24), d(2026, 4, 2),
                d(2026, 4, 2), d(2026, 4, 3), d(2026, 5, 1), d(2026, 5, 25), d(2026, 6, 15), d(2026, 6, 20),
                d(2026, 7, 9), d(2026, 7, 10), d(2026, 8, 17), d(2026, 10, 12), d(2026, 11, 9), d(2026, 11, 23),
                d(2026, 12, 7), d(2026, 12, 8), d(2026, 12, 25)),
                Observed.datesIn("AR", 2026));
    }

    @Test
    void national2027() {
        assertEquals(List.of(
                d(2027, 1, 1), d(2027, 2, 8), d(2027, 2, 9), d(2027, 3, 24), d(2027, 3, 25), d(2027, 3, 26),
                d(2027, 4, 2), d(2027, 5, 1), d(2027, 5, 25), d(2027, 6, 20), d(2027, 6, 21), d(2027, 7, 9),
                d(2027, 8, 16), d(2027, 10, 11), d(2027, 11, 20), d(2027, 12, 8), d(2027, 12, 25)),
                Observed.datesIn("AR", 2027));
    }

    @Test
    void guemesMovesToTheMondayTheLawNames() {
        var argentina = Observed.calendar("AR");

        assertTrue(argentina.isHoliday(d(2025, 6, 16)));
        assertFalse(argentina.isHoliday(d(2025, 6, 17)));
        assertTrue(argentina.isHoliday(d(2026, 6, 15)));
        assertTrue(argentina.isHoliday(d(2027, 6, 21)));
        assertFalse(argentina.isHoliday(d(2027, 6, 17)));
    }

    @Test
    void sanMartinStaysAtTheWeekendAndMovesToAMondayMidweek() {
        var argentina = Observed.calendar("AR");

        assertTrue(argentina.isHoliday(d(2025, 8, 17)));
        assertFalse(argentina.isHoliday(d(2025, 8, 18)));
        assertFalse(argentina.isBusinessDay(d(2026, 8, 17)));
        assertFalse(argentina.isBusinessDay(d(2027, 8, 16)));
        assertFalse(argentina.isHoliday(d(2027, 8, 17)));
        assertFalse(argentina.isBusinessDay(d(2028, 8, 21)));
    }

    @Test
    void aMovedHolidayKeepsTheDateOfTheLaw() {
        var argentina = Observed.calendar("AR");
        var guemes = argentina.holidayOn(d(2026, 6, 15)).orElseThrow();
        var sovereignty = argentina.holidayOn(d(2026, 11, 23)).orElseThrow();

        assertEquals(d(2026, 6, 17), guemes.original());
        assertEquals(d(2026, 11, 20), sovereignty.original());
        assertTrue(sovereignty.isMoved());
        assertFalse(argentina.holidayOn(d(2027, 11, 20)).orElseThrow().isMoved());
    }

    // a weekend date stays; Güemes on a Friday stays next to Belgrano's 20 June, as in 2022
    @Test
    void theTableHoldsPastTheYearsTheCalendarIsPublishedFor() {
        var argentina = Observed.calendar("AR");

        assertTrue(argentina.isHoliday(d(2028, 6, 17)));
        assertTrue(argentina.isBusinessDay(d(2028, 6, 19)));
        assertTrue(argentina.isHoliday(d(2030, 10, 12)));
        assertTrue(argentina.isBusinessDay(d(2030, 10, 14)));
        assertTrue(argentina.isHoliday(d(2033, 6, 17)));
        assertTrue(argentina.isHoliday(d(2033, 6, 20)));
        assertTrue(argentina.isHoliday(d(2033, 11, 20)));
        assertTrue(argentina.isBusinessDay(d(2033, 11, 21)));
        assertTrue(argentina.isHoliday(d(2045, 10, 16)));
    }

    @Test
    void nonWorkingDaysStayBusinessDays() {
        var argentina = Observed.calendar("AR");

        assertEquals(HolidayType.OBSERVANCE, argentina.holidayOn(d(2025, 4, 17)).orElseThrow().type());
        assertTrue(argentina.isBusinessDay(d(2025, 4, 17)));
        assertTrue(argentina.isBusinessDay(d(2025, 5, 2)));
        assertTrue(argentina.isBusinessDay(d(2026, 12, 7)));
        assertFalse(argentina.isBusinessDay(d(2026, 12, 8)));
        assertFalse(argentina.isBusinessDay(d(2026, 2, 17)));
    }

    @Test
    void papalVisitIsAHolidayIn2026Only() {
        var argentina = Observed.calendar("AR");

        assertFalse(argentina.isBusinessDay(d(2026, 11, 9)));
        assertFalse(argentina.isHoliday(d(2025, 11, 9)));
        assertFalse(argentina.isHoliday(d(2027, 11, 9)));
    }

    // Decreto 1584/2010 restored carnival from 2011, Ley 26.085 made 24 March a holiday in 2006
    @Test
    void carnivalAndMemoryDayStartWithTheirLaws() {
        var argentina = Observed.calendar("AR");

        assertTrue(argentina.isBusinessDay(d(2010, 2, 15)));
        assertTrue(argentina.isBusinessDay(d(2010, 2, 16)));
        assertFalse(argentina.isBusinessDay(d(2011, 3, 7)));
        assertFalse(argentina.isBusinessDay(d(2011, 3, 8)));
        assertTrue(argentina.isBusinessDay(d(2005, 3, 24)));
        assertFalse(argentina.isBusinessDay(d(2006, 3, 24)));
    }

    // Ley 25.370 replaced 10 June with 2 April from 2001, movable under Ley 23.555 until
    // Ley 26.110 fixed it in 2006; Decreto 297/2020 art. 7 moved it to 31 March in 2020
    @Test
    void malvinasDayFollowsItsLaws() {
        var argentina = Observed.calendar("AR");

        assertTrue(argentina.isHoliday(d(2000, 6, 10)));
        assertFalse(argentina.isHoliday(d(2000, 4, 2)));
        assertFalse(argentina.isHoliday(d(2001, 6, 10)));
        assertFalse(argentina.isBusinessDay(d(2001, 4, 2)));
        assertFalse(argentina.isBusinessDay(d(2002, 4, 1)));
        assertFalse(argentina.isBusinessDay(d(2003, 3, 31)));
        assertFalse(argentina.isBusinessDay(d(2004, 4, 5)));
        assertTrue(argentina.isBusinessDay(d(2004, 4, 2)));
        assertFalse(argentina.isBusinessDay(d(2007, 4, 2)));
        assertFalse(argentina.isBusinessDay(d(2020, 3, 31)));
        assertTrue(argentina.isBusinessDay(d(2020, 4, 2)));
        assertFalse(argentina.isBusinessDay(d(2021, 4, 2)));
    }

    // Ley 24.445 art. 4: third Monday of June and of August; Decreto 1584/2010 fixed
    // 20 June from 2011; Decreto 521/2011 moved San Martín to 22 August in 2011
    @Test
    void belgranoAndSanMartinWereThirdMondays() {
        var argentina = Observed.calendar("AR");

        assertFalse(argentina.isBusinessDay(d(2008, 6, 16)));
        assertTrue(argentina.isBusinessDay(d(2008, 6, 20)));
        assertFalse(argentina.isBusinessDay(d(2011, 6, 20)));
        assertFalse(argentina.isBusinessDay(d(2008, 8, 18)));
        assertTrue(argentina.isBusinessDay(d(2011, 8, 15)));
        assertFalse(argentina.isBusinessDay(d(2011, 8, 22)));
        assertFalse(argentina.isBusinessDay(d(2016, 8, 15)));
        assertFalse(argentina.isBusinessDay(d(2017, 8, 21)));
        assertTrue(argentina.isHoliday(d(2019, 8, 17)));
        assertTrue(argentina.isBusinessDay(d(2019, 8, 19)));
    }

    // Ley 27.258 created the holiday in 2016; the 2022 calendar kept it on Friday 17 June
    @Test
    void guemesStartsIn2016() {
        var argentina = Observed.calendar("AR");

        assertTrue(argentina.isBusinessDay(d(2015, 6, 15)));
        assertTrue(argentina.isBusinessDay(d(2015, 6, 17)));
        assertFalse(argentina.isBusinessDay(d(2016, 6, 17)));
        assertTrue(argentina.isHoliday(d(2017, 6, 17)));
        assertTrue(argentina.isBusinessDay(d(2017, 6, 19)));
        assertFalse(argentina.isBusinessDay(d(2020, 6, 15)));
        assertFalse(argentina.isBusinessDay(d(2022, 6, 17)));
    }

    // Ley 23.555 and Ley 26.416 until 2010, with the one-off moves of Decreto 750/2001,
    // 1932/2002 and 810/2003; second Monday under Decreto 1584/2010; Ley 27.399 from 2017
    @Test
    void twelfthOfOctoberThroughItsRules() {
        var argentina = Observed.calendar("AR");

        assertFalse(argentina.isBusinessDay(d(2000, 10, 16)));
        assertFalse(argentina.isBusinessDay(d(2001, 10, 8)));
        assertTrue(argentina.isBusinessDay(d(2001, 10, 15)));
        assertFalse(argentina.isBusinessDay(d(2002, 10, 14)));
        assertFalse(argentina.isBusinessDay(d(2003, 10, 13)));
        assertFalse(argentina.isBusinessDay(d(2008, 10, 13)));
        assertFalse(argentina.isBusinessDay(d(2010, 10, 11)));
        assertFalse(argentina.isBusinessDay(d(2012, 10, 8)));
        assertFalse(argentina.isBusinessDay(d(2017, 10, 16)));
        assertTrue(argentina.isHoliday(d(2024, 10, 12)));
    }

    // Decreto 1584/2010: fourth Monday of November from 2010; Decreto 2226/2015 moved
    // it to Friday 27 November in 2015
    @Test
    void sovereigntyDayStartsIn2010() {
        var argentina = Observed.calendar("AR");

        assertTrue(argentina.isBusinessDay(d(2009, 11, 23)));
        assertFalse(argentina.isBusinessDay(d(2010, 11, 22)));
        assertFalse(argentina.isBusinessDay(d(2014, 11, 24)));
        assertTrue(argentina.isBusinessDay(d(2015, 11, 23)));
        assertFalse(argentina.isBusinessDay(d(2015, 11, 27)));
        assertFalse(argentina.isBusinessDay(d(2019, 11, 18)));
        assertTrue(argentina.isHoliday(d(2021, 11, 20)));
    }

    // Decreto 615/2010, Decreto 67/2010, Ley 26.721, Ley 26.763, Ley 26.840, Ley 26.837,
    // Decreto 42/2022 and Decreto 842/2022
    @Test
    void oneOffNationalHolidays() {
        var argentina = Observed.calendar("AR");

        assertFalse(argentina.isBusinessDay(d(2010, 5, 24)));
        assertFalse(argentina.isBusinessDay(d(2010, 10, 27)));
        assertFalse(argentina.isBusinessDay(d(2012, 2, 27)));
        assertFalse(argentina.isBusinessDay(d(2012, 9, 24)));
        assertFalse(argentina.isBusinessDay(d(2013, 1, 31)));
        assertFalse(argentina.isBusinessDay(d(2013, 2, 20)));
        assertFalse(argentina.isBusinessDay(d(2022, 5, 18)));
        assertFalse(argentina.isBusinessDay(d(2022, 12, 20)));
        assertTrue(argentina.isBusinessDay(d(2011, 5, 24)));
        assertTrue(argentina.isBusinessDay(d(2023, 12, 20)));
    }

    // "Feriados con fines turísticos" of Decreto 1585/2010, 1768/2013, 717/2019, 947/2020,
    // 789/2021, 764/2022 and 106/2023; Decreto 923/2017 made 2018 and 2019 "días no laborables"
    @Test
    void tourismDaysAreHolidaysOrNonWorkingDaysAsTheirDecreeSays() {
        var argentina = Observed.calendar("AR");

        assertFalse(argentina.isBusinessDay(d(2011, 3, 25)));
        assertFalse(argentina.isBusinessDay(d(2013, 6, 21)));
        assertFalse(argentina.isBusinessDay(d(2016, 12, 9)));
        assertFalse(argentina.isBusinessDay(d(2020, 7, 10)));
        assertFalse(argentina.isBusinessDay(d(2024, 10, 11)));
        assertEquals(HolidayType.OBSERVANCE, argentina.holidayOn(d(2018, 12, 24)).orElseThrow().type());
        assertTrue(argentina.isBusinessDay(d(2019, 8, 19)));
    }
}
