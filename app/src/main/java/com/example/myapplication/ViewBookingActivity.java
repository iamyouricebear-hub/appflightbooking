package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class ViewBookingActivity extends AppCompatActivity {

    private ListView listBooking;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_booking);

        listBooking = findViewById(R.id.listBooking);
        db = FirebaseFirestore.getInstance();

        loadBookingsFromFirestore();

        listBooking.setOnItemClickListener((parent, view, position, id) -> {
            BookingModel selected = (BookingModel) parent.getItemAtPosition(position);

            Intent intent = new Intent(ViewBookingActivity.this, DetailBookingActivity.class);
            intent.putExtra("bookingId", selected.getBookingId());
            intent.putExtra("passengerName", selected.getPassengerName());
            intent.putExtra("route", selected.getRoute());
            intent.putExtra("flightClass", selected.getFlightClass());
            intent.putExtra("passengerCount", selected.getPassengerCount());
            intent.putExtra("extraBaggage", selected.isExtraBaggage());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookingsFromFirestore();
    }

    private void loadBookingsFromFirestore() {
        db.collection("Bookings").get().addOnCompleteListener(task -> {
            List<BookingModel> bookingList = new ArrayList<>();
            if (task.isSuccessful()) {
                for (QueryDocumentSnapshot document : task.getResult()) {
                    BookingModel booking = document.toObject(BookingModel.class);
                    bookingList.add(booking);
                }
                BookingAdapter adapter = new BookingAdapter(ViewBookingActivity.this, bookingList);
                listBooking.setAdapter(adapter);
            } else {
                Log.e("FIRESTORE_ERR", "Error getting documents: ", task.getException());
                Toast.makeText(this, "Failed to load bookings", Toast.LENGTH_SHORT).show();
            }
        });
    }
}