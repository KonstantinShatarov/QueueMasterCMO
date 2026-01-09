package com.example.queuemaster;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseAdapter {

    private final DatabaseHelper dbHelper;

    public DatabaseAdapter(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public List<Store> getAllStores() {
        List<Store> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT id_point, Name_Stor, Adress, Director FROM Points_stor",
                null
        );

        if (c.moveToFirst()) {
            do {
                Store store = new Store();
                store.id = c.getInt(0);
                store.name = c.getString(1);
                store.address = c.getString(2);
                store.director = c.getString(3);
                list.add(store);
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    public Store getStoreById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT id_point, Name_Stor, Adress, Director FROM Points_stor WHERE id_point = ?",
                new String[]{String.valueOf(id)}
        );

        Store store = null;
        if (c.moveToFirst()) {
            store = new Store();
            store.id = c.getInt(0);
            store.name = c.getString(1);
            store.address = c.getString(2);
            store.director = c.getString(3);
        }
        c.close();
        db.close();
        return store;
    }

    public void insertStore(String name, String address, String director) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL(
                "INSERT INTO Points_stor (Name_Stor, Adress, Director) VALUES (?, ?, ?)",
                new Object[]{name, address, director}
        );
        db.close();
    }

    public int getLastStoreId() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT MAX(id_point) FROM Points_stor",
                null
        );
        int id = -1;
        if (c.moveToFirst()) {
            id = c.getInt(0);
        }
        c.close();
        db.close();
        return id;
    }


    public void updateStore(int id, String name, String address, String director) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL(
                "UPDATE Points_stor SET Name_Stor = ?, Adress = ?, Director = ? WHERE id_point = ?",
                new Object[]{name, address, director, id}
        );
        db.close();
    }

    public void deleteStore(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL(
                "DELETE FROM Points_stor WHERE id_point = ?",
                new Object[]{id}
        );
        db.close();
    }

    public static class Store {
        public int id;
        public String name;
        public String address;
        public String director;
    }

    public static class HistoryItem {
        public int idHistory;
        public int resultId;
        public int typeId;
        public int pointId;
        public String taskName;
        public String storeName;
        public String address;
        public String resultText;
        public String createdAt;
    }

    public List<HistoryItem> getAllHistory() {
        List<HistoryItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT " +
                        " h.id_history, " + " h.id_result, " + " h.id_type, " +
                        " h.id_point, " + " t.Name_task, " + " p.Name_Stor, " + " p.Adress, " +
                        " CAST(r.Sred_time_system AS TEXT) AS ResultText, " + " h.CreatedAt " +
                        "FROM Calculation_history h " + "JOIN Type_task   t ON t.id_type   = h.id_type " +
                        "JOIN Points_stor p ON p.id_point  = h.id_point " +
                        "JOIN Result      r ON r.id_result = h.id_result " +
                        "ORDER BY h.CreatedAt DESC",
                null
        );

        if (c.moveToFirst()) {
            do {
                HistoryItem history = new HistoryItem();
                history.idHistory = c.getInt(0);
                history.resultId  = c.getInt(1);
                history.typeId    = c.getInt(2);
                history.pointId   = c.getInt(3);
                history.taskName  = c.getString(4);
                history.storeName = c.getString(5);
                history.address   = c.getString(6);
                history.resultText= c.getString(7);
                history.createdAt = c.getString(8);
                list.add(history);
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    public static class ResultData {
        public double pOtk, sredTimeSystem, sredChisloVOch, sredTimeVSystem, sredTimeOzhid,
                zagruzka, chisloUshed, lambda, mu, factChisloCanal, factEmOchered,
                factTimeOzhed, otnosPropusk, effectObsluzh, sredChisloZanCanal;
    }

    public ResultData getResultById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql =
                "SELECT P_otk,  Sred_time_system,  Sred_chislo_v_och,  Sred_time_v_system, " +
                        "Sred_time_ozhid,  Zagruzka,  Chislo_ushed,  Lambda, " +
                        "Mu,  Fact_chislo_canal,  Fact_em_ochered,  Fact_time_ozhed, " +
                        "Otnos_propusk,  Effect_obsluzh,  Sred_chislo_zan_canal " +
                        "FROM Result WHERE id_result = ?";

        Cursor c = db.rawQuery(sql, new String[]{ String.valueOf(id) });

        ResultData result = null;
        if (c.moveToFirst()) {
            result = new ResultData();
            result.pOtk = c.getDouble(0);
            result.sredTimeSystem = c.getDouble(1);
            result.sredChisloVOch = c.getDouble(2);
            result.sredTimeVSystem = c.getDouble(3);
            result.sredTimeOzhid = c.getDouble(4);
            result.zagruzka = c.getDouble(5);
            result.chisloUshed = c.getDouble(6);
            result.lambda = c.getDouble(7);
            result.mu = c.getDouble(8);
            result.factChisloCanal = c.getDouble(9);
            result.factEmOchered = c.getDouble(10);
            result.factTimeOzhed = c.getDouble(11);
            result.otnosPropusk = c.getDouble(12);
            result.effectObsluzh = c.getDouble(13);
            result.sredChisloZanCanal = c.getDouble(14);
        }

        c.close();
        db.close();
        return result;
    }


    public static class TemplateData {
        public double lambda;
        public double mu;
        public double channelsCount;
        public Double maxColKlientov;
        public Double timeOzhidaniya;
    }

    public TemplateData getTemplateByType(int typeId) {
        TemplateData t = null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql =
                "SELECT " +
                        "Lambda, " +
                        "Mu, " +
                        "Col_seles, " +
                        "Max_col_klirntov, " +
                        "Time_ozhidaniya " +
                        "FROM Issue_Templates " +
                        "WHERE id_type = ? " +
                        "LIMIT 1";

        Cursor c = db.rawQuery(sql, new String[]{ String.valueOf(typeId) });

        if (c.moveToFirst()) {
            t = new TemplateData();
            t.lambda        = c.getDouble(0);
            t.mu            = c.getDouble(1);
            t.channelsCount = c.getDouble(2);
            if (!c.isNull(3)) t.maxColKlientov = c.getDouble(3);
            if (!c.isNull(4)) t.timeOzhidaniya = c.getDouble(4);
        }

        c.close();
        db.close();
        return t;
    }

    public long insertResult(
            double pOtk,
            double sredTimeSystem,
            double sredChisloVOch,
            double sredTimeVSystem,
            double sredTimeOzhid,
            double zagruzka,
            double chisloUshed,
            double lambda,
            double mu,
            double factChisloCanal,
            double factEmOchered,
            double factTimeOzhed,
            double otnosPropusk,
            double effectObsluzh,
            double sredChisloZanCanal
    ) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put(DatabaseHelper.COLUMN_RES_POTK, pOtk);
        cv.put(DatabaseHelper.COLUMN_RES_STS, sredTimeSystem);
        cv.put(DatabaseHelper.COLUMN_RES_SCVO, sredChisloVOch);
        cv.put(DatabaseHelper.COLUMN_RES_STVS, sredTimeVSystem);
        cv.put(DatabaseHelper.COLUMN_RES_STO, sredTimeOzhid);
        cv.put(DatabaseHelper.COLUMN_RES_ZAGR, zagruzka);
        cv.put(DatabaseHelper.COLUMN_RES_CHIS_USHED, chisloUshed);
        cv.put(DatabaseHelper.COLUMN_RES_LAMDA, lambda);
        cv.put(DatabaseHelper.COLUMN_RES_MU, mu);
        cv.put(DatabaseHelper.COLUMN_FCC, factChisloCanal);
        cv.put(DatabaseHelper.COLUMN_FEO, factEmOchered);
        cv.put(DatabaseHelper.COLUMN_FTO, factTimeOzhed);
        cv.put(DatabaseHelper.COLUMN_OTNOS_PROPUSC, otnosPropusk);
        cv.put(DatabaseHelper.COLUMN_EFFECT_OBSLUZH, effectObsluzh);
        cv.put(DatabaseHelper.COLUMN_SHZC, sredChisloZanCanal);

        long id = db.insert(DatabaseHelper.TABLE_RESULT, null, cv);
        db.close();
        return id;
    }

    public void insertHistory(long resultId, int typeId, int pointId, String createdAt) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put(DatabaseHelper.COLUMN_HIST_RES_ID,  resultId);
        cv.put(DatabaseHelper.COLUMN_HIST_TYPE_ID, typeId);
        cv.put(DatabaseHelper.COLUMN_HIST_POINTID, pointId);
        cv.put(DatabaseHelper.COLUMN_HIST_CREATED, createdAt);

        db.insert(DatabaseHelper.TABLE_HIST, null, cv);
        db.close();
    }

    public HistoryItem getLastHistoryForStore(int pointId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + " h.id_history, " + " h.id_result, " + " h.id_type, " +
                        " h.id_point, " + " t.Name_task, " + " p.Name_Stor, " + " p.Adress, " +
                        " CAST(r.Sred_time_system AS TEXT) AS ResultText, " + " h.CreatedAt " +
                        "FROM Calculation_history h " + "JOIN Type_task t ON t.id_type = h.id_type " +
                        "JOIN Points_stor p ON p.id_point = h.id_point " +
                        "JOIN Result r ON r.id_result = h.id_result " +
                        "WHERE h.id_point = ? ORDER BY h.CreatedAt DESC LIMIT 1",
                new String[]{String.valueOf(pointId)}
        );

        HistoryItem history = null;
        if (c.moveToFirst()) {
            history = new HistoryItem();
            history.idHistory = c.getInt(0);
            history.resultId = c.getInt(1);
            history.typeId = c.getInt(2);
            history.pointId = c.getInt(3);
            history.taskName = c.getString(4);
            history.storeName = c.getString(5);
            history.address = c.getString(6);
            history.resultText = c.getString(7);
            history.createdAt = c.getString(8);
        }

        c.close();
        db.close();
        return history;
    }

    public void deleteHistoryForStoreAndType(int storeId, int typeId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL(
                "DELETE FROM " + DatabaseHelper.TABLE_HIST +
                        " WHERE " + DatabaseHelper.COLUMN_HIST_POINTID + " = ? " +
                        " AND " + DatabaseHelper.COLUMN_HIST_TYPE_ID + " = ?",
                new Object[]{storeId, typeId}
        );
        db.close();
    }
}