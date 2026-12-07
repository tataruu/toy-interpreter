package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.plaf.nimbus.State;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {

    @TempDir
    Path dir;



    private  PrgState run(IStmt program) throws Exception{
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;

    }

    @Test
    void idsAreDistinct(){
        PrgState a = PrgState.of(new NopStmt());
        PrgState b = PrgState.of(new NopStmt());

        assertNotEquals(a.getId(),b.getId());

    }

    @Test
    void isNotCompletedUntillStackEmpty() throws Exception{
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());
        state.oneStep();
        assertFalse(state.isNotCompleted());


    }

    @Test
    void oneStepOnEmptyStackThrows() throws Exception{
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();
        assertThrows(StatementException.class,state::oneStep);
    }

    @Test
    void oneStepRunsTheTopStatement() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertEquals(Optional.empty(), state.oneStep());    // nop creates no thread
        assertTrue(state.getExeStack().isEmpty());
    }


    @Test
    void example2PrintsEighteen() throws Exception{
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }



    @Test
    void fileExampleReadsBothNumbersAndClosesFile() throws Exception{
        Path in = dir.resolve("test.in");
        Files.writeString(in,"15\n16\n");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(16), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleEmptyFilePrintsZeroTwice() throws Exception{
        Path in = dir.resolve("empty.in");
        Files.writeString(in,"");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(0), s.getOut().get(0));
        assertEquals(new IntValue(0), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());

    }

    @Test
    void example5PrintsFive() throws Exception{
        PrgState state = run(Examples.EX5);
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(5), state.getOut().get(0));

    }


    @Test
    void example6PrintsTheTwoReferences() throws Exception {
        PrgState s = run(Examples.EX6);
        assertEquals(List.of(new RefValue(1, new IntType()), new RefValue(2, new RefType(new IntType()))),
                s.getOut().toList());
        assertEquals(Map.of(1, new IntValue(20), 2, new RefValue(1, new IntType())), s.getHeap().getContent());
    }

    @Test
    void example7Prints20And25() throws Exception {
        assertEquals(List.of(new IntValue(20), new IntValue(25)), run(Examples.EX7).getOut().toList());
    }

    @Test
    void example8Prints20And35() throws Exception {
        PrgState s = run(Examples.EX8);
        assertEquals(List.of(new IntValue(20), new IntValue(35)), s.getOut().toList());
        assertEquals(Map.of(1, new IntValue(30)), s.getHeap().getContent());
    }

    @Test
    void example9Prints20WithTheSafeCollector() throws Exception {
        assertEquals(List.of(new IntValue(20)), run(Examples.EX9).getOut().toList());
    }

    @Test
    void example10CountsDownFrom4() throws Exception {
        List<IValue> expected = List.of(new IntValue(4), new IntValue(3), new IntValue(2),
                new IntValue(1), new IntValue(0));
        assertEquals(expected, run(Examples.EX10).getOut().toList());
    }
    // --- A5: the scheduler
    @Test
    void removeCompletedPrgOnlyKeepsTheRunningOnes() throws Exception{
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep();
        var ctrl = new Controller(new Repository(running, dir.resolve("log.txt").toString()), false);
        assertEquals(List.of(running) , ctrl.removeCompletedPrg(List.of(running,completed)));

    }

    @Test

    void example11GivesTheResultOfSection14() throws Exception {
        PrgState main = run(Examples.EX11);
        // two threads print in parallel: the order of Out may change, so compare sorted
        List<Integer> out = main.getOut().toList().stream()
                .map(v -> ((IntValue) v).val()).sorted().toList();
        assertEquals(List.of(10, 30, 30, 32), out);
        assertEquals(Map.of(1, new IntValue(30)), main.getHeap().getContent());
        assertEquals(new IntValue(10), main.getSymTable().lookup("v"));    // the child's v = 32 is not seen
        assertEquals(new RefValue(1, new IntType()), main.getSymTable().lookup("a"));
    }


    @Test
    void garbageCollectorKeepsALocationReachableOnlyFromAChildThread() throws Exception {
        PrgState parent = PrgState.of(new NopStmt());

        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();
        new VarDeclStmt("c", new RefType(new IntType())).execute(child);   // only in the child
        new NewStmt("c", new ValueExp(new IntValue(5))).execute(child);     // heap: 1 -> 5
        var ctrl = new Controller(new Repository(parent, dir.resolve("log.txt").toString()), false);

        ctrl.collectGarbage(new ArrayList<>(List.of(parent, child)));
        assertEquals(Map.of(1, new IntValue(5)), parent.getHeap().getContent());   // kept

        ctrl.collectGarbage(new ArrayList<>(List.of(parent)));              // without the child
        assertTrue(parent.getHeap().getContent().isEmpty());                // now garbage
    }



}
