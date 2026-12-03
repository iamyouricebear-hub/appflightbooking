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
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.NumberFormat;
import java.util.Locale;

public class DetailBookingActivity extends AppCompatActivity {

    private TextView txtDetailBookingId, txtDetailPassengers, txtDetailTotalPrice;
    private EditText editDetailName;
    private Spinner spinnerDetailRoute;
    private RadioButton radioDetailEconomy, radioDetailBusiness;
    private SeekBar seekBarDetailPassengers;
    private CheckBox checkDetailBaggage;
    private Button btnUpdateBooking, btnDeleteBooking;

    private FirebaseFirestore db;
    private String bookingId;
    private int passengerCount = 1;
    private int totalPrice = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_booking);

        db = FirebaseFirestore.getInstance();

        txtDetailBookingId = findViewById(R.id.txtDetailBookingId);
        txtDetailPassengers = findViewById(R.id.txtDetailPassengers);
        txtDetailTotalPrice = findViewById(R.id.txtDetailTotalPrice);
        editDetailName = findViewById(R.id.editDetailName);
        spinnerDetailRoute = findViewById(R.id.spinnerDetailRoute);
        radioDetailEconomy = findViewById(R.id.radioDetailEconomy);
        radioDetailBusiness = findViewById(R.id.radioDetailBusiness);
        seekBarDetailPassengers = findViewById(R.id.seekBarDetailPassengers);
        checkDetailBaggage = findViewById(R.id.checkDetailBaggage);
        btnUpdateBooking = findViewById(R.id.btnUpdateBooking);
        btnDeleteBooking = findViewById(R.id.btnDeleteBooking);

        String[] routes = {
                "Jakarta (CGK) - Bali (DPS)",
                "Jakarta (CGK) - Singapore (SIN)",
                "Surabaya (SUB) - Jakarta (CGK)",
                "Bandung (BDO) - Yogyakarta (YIA)"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, routes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDetailRoute.setAdapter(adapter);

        Intent intent = getIntent();
        bookingId = intent.getStringExtra("bookingId");
        String name = intent.getStringExtra("passengerName");
        String route = intent.getStringExtra("route");
        String flightClass = intent.getStringExtra("flightClass");
        passengerCount = intent.getIntExtra("passengerCount", 1);
        boolean extraBaggage = intent.getBooleanExtra("extraBaggage", false);

        txtDetailBookingId.setText("Booking ID: " + bookingId);
        editDetailName.setText(name);
        if (route != null) {
            int spinnerPos = adapter.getPosition(route);
            if (spinnerPos >= 0) spinnerDetailRoute.setSelection(spinnerPos);
        }
        if ("Business".equals(flightClass)) {
            radioDetailBusiness.setChecked(true);
        } else {
            radioDetailEconomy.setChecked(true);
        }
        seekBarDetailPassengers.setProgress(passengerCount - 1);
        txtDetailPassengers.setText("Number of Passengers: " + passengerCount);
        checkDetailBaggage.setChecked(extraBaggage);

        // Hitung harga awal berdasarkan data lama yang dibuka
        calculateDetailPrice();

        // Pasang listener agar harga otomatis berubah saat komponen diedit
        spinnerDetailRoute.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                calculateDetailPrice();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        radioDetailEconomy.setOnCheckedChangeListener((buttonView, isChecked) -> calculateDetailPrice());
        radioDetailBusiness.setOnCheckedChangeListener((buttonView, isChecked) -> calculateDetailPrice());
        checkDetailBaggage.setOnCheckedChangeListener((buttonView, isChecked) -> calculateDetailPrice());

        seekBarDetailPassengers.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                passengerCount = progress + 1;
                txtDetailPassengers.setText("Number of Passengers: " + passengerCount);
                calculateDetailPrice();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnUpdateBooking.setOnClickListener(v -> {
            if (bookingId == null) return;
            String updatedName = editDetailName.getText().toString().trim();
            if (TextUtils.isEmpty(updatedName)) {
                editDetailName.setError("Passenger name is required");
                return;
            }

            String updatedRoute = spinnerDetailRoute.getSelectedItem().toString();
            String updatedClass = radioDetailBusiness.isChecked() ? "Business" : "Economy";
            boolean updatedBaggage = checkDetailBaggage.isChecked();

            BookingModel updatedBooking = new BookingModel(
                    bookingId, updatedName, updatedRoute, updatedClass, passengerCount, updatedBaggage, totalPrice
            );

            db.collection("Bookings").document(bookingId)
                    .set(updatedBooking)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Booking Updated!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Update Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        btnDeleteBooking.setOnClickListener(v -> {
            if (bookingId == null) return;
            db.collection("Bookings").document(bookingId)
                    .delete()
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Flight Cancelled & Deleted!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Delete Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    private void calculateDetailPrice() {
        String selectedRoute = spinnerDetailRoute.getSelectedItem().toString();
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

        if (radioDetailBusiness.isChecked()) {
            basePrice = (int) (basePrice * 1.5);
        }

        totalPrice = basePrice * passengerCount;

        if (checkDetailBaggage.isChecked()) {
            totalPrice += 250000;
        }

        NumberFormat rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        txtDetailTotalPrice.setText("Total Price: Rp " + rupiahFormat.format(totalPrice));
    }
}