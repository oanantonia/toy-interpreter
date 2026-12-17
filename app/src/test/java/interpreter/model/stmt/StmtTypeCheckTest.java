package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StmtTypeCheckTest {

    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    @Test
    void declarationsAddVariableAndRejectDuplicate() throws MyException {
        var env = new VarDeclStmt("v", new IntType()).typecheck(emptyEnv());
        assertEquals(new IntType(), env.lookup("v"));

        IStmt duplicate = new CompStmt(new VarDeclStmt("v", new IntType()), new VarDeclStmt("v", new BoolType()));
        assertThrows(TypeCheckException.class, () -> duplicate.typecheck(emptyEnv()));
    }

    @Test
    void whileAndForkScopeAndNonBoolWhile() {
        IStmt inWhile = new CompStmt(
                new WhileStmt(new ValueExp(new BoolValue(false)), new VarDeclStmt("x", new IntType())),
                new PrintStmt(new VarExp("x"))
        );

        IStmt inFork = new CompStmt(
                new ForkStmt(new VarDeclStmt("w", new IntType())),
                new PrintStmt(new VarExp("w"))
        );

        IStmt nonBoolWhile = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new WhileStmt(new VarExp("v"), new PrintStmt(new VarExp("v")))
        );

        assertThrows(TypeCheckException.class, () -> inWhile.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> inFork.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> nonBoolWhile.typecheck(emptyEnv()));
    }

    @Test
    void heapAndFileErrors() {
        IStmt badNew = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())), new NewStmt("a", new ValueExp(new BoolValue(true))));
        IStmt badWrite = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())), new WriteHeapStmt("a", new ValueExp(new BoolValue(true))));
        IStmt badOpen = new OpenRFileStmt(new ValueExp(new IntValue(10)));
        IStmt badRead = new CompStmt(new VarDeclStmt("b", new BoolType()), new ReadFileStmt(new ValueExp(new StringValue("test.in")), "b"));

        assertThrows(TypeCheckException.class, () -> badNew.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badWrite.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badOpen.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badRead.typecheck(emptyEnv()));
    }
}