package com.example.tebakgames;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainRecViewAdapter extends RecyclerView.Adapter<MainRecViewAdapter.ViewHolder> {

    private JSONArray array;
    private OnItemClickListener listener;

    public MainRecViewAdapter(JSONArray array) {
        this.array = array;
    }

    public interface OnItemClickListener {
        void onItemClick(JSONObject object, int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.main_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            JSONObject object = array.getJSONObject(position);

            String gameName = object.optString("name");
            String gameCategory = object.optString("category");
            int totalPlayer = object.optInt("totalPlayer");

            holder.txtGameName.setText(gameName);
            holder.txtGameCategory.setText(gameCategory);
            holder.txtTotalPlayer.setText(totalPlayer + " players");

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(object, position);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return array.length();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtGameName, txtGameCategory, txtTotalPlayer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtGameName = itemView.findViewById(R.id.titleTXT);
            txtGameCategory = itemView.findViewById(R.id.categoryTXT);
            txtTotalPlayer = itemView.findViewById(R.id.playerTXT);
        }
    }
}