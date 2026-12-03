package repository;

import model.Program;
import java.util.List;
import java.util.Optional;

// defines persistence operations for training programs without binding to a database engine
public interface ProgramRepository {
    List<Program> findAll();
    Optional<Program> findById(int id);
    Optional<Program> findByName(String name);
    Program save(Program program);
    boolean update(Program program);
    boolean deleteById(int id);
    int count();
}
