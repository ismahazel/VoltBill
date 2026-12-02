package com.example.voltbill;

public class BillRecord {
    private int id;
    private String month;
    private int unit;
    private double totalCharges;
    private int rebate;
    private double finalCost;

    public BillRecord(int id, String month, int unit, double totalCharges, int rebate, double finalCost) {
        this.id = id;
        this.month = month;
        this.unit = unit;
        this.totalCharges = totalCharges;
        this.rebate = rebate;
        this.finalCost = finalCost;
    }

    public int getId() { return id; }
    public String getMonth() { return month; }
    public int getUnit() { return unit; }
    public double getTotalCharges() { return totalCharges; }
    public int getRebate() { return rebate; }
    public double getFinalCost() { return finalCost; }

    public void setMonth(String month) { this.month = month; }
    public void setUnit(int unit) { this.unit = unit; }
    public void setTotalCharges(double totalCharges) { this.totalCharges = totalCharges; }
    public void setRebate(int rebate) { this.rebate = rebate; }
    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }
}
