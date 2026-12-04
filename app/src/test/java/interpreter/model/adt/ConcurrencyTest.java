package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

class ConcurrencyTest {
    private static final int N = 10_000;

    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        IHeap heap = new MyHeap();
        Set<Integer> addresses = ConcurrentHashMap.newKeySet();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, N).forEach(i -> executor.submit(() -> addresses.add(heap.allocate(new IntValue(i)))));
        }
        assertEquals(N, heap.getContent().size());
        assertEquals(N, addresses.size());
    }

    @Test
    void concurrentPrintsLoseNoValue() {
        IList<IValue> out = new MyList<>();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, N).forEach(i -> executor.submit(() -> out.add(new IntValue(i))));
        }
        assertEquals(N, out.size());
        assertEquals(N, new HashSet<>(out.toList()).size());
    }

    @Test
    void concurrentPutsInADictionaryLoseNoKey() {
        IDictionary<Integer, Integer> dict = new MyDictionary<>();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, N).forEach(i -> executor.submit(() -> dict.put(i, i)));
        }
        assertEquals(N, dict.toMap().size());
    }
}