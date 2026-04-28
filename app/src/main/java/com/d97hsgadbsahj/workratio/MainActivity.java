package com.d97hsgadbsahj.workratio;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextWorkHours, editTextRestHours;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextWorkHours = findViewById(R.id.editTextWorkHours);
        editTextRestHours = findViewById(R.id.editTextRestHours);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Ratio value will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateRatio();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateRatio() {
        String workStr = editTextWorkHours.getText().toString().trim();
        String restStr = editTextRestHours.getText().toString().trim();

        if (workStr.isEmpty() || restStr.isEmpty()) {
            Toast.makeText(this, "Enter both work hours and rest hours.", Toast.LENGTH_SHORT).show();
            return;
        }

        double workHours = Double.parseDouble(workStr);
        double restHours = Double.parseDouble(restStr);

        if (workHours <= 0 || restHours <= 0) {
            resultText = "Please enter valid positive values.";
        } else {
            double ratio = workHours / restHours;
            double workPercent = (workHours / (workHours + restHours)) * 100;
            double restPercent = (restHours / (workHours + restHours)) * 100;

            // Find GCD for simplified ratio
            long gcd = findGCD((long)workHours, (long)restHours);
            long simplifiedWork = (long)workHours / gcd;
            long simplifiedRest = (long)restHours / gcd;

            resultText = "Work Hours: " + String.format("%.2f", workHours) + "\n"
                    + "Rest Hours: " + String.format("%.2f", restHours) + "\n"
                    + "Ratio: " + simplifiedWork + ":" + simplifiedRest + "\n"
                    + "Work: " + String.format("%.2f", workPercent) + "% | Rest: " + String.format("%.2f", restPercent) + "%";
        }

        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private long findGCD(long a, long b) {
        while (b != 0) {
            long temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WorkRatio Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextWorkHours.setText("");
        editTextRestHours.setText("");
        resultText = "";
        textResult.setText("Ratio value will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}