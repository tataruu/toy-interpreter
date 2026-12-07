package interpreter.repository;

import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RepositoryTest {

    @TempDir
    Path dir;


    @Test
    void theRepositoryStartsWithOnlyTheMainProgram(){
        PrgState main = PrgState.of(new NopStmt());
        var repo = new Repository(main, dir.resolve("log.txt").toString());
        assertEquals(List.of(main), repo.getPrgList());
    }

    @Test
    void logWritesTheGivenProgramState() throws Exception {
        PrgState state = PrgState.of(new NopStmt());
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        repo.logPrgStateExec(state);
        assertTrue(Files.readString(dir.resolve("log.txt")).startsWith("Id: " + state.getId()));
    }
}
