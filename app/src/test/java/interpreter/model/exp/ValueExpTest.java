package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ValueExpTest {
    private final IHeap heap = new MyHeap();

    @Test
    void evalReturnsTheGivenValue() throws MyException {
        ValueExp exp = new ValueExp(new IntValue(10));
        assertEquals(new IntValue(10), exp.eval(new MyDictionary<>(), heap));
    }
}
