package com.example.transportcostcomparator;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

/** Detailed summary of ALL saved reports. */
public class ReportsActivity extends BaseActivity {

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        databaseHelper = new DatabaseHelper(this);
        TextView tvSummary = findViewById(R.id.tvSummary);
        LinearLayout container = findViewById(R.id.llReports);

        ArrayList<TransportReport> reports = databaseHelper.getAllReports();

        if (reports.isEmpty()) {
            tvSummary.setText("No saved reports yet. Use Start Calculation on the Home screen.");
            return;
        }

        Locale loc = Locale.getDefault();

        // Loop through every report to build the overall totals
        double totalCost = 0;
        double totalDistance = 0;
        TransportReport highest = reports.get(0);
        TransportReport lowest = reports.get(0);

        for (TransportReport r : reports) {
            totalCost += r.getMonthlyCost();
            totalDistance += r.getMonthlyDistance();
            if (r.getMonthlyCost() > highest.getMonthlyCost()) {
                highest = r;
            }
            if (r.getMonthlyCost() < lowest.getMonthlyCost()) {
                lowest = r;
            }
        }
        double average = totalCost / reports.size();

        tvSummary.setText(
                "Total reports saved: " + reports.size() + "\n"
                + "Total monthly cost (all reports): R" + String.format(loc, "%.2f", totalCost) + "\n"
                + "Average monthly cost: R" + String.format(loc, "%.2f", average) + "\n"
                + "Total monthly distance: " + String.format(loc, "%.2f", totalDistance) + " km\n"
                + "Most expensive: " + highest.getModeOfTransport() + " (R"
                + String.format(loc, "%.2f", highest.getMonthlyCost()) + ")\n"
                + "Cheapest: " + lowest.getModeOfTransport() + " (R"
                + String.format(loc, "%.2f", lowest.getMonthlyCost()) + ")");

        // One block per report
        int pad = (int) (12 * getResources().getDisplayMetrics().density);
        for (TransportReport r : reports) {
            TextView tv = new TextView(this);
            tv.setText(
                    "Report #" + r.getId() + "  -  " + r.getCreatedAt() + "\n"
                    + "Mode of Transport: " + r.getModeOfTransport() + " (" + r.getTransportType() + ")\n"
                    + "Distance per day: " + String.format(loc, "%.2f", r.getDistancePerDay()) + " km\n"
                    + "Cost per km: R" + String.format(loc, "%.2f", r.getCostPerKm()) + "\n"
                    + "Travel days: " + r.getTravelDays() + " (" + r.getTravelDates() + ")\n"
                    + "Daily cost: R" + String.format(loc, "%.2f", r.getDailyCost()) + "\n"
                    + "Monthly cost: R" + String.format(loc, "%.2f", r.getMonthlyCost()) + "\n"
                    + "Monthly distance: " + String.format(loc, "%.2f", r.getMonthlyDistance()) + " km\n"
                    + "Category: " + r.getCategory().toUpperCase(loc) + "\n"
                    + "Recommendation: " + r.getRecommendation());
            tv.setTextColor(getResources().getColor(R.color.text_dark, getTheme()));
            tv.setTextSize(14);
            tv.setBackgroundColor(0xFFFFFFFF);
            tv.setPadding(pad, pad, pad, pad);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = pad;
            container.addView(tv, lp);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        databaseHelper.close();
    }
}
