

import database.DatabaseManager;
import factory.ExtractionStrategyFactory;
import factory.RecommendationStrategyFactory;
import model.GapAnalysis;
import model.Program;
import model.Recommendation;
import model.Skill;
import observer.AnalysisEvent;
import observer.AnalysisEventPublisher;
import observer.CsvExportObserver;
import repository.PostingRepository;
import repository.ProgramRepository;
import repository.SkillRepository;
import repository.sqlite.SqlitePostingRepository;
import repository.sqlite.SqliteProgramRepository;
import repository.sqlite.SqliteSkillRepository;
import service.CurriculumService;
import service.GapAnalysisService;
import service.RecommendationService;
import service.SkillExtractionService;
import strategy.AliasExtractionStrategy;
import strategy.DemandBasedRecommendation;
import strategy.KeywordExtractionStrategy;
import strategy.LifecycleAwareRecommendation;
import strategy.RecommendationStrategy;
import strategy.SkillExtractionStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

// tests complete system workflow, design patterns (Strategy, Factory, Observer, Repository), and business rules
public class SystemIntegrationTest {
    private DatabaseManager dbManager;
    private ProgramRepository programRepo;
    private SkillRepository skillRepo;
    private PostingRepository postingRepo;
    private CurriculumService curriculumService;
    private SkillExtractionService extractionService;
    private RecommendationService recommendationService;
    private AnalysisEventPublisher eventPublisher;
    private CsvExportObserver csvObserver;
    private GapAnalysisService gapAnalysisService;

    @BeforeEach
    public void setUp() {
        // use an isolated in-memory or dedicated test database
        dbManager = new DatabaseManager("jdbc:sqlite:test_tevta.db");
        programRepo = new SqliteProgramRepository(dbManager);
        skillRepo = new SqliteSkillRepository(dbManager);
        postingRepo = new SqlitePostingRepository(dbManager);

        curriculumService = new CurriculumService(programRepo, skillRepo);
        extractionService = new SkillExtractionService(new KeywordExtractionStrategy());
        recommendationService = new RecommendationService(new DemandBasedRecommendation());

        eventPublisher = new AnalysisEventPublisher();
        csvObserver = new CsvExportObserver("reports");
        eventPublisher.registerObserver(csvObserver);

        gapAnalysisService = new GapAnalysisService(curriculumService, recommendationService, eventPublisher);
    }

    @Test
    public void testModule1CurriculumManagement() {
        // verify programs seeded
        List<Program> programs = curriculumService.getAllPrograms();
        assertFalse(programs.isEmpty(), "Database should seed default programs");

        // verify DAE Electrical has its skills
        Program daeElec = programs.stream()
                .filter(p -> p.getName().equalsIgnoreCase("DAE Electrical"))
                .findFirst()
                .orElse(null);

        assertNotNull(daeElec, "DAE Electrical program must exist");
        List<Skill> skills = curriculumService.getSkillsForProgram(daeElec.getId());
        assertFalse(skills.isEmpty(), "DAE Electrical should have skills");

        // add a new custom program
        Program customProg = curriculumService.createProgram("Solar Energy Technician", "Short Technical Course", 6, "Photovoltaic systems");
        assertNotNull(customProg);
        assertTrue(customProg.getId() > 0);

        Skill customSkill = curriculumService.addSkillToProgram(customProg.getId(), "Inverter Sizing", "Core Technical", "Solar inverter");
        assertNotNull(customSkill);
        assertEquals(1, curriculumService.getSkillsForProgram(customProg.getId()).size());

        // clean up
        curriculumService.deleteProgram(customProg.getId());
    }

    @Test
    public void testModule2StrategyPatternAndExtraction() {
        String jobDescription = "We are looking for an electrical technician with experience in wiring, fault finding, and power distribution.";

        // Strategy 1: Keyword-Based Extraction (will not match aliases like 'wiring' or 'fault finding')
        SkillExtractionStrategy keywordStrategy = ExtractionStrategyFactory.createStrategy(ExtractionStrategyFactory.KEYWORD);
        assertTrue(keywordStrategy instanceof KeywordExtractionStrategy);
        List<String> keywordSkills = keywordStrategy.extract(jobDescription);

        // Strategy 2: Alias-Based Extraction (maps 'wiring' -> Electrical Wiring, 'fault finding' -> Troubleshooting, 'power distribution' -> Power Systems)
        SkillExtractionStrategy aliasStrategy = ExtractionStrategyFactory.createStrategy(ExtractionStrategyFactory.ALIAS);
        assertTrue(aliasStrategy instanceof AliasExtractionStrategy);
        List<String> aliasSkills = aliasStrategy.extract(jobDescription);

        System.out.println("Keyword Extracted: " + keywordSkills);
        System.out.println("Alias Extracted: " + aliasSkills);

        // Alias extraction should recognize more skills from colloquial terms
        assertTrue(aliasSkills.size() > keywordSkills.size(), "Alias extraction should detect synonyms and aliases that direct keyword matching misses");
        assertTrue(aliasSkills.contains("Electrical Wiring"));
        assertTrue(aliasSkills.contains("Troubleshooting"));
        assertTrue(aliasSkills.contains("Power Systems"));
    }

    @Test
    public void testModule3GapAnalysisObserverAndCsvExport() {
        Program daeElec = curriculumService.getAllPrograms().stream()
                .filter(p -> p.getName().equalsIgnoreCase("DAE Electrical"))
                .findFirst()
                .orElseThrow();

        // observer flag
        AtomicBoolean customObserverTriggered = new AtomicBoolean(false);
        eventPublisher.registerObserver(new observer.AnalysisObserver() {
            @Override
            public void onAnalysisCompleted(AnalysisEvent event) {
                customObserverTriggered.set(true);
            }

            @Override
            public String getObserverName() {
                return "TestVerificationObserver";
            }
        });

        // Demanded skills: Electrical Wiring, Circuit Design, Motor Control, Troubleshooting
        List<String> demandedSkills = List.of("Electrical Wiring", "Circuit Design", "Motor Control", "Troubleshooting");

        // DAE Electrical curriculum has: Electrical Wiring, Circuit Design, Power Systems, Electrical Safety, Motor Control
        // Matched: Electrical Wiring, Circuit Design, Motor Control
        // Missing: Troubleshooting
        GapAnalysis analysis = gapAnalysisService.analyze(daeElec, "Electrical Technician", "Sample job", demandedSkills);

        assertNotNull(analysis);
        assertEquals(3, analysis.getMatchedSkills().size(), "3 skills should match");
        assertEquals(1, analysis.getMissingSkills().size(), "1 skill (Troubleshooting) should be missing");
        assertTrue(analysis.getMissingSkills().contains("Troubleshooting"));

        // verify observer notification
        assertTrue(customObserverTriggered.get(), "Observer must be notified upon analysis completion");

        // verify CSV file generated by CsvExportObserver
        File csv = csvObserver.getLastGeneratedFile();
        assertNotNull(csv, "CSV file should be generated by CsvExportObserver");
        assertTrue(csv.exists(), "CSV report file must exist on disk");
        assertTrue(csv.length() > 0, "CSV file should contain content");
    }

    @Test
    public void testRecommendationStrategies() {
        Program diploma = new Program(1, "DAE Electrical", "3-Year Diploma (DAE)", 36, "3-year program");
        Program certificate = new Program(2, "Electrician", "Short Technical Course", 3, "Short course");

        List<String> demanded = List.of("Electrical Wiring", "PLC Programming", "Troubleshooting");
        List<String> matched = List.of("Electrical Wiring");
        List<String> missing = List.of("PLC Programming", "Troubleshooting");

        // Strategy 1: Demand-Based
        RecommendationStrategy demandStrat = RecommendationStrategyFactory.createStrategy(RecommendationStrategyFactory.DEMAND_BASED);
        Recommendation demandRec = demandStrat.recommend(diploma, demanded, matched, missing);
        assertEquals(Recommendation.Type.EXPAND_CURRICULUM, demandRec.getType());

        // Strategy 2: Lifecycle-Aware for Diploma (should advise cautious governance review due to 3-year board accreditation)
        RecommendationStrategy lifecycleStrat = RecommendationStrategyFactory.createStrategy(RecommendationStrategyFactory.LIFECYCLE_AWARE);
        Recommendation diplomaRec = lifecycleStrat.recommend(diploma, demanded, matched, missing);
        assertEquals(Recommendation.Type.CAUTIOUS_REVIEW, diplomaRec.getType());
        assertTrue(diplomaRec.getRationale().contains("multi-year diploma"));

        // Strategy 2: Lifecycle-Aware for Short Course (should advise rapid adaptation)
        Recommendation shortCourseRec = lifecycleStrat.recommend(certificate, demanded, matched, missing);
        assertEquals(Recommendation.Type.EXPAND_CURRICULUM, shortCourseRec.getType());
        assertTrue(shortCourseRec.getRationale().contains("agile short technical course"));
    }
}
