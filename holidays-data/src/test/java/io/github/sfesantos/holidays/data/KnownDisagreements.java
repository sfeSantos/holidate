package io.github.sfesantos.holidays.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.MonthDay;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import io.github.sfesantos.holidays.data.CrossCheck.Difference;
import io.github.sfesantos.holidays.data.CrossCheck.Side;

/**
 * The reviewed differences between the packs and the reference, one per
 * line of {@code reference/known-disagreements.txt}:
 *
 * <pre>
 * layer | side | years | day | reason
 * GB | reference | 2002 | 06-03 | one-off holiday for the Golden Jubilee
 * </pre>
 *
 * {@code side} is the one that has the date, {@code pack} or
 * {@code reference}. {@code years} is one year or a range such as
 * {@code 2000..2011}. {@code day} is a month and day, {@code *} for any day,
 * or text the holiday name on that side contains.
 */
final class KnownDisagreements {

    record Entry(String layer, Side side, int firstYear, int lastYear, String day, String reason) {

        private static final Pattern MONTH_DAY = Pattern.compile("\\d\\d-\\d\\d");

        boolean explains(Difference difference) {
            var year = difference.date().getYear();

            return layer.equals(difference.layer())
                    && side == difference.side()
                    && year >= firstYear
                    && year <= lastYear
                    && matchesDay(difference);
        }

        private boolean matchesDay(Difference difference) {
            if (day.equals("*")) {
                return true;
            }

            if (MONTH_DAY.matcher(day).matches()) {
                return MonthDay.parse("--" + day).equals(MonthDay.from(difference.date()));
            }

            return difference.name().contains(day);
        }

        @Override
        public String toString() {
            var years = firstYear == lastYear ? String.valueOf(firstYear) : firstYear + ".." + lastYear;

            return String.join(" | ", layer, side.name().toLowerCase(Locale.ROOT), years, day, reason);
        }
    }

    private final List<Entry> entries;

    private KnownDisagreements(List<Entry> entries) {
        this.entries = List.copyOf(entries);
    }

    static KnownDisagreements load() {
        var stream = KnownDisagreements.class.getResourceAsStream("/reference/known-disagreements.txt");

        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return parse(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static KnownDisagreements parse(Reader source) throws IOException {
        var entries = new ArrayList<Entry>();
        var reader = new BufferedReader(source);
        var number = 0;
        String line;

        while ((line = reader.readLine()) != null) {
            number++;

            if (!line.isBlank() && !line.startsWith("#")) {
                entries.add(entry(line, number));
            }
        }

        return new KnownDisagreements(entries);
    }

    private static Entry entry(String line, int number) {
        var columns = line.split("\\|", 5);

        if (columns.length != 5 || columns[4].isBlank()) {
            throw new IllegalArgumentException("known-disagreements.txt line " + number
                    + ": expected layer | side | years | day | reason");
        }

        var years = columns[2].strip().split("\\.\\.");
        var firstYear = Integer.parseInt(years[0]);
        var lastYear = Integer.parseInt(years[years.length - 1]);
        var side = Side.valueOf(columns[1].strip().toUpperCase(Locale.ROOT));

        return new Entry(columns[0].strip(), side, firstYear, lastYear, columns[3].strip(), columns[4].strip());
    }

    /** The differences no entry explains. */
    List<Difference> unexplained(List<Difference> differences) {
        return differences.stream()
                .filter(difference -> entries.stream()
                        .noneMatch(entry -> entry.explains(difference)))
                .toList();
    }

    /** The entries of a layer that explain none of its differences, so the list cannot go stale. */
    List<Entry> unused(String layer, List<Difference> differences) {
        return entries.stream()
                .filter(entry -> entry.layer().equals(layer))
                .filter(entry -> differences.stream()
                        .noneMatch(entry::explains))
                .toList();
    }
}
