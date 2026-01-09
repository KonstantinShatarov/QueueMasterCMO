package com.example.queuemaster;

import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseAdapter dbAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);
        LinearLayout addUpdPointStor = findViewById(R.id.addupdpointstor);
        Button btn_calculate = findViewById(R.id.btn_calculate);

        addUpdPointStor.setOnClickListener(AddUpdPointStorClick);
        btn_calculate.setOnClickListener(btn_calculateClick);

        dbAdapter = new DatabaseAdapter(this);

        loadStores();
        loadHistory();

    }


    private void loadStores() {
        LinearLayout layoutStores = findViewById(R.id.layoutStores);

        int childCount = layoutStores.getChildCount();
        if (childCount > 1) {
            layoutStores.removeViews(1, childCount - 1);
        }

        List<DatabaseAdapter.Store> stores = dbAdapter.getAllStores();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (DatabaseAdapter.Store s : stores) {
            View item = inflater.inflate(R.layout.item_store_panel, layoutStores, false);

            TextView tvName = item.findViewById(R.id.tvStoreHeaderName);
            TextView tvAddress = item.findViewById(R.id.tvStoreAdress);
            TextView tvDirector = item.findViewById(R.id.tvStoreDir);

            tvName.setText("Нименование магазина: " + s.name);
            tvAddress.setText("Адрес: " + s.address);
            tvDirector.setText("Директор: " + s.director);

            item.setTag(Integer.valueOf(s.id));
            item.setOnClickListener(StoreClick);

            layoutStores.addView(item);
        }
    }

    private void loadHistory() {
        LinearLayout layoutHistory = findViewById(R.id.layoutHistory);
        if (layoutHistory == null) return;

        layoutHistory.removeAllViews();

        List<DatabaseAdapter.HistoryItem> histList = dbAdapter.getAllHistory();
        LayoutInflater inflater = LayoutInflater.from(this);

        View.OnClickListener historyClick = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Object tag = view.getTag();
                if (!(tag instanceof DatabaseAdapter.HistoryItem)) return;

                DatabaseAdapter.HistoryItem h = (DatabaseAdapter.HistoryItem) tag;

                Intent i = new Intent(MainActivity.this, AddUpdPointStor.class);
                i.putExtra("mode", "calc_history");
                i.putExtra("store_id",  h.pointId);
                i.putExtra("type_id",   h.typeId);
                i.putExtra("result_id", h.resultId);
                startActivity(i);
            }
        };

        for (DatabaseAdapter.HistoryItem h : histList) {
            View item = inflater.inflate(R.layout.item_history_panel, layoutHistory, false);

            TextView tvTask    = item.findViewById(R.id.tvHistTask);
            TextView tvStore   = item.findViewById(R.id.tvHistStore);
            TextView tvAddress = item.findViewById(R.id.tvHistAddress);
            TextView tvDate    = item.findViewById(R.id.tvDate);

            tvTask.setText("Вид задачи: " + h.taskName);
            tvStore.setText("Нименование магазина: " + h.storeName);
            tvAddress.setText("Адрес: " + h.address);
            tvDate.setText("Дата расчета: " + h.createdAt);

            item.setTag(h);
            item.setOnClickListener(historyClick);

            layoutHistory.addView(item);
        }
    }


    View.OnClickListener StoreClick = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            Object tag = view.getTag();
            if (tag == null) return;

            int storeId = ((Integer) tag).intValue();

            Intent intent = new Intent(MainActivity.this, AddUpdPointStor.class);
            intent.putExtra("mode", "edit");
            intent.putExtra("store_id", storeId);
            startActivity(intent);
        }
    };



    View.OnClickListener AddUpdPointStorClick = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            Intent intent = new Intent(MainActivity.this, AddUpdPointStor.class);
            startActivity(intent);
        }
    };

    private void showSelectStoreDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_select_store, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        LinearLayout layoutStoresDialog = dialogView.findViewById(R.id.layoutStoresDialog);
        Button btnDialogCancel = dialogView.findViewById(R.id.btnDialogCancel);

        List<DatabaseAdapter.Store> stores = dbAdapter.getAllStores();
        LayoutInflater itemInflater = LayoutInflater.from(this);

        for (DatabaseAdapter.Store s : stores) {
            View item = itemInflater.inflate(R.layout.item_store_panel, layoutStoresDialog, false);

            TextView tvName = item.findViewById(R.id.tvStoreHeaderName);
            TextView tvAddress = item.findViewById(R.id.tvStoreAdress);
            TextView tvDirector = item.findViewById(R.id.tvStoreDir);

            tvName.setText("Наименование магазина: " + s.name);
            tvAddress.setText("Адрес: " + s.address);
            tvDirector.setText("Директор: " + s.director);

            item.setOnClickListener(v -> {
                Intent i = new Intent(MainActivity.this, AddUpdPointStor.class);
                i.putExtra("mode", "calc");
                i.putExtra("store_id", s.id);
                startActivity(i);
                dialog.dismiss();
            });

            layoutStoresDialog.addView(item);
        }

        btnDialogCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    View.OnClickListener btn_calculateClick = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            showSelectStoreDialog();
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        loadStores();
        loadHistory();
    }
}