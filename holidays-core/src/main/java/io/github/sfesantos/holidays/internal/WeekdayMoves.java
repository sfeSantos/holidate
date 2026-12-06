package io.github.sfesantos.holidays.internal;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import io.github.sfesantos.holidays.ObservanceContext;
import io.github.sfesantos.holidays.ObservanceRule;

/**
 * An observance that moves a holiday by a number of days chosen by the
 * weekday it falls on. A weekday with no entry stays. The day a move lands
 * on must stay too, so the rule settles in one step.
 */
public record WeekdayMoves(Map<DayOfWeek, Integer> moves) implements ObservanceRule {

    private static final int DAYS_IN_WEEK = 7;

    public WeekdayMoves {
        Objects.requireNonNull(moves, "moves must not be null");

        if (moves.isEmpty()) {
            throw new IllegalArgumentException("a weekday observance needs at least one move");
        }

        var copy = new EnumMap<DayOfWeek, Integer>(DayOfWeek.class);
        moves.forEach((day, move) -> copy.put(
                Objects.requireNonNull(day, "weekday must not be null"),
                Objects.requireNonNull(move, "move must not be null")));

        for (var entry : copy.entrySet()) {
            check(entry.getKey(), entry.getValue(), copy);
        }

        moves = Collections.unmodifiableMap(copy);
    }

    private static void check(DayOfWeek day, int move, Map<DayOfWeek, Integer> moves) {
        if (move == 0 || move <= -DAYS_IN_WEEK || move >= DAYS_IN_WEEK) {
            throw new IllegalArgumentException(
                    "the move for " + day + " must be between -6 and 6 and not 0 but is " + move);
        }

        var target = day.plus(move);

        if (moves.containsKey(target)) {
            throw new IllegalArgumentException(
                    day + " moves to a " + target + ", which has a move of its own; the day a move lands on must stay");
        }
    }

    @Override
    public LocalDate observe(LocalDate date, ObservanceContext context) {
        var move = moves.get(date.getDayOfWeek());

        return move == null ? date : date.plusDays(move);
    }
}
