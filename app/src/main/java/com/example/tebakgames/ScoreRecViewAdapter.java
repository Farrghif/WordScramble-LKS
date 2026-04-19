package com.example.tebakgames;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

public class ScoreRecViewAdapter extends RecyclerView.Adapter<ScoreRecViewAdapter.ViewHolder> {

    private JSONArray array;

    public ScoreRecViewAdapter(JSONArray array) {
        this.array = array;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.score_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            JSONObject obj = array.getJSONObject(position);

            holder.numberTXT.setText((position + 1) + ".");
            holder.nicknameTXT.setText(obj.optString("nickname"));
            holder.scoreTXT.setText(String.valueOf(obj.optInt("totalPoint")));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return array.length();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView numberTXT, nicknameTXT, scoreTXT;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            numberTXT   = itemView.findViewById(R.id.numberScoreTXT);
            nicknameTXT = itemView.findViewById(R.id.nicknameTXT);
            scoreTXT    = itemView.findViewById(R.id.scoreleaderBoardTXT);
        }
    }
}