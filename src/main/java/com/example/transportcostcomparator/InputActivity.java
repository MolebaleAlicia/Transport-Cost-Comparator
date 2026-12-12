package com.example.transportcostcomparator;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class InputActivity extends BaseActivity {

    private EditText etModeOfTransport;
    private EditText etDistancePerDay;
    private EditText etCostPerKm;
    private EditText etTravelDays;
    private TextView tvSelectedDates;
    private Spinner spinnerTransportType;
    private Button btnCalculateSave;
    private Button btnClear;
    private DatabaseHelper databaseHelper;

    // Every date picked with the DatePicker is one travel day
    private final ArrayList<String> selectedDates = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input);

        etModeOfTransport = findViewById(R.id.etModeOfTransport);
        etDistancePerDay = findViewById(R.id.etDistancePerDay);
        etCostPerKm = findViewById(R.id.etCostPerKm);
        etTravelDays = findViewById(R.id.etTravelDays);
        tvSelectedDates = findViewById(R.id.tvSelectedDates);
        spinnerTransportType = findViewById(R.id.spinnerTransportType);
        btnCalculateSave = findViewById(R.id.btnCalculateSave);
        btnClear = findViewById(R.id.btnClear);

        databaseHelper = new DatabaseHelper(this);

        if (savedInstanceState != null) {
            ArrayList<String> saved = savedInstanceState.getStringArrayList("dates");
            if (saved != null) {
                selectedDates.addAll(saved);
                updateDateDisplay();
            }
        }

        etTravelDays.setOnClickListener(v -> showDatePicker());
        btnCalculateSave.setOnClickListener(v -> validateAndCalculate());
        btnClear.setOnClickListener(v -> clearFields());
    }

    // ---------- DatePicker: each chosen date = one travel day ----------
    private void showDatePicker() {
        Calendar today = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> toggleDate(year, month, dayOfMonth),
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void toggleDate(int year, int month, int dayOfMonth) {
        String date = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);

        if (selectedDates.contains(date)) {
            selectedDates.remove(date);        // picking it again removes it
        } else {
            selectedDates.add(date);
        }
        Collections.sort(selectedDates);
        updateDateDisplay();
    }

    private void updateDateDisplay() {
        int count = selectedDates.size();
        if (count == 0) {
            etTravelDays.setText("");
            tvSelectedDates.setText("Tap the field to add a travel date (tap a date again to remove it)");
        } else {
            etTravelDays.setText(count + (count == 1 ? " day selected" : " days selected"));
            etTravelDays.setError(null);
            tvSelectedDates.setText("Selected: " + TextUtils.join(", ", selectedDates));
        }
    }

    // ---------- Validation + calculation ----------

    /** Shows the problem, scrolls to the field and focuses it so the user can SEE what is wrong. */
    private void showProblem(EditText field, String message) {
        field.setError(message);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        ScrollView scroll = findViewById(R.id.scrollInput);
        scroll.post(() -> scroll.smoothScrollTo(0, Math.max(0, field.getTop() - 24)));
        field.requestFocus();
    }

    private void validateAndCalculate() {
        String modeOfTransport = etModeOfTransport.getText().toString().trim();
        String distanceStr = etDistancePerDay.getText().toString().trim();
        String costStr = etCostPerKm.getText().toString().trim();
        String transportType = spinnerTransportType.getSelectedItem().toString();

        // Check the fields from top to bottom and stop at the first problem
        if (modeOfTransport.isEmpty()) {
            showProblem(etModeOfTransport, "Please enter the Mode of Transport");
            return;
        }
        if (distanceStr.isEmpty()) {
            showProblem(etDistancePerDay, "Please enter the distance per day (km)");
            return;
        }
        if (costStr.isEmpty()) {
            showProblem(etCostPerKm, "Please enter the cost per kilometre (R/km)");
            return;
        }

        double distancePerDay;
        double costPerKm;

        // Some South African keyboards type a comma as the decimal separator
        try {
            distancePerDay = Double.parseDouble(distanceStr.replace(',', '.'));
        } catch (NumberFormatException e) {
            showProblem(etDistancePerDay, "Enter a valid number for distance");
            return;
        }
        try {
            costPerKm = Double.parseDouble(costStr.replace(',', '.'));
        } catch (NumberFormatException e) {
            showProblem(etCostPerKm, "Enter a valid number for cost");
            return;
        }

        if (distancePerDay <= 0) {
            showProblem(etDistancePerDay, "Distance must be greater than 0");
            return;
        }
        if (costPerKm <= 0) {
            showProblem(etCostPerKm, "Cost must be greater than 0");
            return;
        }

        if (selectedDates.isEmpty()) {
            showProblem(etTravelDays, "Please select your travel dates");
            return;
        }

        // The calculation is per month, so every date must be in the same month
        String firstMonth = selectedDates.get(0).substring(0, 7);
        for (String d : selectedDates) {
            if (!d.substring(0, 7).equals(firstMonth)) {
                showProblem(etTravelDays, "Select travel dates from one month only");
                return;
            }
        }

        // Number of travel days = number of dates picked
        int travelDays = selectedDates.size();

        Transport transport = new Transport(modeOfTransport, distancePerDay, costPerKm, travelDays);

        TransportCalculator calculator = new TransportCalculator();
        double dailyCost = calculator.calculateDailyCost(transport);
        double monthlyCost = calculator.calculateMonthlyCost(transport);
        double monthlyDistance = calculator.calculateMonthlyDistance(transport);

        Recommendation rec = new Recommendation();
        String category = rec.getCostCategory(monthlyCost);
        String advice = rec.getRecommendation(category, transportType);

        String createdAt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(new Date());

        TransportReport report = new TransportReport(
                modeOfTransport, transportType, distancePerDay, costPerKm, travelDays,
                TextUtils.join(", ", selectedDates),
                dailyCost, monthlyCost, monthlyDistance, category, advice, createdAt);

        long newId = databaseHelper.insertReport(report);
        if (newId == -1) {
            Toast.makeText(this, "Could not save the report.", Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(InputActivity.this, ResultsActivity.class);
        intent.putExtra(ResultsActivity.EXTRA_REPORT_ID, newId);
        startActivity(intent);
        finish();
    }

    private void clearFields() {
        etModeOfTransport.setText("");
        etDistancePerDay.setText("");
        etCostPerKm.setText("");
        etModeOfTransport.setError(null);
        etDistancePerDay.setError(null);
        etCostPerKm.setError(null);
        etTravelDays.setError(null);
        spinnerTransportType.setSelection(0);
        selectedDates.clear();
        updateDateDisplay();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList("dates", selectedDates);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        databaseHelper.close();
    }
}
