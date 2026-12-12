package com.example.transportcostcomparator;

public class Recommendation {

    // Assumed thresholds (R per month). Adjust if your lecturer gave different ones.
    // R6000 per month => "Very High", as in the sample output.
    public String getCostCategory(double monthlyCost) {
        String category;
        if (monthlyCost < 1000) {
            category = "Low";
        } else if (monthlyCost < 2500) {
            category = "Moderate";
        } else if (monthlyCost < 4000) {
            category = "High";
        } else {
            category = "Very High";
        }
        return category;
    }

    public String getRecommendation(String category, String transportType) {
        String recommendation;
        switch (category) {
            case "Low":
                recommendation = "Your transport costs are low. Continue using your current transport method.";
                break;
            case "Moderate":
                recommendation = "Consider carpooling or combining trips to save money.";
                break;
            case "High":
                recommendation = "Reduce unnecessary trips and combine errands where possible.";
                break;
            case "Very High":
                recommendation = "Use public transport where practical.";
                break;
            default:
                recommendation = "No recommendation available.";
                break;
        }

        // Extra tip for people driving their own car (as in the sample output)
        if (transportType != null && transportType.toLowerCase().contains("car")
                && !category.equals("Low")) {
            recommendation += "\n\nKeep the vehicle well maintained to improve fuel efficiency.";
        }
        return recommendation;
    }
}
