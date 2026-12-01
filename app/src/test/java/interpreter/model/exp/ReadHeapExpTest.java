package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReadHeapExpTest {

    private IDictionary<String, IValue> symTable;
    private IHeap heap;

    @BeforeEach
    void setup() {
        symTable = new MyDictionary<>();
        heap = new MyHeap();
    }

    @Test
    void returnsValueStoredAtAddress() throws MyException {
        int addr = heap.allocate(new IntValue(20));
        symTable.put("v", new RefValue(addr, new IntType()));

        IValue result = new ReadHeapExp(new VarExp("v")).eval(symTable, heap);
        assertEquals(new IntValue(20), result);
    }

    @Test
    void nonReferenceExpressionThrows() {
        assertThrows(ExpressionException.class,
                () -> new ReadHeapExp(new ValueExp(new IntValue(5))).eval(symTable, heap));
    }

    @Test
    void missingAddressInHeapThrows() {
        symTable.put("v", new RefValue(0, new IntType()));
        assertThrows(ExpressionException.class,
                () -> new ReadHeapExp(new VarExp("v")).eval(symTable, heap));
    }
}