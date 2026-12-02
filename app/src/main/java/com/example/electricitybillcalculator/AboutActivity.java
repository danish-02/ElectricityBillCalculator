
package com.example.electricitybillcalculator;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    ImageView imageStudent;
    TextView textStudentInfo;
    TextView textInstructions;
    TextView textGithub;
    Button btnBackAbout;

    String githubURL =
            "https://github.com/YOUR_USERNAME/ElectricityBillCalculator";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        imageStudent = findViewById(R.id.imageStudent);
        textStudentInfo = findViewById(R.id.textStudentInfo);
        textInstructions = findViewById(R.id.textInstructions);
        textGithub = findViewById(R.id.textGithub);
        btnBackAbout = findViewById(R.id.btnBackAbout);

        // Student Picture
        imageStudent.setImageResource(R.drawable.gambardanish);

        // Student Information
        textStudentInfo.setText(
                "Full Name: MUHAMMAD DANISH ADRY BIN ANDRI\n\n" +
                        "Student ID: 2024288098\n\n" +
                        "Course Code: ICT602\n\n" +
                        "Course Name: Mobile Technology and Development"
        );

        // Application Instructions
        textInstructions.setText(
                "1. Select the billing month.\n\n" +

                        "2. Enter electricity units (1-1000 kWh).\n\n" +

                        "3. Select a rebate (0%-5%) using the slider.\n\n" +

                        "4. Tap Calculate Bill to view total charges " +
                        "and final cost.\n\n" +

                        "5. Tap Save Bill to store the calculation.\n\n" +

                        "6. Tap View Bill History to see saved bills.\n\n" +

                        "7. Select a bill to view its complete details.\n\n" +

                        "8. Use Edit Bill to update a record or " +
                        "Delete Bill to remove it.\n\n" +

                        "9. Tap Back to return to the previous page."
        );

        // GitHub URL
        textGithub.setText(githubURL);

        textGithub.setOnClickListener(v -> {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(githubURL)
            );

            startActivity(intent);
        });

        // Back Button
        btnBackAbout.setOnClickListener(v -> finish());
    }
}
