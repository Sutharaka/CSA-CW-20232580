package com.smartcampus.models;

import java.util.List;
import com.smartcampus.models.GeniricModel;

/*
 * @author Sutharaka Fernando
 */
public class GeniricDAO<T extends GeniricModel> {

    private final List<T> items;

    public GeniricDAO(List<T> items) {
        this.items = items;
    }

    public List<T> getAll() {
        return items;
    }

    public T getById(String id) {
        for (T item : items) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    public void add(T item) {
        items.add(item);
    }

    public void update(T updatedItem) {
        for (int i = 0; i < items.size(); i++) {
            T item = items.get(i);
            if (item.getId().equals(updatedItem.getId())) {
                items.set(i, updatedItem);
                return;
            }
        }
    }

    public void delete(T item) {
        items.remove(items.get(items.indexOf(item)));
    }

}
