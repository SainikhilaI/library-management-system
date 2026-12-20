
package com.airtribe.library.pattern;

import java.math.BigDecimal;

@FunctionalInterface
public interface FineStrategy {
    BigDecimal calculate(long overdueDays);
}

