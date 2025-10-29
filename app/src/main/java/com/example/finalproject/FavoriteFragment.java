package com.example.finalproject;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Locale;

public class FavoriteFragment extends Fragment {
    ArrayList<WordItem> wordList;
    RecyclerView recyclerView;
    TextToSpeech tts;

    String filename = "favoritewords.txt";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorite, container, false);

        filename = "favoritewords.txt";
        wordList = new ArrayList<WordItem>();

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        recyclerView.setAdapter(new WordAdapter(wordList, tts));

        tts = new TextToSpeech(getContext(), new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    tts.setLanguage(Locale.US);
                }
            }
        });

        try {
            FileInputStream fin = requireActivity().openFileInput(filename);
            int a;
            StringBuilder temp = new StringBuilder();
            while ((a = fin.read()) != -1) {
                temp.append((char) a);
            }
            fin.close();

            String[] entries = temp.toString().split("\n");
            for (String entry : entries) {
                if (entry.indexOf("---") != 0) {
                    String[] parts = entry.split("---", 2);
                    wordList.add(new WordItem(parts[0], parts[1]));
                }
            }
        }
        catch (Exception e) {
            Log.e("ERROR", e.toString());
        }

        return view;
    }

    private static class WordItem {
        String word;
        String definition;

        public WordItem(String word, String definition) {
            this.word = word;
            this.definition = definition;
        }
    }

    private class WordAdapter extends RecyclerView.Adapter<WordAdapter.WordViewHolder> {
        private ArrayList<WordItem> wordList;
        private TextToSpeech tts;

        public WordAdapter(ArrayList<WordItem> wordList, TextToSpeech tts) {
            this.wordList = wordList;
            this.tts = tts;
        }

        public class WordViewHolder extends RecyclerView.ViewHolder {
            TextView wordText, definitionText;
            ImageView audioImage;

            public WordViewHolder(View itemView) {
                super(itemView);

                wordText = itemView.findViewById(R.id.wordText);
                definitionText = itemView.findViewById(R.id.definitionText);
                audioImage = itemView.findViewById(R.id.audioImage);
            }
        }

        @Override
        public WordViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.word, parent, false);
            return new WordViewHolder(v);
        }

        @Override
        public void onBindViewHolder(WordViewHolder holder, int position) {
            WordItem item = wordList.get(position);
            holder.wordText.setText(item.word);
            holder.definitionText.setText(item.definition);

            holder.audioImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (tts != null) {
                        holder.audioImage.setImageResource(R.drawable.soundbite_icon);
                        holder.audioImage.setEnabled(false);

                        tts.speak(item.word, TextToSpeech.QUEUE_FLUSH, null, "UTTERANCE_ID");

                        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                            @Override
                            public void onStart(String utteranceId) {}

                            @Override
                            public void onDone(String utteranceId) {
                                requireActivity().runOnUiThread((new Runnable() {
                                    @Override
                                    public void run() {
                                        holder.audioImage.setImageResource(R.drawable.audio_icon);
                                        holder.audioImage.setEnabled(true);
                                    }
                                }));
                            }

                            @Override
                            public void onError(String utteranceId) {}
                        });
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return wordList.size();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}