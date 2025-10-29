package com.example.finalproject;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.applandeo.materialcalendarview.CalendarView;
import com.applandeo.materialcalendarview.EventDay;
import com.applandeo.materialcalendarview.listeners.OnDayClickListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ProgressFragment extends Fragment {
    CalendarView calendarView;
    TextView countText;
    DatabaseReference databaseReference;

    String today;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);

        calendarView = view.findViewById(R.id.calendarView);
        countText = view.findViewById(R.id.countText);

        Calendar minDate = Calendar.getInstance();
        minDate.set(Calendar.DAY_OF_MONTH, 1);
        minDate.set(Calendar.HOUR_OF_DAY, 0);
        minDate.set(Calendar.MINUTE, 0);
        minDate.set(Calendar.SECOND, 0);
        minDate.set(Calendar.MILLISECOND, 0);

        Calendar maxDate = Calendar.getInstance();
        maxDate.set(Calendar.DAY_OF_MONTH, maxDate.getActualMaximum(Calendar.DAY_OF_MONTH));
        maxDate.set(Calendar.HOUR_OF_DAY, 23);
        maxDate.set(Calendar.MINUTE, 59);
        maxDate.set(Calendar.SECOND, 59);
        maxDate.set(Calendar.MILLISECOND, 999);

        calendarView.setMinimumDate(minDate);
        calendarView.setMaximumDate(maxDate);
        calendarView.setSwipeEnabled(false);

        try {
            calendarView.setDate(Calendar.getInstance());
        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }

        today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        databaseReference = FirebaseDatabase.getInstance().getReference("dailyCounts");

        databaseReference.child(today).addListenerForSingleValueEvent(new ValueEventListener() {
            public void onDataChange(DataSnapshot snapshot) {
                Integer c = snapshot.getValue(Integer.class);

                if (c == null) {
                    countText.setText("Words learned: " + 0);
                }
                else {
                    countText.setText("Words learned: " + c);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            public void onDataChange(DataSnapshot snapshot) {
                ArrayList<EventDay> events = new ArrayList<EventDay>();
                ArrayList<String> dates = new ArrayList<String>();

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    String date = dataSnapshot.getKey();
                    Integer count = dataSnapshot.getValue(Integer.class);
                    Calendar calendar = Calendar.getInstance();

                    dates.add(date);

                    try {
                        calendar.setTime(new SimpleDateFormat("yyyy-MM-dd").parse(date));
                    }
                    catch (Exception e) {
                        Log.e("ERROR", e.toString());
                    }

                    if (count != null && count > 0) {
                        events.add(new EventDay(calendar, R.drawable.green_dot_icon));
                    }
                    else {
                        events.add(new EventDay(calendar, R.drawable.red_dot_icon));
                    }
                }

                Calendar cal = Calendar.getInstance();
                int dayOfMonth = cal.get(Calendar.DAY_OF_MONTH);

                for (int i = 1; i < dayOfMonth; i++) {
                    Calendar c = Calendar.getInstance();
                    c.set(Calendar.DAY_OF_MONTH, i);

                    String d = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(c.getTime());

                    if (dates.indexOf(d) == -1) {
                        events.add(new EventDay(c, R.drawable.red_dot_icon));
                    }
                }

                calendarView.setEvents(events);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        calendarView.setOnDayClickListener(new OnDayClickListener() {
            @Override
            public void onDayClick(@NonNull EventDay eventDay) {
                String date = new SimpleDateFormat("yyyy-MM-dd").format(eventDay.getCalendar().getTime());

                databaseReference.child(date).addListenerForSingleValueEvent(new ValueEventListener() {
                    public void onDataChange(DataSnapshot snapshot) {
                        Integer c = snapshot.getValue(Integer.class);

                        if (c == null) {
                            countText.setText("Words learned: " + 0);
                        }
                        else {
                            countText.setText("Words learned: " + c);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
            }
        });

        return view;
    }
}