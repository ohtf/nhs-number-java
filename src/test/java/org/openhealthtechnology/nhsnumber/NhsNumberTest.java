// SPDX-FileCopyrightText: 2026 Open Health Technology Foundation contributors
// SPDX-License-Identifier: MIT

package org.openhealthtechnology.nhsnumber;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

final class NhsNumberTest {
    @Test
    void handlesNullAndOutOfRangeValues() {
        assertTrue(NhsNumber.standardiseFormat(null).isEmpty());
        assertTrue(NhsNumber.calculateChecksum(null).isEmpty());
        assertTrue(NhsNumber.calculateChecksumMod10(null).isEmpty());
        assertTrue(NhsNumber.regionOf(null).isEmpty());
        assertFalse(NhsNumber.isValid(null));
        assertFalse(NhsNumber.isValid("9876543210", null));
        assertFalse(NhsNumber.isValid(9_876_543_210L, null));
        assertTrue(NhsNumber.standardiseFormat(Long.MIN_VALUE).isEmpty());
        assertTrue(NhsNumber.standardiseFormat(Long.MAX_VALUE).isEmpty());
        assertFalse(NhsNumber.isValid(Long.MAX_VALUE));
    }

    @Test
    void rejectsUnexpectedCharactersInsteadOfRemovingThem() {
        for (String value : new String[] {"９８７６５４３２１０", "987  654 3210", "987\u00a0654\u00a03210",
                "987.654.3210", "987654321\u0000", "987" + " ".repeat(100_000) + "6543210"}) {
            assertTrue(NhsNumber.standardiseFormat(value).isEmpty());
            assertFalse(NhsNumber.isValid(value));
        }
        assertEquals(Optional.of("9876543210"), NhsNumber.standardiseFormat("\u00a0987-654-3210\u0085"));
        assertTrue(NhsNumber.calculateChecksum("987654321\n").isEmpty());
        assertTrue(NhsNumber.calculateChecksumMod10("９８７６５４３２１").isEmpty());
    }

    @Test
    void classifiesInclusiveBoundsSeparatelyFromValidity() {
        long next = NumberRange.FULL.start();
        for (NumberRange range : NumberRange.values()) {
            if (range == NumberRange.FULL) {
                continue;
            }
            assertEquals(next, range.start());
            assertTrue(range.contains(range.start()));
            assertTrue(range.contains(range.end()));
            assertFalse(range.contains(range.start() - 1));
            assertFalse(range.contains(range.end() + 1));
            assertEquals(range.region(), NhsNumber.regionOf(range.start()));
            assertEquals(range.region(), NhsNumber.regionOf(range.end()));
            next = range.end() + 1;
        }
        assertEquals(NumberRange.FULL.end() + 1, next);
        assertTrue(NhsNumber.regionOf(NumberRange.FULL.start() - 1).isEmpty());
        assertTrue(NhsNumber.regionOf(NumberRange.FULL.end() + 1).isEmpty());
        assertEquals(Optional.of(Region.SYNTHETIC), NhsNumber.regionOf("9876543211"));
        assertFalse(NhsNumber.isValid("9876543211"));
    }

    @Test
    void noRegionConstraintIsDifferentFromRequiringAnUnallocatedRegion() {
        assertTrue(NhsNumber.isValid(0L));
        assertTrue(NhsNumber.regionOf(0L).isEmpty());
        assertFalse(NhsNumber.isValid(0L, new ValidationOptions(Region.UNALLOCATED, true)));
    }
}
