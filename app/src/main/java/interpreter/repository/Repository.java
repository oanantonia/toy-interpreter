package interpreter.repository;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;
import interpreter.model.adt.IList;
import interpreter.model.adt.MyList;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {
    private List<PrgState> states;
    private final String logFilePath;

    public Repository(PrgState initialState, String logFilePath) {
        this.states = new ArrayList<>();
        this.states.add(initialState);
        this.logFilePath = logFilePath;
    }

    @Override
    public List<PrgState> getPrgList() {
        return new ArrayList<>(states);
    }

    @Override
    public void setPrgList(List<PrgState> prgList) {
        this.states = new ArrayList<>(prgList);
    }

    @Override
    public void logPrgStateExec(PrgState state) throws MyException {
        try (var logFile = new PrintWriter(
                new BufferedWriter(new FileWriter(logFilePath, true)))) {
            logFile.println(state.toLogString());
        } catch (IOException e) {
            throw new RepositoryException("Cannot write the log file " + logFilePath
                    + ": " + e.getMessage());
        }
    }
}
