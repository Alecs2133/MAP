package interpreter.controller;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.RefValue;
import interpreter.model.stmt.NewStmt;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.adt.IHeap;
import interpreter.model.value.IValue;


import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class ControllerTest {
    @TempDir
    Path dir;

    private String logPath() {
        return dir.resolve("log.txt").toString();
    }

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        new Controller(new Repository(state, logPath()), false).allStep();
        return state;
    }

    @Test
    void example1PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX3);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example4AssigningIntToBoolThrows() {
        var ex = assertThrows(StatementException.class, () -> run(Examples.TYPE_ERROR));
        assertEquals("declared type of variable a and type of the assigned expression do not match", ex.getMessage());
    }

    @Test
    void logFileContainsTheIdAndTheFiveSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int i = log.indexOf("Id: "), a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"), c = log.indexOf("Out:"), d = log.indexOf("FileTable:"), e = log.indexOf("Heap:");
        assertTrue(0 == i && i < a && a < b && b < c && c < d && d < e);
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleWithAnEmptyFilePrintsZeroTwice() throws Exception {
        Path in = dir.resolve("empty.in");
        Files.writeString(in, "");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(0), s.getOut().get(0));
        assertEquals(new IntValue(0), s.getOut().get(1));
    }

    @Test
    void example5PrintsFive() throws Exception {
        PrgState s = run(Examples.EX5);
        assertEquals(1, s.getOut().size());
        assertEquals(new IntValue(5), s.getOut().get(0));
    }

    @Test
    void exampleEX_LABPrintsTrue() throws Exception {
        PrgState s = run(Examples.EX_LAB);
        assertEquals(new BoolValue(true), s.getOut().get(0));
    }

    @Test
    void example6PrintsTheTwoReferences() throws Exception {
        PrgState s = run(Examples.EX6);
        assertEquals("{(1, int), (2, Ref(int))}", s.getOut().toString());
        assertEquals("{1 -> 20, 2 -> (1, int)}", s.getHeap().toString());
        assertEquals(new RefValue(1, new IntType()), s.getSymTable().lookup("v"));
        assertEquals(new RefValue(2, new RefType(new IntType())), s.getSymTable().lookup("a"));
    }

    @Test
    void example7Prints20And25() throws Exception {
        PrgState s = run(Examples.EX7);
        assertEquals("{20, 25}", s.getOut().toString());
        assertEquals("{1 -> 20, 2 -> (1, int)}", s.getHeap().toString());
    }

    @Test
    void example8Prints20And35() throws Exception {
        PrgState s = run(Examples.EX8);
        assertEquals("{20, 35}", s.getOut().toString());
        assertEquals("{1 -> 30}", s.getHeap().toString());
    }

    @Test
    void example9Prints20WithTheSafeCollector() throws Exception {
        PrgState s = run(Examples.EX9);
        assertEquals("{20}", s.getOut().toString());
        assertEquals("{1 -> 20, 2 -> (1, int), 3 -> 30}", s.getHeap().toString());
    }

    @Test
    void garbageIsRemovedAfterEveryStep() throws Exception {
        IStmt prg = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(new NewStmt("v", new ValueExp(new IntValue(30))),
                                new PrintStmt(new ReadHeapExp(new VarExp("v"))))));
        PrgState s = run(prg);
        assertEquals("{30}", s.getOut().toString());
        assertEquals("{2 -> 30}", s.getHeap().toString());
    }

    @Test
    void example10CountsDownFrom4To0() throws Exception {
        PrgState s = run(Examples.EX10);
        assertEquals("{4, 3, 2, 1, 0}", s.getOut().toString());
    }

    @Test
    void exampleLabA4() {
        var ex = assertThrows(StatementException.class, () -> run(Examples.EX_LAB_A4));
        assertEquals("new: a is not a reference", ex.getMessage());
    }

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws Exception {
        PrgState running = PrgState.of(new NopStmt());
        PrgState done = PrgState.of(new NopStmt());
        done.oneStep();
        var controller = new Controller(new Repository(running, logPath()), false);
        List<PrgState> result = controller.removeCompletedPrg(List.of(running, done));
        assertEquals(List.of(running), result);
        result.add(done);
    }

    @Test
    void example11GivesTheResultOfTheLabDocument() throws Exception {
        PrgState main = PrgState.of(Examples.EX11);
        var repo = new Repository(main, logPath());
        new Controller(repo, false).allStep();

        assertEquals("{v -> 10, a -> (1, int)}", main.getSymTable().toString());
        assertEquals("{1 -> 30}", main.getHeap().toString());
        assertEquals("{10, 30, 32, 30}", main.getOut().toString());

        PrgState child = repo.getPrgList().getFirst();
        assertNotEquals(main.getId(), child.getId());
        assertEquals("{v -> 32, a -> (1, int)}", child.getSymTable().toString());
        assertSame(main.getHeap(), child.getHeap());

        String log = Files.readString(dir.resolve("log.txt"));
        assertTrue(log.contains("Id: " + main.getId() + "\n"));
        assertTrue(log.contains("Id: " + child.getId() + "\n"));
    }

    @Test
    void anErrorInAChildThreadReachesTheCaller() {
        IStmt prg = new CompStmt(new ForkStmt(new PrintStmt(new VarExp("x"))), new NopStmt());
        var ex = assertThrows(ExpressionException.class, () -> run(prg));
        assertEquals("variable x is not defined", ex.getMessage());
    }

    @Test
    void theCollectorKeepsALocationReachableOnlyFromAChild() throws Exception {
        PrgState parent = PrgState.of(new NopStmt());
        IHeap heap = parent.getHeap();
        heap.allocate(new IntValue(5));
        heap.allocate(new IntValue(7));
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();
        child.getSymTable().put("a", new RefValue(1, new IntType()));

        var controller = new Controller(new Repository(parent, logPath()), false);
        controller.collectGarbage(new ArrayList<>(List.of(parent, child)));
        assertEquals(Map.<Integer, IValue>of(1, new IntValue(5)), heap.getContent());
    }

    @Test
    void Ex_Lab_A5_Test() throws Exception {
        PrgState s = run(Examples.Ex_Lab_A5);
        assertEquals("{1, 2}", s.getOut().toString());
    }
}