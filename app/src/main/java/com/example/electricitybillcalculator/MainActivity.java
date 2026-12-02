package com.example.electricitybillcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnits;
    SeekBar seekRebate;

    TextView textRebate;
    TextView textTotal;
    TextView textFinal;

    Button btnCalculate, btnSave;
    Button btnHistory, btnAbout;

    DataHelper dbHelper;

    double totalCharges = 0;
    double finalCost = 0;

    int rebate = 0;
    int units = 0;

    boolean calculated = false;

    String selectedMonth = "";

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekRebate = findViewById(R.id.seekRebate);

        textRebate = findViewById(R.id.textRebate);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        // Month Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Rebate SeekBar
        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        rebate = progress;
                        textRebate.setText(rebate + "%");
                        calculated = false;
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Calculate Button
        btnCalculate.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                calculateBill();
            }
        });

        // Save Button
        btnSave.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                saveBill();
            }
        });

        // History Button
        btnHistory.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MainActivity.this,
                        HistoryActivity.class
                );

                startActivity(intent);
            }
        });

        // About Button
        btnAbout.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MainActivity.this,
                        AboutActivity.class
                );

                startActivity(intent);
            }
        });
    }

    // Calculate electricity charges
    private void calculateBill() {

        String input = editUnits.getText().toString().trim();

        if (input.isEmpty()) {

            editUnits.setError("Please enter electricity units");
            editUnits.requestFocus();

            calculated = false;
            return;
        }

        units = Integer.parseInt(input);

        if (units < 1 || units > 1000) {

            editUnits.setError("Units must be between 1 and 1000");
            editUnits.requestFocus();

            calculated = false;
            return;
        }

        selectedMonth = spinnerMonth.getSelectedItem().toString();

        double charge = 0;

        // First 200 kWh
        int block1 = Math.min(units, 200);

        charge += block1 * 0.218;

        // Next 100 kWh
        int block2 = Math.min(
                Math.max(units - 200, 0), 100
        );

        charge += block2 * 0.334;

        // Next 300 kWh
        int block3 = Math.min(
                Math.max(units - 300, 0), 300
        );

        charge += block3 * 0.516;

        // Remaining units from 601 to 1000
        int block4 = Math.max(units - 600, 0);

        charge += block4 * 0.546;

        totalCharges = charge;

        finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        textTotal.setText(String.format(
                Locale.US,
                "Total Charges: RM %.2f",
                totalCharges
        ));

        textFinal.setText(String.format(
                Locale.US,
                "Final Cost: RM %.2f",
                finalCost
        ));

        calculated = true;

        Toast.makeText(
                this,
                "Bill calculated successfully",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Save bill to database

    private void saveBill() {

        String currentUnits = editUnits.getText().toString().trim();

        if (!calculated ||
                currentUnits.isEmpty() ||
                !currentUnits.equals(String.valueOf(units)) ||
                !spinnerMonth.getSelectedItem().toString().equals(selectedMonth) ||
                seekRebate.getProgress() != rebate) {

            calculated = false;

            Toast.makeText(
                    this,
                    "Please calculate the bill again",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        long result = dbHelper.insertBill(
                selectedMonth,
                units,
                rebate,
                totalCharges,
                finalCost
        );

        if (result != -1) {

            Toast.makeText(
                    this,
                    "Bill successfully saved!",
                    Toast.LENGTH_SHORT
            ).show();

            calculated = false;

        } else {

            Toast.makeText(
                    this,
                    "Unable to save bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

}