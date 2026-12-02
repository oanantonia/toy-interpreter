package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WhileStmtTest {

    private PrgState runLoop(int start) throws MyException {
        IStmt prg = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(start))),
                        new WhileStmt(
                                new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStmt(
                                        new PrintStmt(new VarExp("v")),
                                        new AssignStmt("v", new ArithExp(ArithOp.SUB,
                                                new VarExp("v"), new ValueExp(new IntValue(1))))
                                )
                        )
                )
        );
        PrgState state = PrgState.of(prg);
        while (!state.getExeStack().isEmpty()) {
            state.getExeStack().pop().execute(state);
        }
        return state;
    }

    @Test
    void zeroIterations() throws MyException {
        assertEquals(List.of(), runLoop(0).getOut().toList());
    }

    @Test
    void oneIteration() throws MyException {
        assertEquals(List.of(new IntValue(1)), runLoop(1).getOut().toList());
    }

    @Test
    void severalIterations() throws MyException {
        assertEquals(List.of(new IntValue(3), new IntValue(2), new IntValue(1)),
                runLoop(3).getOut().toList());
    }

    @Test
    void nonBooleanConditionThrows() {
        var loop = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());
        assertThrows(StatementException.class, () -> loop.execute(PrgState.of(new NopStmt())));
    }
}