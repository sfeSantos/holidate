package io.github.sfesantos.holidays.data;

import io.github.sfesantos.holidays.Layer;

/**
 * The layer of {@code NL.json} as a Java constant: the official holidays the
 * Rijksoverheid lists. Koningsdag is on the Saturday before when its date is a
 * Sunday; those years are written out as dates up to 2042, so 2053 is the
 * first year the layer is a day late.
 */
public final class Netherlands {

    public static final Layer NATIONAL = BundledDataProvider.require("NL");

    private Netherlands() {}
}
