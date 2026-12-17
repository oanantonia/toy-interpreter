package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.type.*;
import interpreter.model.value.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExpTypeCheckTest {

    private static IDictionary<String, IType> env() {
        IDictionary<String, IType> env = new MyDictionary<>();
        env.put("x", new IntType());
        env.put("b", new BoolType());
        env.put("r", new RefType(new IntType()));
        return env;
    }

    @Test
    void eachExpressionReturnsExpectedType() throws MyException {
        var env = env();
        assertEquals(new IntType(), new ValueExp(new IntValue(5)).typecheck(env));
        assertEquals(new IntType(), new VarExp("x").typecheck(env));
        assertEquals(new IntType(), new ArithExp(ArithOp.ADD, new VarExp("x"), new ValueExp(new IntValue(1))).typecheck(env));
        assertEquals(new BoolType(), new LogicExp(LogicOp.AND, new VarExp("b"), new ValueExp(new BoolValue(true))).typecheck(env));
        assertEquals(new BoolType(), new RelationalExp(RelOp.LT, new VarExp("x"), new ValueExp(new IntValue(2))).typecheck(env));
        assertEquals(new IntType(), new ReadHeapExp(new VarExp("r")).typecheck(env));
    }

    @Test
    void invalidExpressionsAreRejected() {
        var env = env();
        assertThrows(TypeCheckException.class, () -> new VarExp("missing").typecheck(env));
        assertThrows(TypeCheckException.class, () -> new ArithExp(ArithOp.ADD, new VarExp("b"), new VarExp("x")).typecheck(env));
        assertThrows(TypeCheckException.class, () -> new LogicExp(LogicOp.AND, new VarExp("x"), new VarExp("b")).typecheck(env));
        assertThrows(TypeCheckException.class, () -> new RelationalExp(RelOp.EQ, new VarExp("b"), new VarExp("x")).typecheck(env));
        assertThrows(TypeCheckException.class, () -> new ReadHeapExp(new VarExp("x")).typecheck(env));
    }
}