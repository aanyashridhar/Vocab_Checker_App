package com.example.finalproject;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.navigation.NavigationView;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.concurrent.atomic.AtomicInteger;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, HomeFragment.MainToHome {
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    Toolbar toolbar;
    FragmentManager fragmentManager;

    String apiKey;
    String[] words;
    String[] definitions;
    AtomicInteger completed;
    AtomicInteger failed;
    HomeFragment currentHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.main);
        navigationView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);

        //apiKey = "9a036784-c8c5-47ca-a6dc-f86f32de18ea"; OLD - RAN OUT OF TOKENS :(
        apiKey = "6ec03f3a-0560-401a-8794-8a1821bdbb17";

        words = new String[4];
        definitions = new String[4];
        completed = new AtomicInteger(0);
        failed = new AtomicInteger(0);

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        fragmentManager = getSupportFragmentManager();

        currentHome = new HomeFragment();
        fragmentManager.beginTransaction().replace(R.id.frame, currentHome).commit();
        newQuestion();

        navigationView.bringToFront();
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen((GravityCompat.START))) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                }
            }
        });

        /*try {     IN CASE YOU NEED TO MANUALLY REMOVE A WORD FROM FILE STORAGE
            FileInputStream fin = openFileInput("");     INSERT FILE NAME
            BufferedReader reader = new BufferedReader(new InputStreamReader(fin));
            StringBuilder updatedContent = new StringBuilder();

            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("")) {     INSERT WORD TO REMOVE
                    updatedContent.append(line).append("\n");
                }
            }
            reader.close();
            fin.close();

            FileOutputStream fos = openFileOutput("", Context.MODE_PRIVATE);    INSERT FILE NAME
            fos.write(updatedContent.toString().getBytes());
            fos.close();

        } catch (Exception e) {
            Log.e("ERROR", e.toString());
        }*/
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        int id = menuItem.getItemId();

        if (id == R.id.nav_home) {
            if (currentHome == null) {
                currentHome = new HomeFragment();
                fragmentManager.beginTransaction().replace(R.id.frame, currentHome).commit();
            }

            newQuestion();
        }
        else if (id == R.id.nav_favorite) {
            currentHome = null;
            fragmentManager.beginTransaction().replace(R.id.frame, new FavoriteFragment()).commit();
        }
        else if (id == R.id.nav_progress) {
            currentHome = null;
            fragmentManager.beginTransaction().replace(R.id.frame, new ProgressFragment()).commit();
        }
        else if (id == R.id.nav_test) {
            currentHome = null;
            fragmentManager.beginTransaction().replace(R.id.frame, new TestFragment()).commit();
        }

        drawerLayout.closeDrawer(GravityCompat.START);

        return true;
    }

    @Override
    public void newQuestion() {
        completed.set(0);
        failed.set(0);

        for (int i = 0; i < 4; i++) {
            AsyncThread thread = new AsyncThread(i);
            thread.execute();
        }
    }

    public class AsyncThread extends AsyncTask<Void, Void, String> {
        private int threadIndex;

        public AsyncThread(int index) {
            threadIndex = index;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("https://api.apiverve.com/v1/randomwords");
                URLConnection connection = url.openConnection();
                connection.setRequestProperty("X-API-Key", apiKey);
                InputStream stream = connection.getInputStream();
                InputStreamReader streamReader = new InputStreamReader(stream);
                BufferedReader reader = new BufferedReader(streamReader);
                StringBuilder builder = new StringBuilder();

                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
                reader.close();

                return builder.toString();
            }
            catch (Exception e) {
                Log.e("ERROR", e.toString());

                failed.getAndIncrement();

                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null) {
                try {
                    JSONObject data = null;
                    data = new JSONObject(result);
                    words[threadIndex] = data.getJSONObject("data").getString("word");
                    definitions[threadIndex] = data.getJSONObject("data").getJSONArray("definitions").getString(0);
                } catch (Exception e) {
                    Log.e("ERROR", e.toString());

                    failed.getAndIncrement();
                }
            }

            if (completed.incrementAndGet() == 4) {
                if (failed.get() > 0) {
                    Log.d("BACKUP", "API failed, relying on hardcoded questions");

                    String[][] questions = {
                            {"dog", "a domestic animal", "a fruit", "a planet", "a city"},
                            {"gravity", "the force that attracts a body toward the center of the earth", "a dish", "a tree", "a festival"},
                            {"photosynthesis", "the process by which green plants use sunlight to synthesize food", "a dance style", "a painting technique", "a mode of transport"},
                            {"volcano", "a mountain that erupts lava", "a musical instrument", "a famous landmark in France", "a type of fish"},
                            {"neuron", "a nerve cell that transmits signals", "a kind of pasta", "a programming language", "a musical note"},
                            {"oxygen", "a gas essential for breathing", "a city in Canada", "a historical treaty", "a breed of horse"},
                            {"democracy", "a system of government by the whole population", "a flavor of ice cream", "an app", "a mythological creature"},
                            {"algorithm", "a process or set of rules to solve a problem", "a hairstyle", "a sports technique", "a currency"}
                    };

                    int index = (int)(Math.random() * questions.length);
                    String[] question = questions[index];

                    if (currentHome != null && currentHome.isVisible()) {
                        currentHome.showNewQuestion(question[0], question[1], question[2], question[3], question[4]);
                    }
                }
                else {
                    Log.d("SENT", "Got a word & 4 definitions");

                    /*if (currentHome == null) {
                        currentHome = new HomeFragment();
                        fragmentManager.beginTransaction().replace(R.id.frame, currentHome).commit();
                        fragmentManager.executePendingTransactions();
                    }*/

                    if (currentHome != null && currentHome.isVisible()) {
                        currentHome.showNewQuestion(words[0], definitions[0], definitions[1], definitions[2], definitions[3]);
                    }
                }
            }
        }
    }
}