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
    private static final int DB_VERSION = 4;

    public static final class Entry {
        public final long id;
        public final String type, title, detail, createdAt, status;
        public final Long companyId, projectId, assignedAgentId;
        Entry(long id, String type, String title, String detail, String createdAt, String status,
              Long companyId, Long projectId, Long assignedAgentId) {
            this.id=id; this.type=type; this.title=title; this.detail=detail; this.createdAt=createdAt;
            this.status=status; this.companyId=companyId; this.projectId=projectId; this.assignedAgentId=assignedAgentId;
        }
    }

    public LocalStore(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE entries (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL, title TEXT NOT NULL, detail TEXT NOT NULL DEFAULT '', status TEXT NOT NULL DEFAULT 'OPEN', created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, company_id INTEGER, project_id INTEGER, assigned_agent_id INTEGER)");
        db.execSQL("CREATE TABLE activity (id INTEGER PRIMARY KEY AUTOINCREMENT, instruction TEXT NOT NULL, status TEXT NOT NULL, result TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        db.execSQL("CREATE INDEX idx_entries_type ON entries(type)");
        db.execSQL("CREATE INDEX idx_entries_project ON entries(project_id)");
        db.execSQL("CREATE INDEX idx_entries_agent ON entries(assigned_agent_id)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) db.execSQL("CREATE TABLE IF NOT EXISTS activity (id INTEGER PRIMARY KEY AUTOINCREMENT, instruction TEXT NOT NULL, status TEXT NOT NULL, result TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        if (oldVersion < 3) db.execSQL("ALTER TABLE entries ADD COLUMN status TEXT NOT NULL DEFAULT 'OPEN'");
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE entries ADD COLUMN company_id INTEGER");
            db.execSQL("ALTER TABLE entries ADD COLUMN project_id INTEGER");
            db.execSQL("ALTER TABLE entries ADD COLUMN assigned_agent_id INTEGER");
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_entries_type ON entries(type)");
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_entries_project ON entries(project_id)");
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_entries_agent ON entries(assigned_agent_id)");
        }
    }

    public long add(String type, String title, String detail) {
        return add(type, title, detail, null, null, null);
    }

    public long add(String type, String title, String detail, Long companyId, Long projectId, Long assignedAgentId) {
        ContentValues values = new ContentValues();
        values.put("type", type); values.put("title", title); values.put("detail", detail == null ? "" : detail);
        if (companyId != null) values.put("company_id", companyId);
        if (projectId != null) values.put("project_id", projectId);
        if (assignedAgentId != null) values.put("assigned_agent_id", assignedAgentId);
        return getWritableDatabase().insertOrThrow("entries", null, values);
    }

    public List<Entry> list(String type) {
        List<Entry> result = new ArrayList<>();
        Cursor c = getReadableDatabase().query("entries",
                new String[]{"id","type","title","detail","created_at","status","company_id","project_id","assigned_agent_id"},
                type == null ? null : "type=?", type == null ? null : new String[]{type},
                null, null, "id DESC");
        try {
            while (c.moveToNext()) result.add(new Entry(c.getLong(0), c.getString(1), c.getString(2), c.getString(3),
                    c.getString(4), c.getString(5), nullableLong(c,6), nullableLong(c,7), nullableLong(c,8)));
        } finally { c.close(); }
        return result;
    }

    private Long nullableLong(Cursor c, int index) { return c.isNull(index) ? null : c.getLong(index); }

    public String titleFor(long id) {
        Cursor c = getReadableDatabase().query("entries", new String[]{"title"}, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        try { return c.moveToFirst() ? c.getString(0) : "Deleted record"; } finally { c.close(); }
    }

    public Entry findByTitle(String type, String title) {
        Cursor c=getReadableDatabase().query("entries",
                new String[]{"id","type","title","detail","created_at","status","company_id","project_id","assigned_agent_id"},
                "type=? AND lower(title)=lower(?)",new String[]{type,title},null,null,"id DESC","1");
        try {
            if(!c.moveToFirst()) return null;
            return new Entry(c.getLong(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),
                    nullableLong(c,6),nullableLong(c,7),nullableLong(c,8));
        } finally { c.close(); }
    }

    public int count(String type) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM entries WHERE type=?", new String[]{type});
        try { return c.moveToFirst() ? c.getInt(0) : 0; } finally { c.close(); }
    }

    public void updateEntry(long id, String title, String detail, Long companyId, Long projectId, Long assignedAgentId) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("detail", detail == null ? "" : detail);
        if (companyId == null) values.putNull("company_id"); else values.put("company_id", companyId);
        if (projectId == null) values.putNull("project_id"); else values.put("project_id", projectId);
        if (assignedAgentId == null) values.putNull("assigned_agent_id"); else values.put("assigned_agent_id", assignedAgentId);
        getWritableDatabase().update("entries", values, "id=?", new String[]{String.valueOf(id)});
    }

    public void updateStatus(long id, String status) {
        ContentValues values = new ContentValues(); values.put("status", status);
        getWritableDatabase().update("entries", values, "id=? AND type='tasks'", new String[]{String.valueOf(id)});
    }

    public void assignAgent(long taskId, Long agentId) {
        ContentValues values = new ContentValues();
        if (agentId == null) values.putNull("assigned_agent_id"); else values.put("assigned_agent_id", agentId);
        getWritableDatabase().update("entries", values, "id=? AND type='tasks'", new String[]{String.valueOf(taskId)});
    }

    public void delete(long id) {
        SQLiteDatabase db=getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor c=db.query("entries",new String[]{"type"},"id=?",new String[]{String.valueOf(id)},null,null,null);
            String type=null;
            try { if(c.moveToFirst()) type=c.getString(0); } finally { c.close(); }
            if ("companies".equals(type)) {
                db.execSQL("UPDATE entries SET company_id=NULL WHERE company_id=?",new Object[]{id});
            } else if ("projects".equals(type)) {
                db.execSQL("UPDATE entries SET project_id=NULL WHERE project_id=?",new Object[]{id});
            } else if ("agents".equals(type)) {
                db.execSQL("UPDATE entries SET assigned_agent_id=NULL WHERE assigned_agent_id=?",new Object[]{id});
            }
            db.delete("entries","id=?",new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    public static final class ActivityEntry {
        public final long id;
        public final String instruction, status, result, createdAt;
        ActivityEntry(long id, String instruction, String status, String result, String createdAt) {
            this.id=id; this.instruction=instruction; this.status=status; this.result=result; this.createdAt=createdAt;
        }
    }

    public long logActivity(String instruction, String status, String result) {
        ContentValues values = new ContentValues();
        values.put("instruction", instruction); values.put("status", status); values.put("result", result);
        return getWritableDatabase().insertOrThrow("activity", null, values);
    }

    public List<ActivityEntry> listActivity() {
        List<ActivityEntry> result = new ArrayList<>();
        Cursor c = getReadableDatabase().query("activity",
                new String[]{"id","instruction","status","result","created_at"},
                null, null, null, null, "id DESC", "100");
        try {
            while (c.moveToNext()) result.add(new ActivityEntry(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4)));
        } finally { c.close(); }
        return result;
    }
}
