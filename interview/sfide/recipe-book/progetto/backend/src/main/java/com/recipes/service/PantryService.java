package com.recipes.service;

import com.recipes.dto.PantryItemView;
import com.recipes.model.PantryItem;
import com.recipes.repository.PantryItemRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class PantryService {

    private final PantryItemRepository items;

    PantryService(PantryItemRepository items) {
        this.items = items;
    }

    public List<PantryItemView> all() {
        return items.findAllByOrderByNameAsc().stream()
                .map(item -> new PantryItemView(item.getId(), item.getName()))
                .toList();
    }

    /** The names of everything that is at home. */
    public Set<String> names() {
        return items.findAll().stream().map(PantryItem::getName).collect(Collectors.toSet());
    }

    /** Adds something. If it is already at home, nothing changes. */
    public void add(String text) {
        String name = text.strip().toLowerCase();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Write a name");
        }
        if (!items.existsByName(name)) {
            items.save(new PantryItem(name));
        }
    }

    public void remove(long itemId) {
        items.deleteById(itemId);
    }
}
