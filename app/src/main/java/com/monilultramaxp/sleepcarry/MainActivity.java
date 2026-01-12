package com.monilultramaxp.sleepcarry;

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

    private EditText editTextYesterdaySleep, editTextTodaySleep;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textSleepCarryResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextYesterdaySleep = findViewById(R.id.editTextYesterdaySleep);
        editTextTodaySleep = findViewById(R.id.editTextTodaySleep);
        btnCalculate = findViewById(R.id.btnCalculateSleepCarry);
        btnCopy = findViewById(R.id.btnCopySleepCarry);
        btnShare = findViewById(R.id.btnShareSleepCarry);
        btnReset = findViewById(R.id.btnResetSleepCarry);
        resultCard = findViewById(R.id.resultCardSleepCarry);
        textSleepCarryResult = findViewById(R.id.textSleepCarryResult);

        resultCard.setVisibility(View.VISIBLE);
        textSleepCarryResult.setText("Sleep carryover status will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateSleepCarry());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateSleepCarry() {
        String yesterdayStr = editTextYesterdaySleep.getText().toString().trim();
        String todayStr = editTextTodaySleep.getText().toString().trim();

        if (yesterdayStr.isEmpty() || todayStr.isEmpty()) {
            Toast.makeText(this, "Enter both sleep hours.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float yesterday = Float.parseFloat(yesterdayStr);
            float today = Float.parseFloat(todayStr);

            if (yesterday < 0 || today < 0) {
                resultText = "Sleep hours must be ≥ 0.";
            } else {
                float total = yesterday + today;
                String status;
                if (total >= 14f) status = "Over-restored";
                else if (total >= 12f) status = "Fully restored";
                else if (total >= 10f) status = "Partial recovery";
                else status = "Highly sleep-deprived";
                resultText = "Sleep Carryover Status: " + status + "\nTotal: " + String.format("%.2f", total) + " hours";
            }

            textSleepCarryResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Sleep Carryover Status:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Sleep Carryover Status:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textSleepCarryResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Sleep Carryover Status:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("SleepCarry Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Sleep Carryover Status:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextYesterdaySleep.setText("");
        editTextTodaySleep.setText("");
        resultText = "";
        textSleepCarryResult.setText("Sleep carryover status will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}