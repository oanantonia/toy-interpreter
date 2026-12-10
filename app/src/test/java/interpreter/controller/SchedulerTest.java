package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SchedulerTest {

    @Test
    void removeCompletedPrgKeepsOnlyRunningStates(@TempDir Path tempDir) throws Exception {
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep();
        PrgState running = PrgState.of(new NopStmt());

        var ctrl = new Controller(new Repository(running, tempDir.resolve("log.txt").toString()), false);
        List<PrgState> result = ctrl.removeCompletedPrg(List.of(completed, running));

        assertEquals(List.of(running), result);
    }

    @Test
    void ex11ProducesExpectedHeapAndOutput(@TempDir Path tempDir) throws Exception {
        IStmt ex11 = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new VarDeclStmt("a", new RefType(new IntType())),
                        new CompStmt(
                                new AssignStmt("v", new ValueExp(new IntValue(10))),
                                new CompStmt(
                                        new NewStmt("a", new ValueExp(new IntValue(22))),
                                        new CompStmt(
                                                new ForkStmt(new CompStmt(
                                                        new WriteHeapStmt("a", new ValueExp(new IntValue(30))),
                                                        new CompStmt(
                                                                new AssignStmt("v", new ValueExp(new IntValue(32))),
                                                                new CompStmt(
                                                                        new PrintStmt(new VarExp("v")),
                                                                        new PrintStmt(new ReadHeapExp(new VarExp("a")))
                                                                )
                                                        )
                                                )),
                                                new CompStmt(
                                                        new PrintStmt(new VarExp("v")),
                                                        new PrintStmt(new ReadHeapExp(new VarExp("a")))
                                                )
                                        )
                                )
                        )
                )
        );

        PrgState prg = PrgState.of(ex11);
        var repo = new Repository(prg, tempDir.resolve("ex11.txt").toString());
        var ctrl = new Controller(repo, false);
        ctrl.allStep();

        assertEquals(new IntValue(30), prg.getHeap().get(1));
        assertEquals(
                List.of(new IntValue(10), new IntValue(30), new IntValue(32), new IntValue(30)),
                prg.getOut().toList()
        );
    }

    @Test
    void gcKeepsHeapReachableOnlyFromChild(@TempDir Path tempDir) throws Exception {
        IStmt prg = new CompStmt(
                new ForkStmt(new CompStmt(
                        new VarDeclStmt("b", new RefType(new IntType())),
                        new CompStmt(
                                new NewStmt("b", new ValueExp(new IntValue(7))),
                                new PrintStmt(new ReadHeapExp(new VarExp("b")))))),
                new CompStmt(
                        new VarDeclStmt("x", new IntType()),
                        new CompStmt(
                                new AssignStmt("x", new ValueExp(new IntValue(1))),
                                new AssignStmt("x", new ValueExp(new IntValue(2))))));

        PrgState s = PrgState.of(prg);
        new Controller(new Repository(s, tempDir.resolve("gc.txt").toString()), false).allStep();

        assertEquals(List.of(new IntValue(7)), s.getOut().toList());
    }
}