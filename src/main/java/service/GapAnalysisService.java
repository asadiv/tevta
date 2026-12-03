package service;

import model.GapAnalysis;
import model.Program;
import model.Recommendation;
import model.Skill;
import observer.AnalysisEvent;
import observer.AnalysisEventPublisher;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// orchestrates comparison between curriculum skills and industry demanded skills, publishing completion events
public class GapAnalysisService {
    private final CurriculumService curriculumService;
    private final RecommendationService recommendationService;
    private final AnalysisEventPublisher eventPublisher;

    public GapAnalysisService(CurriculumService curriculumService,
                              RecommendationService recommendationService,
                              AnalysisEventPublisher eventPublisher) {
        this.curriculumService = curriculumService;
        this.recommendationService = recommendationService;
        this.eventPublisher = eventPublisher;
    }

    // performs gap analysis and notifies observers without coupling to their specific implementations
    public GapAnalysis analyze(Program program, String jobTitle, String jobDescription, List<String> demandedSkills) {
        // retrieve curriculum skills for program
        List<Skill> curriculumSkills = curriculumService.getSkillsForProgram(program.getId());
        program.setSkills(curriculumSkills);

        Set<String> curriculumSkillNames = new HashSet<>();
        for (Skill s : curriculumSkills) {
            curriculumSkillNames.add(s.getName().toLowerCase().trim());
        }

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String demanded : demandedSkills) {
            String norm = demanded.toLowerCase().trim();
            if (curriculumSkillNames.contains(norm)) {
                matched.add(demanded);
            } else {
                missing.add(demanded);
            }
        }

        // generate recommendation using currently configured recommendation strategy
        Recommendation recommendation = recommendationService.generateRecommendation(
                program, demandedSkills, matched, missing
        );

        GapAnalysis result = new GapAnalysis(
                program, jobTitle, jobDescription, demandedSkills, matched, missing, recommendation
        );

        // publish event to all registered observers (Screen display, CSV export, etc.)
        if (eventPublisher != null) {
            eventPublisher.publishAnalysisCompleted(new AnalysisEvent(result));
        }

        return result;
    }

    public AnalysisEventPublisher getEventPublisher() {
        return eventPublisher;
    }
}
