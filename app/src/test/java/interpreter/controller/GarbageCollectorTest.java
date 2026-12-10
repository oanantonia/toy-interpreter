package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GarbageCollectorTest {
    private final List<IValue> symTable = List.of(
            new RefValue(3, new IntType()), new RefValue(2, new RefType(new IntType())));
    private final Map<Integer, IValue> heap = Map.of(
            1, new IntValue(20), 2, new RefValue(1, new IntType()),
            3, new IntValue(30), 4, new IntValue(7));

    @Test
    void keepsTheLocationsReachableThroughTheHeap() {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(symTable);
        Map<Integer, IValue> kept = GarbageCollector.safeGarbageCollector(roots, heap);
        assertEquals(Set.of(1, 2, 3), kept.keySet());
    }

    @Test
    void gcKeepsHeapAddressReachableOnlyFromChildThread(@TempDir Path tempDir) throws Exception {
        IStmt prog = new CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("a", new ValueExp(new IntValue(10))),
                        new CompStmt(
                                new ForkStmt(new PrintStmt(new ReadHeapExp(new VarExp("a")))),
                                new NewStmt("a", new ValueExp(new IntValue(20)))
                        )
                )
        );

        PrgState prg = PrgState.of(prog);
        var repo = new Repository(prg, tempDir.resolve("gc.txt").toString());
        var ctrl = new Controller(repo, false);
        ctrl.allStep();

        assertEquals(List.of(new IntValue(10)), prg.getOut().toList());
    }
}
