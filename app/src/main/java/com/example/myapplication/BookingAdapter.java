package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class BookingAdapter extends ArrayAdapter<BookingModel> {

    public BookingAdapter(Context context, List<BookingModel> bookings) {
        super(context, 0, bookings);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.booking_item, parent, false);
        }

        TextView txtItemRoute = convertView.findViewById(R.id.txtItemRoute);
        TextView txtItemPassenger = convertView.findViewById(R.id.txtItemPassenger);
        TextView txtItemDetails = convertView.findViewById(R.id.txtItemDetails);
        TextView txtItemPrice = convertView.findViewById(R.id.txtItemPrice);

        BookingModel booking = getItem(position);
        if (booking != null) {
            txtItemRoute.setText(booking.getRoute());
            txtItemPassenger.setText("Passenger: " + booking.getPassengerName() + " (" + booking.getFlightClass() + ")");
            String baggageText = booking.isExtraBaggage() ? "Yes (+20kg)" : "No";
            txtItemDetails.setText("Seats: " + booking.getPassengerCount() + " | Extra Baggage: " + baggageText);

            NumberFormat rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));
            txtItemPrice.setText("Total: Rp " + rupiahFormat.format(booking.getTotalPrice()));
        }
        return convertView;
    }
}