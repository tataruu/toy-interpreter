package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K,V> implements IDictionary<K,V>{

    private HashMap<K,V> dictionary;

    //constructor
    public MyDictionary(){
        this.dictionary = new HashMap<>();
    }

    @Override
    public synchronized IDictionary<K,V>copy(){
        MyDictionary<K,V> result = new MyDictionary<>();
        result.dictionary.putAll(dictionary);
        return result;
    }

    @Override
    public synchronized boolean isDefined(K key) {
        return dictionary.containsKey(key);

    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if(!isDefined(key))
            throw new ADTException("Key is not defined");
        return dictionary.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        dictionary.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if(!isDefined(key))
            throw new ADTException("Key is not defined");
        dictionary.replace(key, value);

    }

    @Override
    public synchronized String toString() {
        return dictionary.toString();
    }

    @Override
    public synchronized Map<K,V> toMap() {
        return Map.copyOf(dictionary);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if(!isDefined(key))
            throw new ADTException("Key is not defined");
        dictionary.remove(key);

    }
}
