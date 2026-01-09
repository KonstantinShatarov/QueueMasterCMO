package com.example.queuemaster;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "QM_CMO.db";
    private static final int DB_VERSION = 9;
    private final Context context;

    static final String TABLE_RESULT = "Result";
    public static final String COLUMN_RES_ID = "id_result";
    public static final String COLUMN_RES_POTK = "P_otk";
    public static final String COLUMN_RES_STS = "Sred_time_system";
    public static final String COLUMN_RES_SCVO = "Sred_chislo_v_och";
    public static final String COLUMN_RES_STVS = "Sred_time_v_system";
    public static final String COLUMN_RES_STO = "Sred_time_ozhid";
    public static final String COLUMN_RES_ZAGR = "Zagruzka";
    public static final String COLUMN_RES_CHIS_USHED = "Chislo_ushed";
    public static final String COLUMN_RES_LAMDA = "Lambda";
    public static final String COLUMN_RES_MU = "Mu";
    public static final String COLUMN_FCC = "Fact_chislo_canal";
    public static final String COLUMN_FEO = "Fact_em_ochered";
    public static final String COLUMN_FTO = "Fact_time_ozhed";
    public static final String COLUMN_OTNOS_PROPUSC = "Otnos_propusk";
    public static final String COLUMN_EFFECT_OBSLUZH = "Effect_obsluzh";
    public static final String COLUMN_SHZC = "Sred_chislo_zan_canal";

    static final String TABLE_HIST = "Calculation_history";
    public static final String COLUMN_HIST_ID = "id_history";
    public static final String COLUMN_HIST_RES_ID  = "id_result";
    public static final String COLUMN_HIST_TYPE_ID = "id_type";
    public static final String COLUMN_HIST_POINTID = "id_point";
    public static final String COLUMN_HIST_CREATED = "CreatedAt";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DB_VERSION);
        this.context = context;
        //context.deleteDatabase("QM_CMO.db");
        copyDatabaseIfNeeded();
    }

    private void copyDatabaseIfNeeded() {
        File dbFile = context.getDatabasePath(DATABASE_NAME);
        if (!dbFile.exists()) {
            dbFile.getParentFile().mkdirs();
            try (InputStream is = context.getAssets().open(DATABASE_NAME);
                 OutputStream os = new FileOutputStream(dbFile)) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = is.read(buffer)) > 0) {
                    os.write(buffer, 0, length);
                }
                os.flush();
                Log.d("DB", "База данных скопирована из assets");
            } catch (IOException e) {
                Log.e("DB", "Ошибка копирования базы: " + e.getMessage());
            }
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }
}
