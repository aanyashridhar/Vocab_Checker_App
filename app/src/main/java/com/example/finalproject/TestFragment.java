package com.example.finalproject;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import java.io.FileInputStream;
import java.util.ArrayList;

public class TestFragment extends Fragment {
    private RadioGroup radioGroup;
    private RecyclerView recyclerView;
    private RadioButton correctButton, incorrectButton;
    private ArrayList<WordItem> wordList;
    private WordAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_test, container, false);

        wordList = new ArrayList<WordItem>();

        radioGroup = view.findViewById(R.id.radioGroupLearned);
        recyclerView = view.findViewById(R.id.recyclerViewLearned);
        correctButton = view.findViewById(R.id.correctButton);
        incorrectButton = view.findViewById(R.id.incorrectButton);

        recyclerView.setLayoutManager( new LinearLayoutManager(getContext()));
        adapter = new WordAdapter(wordList);
        recyclerView.setAdapter(adapter);

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.correctButton) {
                    read("correctwords.txt");
                }
                else if (checkedId == R.id.incorrectButton) {
                    read("incorrectwords.txt");
                }
            }
        });

        correctButton.setChecked(true);

        return view;
    }

    private void read(String filename) {
        wordList.clear();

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
                if (entry.contains("---")) {
                    String[] parts = entry.split("---", 2);
                    wordList.add(new WordItem(parts[0], parts[1]));
                }
            }
        }
        catch (Exception e) {
            Log.e("ERROR", e.toString());
        }

        adapter.notifyDataSetChanged();
    }

    private static class WordItem {
        String word;
        String definition;

        WordItem(String word, String definition) {
            this.word = word;
            this.definition = definition;
        }
    }

    private class WordAdapter extends RecyclerView.Adapter<WordAdapter.WordViewHolder> {
        private ArrayList<WordItem> wordList;
        private TextToSpeech tts;

        WordAdapter(ArrayList<WordItem> wordList) {
            this.wordList = wordList;
            this.tts = new TextToSpeech(requireContext(), status -> {});
        }

        class WordViewHolder extends RecyclerView.ViewHolder {
            TextView wordText, definitionText;
            ImageView audioImage;

            WordViewHolder(View itemView) {
                super(itemView);
                wordText = itemView.findViewById(R.id.wordText);
                definitionText = itemView.findViewById(R.id.definitionText);
                audioImage = itemView.findViewById(R.id.audioImage);
            }
        }

        @Override
        public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.word, parent, false);
            return new WordViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {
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
        if (adapter != null && adapter.tts != null) {
            adapter.tts.stop();
            adapter.tts.shutdown();
        }
        super.onDestroy();
    }
}