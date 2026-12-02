
package com.example.electricitybillcalculator;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    Button btnBackHistory;

    DataHelper dbHelper;

    ArrayList<String> billList;
    ArrayList<Integer> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DataHelper(this);

        listViewBills = findViewById(R.id.listViewBills);
        btnBackHistory = findViewById(R.id.btnBackHistory);

        btnBackHistory.setOnClickListener(v -> finish());

        RefreshList();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null) {
            RefreshList();
        }
    }

    public void RefreshList() {

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        Cursor cursor = dbHelper.getAllBills();

        if (cursor.moveToFirst()) {

            do {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month"));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost"));

                billIds.add(id);

                billList.add(String.format(
                        Locale.US,
                        "%s       RM %.2f",
                        month,
                        finalCost
                ));

            } while (cursor.moveToNext());
        }

        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);

        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    int selectedId = billIds.get(position);

                    final CharSequence[] options = {
                            "View Details",
                            "Delete Bill"
                    };

                    AlertDialog.Builder builder =
                            new AlertDialog.Builder(HistoryActivity.this);

                    builder.setTitle("Select Option");

                    builder.setItems(options, (dialog, item) -> {

                        if (item == 0) {

                            Intent intent = new Intent(
                                    HistoryActivity.this,
                                    BillDetailActivity.class
                            );

                            intent.putExtra("bill_id", selectedId);

                            startActivity(intent);

                        } else {

                            new AlertDialog.Builder(HistoryActivity.this)
                                    .setTitle("Delete Bill")
                                    .setMessage(
                                            "Are you sure you want to delete this bill?")
                                    .setPositiveButton("Yes", (d, which) -> {

                                        dbHelper.deleteBill(selectedId);

                                        Toast.makeText(
                                                HistoryActivity.this,
                                                "Bill successfully deleted",
                                                Toast.LENGTH_SHORT
                                        ).show();

                                        RefreshList();
                                    })
                                    .setNegativeButton("No", null)
                                    .show();
                        }
                    });

                    builder.show();
                });
    }
}
