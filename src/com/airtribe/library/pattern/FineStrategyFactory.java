
package com.airtribe.library.pattern;

import com.airtribe.library.model.Patron;
import java.math.BigDecimal;

public final class FineStrategyFactory {
    private FineStrategyFactory() { }

    public static FineStrategy forMembership(Patron.MembershipType type) {
        BigDecimal dailyRate = (type == Patron.MembershipType.STUDENT)
                ? new BigDecimal("1.00")
                : new BigDecimal("2.00");
        return days -> days <= 0 ? BigDecimal.ZERO : dailyRate.multiply(BigDecimal.valueOf(days));
    }
}
