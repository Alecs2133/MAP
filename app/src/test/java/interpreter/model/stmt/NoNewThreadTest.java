package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

class NoNewThreadTest {
    private final PrgState state = PrgState.of(new NopStmt());

    @Test
    void theStatementsOfA2ToA4ReturnOptionalEmpty() throws MyException {
        var one = new ValueExp(new IntValue(1));
        assertTrue(new VarDeclStmt("v", new IntType()).execute(state).isEmpty());
        assertTrue(new AssignStmt("v", one).execute(state).isEmpty());
        assertTrue(new PrintStmt(new VarExp("v")).execute(state).isEmpty());
        assertTrue(new CompStmt(new NopStmt(), new NopStmt()).execute(state).isEmpty());
        assertTrue(new IfStmt(new ValueExp(new BoolValue(true)), new NopStmt(), new NopStmt()).execute(state).isEmpty());
        assertTrue(new WhileStmt(new ValueExp(new BoolValue(false)), new NopStmt()).execute(state).isEmpty());
        assertTrue(new NopStmt().execute(state).isEmpty());
        assertTrue(new VarDeclStmt("r", new RefType(new IntType())).execute(state).isEmpty());
        assertTrue(new NewStmt("r", one).execute(state).isEmpty());
        assertTrue(new WriteHeapStmt("r", one).execute(state).isEmpty());
    }
}