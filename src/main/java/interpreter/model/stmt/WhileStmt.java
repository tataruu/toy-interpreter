package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;

import java.util.Optional;

public record WhileStmt(IExp cond, IStmt body) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        var heap = state.getHeap();

        if(!((cond.eval(symTable,heap)) instanceof BoolValue(boolean val)))
            throw new StatementException("Cond is not a boolean");
        if(val){
            state.getExeStack().push(this);
            state.getExeStack().push(body);

        }
        return  Optional.empty();


    }
    @Override
    public String toString() { return "(while (" + cond + ") " + body + ")"; }
}
