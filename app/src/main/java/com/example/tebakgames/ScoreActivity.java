package com.example.tebakgames;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

public class ScoreActivity extends AppCompatActivity {

    TextView scoreTXT;
    EditText nicknameEDT;
    Button submitBTN;
    ImageView homeScoreIMG;
    RecyclerView leaderBoardREC;

    int totalScore;
    int gameId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_score);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        scoreTXT       = findViewById(R.id.scoreTXT);
        nicknameEDT    = findViewById(R.id.nicknameEDT);
        submitBTN      = findViewById(R.id.submitBTN);
        homeScoreIMG   = findViewById(R.id.homeScoreIMG);
        leaderBoardREC = findViewById(R.id.leaderBoardREC);


        totalScore = getIntent().getIntExtra("TOTAL_SCORE", 0);
        gameId     = getIntent().getIntExtra("GAME_ID", -1);


        android.util.Log.d("SCORE", "totalScore=" + totalScore + " gameId=" + gameId);


        scoreTXT.setText(String.valueOf(totalScore));


        loadLeaderboard();

        submitBTN.setOnClickListener(v -> {
            String nickname = nicknameEDT.getText().toString().trim();
            if (nickname.isEmpty()) {
                Toast.makeText(this, "Nickname tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                return;
            }
            submitScore(nickname);
        });

        homeScoreIMG.setOnClickListener(v -> {
            Intent intent = new Intent(ScoreActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void submitScore(String nickname) {

        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("gameID", gameId);
                body.put("nickname", nickname);
                body.put("totalPoint", totalScore);

                APIHelper helper = new APIHelper(
                        "http://10.0.2.2:5000/api/leaderboards",
                        "POST"
                );

                String result = helper.execute(body.toString()).get();
                android.util.Log.d("SUBMIT", "Result: " + result);


                new Handler(Looper.getMainLooper()).post(() -> {
                    Toast.makeText(this, "Score berhasil disimpan!", Toast.LENGTH_SHORT).show();
                    nicknameEDT.setText("");
                    loadLeaderboard();
                });

            } catch (Exception e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() ->
                        Toast.makeText(this, "Gagal menyimpan score!", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    private void loadLeaderboard() {
        if (gameId == -1) return;


        new Thread(() -> {
            try {
                APIHelper helper = new APIHelper(
                        "http://10.0.2.2:5000/api/leaderboards/" + gameId,
                        "GET"
                );

                String result = helper.execute().get();
                android.util.Log.d("LEADERBOARD", "Result: " + result);

                JSONArray array = new JSONArray(result);


                new Handler(Looper.getMainLooper()).post(() -> {
                    ScoreRecViewAdapter adapter = new ScoreRecViewAdapter(array);
                    leaderBoardREC.setLayoutManager(new LinearLayoutManager(ScoreActivity.this));
                    leaderBoardREC.setAdapter(adapter);
                });

            } catch (Exception e) {
                e.printStackTrace();
                android.util.Log.e("LEADERBOARD", "Error: " + e.getMessage());
            }
        }).start();
    }
}