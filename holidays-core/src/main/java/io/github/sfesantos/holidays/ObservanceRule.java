package io.github.sfesantos.holidays;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;
import java.util.function.UnaryOperator;

import io.github.sfesantos.holidays.internal.ObservanceNames;
import io.github.sfesantos.holidays.internal.WeekdayMoves;

/**
 * Moves a holiday off a day on which it is not observed. A rule performs one
 * step; the calendar repeats it until the date stops moving, at most seven
 * times, so a rule only has to be idempotent on a date it accepts. A rule
 * that {@link #keepsOriginal() keeps the original} leaves the holiday on its
 * date and adds the day it would have moved to.
 */
@FunctionalInterface
public interface ObservanceRule {

    LocalDate observe(LocalDate date, ObservanceContext context);

    /**
     * Whether a holiday on a weekend stays a holiday there, with the date this rule gives as a second
     * occurrence. A holiday on a weekday is left alone.
     */
    default boolean keepsOriginal() {
        return false;
    }

    static ObservanceRule none() {
        return Observances.NONE;
    }

    /** Marks a holiday as using the rule of the layer or calendar it belongs to. */
    static ObservanceRule inherit() {
        return Observances.INHERIT;
    }

    static ObservanceRule sundayToMonday() {
        return Observances.SUNDAY_TO_MONDAY;
    }

    /** Saturday or Sunday move forward to the next free weekday, as do collisions with other holidays. */
    static ObservanceRule weekendToMonday() {
        return Observances.WEEKEND_TO_MONDAY;
    }

    /** Saturday or Sunday stay a holiday and the next free weekday becomes one as well. */
    static ObservanceRule weekendAddsMonday() {
        return Observances.WEEKEND_ADDS_MONDAY;
    }

    /** United States federal model: Saturday back to Friday, Sunday forward to Monday. */
    static ObservanceRule saturdayToFridaySundayToMonday() {
        return Observances.SATURDAY_TO_FRIDAY_SUNDAY_TO_MONDAY;
    }

    /** Closest day that is neither weekend nor another holiday; on a tie the earlier day wins. */
    static ObservanceRule nearestWeekday() {
        return Observances.NEAREST_WEEKDAY;
    }

    /** Sunday back to the Saturday before; every other day stays. */
    static ObservanceRule sundayToSaturday() {
        return Observances.SUNDAY_TO_SATURDAY;
    }

    /**
     * Moves a holiday by the number of days given for the weekday it falls on, negative for earlier. A weekday
     * with no entry stays. Argentina's movable holidays are
     * {@code byWeekday(Map.of(TUESDAY, -1, WEDNESDAY, -2, THURSDAY, 4, FRIDAY, 3))}. The rule looks at the weekday
     * only, not at other holidays, and the calendar applies it once instead of repeating it. Two rules with the
     * same moves are equal.
     */
    static ObservanceRule byWeekday(Map<DayOfWeek, Integer> moves) {
        return new WeekdayMoves(moves);
    }

    /** The built-in rule with that data name, such as {@code SUNDAY_TO_MONDAY}; the names are the ones data files use. */
    static ObservanceRule named(String name) {
        Objects.requireNonNull(name, "name must not be null");

        return ObservanceNames.parse(name)
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown observance \"" + name + "\"; expected one of " + ObservanceNames.names()));
    }

    static ObservanceRule custom(UnaryOperator<LocalDate> adjuster) {
        Objects.requireNonNull(adjuster, "adjuster must not be null");

        return (date, context) -> adjuster.apply(date);
    }
}

final class Observances {

    static final ObservanceRule NONE = (date, context) -> date;

    static final ObservanceRule INHERIT = (date, context) -> {
        throw new UnsupportedOperationException("inherit() must be resolved against the owning layer or calendar");
    };

    static final ObservanceRule SUNDAY_TO_MONDAY = (date, context) ->
            date.getDayOfWeek() == DayOfWeek.SUNDAY ? date.plusDays(1) : date;

    static final ObservanceRule WEEKEND_TO_MONDAY = (date, context) ->
            context.isNonWorking(date) ? date.plusDays(1) : date;

    static final ObservanceRule WEEKEND_ADDS_MONDAY = new ObservanceRule() {

        @Override
        public LocalDate observe(LocalDate date, ObservanceContext context) {
            return WEEKEND_TO_MONDAY.observe(date, context);
        }

        @Override
        public boolean keepsOriginal() {
            return true;
        }
    };

    static final ObservanceRule SATURDAY_TO_FRIDAY_SUNDAY_TO_MONDAY = (date, context) ->
            switch (date.getDayOfWeek()) {
                case SATURDAY -> date.minusDays(1);
                case SUNDAY -> date.plusDays(1);
                default -> date;
            };

    static final ObservanceRule NEAREST_WEEKDAY = Observances::nearestWeekday;

    static final ObservanceRule SUNDAY_TO_SATURDAY = new WeekdayMoves(Map.of(DayOfWeek.SUNDAY, -1));

    private Observances() {}

    private static LocalDate nearestWeekday(LocalDate date, ObservanceContext context) {
        if (!context.isNonWorking(date)) {
            return date;
        }

        for (int distance = 1; distance <= 7; distance++) {
            var earlier = date.minusDays(distance);

            if (!context.isNonWorking(earlier)) {
                return earlier;
            }

            var later = date.plusDays(distance);

            if (!context.isNonWorking(later)) {
                return later;
            }
        }

        return date;
    }
}
