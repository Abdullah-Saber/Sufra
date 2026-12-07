
package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator =
            new DeliveryFeeCalculator();

    // Issue #1: EGP 300.00 must qualify for free delivery.
    @Test
    void shouldApplyFreeDeliveryAtExactly300EGP() {
        long fee = calculator.feeFor(30_000L, 9);

        assertEquals(0L, fee);
    }

    @Test
    void shouldApplyFreeDeliveryAbove300EGP() {
        long fee = calculator.feeFor(30_001L, 9);

        assertEquals(0L, fee);
    }

    @Test
    void shouldChargeDeliveryBelow300EGP() {
        long fee = calculator.feeFor(29_999L, 9);

        assertEquals(4_000L, fee);
    }

    // Delivery fee boundaries for orders below the free-delivery threshold.
    @ParameterizedTest
    @CsvSource({
            "1, 1500",
            "3, 1500",
            "4, 2500",
            "7, 2500",
            "8, 4000",
            "15, 4000"
    })
    void shouldCalculateFeeAccordingToDistance(
            int distanceKm,
            long expectedFee
    ) {
        long fee = calculator.feeFor(20_000L, distanceKm);

        assertEquals(expectedFee, fee);
    }

    // Both ends of the delivery zone must be rejected.
    @ParameterizedTest
    @ValueSource(ints = {0, 16})
    void shouldRejectDistanceOutsideDeliveryZone(int distanceKm) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(20_000L, distanceKm)
        );

        assertEquals(
                "Outside the delivery zone: " + distanceKm + " km",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectNegativeDistance() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(20_000L, -1)
        );

        assertEquals(
                "Outside the delivery zone: -1 km",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectDistanceAboveMaximum() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(20_000L, 20)
        );

        assertEquals(
                "Outside the delivery zone: 20 km",
                exception.getMessage()
        );
    }
}
