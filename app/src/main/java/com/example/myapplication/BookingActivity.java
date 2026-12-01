package com.example.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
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
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class BookingActivity extends AppCompatActivity {

    private TextView txtWelcomeUser, txtPassengerCount;
    private EditText editPassengerName;
    private Spinner spinnerRoute;
    private RadioButton radioEconomy, radioBusiness;
    private SeekBar seekBarPassengers;
    private CheckBox checkExtraBaggage;
    private Button btnBookFlight, btnViewBookings;

    private FirebaseFirestore db;
    private int passengerCount = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        db = FirebaseFirestore.getInstance();

        txtWelcomeUser = findViewById(R.id.txtWelcomeUser);
        txtPassengerCount = findViewById(R.id.txtPassengerCount);
        editPassengerName = findViewById(R.id.editPassengerName);
        spinnerRoute = findViewById(R.id.spinnerRoute);
        radioEconomy = findViewById(R.id.radioEconomy);
        radioBusiness = findViewById(R.id.radioBusiness);
        seekBarPassengers = findViewById(R.id.seekBarPassengers);
        checkExtraBaggage = findViewById(R.id.checkExtraBaggage);
        btnBookFlight = findViewById(R.id.btnBookFlight);
        btnViewBookings = findViewById(R.id.btnViewBookings);

        // Tampilkan email user dari Intent Login
        String userEmail = getIntent().getStringExtra("USER_EMAIL");
        if (userEmail != null) {
            txtWelcomeUser.setText("Logged in as: " + userEmail);
        }

        // Isi pilihan rute pada Spinner
        String[] routes = {
                "Jakarta (CGK) - Bali (DPS)",
                "Jakarta (CGK) - Singapore (SIN)",
                "Surabaya (SUB) - Jakarta (CGK)",
                "Bandung (BDO) - Yogyakarta (YIA)"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, routes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRoute.setAdapter(adapter);

        // Listener SeekBar (nilai 1 sampai 5)
        seekBarPassengers.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                passengerCount = progress + 1;
                txtPassengerCount.setText("Number of Passengers: " + passengerCount);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Tombol Simpan ke Firestore
        btnBookFlight.setOnClickListener(v -> saveBookingToFirestore());

        // Tombol Lihat Daftar Booking (nanti disambungkan ke ViewBookingActivity setelah merge)
        btnViewBookings.setOnClickListener(v -> {
            Toast.makeText(this, "Will open ViewBookingActivity after merge!", Toast.LENGTH_SHORT).show();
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

        // Generate ID dokumen otomatis dari Firestore
        DocumentReference newDocRef = db.collection("Bookings").document();
        String bookingId = newDocRef.getId();

        BookingModel booking = new BookingModel(
                bookingId,
                name,
                selectedRoute,
                flightClass,
                passengerCount,
                extraBaggage
        );

        newDocRef.set(booking)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Flight Booked! ID: " + bookingId, Toast.LENGTH_SHORT).show();
                    editPassengerName.setText("");
                    seekBarPassengers.setProgress(0);
                    checkExtraBaggage.setChecked(false);
                    radioEconomy.setChecked(true);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Booking Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}