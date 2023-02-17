package dev.gyongyosi.dbm.api.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

public class NestedLinkedHashMapTest {

    @Test
    public void testAddAndGet() {
        Map<String, Object> map = new NestedLinkedHashMap();
        Assertions.assertNull(map.put("hello", "world"));
        Assertions.assertEquals("world", map.get("hello"));
        Assertions.assertEquals(1, map.size());
        Assertions.assertNull(map.put("long.path1", "test1"));
        Assertions.assertNull(map.put("long.path2", "test2"));
        Assertions.assertEquals("test1", map.get("long.path1"));
        Assertions.assertEquals("test2", map.get("long.path2"));
        Object o = map.get("long");
        Assertions.assertNotNull(o);
        Assertions.assertTrue(o instanceof Map);
        Map<String, Object> m = (Map<String, Object>) o;
        Assertions.assertEquals(2, m.size());
        Assertions.assertNotNull(m.get("path1"));
        Assertions.assertNotNull(m.get("path2"));
        Assertions.assertEquals(3, map.size());
        Assertions.assertEquals("test1", map.put("long.path1", "test3"));
        Assertions.assertEquals("test3", map.put("long.path1", "test1"));
        Assertions.assertThrows(IllegalStateException.class, () -> map.put("long.path1.asd", "asd"));

        Assertions.assertNull(map.put("long.path3.path1", "test3.1"));
        Assertions.assertNull(map.put("long.path3.path2.path1", "test3.2.1"));
        o = map.get("long.path3");
        Assertions.assertNotNull(o);
        Assertions.assertTrue(o instanceof Map);
        m = (Map<String, Object>) o;
        Assertions.assertEquals(2, m.size());
    }


    @Test
    public void testRemove() {
        Map<String, Object> map = new NestedLinkedHashMap();
        Assertions.assertNull(map.put("hello", "world"));
        Assertions.assertEquals(1, map.size());
        Assertions.assertEquals("world", map.remove("hello"));
        Assertions.assertEquals(0, map.size());
        Assertions.assertNull(map.get("hello"));
        Assertions.assertNull(map.put("long.path1", "test1"));
        Assertions.assertNull(map.put("long.path2", "test2"));
        Assertions.assertNull(map.put("hello", "world"));
        Assertions.assertEquals(3, map.size());
        Assertions.assertEquals("test1", map.remove("long.path1"));
        Assertions.assertEquals(2, map.size());
        Assertions.assertEquals("test2", map.remove("long.path2"));
        Assertions.assertEquals(1, map.size());
        Assertions.assertNull(map.get("long"));
        Assertions.assertEquals(1, map.size());
    }

    @Test
    public void testPutAll() {
        Map<String, Object> map = new NestedLinkedHashMap();
        Map<String, Object> testMap = Map.of("hello", "world", "long.path1", "test1", "long.path2", "test2");
        map.putAll(testMap);

        Assertions.assertEquals(3, map.size());

        Object o = map.get("long");
        Assertions.assertNotNull(o);
        Assertions.assertTrue(o instanceof Map);
        Map<String, Object> m = (Map<String, Object>) o;
        Assertions.assertEquals(2, m.size());
        Assertions.assertNotNull(m.get("path1"));
        Assertions.assertNotNull(m.get("path2"));
    }

    @Test
    public void testClear() {
        Map<String, Object> map = new NestedLinkedHashMap();
        Map<String, Object> testMap = Map.of("hello", "world", "long.path1", "test1", "long.path2", "test2");
        map.putAll(testMap);

        Assertions.assertEquals(3, map.size());

        map.clear();

        Assertions.assertEquals(0, map.size());
        Assertions.assertNull(map.get("hello"));
        Assertions.assertNull(map.put("long.path1", "test1"));
        Assertions.assertNull(map.put("long.path2", "test2"));
    }

    @Test
    public void testKeySet() {
        Map<String, Object> map = new NestedLinkedHashMap();
        Map<String, Object> testMap = Map.of("hello", "world", "long.path1", "test1", "long.path2", "test2");
        map.putAll(testMap);

        Set<String> set = map.keySet();
        Assertions.assertEquals(3, set.size());
        Assertions.assertTrue(set.contains("hello"));
        Assertions.assertTrue(set.contains("long.path1"));
        Assertions.assertTrue(set.contains("long.path2"));
        Assertions.assertFalse(set.contains("long"));
    }

    @Test
    public void testEntrySet() {
        Map<String, Object> map = new NestedLinkedHashMap();
        Map<String, Object> testMap = Map.of("hello", "world", "long.path1", "test1", "long.path2", "test2");
        map.putAll(testMap);

        var set = map.entrySet();
        Assertions.assertFalse(set.stream().anyMatch(e -> e.getValue() instanceof Map));
        Assertions.assertEquals(3, set.size());
        Assertions.assertTrue(set.stream().anyMatch(e -> e.getKey().equals("hello") && e.getValue().equals("world")));
        Assertions.assertTrue(set.stream().anyMatch(e -> e.getKey().equals("long.path1") && e.getValue().equals("test1")));
        Assertions.assertTrue(set.stream().anyMatch(e -> e.getKey().equals("long.path2") && e.getValue().equals("test2")));
    }

    @Test
    public void testValues() {
        Map<String, Object> map = new NestedLinkedHashMap();
        Map<String, Object> testMap = Map.of("hello", "world", "long.path1", "test1", "long.path2", "test2");
        map.putAll(testMap);

        var values = map.values();
        Assertions.assertFalse(values.stream().anyMatch(v -> v instanceof Map));
        Assertions.assertEquals(3, values.size());
        Assertions.assertTrue(values.stream().anyMatch(v -> v.equals("world")));
        Assertions.assertTrue(values.stream().anyMatch(v -> v.equals("test1")));
        Assertions.assertTrue(values.stream().anyMatch(v -> v.equals("test2")));
    }

    @Test
    public void testContainsKey() {
        Map<String, Object> map = new NestedLinkedHashMap();
        Map<String, Object> testMap = Map.of("hello", "world", "long.path1", "test1", "long.path2", "test2");
        map.putAll(testMap);

        Assertions.assertTrue(map.containsKey("hello"));
        Assertions.assertTrue(map.containsKey("long"));
        Assertions.assertTrue(map.containsKey("long.path1"));
        Assertions.assertTrue(map.containsKey("long.path2"));
    }

    @Test
    public void testContainsValue() {
        Map<String, Object> map = new NestedLinkedHashMap();
        Map<String, Object> testMap = Map.of("hello", "world", "long.path1", "test1", "long.path2", "test2");
        map.putAll(testMap);

        Assertions.assertTrue(map.containsValue("world"));
        Assertions.assertTrue(map.containsValue("test1"));
        Assertions.assertTrue(map.containsValue("test2"));
        Map<String, Object> map1 = (Map<String, Object>) map.get("long");
        Assertions.assertTrue(map.containsValue(map1));
    }

    @Test
    public void testAddAndGetNested() {
        Map<String, Object> map = new NestedLinkedHashMap();
        Map<String, Object> testMap = Map.of(
                "hello", "world",
                "long.path1", "test1",
                "long.path2", "test2",
                "long.path3.path1", "test3.1",
                "long.path3.path2.path1", "test3.2.1",
                "long.path3.path2.path2", "test3.2.2",
                "long.path3.path2.path3.path1", "test3.2.3.1"
        );
        map.putAll(testMap);

        Assertions.assertEquals(7, map.size());

        Map<String, Object> m = (Map<String, Object>) map.get("long.path3");
        Assertions.assertEquals(2, m.size());
        Assertions.assertEquals("test3.2.2", m.get("path2.path2"));
        Assertions.assertNotNull(m.get("path2.path3"));
    }
}
