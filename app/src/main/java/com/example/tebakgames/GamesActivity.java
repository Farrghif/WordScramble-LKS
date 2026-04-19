package com.example.tebakgames;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class GamesActivity extends AppCompatActivity {

    TextView nameScrambleTXT;
    EditText guessEDT;
    Button prevBTN, nextBTN;
    ImageView imageView;

    JSONArray wordsArray;
    int currentIndex = 0;
    int gameId;
    int totalScore = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_games);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        nameScrambleTXT = findViewById(R.id.nameScrambleFruitTXT);
        guessEDT        = findViewById(R.id.guesGameEDT);
        prevBTN         = findViewById(R.id.prevBTN);
        nextBTN         = findViewById(R.id.nextBTN);
        imageView       = findViewById(R.id.imageView);

        gameId = getIntent().getIntExtra("GAME_ID", -1);

        if (gameId != -1) {
            loadWords(gameId);
        }

        prevBTN.setOnClickListener(v -> {
            if (currentIndex > 0) {
                currentIndex--;
                displayWord(currentIndex);
            }
        });

        nextBTN.setOnClickListener(v -> {

            checkAnswer();

            boolean isLast = (wordsArray != null && currentIndex == wordsArray.length() - 1);
            if (isLast) {

                Intent intent = new Intent(GamesActivity.this, ScoreActivity.class);
                intent.putExtra("TOTAL_SCORE", totalScore);
                intent.putExtra("GAME_ID", gameId);
                startActivity(intent);
                finish();
            } else {
                currentIndex++;
                displayWord(currentIndex);
            }
        });
    }


    private void checkAnswer() {
        try {
            JSONObject word = wordsArray.getJSONObject(currentIndex);
            String correctWord = word.getString("word"); // "BANANA", "DURIAN", dll
            String userAnswer  = guessEDT.getText().toString().trim();

            android.util.Log.d("CHECK", "Correct: " + correctWord + " | User: " + userAnswer);

            if (correctWord.equalsIgnoreCase(userAnswer)) {
                int point = word.optInt("point", 10);
                totalScore += point;
                android.util.Log.d("CHECK", "BENAR! Score: " + totalScore);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadWords(int id) {
        APIHelper helper = new APIHelper("http://10.0.2.2:5000/api/words/" + id, "GET");
        try {
            String load = helper.execute().get();
            wordsArray = new JSONArray(load);
            currentIndex = 0;
            displayWord(currentIndex);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void displayWord(int index) {
        try {
            JSONObject word = wordsArray.getJSONObject(index);

            String originalWord = word.getString("word");
            String scrambled = scramble(originalWord);
            nameScrambleTXT.setText(scrambled);

            String imageName = word.getString("image");
            String imageUrl  = "http://10.0.2.2:5000/images/" + imageName;
            new LoadImageTask(imageView).execute(imageUrl);

            guessEDT.setText("");
            prevBTN.setEnabled(index > 0);

            boolean isLast = (index == wordsArray.length() - 1);
            nextBTN.setText(isLast ? "Finish" : "Next");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static class LoadImageTask extends AsyncTask<String, Void, Bitmap> {
        private final ImageView imageView;
        LoadImageTask(ImageView imageView) { this.imageView = imageView; }

        @Override
        protected Bitmap doInBackground(String... urls) {
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setDoInput(true);
                conn.connect();
                InputStream input = conn.getInputStream();
                return BitmapFactory.decodeStream(input);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(Bitmap bitmap) {
            if (bitmap != null) imageView.setImageBitmap(bitmap);
        }
    }

    private String scramble(String word) {
        char[] chars = word.toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }
}