package com.example.transportcostcomparator;

/** One saved transport report (a row in the SQLite table). */
public class TransportReport {

    private long id;
    private String modeOfTransport;
    private String transportType;
    private double distancePerDay;
    private double costPerKm;
    private int travelDays;
    private String travelDates;
    private double dailyCost;
    private double monthlyCost;
    private double monthlyDistance;
    private String category;
    private String recommendation;
    private String createdAt;

    public TransportReport() { }

    public TransportReport(String modeOfTransport, String transportType, double distancePerDay,
                           double costPerKm, int travelDays, String travelDates,
                           double dailyCost, double monthlyCost, double monthlyDistance,
                           String category, String recommendation, String createdAt) {
        this.modeOfTransport = modeOfTransport;
        this.transportType = transportType;
        this.distancePerDay = distancePerDay;
        this.costPerKm = costPerKm;
        this.travelDays = travelDays;
        this.travelDates = travelDates;
        this.dailyCost = dailyCost;
        this.monthlyCost = monthlyCost;
        this.monthlyDistance = monthlyDistance;
        this.category = category;
        this.recommendation = recommendation;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getModeOfTransport() { return modeOfTransport; }
    public String getTransportType() { return transportType; }
    public double getDistancePerDay() { return distancePerDay; }
    public double getCostPerKm() { return costPerKm; }
    public int getTravelDays() { return travelDays; }
    public String getTravelDates() { return travelDates; }
    public double getDailyCost() { return dailyCost; }
    public double getMonthlyCost() { return monthlyCost; }
    public double getMonthlyDistance() { return monthlyDistance; }
    public String getCategory() { return category; }
    public String getRecommendation() { return recommendation; }
    public String getCreatedAt() { return createdAt; }
}
