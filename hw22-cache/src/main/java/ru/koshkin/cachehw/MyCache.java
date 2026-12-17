package ru.koshkin.cachehw;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class MyCache<K, V> implements HwCache<K, V> {
    // Надо реализовать эти методы

    private final Map<K, V> map = new WeakHashMap<>();

    private final List<HwListener<K, V>> listeners=new ArrayList<>();

    @Override
    public void put(K key, V value) {
        map.put(key, value);
        listeners.forEach(listeners -> listeners.notify(key, value, "put"));
    }

    @Override
    public void remove(K key) {
        map.remove(key);
        listeners.forEach(listeners -> listeners.notify(key, null, "remove"));
    }

    @Override
    public V get(K key) {
        listeners.forEach(listeners -> listeners.notify(key, null, "get"));
        return map.get(key);
    }

    @Override
    public void addListener(HwListener<K, V> listener) {
        this.listeners.add(listener);
    }

    @Override
    public void removeListener(HwListener<K, V> listener) {
        this.listeners.remove(listener);
    }

    @Override
    public int getSize() {
        return this.map.size();
    }
}
