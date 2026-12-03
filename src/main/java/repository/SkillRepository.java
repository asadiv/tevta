package repository;

import model.Skill;
import java.util.List;
import java.util.Optional;

// defines persistence operations for curriculum skills independent of storage implementation
public interface SkillRepository {
    List<Skill> findByProgramId(int programId);
    Optional<Skill> findById(int id);
    Skill save(Skill skill);
    boolean update(Skill skill);
    boolean deleteById(int id);
    int count();
}
