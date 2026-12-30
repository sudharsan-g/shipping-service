package com.shopflow.shipping;

import java.util.Set;

/** Metro cities get faster delivery and express; everywhere else is the rest of India. */
public enum Zone {
    METRO,
    REST_OF_INDIA;

    /** PIN code prefixes of Delhi, Mumbai, Bengaluru, Chennai, Kolkata and Hyderabad. */
    private static final Set<String> METRO_PREFIXES = Set.of("110", "400", "560", "600", "700", "500");

    static Zone of(String pincode) {
        return METRO_PREFIXES.contains(pincode.substring(0, 3)) ? METRO : REST_OF_INDIA;
    }
}
