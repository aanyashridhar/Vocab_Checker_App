package com.example.finalproject;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {
    MainToHome mainToHome;
    TextView questionText;
    Button submitButton;
    RadioGroup radioGroup;
    RadioButton defText1, defText2, defText3, defText4, correct;
    ImageView checkImage, nextImage, favoriteImage;
    DatabaseReference databaseReference;

    String favFilename;
    String word;
    int currentFavorite;
    String today;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        questionText = view.findViewById(R.id.questionText);
        submitButton = view.findViewById(R.id.submitButton);
        radioGroup = view.findViewById(R.id.radioGroup);
        defText1 = view.findViewById(R.id.defText1);
        defText2 = view.findViewById(R.id.defText2);
        defText3 = view.findViewById(R.id.defText3);
        defText4 = view.findViewById(R.id.defText4);
        checkImage = view.findViewById(R.id.checkImage);
        nextImage = view.findViewById(R.id.nextImage);
        favoriteImage = view.findViewById(R.id.favoriteImage);

        favFilename = "favoritewords.txt";

        today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        showLoading();

        nextImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoading();
                submitButton.setEnabled(false);
                mainToHome.newQuestion();
            }
        });

        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String filename = "";

                defText1.setEnabled(false);
                defText2.setEnabled(false);
                defText3.setEnabled(false);
                defText4.setEnabled(false);

                int chosenIndex = radioGroup.getCheckedRadioButtonId();
                RadioButton choice = requireView().findViewById(chosenIndex);

                if (choice != null && correct != null) {
                    if (choice.getText().toString().equals(correct.getText().toString())) {
                        checkImage.setImageResource(R.drawable.correct_icon);
                        choice.setTextColor(Color.parseColor("#4CAF50"));
                        filename = "correctwords.txt";
                    } else {
                        checkImage.setImageResource(R.drawable.incorrect_icon);
                        choice.setTextColor(Color.parseColor("#F44336"));
                        correct.setTextColor(Color.parseColor("#4CAF50"));
                        filename = "incorrectwords.txt";
                    }
                }

                try {
                    FileOutputStream fos = requireActivity().openFileOutput(filename, Context.MODE_APPEND);
                    String data = word + "---" + correct.getText().toString() + "\n";
                    fos.write(data.getBytes());
                    fos.flush();
                    fos.close();
                }
                catch (Exception e) {
                    Log.e("ERROR", e.toString());
                }

                submitButton.setEnabled(false);
                nextImage.setImageResource(R.drawable.next_icon);

                databaseReference = FirebaseDatabase.getInstance().getReference("dailyCounts").child(today);
                databaseReference.runTransaction(new Transaction.Handler() {
                    @NonNull
                    @Override
                    public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                        Integer current = currentData.getValue(Integer.class);

                        if (current == null){
                            currentData.setValue(1);
                        }
                        else {
                            currentData.setValue(current + 1);
                        }

                        return Transaction.success(currentData);
                    }

                    @Override
                    public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {

                    }
                });
            }
        });

        favoriteImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    if (currentFavorite == R.drawable.favorite_unclicked_icon) {
                        FileOutputStream fos = requireActivity().openFileOutput(favFilename, Context.MODE_APPEND);
                        String data = word + "---" + correct.getText().toString() + "\n";
                        fos.write(data.getBytes());
                        fos.flush();
                        fos.close();

                        favoriteImage.setImageResource(R.drawable.favorite_clicked_icon);
                        currentFavorite = R.drawable.favorite_clicked_icon;
                    }
                    else {
                        FileInputStream fin = requireActivity().openFileInput(favFilename);
                        int a;
                        StringBuilder temp = new StringBuilder();
                        while ((a = fin.read()) != -1) {
                            temp.append((char) a);
                        }
                        fin.close();

                        String[] entries = temp.toString().split("\n");

                        StringBuilder updatedContent = new StringBuilder();
                        for (int i = 0; i < entries.length - 1; i++) {
                            if (entries[i].contains("---")) {
                                updatedContent.append(entries[i]).append("\n");
                            }
                        }

                        FileOutputStream fos = requireActivity().openFileOutput(favFilename, Context.MODE_PRIVATE);
                        fos.write(updatedContent.toString().getBytes());
                        fos.flush();
                        fos.close();

                        favoriteImage.setImageResource(R.drawable.favorite_unclicked_icon);
                        currentFavorite = R.drawable.favorite_unclicked_icon;
                    }
                }
                catch (Exception e) {
                    Log.e("ERROR", e.toString());
                }
            }
        });

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                submitButton.setEnabled(true);
            }
        });

        return view;
    }

    public void showNewQuestion(String word, String a, String b, String c, String d) {
        questionText.setText(word);

        ArrayList<String> scrambleDefs = new ArrayList<>();
        scrambleDefs.add(a);
        scrambleDefs.add(b);
        scrambleDefs.add(c);
        scrambleDefs.add(d);
        Collections.shuffle(scrambleDefs);

        defText1.setText(scrambleDefs.get(0));
        defText2.setText(scrambleDefs.get(1));
        defText3.setText(scrambleDefs.get(2));
        defText4.setText(scrambleDefs.get(3));

        int correctIndex = scrambleDefs.indexOf(a);
        correct = getCorresponding(correctIndex);

        this.word = word;

        defText1.setEnabled(true);
        defText2.setEnabled(true);
        defText3.setEnabled(true);
        defText4.setEnabled(true);

        favoriteImage.setImageResource(R.drawable.favorite_unclicked_icon);
        currentFavorite = R.drawable.favorite_unclicked_icon;
    }

    public void showLoading() {
        questionText.setText("Loading...");

        defText1.setText("Loading...");
        defText2.setText("Loading...");
        defText3.setText("Loading...");
        defText4.setText("Loading...");

        defText1.setEnabled(false);
        defText2.setEnabled(false);
        defText3.setEnabled(false);
        defText4.setEnabled(false);

        defText1.setTextColor(Color.BLACK);
        defText2.setTextColor(Color.BLACK);
        defText3.setTextColor(Color.BLACK);
        defText4.setTextColor(Color.BLACK);

        checkImage.setImageResource(android.R.drawable.menuitem_background);
        favoriteImage.setImageResource(android.R.drawable.menuitem_background);
        nextImage.setImageResource(android.R.drawable.menuitem_background);

        submitButton.setEnabled(false);

        radioGroup.clearCheck();
    }

    public RadioButton getCorresponding(int index) {
        switch (index) {
            case 0:
                return defText1;
            case 1:
                return defText2;
            case 2:
                return defText3;
            case 3:
                return defText4;
            default:
                return null;
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mainToHome = (MainToHome) context;
    }

    public interface MainToHome {
        public void newQuestion();
    }
}