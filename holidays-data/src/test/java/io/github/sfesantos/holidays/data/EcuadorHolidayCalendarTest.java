package io.github.sfesantos.holidays.data;

import static io.github.sfesantos.holidays.data.Observed.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Ecuador's national days of rest under article 65 of the Código del Trabajo
 * as reformed by the Ley Orgánica Reformatoria of 2016 (Registro Oficial
 * Suplemento 906), with the dates of the government's "Calendario de
 * Feriados Nacionales 2025 - 2030". A holiday on Tuesday is taken on the
 * Monday before, one on Wednesday or Thursday on the Friday after, Saturday
 * on Friday and Sunday on Monday; 1 January, 25 December and Carnival
 * Tuesday never move, and 2 and 3 November move as a pair. The pack writes
 * the moves as tables by weekday. The pair is two tables, one for each day,
 * read off the seven weekdays the calendars from 2017 to 2030 cover.
 *
 * <p>The reform is in force since 20 December 2016. Before it the nine days
 * of article 65 stayed on their date and Carnival was a recoverable rest
 * day set by decree. From Christmas 2016 to New Year 2023 a 25 December or
 * 1 January on a weekend was moved like the others; the calendar for 2025
 * to 2030 leaves both on their date.
 *
 * <p>The lists also hold the days on which the President suspended work
 * nationwide without recovery: Decretos Ejecutivos 474 and 172 for 2025,
 * and 249, 354, 431 and 507 for 2026.
 */
class EcuadorHolidayCalendarTest {

    @Test
    void calendar2025() {
        assertEquals(List.of(
                d(2025, 1, 1), d(2025, 1, 2), d(2025, 1, 3), d(2025, 3, 3), d(2025, 3, 4), d(2025, 4, 18),
                d(2025, 5, 2), d(2025, 5, 23), d(2025, 8, 11), d(2025, 10, 9), d(2025, 10, 10), d(2025, 11, 3),
                d(2025, 11, 4), d(2025, 12, 25)),
                Observed.datesIn("EC", 2025));
    }

    @Test
    void calendar2026() {
        assertEquals(List.of(
                d(2026, 1, 1), d(2026, 1, 2), d(2026, 2, 16), d(2026, 2, 17), d(2026, 4, 3), d(2026, 4, 30),
                d(2026, 5, 1), d(2026, 5, 25), d(2026, 6, 26), d(2026, 8, 10), d(2026, 10, 9), d(2026, 11, 2),
                d(2026, 11, 3), d(2026, 11, 20), d(2026, 12, 25)),
                Observed.datesIn("EC", 2026));
    }

    @Test
    void calendar2027() {
        assertEquals(List.of(
                d(2027, 1, 1), d(2027, 2, 8), d(2027, 2, 9), d(2027, 3, 26), d(2027, 4, 30), d(2027, 5, 24),
                d(2027, 8, 9), d(2027, 10, 8), d(2027, 11, 1), d(2027, 11, 2), d(2027, 12, 25)),
                Observed.datesIn("EC", 2027));
    }

    @Test
    void midweekHolidayMovesToFridayOrMonday() {
        var ecuador = Observed.calendar("EC");

        assertFalse(ecuador.isHoliday(d(2025, 5, 1)));
        assertTrue(ecuador.isHoliday(d(2025, 5, 2)));
        assertFalse(ecuador.isHoliday(d(2027, 8, 10)));
        assertTrue(ecuador.isHoliday(d(2027, 8, 9)));
    }

    @Test
    void novemberPairMovesTogether() {
        var ecuador = Observed.calendar("EC");

        assertFalse(ecuador.isHoliday(d(2025, 11, 2)));
        assertEquals("Día de los Difuntos", ecuador.holidayOn(d(2025, 11, 4)).orElseThrow().name());
        assertEquals("Independencia de Cuenca", ecuador.holidayOn(d(2027, 11, 1)).orElseThrow().name());
        assertFalse(ecuador.isHoliday(d(2027, 11, 3)));
    }

    @Test
    void weekendHolidayMovesToTheNearestWeekday() {
        var ecuador = Observed.calendar("EC");
        var pichincha = ecuador.holidayOn(d(2026, 5, 25)).orElseThrow();

        assertEquals(d(2026, 5, 24), pichincha.original());
        assertTrue(ecuador.isHoliday(d(2027, 4, 30)));
        assertFalse(ecuador.isBusinessDay(d(2027, 10, 8)));
    }

    @Test
    void christmasStaysOnASaturday() {
        var ecuador = Observed.calendar("EC");

        assertTrue(ecuador.isHoliday(d(2027, 12, 25)));
        assertTrue(ecuador.isBusinessDay(d(2027, 12, 24)));
    }

    // El Universo, "Qué días serán feriados en Ecuador en 2017", updated 21 December 2016.
    @Test
    void calendar2017() {
        assertEquals(List.of(
                d(2017, 1, 2), d(2017, 2, 27), d(2017, 2, 28), d(2017, 4, 14), d(2017, 5, 1), d(2017, 5, 26),
                d(2017, 8, 11), d(2017, 10, 9), d(2017, 11, 2), d(2017, 11, 3), d(2017, 12, 25)),
                Observed.datesIn("EC", 2017));
    }

    // El Universo, "Feriados de Ecuador en 2019", updated 1 October 2019.
    @Test
    void calendar2019() {
        assertEquals(List.of(
                d(2019, 1, 1), d(2019, 3, 4), d(2019, 3, 5), d(2019, 4, 19), d(2019, 5, 3), d(2019, 5, 24),
                d(2019, 8, 9), d(2019, 10, 11), d(2019, 11, 1), d(2019, 11, 4), d(2019, 12, 25)),
                Observed.datesIn("EC", 2019));
    }

    // Lexis, "Feriados nacionales en 2024", from the Ministerio de Turismo calendar for 2023 to 2025.
    @Test
    void calendar2024() {
        assertEquals(List.of(
                d(2024, 1, 1), d(2024, 2, 12), d(2024, 2, 13), d(2024, 3, 29), d(2024, 5, 3), d(2024, 5, 24),
                d(2024, 8, 9), d(2024, 10, 11), d(2024, 11, 1), d(2024, 11, 4), d(2024, 12, 25)),
                Observed.datesIn("EC", 2024));
    }

    // The 2029 sheet of the calendar for 2025 to 2030 prints "lunes 9 de octubre" for the Monday, which is the 8th.
    @Test
    void calendar2029() {
        assertEquals(List.of(
                d(2029, 1, 1), d(2029, 2, 12), d(2029, 2, 13), d(2029, 3, 30), d(2029, 4, 30), d(2029, 5, 25),
                d(2029, 8, 10), d(2029, 10, 8), d(2029, 11, 1), d(2029, 11, 2), d(2029, 12, 25)),
                Observed.datesIn("EC", 2029));
    }

    // Before Registro Oficial Suplemento 906 of 20 December 2016 article 65 moved nothing and had no Carnival.
    @Test
    void beforeTheReformNothingMovesAndCarnivalIsNotAHoliday() {
        var ecuador = Observed.calendar("EC");

        assertEquals(List.of(
                d(2015, 1, 1), d(2015, 4, 3), d(2015, 5, 1), d(2015, 5, 24), d(2015, 8, 10), d(2015, 10, 9),
                d(2015, 11, 2), d(2015, 11, 3), d(2015, 12, 25)),
                Observed.datesIn("EC", 2015));
        assertFalse(ecuador.isHoliday(d(2016, 2, 8)));
        assertFalse(ecuador.isHoliday(d(2016, 2, 9)));
    }

    // Asamblea Nacional, 13 December 2016, and the Ministerio de Turismo calendars for 2021 to 2023.
    @Test
    void christmasAndNewYearOnAWeekendMovedUntil2023() {
        var ecuador = Observed.calendar("EC");

        assertTrue(ecuador.isHoliday(d(2016, 12, 26)));
        assertTrue(ecuador.isHoliday(d(2021, 12, 24)));
        assertTrue(ecuador.isHoliday(d(2021, 12, 31)));
        assertFalse(ecuador.isHoliday(d(2022, 1, 1)));
        assertTrue(ecuador.isHoliday(d(2022, 12, 26)));
        assertTrue(ecuador.isHoliday(d(2023, 1, 2)));
        assertTrue(ecuador.isHoliday(d(2028, 1, 1)));
        assertTrue(ecuador.isBusinessDay(d(2027, 12, 31)));
    }

    // Presidential decree of 26 April 2018: the holiday stays on 1 May and 30 April is a recoverable bridge.
    @Test
    void labourDay2018StaysOnItsTuesday() {
        var ecuador = Observed.calendar("EC");

        assertTrue(ecuador.isHoliday(d(2018, 5, 1)));
        assertFalse(ecuador.isHoliday(d(2018, 4, 30)));
    }

    // 2018: Thursday 1 and Friday 2. 2021: Monday 1 and Tuesday 2, Decreto 222 added a recoverable 3. 2022: Thursday 3 and Friday 4.
    @Test
    void novemberPairBefore2025() {
        var ecuador = Observed.calendar("EC");

        assertTrue(ecuador.isHoliday(d(2018, 11, 1)));
        assertTrue(ecuador.isHoliday(d(2018, 11, 2)));
        assertFalse(ecuador.isHoliday(d(2018, 11, 3)));
        assertTrue(ecuador.isHoliday(d(2021, 11, 1)));
        assertTrue(ecuador.isHoliday(d(2021, 11, 2)));
        assertFalse(ecuador.isHoliday(d(2021, 11, 3)));
        assertFalse(ecuador.isHoliday(d(2022, 11, 2)));
        assertTrue(ecuador.isHoliday(d(2022, 11, 3)));
        assertTrue(ecuador.isHoliday(d(2022, 11, 4)));
    }

    @Test
    void aMovedHolidayKeepsTheDateOfArticle65() {
        var ecuador = Observed.calendar("EC");
        var labourDay = ecuador.holidayOn(d(2025, 5, 2)).orElseThrow();

        assertEquals(d(2025, 5, 1), labourDay.original());
        assertTrue(labourDay.isMoved());
        assertEquals(d(2025, 11, 2), ecuador.holidayOn(d(2025, 11, 4)).orElseThrow().original());
        assertEquals(d(2027, 11, 3), ecuador.holidayOn(d(2027, 11, 1)).orElseThrow().original());
    }

    // 2031 is the first year past the government calendar; 2 November is a Sunday as in 2025
    @Test
    void theTablesHoldPastThePublishedCalendar() {
        var ecuador = Observed.calendar("EC");

        assertTrue(ecuador.isHoliday(d(2031, 5, 2)));
        assertTrue(ecuador.isBusinessDay(d(2031, 5, 1)));
        assertTrue(ecuador.isHoliday(d(2031, 11, 3)));
        assertTrue(ecuador.isHoliday(d(2031, 11, 4)));
        assertTrue(ecuador.isHoliday(d(2035, 11, 1)));
        assertTrue(ecuador.isHoliday(d(2035, 11, 2)));
        assertTrue(ecuador.isBusinessDay(d(2018, 4, 30)));
        assertTrue(ecuador.isHoliday(d(2018, 5, 1)));
    }
}
