package com.securelife;
import com.securelife.model.*; import com.securelife.service.Eligibility;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal; import java.time.LocalDate;
import static com.securelife.model.ClaimStatus.*;
import static org.junit.jupiter.api.Assertions.*;

class ClaimRulesTest {
    private final Policy policy = new Policy(1, "POL-1001", "Aarav", InsuranceType.MOTOR,
            LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), BigDecimal.TEN, new BigDecimal("500000"));
    private void check(String date, String amount) {
        Eligibility.check(policy, LocalDate.parse(date), new BigDecimal(amount), LocalDate.of(2027, 1, 10));
    }
    private void rejected(String date, String amount) {
        assertThrows(IllegalArgumentException.class, () -> check(date, amount));
    }
    @Test void acceptsBoundaries() { assertDoesNotThrow(() -> { check("2026-01-01", "500000.00"); check("2026-12-31", "1"); }); }
    @Test void rejectsBeforeStart() { rejected("2025-12-31", "100"); }
    @Test void rejectsAfterExpiry() { rejected("2027-01-01", "100"); }
    @Test void rejectsOverCoverage() { rejected("2026-05-01", "500000.01"); }
    @Test void rejectsZero() { rejected("2026-05-01", "0"); }
    @Test void allowsValidTransition() { assertTrue(UNDER_REVIEW.canMoveTo(APPROVED)); }
    @Test void blocksSkippingReview() { assertFalse(SUBMITTED.canMoveTo(SETTLED)); }
    @Test void terminalStates() {
        for (var s : ClaimStatus.values()) { assertFalse(REJECTED.canMoveTo(s)); assertFalse(SETTLED.canMoveTo(s)); }
    }
}
