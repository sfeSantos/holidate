package io.github.sfesantos.holidays.data;

import static io.github.sfesantos.holidays.data.Observed.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Paraguay's national holidays under Ley 7544/2025, as the Biblioteca y
 * Archivo Central del Congreso prints it. Article 3 lets the executive move
 * 1 March, 12 June, 20 June and 29 September to a Monday by decree each year,
 * and article 4 lets it add up to three holidays a year. 2025 and 2026 follow
 * the decrees as the press reported them (Decreto 3047 and Decreto 5040 for
 * 2025, Decreto 6215 and Decreto 6280 for 2026). No decree for 2027 is out
 * yet, so that year is derived from the law.
 *
 * <p>1 March, 12 June, 20 June (new in 2026) and 29 September stay on the date
 * of the law, and the years a decree moved them are dated one-offs. Before
 * 2025 the list was Ley 8/1990 with Ley 715/1995, Ley 1601/2000 and Ley
 * 4531/2011, and Ley 1723/2001 let the executive move holidays to a Monday;
 * the decrees used it from 2013 on.
 */
class ParaguayHolidaysTest {

    @Test
    void national2025() {
        assertEquals(List.of(
                d(2025, 1, 1), d(2025, 3, 3), d(2025, 4, 17), d(2025, 4, 18), d(2025, 5, 1), d(2025, 5, 14),
                d(2025, 5, 15), d(2025, 6, 16), d(2025, 8, 15), d(2025, 9, 5), d(2025, 9, 29), d(2025, 12, 8),
                d(2025, 12, 25), d(2025, 12, 26)),
                Observed.datesIn("PY", 2025));
    }

    @Test
    void national2026() {
        assertEquals(List.of(
                d(2026, 1, 1), d(2026, 3, 2), d(2026, 4, 2), d(2026, 4, 3), d(2026, 5, 1), d(2026, 5, 14),
                d(2026, 5, 15), d(2026, 6, 12), d(2026, 6, 22), d(2026, 6, 30), d(2026, 8, 15), d(2026, 9, 28),
                d(2026, 12, 7), d(2026, 12, 8), d(2026, 12, 25)),
                Observed.datesIn("PY", 2026));
    }

    @Test
    void national2027() {
        assertEquals(List.of(
                d(2027, 1, 1), d(2027, 3, 1), d(2027, 3, 25), d(2027, 3, 26), d(2027, 5, 1), d(2027, 5, 14),
                d(2027, 5, 15), d(2027, 6, 12), d(2027, 6, 20), d(2027, 8, 15), d(2027, 9, 29), d(2027, 12, 8),
                d(2027, 12, 25)),
                Observed.datesIn("PY", 2027));
    }

    @Test
    void heroesDayIsObservedOnTheMondayTheDecreesChose() {
        var paraguay = Observed.calendar("PY");

        assertFalse(paraguay.isHoliday(d(2025, 3, 1)));
        assertFalse(paraguay.isBusinessDay(d(2025, 3, 3)));
        assertFalse(paraguay.isHoliday(d(2026, 3, 1)));
        assertFalse(paraguay.isBusinessDay(d(2026, 3, 2)));
    }

    @Test
    void boqueronIsPinnedWhereADecreeMovedItAndFixedFrom2027() {
        var paraguay = Observed.calendar("PY");

        assertFalse(paraguay.isBusinessDay(d(2025, 9, 29)));
        assertFalse(paraguay.isBusinessDay(d(2026, 9, 28)));
        assertFalse(paraguay.isHoliday(d(2026, 9, 29)));
        assertFalse(paraguay.isBusinessDay(d(2027, 9, 29)));
        assertFalse(paraguay.isBusinessDay(d(2028, 9, 29)));
    }

    @Test
    void constitutionDayStartsIn2026() {
        var paraguay = Observed.calendar("PY");

        assertFalse(paraguay.isHoliday(d(2025, 6, 20)));
        assertFalse(paraguay.isHoliday(d(2026, 6, 20)));
        assertFalse(paraguay.isBusinessDay(d(2026, 6, 22)));
        assertTrue(paraguay.isHoliday(d(2027, 6, 20)));
    }

    @Test
    void decreedHolidaysHappenOnce() {
        var paraguay = Observed.calendar("PY");

        assertFalse(paraguay.isBusinessDay(d(2025, 9, 5)));
        assertFalse(paraguay.isBusinessDay(d(2025, 12, 26)));
        assertFalse(paraguay.isBusinessDay(d(2026, 6, 30)));
        assertTrue(paraguay.isBusinessDay(d(2027, 6, 30)));
        assertFalse(paraguay.isHoliday(d(2026, 12, 26)));
    }

    // Decreto 7285/2026, as the customs notices of the DNIT cite it.
    @Test
    void theEveOfCaacupeIsAHolidayIn2026Only() {
        var paraguay = Observed.calendar("PY");

        assertTrue(paraguay.isHoliday(d(2026, 12, 7)));
        assertFalse(paraguay.isHoliday(d(2025, 12, 7)));
        assertFalse(paraguay.isHoliday(d(2027, 12, 7)));
    }

    // Decreto 9393 (2013), 4508/15 (2016), 6292 (2017), 8108 (2018), 913 (2019), 6618 (2022), 7915 (2023).
    @Test
    void heroesDayStaysOn1MarchUnlessADecreeMovedIt() {
        var paraguay = Observed.calendar("PY");

        assertTrue(paraguay.isHoliday(d(2012, 3, 1)));
        assertTrue(paraguay.isHoliday(d(2013, 3, 4)));
        assertFalse(paraguay.isHoliday(d(2013, 3, 1)));
        assertTrue(paraguay.isHoliday(d(2016, 2, 29)));
        assertTrue(paraguay.isHoliday(d(2017, 2, 27)));
        assertTrue(paraguay.isHoliday(d(2018, 2, 26)));
        assertTrue(paraguay.isHoliday(d(2019, 3, 4)));
        assertTrue(paraguay.isHoliday(d(2020, 3, 1)));
        assertTrue(paraguay.isHoliday(d(2022, 2, 28)));
        assertTrue(paraguay.isHoliday(d(2023, 2, 27)));
        assertTrue(paraguay.isHoliday(d(2024, 3, 1)));
        assertFalse(paraguay.isHoliday(d(2024, 3, 4)));
        assertTrue(paraguay.isHoliday(d(2028, 3, 1)));
        assertFalse(paraguay.isHoliday(d(2028, 3, 6)));
    }

    // Decreto 9393 (2013), 280 (2014), 8108 (2018), 913 (2019), 390 (2024); Decreto 3668 kept 12 June 2020.
    @Test
    void chacoPeaceDayFollowsTheDecreesBefore2025() {
        var paraguay = Observed.calendar("PY");

        assertTrue(paraguay.isHoliday(d(2012, 6, 12)));
        assertTrue(paraguay.isHoliday(d(2013, 6, 10)));
        assertTrue(paraguay.isHoliday(d(2014, 6, 16)));
        assertFalse(paraguay.isHoliday(d(2014, 6, 12)));
        assertTrue(paraguay.isHoliday(d(2018, 6, 11)));
        assertTrue(paraguay.isHoliday(d(2019, 6, 17)));
        assertTrue(paraguay.isHoliday(d(2020, 6, 12)));
        assertFalse(paraguay.isHoliday(d(2020, 6, 15)));
        assertTrue(paraguay.isHoliday(d(2024, 6, 10)));
    }

    // Ley 715/1995 and Ley 1601/2000; Decreto 2755 (2015), 4508/15 (2016), 6292 (2017), 6618 (2022).
    @Test
    void boqueronStartsIn1995AndFollowsTheDecrees() {
        var paraguay = Observed.calendar("PY");

        assertFalse(paraguay.isHoliday(d(1994, 9, 29)));
        assertTrue(paraguay.isHoliday(d(1995, 9, 29)));
        assertTrue(paraguay.isHoliday(d(2015, 9, 28)));
        assertFalse(paraguay.isHoliday(d(2015, 9, 29)));
        assertTrue(paraguay.isHoliday(d(2016, 10, 3)));
        assertTrue(paraguay.isHoliday(d(2017, 10, 2)));
        assertTrue(paraguay.isHoliday(d(2020, 9, 29)));
        assertTrue(paraguay.isHoliday(d(2021, 9, 27)));
        assertTrue(paraguay.isHoliday(d(2022, 10, 3)));
        assertTrue(paraguay.isHoliday(d(2024, 9, 30)));
    }

    // Decreto 6382 cancelled the move to 14 August 2017 that Decreto 6292 had ordered.
    @Test
    void asuncionDayWasNotMovedIn2017() {
        var paraguay = Observed.calendar("PY");

        assertTrue(paraguay.isHoliday(d(2017, 8, 15)));
        assertFalse(paraguay.isHoliday(d(2017, 8, 14)));
    }

    // Decreto 6979/2022.
    @Test
    void workersDayMovedToMondayIn2022() {
        var paraguay = Observed.calendar("PY");

        assertFalse(paraguay.isHoliday(d(2022, 5, 1)));
        assertTrue(paraguay.isHoliday(d(2022, 5, 2)));
        assertTrue(paraguay.isHoliday(d(2021, 5, 1)));
        assertTrue(paraguay.isHoliday(d(2023, 5, 1)));
    }

    // Ley 4316/2011 for the bicentenary, then Ley 4531/2011 for every year.
    @Test
    void fourteenthOfMayStartsWithTheBicentenary() {
        var paraguay = Observed.calendar("PY");

        assertFalse(paraguay.isHoliday(d(2010, 5, 14)));
        assertTrue(paraguay.isHoliday(d(2011, 5, 14)));
        assertTrue(paraguay.isHoliday(d(2011, 5, 16)));
        assertTrue(paraguay.isHoliday(d(2012, 5, 14)));
        assertFalse(paraguay.isHoliday(d(2012, 5, 16)));
    }

    // Ley 5441/2015.
    @Test
    void thePapalVisitGaveTwoHolidaysIn2015() {
        var paraguay = Observed.calendar("PY");

        assertTrue(paraguay.isHoliday(d(2015, 7, 10)));
        assertTrue(paraguay.isHoliday(d(2015, 7, 11)));
        assertFalse(paraguay.isHoliday(d(2016, 7, 10)));
    }
}
