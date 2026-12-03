package com.legacyos.gamespace;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private final Context context;
    private final List<GameItem> games;

    public GameAdapter(Context context, List<GameItem> games) {
        this.context = context;
        this.games = games;
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_game_card, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        GameItem item = games.get(position);
        holder.txtGameName.setText(item.getLabel());
        holder.txtGamePkg.setText(item.getPackageName());
        if (item.getIcon() != null) {
            holder.imgGameIcon.setImageDrawable(item.getIcon());
        }

        holder.btnLaunch.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(context)) {
                Toast.makeText(
                        context,
                        "Izinkan Tampilkan di atas aplikasi lain untuk overlay",
                        Toast.LENGTH_SHORT).show();
                Intent overlayIntent = new Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        android.net.Uri.parse("package:" + context.getPackageName()));
                overlayIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(overlayIntent);
                return;
            }

            context.startService(new Intent(context, GameOverlayService.class));

            PackageManager pm = context.getPackageManager();
            Intent launchIntent = pm.getLaunchIntentForPackage(item.getPackageName());
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(launchIntent);
            } else {
                Toast.makeText(
                        context,
                        "Tidak dapat membuka " + item.getLabel(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return games != null ? games.size() : 0;
    }

    static class GameViewHolder extends RecyclerView.ViewHolder {
        ImageView imgGameIcon;
        TextView txtGameName;
        TextView txtGamePkg;
        Button btnLaunch;

        GameViewHolder(@NonNull View itemView) {
            super(itemView);
            imgGameIcon = itemView.findViewById(R.id.img_game_icon);
            txtGameName = itemView.findViewById(R.id.txt_game_name);
            txtGamePkg = itemView.findViewById(R.id.txt_game_pkg);
            btnLaunch = itemView.findViewById(R.id.btn_launch_game);
        }
    }
}
