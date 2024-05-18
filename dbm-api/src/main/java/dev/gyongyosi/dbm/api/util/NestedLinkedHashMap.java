package dev.gyongyosi.dbm.api.util;

import java.util.*;
import java.util.stream.Collectors;

public class NestedLinkedHashMap implements Map<String, Object> {
    private Map<String, Object> map = new LinkedHashMap<>();
    private final char splitChar;

    public NestedLinkedHashMap() {
        this('.');
    }

    public NestedLinkedHashMap(char splitChar) {
        this.splitChar = splitChar;
    }

    private int size = 0;

    @Override
    public Object get(Object key) {
        Map<String, Object> map = getNestedMap(key.toString(), false);
        if (map == null)
            return null;
        return map.get(key.toString().substring(key.toString().lastIndexOf(".") + 1));
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        Map<String, Object> map = getNestedMap(key.toString(), false);
        if (map == null)
            return false;
        return (map.containsKey(key.toString().substring(key.toString().lastIndexOf(".") + 1)));
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(map, value);
    }

    @Override
    public Object put(String key, Object value) {
        if (value == null)
            throw new NullPointerException("You cannot add null to this Map.");
        Map<String, Object> map = getNestedMap(key, true);
        String[] split = key.split("[" + splitChar + "]");
        Object prevValue = map.put(split[split.length - 1], value);
        if (prevValue == null)
            size++;
        return prevValue;
    }

    @Override
    public Object remove(Object key) {
        Map<String, Object> map = getNestedMap(key.toString(), false);
        String[] split = key.toString().split("[" + splitChar + "]");
        if (map == null)
            return null;
        Object prevValue = map.remove(split[split.length - 1]);
        if (map.isEmpty() && map != this.map)
            remove(key.toString().substring(0, key.toString().lastIndexOf(".") + 1));
        if (prevValue != null && !(prevValue instanceof Map))
            size--;
        return prevValue;
    }

    @Override
    public void putAll(Map<? extends String, ?> m) {
        m.forEach(this::put);
    }

    @Override
    public void clear() {
        map = new LinkedHashMap<>();
        size = 0;
    }

    @Override
    public Set<String> keySet() {
        return getKeysInMap(null);
    }

    @Override
    public Collection<Object> values() {
        return getValues(null);
    }

    @Override
    public Set<Map.Entry<String, Object>> entrySet() {
        return getEntrySet(null);
    }

    private Map<String, Object> getNestedMap(String key, boolean create) {
        String[] split = key.split("[" + splitChar + "]");
        String c = "";
        Map<String, Object> prevMap = map;
        for (int i = 0; i < split.length - 1; i++) {
            if (!create) {
                if (prevMap.get(split[i]) == null) {
                    return null;
                } else if (prevMap.get(split[i]) instanceof Map m) {
                    prevMap = m;
                    c += split[i] + ".";
                } else {
                    throw new IllegalStateException("The element found at '" + String.join(String.valueOf(splitChar), c.substring(0, c.length() - 1)) + "' is not a Map.");
                }
            } else {
                if (prevMap.getOrDefault(split[i], new NestedLinkedHashMap()) instanceof Map m) {
                    prevMap.put(split[i], m);
                    prevMap = m;
                    c += split[i] + ".";
                } else {
                    throw new IllegalStateException("The element found at '" + String.join(String.valueOf(splitChar), c.substring(0, c.length() - 1)) + "' is not a Map.");
                }
            }

        }
        return prevMap;
    }

    private Set<Map.Entry<String, Object>> getEntrySet(String key) {
        Set<Map.Entry<String, Object>> entrySet = new HashSet<>();

        Map<String, Object> map = key == null ? this.map : (Map) this.map.get(key);
        for (String k : map.keySet()) {
            String ke = key == null ? k : key + "." + k;
            if (map.get(k) instanceof Map) {
                entrySet.addAll(getEntrySet(ke));
            } else {
                entrySet.add(new Entry(ke, map.get(k)));
            }
        }
        return entrySet;
    }

    private Set<String> getKeysInMap(String key) {
        Map<String, Object> map = key == null ? this.map : (Map<String, Object>) this.map.get(key);
        Set<String> keys = map.keySet().stream()
                .map(k -> key == null ? k : key + "." + k)
                .collect(Collectors.toSet());
        Set<String> mapKeys = new HashSet<>();
        for (String k : new HashSet<>(keys)) {
            Object o = get(k);
            if (o instanceof Map) {
                keys.addAll(getKeysInMap(key == null ? k : key + "." + k));
                mapKeys.add(k);
            }
        }
        keys.removeIf(mapKeys::contains);
        return keys;
    }

    private Collection<Object> getValues(String key) {
        Collection<Object> values = new ArrayList<>();

        Map<String, Object> map = key == null ? this.map : (Map<String, Object>) this.map.get(key);
        for (String k : map.keySet()) {
            String ke = key == null ? k : key + "." + k;
            if (map.get(k) instanceof Map) {
                values.addAll(getValues(ke));
            } else {
                values.add(map.get(k));
            }
        }
        return values;
    }

    private boolean containsValue(Map<String, Object> map, Object value) {
        if (map.containsValue(value))
            return true;
        return map.values().stream()
                .filter(v -> v instanceof Map)
                .map(o -> (Map<String, Object>) o)
                .anyMatch(m -> containsValue(m, value));
    }

    private static class Entry implements Map.Entry<String, Object> {
        private final String key;
        private Object value;

        Entry(String key, Object value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public Object setValue(Object value) {
            Object prevValue = this.value;
            this.value = value;
            return prevValue;
        }
    }
}
