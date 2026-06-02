package com.example.tumanovmktest52;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Активность демонстрирует:
//  • Часть 1: запись / получение / изменение / удаление имени пользователя через SharedPreferences
//  • Часть 2: полноценные CRUD-операции над таблицей персонажей Honkai: Star Rail в SQLite
public class DatabaseActivity extends AppCompatActivity {

    // ──── SharedPreferences ────────────────────────────────────────────────
    private static final String PREFS_NAME = "userPrefs";
    private static final String KEY_USERNAME = "username";

    private SharedPreferences prefs;
    private EditText etUsername;
    private TextView tvCurrentUser;

    // ──── SQLite ───────────────────────────────────────────────────────────
    private DatabaseHelper dbHelper;
    private CharacterDbAdapter dbAdapter;
    private List<CharacterDbModel> characterList;

    private EditText etSearchName;
    private EditText etNewName;
    private EditText etNewPath;
    private EditText etNewElement;
    private EditText etNewRarity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_database);

        // Кнопка «Назад» в ActionBar
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("База данных");
        }

        // ── Инициализация SharedPreferences ──
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        etUsername   = findViewById(R.id.et_username);
        tvCurrentUser = findViewById(R.id.tv_current_user);

        // Показываем сохранённое имя при открытии экрана
        showSavedUsername();

        Button btnSaveUser   = findViewById(R.id.btn_save_user);
        Button btnGetUser    = findViewById(R.id.btn_get_user);
        Button btnUpdateUser = findViewById(R.id.btn_update_user);
        Button btnDeleteUser = findViewById(R.id.btn_delete_user);

        btnSaveUser.setOnClickListener(v -> saveUsername());
        btnGetUser.setOnClickListener(v -> getUsername());
        btnUpdateUser.setOnClickListener(v -> updateUsername());
        btnDeleteUser.setOnClickListener(v -> deleteUsername());

        // ── Инициализация SQLite ──
        dbHelper     = new DatabaseHelper(this);
        characterList = dbHelper.getAllCharacters();

        RecyclerView recyclerView = findViewById(R.id.rv_characters_db);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbAdapter = new CharacterDbAdapter(characterList, this::onToggleOwned, this::onDeleteCharacter);
        recyclerView.setAdapter(dbAdapter);

        etSearchName  = findViewById(R.id.et_search_name);
        etNewName     = findViewById(R.id.et_new_name);
        etNewPath     = findViewById(R.id.et_new_path);
        etNewElement  = findViewById(R.id.et_new_element);
        etNewRarity   = findViewById(R.id.et_new_rarity);

        Button btnSearch = findViewById(R.id.btn_search);
        Button btnAdd    = findViewById(R.id.btn_add_character);
        Button btnShowAll = findViewById(R.id.btn_show_all);

        btnSearch.setOnClickListener(v -> searchCharacter());
        btnAdd.setOnClickListener(v -> addCharacter());
        btnShowAll.setOnClickListener(v -> showAllCharacters());
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  ЧАСТЬ 1 — SharedPreferences: имя пользователя
    // ═══════════════════════════════════════════════════════════════════════

    // Сохраняем имя пользователя в SharedPreferences
    private void saveUsername() {
        String name = etUsername.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Введите имя!", Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_USERNAME, name);
        editor.apply(); // асинхронное сохранение
        showSavedUsername();
        Toast.makeText(this, "Имя сохранено: " + name, Toast.LENGTH_SHORT).show();
    }

    // Читаем имя из SharedPreferences и показываем пользователю
    private void getUsername() {
        String name = prefs.getString(KEY_USERNAME, null);
        if (name != null) {
            Toast.makeText(this, "Сохранённое имя: " + name, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Имя не найдено", Toast.LENGTH_SHORT).show();
        }
        showSavedUsername();
    }

    // Обновляем имя — перезаписываем ключ тем же методом putString
    private void updateUsername() {
        String newName = etUsername.getText().toString().trim();
        if (newName.isEmpty()) {
            Toast.makeText(this, "Введите новое имя!", Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_USERNAME, newName);
        editor.apply();
        showSavedUsername();
        Toast.makeText(this, "Имя обновлено: " + newName, Toast.LENGTH_SHORT).show();
    }

    // Удаляем имя по ключу
    private void deleteUsername() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(KEY_USERNAME);
        editor.apply();
        showSavedUsername();
        Toast.makeText(this, "Имя удалено", Toast.LENGTH_SHORT).show();
    }

    // Обновляет TextView с текущим именем (или «не задано»)
    private void showSavedUsername() {
        String name = prefs.getString(KEY_USERNAME, null);
        tvCurrentUser.setText("Текущий пользователь: " +
                (name != null ? name : "не задан"));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  ЧАСТЬ 2 — SQLite: персонажи Honkai: Star Rail
    // ═══════════════════════════════════════════════════════════════════════

    // Добавляем нового персонажа из полей ввода
    private void addCharacter() {
        String name    = etNewName.getText().toString().trim();
        String path    = etNewPath.getText().toString().trim();
        String element = etNewElement.getText().toString().trim();
        String rarStr  = etNewRarity.getText().toString().trim();

        if (name.isEmpty() || path.isEmpty() || element.isEmpty() || rarStr.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        int rarity;
        try {
            rarity = Integer.parseInt(rarStr);
            if (rarity < 4 || rarity > 5) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Редкость: 4 или 5", Toast.LENGTH_SHORT).show();
            return;
        }

        CharacterDbModel newChar = new CharacterDbModel(name, path, element, rarity, 0);
        if (dbHelper.addCharacter(newChar)) {
            showAllCharacters(); // обновляем список
            clearInputFields();
            Toast.makeText(this, name + " добавлен(а)!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Ошибка добавления", Toast.LENGTH_SHORT).show();
        }
    }

    // Ищем персонажей по части имени
    private void searchCharacter() {
        String query = etSearchName.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Введите имя для поиска", Toast.LENGTH_SHORT).show();
            return;
        }
        List<CharacterDbModel> found = dbHelper.findByName(query);
        characterList.clear();
        characterList.addAll(found);
        dbAdapter.notifyDataSetChanged();
        Toast.makeText(this, "Найдено: " + found.size(), Toast.LENGTH_SHORT).show();
    }

    // Загружаем все записи из базы данных
    private void showAllCharacters() {
        characterList.clear();
        characterList.addAll(dbHelper.getAllCharacters());
        dbAdapter.notifyDataSetChanged();
    }

    // Обратный вызов из адаптера: переключаем флаг «в коллекции»
    private void onToggleOwned(CharacterDbModel ch) {
        int newOwned = ch.getIsOwned() == 1 ? 0 : 1;
        if (dbHelper.toggleOwned(ch.getId(), newOwned)) {
            ch.setIsOwned(newOwned);
            dbAdapter.notifyDataSetChanged();
        }
    }

    // Обратный вызов из адаптера: удаляем персонажа
    private void onDeleteCharacter(CharacterDbModel ch, int position) {
        if (dbHelper.deleteCharacter(ch.getId())) {
            characterList.remove(position);
            dbAdapter.notifyItemRemoved(position);
            Toast.makeText(this, ch.getName() + " удалён(а)", Toast.LENGTH_SHORT).show();
        }
    }

    // Очищаем поля добавления после успешной вставки
    private void clearInputFields() {
        etNewName.setText("");
        etNewPath.setText("");
        etNewElement.setText("");
        etNewRarity.setText("");
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
