package io.github.sfesantos.holidays.data;

import static io.github.sfesantos.holidays.data.Observed.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Costa Rica's holidays under Código de Trabajo art. 148, which includes 31
 * August (Ley 10050, from 2022) and 1 December (in place of 12 October, from
 * 2020). Ley 9875 moved some holidays to a Monday from 2020 to 2024 only. The
 * Ministerio de Trabajo y Seguridad Social stated that no holiday moves in
 * 2025 or in 2026 (comunicado CP-017-2026 for 31 August), and no law moves
 * any in 2027, so every holiday stays on its date. 2 August, 31 August and 1
 * December are holidays whose pay is not mandatory.
 */
class CostaRicaHolidaysTest {

    @Test
    void mtss2025() {
        assertEquals(List.of(
                d(2025, 1, 1), d(2025, 4, 11), d(2025, 4, 17), d(2025, 4, 18), d(2025, 5, 1), d(2025, 7, 25),
                d(2025, 8, 2), d(2025, 8, 15), d(2025, 8, 31), d(2025, 9, 15), d(2025, 12, 1), d(2025, 12, 25)),
                Observed.datesIn("CR", 2025));
    }

    @Test
    void mtss2026() {
        assertEquals(List.of(
                d(2026, 1, 1), d(2026, 4, 2), d(2026, 4, 3), d(2026, 4, 11), d(2026, 5, 1), d(2026, 7, 25),
                d(2026, 8, 2), d(2026, 8, 15), d(2026, 8, 31), d(2026, 9, 15), d(2026, 12, 1), d(2026, 12, 25)),
                Observed.datesIn("CR", 2026));
    }

    @Test
    void mtss2027() {
        assertEquals(List.of(
                d(2027, 1, 1), d(2027, 3, 25), d(2027, 3, 26), d(2027, 4, 11), d(2027, 5, 1), d(2027, 7, 25),
                d(2027, 8, 2), d(2027, 8, 15), d(2027, 8, 31), d(2027, 9, 15), d(2027, 12, 1), d(2027, 12, 25)),
                Observed.datesIn("CR", 2027));
    }

    @Test
    void holidayOnASundayIsNotMoved() {
        var costaRica = Observed.calendar("CR");

        assertTrue(costaRica.isHoliday(d(2027, 4, 11)));
        assertTrue(costaRica.isBusinessDay(d(2027, 4, 12)));
    }

    @Test
    void abolitionOfTheArmyDayStartsIn2020() {
        var costaRica = Observed.calendar("CR");

        assertFalse(costaRica.isHoliday(d(2019, 12, 1)));
        assertTrue(costaRica.isHoliday(d(2020, 11, 30)));
        assertFalse(costaRica.isHoliday(d(2020, 12, 1)));
        assertTrue(costaRica.isHoliday(d(2023, 12, 1)));
        assertFalse(costaRica.isHoliday(d(2026, 10, 12)));
    }

    // Ley 7619: 12 October was a holiday until Ley 9803 replaced it in 2020,
    // taken on the following Monday when it fell from Tuesday to Friday.
    @Test
    void culturesDayWasAHolidayUntil2019() {
        var costaRica = Observed.calendar("CR");

        assertFalse(costaRica.isHoliday(d(2018, 10, 12)));
        assertTrue(costaRica.isHoliday(d(2018, 10, 15)));
        assertTrue(costaRica.isHoliday(d(2019, 10, 12)));
        assertFalse(costaRica.isHoliday(d(2020, 10, 12)));
    }

    // Ley 8442 (La Gaceta 88, 9 May 2005) moved 11 April, 25 July and 15
    // August to the following Monday. Ley 8604 (October 2007) ended it for
    // 15 August and Ley 8753 (August 2009) for 25 July.
    @Test
    void ley8442MovedHolidaysToMondayFrom2006To2008() {
        assertEquals(List.of(
                d(2006, 1, 1), d(2006, 4, 13), d(2006, 4, 14), d(2006, 4, 17), d(2006, 5, 1), d(2006, 7, 31),
                d(2006, 8, 2), d(2006, 8, 21), d(2006, 9, 15), d(2006, 10, 16), d(2006, 12, 25)),
                Observed.datesIn("CR", 2006));

        var costaRica = Observed.calendar("CR");

        assertTrue(costaRica.isHoliday(d(2008, 4, 14)));
        assertTrue(costaRica.isHoliday(d(2008, 7, 28)));
        assertTrue(costaRica.isHoliday(d(2008, 8, 15)));
        assertTrue(costaRica.isHoliday(d(2005, 4, 11)));
    }

    // The transitorio that Ley 9875 added to art. 148, year by year.
    @Test
    void ley9875MovedHolidaysToMondayFrom2020To2024() {
        assertEquals(List.of(
                d(2020, 1, 1), d(2020, 4, 9), d(2020, 4, 10), d(2020, 4, 11), d(2020, 5, 1), d(2020, 7, 27),
                d(2020, 8, 2), d(2020, 8, 17), d(2020, 9, 14), d(2020, 11, 30), d(2020, 12, 25)),
                Observed.datesIn("CR", 2020));
        assertEquals(List.of(
                d(2021, 1, 1), d(2021, 4, 1), d(2021, 4, 2), d(2021, 4, 11), d(2021, 5, 3), d(2021, 7, 26),
                d(2021, 8, 2), d(2021, 8, 15), d(2021, 9, 13), d(2021, 11, 29), d(2021, 12, 25)),
                Observed.datesIn("CR", 2021));
        assertEquals(List.of(
                d(2023, 1, 1), d(2023, 4, 6), d(2023, 4, 7), d(2023, 4, 10), d(2023, 5, 1), d(2023, 7, 24),
                d(2023, 8, 2), d(2023, 8, 14), d(2023, 9, 3), d(2023, 9, 15), d(2023, 12, 1), d(2023, 12, 25)),
                Observed.datesIn("CR", 2023));
    }

    // Ley 10396 and Ley 10438 left only 11 April in the 2024 move: MTSS
    // releases CP-018-2024, CP-029-2024 and CP-034-2024.
    @Test
    void onlyJuanSantamariaDayMovedIn2024() {
        var costaRica = Observed.calendar("CR");

        assertTrue(costaRica.isHoliday(d(2024, 4, 15)));
        assertFalse(costaRica.isHoliday(d(2024, 4, 11)));
        assertTrue(costaRica.isHoliday(d(2024, 7, 25)));
        assertTrue(costaRica.isHoliday(d(2024, 8, 15)));
    }

    // Ley 10050 took effect on 22 November 2021 and sent the day to the
    // following Sunday in 2022 and 2023: MTSS releases CP-034-2022 and
    // CP-024-2023. CP-040-2024 keeps it on 31 August.
    @Test
    void blackPersonDayStartsIn2022OnTheFollowingSunday() {
        var costaRica = Observed.calendar("CR");

        assertFalse(costaRica.isHoliday(d(2021, 8, 31)));
        assertFalse(costaRica.isHoliday(d(2022, 8, 31)));
        assertTrue(costaRica.isHoliday(d(2022, 9, 4)));
        assertTrue(costaRica.isHoliday(d(2023, 9, 3)));
        assertTrue(costaRica.isHoliday(d(2024, 8, 31)));
    }
}
