
package com.example.electricitybillcalculator;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailActivity extends AppCompatActivity {

    TextView textBillDetails;
    Button btnEditBill, btnDeleteBill, btnBackDetail;

    DataHelper dbHelper;

    int billId;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        dbHelper = new DataHelper(this);

        textBillDetails = findViewById(R.id.textBillDetails);
        btnEditBill = findViewById(R.id.btnEditBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnBackDetail = findViewById(R.id.btnBackDetail);

        billId = getIntent().getIntExtra("bill_id", -1);

        loadBillDetails();

        btnEditBill.setOnClickListener(v -> editBill());

        btnDeleteBill.setOnClickListener(v -> deleteBill());

        btnBackDetail.setOnClickListener(v -> finish());
    }

    // Display bill details
    private void loadBillDetails() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor.moveToFirst()) {

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            int units = cursor.getInt(
                    cursor.getColumnIndexOrThrow("units"));

            int rebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow("rebate"));

            double total = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("total_charges"));

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("final_cost"));

            String details =
                    "Month: " + month +
                            "\n\nElectricity Units: " + units + " kWh" +
                            "\n\nTotal Charges: RM " +
                            String.format(Locale.US, "%.2f", total) +
                            "\n\nRebate: " + rebate + "%" +
                            "\n\nFinal Cost: RM " +
                            String.format(Locale.US, "%.2f", finalCost);

            textBillDetails.setText(details);

        } else {

            textBillDetails.setText("Bill record not found.");
            btnEditBill.setEnabled(false);
            btnDeleteBill.setEnabled(false);
        }

        cursor.close();
    }

    // Edit bill using AlertDialog
    private void editBill() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (!cursor.moveToFirst()) {
            cursor.close();
            return;
        }

        String oldMonth = cursor.getString(
                cursor.getColumnIndexOrThrow("month"));

        int oldUnits = cursor.getInt(
                cursor.getColumnIndexOrThrow("units"));

        int oldRebate = cursor.getInt(
                cursor.getColumnIndexOrThrow("rebate"));

        cursor.close();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        TextView monthLabel = new TextView(this);
        monthLabel.setText("Select Month");

        Spinner monthSpinner = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        monthSpinner.setAdapter(adapter);

        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(oldMonth)) {
                monthSpinner.setSelection(i);
                break;
            }
        }

        TextView unitsLabel = new TextView(this);
        unitsLabel.setText("Electricity Units (kWh)");

        EditText unitsInput = new EditText(this);
        unitsInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        unitsInput.setText(String.valueOf(oldUnits));

        TextView rebateLabel = new TextView(this);
        rebateLabel.setText("Rebate Percentage");

        TextView rebateValue = new TextView(this);
        rebateValue.setText(oldRebate + "%");

        SeekBar rebateSeek = new SeekBar(this);
        rebateSeek.setMax(5);
        rebateSeek.setProgress(oldRebate);

        rebateSeek.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        rebateValue.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        layout.addView(monthLabel);
        layout.addView(monthSpinner);
        layout.addView(unitsLabel);
        layout.addView(unitsInput);
        layout.addView(rebateLabel);
        layout.addView(rebateValue);
        layout.addView(rebateSeek);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Electricity Bill")
                .setView(layout)
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String input = unitsInput.getText().toString().trim();

                        if (input.isEmpty()) {
                            unitsInput.setError("Enter electricity units");
                            return;
                        }

                        int units = Integer.parseInt(input);

                        if (units < 1 || units > 1000) {
                            unitsInput.setError("Enter between 1 and 1000");
                            return;
                        }

                        String month = monthSpinner
                                .getSelectedItem().toString();

                        int rebate = rebateSeek.getProgress();

                        double total = calculateCharges(units);

                        double finalCost = total -
                                (total * rebate / 100.0);

                        int result = dbHelper.updateBill(
                                billId,
                                month,
                                units,
                                rebate,
                                total,
                                finalCost
                        );

                        if (result > 0) {

                            Toast.makeText(
                                    this,
                                    "Bill successfully updated",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadBillDetails();
                            dialog.dismiss();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Update failed. This month may already exist.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    // Progressive tariff calculation
    private double calculateCharges(int units) {

        double total = 0;

        total += Math.min(units, 200) * 0.218;

        total += Math.min(
                Math.max(units - 200, 0), 100
        ) * 0.334;

        total += Math.min(
                Math.max(units - 300, 0), 300
        ) * 0.516;

        total += Math.max(units - 600, 0) * 0.546;

        return total;
    }

    // Delete bill
    private void deleteBill() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage(
                        "Are you sure you want to delete this bill?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    dbHelper.deleteBill(billId);

                    Toast.makeText(
                            this,
                            "Bill successfully deleted",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
