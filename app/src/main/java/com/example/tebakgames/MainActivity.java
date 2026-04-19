package com.example.tebakgames;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.mainRec);

        loadData();
    }

    private void loadData() {
        APIHelper helper = new APIHelper("http://10.0.2.2:5000/api/games", "GET");

        try {
            String load = helper.execute().get();
            JSONArray array = new JSONArray(load);

            MainRecViewAdapter adapter = new MainRecViewAdapter(array);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);


            adapter.setOnItemClickListener((object, position) -> {
                try {
                    int gameId = object.getInt("id");
                    String gameName = object.optString("name");

                    Intent intent = new Intent(MainActivity.this, GamesActivity.class);
                    intent.putExtra("GAME_ID", gameId);
                    intent.putExtra("GAME_NAME", gameName);
                    startActivity(intent);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}