package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.RelOp;
import interpreter.model.exp.RelationalExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OptionalReturnTest {
    private PrgState state;


    @BeforeEach
    void setUp(){
        state = PrgState.of(new NopStmt());
    }

    @Test
    void a2StatementsReturnEmpty() throws MyException {
        assertEquals(Optional.empty(), new VarDeclStmt("v", new IntType()).execute(state));
        assertEquals(Optional.empty(), new AssignStmt("v", new ValueExp(new IntValue(5))).execute(state));
        assertEquals(Optional.empty(), new PrintStmt(new VarExp("v")).execute(state));
        assertEquals(Optional.empty(), new CompStmt(new NopStmt(), new NopStmt()).execute(state));
        assertEquals(Optional.empty(), new IfStmt(new ValueExp(new BoolValue(true)), new NopStmt(), new NopStmt()).execute(state));
        assertEquals(Optional.empty(), new NopStmt().execute(state));
        }

    @Test
    void a4StatementsReturnEmpty() throws MyException {
        new VarDeclStmt("a", new RefType(new IntType())).execute(state);
        assertEquals(Optional.empty(), new NewStmt("a", new ValueExp(new IntValue(20))).execute(state));
        assertEquals(Optional.empty(), new WriteHeapStmt("a", new ValueExp(new IntValue(30))).execute(state));
        var loop = new WhileStmt(new RelationalExp(RelOp.LT, new ValueExp(new IntValue(1)), new ValueExp(new IntValue(0))), new NopStmt());
        assertEquals(Optional.empty(), loop.execute(state));
    }
    }


