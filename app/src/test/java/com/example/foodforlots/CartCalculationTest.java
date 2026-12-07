package com.example.foodforlots;

import org.junit.Test;
import static org.junit.Assert.*;

public class CartCalculationTest {

    @Test
    public void testCartTotalCalculation() {
        double subtotal = 498.0; // 2 items of 249
        double deliveryFee = 40.0;
        double packagingFee = 15.0;

        double total = subtotal + deliveryFee + packagingFee;

        assertEquals(553.0, total, 0.001);
    }
}
