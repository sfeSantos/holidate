package io.github.sfesantos.holidays.data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.TreeMap;

import io.github.sfesantos.holidays.HolidayCalendar;
import io.github.sfesantos.holidays.HolidayOccurrence;
import io.github.sfesantos.holidays.HolidayType;

/**
 * Compares the observed dates of a calendar with the reference dates, year
 * by year. Only dates are compared, and only public and bank holidays. The
 * reference keeps a weekend holiday next to its substitute day, so a
 * reference date that is the original date of a holiday the calendar moved
 * is not a difference.
 */
final class CrossCheck {

    enum Side {

        PACK("only in the pack"),
        REFERENCE("only in the reference");

        private final String label;

        Side(String label) {
            this.label = label;
        }
    }

    record Difference(String layer, LocalDate date, Side side, String name) {

        @Override
        public String toString() {
            return layer + " " + date + " " + side.label + " (" + name + ")";
        }
    }

    /** A holiday at the edge of the compared years can be observed just outside them. */
    private static final int EDGE_DAYS = 7;

    private CrossCheck() {}

    static List<Difference> compare(String layer, HolidayCalendar calendar, ReferenceDates reference) {
        var years = reference.years();

        if (years.isEmpty()) {
            return List.of();
        }

        var start = LocalDate.of(Collections.min(years), 1, 1);
        var end = LocalDate.of(Collections.max(years) + 1, 1, 1);
        var observed = new TreeMap<LocalDate, String>();
        var movedFrom = new HashSet<LocalDate>();

        for (var occurrence : calendar.holidaysBetween(start.minusDays(EDGE_DAYS), end.plusDays(EDGE_DAYS))) {
            if (!isCompared(occurrence)) {
                continue;
            }

            observed.putIfAbsent(occurrence.observed(), occurrence.name());

            if (occurrence.isMoved()) {
                movedFrom.add(occurrence.original());
            }
        }

        var expected = reference.names();
        var differences = new ArrayList<Difference>();

        observed.forEach((date, name) -> {
            if (years.contains(date.getYear()) && !expected.containsKey(date)) {
                differences.add(new Difference(layer, date, Side.PACK, name));
            }
        });
        expected.forEach((date, name) -> {
            if (!observed.containsKey(date) && !movedFrom.contains(date)) {
                differences.add(new Difference(layer, date, Side.REFERENCE, name));
            }
        });
        differences.sort(Comparator.comparing(Difference::date));

        return differences;
    }

    private static boolean isCompared(HolidayOccurrence occurrence) {
        return occurrence.type() == HolidayType.PUBLIC || occurrence.type() == HolidayType.BANK;
    }
}
