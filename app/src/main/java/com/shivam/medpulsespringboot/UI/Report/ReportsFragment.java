package com.shivam.medpulsespringboot.UI.Report;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.shivam.medpulsespringboot.Models.DailyReport;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportsFragment extends Fragment {

    private TextView tvWeeklyPercent, tvMonthlyPercent, tvTotalDoses, tvTakenCount, tvMissedCount;
    private BarChart barChart;
    private String patientId;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.activity_report, container, false);

        tvWeeklyPercent = view.findViewById(R.id.tvWeeklyPercent);
        tvMonthlyPercent = view.findViewById(R.id.tvMonthlyPercent);
        tvTotalDoses = view.findViewById(R.id.tvTotalDoses);
        tvTakenCount = view.findViewById(R.id.tvTakenCount);
        tvMissedCount = view.findViewById(R.id.tvMissedCount);
        barChart = view.findViewById(R.id.barChart);

        SharedPreferences prefs = requireContext().getSharedPreferences("MedPulsePrefs", Context.MODE_PRIVATE);
        patientId = prefs.getString("backend_patient_id", null);

        if (TextUtils.isEmpty(patientId) || patientId.equals("PAT-LOADING")) {
            Toast.makeText(requireContext(), "Patient ID not found", Toast.LENGTH_SHORT).show();
        } else {
            loadReportData();
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (!TextUtils.isEmpty(patientId) && !patientId.equals("PAT-LOADING")) {
            loadReportData();
        }
    }

    private void loadReportData() {
        RetrofitClient.getMedicineService().getLast7DaysReport(patientId)
                .enqueue(new Callback<List<DailyReport>>() {
                    @Override
                    public void onResponse(Call<List<DailyReport>> call, Response<List<DailyReport>> response) {
                        if (!isAdded()) return;

                        if (response.isSuccessful() && response.body() != null) {
                            updateReport(response.body());
                        } else {
                            Toast.makeText(requireContext(), "Report data not found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<DailyReport>> call, Throwable t) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateReport(List<DailyReport> reports) {
        int total = 0;
        int taken = 0;
        int skipped = 0;

        for (DailyReport report : reports) {
            total += report.getTotalCount();
            taken += report.getTakenCount();
            skipped += report.getSkippedCount();
        }

        int weeklyPercent = total == 0 ? 0 : (taken * 100) / total;
        int monthlyPercent = weeklyPercent;

        tvTotalDoses.setText(String.valueOf(total));
        tvTakenCount.setText(String.valueOf(taken));
        tvMissedCount.setText(String.valueOf(skipped));
        tvWeeklyPercent.setText(weeklyPercent + "%");
        tvMonthlyPercent.setText(monthlyPercent + "%");

        setupBarChart(reports);
    }

    private void setupBarChart(List<DailyReport> reports) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < reports.size(); i++) {
            DailyReport report = reports.get(i);

            entries.add(new BarEntry(i, report.getTotalCount()));
            labels.add(formatDayLabel(report.getDate()));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Last 7 Days");
        dataSet.setColor(Color.parseColor("#3B82F6"));
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.45f);

        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setFitBars(true);
        barChart.animateY(800);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setGranularity(1f);

        barChart.invalidate();
    }

    private String formatDayLabel(String date) {
        if (date == null || date.length() < 10) {
            return "";
        }

        return date.substring(5);
    }
}