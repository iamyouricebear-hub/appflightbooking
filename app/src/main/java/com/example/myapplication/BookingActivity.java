package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.NumberFormat;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    private TextView txtWelcomeUser, txtPassengerCount, txtTotalPrice;
    private EditText editPassengerName;
    private Spinner spinnerRoute;
    private RadioGroup radioGroupClass;
    private RadioButton radioEconomy, radioBusiness;
    private SeekBar seekBarPassengers;
    private CheckBox checkExtraBaggage;
    private Button btnBookFlight, btnViewBookings;

    private FirebaseFirestore db;
    private int passengerCount = 1;
    private int totalPrice = 1200000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        db = FirebaseFirestore.getInstance();

        txtWelcomeUser = findViewById(R.id.txtWelcomeUser);
        txtPassengerCount = findViewById(R.id.txtPassengerCount);
        txtTotalPrice = findViewById(R.id.txtTotalPrice);
        editPassengerName = findViewById(R.id.editPassengerName);
        spinnerRoute = findViewById(R.id.spinnerRoute);
        radioGroupClass = findViewById(R.id.radioGroupClass);
        radioEconomy = findViewById(R.id.radioEconomy);
        radioBusiness = findViewById(R.id.radioBusiness);
        seekBarPassengers = findViewById(R.id.seekBarPassengers);
        checkExtraBaggage = findViewById(R.id.checkExtraBaggage);
        btnBookFlight = findViewById(R.id.btnBookFlight);
        btnViewBookings = findViewById(R.id.btnViewBookings);

        String userEmail = getIntent().getStringExtra("USER_EMAIL");
        if (userEmail != null) {
            txtWelcomeUser.setText("Logged in as: " + userEmail);
        }

        String[] routes = {
                "Jakarta (CGK) - Bali (DPS)",
                "Jakarta (CGK) - Singapore (SIN)",
                "Surabaya (SUB) - Jakarta (CGK)",
                "Bandung (BDO) - Yogyakarta (YIA)"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, routes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRoute.setAdapter(adapter);

        spinnerRoute.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                calculateTotalPrice();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        radioGroupClass.setOnCheckedChangeListener((group, checkedId) -> calculateTotalPrice());
        checkExtraBaggage.setOnCheckedChangeListener((buttonView, isChecked) -> calculateTotalPrice());

        seekBarPassengers.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                passengerCount = progress + 1;
                txtPassengerCount.setText("Number of Passengers: " + passengerCount);
                calculateTotalPrice();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Hitung harga awal saat halaman pertama kali dibuka
        calculateTotalPrice();

        btnBookFlight.setOnClickListener(v -> saveBookingToFirestore());

        btnViewBookings.setOnClickListener(v -> {
            startActivity(new Intent(BookingActivity.this, ViewBookingActivity.class));
        });
    }

    private void saveBookingToFirestore() {
        String name = editPassengerName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            editPassengerName.setError("Passenger name is required");
            return;
        }

        String selectedRoute = spinnerRoute.getSelectedItem().toString();
        String flightClass = radioBusiness.isChecked() ? "Business" : "Economy";
        boolean extraBaggage = checkExtraBaggage.isChecked();

        DocumentReference newDocRef = db.collection("Bookings").document();
        String bookingId = newDocRef.getId();

        BookingModel booking = new BookingModel(
                bookingId, name, selectedRoute, flightClass, passengerCount, extraBaggage, totalPrice
        );

        newDocRef.set(booking)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Flight Booked! ID: " + bookingId, Toast.LENGTH_SHORT).show();
                    editPassengerName.setText("");
                    seekBarPassengers.setProgress(0);
                    checkExtraBaggage.setChecked(false);
                    radioEconomy.setChecked(true);
                    calculateTotalPrice();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Booking Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void calculateTotalPrice() {
        if (spinnerRoute.getSelectedItem() == null) return;

        String selectedRoute = spinnerRoute.getSelectedItem().toString();
        int basePrice = 1000000;

        if (selectedRoute.contains("Bali")) {
            basePrice = 1200000;
        } else if (selectedRoute.contains("Singapore")) {
            basePrice = 1800000;
        } else if (selectedRoute.contains("Surabaya")) {
            basePrice = 950000;
        } else if (selectedRoute.contains("Yogyakarta")) {
            basePrice = 750000;
        }

        if (radioBusiness.isChecked()) {
            basePrice = (int) (basePrice * 1.5);
        }

        totalPrice = basePrice * passengerCount;

        if (checkExtraBaggage.isChecked()) {
            totalPrice += 250000;
        }

        NumberFormat rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        txtTotalPrice.setText("Total Price: Rp " + rupiahFormat.format(totalPrice));
    }
}