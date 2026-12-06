package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IStack;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

import java.util.Optional;

public record IfStmt(IExp cond, IStmt thenS, IStmt elseS)  implements IStmt{

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue condValue = cond.eval(state.getSymTable(), state.getHeap());
        if (condValue instanceof BoolValue boolVal) {
            IStack<IStmt> stack = state.getExeStack();
            if (boolVal.val())
                stack.push(thenS);
            else
                stack.push(elseS);

            return Optional.empty();
        }
        else
            throw new StatementException("Condition in if is not bool");



    }

    @Override
    public String toString() {
        return "(if (" + cond + ") then (" + thenS + ") else (" + elseS + "))";
    }
}
