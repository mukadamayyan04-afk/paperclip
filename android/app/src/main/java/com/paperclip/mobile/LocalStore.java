package com.paperclip.mobile;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public final class LocalStore extends SQLiteOpenHelper {
    private static final String DB_NAME = "paperclip_local.db";
    private static final int DB_VERSION = 1;

    public static final class Entry {
        public final long id;
        public final String type, title, detail, createdAt;
        Entry(long id, String type, String title, String detail, String createdAt) {
            this.id=id; this.type=type; this.title=title; this.detail=detail; this.createdAt=createdAt;
        }
    }

    public LocalStore(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE entries (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL, title TEXT NOT NULL, detail TEXT NOT NULL DEFAULT '', created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Forward-only migrations are added here; user data is never dropped.
    }

    public long add(String type, String title, String detail) {
        ContentValues values = new ContentValues();
        values.put("type", type); values.put("title", title); values.put("detail", detail == null ? "" : detail);
        return getWritableDatabase().insertOrThrow("entries", null, values);
    }

    public List<Entry> list(String type) {
        List<Entry> result = new ArrayList<>();
        Cursor c = getReadableDatabase().query("entries",
                new String[]{"id","type","title","detail","created_at"},
                type == null ? null : "type=?", type == null ? null : new String[]{type},
                null, null, "id DESC");
        try {
            while (c.moveToNext()) result.add(new Entry(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4)));
        } finally { c.close(); }
        return result;
    }

    public int count(String type) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM entries WHERE type=?", new String[]{type});
        try { return c.moveToFirst() ? c.getInt(0) : 0; } finally { c.close(); }
    }

    public void delete(long id) { getWritableDatabase().delete("entries", "id=?", new String[]{String.valueOf(id)}); }
}
