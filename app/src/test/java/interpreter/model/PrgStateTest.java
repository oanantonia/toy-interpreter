package interpreter.model;

import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {
    @Test
    void idsAreDistinct() {
        PrgState p1 = PrgState.of(new NopStmt());
        PrgState p2 = PrgState.of(new NopStmt());
        assertNotEquals(p1.getId(), p2.getId());
    }

    @Test
    void isNotCompletedReflectsStackState() throws Exception {
        PrgState prg = PrgState.of(new NopStmt());
        assertTrue(prg.isNotCompleted());
        prg.oneStep();
        assertFalse(prg.isNotCompleted());
    }

    @Test
    void oneStepOnEmptyStackThrows() throws Exception {
        PrgState prg = PrgState.of(new NopStmt());
        prg.oneStep();
        assertThrows(StatementException.class, prg::oneStep);
    }
}
