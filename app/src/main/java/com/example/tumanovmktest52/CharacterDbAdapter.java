package com.example.tumanovmktest52;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Адаптер RecyclerView для отображения персонажей из базы данных.
// Поддерживает переключение флага «в коллекции» и удаление записи.
public class CharacterDbAdapter extends
        RecyclerView.Adapter<CharacterDbAdapter.ViewHolder> {

    public interface OnToggleOwned { void toggle(CharacterDbModel ch); }
    public interface OnDeleteCharacter { void delete(CharacterDbModel ch, int position); }

    private final List<CharacterDbModel> characters;
    private final OnToggleOwned onToggle;
    private final OnDeleteCharacter onDelete;

    public CharacterDbAdapter(List<CharacterDbModel> characters,
                              OnToggleOwned onToggle,
                              OnDeleteCharacter onDelete) {
        this.characters = characters;
        this.onToggle   = onToggle;
        this.onDelete   = onDelete;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_character_db, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CharacterDbModel ch = characters.get(position);
        holder.bind(ch, onToggle, onDelete);
    }

    @Override
    public int getItemCount() { return characters.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvPath;
        private final TextView tvElement;
        private final TextView tvRarity;
        private final Button   btnOwned;
        private final Button   btnDelete;

        ViewHolder(View view) {
            super(view);
            tvName    = view.findViewById(R.id.tv_char_name);
            tvPath    = view.findViewById(R.id.tv_char_path);
            tvElement = view.findViewById(R.id.tv_char_element);
            tvRarity  = view.findViewById(R.id.tv_char_rarity);
            btnOwned  = view.findViewById(R.id.btn_toggle_owned);
            btnDelete = view.findViewById(R.id.btn_delete_char);
        }

        void bind(CharacterDbModel ch,
                  OnToggleOwned onToggle,
                  OnDeleteCharacter onDelete) {
            tvName.setText(ch.getName());
            tvPath.setText("Путь: " + ch.getPath());
            tvElement.setText("Стихия: " + ch.getElement());
            tvRarity.setText(ch.getRarityStars());

            // Текст кнопки зависит от флага владения
            btnOwned.setText(ch.getIsOwned() == 1 ? "✓ Есть" : "Нет");
            btnOwned.setOnClickListener(v -> onToggle.toggle(ch));

            btnDelete.setOnClickListener(v -> onDelete.delete(ch, getAdapterPosition()));
        }
    }
}
