package com.example.qfs;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

import DataModel.User;

public class UserRecycler extends RecyclerView.Adapter<UserRecycler.UserViewHolder> {

    private final List<User> data;

    public UserRecycler(List<User> users) {
        this.data = users;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.user_item_layout, parent, false);

        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {

        User user = data.get(position);

        // ================= DATE & TIME =================
        String inDate = user.getIndate();

        if (!TextUtils.isEmpty(inDate)) {

            String date = inDate.length() >= 10
                    ? inDate.substring(0, 10)
                    : "-";

            String time = inDate.length() >= 16
                    ? inDate.substring(11, 16)
                    : "-";

            holder.date.setText(date);
            holder.time.setText(time);

        } else {
            holder.date.setText("-");
            holder.time.setText("-");
        }

        // ================= STATUS =================
        String status = user.getStatus();

        if (TextUtils.isEmpty(status)) {
            status = "Server";
        }

        holder.status.setText(status);

        // ================= IMAGE (SAFE) =================
        // NOTE: Only works if you store local file path in ext_time/ext_date etc
        // String path = user.getExt_time(); // ⚠️ replace if you store image path elsewhere
        // ================= IMAGE (SAFE) =================
        String path = user.getPhoto_path();

        if (!TextUtils.isEmpty(path)) {

            File file = new File(path);

            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                holder.imageView.setImageBitmap(bitmap);
            } else {
                holder.imageView.setImageResource(R.drawable.ic_launcher_background);
            }

        } else {
            holder.imageView.setImageResource(R.drawable.ic_launcher_background);
        }
    }

    @Override
    public int getItemCount() {
        return data != null ? data.size() : 0;
    }

    // ================= VIEW HOLDER =================
    static class UserViewHolder extends RecyclerView.ViewHolder {

        TextView time, date, status;
        ImageView imageView;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);

            date = itemView.findViewById(R.id.tableDate);
            time = itemView.findViewById(R.id.tableTime);
            status = itemView.findViewById(R.id.tableStatus);
            imageView = itemView.findViewById(R.id.userImage);
        }
    }
}