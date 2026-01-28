package www.es.amivida;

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

    private EditText editTextIntake, editTextTimeSpan;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textHydroResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextIntake = findViewById(R.id.editTextIntake);
        editTextTimeSpan = findViewById(R.id.editTextTimeSpan);
        btnCalculate = findViewById(R.id.btnCalculateOverload);
        btnCopy = findViewById(R.id.btnCopyHydro);
        btnShare = findViewById(R.id.btnShareHydro);
        btnReset = findViewById(R.id.btnResetHydro);
        resultCard = findViewById(R.id.resultCardHydro);
        textHydroResult = findViewById(R.id.textHydroResult);

        resultCard.setVisibility(View.VISIBLE);
        textHydroResult.setText("Your risk level will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateRisk();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    // Reference: ~1 liter/hour max safe intake for most adults.
    private void calculateRisk() {
        String intakeStr = editTextIntake.getText().toString().trim();
        String spanStr = editTextTimeSpan.getText().toString().trim();

        if (intakeStr.isEmpty() || spanStr.isEmpty()) {
            Toast.makeText(this, "Enter both intake and time span.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double intakeLiters = Double.parseDouble(intakeStr);
            double spanHours = Double.parseDouble(spanStr);

            if (intakeLiters <= 0 || spanHours <= 0) {
                resultText = "Values must be positive.";
            } else {
                double rate = intakeLiters / spanHours;
                // Medical guidance varies; here we use 1 L/hour as high risk
                if (rate > 1.0) {
                    resultText = "Risk: HIGH\nIntake rate exceeds safe hydration! Reduce water intake or increase span.";
                } else if (rate > 0.7) {
                    resultText = "Risk: MODERATE\nCaution: You're approaching overhydration levels.";
                } else {
                    resultText = "Risk: LOW\nHydration rate is within safe limits.";
                }
            }
            textHydroResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("HydroOverload Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareMsg = resultText + "\nCheck your hydration at www.es.amivida";
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareMsg);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextIntake.setText("");
        editTextTimeSpan.setText("");
        resultText = "";
        textHydroResult.setText("Your risk level will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}