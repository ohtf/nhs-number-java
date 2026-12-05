// SPDX-FileCopyrightText: 2026 Open Health Technology Foundation contributors
// SPDX-License-Identifier: MIT

package org.openhealthtechnology.nhsnumber;

/** @param forRegion required region, or null to allow any region
 *  @param checkMod10 whether to accept the alternative Modulus 10 digit for Scottish CHI
 */
public record ValidationOptions(Region forRegion, boolean checkMod10) {
    public static final ValidationOptions DEFAULT = new ValidationOptions(null, true);
}
