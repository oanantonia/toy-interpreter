package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {

    private IHeap heap;

    @BeforeEach
    void setup() {
        heap = new MyHeap();
    }

    @Test
    void allocateReturnsSequentialAddressesStartingAtOne() throws ADTException {
        int a1 = heap.allocate(new IntValue(10));
        int a2 = heap.allocate(new IntValue(20));
        int a3 = heap.allocate(new IntValue(30));

        assertEquals(1, a1);
        assertEquals(2, a2);
        assertEquals(3, a3);
        assertEquals(new IntValue(20), heap.get(2));
    }

    @Test
    void getMissingAddressThrows() {
        assertThrows(ADTException.class, () -> heap.get(1));
    }

    @Test
    void updateChangesExistingValue() throws ADTException {
        int addr = heap.allocate(new IntValue(10));
        heap.update(addr, new IntValue(99));
        assertEquals(new IntValue(99), heap.get(addr));
    }

    @Test
    void updateMissingAddressThrows() {
        assertThrows(ADTException.class, () -> heap.update(42, new IntValue(5)));
    }

    @Test
    void setContentReplacesHeapEntries() throws ADTException {
        heap.allocate(new IntValue(10));
        heap.setContent(Map.of(5, new IntValue(50)));

        assertFalse(heap.isDefined(1));
        assertTrue(heap.isDefined(5));
        assertEquals(new IntValue(50), heap.get(5));
    }
}