package com.example.tumanovmktest52;

// Модель персонажа для базы данных.
// Содержит 5 полей (помимо id): name, path, element, rarity, is_owned.
public class CharacterDbModel {
    private int id;          // первичный ключ
    private String name;     // имя персонажа
    private String path;     // путь (Охота, Разрушение и т.д.)
    private String element;  // стихия (Огонь, Лёд, Молния и т.д.)
    private int rarity;      // редкость (4 или 5 звёзд)
    private int isOwned;     // владеет ли пользователь (1 = да, 0 = нет)

    public CharacterDbModel(int id, String name, String path,
                            String element, int rarity, int isOwned) {
        this.id = id;
        this.name = name;
        this.path = path;
        this.element = element;
        this.rarity = rarity;
        this.isOwned = isOwned;
    }

    // Конструктор без id (для вставки новых записей — id генерируется автоматически)
    public CharacterDbModel(String name, String path,
                            String element, int rarity, int isOwned) {
        this(-1, name, path, element, rarity, isOwned);
    }

    public int getId()       { return id; }
    public String getName()  { return name; }
    public String getPath()  { return path; }
    public String getElement(){ return element; }
    public int getRarity()   { return rarity; }
    public int getIsOwned()  { return isOwned; }

    public void setId(int id)           { this.id = id; }
    public void setName(String name)    { this.name = name; }
    public void setPath(String path)    { this.path = path; }
    public void setElement(String el)   { this.element = el; }
    public void setRarity(int rarity)   { this.rarity = rarity; }
    public void setIsOwned(int isOwned) { this.isOwned = isOwned; }

    // Удобный метод для отображения редкости в виде звёзд
    public String getRarityStars() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rarity; i++) sb.append("★");
        return sb.toString();
    }
}
