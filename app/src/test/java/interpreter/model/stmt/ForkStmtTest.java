package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

class ForkStmtTest {
    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        var body = new AssignStmt("v", new ValueExp(new IntValue(32)));

        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertNotSame(parent.getExeStack(), child.getExeStack());
        assertEquals(parent.getSymTable().toMap(), child.getSymTable().toMap());

        child.oneStep();
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }

    @Test
    void theChildStartsWithOnlyTheForkedStatement() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        var body = new PrintStmt(new ValueExp(new IntValue(1)));
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();
        assertEquals("{print(1)}", child.getExeStack().toString());
        assertEquals("{nop}", parent.getExeStack().toString());
    }

    @Test
    void aPrintInTheChildIsSeenInTheParentsOut() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        PrgState child = new ForkStmt(new PrintStmt(new ValueExp(new IntValue(7)))).execute(parent).orElseThrow();
        child.oneStep();
        assertEquals("{7}", parent.getOut().toString());
    }

    @Test
    void forkIsPrintedLikeInTheLanguage() {
        assertEquals("fork(print(1))", new ForkStmt(new PrintStmt(new ValueExp(new IntValue(1)))).toString());
    }
}