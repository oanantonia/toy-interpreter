package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

import java.util.Optional;

public record IfStmt(IExp cond, IStmt thenS, IStmt elseS) implements IStmt{
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue result = cond.eval(state.getSymTable(), state.getHeap());

        if(!(result instanceof BoolValue(boolean condition))){
            throw new StatementException("Conditional expression is not a boolean.");
        }

        if (condition) {
            state.getExeStack().push(thenS);
        } else {
            state.getExeStack().push(elseS);
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(IF(" + cond + ") THEN(" + thenS + ") ELSE(" + elseS + "))";
    }
}
