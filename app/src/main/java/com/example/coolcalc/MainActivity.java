package com.example.coolcalc;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private TextView tvHistory;
    private View checkingOverlay;

    private final StringBuilder currentExpression = new StringBuilder();
    private boolean resultShown = false; // true right after "=" was evaluated

    // Escalating "price" each time the paywall is shown, to sell the bit
    private double monthlyPrice = 2.99;
    private double yearlyPrice = 19.99;
    private int paywallShownCount = 0;

    // Secret bypass: tap the display 3x within BYPASS_WINDOW_MS to reveal the real result
    private static final int BYPASS_TAPS_REQUIRED = 3;
    private static final long BYPASS_WINDOW_MS = 1200;
    private int bypassTapCount = 0;
    private long firstBypassTapTime = 0;
    private String pendingResult = null; // real answer, held until unlocked or overwritten

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);
        tvHistory = findViewById(R.id.tvHistory);
        checkingOverlay = findViewById(R.id.checkingOverlay);

        // Secret bypass: triple-tap the result display to "hack" your way past the paywall
        tvDisplay.setOnClickListener(v -> handleDisplayTap());

        setupNumberButton(R.id.btn0, "0");
        setupNumberButton(R.id.btn1, "1");
        setupNumberButton(R.id.btn2, "2");
        setupNumberButton(R.id.btn3, "3");
        setupNumberButton(R.id.btn4, "4");
        setupNumberButton(R.id.btn5, "5");
        setupNumberButton(R.id.btn6, "6");
        setupNumberButton(R.id.btn7, "7");
        setupNumberButton(R.id.btn8, "8");
        setupNumberButton(R.id.btn9, "9");
        setupNumberButton(R.id.btnDot, ".");

        setupOperatorButton(R.id.btnPlus, "+");
        setupOperatorButton(R.id.btnMinus, "−");
        setupOperatorButton(R.id.btnMultiply, "×");
        setupOperatorButton(R.id.btnDivide, "÷");
        setupOperatorButton(R.id.btnParenOpen, "(");
        setupOperatorButton(R.id.btnParenClose, ")");

        findViewById(R.id.btnClear).setOnClickListener(v -> {
            currentExpression.setLength(0);
            resultShown = false;
            pendingResult = null;
            bypassTapCount = 0;
            tvHistory.setText("");
            updateDisplay();
        });

        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            pendingResult = null;
            bypassTapCount = 0;
            if (currentExpression.length() > 0) {
                currentExpression.deleteCharAt(currentExpression.length() - 1);
                updateDisplay();
            }
        });

        findViewById(R.id.btnEqual).setOnClickListener(v -> onEqualsPressed());
    }

    private void setupNumberButton(int id, String value) {
        findViewById(id).setOnClickListener(v -> {
            if (resultShown) {
                // start a fresh expression after a completed calculation
                currentExpression.setLength(0);
                tvHistory.setText("");
                resultShown = false;
            }
            pendingResult = null;
            bypassTapCount = 0;
            currentExpression.append(value);
            updateDisplay();
        });
    }

    private void setupOperatorButton(int id, String symbol) {
        findViewById(id).setOnClickListener(v -> {
            resultShown = false;
            pendingResult = null;
            bypassTapCount = 0;
            currentExpression.append(symbol);
            updateDisplay();
        });
    }

    private void updateDisplay() {
        tvDisplay.setText(currentExpression.length() == 0 ? "0" : currentExpression.toString());
    }

    /**
     * This is the "twist": instead of showing the calculated result, we compute it
     * silently in the background, fake a "checking subscription status" beat, then
     * show a subscription paywall on top of the display. See SubscriptionDialog for
     * details / caveats.
     */
    private void onEqualsPressed() {
        if (currentExpression.length() == 0) {
            return;
        }

        String expressionText = currentExpression.toString();
        double result;
        try {
            result = ExpressionEvaluator.evaluate(expressionText);
        } catch (Exception e) {
            tvDisplay.setText(R.string.error);
            currentExpression.setLength(0);
            return;
        }

        // Result is computed but withheld behind the paywall until the bypass is used.
        pendingResult = formatResult(result);
        bypassTapCount = 0;

        // Move the expression up into the "history" line and hint that a result exists.
        tvHistory.setText(getString(R.string.history_with_equals, expressionText));
        tvDisplay.setText("••••••");

        checkingOverlay.setVisibility(View.VISIBLE);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            checkingOverlay.setVisibility(View.GONE);
            showPaywall();
        }, 900);
    }

    private void showPaywall() {
        paywallShownCount++;
        // Prices creep up a little each time, so the "scam" escalates the longer they try.
        monthlyPrice += 1.00 * (paywallShownCount - 1);
        yearlyPrice += 5.00 * (paywallShownCount - 1);

        SubscriptionDialog dialog = new SubscriptionDialog(this);
        dialog.setPrices(monthlyPrice, yearlyPrice);
        dialog.setListener(() -> {
            // "Maybe later": leave the expression on screen, unresolved, like a real
            // paywall would. We do NOT reveal pendingResult here.
        });
        dialog.show();
    }

    /** Triple-tap the display within the time window to "hack" past the paywall. */
    private void handleDisplayTap() {
        if (pendingResult == null) return; // nothing locked right now

        long now = System.currentTimeMillis();
        if (bypassTapCount == 0 || now - firstBypassTapTime > BYPASS_WINDOW_MS) {
            bypassTapCount = 1;
            firstBypassTapTime = now;
            return;
        }

        bypassTapCount++;
        if (bypassTapCount >= BYPASS_TAPS_REQUIRED) {
            tvDisplay.setText(pendingResult);
            Toast.makeText(this, "Unlocked (illegally) 😏", Toast.LENGTH_SHORT).show();
            currentExpression.setLength(0);
            currentExpression.append(pendingResult);
            pendingResult = null;
            resultShown = true;
            bypassTapCount = 0;
        }
    }

    private String formatResult(double value) {
        if (value == Math.rint(value) && !Double.isInfinite(value)) {
            return (long) value + "";
        }
        return value + "";
    }
}
