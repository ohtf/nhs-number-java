// SPDX-FileCopyrightText: 2026 Open Health Technology Foundation contributors
// SPDX-License-Identifier: MIT

package org.openhealthtechnology.nhsnumber;

/** A classification by number range, independent of checksum or issuance. */
public enum Region {
    UNALLOCATED,
    SCOTLAND,
    NORTHERN_IRELAND,
    ENGLAND_WALES_IOM,
    RESERVED,
    EIRE,
    SYNTHETIC
}
