package interpreter.repository;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class RepositoryTest {
    @TempDir
    Path dir;

    @Test
    void theRepositoryStartsWithTheMainProgramOnly() {
        PrgState main = PrgState.of(new NopStmt());
        var repo = new Repository(main, dir.resolve("log.txt").toString());
        assertEquals(List.of(main), repo.getPrgList());
    }

    @Test
    void getAndSetWorkWithCopiesOfTheList() {
        PrgState main = PrgState.of(new NopStmt());
        PrgState other = PrgState.of(new NopStmt());
        var repo = new Repository(main, dir.resolve("log.txt").toString());

        List<PrgState> list = repo.getPrgList();
        list.add(other);
        assertEquals(1, repo.getPrgList().size());

        repo.setPrgList(list);
        list.clear();
        assertEquals(List.of(main, other), repo.getPrgList());
    }

    @Test
    void logPrgStateExecWritesTheGivenState() throws Exception {
        PrgState main = PrgState.of(new NopStmt());
        PrgState other = PrgState.of(new NopStmt());
        Path log = dir.resolve("log.txt");
        var repo = new Repository(main, log.toString());
        repo.logPrgStateExec(other);
        assertTrue(Files.readString(log).startsWith("Id: " + other.getId() + "\n"));
    }
}