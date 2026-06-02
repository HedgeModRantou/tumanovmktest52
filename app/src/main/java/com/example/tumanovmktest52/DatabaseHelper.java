package com.example.tumanovmktest52;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

// Помощник для работы с базой данных персонажей Honkai: Star Rail.
// Наследует SQLiteOpenHelper и реализует методы записи, поиска, изменения и удаления.
public class DatabaseHelper extends SQLiteOpenHelper {

    // Название файла базы данных и версия схемы
    private static final String DATABASE_NAME = "hsr_characters.db";
    private static final int DATABASE_VERSION = 1;

    // Название таблицы и столбцов
    private static final String TABLE_NAME  = "characters";
    private static final String COL_ID      = "id";
    private static final String COL_NAME    = "name";
    private static final String COL_PATH    = "path";
    private static final String COL_ELEMENT = "element";
    private static final String COL_RARITY  = "rarity";
    private static final String COL_OWNED   = "is_owned";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Вызывается при первом обращении к БД — создаёт таблицу
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable =
                "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                COL_ID      + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME    + " TEXT NOT NULL, " +
                COL_PATH    + " TEXT, " +
                COL_ELEMENT + " TEXT, " +
                COL_RARITY  + " INTEGER, " +
                COL_OWNED   + " INTEGER DEFAULT 0)";
        db.execSQL(createTable);

        // Заполняем стартовыми данными из игры
        seedData(db);
    }

    // Вызывается при обновлении версии схемы — пересоздаём таблицу
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Начальное наполнение: несколько персонажей по каждому пути
    private void seedData(SQLiteDatabase db) {
        String[][] data = {
            // name,               path,           element,    rarity, owned
            {"Дань Хэн",          "Охота",         "Ветер",    "5",    "0"},
            {"Зеле",              "Охота",         "Молния",   "5",    "0"},
            {"Топаз",             "Охота",         "Огонь",    "5",    "0"},
            {"Бутхилл",           "Охота",         "Огонь",    "5",    "0"},
            {"Март 7",            "Охота",         "Лёд",      "4",    "1"},
            {"Клара",             "Разрушение",    "Физика",   "5",    "0"},
            {"Блэйд",             "Разрушение",    "Ветер",    "5",    "0"},
            {"Светлячок",         "Разрушение",    "Огонь",    "5",    "0"},
            {"Фаэнон",            "Разрушение",    "Огонь",    "5",    "0"},
            {"Химеко",            "Эрудиция",      "Огонь",    "5",    "0"},
            {"Яшма",              "Эрудиция",      "Квант",    "5",    "0"},
            {"Аргенти",           "Эрудиция",      "Физика",   "5",    "0"},
            {"Герта",             "Эрудиция",      "Лёд",      "4",    "1"},
            {"Броня",             "Гармония",      "Молния",   "5",    "0"},
            {"Зарянка",           "Гармония",      "Физика",   "4",    "1"},
            {"Жуань Мэй",         "Гармония",      "Огонь",    "5",    "0"},
            {"Воскресенье",       "Гармония",      "Воображение","5",  "0"},
            {"Кафка",             "Небытие",       "Молния",   "5",    "0"},
            {"Чёрный лебедь",     "Небытие",       "Ветер",    "5",    "0"},
            {"Гуйнайфэнь",        "Небытие",       "Ветер",    "4",    "1"},
            {"Байлу",             "Изобилие",      "Молния",   "5",    "0"},
            {"Хо Хо",             "Изобилие",      "Ветер",    "4",    "1"},
            {"Галлахер",          "Изобилие",      "Огонь",    "4",    "1"},
            {"Лоча",              "Изобилие",      "Ветер",    "5",    "0"},
            {"Фу Сюань",          "Сохранение",    "Квант",    "5",    "0"},
            {"Авантюрин",         "Сохранение",    "Воображение","5",  "0"},
            {"Гепард",            "Сохранение",    "Лёд",      "5",    "0"},
        };

        for (String[] row : data) {
            ContentValues cv = new ContentValues();
            cv.put(COL_NAME,    row[0]);
            cv.put(COL_PATH,    row[1]);
            cv.put(COL_ELEMENT, row[2]);
            cv.put(COL_RARITY,  Integer.parseInt(row[3]));
            cv.put(COL_OWNED,   Integer.parseInt(row[4]));
            db.insert(TABLE_NAME, null, cv);
        }
    }

    // ─── CREATE ──────────────────────────────────────────────────────────────

    // Добавляет нового персонажа в базу данных.
    // Возвращает true при успехе, false при ошибке.
    public boolean addCharacter(CharacterDbModel ch) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME,    ch.getName());
        cv.put(COL_PATH,    ch.getPath());
        cv.put(COL_ELEMENT, ch.getElement());
        cv.put(COL_RARITY,  ch.getRarity());
        cv.put(COL_OWNED,   ch.getIsOwned());
        long result = db.insert(TABLE_NAME, null, cv);
        db.close();
        return result != -1;
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    // Возвращает список всех персонажей из базы данных.
    public List<CharacterDbModel> getAllCharacters() {
        List<CharacterDbModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToModel(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // Ищет персонажей по имени (частичное совпадение, без учёта регистра).
    public List<CharacterDbModel> findByName(String namePart) {
        List<CharacterDbModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                COL_NAME + " LIKE ?",
                new String[]{"%" + namePart + "%"},
                null, null, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToModel(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // Возвращает всех персонажей выбранного пути.
    public List<CharacterDbModel> findByPath(String path) {
        List<CharacterDbModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                COL_PATH + " = ?",
                new String[]{path},
                null, null, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToModel(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    // Обновляет все поля персонажа по его id.
    // Возвращает true, если хотя бы одна строка была изменена.
    public boolean updateCharacter(CharacterDbModel ch) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME,    ch.getName());
        cv.put(COL_PATH,    ch.getPath());
        cv.put(COL_ELEMENT, ch.getElement());
        cv.put(COL_RARITY,  ch.getRarity());
        cv.put(COL_OWNED,   ch.getIsOwned());
        int rows = db.update(TABLE_NAME, cv, COL_ID + " = ?",
                new String[]{String.valueOf(ch.getId())});
        db.close();
        return rows > 0;
    }

    // Переключает флаг «в коллекции» для персонажа с заданным id.
    public boolean toggleOwned(int id, int newOwned) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_OWNED, newOwned);
        int rows = db.update(TABLE_NAME, cv, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    // Удаляет персонажа по id.
    // Возвращает true, если строка была удалена.
    public boolean deleteCharacter(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_NAME, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // ─── Вспомогательный метод ────────────────────────────────────────────────

    // Создаёт объект CharacterDbModel из текущей строки Cursor-а.
    private CharacterDbModel cursorToModel(Cursor c) {
        return new CharacterDbModel(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                c.getString(c.getColumnIndexOrThrow(COL_PATH)),
                c.getString(c.getColumnIndexOrThrow(COL_ELEMENT)),
                c.getInt(c.getColumnIndexOrThrow(COL_RARITY)),
                c.getInt(c.getColumnIndexOrThrow(COL_OWNED)));
    }
}
