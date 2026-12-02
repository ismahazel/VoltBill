package com.example.voltbill;

import java.util.Locale;

public class BillCalculator {

    public static double calculateTotalCharges(int units) {
        if (units <= 200) {
            return units * 0.218;
        } else if (units <= 300) {
            return (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            return (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else {
            return (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }
    }

    public static double calculateFinalCost(double totalCharges, int rebatePercent) {
        double discount = totalCharges * (rebatePercent / 100.0);
        return totalCharges - discount;
    }

    public static String formatRM(double amount) {
        return String.format(Locale.getDefault(), "RM %.2f", amount);
    }
}
