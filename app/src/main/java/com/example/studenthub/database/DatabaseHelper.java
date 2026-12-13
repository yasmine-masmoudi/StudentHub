package com.example.studenthub.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.studenthub.models.Task;

import com.example.studenthub.models.Subject;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "studenthub.db";
    private static final int DATABASE_VERSION = 2;
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "password TEXT NOT NULL)");

        db.execSQL("CREATE TABLE subjects (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "code TEXT NOT NULL, " +
                "teacher TEXT, " +
                "description TEXT, " +
                "user_id INTEGER NOT NULL, " +
                "FOREIGN KEY(user_id) REFERENCES users(id))");

        createTasksTable(db);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createTasksTable(db);
        }
    }
    // INSCRIPTION
    public long registerUser(String name, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("full_name", name);
        values.put("email", email);
        values.put("password", password);

        return db.insert("users", null, values);
    }

    // CONNEXION : retourne l'identifiant de l'utilisateur
    public int authenticateUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email=? AND password=?",
                new String[]{email, password});

        int userId = -1;

        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }

        cursor.close();
        return userId;
    }

    // AJOUT D'UNE MATIÈRE
    public long addSubject(Subject subject) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", subject.getName());
        values.put("code", subject.getCode());
        values.put("teacher", subject.getTeacher());
        values.put("description", subject.getDescription());
        values.put("user_id", subject.getUserId());

        return db.insert("subjects", null, values);
    }

    // LISTE DES MATIÈRES D'UN UTILISATEUR
    public ArrayList<Subject> getSubjects(int userId) {
        ArrayList<Subject> subjects = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM subjects WHERE user_id=? ORDER BY name",
                new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            subjects.add(new Subject(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("code")),
                    cursor.getString(cursor.getColumnIndexOrThrow("teacher")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("user_id"))
            ));
        }

        cursor.close();
        return subjects;
    }

    // MODIFICATION
    public int updateSubject(Subject subject) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", subject.getName());
        values.put("code", subject.getCode());
        values.put("teacher", subject.getTeacher());
        values.put("description", subject.getDescription());

        return db.update("subjects", values,
                "id=? AND user_id=?",
                new String[]{
                        String.valueOf(subject.getId()),
                        String.valueOf(subject.getUserId())
                });
    }

    // SUPPRESSION
    public int deleteSubject(int subjectId, int userId) {
        SQLiteDatabase db = getWritableDatabase();

        return db.delete("subjects",
                "id=? AND user_id=?",
                new String[]{
                        String.valueOf(subjectId),
                        String.valueOf(userId)
                });
    }
    private void createTasksTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS tasks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "due_date TEXT NOT NULL, " +
                "priority TEXT NOT NULL, " +
                "status TEXT NOT NULL DEFAULT 'TODO', " +
                "subject_id INTEGER NOT NULL, " +
                "user_id INTEGER NOT NULL, " +
                "FOREIGN KEY(subject_id) REFERENCES subjects(id), " +
                "FOREIGN KEY(user_id) REFERENCES users(id))");
    }
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }


    // Vérifier que la matière appartient bien à l'utilisateur
    private boolean subjectBelongsToUser(SQLiteDatabase db,
                                         int subjectId, int userId) {
        Cursor cursor = db.rawQuery(
                "SELECT id FROM subjects WHERE id=? AND user_id=?",
                new String[]{
                        String.valueOf(subjectId),
                        String.valueOf(userId)
                }
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    // CREATE
    public long addTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();

        if (!subjectBelongsToUser(db, task.getSubjectId(), task.getUserId())) {
            return -1;
        }

        ContentValues values = new ContentValues();
        values.put("title", task.getTitle());
        values.put("description", task.getDescription());
        values.put("due_date", task.getDueDate());
        values.put("priority", task.getPriority());
        values.put("status", task.getStatus());
        values.put("subject_id", task.getSubjectId());
        values.put("user_id", task.getUserId());

        return db.insert("tasks", null, values);
    }

    // READ : tâches de l'utilisateur connecté avec le nom de la matière
    public ArrayList<Task> getTasks(int userId) {
        ArrayList<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT t.*, s.name AS subject_name " +
                        "FROM tasks t " +
                        "INNER JOIN subjects s ON t.subject_id = s.id " +
                        "WHERE t.user_id=? AND s.user_id=? " +
                        "ORDER BY t.due_date ASC",
                new String[]{
                        String.valueOf(userId),
                        String.valueOf(userId)
                }
        );

        try {
            while (cursor.moveToNext()) {
                tasks.add(new Task(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("due_date")),
                        cursor.getString(cursor.getColumnIndexOrThrow("priority")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("subject_id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("user_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("subject_name"))
                ));
            }
        } finally {
            cursor.close();
        }

        return tasks;
    }

    // READ : une tâche précise appartenant à l'utilisateur
    public Task getTaskById(int taskId, int userId) {
        for (Task task : getTasks(userId)) {
            if (task.getId() == taskId) {
                return task;
            }
        }
        return null;
    }

    // UPDATE
    public int updateTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();

        if (!subjectBelongsToUser(db, task.getSubjectId(), task.getUserId())) {
            return 0;
        }

        ContentValues values = new ContentValues();
        values.put("title", task.getTitle());
        values.put("description", task.getDescription());
        values.put("due_date", task.getDueDate());
        values.put("priority", task.getPriority());
        values.put("status", task.getStatus());
        values.put("subject_id", task.getSubjectId());

        return db.update(
                "tasks",
                values,
                "id=? AND user_id=?",
                new String[]{
                        String.valueOf(task.getId()),
                        String.valueOf(task.getUserId())
                }
        );
    }

    // UPDATE : statut uniquement
    public int updateTaskStatus(int taskId, int userId, String status) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("status", status);

        return db.update(
                "tasks",
                values,
                "id=? AND user_id=?",
                new String[]{
                        String.valueOf(taskId),
                        String.valueOf(userId)
                }
        );
    }

    // DELETE
    public int deleteTask(int taskId, int userId) {
        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                "tasks",
                "id=? AND user_id=?",
                new String[]{
                        String.valueOf(taskId),
                        String.valueOf(userId)
                }
        );
    }
    public String[] getUserInfo(int userId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT full_name, email FROM users WHERE id=?",
                new String[]{String.valueOf(userId)}
        );

        String[] userInfo = null;

        try {
            if (cursor.moveToFirst()) {
                userInfo = new String[]{
                        cursor.getString(0),
                        cursor.getString(1)
                };
            }
        } finally {
            cursor.close();
        }

        return userInfo;
    }


    public int updateUser(int userId, String name, String email) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("full_name", name);
        values.put("email", email);

        return db.update(
                "users",
                values,
                "id=?",
                new String[]{String.valueOf(userId)}
        );
    }

    // Vérifier le mot de passe actuel
    public boolean verifyPassword(int userId, String password) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT password FROM users WHERE id=?",
                new String[]{String.valueOf(userId)}
        );

        boolean valid = false;

        if (cursor.moveToFirst()) {
            valid = password.equals(cursor.getString(0));
        }

        cursor.close();
        return valid;
    }

    // Modifier le mot de passe
    public int updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("password", newPassword);

        return db.update(
                "users",
                values,
                "id=?",
                new String[]{String.valueOf(userId)}
        );
    }

}