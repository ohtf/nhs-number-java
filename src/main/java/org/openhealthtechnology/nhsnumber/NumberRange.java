// SPDX-FileCopyrightText: 2026 Open Health Technology Foundation contributors
// SPDX-License-Identifier: MIT

package org.openhealthtechnology.nhsnumber;

import java.util.Optional;

/** Inclusive numeric bands from the OHTF validation contract. */
public enum NumberRange {
    UNALLOCATED_1(10, 99_999_999, Region.UNALLOCATED),
    SCOTLAND(100_000_000, 3_112_999_999L, Region.SCOTLAND),
    UNALLOCATED_2(3_113_000_000L, 3_199_999_999L, Region.UNALLOCATED),
    NORTHERN_IRELAND(3_200_000_000L, 3_999_999_999L, Region.NORTHERN_IRELAND),
    ENGLAND_WALES_IOM_1(4_000_000_000L, 4_999_999_999L, Region.ENGLAND_WALES_IOM),
    RESERVED(5_000_000_000L, 5_999_999_999L, Region.RESERVED),
    ENGLAND_WALES_IOM_2(6_000_000_000L, 7_999_999_999L, Region.ENGLAND_WALES_IOM),
    EIRE(8_000_000_000L, 8_599_999_999L, Region.EIRE),
    UNALLOCATED_3(8_600_000_000L, 8_999_999_999L, Region.UNALLOCATED),
    SYNTHETIC(9_000_000_000L, 9_999_999_999L, Region.SYNTHETIC),
    FULL(UNALLOCATED_1.start, SYNTHETIC.end, null);

    private static final NumberRange[] BANDS = values();

    private final long start;
    private final long end;
    private final Region region;

    NumberRange(long start, long end, Region region) {
        this.start = start;
        this.end = end;
        this.region = region;
    }

    public long start() {
        return start;
    }

    public long end() {
        return end;
    }

    /** The associated region, or empty for the full range. */
    public Optional<Region> region() {
        return Optional.ofNullable(region);
    }

    public boolean contains(long number) {
        return start <= number && number <= end;
    }

    static Region classify(long number) {
        for (NumberRange band : BANDS) {
            if (band.region != null && band.contains(number)) {
                return band.region;
            }
        }
        return null;
    }
}
