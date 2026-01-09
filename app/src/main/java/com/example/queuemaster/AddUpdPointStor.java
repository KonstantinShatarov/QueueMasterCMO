package com.example.queuemaster;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddUpdPointStor extends AppCompatActivity {

    LinearLayout panel_task, panel_task2, panel_task3, panel_task4;

    EditText etStoreName, etAddress, etDirector;

    EditText etLambdaTask1, etMuTask1, etChannelsTask1;
    EditText etLambdaTask2, etMuTask2, etChannelsTask2;
    EditText etLambdaTask3, etMuTask3, etChannelsTask3;
    EditText etLambdaTask4, etMuTask4, etChannelsTask4, etKTask3, etWaitTask4;
    TextView tvResultTask1, tvResultTask2, tvResultTask3, tvResultTask4;
    LinearLayout header_task1, header_task2, header_task3, header_task4;

    Button btnSaveStore, btnCancel, btnDelete, fill_template_task1, fill_template_task2, fill_template_task3, fill_template_task4;
    Button btn_calc_task1, btn_calc_task2, btn_calc_task3, btn_calc_task4;

    private DatabaseAdapter dbAdapter;

    private int storeId = -1;
    private int typeId = -1;
    private int resultId = -1;

    private boolean task1Calculated = false;

    private double t1_pOtk, t1_L, t1_W, t1_lambda, t1_mu, t1_m, t1_served;
    private boolean task2Calculated = false;
    private double t2_ro, t2_pWait, t2_lQueue, t2_lSystem, t2_wQueue, t2_wSystem, t2_lambda, t2_mu;
    private int t2_m;

    private boolean task3Calculated = false;
    private double t3_pFull, t3_L, t3_Lq, t3_W, t3_Wq, t3_roEff, t3_lambda, t3_mu;
    private int t3_m, t3_K;

    private boolean task4Calculated = false;
    private double t4_Q, t4_pLeave, t4_L, t4_Lq, t4_Ls, t4_W, t4_Wq, t4_roEff, t4_lambda, t4_mu, t4_T, t4_waitMin;
    private int t4_m;

    private String mode = "add";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_addupdpointstor);
        dbAdapter = new DatabaseAdapter(this);

        TextView tvTitle = findViewById(R.id.tv_title);
        etStoreName = findViewById(R.id.et_store_name);
        etAddress = findViewById(R.id.et_address);
        etDirector = findViewById(R.id.et_director);

        etLambdaTask1 = findViewById(R.id.et_lambda_task1);
        etMuTask1 = findViewById(R.id.et_mu_task1);
        etChannelsTask1 = findViewById(R.id.et_channels_task1);
        tvResultTask1 = findViewById(R.id.tv_result_task1);

        etLambdaTask2   = findViewById(R.id.et_lambda_task2);
        etMuTask2       = findViewById(R.id.et_mu_task2);
        etChannelsTask2 = findViewById(R.id.et_channels_task2);
        tvResultTask2 = findViewById(R.id.tv_result_task2);

        etLambdaTask3   = findViewById(R.id.et_lambda_task3);
        etMuTask3       = findViewById(R.id.et_mu_task3);
        etChannelsTask3 = findViewById(R.id.et_channels_task3);
        etKTask3   = findViewById(R.id.et_K_task3);
        tvResultTask3 = findViewById(R.id.tv_result_task3);

        etLambdaTask4   = findViewById(R.id.et_lambda_task4);
        etMuTask4       = findViewById(R.id.et_mu_task4);
        etChannelsTask4 = findViewById(R.id.et_channels_task4);
        etWaitTask4 = findViewById(R.id.et_wait_task4);
        tvResultTask4 = findViewById(R.id.tv_result_task4);

        header_task1 = findViewById(R.id.header_task1);
        header_task2 = findViewById(R.id.header_task2);
        header_task3 = findViewById(R.id.header_task3);
        header_task4 = findViewById(R.id.header_task4);

        panel_task = findViewById(R.id.panel_task);
        panel_task2 = findViewById(R.id.panel_task2);
        panel_task3 = findViewById(R.id.panel_task3);
        panel_task4 = findViewById(R.id.panel_task4);

        btnSaveStore = findViewById(R.id.btn_save_store);
        btnCancel = findViewById(R.id.btn_cancel);
        btnDelete = findViewById(R.id.btn_delete);

        fill_template_task1 = findViewById(R.id.fill_template_task1);
        fill_template_task2 = findViewById(R.id.fill_template_task2);
        fill_template_task3 = findViewById(R.id.fill_template_task3);
        fill_template_task4 = findViewById(R.id.fill_template_task4);

        btn_calc_task1 = findViewById(R.id.btn_calc_task1);
        btn_calc_task2 = findViewById(R.id.btn_calc_task2);
        btn_calc_task3 = findViewById(R.id.btn_calc_task3);
        btn_calc_task4 = findViewById(R.id.btn_calc_task4);

        btn_calc_task1.setOnClickListener(btn_calc1);
        btn_calc_task2.setOnClickListener(btn_calc2);
        btn_calc_task3.setOnClickListener(btn_calc3);
        btn_calc_task4.setOnClickListener(btn_calc4);

        header_task1.setOnClickListener(header_taskClick);
        header_task2.setOnClickListener(header_taskClick);
        header_task3.setOnClickListener(header_taskClick);
        header_task4.setOnClickListener(header_taskClick);

        btnCancel.setOnClickListener(btnCancelClick);
        btnSaveStore.setOnClickListener(btnSaveStoreClick);
        btnDelete.setOnClickListener(btnDeleteClick);

        fill_template_task1.setOnClickListener(fill_task1);
        fill_template_task2.setOnClickListener(fill_task2);
        fill_template_task3.setOnClickListener(fill_task3);
        fill_template_task4.setOnClickListener(fill_task4);

        Intent intent = getIntent();
        mode = intent.getStringExtra("mode");
        if (mode == null) mode = "add";

        storeId = intent.getIntExtra("store_id", -1);
        typeId = intent.getIntExtra("type_id", -1);
        resultId = intent.getIntExtra("result_id", -1);

        Log.d("DEBUG_MODE",
                "mode=" + mode +
                        " storeId=" + storeId +
                        " typeId=" + typeId +
                        " resultId=" + resultId);

        if (storeId != -1) {
            DatabaseAdapter.Store s = dbAdapter.getStoreById(storeId);
            if (s != null) {
                etStoreName.setText(s.name);
                etAddress.setText(s.address);
                etDirector.setText(s.director);
            }
        }

        if ("edit".equals(mode)) {
            tvTitle.setText("Редактирование точки магазина");
            btnDelete.setVisibility(View.VISIBLE);

            header_task1.setVisibility(View.VISIBLE);
            panel_task.setVisibility(View.GONE);

            header_task2.setVisibility(View.VISIBLE);
            panel_task2.setVisibility(View.GONE);

            header_task3.setVisibility(View.VISIBLE);
            panel_task3.setVisibility(View.GONE);

            header_task4.setVisibility(View.VISIBLE);
            panel_task4.setVisibility(View.GONE);

            loadLastResultsForStore(storeId);

        } else if ("calc".equals(mode)) {
            tvTitle.setText("Расчёт задач");
            btnDelete.setVisibility(View.GONE);

            header_task1.setVisibility(View.VISIBLE);
            panel_task.setVisibility(View.GONE);

            header_task2.setVisibility(View.VISIBLE);
            panel_task2.setVisibility(View.GONE);

            header_task3.setVisibility(View.VISIBLE);
            panel_task3.setVisibility(View.GONE);

            header_task4.setVisibility(View.VISIBLE);
            panel_task4.setVisibility(View.GONE);

            loadLastResultsForStore(storeId);

        } else if ("calc_history".equals(mode)) {
            tvTitle.setText("Просмотр расчёта");
            btnDelete.setVisibility(View.VISIBLE);

            header_task1.setVisibility(View.GONE);
            panel_task.setVisibility(View.GONE);
            header_task2.setVisibility(View.GONE);
            panel_task2.setVisibility(View.GONE);
            header_task3.setVisibility(View.GONE);
            panel_task3.setVisibility(View.GONE);
            header_task4.setVisibility(View.GONE);
            panel_task4.setVisibility(View.GONE);

            etStoreName.setEnabled(false);
            etAddress.setEnabled(false);
            etDirector.setEnabled(false);

            etLambdaTask1.setEnabled(false);
            etMuTask1.setEnabled(false);
            etChannelsTask1.setEnabled(false);

            etLambdaTask2.setEnabled(false);
            etMuTask2.setEnabled(false);
            etChannelsTask2.setEnabled(false);

            etLambdaTask3.setEnabled(false);
            etMuTask3.setEnabled(false);
            etChannelsTask3.setEnabled(false);
            etKTask3.setEnabled(false);

            etLambdaTask4.setEnabled(false);
            etMuTask4.setEnabled(false);
            etChannelsTask4.setEnabled(false);
            etWaitTask4.setEnabled(false);

            btnSaveStore.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);

            fill_template_task1.setVisibility(View.GONE);
            fill_template_task2.setVisibility(View.GONE);
            fill_template_task3.setVisibility(View.GONE);
            fill_template_task4.setVisibility(View.GONE);

            btn_calc_task1.setVisibility(View.GONE);
            btn_calc_task2.setVisibility(View.GONE);
            btn_calc_task3.setVisibility(View.GONE);
            btn_calc_task4.setVisibility(View.GONE);

            btnCancel.setText("Назад");
            btnCancel.setVisibility(View.VISIBLE);


            if (typeId != -1) {
                DatabaseAdapter.TemplateData tpl = dbAdapter.getTemplateByType(typeId);
                if (tpl != null) {
                    switch (typeId) {
                        case 1:
                            header_task1.setVisibility(View.VISIBLE);
                            panel_task.setVisibility(View.VISIBLE);
                            etLambdaTask1.setText(String.valueOf((int) tpl.lambda));
                            etMuTask1.setText(String.valueOf((int) tpl.mu));
                            etChannelsTask1.setText(String.valueOf((int) tpl.channelsCount));
                            break;

                        case 2:
                            header_task2.setVisibility(View.VISIBLE);
                            panel_task2.setVisibility(View.VISIBLE);
                            etLambdaTask2.setText(String.valueOf((int) tpl.lambda));
                            etMuTask2.setText(String.valueOf((int) tpl.mu));
                            etChannelsTask2.setText(String.valueOf((int) tpl.channelsCount));
                            break;

                        case 3:
                            header_task3.setVisibility(View.VISIBLE);
                            panel_task3.setVisibility(View.VISIBLE);
                            etLambdaTask3.setText(String.valueOf((int) tpl.lambda));
                            etMuTask3.setText(String.valueOf((int) tpl.mu));
                            etChannelsTask3.setText(String.valueOf((int) tpl.channelsCount));
                            if (tpl.maxColKlientov != null)
                                etKTask3.setText(String.valueOf(tpl.maxColKlientov.intValue()));
                            break;

                        case 4:
                            header_task4.setVisibility(View.VISIBLE);
                            panel_task4.setVisibility(View.VISIBLE);
                            etLambdaTask4.setText(String.valueOf((int) tpl.lambda));
                            etMuTask4.setText(String.valueOf((int) tpl.mu));
                            etChannelsTask4.setText(String.valueOf((int) tpl.channelsCount));
                            if (tpl.timeOzhidaniya != null)
                                etWaitTask4.setText(String.valueOf(tpl.timeOzhidaniya.intValue()));
                            break;
                    }
                } else {
                    header_task1.setVisibility(View.VISIBLE);
                    panel_task.setVisibility(View.VISIBLE);
                    header_task2.setVisibility(View.VISIBLE);
                    panel_task2.setVisibility(View.VISIBLE);
                    header_task3.setVisibility(View.VISIBLE);
                    panel_task3.setVisibility(View.VISIBLE);
                    header_task4.setVisibility(View.VISIBLE);
                    panel_task4.setVisibility(View.VISIBLE);
                }
            }
        } else {
            tvTitle.setText("Добавление точки магазина");
            btnDelete.setVisibility(View.GONE);

            header_task1.setVisibility(View.VISIBLE);
            panel_task.setVisibility(View.GONE);

            header_task2.setVisibility(View.VISIBLE);
            panel_task2.setVisibility(View.GONE);

            header_task3.setVisibility(View.VISIBLE);
            panel_task3.setVisibility(View.GONE);

            header_task4.setVisibility(View.VISIBLE);
            panel_task4.setVisibility(View.GONE);
        }



        if (resultId != -1) {
                DatabaseAdapter.ResultData r = dbAdapter.getResultById(resultId);
                if (r != null) {
                    if (typeId == 1 && tvResultTask1 != null) {
                        String text = "Результаты расчётов:\n" +
                                "Вероятность отказа: " + String.format("%.3f", r.pOtk) + "\n" +
                                "Среднее число занятых касс: " + String.format("%.2f", r.sredTimeSystem) + "\n" +
                                "Пропускная способность: " + String.format("%.2f", r.otnosPropusk);
                        tvResultTask1.setText(text);
                    } else if (typeId == 2 && tvResultTask2 != null) {
                        String text = "Результаты расчётов:\n" +
                                "Коэффициент загрузки касс: " + String.format("%.3f", r.zagruzka) + "\n" +
                                "Среднее число в очереди: " + String.format("%.2f", r.sredChisloVOch) + "\n" +
                                "Среднее число в системе: " + String.format("%.2f", r.sredTimeSystem) + "\n" +
                                "Среднее время ожидания в очереди: " + String.format("%.3f", r.sredTimeOzhid) + " ч\n" +
                                "Среднее время пребывания в системе: " + String.format("%.3f", r.sredTimeVSystem) + " ч";
                        tvResultTask2.setText(text);
                    } else if (typeId == 3 && tvResultTask3 != null) {
                        String text = "Результаты расчётов:\n" +
                                "Вероятность отказа (система полна): " + String.format("%.3f", r.pOtk) + "\n" +
                                "Среднее число покупателей в системе: " + String.format("%.2f", r.sredTimeSystem) + "\n" +
                                "Среднее число в очереди: " + String.format("%.2f", r.sredChisloVOch) + "\n" +
                                "Среднее время пребывания в системе: " + String.format("%.3f", r.sredTimeVSystem) + " ч\n" +
                                "Среднее время ожидания в очереди: " + String.format("%.3f", r.sredTimeOzhid) + " ч\n" +
                                "Средняя загрузка касс: " + String.format("%.3f", r.zagruzka);
                        tvResultTask3.setText(text);
                    } else if (typeId == 4 && tvResultTask4 != null) {
                        String text = "Результаты расчётов:\n" +
                                "Относительная пропускная способность: " + String.format("%.3f", r.otnosPropusk) + "\n" +
                                "Вероятность ухода заявки: " + String.format("%.3f", r.pOtk) + "\n" +
                                "Среднее число заявок в системе: " + String.format("%.2f", r.sredTimeSystem) + "\n" +
                                "Среднее число заявок в очереди: " + String.format("%.2f", r.sredChisloVOch) + "\n" +
                                "Среднее число занятых каналов: " + String.format("%.2f", r.sredChisloZanCanal) + "\n" +
                                "Среднее время ожидания в очереди: " + String.format("%.3f", r.sredTimeOzhid) + " ч\n" +
                                "Среднее время пребывания в системе: " + String.format("%.3f", r.sredTimeVSystem) + " ч\n" +
                                "Коэффициент загрузки каналов: " + String.format("%.3f", r.zagruzka);
                        tvResultTask4.setText(text);
                    }
                }
        }
    }

    private void loadLastResultsForStore(int storeId) {
        java.util.List<DatabaseAdapter.HistoryItem> histList = dbAdapter.getAllHistory();

        DatabaseAdapter.HistoryItem last1 = null;
        DatabaseAdapter.HistoryItem last2 = null;
        DatabaseAdapter.HistoryItem last3 = null;
        DatabaseAdapter.HistoryItem last4 = null;

        for (DatabaseAdapter.HistoryItem h : histList) {
            if (h.pointId != storeId) continue;

            if (h.typeId == 1 && last1 == null) last1 = h;
            else if (h.typeId == 2 && last2 == null) last2 = h;
            else if (h.typeId == 3 && last3 == null) last3 = h;
            else if (h.typeId == 4 && last4 == null) last4 = h;
        }

        if (last1 != null && tvResultTask1 != null) {
            DatabaseAdapter.ResultData r = dbAdapter.getResultById(last1.resultId);
            if (r != null) {
                String text = "Результаты расчётов:\n" +
                        "Вероятность отказа: " + String.format("%.3f", r.pOtk) + "\n" +
                        "Среднее число занятых касс: " + String.format("%.2f", r.sredTimeSystem) + "\n" +
                        "Пропускная способность: " + String.format("%.2f", r.otnosPropusk);
                tvResultTask1.setText(text);

                etLambdaTask1.setText(String.valueOf((int) r.lambda));
                etMuTask1.setText(String.valueOf((int) r.mu));
                etChannelsTask1.setText(String.valueOf((int) r.factChisloCanal));
            }
        }

        if (last2 != null && tvResultTask2 != null) {
            DatabaseAdapter.ResultData r = dbAdapter.getResultById(last2.resultId);
            if (r != null) {
                String text = "Результаты расчётов:\n" +
                        "Коэффициент загрузки касс: " + String.format("%.3f", r.zagruzka) + "\n" +
                        "Среднее число в очереди: " + String.format("%.2f", r.sredChisloVOch) + "\n" +
                        "Среднее число в системе: " + String.format("%.2f", r.sredTimeSystem) + "\n" +
                        "Среднее время ожидания в очереди: " + String.format("%.3f", r.sredTimeOzhid) + " ч\n" +
                        "Среднее время пребывания в системе: " + String.format("%.3f", r.sredTimeVSystem) + " ч";
                tvResultTask2.setText(text);

                etLambdaTask2.setText(String.valueOf((int) r.lambda));
                etMuTask2.setText(String.valueOf((int) r.mu));
                etChannelsTask2.setText(String.valueOf((int) r.factChisloCanal));
            }
        }

        if (last3 != null && tvResultTask3 != null) {
            DatabaseAdapter.ResultData r = dbAdapter.getResultById(last3.resultId);
            if (r != null) {
                String text = "Результаты расчётов:\n" +
                        "Вероятность отказа (система полна): " + String.format("%.3f", r.pOtk) + "\n" +
                        "Среднее число покупателей в системе: " + String.format("%.2f", r.sredTimeSystem) + "\n" +
                        "Среднее число в очереди: " + String.format("%.2f", r.sredChisloVOch) + "\n" +
                        "Среднее время пребывания в системе: " + String.format("%.3f", r.sredTimeVSystem) + " ч\n" +
                        "Среднее время ожидания в очереди: " + String.format("%.3f", r.sredTimeOzhid) + " ч\n" +
                        "Средняя загрузка касс: " + String.format("%.3f", r.zagruzka);
                tvResultTask3.setText(text);

                etLambdaTask3.setText(String.valueOf((int) r.lambda));
                etMuTask3.setText(String.valueOf((int) r.mu));
                etChannelsTask3.setText(String.valueOf((int) r.factChisloCanal));
                etKTask3.setText(String.valueOf((int) r.factEmOchered));
            }
        }

        if (last4 != null && tvResultTask4 != null) {
            DatabaseAdapter.ResultData r = dbAdapter.getResultById(last4.resultId);
            if (r != null) {
                String text = "Результаты расчётов:\n" +
                        "Относительная пропускная способность: " + String.format("%.3f", r.otnosPropusk) + "\n" +
                        "Вероятность ухода заявки: " + String.format("%.3f", r.pOtk) + "\n" +
                        "Среднее число заявок в системе: " + String.format("%.2f", r.sredTimeSystem) + "\n" +
                        "Среднее число заявок в очереди: " + String.format("%.2f", r.sredChisloVOch) + "\n" +
                        "Среднее число занятых каналов: " + String.format("%.2f", r.sredChisloZanCanal) + "\n" +
                        "Среднее время ожидания в очереди: " + String.format("%.3f", r.sredTimeOzhid) + " ч\n" +
                        "Среднее время пребывания в системе: " + String.format("%.3f", r.sredTimeVSystem) + " ч\n" +
                        "Коэффициент загрузки каналов: " + String.format("%.3f", r.zagruzka);
                tvResultTask4.setText(text);

                etLambdaTask4.setText(String.valueOf((int) r.lambda));
                etMuTask4.setText(String.valueOf((int) r.mu));
                etChannelsTask4.setText(String.valueOf((int) r.factChisloCanal));
                etWaitTask4.setText(String.valueOf((int) r.factTimeOzhed));
            }
        }
    }

    View.OnClickListener btnSaveStoreClick = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            String name = etStoreName.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            String director = etDirector.getText().toString().trim();

            if (name.isEmpty()) {
                etStoreName.setError("Введите наименование");
                return;
            }
            if (storeId == -1) {
                dbAdapter.insertStore(name, address, director);
                storeId = dbAdapter.getLastStoreId();
            } else {
                dbAdapter.updateStore(storeId, name, address, director);
            }
            String createdAt = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                    .format(new Date());
            if (task1Calculated && storeId != -1) {
                dbAdapter.deleteHistoryForStoreAndType(storeId, 1);
                long r1 = dbAdapter.insertResult(
                        t1_pOtk, t1_L, 0.0, t1_W, 0.0, 0.0, 0.0,
                        t1_lambda, t1_mu, t1_m, 0.0, 0.0, 0.0, 0.0, t1_L
                );
                dbAdapter.insertHistory(r1, 1, storeId, createdAt);
            }
            if (task2Calculated && storeId != -1) {
                dbAdapter.deleteHistoryForStoreAndType(storeId, 2);
                long r2 = dbAdapter.insertResult(
                        0.0, t2_lSystem, t2_lQueue, t2_wSystem, t2_wQueue, t2_ro, 0.0,
                        t2_lambda, t2_mu, t2_m, 0.0, 0.0, t2_lambda, 0.0, t2_lSystem
                );
                dbAdapter.insertHistory(r2, 2, storeId, createdAt);
            }
            if (task3Calculated && storeId != -1) {
                dbAdapter.deleteHistoryForStoreAndType(storeId, 3);
                long r3 = dbAdapter.insertResult(
                        t3_pFull, t3_L, t3_Lq, t3_W, t3_Wq, t3_roEff, 0.0,
                        t3_lambda, t3_mu, t3_m, t3_K, 0.0, 0.0, 0.0, t3_L
                );
                dbAdapter.insertHistory(r3, 3, storeId, createdAt);
            }
            if (task4Calculated && storeId != -1) {
                dbAdapter.deleteHistoryForStoreAndType(storeId, 4);
                long r4 = dbAdapter.insertResult(
                        t4_pLeave, t4_L, t4_Lq, t4_W, t4_Wq, t4_roEff, 0.0,
                        t4_lambda, t4_mu, t4_m, 0.0, t4_waitMin, t4_Q, 0.0, t4_Ls
                );
                dbAdapter.insertHistory(r4, 4, storeId, createdAt);
            }
            finish();
        }
    };

    View.OnClickListener btnDeleteClick = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (storeId == -1) return;

            new androidx.appcompat.app.AlertDialog.Builder(AddUpdPointStor.this)
                    .setTitle("Удалить магазин")
                    .setMessage("Вы уверены, что хотите удалить эту точку магазина?")
                    .setPositiveButton("Да", (dialog, which) -> {
                        dbAdapter.deleteStore(storeId);
                        dialog.dismiss();
                        finish();
                    })
                    .setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss())
                    .show();
        }
    };

    View.OnClickListener header_taskClick = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            LinearLayout panel = null;
            int id = view.getId();

            if (id == R.id.header_task1) panel = panel_task;
            else if (id == R.id.header_task2) panel = panel_task2;
            else if (id == R.id.header_task3) panel = panel_task3;
            else if (id == R.id.header_task4) panel = panel_task4;

            if (panel == null) return;

            if (panel.getVisibility() == View.GONE) {
                panel.setVisibility(View.VISIBLE);
            } else {
                panel.setVisibility(View.GONE);
            }
        }
    };

    View.OnClickListener btnCancelClick = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            finish();
        }
    };

    View.OnClickListener fill_task1 = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            DatabaseAdapter.TemplateData tpl = dbAdapter.getTemplateByType(1);
            if (tpl != null) {
                etLambdaTask1.setText(String.valueOf((int) tpl.lambda));
                etMuTask1.setText(String.valueOf((int) tpl.mu));
                etChannelsTask1.setText(String.valueOf((int) tpl.channelsCount));
            }
        }
    };

    View.OnClickListener fill_task2 = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            DatabaseAdapter.TemplateData tpl = dbAdapter.getTemplateByType(2);
            if (tpl != null) {
                etLambdaTask2.setText(String.valueOf((int) tpl.lambda));
                etMuTask2.setText(String.valueOf((int) tpl.mu));
                etChannelsTask2.setText(String.valueOf((int) tpl.channelsCount));
            }
        }
    };

    View.OnClickListener fill_task3 = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            DatabaseAdapter.TemplateData tpl = dbAdapter.getTemplateByType(3);
            if (tpl != null) {
                etLambdaTask3.setText(String.valueOf((int) tpl.lambda));
                etMuTask3.setText(String.valueOf((int) tpl.mu));
                etChannelsTask3.setText(String.valueOf((int) tpl.channelsCount));
                if (tpl.maxColKlientov != null) {
                    etKTask3.setText(String.valueOf(tpl.maxColKlientov.intValue()));
                }
            }
        }
    };

    View.OnClickListener fill_task4 = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            DatabaseAdapter.TemplateData tpl = dbAdapter.getTemplateByType(4);
            if (tpl != null) {
                etLambdaTask4.setText(String.valueOf((int) tpl.lambda));
                etMuTask4.setText(String.valueOf((int) tpl.mu));
                etChannelsTask4.setText(String.valueOf((int) tpl.channelsCount));
                if (tpl.timeOzhidaniya != null) {
                    etWaitTask4.setText(String.valueOf(tpl.timeOzhidaniya.intValue()));
                }
            }
        }
    };


    View.OnClickListener btn_calc1 = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            String sLambda = etLambdaTask1.getText().toString().trim();
            String sMu     = etMuTask1.getText().toString().trim();
            String sM      = etChannelsTask1.getText().toString().trim();

            if (sLambda.isEmpty() || sMu.isEmpty() || sM.isEmpty()) {
                if (sLambda.isEmpty()) etLambdaTask1.setError("Введите среднее количество покупателей в час");
                if (sMu.isEmpty())     etMuTask1.setError("Введите среднее количество обслуживаний в час на кассе");
                if (sM.isEmpty())      etChannelsTask1.setError("Введите количество касс в магазине");
                return;
            }

            double lambda;
            double mu;
            int m;

            try {
                lambda = Double.parseDouble(sLambda);
                mu     = Double.parseDouble(sMu);
                m      = Integer.parseInt(sM);
            } catch (NumberFormatException ex) {
                etLambdaTask1.setError("Неверный формат");
                etMuTask1.setError("Неверный формат");
                etChannelsTask1.setError("Неверный формат");
                return;
            }

            if (lambda <= 0 || mu <= 0 || m <= 0) {
                if (lambda <= 0) etLambdaTask1.setError("Среднее количество покупателей в час должно быть больше 0");
                if (mu <= 0)     etMuTask1.setError("Среднее количество обслуживаний в час на кассе должно быть больше 0");
                if (m <= 0)      etChannelsTask1.setError("Количество касс в магазине должно быть больше 0");
                return;
            }

            double a = lambda / mu;

            double sum = 0.0;
            double term = 1.0;
            for (int k = 0; k <= m; k++) {
                if (k > 0) {
                    term *= a / k;
                }
                sum += term;
            }
            double p0 = 1.0 / sum;

            term = 1.0;
            for (int k = 1; k <= m; k++) {
                term *= a / k;
            }
            double pRefuse = term * p0;

            double lambdaEff = lambda * (1.0 - pRefuse);
            double lSystem = lambdaEff / mu;
            double servedPerHour = lambdaEff;

            StringBuilder sb = new StringBuilder();
            sb.append("Результаты расчетов: \n");
            sb.append("Вероятность отказа: ").append(String.format("%.3f", pRefuse)).append("\n");
            sb.append("Среднее число занятых касс: ").append(String.format("%.2f", lSystem)).append("\n");
            sb.append("Пропускная способность: ").append(String.format("%.2f", servedPerHour)).append(" чел/час");

            tvResultTask1.setText(sb.toString());

            t1_pOtk   = pRefuse;
            t1_L      = lSystem;
            t1_W      = 1.0 / mu;
            t1_served = servedPerHour;
            t1_lambda = lambda;
            t1_mu     = mu;
            t1_m      = m;

            task1Calculated = true;
        }
    };

    View.OnClickListener btn_calc2 = new View.OnClickListener() {
        @Override
        public void onClick(View view)
        {
            String sLambda = etLambdaTask2.getText().toString().trim();
            String sMu     = etMuTask2.getText().toString().trim();
            String sM      = etChannelsTask2.getText().toString().trim();

            if (sLambda.isEmpty() || sMu.isEmpty() || sM.isEmpty()) {
                if (sLambda.isEmpty())
                    etLambdaTask2.setError("Введите среднее количество покупателей в час");
                if (sMu.isEmpty())
                    etMuTask2.setError("Введите среднее количество обслуживаний в час на кассе");
                if (sM.isEmpty())
                    etChannelsTask2.setError("Введите количество касс в магазине");
                return;
            }

            double lambda;
            double mu;
            int m;

            try {
                lambda = Double.parseDouble(sLambda);
                mu     = Double.parseDouble(sMu);
                m      = Integer.parseInt(sM);
            } catch (NumberFormatException ex) {
                etLambdaTask2.setError("Неверный формат");
                etMuTask2.setError("Неверный формат");
                etChannelsTask2.setError("Неверный формат");
                return;
            }

            if (lambda <= 0 || mu <= 0 || m <= 0) {
                if (lambda <= 0) etLambdaTask1.setError("Среднее количество покупателей в час должно быть больше 0");
                if (mu <= 0)     etMuTask1.setError("Среднее количество обслуживаний в час на кассе должно быть больше 0");
                if (m <= 0)      etChannelsTask1.setError("Количество касс в магазине должно быть больше 0");
                return;
            }

            double a = lambda / mu;         // приведённая нагрузка
            double ro = a / m;              // загрузка одной кассы

            if (ro >= 1.0) {
                tvResultTask2.setText("Система перегружена, расчёт невозможен.");
                return;
            }

            double sum = 0.0;
            double term = 1.0; // k=0
            for (int k = 0; k <= m - 1; k++) {
                if (k > 0) {
                    term *= a / k;
                }
                sum += term;
            }

            double aPowMOverMFact = term * (a / m);
            sum += aPowMOverMFact / (1.0 - ro);

            double p0 = 1.0 / sum;
            // Pоч = вероятность ожидания (Эрланг C)
            double pWait = aPowMOverMFact * p0 / (1.0 - ro);
            // Lq = среднее число в очереди
            double lQueue = (pWait * a * ro) / (1.0 - ro);
            // L = среднее число в системе
            double lSystem = lQueue + a;
            // Wq = среднее время ожидания в очереди
            double wQueue = lQueue / lambda;
            // W = среднее время пребывания в системе
            double wSystem = wQueue + 1.0 / mu;
            wSystem = wQueue + 1.0 / mu;

            StringBuilder sb = new StringBuilder();
            sb.append("Результаты расчетов: \n");
            sb.append("Коэффициент загрузки касс: ").append(String.format("%.3f", ro)).append("\n");
            sb.append("Вероятность ожидания: ").append(String.format("%.3f", pWait)).append("\n");
            sb.append("Среднее число покупателей в очереди: ").append(String.format("%.2f", lQueue)).append("\n");
            sb.append("Среднее число покупателей в системе: ").append(String.format("%.2f", lSystem)).append("\n");
            sb.append("Среднее время ожидания в очереди: ").append(String.format("%.3f", wQueue)).append(" ч\n");
            sb.append("Среднее время пребывания в системе: ").append(String.format("%.3f", wSystem)).append(" ч");


            t2_ro      = ro;
            t2_pWait   = pWait;
            t2_lQueue  = lQueue;
            t2_lSystem = lSystem;
            t2_wQueue  = wQueue;
            t2_wSystem = wSystem;
            t2_lambda  = lambda;
            t2_mu      = mu;
            t2_m       = m;
            task2Calculated = true;
            tvResultTask2.setText(sb.toString());
        }
    };

    View.OnClickListener btn_calc3 = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            String sLambda = etLambdaTask3.getText().toString().trim();
            String sMu     = etMuTask3.getText().toString().trim();
            String sM      = etChannelsTask3.getText().toString().trim();
            String sK      = etKTask3.getText().toString().trim();

            if (sLambda.isEmpty() || sMu.isEmpty() || sM.isEmpty() || sK.isEmpty()) {
                if (sLambda.isEmpty())
                    etLambdaTask2.setError("Введите среднее количество покупателей в час");
                if (sMu.isEmpty())
                    etMuTask2.setError("Введите среднее количество обслуживаний в час на кассе");
                if (sM.isEmpty())
                    etChannelsTask2.setError("Введите количество касс в магазине");
                if (sK.isEmpty())
                    etKTask3.setError("Введите максимальное допустимое количество людей в очереди");
                return;
            }

            double lambda;
            double mu;
            int m;
            int K;

            try {
                lambda = Double.parseDouble(sLambda);
                mu     = Double.parseDouble(sMu);
                m      = Integer.parseInt(sM);
                K      = Integer.parseInt(sK);
            } catch (NumberFormatException ex) {
                etLambdaTask3.setError("Неверный формат");
                etMuTask3.setError("Неверный формат");
                etChannelsTask3.setError("Неверный формат");
                etKTask3.setError("Неверный формат");
                return;
            }

            if (lambda <= 0 || mu <= 0 || m <= 0 || K < 0) {
                if (lambda <= 0) etLambdaTask1.setError("Среднее количество покупателей в час должно быть больше 0");
                if (mu <= 0)     etMuTask1.setError("Среднее количество обслуживаний в час на кассе должно быть больше 0");
                if (m <= 0)      etChannelsTask1.setError("Количество касс в магазине должно быть больше 0");
                if (K < 0)       etKTask3.setError("Максимальное допустимое количество людей в очереди должно быть больше или равно 0");
                return;
            }

            int n = m + K;          // максимальное число покупателей в системе
            double r = lambda / mu; // приведённая нагрузка

            double sum  = 0.0;
            double term = 1.0;   // для k = 0


            for (int k = 0; k <= m - 1 && k <= n; k++) {
                if (k > 0) {
                    term *= r / k;  // r^k / k!
                }
                sum += term;
            }

            if (m <= n) {
                // k = m
                term *= r / m; // term = r^m / m!
                sum += term;

                // k = m+1..n
                for (int k = m + 1; k <= n; k++) {
                    term *= r / m; // умножение на r/m на каждом шаге
                    sum += term;
                }
            }

            double p0 = 1.0 / sum;
            double pFull = 0.0;
            double L     = 0.0; // среднее число покупателей в системе

            term = 1.0;
            for (int k = 0; k <= n; k++) {
                double pk;
                if (k == 0) {
                    pk = p0;
                } else if (k <= m) {
                    term *= r / k;
                    pk = term * p0;
                } else {
                    term *= r / m;
                    pk = term * p0;
                }

                if (k == n) {
                    pFull = pk; // вероятность отказа из-за переполнения
                }
                L += k * pk;
            }

            double lambdaEff = lambda * (1.0 - pFull);

            if (lambdaEff <= 0.0) {
                tvResultTask3.setText("При выбранных параметрах почти все заявки получают отказ (очередь всегда полна).");
                return;
            }

            // Среднее число обслуживаемых (в кассах)
            double Ls = lambdaEff / mu;
            // Среднее число в очереди
            double Lq = L - Ls;
            // Среднее время пребывания в системе и в очереди
            double W  = L  / lambdaEff;
            double Wq = Lq / lambdaEff;
            // Средняя загрузка касс
            double roEff = lambdaEff / (m * mu);

            StringBuilder sb = new StringBuilder();
            sb.append("Результаты расчетов: \n");
            sb.append("Вероятность отказа (система полна): ")
                    .append(String.format("%.3f", pFull)).append("\n");
            sb.append("Среднее число покупателей в системе: ")
                    .append(String.format("%.2f", L)).append("\n");
            sb.append("Среднее число в очереди: ")
                    .append(String.format("%.2f", Lq)).append("\n");
            sb.append("Среднее время пребывания в системе: ")
                    .append(String.format("%.3f", W)).append(" ч\n");
            sb.append("Среднее время ожидания в очереди: ")
                    .append(String.format("%.3f", Wq)).append(" ч\n");
            sb.append("Средняя загрузка касс: ")
                    .append(String.format("%.2f", roEff));

            t3_pFull  = pFull;
            t3_L      = L;
            t3_Lq     = Lq;
            t3_W      = W;
            t3_Wq     = Wq;
            t3_roEff  = roEff;
            t3_lambda = lambda;
            t3_mu     = mu;
            t3_m      = m;
            t3_K      = K;
            task3Calculated = true;
            tvResultTask3.setText(sb.toString());
        }
    };

    View.OnClickListener btn_calc4 = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            String sLambda = etLambdaTask4.getText().toString().trim();
            String sMu     = etMuTask4.getText().toString().trim();
            String sM      = etChannelsTask4.getText().toString().trim();
            String sWait   = etWaitTask4.getText().toString().trim(); // допустимое среднее ожидание в минутах

            if (sLambda.isEmpty() || sMu.isEmpty() || sM.isEmpty() || sWait.isEmpty()) {
                if (sLambda.isEmpty())
                    etLambdaTask4.setError("Введите среднее количество покупателей в час");
                if (sMu.isEmpty())
                    etMuTask4.setError("Введите среднее количество обслуживаний в час на кассе");
                if (sM.isEmpty())
                    etChannelsTask4.setError("Введите количество касс в магазине");
                if (sWait.isEmpty())
                    etWaitTask4.setError("Введите допустимое среднее время ожидания");
                return;
            }

            double lambda;
            double mu;
            int m;
            double waitMinutes;

            try {
                lambda      = Double.parseDouble(sLambda);
                mu          = Double.parseDouble(sMu);
                m           = Integer.parseInt(sM);
                waitMinutes = Double.parseDouble(sWait);
            } catch (NumberFormatException ex) {
                etLambdaTask4.setError("Неверный формат");
                etMuTask4.setError("Неверный формат");
                etChannelsTask4.setError("Неверный формат");
                etWaitTask4.setError("Неверный формат");
                return;
            }

            if (lambda <= 0 || mu <= 0 || m <= 0 || waitMinutes <= 0) {
                if (lambda <= 0) etLambdaTask1.setError("Среднее количество покупателей в час должно быть больше 0");
                if (mu <= 0)     etMuTask1.setError("Среднее количество обслуживаний в час на кассе должно быть больше 0");
                if (m <= 0)      etChannelsTask1.setError("Количество касс в магазине должно быть больше 0");
                if (waitMinutes <= 0) etWaitTask4.setError("Максимальное время ожидания покупателя в очереди должно быть больше 0");
                return;
            }

            double T  = waitMinutes / 60.0;
            double nu = 1.0 / T;

            int    maxK    = 500;      // верхний предел по числу заявок в системе
            double epsTail = 1e-9;     // порог для обрезки хвоста

            double[] p = new double[maxK + 1];
            p[0] = 1.0; // пока без нормировки

            for (int k = 1; k <= maxK; k++) {
                double mu_k;
                if (k <= m) {
                    mu_k = k * mu;// только обслуживание
                } else {
                    mu_k = m * mu + (k - m) * nu;// обслуживание + уходящие из очереди
                }
                p[k] = p[k - 1] * (lambda / mu_k);

                // если вероятнсть стала совсем маленькой, моно дальше оборвать цикл
                if (p[k] < epsTail && k > m) {
                    maxK = k;
                    break;
                }
            }

            double sumP = 0.0;
            for (int k = 0; k <= maxK; k++) {
                sumP += p[k];
            }
            if (sumP == 0.0) {
                tvResultTask4.setText("Не удалось нормировать вероятности (сумма равна нулю).");
                return;
            }
            for (int k = 0; k <= maxK; k++) {
                p[k] /= sumP;
            }

            // Среднее число заявок в системе
            double L = 0.0;
            for (int k = 0; k <= maxK; k++) {
                L += k * p[k];
            }
            // Среднее число занятых каналов
            double Ls = 0.0;
            for (int k = 0; k <= maxK; k++) {
                int busy = k < m ? k : m;
                Ls += busy * p[k];
            }
            // Интенсивность обслуженных заявок
            double lambdaServ = mu * Ls;

            if (lambdaServ <= 0.0) {
                tvResultTask4.setText("При выбранных параметрах почти все заявки уходят, обслуживание практически не ведётся.");
                return;
            }

            // Относительная пропускная способность (доля заявок, которые всё-таки обслужены)
            double Q = lambdaServ / lambda;
            // Вероятность ухода заявки из-за нетерпения
            double pLeave = 1.0 - Q;
            // Среднее число заявок в очереди
            double Lq = L - Ls;
            // Средние времена пребывания (формула Литтла для обслуженных заявок)
            double W  = L  / lambdaServ;
            double Wq = Lq / lambdaServ;
            // Коэффициент загрузки каналов
            double roEff = Ls / m;

            StringBuilder sb = new StringBuilder();
            sb.append("Результаты расчетов: \n");
            sb.append("Относительная пропускная способность: ")
                    .append(String.format("%.3f", Q)).append("\n");
            sb.append("Вероятность ухода заявки из-за нетерпения: ")
                    .append(String.format("%.3f", pLeave)).append("\n");
            sb.append("Среднее число заявок в системе: ")
                    .append(String.format("%.2f", L)).append("\n");
            sb.append("Среднее число заявок в очереди: ")
                    .append(String.format("%.2f", Lq)).append("\n");
            sb.append("Среднее число занятых каналов: ")
                    .append(String.format("%.2f", Ls)).append("\n");
            sb.append("Среднее время ожидания в очереди: ")
                    .append(String.format("%.3f", Wq)).append(" ч\n");
            sb.append("Среднее время пребывания в системе: ")
                    .append(String.format("%.3f", W)).append(" ч\n");
            sb.append("Коэффициент загрузки каналов: ")
                    .append(String.format("%.3f", roEff)).append("\n");

            t4_Q       = Q;
            t4_pLeave  = pLeave;
            t4_L       = L;
            t4_Lq      = Lq;
            t4_Ls      = Ls;
            t4_W       = W;
            t4_Wq      = Wq;
            t4_roEff   = roEff;
            t4_lambda  = lambda;
            t4_mu      = mu;
            t4_m       = m;
            t4_T       = T;
            t4_waitMin = waitMinutes;
            task4Calculated = true;
            tvResultTask4.setText(sb.toString());
        }
    };
}
