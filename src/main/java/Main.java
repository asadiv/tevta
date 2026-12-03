

import database.DatabaseManager;
import factory.ExtractionStrategyFactory;
import factory.RecommendationStrategyFactory;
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
import strategy.RecommendationStrategy;
import strategy.SkillExtractionStrategy;
import ui.MainFrame;
import ui.UIUtils;

import javax.swing.*;
import java.awt.*;

// application bootstrap entry point configuring database, repositories, services, design patterns, and launching the Swing GUI
public class Main {
    public static void main(String[] args) {
        // configure modern light Look and Feel with crisp font antialiasing (avoids OS dark mode white text issues)
        try {
            System.setProperty("awt.useSystemAAFontSettings", "on");
            System.setProperty("swing.aatext", "true");
            boolean lafSet = false;
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    lafSet = true;
                    break;
                }
            }
            if (!lafSet) {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            }
        } catch (Exception e) {
            System.out.println("Using default Swing LookAndFeel: " + e.getMessage());
        }

        // enforce high contrast dark text across all Swing UI controls to guarantee readability
        Color textDark = UIUtils.COLOR_TEXT_MAIN;
        Color bgWhite = Color.WHITE;
        UIManager.put("Label.foreground", textDark);
        UIManager.put("Panel.foreground", textDark);
        UIManager.put("TextField.foreground", textDark);
        UIManager.put("TextField.background", bgWhite);
        UIManager.put("TextField.caretForeground", textDark);
        UIManager.put("TextArea.foreground", textDark);
        UIManager.put("TextArea.background", bgWhite);
        UIManager.put("TextArea.caretForeground", textDark);
        UIManager.put("ComboBox.foreground", textDark);
        UIManager.put("ComboBox.background", bgWhite);
        UIManager.put("ComboBox.selectionForeground", textDark);
        UIManager.put("ComboBox.selectionBackground", new Color(219, 234, 254));
        UIManager.put("Table.foreground", textDark);
        UIManager.put("Table.background", bgWhite);
        UIManager.put("TableHeader.foreground", textDark);
        UIManager.put("TableHeader.background", new Color(241, 245, 249));
        UIManager.put("TitledBorder.titleColor", textDark);

        // initialize database and auto-seed tables with sample TEVTA programs
        DatabaseManager databaseManager = new DatabaseManager();

        // initialize repository layer using SQLite implementations (Repository Pattern)
        ProgramRepository programRepository = new SqliteProgramRepository(databaseManager);
        SkillRepository skillRepository = new SqliteSkillRepository(databaseManager);
        PostingRepository postingRepository = new SqlitePostingRepository(databaseManager);

        // initialize strategies using Factory Method Pattern
        SkillExtractionStrategy initialExtractionStrategy =
                ExtractionStrategyFactory.createStrategy(ExtractionStrategyFactory.KEYWORD);
        RecommendationStrategy initialRecommendationStrategy =
                RecommendationStrategyFactory.createStrategy(RecommendationStrategyFactory.DEMAND_BASED);

        // initialize business services injecting repository and strategy abstractions (DIP and SRP)
        CurriculumService curriculumService = new CurriculumService(programRepository, skillRepository);
        SkillExtractionService extractionService = new SkillExtractionService(initialExtractionStrategy);
        RecommendationService recommendationService = new RecommendationService(initialRecommendationStrategy);

        // initialize observer publisher and CSV export observer (Observer Pattern)
        AnalysisEventPublisher eventPublisher = new AnalysisEventPublisher();
        CsvExportObserver csvObserver = new CsvExportObserver("reports");

        // initialize gap analysis service
        GapAnalysisService gapAnalysisService =
                new GapAnalysisService(curriculumService, recommendationService, eventPublisher);

        // launch main GUI on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame(
                    curriculumService,
                    extractionService,
                    recommendationService,
                    gapAnalysisService,
                    postingRepository,
                    csvObserver
            );
            mainFrame.setVisible(true);
        });
    }
}
