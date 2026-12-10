package com.emsi.mobile.todoapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.emsi.mobile.todoapp.model.TodoTask;

import java.util.ArrayList;
import java.util.List;

public class ToDoDatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "ToDoDatabaseHelper";

    private static final String DATABASE_NAME = "todo.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_TASK = "TodoTask";
    public static final String COL_ID = "id";
    public static final String COL_IS_DONE = "isDone";
    public static final String COL_DESCRIPTION = "description";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_TASK + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_IS_DONE + " INTEGER DEFAULT 0, "
                    + COL_DESCRIPTION + " TEXT NOT NULL"
                    + ");";

    // Une seule instance : SQLiteOpenHelper gère la connexion
    private static ToDoDatabaseHelper instance;

    public static synchronized ToDoDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new ToDoDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private ToDoDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
        Log.d(TAG, "Table " + TABLE_TASK + " créée");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASK);
        onCreate(db);
    }

    public long insertTask(String description) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DESCRIPTION, description);
        values.put(COL_IS_DONE, 0);
        long id = db.insert(TABLE_TASK, null, values);
        Log.d(TAG, "insertTask('" + description + "') -> id=" + id);
        return id;
    }

    public List<TodoTask> getAllTasks() {
        List<TodoTask> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASK, null, null, null, null, null, COL_ID + " DESC");
        try {
            int idIdx = cursor.getColumnIndexOrThrow(COL_ID);
            int doneIdx = cursor.getColumnIndexOrThrow(COL_IS_DONE);
            int descIdx = cursor.getColumnIndexOrThrow(COL_DESCRIPTION);
            while (cursor.moveToNext()) {
                tasks.add(new TodoTask(
                        cursor.getInt(idIdx),
                        cursor.getInt(doneIdx) == 1,
                        cursor.getString(descIdx)));
            }
        } finally {
            cursor.close(); // toujours fermer le Cursor
        }
        Log.d(TAG, "getAllTasks() -> " + tasks.size() + " tâche(s)");
        return tasks;
    }

    public int updateTaskStatus(int id, boolean isDone) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_DONE, isDone ? 1 : 0);
        int rows = db.update(TABLE_TASK, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
        Log.d(TAG, "updateTaskStatus(" + id + ", " + isDone + ") -> " + rows + " ligne(s)");
        return rows;
    }

    public int deleteTask(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_TASK, COL_ID + " = ?", new String[]{String.valueOf(id)});
        Log.d(TAG, "deleteTask(" + id + ") -> " + rows + " ligne(s)");
        return rows;
    }
}