package com.example.AraliyaHotels;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CarddetailsActivity extends AppCompatActivity {

    private RadioGroup rgPaymentMethods;
    private RadioButton rbVisa, rbMastercard;
    private LinearLayout llVisa, llMastercard;
    private ImageView ivVisa, ivMastercard;
    private EditText etCardNumber, etCvn;
    private Spinner spMonth, spYear;
    private Button btnCancel, btnPay;
    private TextView tvPayment, tvTotalAmount;

    // Selected card type
    private String selectedCardType = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_carddetails);

        initializeViews();
        displayBookingDetails();
        setupSpinners();
        setupCardTypeSelection();
        setupButtonListeners();
        setupCardNumberFormatting();
        animateViews();
    }

    private void initializeViews() {
        // Initialize all views
        rgPaymentMethods = findViewById(R.id.rg_payment_methods);
        rbVisa = findViewById(R.id.rb_visa);
        rbMastercard = findViewById(R.id.rb_mastercard);
        llVisa = findViewById(R.id.ll_visa);
        llMastercard = findViewById(R.id.ll_mastercard);

        // Initialize ImageViews for card logos
        ivVisa = findViewById(R.id.cvVisa);
        ivMastercard = findViewById(R.id.cvMastercard);

        etCardNumber = findViewById(R.id.et_card_number);
        etCvn = findViewById(R.id.et_cvn);
        spMonth = findViewById(R.id.sp_month);
        spYear = findViewById(R.id.sp_year);
        btnCancel = findViewById(R.id.btn_cancel);
        btnPay = findViewById(R.id.btn_pay);
        tvPayment = findViewById(R.id.tv_payment);
        tvTotalAmount = findViewById(R.id.tv_total_amount);
    }

    private void displayBookingDetails() {
        // Get booking details from intent
        String hotel = getIntent().getStringExtra("hotel");
        String roomType = getIntent().getStringExtra("roomType");
        String checkinDate = getIntent().getStringExtra("checkinDate");
        String checkoutDate = getIntent().getStringExtra("checkoutDate");
        String guests = getIntent().getStringExtra("guests");
        double totalPrice = getIntent().getDoubleExtra("totalPrice", 0.0);
        boolean includeBreakfast = getIntent().getBooleanExtra("includeBreakfast", false);

        // Display booking summary in a beautiful format
        if (tvPayment != null) {
            StringBuilder paymentDetails = new StringBuilder();
            paymentDetails.append("📋 BOOKING SUMMARY\n");
            paymentDetails.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");

            if (hotel != null && !hotel.isEmpty()) {
                paymentDetails.append("🏨 Hotel: ").append(hotel).append("\n");
            }
            if (roomType != null && !roomType.isEmpty()) {
                paymentDetails.append("🛏️ Room: ").append(roomType).append("\n");
            }
            if (checkinDate != null && !checkinDate.isEmpty()) {
                paymentDetails.append("📅 Check-in: ").append(checkinDate).append("\n");
            }
            if (checkoutDate != null && !checkoutDate.isEmpty()) {
                paymentDetails.append("📅 Check-out: ").append(checkoutDate).append("\n");
            }
            if (guests != null && !guests.isEmpty()) {
                paymentDetails.append("👥 Guests: ").append(guests).append("\n");
            }
            if (includeBreakfast) {
                paymentDetails.append("🍳 Breakfast: ✅ Included\n");
            }

            paymentDetails.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

            tvPayment.setText(paymentDetails.toString());
        }

        // Display total amount prominently
        if (tvTotalAmount != null && totalPrice > 0) {
            tvTotalAmount.setText("💰 Total Amount: $ " + String.format("%,.2f", totalPrice));
            // Add some styling
            tvTotalAmount.setTextSize(20);
            tvTotalAmount.setTextColor(Color.parseColor("#FF6B35"));
        }

        // Update Pay button text with amount
        if (btnPay != null && totalPrice > 0) {
            btnPay.setText("💳 Pay $ " + String.format("%,.2f", totalPrice));
            // Style the button
            btnPay.setTextSize(16);
            btnPay.setAllCaps(false);
        }
    }

    private void setupCardNumberFormatting() {
        // Auto-format card number with spaces (XXXX XXXX XXXX XXXX)
        etCardNumber.addTextChangedListener(new TextWatcher() {
            private boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating) return;

                String text = s.toString().replaceAll("\\s", "");
                StringBuilder formatted = new StringBuilder();

                for (int i = 0; i < text.length(); i++) {
                    if (i > 0 && i % 4 == 0) {
                        formatted.append(" ");
                    }
                    formatted.append(text.charAt(i));
                }

                isUpdating = true;
                etCardNumber.setText(formatted.toString());
                etCardNumber.setSelection(formatted.length());
                isUpdating = false;

                // Auto-detect card type
                detectCardType(text);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void detectCardType(String cardNumber) {
        if (cardNumber.length() >= 2) {
            String firstTwo = cardNumber.substring(0, 2);
            if (firstTwo.equals("40") || firstTwo.equals("41") || firstTwo.equals("42") ||
                    firstTwo.equals("43") || firstTwo.equals("44") || firstTwo.equals("45") ||
                    firstTwo.equals("46") || firstTwo.equals("47") || firstTwo.equals("48") ||
                    firstTwo.equals("49")) {
                // Visa card detected
                if (!selectedCardType.equals("Visa")) {
                    rbVisa.setChecked(true);
                    rbMastercard.setChecked(false);
                    selectedCardType = "Visa";
                    updateCardSelection();
                }
            } else if (firstTwo.equals("51") || firstTwo.equals("52") || firstTwo.equals("53") ||
                    firstTwo.equals("54") || firstTwo.equals("55") ||
                    (Integer.parseInt(firstTwo) >= 22 && Integer.parseInt(firstTwo) <= 27)) {
                if (!selectedCardType.equals("Mastercard")) {
                    rbMastercard.setChecked(true);
                    rbVisa.setChecked(false);
                    selectedCardType = "Mastercard";
                    updateCardSelection();
                }
            }
        }
    }

    private void animateViews() {
        // Add subtle animations to make UI more engaging
        if (tvPayment != null) {
            ObjectAnimator fadeIn = ObjectAnimator.ofFloat(tvPayment, "alpha", 0f, 1f);
            fadeIn.setDuration(800);
            fadeIn.start();
        }

        if (btnPay != null) {
            ObjectAnimator slideUp = ObjectAnimator.ofFloat(btnPay, "translationY", 100f, 0f);
            slideUp.setDuration(600);
            slideUp.setInterpolator(new AccelerateDecelerateInterpolator());
            slideUp.start();
        }
    }

    private void setupSpinners() {
        // Setup Month Spinner with better formatting
        List<String> months = new ArrayList<>();
        months.add("Select Month");
        String[] monthNames = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        for (int i = 1; i <= 12; i++) {
            months.add(String.format("%02d - %s", i, monthNames[i-1]));
        }
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMonth.setAdapter(monthAdapter);

        // Setup Year Spinner
        List<String> years = new ArrayList<>();
        years.add("Select Year");
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear; i <= currentYear + 20; i++) {
            years.add(String.valueOf(i));
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spYear.setAdapter(yearAdapter);
    }

    private void setupCardTypeSelection() {
        // Handle Visa selection with animation
        if (llVisa != null) {
            llVisa.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    rbVisa.setChecked(true);
                    rbMastercard.setChecked(false);
                    selectedCardType = "Visa";
                    updateCardSelection();
                    animateCardSelection(llVisa);
                }
            });
        }

        if (llMastercard != null) {
            llMastercard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    rbMastercard.setChecked(true);
                    rbVisa.setChecked(false);
                    selectedCardType = "Mastercard";
                    updateCardSelection();
                    animateCardSelection(llMastercard);
                }
            });
        }

        if (rgPaymentMethods != null) {
            rgPaymentMethods.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(RadioGroup group, int checkedId) {
                    if (checkedId == R.id.rb_visa) {
                        selectedCardType = "Visa";
                        if (llVisa != null) animateCardSelection(llVisa);
                    } else if (checkedId == R.id.rb_mastercard) {
                        selectedCardType = "Mastercard";
                        if (llMastercard != null) animateCardSelection(llMastercard);
                    }
                    updateCardSelection();
                }
            });
        }
    }

    private void animateCardSelection(View selectedCard) {
        // Add a subtle pulse animation to selected card
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(selectedCard, "scaleX", 1f, 1.05f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(selectedCard, "scaleY", 1f, 1.05f, 1f);
        scaleX.setDuration(200);
        scaleY.setDuration(200);
        scaleX.start();
        scaleY.start();
    }

    private void updateCardSelection() {
        // Update UI based on selected card type with better visual feedback
        if (selectedCardType.equals("Visa")) {
            if (llVisa != null) {
                llVisa.setSelected(true);
                llVisa.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_blue_light));
            }
            if (llMastercard != null) {
                llMastercard.setSelected(false);
                llMastercard.setBackgroundColor(Color.TRANSPARENT);
            }
            // Update ImageViews if they exist (add subtle visual feedback)
            if (ivVisa != null) {
                ivVisa.setAlpha(1.0f);
                ivVisa.setScaleX(1.1f);
                ivVisa.setScaleY(1.1f);
            }
            if (ivMastercard != null) {
                ivMastercard.setAlpha(0.5f);
                ivMastercard.setScaleX(1.0f);
                ivMastercard.setScaleY(1.0f);
            }
        } else if (selectedCardType.equals("Mastercard")) {
            if (llMastercard != null) {
                llMastercard.setSelected(true);
                llMastercard.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_blue_light));
            }
            if (llVisa != null) {
                llVisa.setSelected(false);
                llVisa.setBackgroundColor(Color.TRANSPARENT);
            }
            // Update ImageViews if they exist (add subtle visual feedback)
            if (ivMastercard != null) {
                ivMastercard.setAlpha(1.0f);
                ivMastercard.setScaleX(1.1f);
                ivMastercard.setScaleY(1.1f);
            }
            if (ivVisa != null) {
                ivVisa.setAlpha(0.5f);
                ivVisa.setScaleX(1.0f);
                ivVisa.setScaleY(1.0f);
            }
        }
    }

    private void setupButtonListeners() {
        if (btnCancel != null) {
            btnCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Add animation before closing
                    ObjectAnimator fadeOut = ObjectAnimator.ofFloat(v, "alpha", 1f, 0.5f, 1f);
                    fadeOut.setDuration(200);
                    fadeOut.start();

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            finish();
                        }
                    }, 200);
                }
            });
        }

        if (btnPay != null) {
            btnPay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (validateForm()) {
                        processPayment();
                    }
                }
            });
        }
    }

    private boolean validateForm() {
        // Enhanced validation with better user feedback
        if (selectedCardType.isEmpty()) {
            showStyledToast("🔸 Please select a card type", Toast.LENGTH_SHORT);
            return false;
        }

        String cardNumber = etCardNumber.getText().toString().replaceAll("\\s", "");
        if (cardNumber.isEmpty()) {
            etCardNumber.setError("💳 Card number is required");
            etCardNumber.requestFocus();
            showStyledToast("Please enter your card number", Toast.LENGTH_SHORT);
            return false;
        }
        if (cardNumber.length() < 16) {
            etCardNumber.setError("💳 Card number must be at least 16 digits");
            etCardNumber.requestFocus();
            showStyledToast("Card number is too short", Toast.LENGTH_SHORT);
            return false;
        }

        if (spMonth.getSelectedItemPosition() == 0) {
            showStyledToast("📅 Please select expiration month", Toast.LENGTH_SHORT);
            return false;
        }

        if (spYear.getSelectedItemPosition() == 0) {
            showStyledToast("📅 Please select expiration year", Toast.LENGTH_SHORT);
            return false;
        }

        String cvn = etCvn.getText().toString().trim();
        if (cvn.isEmpty()) {
            etCvn.setError("🔒 CVN is required");
            etCvn.requestFocus();
            showStyledToast("Please enter CVN/CVC", Toast.LENGTH_SHORT);
            return false;
        }
        if (cvn.length() < 3 || cvn.length() > 4) {
            etCvn.setError("🔒 CVN must be 3 or 4 digits");
            etCvn.requestFocus();
            showStyledToast("Invalid CVN/CVC", Toast.LENGTH_SHORT);
            return false;
        }

        return true;
    }

    private void showStyledToast(String message, int duration) {
        Toast.makeText(this, message, duration).show();
    }

    private void processPayment() {
        // Get form data
        String cardType = selectedCardType;
        String cardNumber = etCardNumber.getText().toString().replaceAll("\\s", "");
        String expirationMonth = spMonth.getSelectedItem().toString().split(" - ")[0];
        String expirationYear = spYear.getSelectedItem().toString();
        String cvn = etCvn.getText().toString().trim();

        // Disable pay button to prevent double clicks with animation
        btnPay.setEnabled(false);
        btnPay.setText("🔄 Processing Payment...");

        // Add loading animation
        ObjectAnimator rotation = ObjectAnimator.ofFloat(btnPay, "rotation", 0f, 360f);
        rotation.setDuration(2000);
        rotation.setRepeatCount(ObjectAnimator.INFINITE);
        rotation.start();

        showStyledToast("💳 Processing your payment securely...", Toast.LENGTH_SHORT);

        // Get total amount for processing
        double totalAmount = getIntent().getDoubleExtra("totalPrice", 0.0);

        // Simulate payment processing delay (3 seconds for better UX)
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Stop animation
                rotation.cancel();
                btnPay.setRotation(0f);

                // Re-enable button with original amount
                btnPay.setEnabled(true);
                if (totalAmount > 0) {
                    btnPay.setText("💳 Pay $  " + String.format("%,.2f", totalAmount));
                } else {
                    btnPay.setText("💳 Pay Now");
                }

                // Show payment success dialog
                showPaymentSuccessDialog();
            }
        }, 3000); // 3 second delay for better UX
    }

    private void showPaymentSuccessDialog() {
        // Get booking details from intent
        String hotel = getIntent().getStringExtra("hotel");
        String roomType = getIntent().getStringExtra("roomType");
        double totalPrice = getIntent().getDoubleExtra("totalPrice", 0.0);

        // Create enhanced success message
        StringBuilder message = new StringBuilder();
        message.append("🎉 PAYMENT SUCCESSFUL! 🎉\n\n");
        message.append("Your booking has been confirmed successfully!\n\n");
        message.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

        if (hotel != null && !hotel.isEmpty()) {
            message.append("🏨 Hotel: ").append(hotel).append("\n");
        }
        if (roomType != null && !roomType.isEmpty()) {
            message.append("🛏️ Room: ").append(roomType).append("\n");
        }
        if (totalPrice > 0) {
            message.append("💰 Amount Paid: $ ").append(String.format("%,.2f", totalPrice)).append("\n");
        }

        message.append("💳 Payment Method: ").append(selectedCardType).append("\n");
        message.append("🔢 Card: ").append(maskCardNumber(etCardNumber.getText().toString().replaceAll("\\s", ""))).append("\n\n");
        message.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        message.append("✨ Thank you for choosing Araliya Hotels! ✨\n");
        message.append("📧 Confirmation details sent to your email.");

        // Create and show enhanced dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("🎊 Payment Successful!")
                .setMessage(message.toString())
                .setPositiveButton("🏠 Go to Home", (dialog, which) -> {
                    Intent intent = new Intent(CarddetailsActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("📋 View Bookings", (dialog, which) -> {
                    showStyledToast("📋 Redirecting to your bookings...", Toast.LENGTH_SHORT);
                    Intent intent = new Intent(CarddetailsActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setCancelable(false)
                .show();

        // Show celebration toast
        showStyledToast("🎉 Payment Successful! Welcome to Araliya Hotels! 🎉", Toast.LENGTH_LONG);
    }

    // Helper method to mask card number for display
    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() >= 4) {
            String lastFour = cardNumber.substring(cardNumber.length() - 4);
            return "**** **** **** " + lastFour;
        }
        return cardNumber;
    }

    @Override
    public void onBackPressed() {
        if (btnPay != null && !btnPay.isEnabled()) {
            showStyledToast("🔄 Payment is processing. Please wait...", Toast.LENGTH_SHORT);
        } else {
            super.onBackPressed();
        }
    }
}