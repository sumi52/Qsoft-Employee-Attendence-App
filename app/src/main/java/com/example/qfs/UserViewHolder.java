package com.example.qfs;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qfs.databinding.ActivitySecondBinding;

public class UserViewHolder extends RecyclerView.ViewHolder {

    //public ActivitySecondBinding txtAttendance;
    ImageView imageView;
    TextView time, date, status, image ;
    public UserViewHolder(@NonNull View itemView) {
        super(itemView);
        time = itemView.findViewById(R.id.tableTime);
        date = itemView.findViewById(R.id.tableDate);
        status = itemView.findViewById(R.id.tableStatus);
        imageView = itemView.findViewById(R.id.userImage); // ✅ FIXED
       // user_Name = itemView.findViewById(R.id.carduser_Name);
       // txtAttendance = itemView.findViewById(R.id.cardtxtAttendance);
        //imageView = itemView.findViewById(R.id.Image);
    }
}
