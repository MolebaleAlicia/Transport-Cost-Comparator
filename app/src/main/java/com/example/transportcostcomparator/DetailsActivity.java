package com.example.transportcostcomparator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

/** Lists every saved report (offline, from SQLite). Tap one to open it. */
public class DetailsActivity extends BaseActivity {

    private DatabaseHelper databaseHelper;
    private ArrayList<TransportReport> reports = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        databaseHelper = new DatabaseHelper(this);
        ListView lvReports = findViewById(R.id.lvReports);
        TextView tvNoReports = findViewById(R.id.tvNoReports);

        reports = databaseHelper.getAllReports();

        if (reports.isEmpty()) {
            tvNoReports.setVisibility(View.VISIBLE);
            lvReports.setVisibility(View.GONE);
            return;
        }

        ArrayList<String> rows = new ArrayList<>();
        for (TransportReport r : reports) {
            rows.add(r.getCreatedAt() + "\n"
                    + r.getModeOfTransport() + " (" + r.getTransportType() + ")\n"
                    + "Monthly cost: R" + String.format(Locale.getDefault(), "%.2f", r.getMonthlyCost())
                    + "  |  " + r.getCategory());
        }

        lvReports.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
        lvReports.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(DetailsActivity.this, ResultsActivity.class);
            intent.putExtra(ResultsActivity.EXTRA_REPORT_ID, reports.get(position).getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        databaseHelper.close();
    }
}
