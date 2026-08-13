package com.example.coolcalc;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * A custom dialog that mimics a "subscribe to unlock" paywall.
 * NOTE: This is a UI demo only. No real billing/payment SDK (e.g. Google Play Billing)
 * is wired up here — "Subscribe Now" just shows a toast. Do not ship this behavior
 * (blocking a basic, expected calculator function behind a paywall) to a real app store
 * listing without rethinking the UX — it violates most app store policies on deceptive
 * placement of paywalls over core functionality.
 */
public class SubscriptionDialog extends Dialog {

    public interface Listener {
        void onMaybeLater();
    }

    private Listener listener;
    private boolean yearlySelected = true;
    private double monthlyPrice = 2.99;
    private double yearlyPrice = 19.99;

    public SubscriptionDialog(Context context) {
        super(context, R.style.Theme_CoolCalculator_Dialog);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /**
     * Sets the prices shown for this instance of the paywall. Callers can escalate
     * these a little each time "=" is pressed, so the prank feels increasingly
     * absurd/aggressive the more the victim tries to get their answer.
     */
    public void setPrices(double monthlyPrice, double yearlyPrice) {
        this.monthlyPrice = monthlyPrice;
        this.yearlyPrice = yearlyPrice;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_subscription);
        setCanceledOnTouchOutside(true);

        LinearLayout planMonthly = findViewById(R.id.planMonthly);
        LinearLayout planYearly = findViewById(R.id.planYearly);
        TextView btnSubscribe = findViewById(R.id.btnSubscribeNow);
        TextView btnMaybeLater = findViewById(R.id.btnMaybeLater);
        TextView btnClose = findViewById(R.id.btnCloseDialog);
        TextView tvMonthlyPrice = findViewById(R.id.tvMonthlyPrice);
        TextView tvYearlyPrice = findViewById(R.id.tvYearlyPrice);

        tvMonthlyPrice.setText(String.format(Locale.getDefault(), "$%.2f / month", monthlyPrice));
        tvYearlyPrice.setText(String.format(Locale.getDefault(), "$%.2f / year", yearlyPrice));

        updatePlanSelectionUI(planMonthly, planYearly);

        planMonthly.setOnClickListener(v -> {
            yearlySelected = false;
            updatePlanSelectionUI(planMonthly, planYearly);
        });

        planYearly.setOnClickListener(v -> {
            yearlySelected = true;
            updatePlanSelectionUI(planMonthly, planYearly);
        });

        btnSubscribe.setOnClickListener(v ->
                Toast.makeText(getContext(), R.string.payment_demo_toast, Toast.LENGTH_LONG).show());

        btnMaybeLater.setOnClickListener(v -> {
            if (listener != null) listener.onMaybeLater();
            dismiss();
        });

        btnClose.setOnClickListener(v -> dismiss());
    }

    private void updatePlanSelectionUI(LinearLayout planMonthly, LinearLayout planYearly) {
        planMonthly.setBackgroundResource(yearlySelected ? R.drawable.bg_plan_card : R.drawable.bg_plan_card_selected);
        planYearly.setBackgroundResource(yearlySelected ? R.drawable.bg_plan_card_selected : R.drawable.bg_plan_card);
    }
}
