package com.example.bookshelf;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "library.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BOOKS = "books";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_YEAR_PUBLISHED = "year_published";
    public static final String COL_AVAILABLE = "available";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BOOKS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_AUTHOR + " TEXT NOT NULL, " +
                COL_YEAR_PUBLISHED + " INTEGER NOT NULL, " +
                COL_AVAILABLE + " INTEGER NOT NULL DEFAULT 1)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        onCreate(db);
    }

    public long addBook(String title, String author, int yearPublished, boolean available) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_AUTHOR, author);
        values.put(COL_YEAR_PUBLISHED, yearPublished);
        values.put(COL_AVAILABLE, available ? 1 : 0);
        return db.insert(TABLE_BOOKS, null, values);
    }

    public List<Book> getBooks(String titleQuery) {
        List<Book> bookList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = null;
        String[] selectionArgs = null;

        if (titleQuery != null && !titleQuery.trim().isEmpty()) {
            selection = COL_TITLE + " LIKE ?";
            selectionArgs = new String[]{"%" + titleQuery.trim() + "%"};
        }

        Cursor cursor = db.query(
                TABLE_BOOKS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                COL_ID + " DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE));
                String author = cursor.getString(cursor.getColumnIndexOrThrow(COL_AUTHOR));
                int year = cursor.getInt(cursor.getColumnIndexOrThrow(COL_YEAR_PUBLISHED));
                boolean available = cursor.getInt(cursor.getColumnIndexOrThrow(COL_AVAILABLE)) == 1;
                bookList.add(new Book(id, title, author, year, available));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return bookList;
    }

    public int updateBook(int id, String title, String author, int yearPublished, boolean available) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_AUTHOR, author);
        values.put(COL_YEAR_PUBLISHED, yearPublished);
        values.put(COL_AVAILABLE, available ? 1 : 0);
        return db.update(TABLE_BOOKS, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int deleteBook(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_BOOKS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int getTotalBookCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_BOOKS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}