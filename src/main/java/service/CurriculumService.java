package service;

import model.Program;
import model.Skill;
import repository.ProgramRepository;
import repository.SkillRepository;

import java.util.List;
import java.util.Optional;

// manages curriculum programs and skills while delegating persistence to repository abstractions (DIP and SRP)
public class CurriculumService {
    private final ProgramRepository programRepository;
    private final SkillRepository skillRepository;

    // depends on repository interfaces rather than concrete database classes
    public CurriculumService(ProgramRepository programRepository, SkillRepository skillRepository) {
        this.programRepository = programRepository;
        this.skillRepository = skillRepository;
    }

    public List<Program> getAllPrograms() {
        List<Program> programs = programRepository.findAll();
        for (Program p : programs) {
            p.setSkills(skillRepository.findByProgramId(p.getId()));
        }
        return programs;
    }

    public Optional<Program> getProgramById(int id) {
        Optional<Program> opt = programRepository.findById(id);
        opt.ifPresent(p -> p.setSkills(skillRepository.findByProgramId(p.getId())));
        return opt;
    }

    public Program createProgram(String name, String type, int durationMonths, String description) {
        Program program = new Program(0, name, type, durationMonths, description);
        return programRepository.save(program);
    }

    public boolean updateProgram(Program program) {
        return programRepository.update(program);
    }

    public boolean deleteProgram(int programId) {
        return programRepository.deleteById(programId);
    }

    public Skill addSkillToProgram(int programId, String name, String category, String description) {
        Skill skill = new Skill(0, programId, name, category, description);
        return skillRepository.save(skill);
    }

    public boolean updateSkill(Skill skill) {
        return skillRepository.update(skill);
    }

    public boolean deleteSkill(int skillId) {
        return skillRepository.deleteById(skillId);
    }

    public List<Skill> getSkillsForProgram(int programId) {
        return skillRepository.findByProgramId(programId);
    }

    public int getProgramCount() {
        return programRepository.count();
    }

    public int getTotalSkillCount() {
        return skillRepository.count();
    }
}
