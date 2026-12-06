package io.github.sfesantos.holidays.benchmarks;

import java.time.DayOfWeek;
import java.time.Year;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import io.github.sfesantos.holidays.HolidayCalendar;
import io.github.sfesantos.holidays.Layer;
import io.github.sfesantos.holidays.ObservanceRule;
import io.github.sfesantos.holidays.data.Spain;

/**
 * The cold path: what a query pays the first time it touches a year.
 * Target: under 50 µs for a calendar of about twenty
 * holidays. A fresh calendar per invocation keeps the cache empty; the
 * builder runs outside the measured region.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Fork(1)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class IndexBenchmark {

    HolidayCalendar fresh;

    @Setup(Level.Invocation)
    public void freshCalendar() {
        fresh = HolidayCalendar.builder()
                .layers(Spain.NATIONAL, Spain.ANDALUCIA, Spain.MALAGA)
                .build();
    }

    /** The same calendar under a rule that keeps weekend holidays and adds a weekday for each. */
    @State(Scope.Thread)
    public static class KeepingCalendar {

        private static final Layer KEEPING = Layer.named("keeping")
                .observance(ObservanceRule.weekendAddsMonday())
                .build();

        HolidayCalendar calendar;

        @Setup(Level.Invocation)
        public void build() {
            calendar = HolidayCalendar.builder()
                    .layers(Spain.NATIONAL, Spain.ANDALUCIA, Spain.MALAGA, KEEPING)
                    .build();
        }
    }

    /** The same calendar with every holiday under a table of moves by weekday. */
    @State(Scope.Thread)
    public static class WeekdayTableCalendar {

        private static final Layer MOVING = Layer.named("moving")
                .observance(ObservanceRule.byWeekday(Map.of(
                        DayOfWeek.TUESDAY, -1, DayOfWeek.WEDNESDAY, -2, DayOfWeek.THURSDAY, 4, DayOfWeek.FRIDAY, 3)))
                .build();

        HolidayCalendar calendar;

        @Setup(Level.Invocation)
        public void build() {
            calendar = HolidayCalendar.builder()
                    .layers(Spain.NATIONAL, Spain.ANDALUCIA, Spain.MALAGA, MOVING)
                    .build();
        }
    }

    @Benchmark
    public HolidayCalendar buildIndexForOneYearUnderAWeekdayTable(WeekdayTableCalendar moving) {
        moving.calendar.warmUp(Year.of(2026), Year.of(2026));

        return moving.calendar;
    }

    @Benchmark
    public HolidayCalendar buildIndexForOneYearKeepingWeekendDates(KeepingCalendar keeping) {
        keeping.calendar.warmUp(Year.of(2026), Year.of(2026));

        return keeping.calendar;
    }

    @Benchmark
    public HolidayCalendar buildIndexForOneYear() {
        fresh.warmUp(Year.of(2026), Year.of(2026));

        return fresh;
    }

    @Benchmark
    public HolidayCalendar buildCalendar() {
        return HolidayCalendar.builder()
                .layers(Spain.NATIONAL, Spain.ANDALUCIA, Spain.MALAGA)
                .build();
    }
}
