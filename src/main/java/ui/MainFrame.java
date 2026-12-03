package ui;

import model.GapAnalysis;
import observer.AnalysisEventPublisher;
import observer.CsvExportObserver;
import observer.ScreenDisplayObserver;
import repository.PostingRepository;
import service.CurriculumService;
import service.GapAnalysisService;
import service.RecommendationService;
import service.SkillExtractionService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

// main application window with dark navy sidebar navigation, modern dashboard content, and status bar
public class MainFrame extends JFrame {
    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_CURRICULUM = "CURRICULUM";
    public static final String CARD_EXTRACTION = "EXTRACTION";
    public static final String CARD_ANALYSIS = "ANALYSIS";

    private final CurriculumService curriculumService;
    private final SkillExtractionService extractionService;
    private final RecommendationService recommendationService;
    private final GapAnalysisService gapAnalysisService;
    private final PostingRepository postingRepository;
    private final CsvExportObserver csvObserver;

    private JPanel contentCards;
    private CardLayout cardLayout;
    private final Map<String, JButton> navButtons = new HashMap<>();
    private String currentCard = CARD_DASHBOARD;

    private DashboardPanel dashboardPanel;
    private CurriculumPanel curriculumPanel;
    private JobPostingPanel jobPostingPanel;
    private AnalysisPanel analysisPanel;

    private JLabel lblStatusText;

    public MainFrame(CurriculumService curriculumService,
                     SkillExtractionService extractionService,
                     RecommendationService recommendationService,
                     GapAnalysisService gapAnalysisService,
                     PostingRepository postingRepository,
                     CsvExportObserver csvObserver) {
        this.curriculumService = curriculumService;
        this.extractionService = extractionService;
        this.recommendationService = recommendationService;
        this.gapAnalysisService = gapAnalysisService;
        this.postingRepository = postingRepository;
        this.csvObserver = csvObserver;

        setTitle("TEVTA - Skill-to-Industry Demand Matching System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);

        initUi();
        setupObserverWiring();
        navigateTo(CARD_DASHBOARD);
    }

    private void initUi() {
        setLayout(new BorderLayout());

        // 1. Dark Navy Sidebar (Left)
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // 2. Central Content Area with CardLayout
        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setBackground(UIUtils.COLOR_BG);

        dashboardPanel = new DashboardPanel(curriculumService, postingRepository, this);
        curriculumPanel = new CurriculumPanel(curriculumService);
        jobPostingPanel = new JobPostingPanel(extractionService, postingRepository);
        analysisPanel = new AnalysisPanel(curriculumService, extractionService, recommendationService,
                gapAnalysisService, postingRepository, csvObserver);

        contentCards.add(dashboardPanel, CARD_DASHBOARD);
        contentCards.add(curriculumPanel, CARD_CURRICULUM);
        contentCards.add(jobPostingPanel, CARD_EXTRACTION);
        contentCards.add(analysisPanel, CARD_ANALYSIS);

        add(contentCards, BorderLayout.CENTER);

        // 3. Status Bar (Bottom)
        JPanel statusBar = createStatusBar();
        add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UIUtils.COLOR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(260, 0));

        // Brand / Logo Header
        JPanel brandPanel = new JPanel(new BorderLayout(5, 5));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(25, 20, 25, 20));

        JLabel lblLogo = new JLabel("TEVTA MATCH");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblTag = new JLabel("Skill-to-Demand System");
        lblTag.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTag.setForeground(new Color(148, 163, 184)); // slate-400

        brandPanel.add(lblLogo, BorderLayout.NORTH);
        brandPanel.add(lblTag, BorderLayout.CENTER);

        // Navigation Menu
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        addNavButton(menuPanel, "Dashboard", CARD_DASHBOARD, "System summary & institutional metrics");
        addNavButton(menuPanel, "1. Curriculum Mgmt", CARD_CURRICULUM, "Manage programs & curriculum skills");
        addNavButton(menuPanel, "2. Job Skill Extraction", CARD_EXTRACTION, "Industry postings & skill extraction");
        addNavButton(menuPanel, "3. Gap Analysis", CARD_ANALYSIS, "Demand comparison & recommendations");

        // Footer in Sidebar
        JPanel sidebarFooter = new JPanel(new BorderLayout(4, 4));
        sidebarFooter.setOpaque(false);
        sidebarFooter.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, new Color(51, 65, 85)),
                new EmptyBorder(15, 18, 15, 18)
        ));

        JLabel lblFooter = new JLabel("<html><b>Technical Education &<br>Vocational Training Authority</b></html>");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setForeground(new Color(148, 163, 184));
        sidebarFooter.add(lblFooter, BorderLayout.CENTER);

        sidebar.add(brandPanel, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(sidebarFooter, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addNavButton(JPanel container, String text, String cardName, String tooltip) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(new Color(226, 232, 240)); // slate-200
        btn.setBackground(UIUtils.COLOR_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 16, 12, 16));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);

        btn.addActionListener(e -> navigateTo(cardName));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!cardName.equals(currentCard)) {
                    btn.setBackground(UIUtils.COLOR_SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!cardName.equals(currentCard)) {
                    btn.setBackground(UIUtils.COLOR_SIDEBAR);
                }
            }
        });

        navButtons.put(cardName, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    public void navigateTo(String cardName) {
        this.currentCard = cardName;
        cardLayout.show(contentCards, cardName);

        // update active styles
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton b = entry.getValue();
            if (entry.getKey().equals(cardName)) {
                b.setBackground(UIUtils.COLOR_PRIMARY);
                b.setForeground(Color.WHITE);
            } else {
                b.setBackground(UIUtils.COLOR_SIDEBAR);
                b.setForeground(new Color(226, 232, 240));
            }
        }

        // refresh data when entering panels
        if (CARD_DASHBOARD.equals(cardName)) {
            dashboardPanel.refreshMetrics();
        } else if (CARD_CURRICULUM.equals(cardName)) {
            curriculumPanel.loadPrograms();
        } else if (CARD_EXTRACTION.equals(cardName)) {
            jobPostingPanel.loadSavedPostings();
        } else if (CARD_ANALYSIS.equals(cardName)) {
            analysisPanel.loadData();
        }

        lblStatusText.setText("Active View: " + cardName + "  |  Database: Connected (tevta_matching.db)");
    }

    private JPanel createStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBackground(Color.WHITE);
        status.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, UIUtils.COLOR_BORDER),
                new EmptyBorder(8, 18, 8, 18)
        ));

        lblStatusText = new JLabel("System Ready  |  Database: Connected (tevta_matching.db)");
        lblStatusText.setFont(UIUtils.FONT_REGULAR);
        lblStatusText.setForeground(UIUtils.COLOR_TEXT_MAIN);

        JLabel lblPortal = new JLabel("TEVTA Institutional Management Portal");
        lblPortal.setFont(UIUtils.FONT_BOLD);
        lblPortal.setForeground(UIUtils.COLOR_TEXT_MUTED);

        status.add(lblStatusText, BorderLayout.WEST);
        status.add(lblPortal, BorderLayout.EAST);
        return status;
    }

    // wires screen display observer to analysis panel UI callback
    private void setupObserverWiring() {
        ScreenDisplayObserver screenObserver = new ScreenDisplayObserver(analysis -> {
            analysisPanel.displayAnalysisResults(analysis);
            dashboardPanel.refreshMetrics();
        });

        AnalysisEventPublisher publisher = gapAnalysisService.getEventPublisher();
        publisher.registerObserver(screenObserver);
        publisher.registerObserver(csvObserver);
    }
}
