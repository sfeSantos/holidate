package io.github.sfesantos.holidays.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * The public holidays python-holidays lists for one country, read from
 * {@code reference/<country>.csv}. The files are written by
 * {@code src/test/python/export_reference.py}; {@code years} are the ones the
 * library supports for that country.
 */
record ReferenceDates(String country, Set<Integer> years, SortedMap<LocalDate, String> names) {

    private static final String YEARS = "# years ";

    static ReferenceDates load(String country) {
        var resource = "/reference/" + country + ".csv";
        var stream = ReferenceDates.class.getResourceAsStream(resource);

        if (stream == null) {
            throw new IllegalStateException("no reference dates for " + country
                    + "; run holidays-data/src/test/python/export_reference.py");
        }

        try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return parse(country, reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static ReferenceDates parse(String country, BufferedReader reader) throws IOException {
        var years = new TreeSet<Integer>();
        var names = new TreeMap<LocalDate, String>();
        String line;

        while ((line = reader.readLine()) != null) {
            if (line.startsWith(YEARS)) {
                Arrays.stream(line.substring(YEARS.length()).split(","))
                        .map(Integer::valueOf)
                        .forEach(years::add);
            } else if (!line.isBlank() && !line.startsWith("#")) {
                var columns = line.split(",", 3);
                names.put(LocalDate.parse(columns[0]), columns[2]);
            }
        }

        return new ReferenceDates(country, years, names);
    }
}
