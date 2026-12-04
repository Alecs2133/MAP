package interpreter.model;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

class PrgStateTest {
    @Test
    void everyProgramStateGetsADistinctId() {
        PrgState a = PrgState.of(new NopStmt());
        PrgState b = PrgState.of(new NopStmt());
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    void isNotCompletedWhileTheStackHasStatements() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());
        state.oneStep();
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepAppliesExactlyOneRule() throws MyException {
        PrgState state = PrgState.of(Examples.EX1);
        assertTrue(state.oneStep().isEmpty());
        assertEquals("{int v | (v = 2; print(v))}", state.getExeStack().toString());
        state.oneStep();
        assertEquals("{v -> 0}", state.getSymTable().toString());
    }

    @Test
    void oneStepOnAnEmptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();
        var ex = assertThrows(StatementException.class, state::oneStep);
        assertEquals("program state stack is empty", ex.getMessage());
    }

    @Test
    void theIdIsPrintedFirst() {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.toString().startsWith("Id: " + state.getId() + "\n"));
        assertTrue(state.toLogString().startsWith("Id: " + state.getId() + "\nExeStack:\n"));
    }
}