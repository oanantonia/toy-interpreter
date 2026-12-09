package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V>{
    private final HashMap<K, V> map = new HashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
        return map.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!map.containsKey(key))
            throw new ADTException("Key " + key + " is not defined.");
        return map.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        map.put(key, value);
    }

    @Override
    public synchronized void update(K key, V newValue) throws ADTException {
        if (!map.containsKey(key))
            throw new ADTException("Key " + key + " is not defined.");
        map.replace(key, newValue);
    }

    @Override
    public synchronized String toString() {
        return map.toString();
    }

    @Override
    public synchronized void remove(K key) throws ADTException{
        if (!map.containsKey(key))
            throw new ADTException("Key " + key + " is not defined.");
        map.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap(){
        return Map.copyOf(map);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        var copy = new MyDictionary<K, V>();
        map.forEach(copy::put);
        return copy;
    }
}
