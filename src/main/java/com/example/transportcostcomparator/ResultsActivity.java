package com.example.transportcostcomparator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class ResultsActivity extends BaseActivity {

    public static final String EXTRA_REPORT_ID = "report_id";

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        databaseHelper = new DatabaseHelper(this);

        displayReport();

        Button btnCalculateAgain = findViewById(R.id.btnCalculateAgain);
        Button btnExitResults = findViewById(R.id.btnExitResults);

        btnCalculateAgain.setOnClickListener(v -> {
            startActivity(new Intent(ResultsActivity.this, InputActivity.class));
            finish();
        });
        btnExitResults.setOnClickListener(v -> finishAffinity());
    }

    private void displayReport() {
        long id = getIntent().getLongExtra(EXTRA_REPORT_ID, -1);
        TransportReport report = (id != -1)
                ? databaseHelper.getReportById(id)
                : databaseHelper.getLatestReport();

        if (report == null) {
            Toast.makeText(this, "No saved report found.", Toast.LENGTH_SHORT).show();
            return;
        }

        Locale loc = Locale.getDefault();
        ((TextView) findViewById(R.id.tvModeOfTransport))
                .setText("Mode of Transport: " + report.getModeOfTransport());
        ((TextView) findViewById(R.id.tvTransportType))
                .setText("Transport Type: " + report.getTransportType());
        ((TextView) findViewById(R.id.tvTravelDays))
                .setText("Travel Days: " + report.getTravelDays());
        ((TextView) findViewById(R.id.tvDailyCost))
                .setText("Daily Transport Cost: R" + String.format(loc, "%.2f", report.getDailyCost()));
        ((TextView) findViewById(R.id.tvMonthlyCost))
                .setText("Monthly Transport Cost: R" + String.format(loc, "%.2f", report.getMonthlyCost()));
        ((TextView) findViewById(R.id.tvMonthlyDistance))
                .setText("Monthly Distance Travelled: "
                        + String.format(loc, "%.2f", report.getMonthlyDistance()) + " km");
        ((TextView) findViewById(R.id.tvCostCategory))
                .setText("Transport Cost Category: " + report.getCategory().toUpperCase(loc));
        ((TextView) findViewById(R.id.tvRecommendation))
                .setText("Recommendation: " + report.getRecommendation());
        ((TextView) findViewById(R.id.tvDateCreated))
                .setText("Date Created: " + report.getCreatedAt());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        databaseHelper.close();
    }
}
