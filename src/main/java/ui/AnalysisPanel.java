package ui;

import factory.ExtractionStrategyFactory;
import factory.RecommendationStrategyFactory;
import model.GapAnalysis;
import model.JobPosting;
import model.Program;
import observer.CsvExportObserver;
import repository.PostingRepository;
import service.CurriculumService;
import service.GapAnalysisService;
import service.RecommendationService;
import service.SkillExtractionService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.File;
import java.util.List;

// module 3 screen: executes skill gap analysis and displays recommendations with high-contrast UI
public class AnalysisPanel extends JPanel {
    private final CurriculumService curriculumService;
    private final SkillExtractionService extractionService;
    private final RecommendationService recommendationService;
    private final GapAnalysisService gapAnalysisService;
    private final PostingRepository postingRepository;
    private final CsvExportObserver csvObserver;

    // input controls
    private JComboBox<Program> comboProgram;
    private JComboBox<JobPosting> comboSavedPostings;
    private JTextField txtJobTitle;
    private JTextArea txtJobDesc;
    private JComboBox<String> comboExtractionStrategy;
    private JComboBox<String> comboRecommendationStrategy;

    // results components
    private JLabel lblDemandedCount;
    private JLabel lblMatchedCount;
    private JLabel lblMissingCount;
    private JLabel lblCoverage;

    private JPanel panelMatchedSkills;
    private JPanel panelMissingSkills;
    private JLabel lblMatchedBadge;
    private JLabel lblMissingBadge;

    private JLabel lblRecBadge;
    private JLabel lblRecTitle;
    private JTextArea txtRecRationale;
    private JTextArea txtRecActions;
    private JLabel lblObserverStatus;
    private JButton btnOpenCsv;

    private GapAnalysis lastAnalysis;

    public AnalysisPanel(CurriculumService curriculumService,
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

        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initComponents();
        loadData();
    }

    private void initComponents() {
        // header
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Module 3: Skill Gap Analysis & Recommendations");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.COLOR_TEXT_MAIN);

        JLabel subtitle = new JLabel("Compare industry demands against curriculum competencies and formulate actionable recommendations.");
        subtitle.setFont(UIUtils.FONT_SUBTITLE);
        subtitle.setForeground(UIUtils.COLOR_TEXT_MUTED);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        // main content split: left input panel, right results panel
        JPanel mainSplit = new JPanel(new GridLayout(1, 2, 20, 20));
        mainSplit.setOpaque(false);

        // LEFT CARD: Analysis Configuration & Inputs
        JPanel inputCard = UIUtils.createCard();
        inputCard.setLayout(new BorderLayout(10, 10));

        JPanel formBox = new JPanel();
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setOpaque(false);

        // 1. Program selector
        JPanel rowProg = new JPanel(new BorderLayout(5, 5));
        rowProg.setOpaque(false);
        JLabel lblProg = new JLabel("1. Target Training Program:");
        lblProg.setFont(UIUtils.FONT_BOLD);
        lblProg.setForeground(UIUtils.COLOR_TEXT_MAIN);

        comboProgram = new JComboBox<>();
        comboProgram.setPreferredSize(new Dimension(280, 36));
        UIUtils.styleComboBox(comboProgram);
        rowProg.add(lblProg, BorderLayout.NORTH);
        rowProg.add(comboProgram, BorderLayout.CENTER);

        // 2. Saved Job selector
        JPanel rowSaved = new JPanel(new BorderLayout(5, 5));
        rowSaved.setOpaque(false);
        rowSaved.setBorder(new EmptyBorder(8, 0, 0, 0));
        JLabel lblSaved = new JLabel("2. Industry Job Source (Saved Posting or Custom):");
        lblSaved.setFont(UIUtils.FONT_BOLD);
        lblSaved.setForeground(UIUtils.COLOR_TEXT_MAIN);

        comboSavedPostings = new JComboBox<>();
        comboSavedPostings.setPreferredSize(new Dimension(280, 36));
        UIUtils.styleComboBox(comboSavedPostings);
        comboSavedPostings.addActionListener(e -> onSavedPostingSelected());
        rowSaved.add(lblSaved, BorderLayout.NORTH);
        rowSaved.add(comboSavedPostings, BorderLayout.CENTER);

        // 3. Job Title & Description
        JPanel rowJobInfo = new JPanel(new BorderLayout(5, 5));
        rowJobInfo.setOpaque(false);
        rowJobInfo.setBorder(new EmptyBorder(8, 0, 0, 0));
        JLabel lblJobTitle = new JLabel("Job Title:");
        lblJobTitle.setFont(UIUtils.FONT_BOLD);
        lblJobTitle.setForeground(UIUtils.COLOR_TEXT_MAIN);

        txtJobTitle = new JTextField("Electrical Technician");
        UIUtils.styleInputField(txtJobTitle);
        txtJobTitle.setPreferredSize(new Dimension(200, 34));

        JLabel lblDesc = new JLabel("Job Description / Demands:");
        lblDesc.setFont(UIUtils.FONT_BOLD);
        lblDesc.setForeground(UIUtils.COLOR_TEXT_MAIN);

        txtJobDesc = new JTextArea(4, 20);
        txtJobDesc.setFont(UIUtils.FONT_REGULAR);
        txtJobDesc.setForeground(UIUtils.COLOR_TEXT_MAIN);
        txtJobDesc.setBackground(Color.WHITE);
        txtJobDesc.setCaretColor(UIUtils.COLOR_TEXT_MAIN);
        txtJobDesc.setLineWrap(true);
        txtJobDesc.setWrapStyleWord(true);
        txtJobDesc.setBorder(new EmptyBorder(6, 8, 6, 8));
        txtJobDesc.setText("We are looking for an electrical technician with experience in electrical wiring, circuit maintenance, motor control, troubleshooting and power distribution.");

        JScrollPane scrollDesc = new JScrollPane(txtJobDesc);
        scrollDesc.setBorder(new LineBorder(UIUtils.COLOR_BORDER, 1, true));

        JPanel descWrap = new JPanel(new BorderLayout(4, 4));
        descWrap.setOpaque(false);
        descWrap.add(lblDesc, BorderLayout.NORTH);
        descWrap.add(scrollDesc, BorderLayout.CENTER);

        rowJobInfo.add(lblJobTitle, BorderLayout.NORTH);
        rowJobInfo.add(txtJobTitle, BorderLayout.CENTER);
        rowJobInfo.add(descWrap, BorderLayout.SOUTH);

        // 4. Extraction Strategy selection
        JPanel rowExtractStrat = new JPanel(new BorderLayout(5, 5));
        rowExtractStrat.setOpaque(false);
        rowExtractStrat.setBorder(new EmptyBorder(8, 0, 0, 0));
        JLabel lblExtractStrat = new JLabel("Skill Extraction Strategy:");
        lblExtractStrat.setFont(UIUtils.FONT_BOLD);
        lblExtractStrat.setForeground(UIUtils.COLOR_TEXT_MAIN);

        comboExtractionStrategy = new JComboBox<>(ExtractionStrategyFactory.getAvailableStrategies().toArray(new String[0]));
        comboExtractionStrategy.setPreferredSize(new Dimension(280, 34));
        UIUtils.styleComboBox(comboExtractionStrategy);
        rowExtractStrat.add(lblExtractStrat, BorderLayout.NORTH);
        rowExtractStrat.add(comboExtractionStrategy, BorderLayout.CENTER);

        // 5. Recommendation Strategy selection
        JPanel rowRecStrat = new JPanel(new BorderLayout(5, 5));
        rowRecStrat.setOpaque(false);
        rowRecStrat.setBorder(new EmptyBorder(8, 0, 0, 0));
        JLabel lblRecStrat = new JLabel("Recommendation Strategy:");
        lblRecStrat.setFont(UIUtils.FONT_BOLD);
        lblRecStrat.setForeground(UIUtils.COLOR_TEXT_MAIN);

        comboRecommendationStrategy = new JComboBox<>(RecommendationStrategyFactory.getAvailableStrategies().toArray(new String[0]));
        comboRecommendationStrategy.setPreferredSize(new Dimension(280, 34));
        UIUtils.styleComboBox(comboRecommendationStrategy);
        rowRecStrat.add(lblRecStrat, BorderLayout.NORTH);
        rowRecStrat.add(comboRecommendationStrategy, BorderLayout.CENTER);

        formBox.add(rowProg);
        formBox.add(rowSaved);
        formBox.add(rowJobInfo);
        formBox.add(rowExtractStrat);
        formBox.add(rowRecStrat);

        // Run Analysis button
        JButton btnRunAnalysis = UIUtils.createPrimaryButton("Run Skill Gap Analysis");
        btnRunAnalysis.setPreferredSize(new Dimension(240, 42));
        btnRunAnalysis.addActionListener(e -> executeAnalysis());

        JPanel runBtnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        runBtnWrapper.setOpaque(false);
        runBtnWrapper.add(btnRunAnalysis);

        inputCard.add(formBox, BorderLayout.CENTER);
        inputCard.add(runBtnWrapper, BorderLayout.SOUTH);

        // RIGHT CARD: Results, Comparisons, Recommendations & Observer Status
        JPanel resultsCard = UIUtils.createCard();
        resultsCard.setLayout(new BorderLayout(10, 10));

        // metrics row
        JPanel metricsRow = new JPanel(new GridLayout(1, 4, 8, 8));
        metricsRow.setOpaque(false);

        JPanel m1 = UIUtils.createMetricCard("Demanded", "0", UIUtils.COLOR_PRIMARY, "Skills extracted");
        JPanel m2 = UIUtils.createMetricCard("Matched", "0", UIUtils.COLOR_SUCCESS, "Taught in curriculum");
        JPanel m3 = UIUtils.createMetricCard("Missing", "0", UIUtils.COLOR_DANGER, "Curriculum gaps");
        JPanel m4 = UIUtils.createMetricCard("Alignment", "0%", new Color(124, 58, 237), "Curriculum match");

        lblDemandedCount = (JLabel) ((BorderLayout) m1.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        lblMatchedCount = (JLabel) ((BorderLayout) m2.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        lblMissingCount = (JLabel) ((BorderLayout) m3.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        lblCoverage = (JLabel) ((BorderLayout) m4.getLayout()).getLayoutComponent(BorderLayout.CENTER);

        metricsRow.add(m1);
        metricsRow.add(m2);
        metricsRow.add(m3);
        metricsRow.add(m4);

        // middle: matched skills vs missing skills lists
        JPanel comparisonPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        comparisonPanel.setOpaque(false);
        comparisonPanel.setPreferredSize(new Dimension(0, 215));

        // matched box (green)
        JPanel matchedBox = new JPanel(new BorderLayout(6, 6));
        matchedBox.setBackground(new Color(240, 253, 244));
        matchedBox.setBorder(BorderFactory.createLineBorder(new Color(187, 247, 208), 1, true));

        JPanel matchedHeader = new JPanel(new BorderLayout(6, 0));
        matchedHeader.setOpaque(false);
        matchedHeader.setBorder(new EmptyBorder(8, 12, 6, 12));

        JLabel lblMatchHeader = new JLabel("Matched Skills (Taught in Curriculum)");
        lblMatchHeader.setFont(UIUtils.FONT_BOLD);
        lblMatchHeader.setForeground(new Color(21, 128, 61)); // dark green

        lblMatchedBadge = UIUtils.createBadge("0 skills", new Color(220, 252, 231), new Color(21, 128, 61));
        matchedHeader.add(lblMatchHeader, BorderLayout.WEST);
        matchedHeader.add(lblMatchedBadge, BorderLayout.EAST);

        panelMatchedSkills = new JPanel();
        panelMatchedSkills.setLayout(new BoxLayout(panelMatchedSkills, BoxLayout.Y_AXIS));
        panelMatchedSkills.setOpaque(false);
        panelMatchedSkills.setBorder(new EmptyBorder(4, 10, 6, 10));

        JLabel initMatched = new JLabel("Run analysis to view matching competencies.");
        initMatched.setFont(UIUtils.FONT_REGULAR);
        initMatched.setForeground(UIUtils.COLOR_TEXT_MUTED);
        initMatched.setBorder(new EmptyBorder(6, 4, 6, 4));
        panelMatchedSkills.add(initMatched);
        panelMatchedSkills.add(Box.createVerticalGlue());

        JScrollPane scrollMatched = new JScrollPane(panelMatchedSkills);
        scrollMatched.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollMatched.setOpaque(false);
        scrollMatched.getViewport().setOpaque(false);
        scrollMatched.getVerticalScrollBar().setUnitIncrement(10);

        matchedBox.add(matchedHeader, BorderLayout.NORTH);
        matchedBox.add(scrollMatched, BorderLayout.CENTER);

        // missing box (red)
        JPanel missingBox = new JPanel(new BorderLayout(6, 6));
        missingBox.setBackground(new Color(254, 242, 242));
        missingBox.setBorder(BorderFactory.createLineBorder(new Color(254, 202, 202), 1, true));

        JPanel missingHeader = new JPanel(new BorderLayout(6, 0));
        missingHeader.setOpaque(false);
        missingHeader.setBorder(new EmptyBorder(8, 12, 6, 12));

        JLabel lblMissHeader = new JLabel("Missing Skills (Skill Gap Identified)");
        lblMissHeader.setFont(UIUtils.FONT_BOLD);
        lblMissHeader.setForeground(new Color(185, 28, 28)); // dark red

        lblMissingBadge = UIUtils.createBadge("0 gaps", new Color(254, 226, 226), new Color(185, 28, 28));
        missingHeader.add(lblMissHeader, BorderLayout.WEST);
        missingHeader.add(lblMissingBadge, BorderLayout.EAST);

        panelMissingSkills = new JPanel();
        panelMissingSkills.setLayout(new BoxLayout(panelMissingSkills, BoxLayout.Y_AXIS));
        panelMissingSkills.setOpaque(false);
        panelMissingSkills.setBorder(new EmptyBorder(4, 10, 6, 10));

        JLabel initMissing = new JLabel("Run analysis to view identified skill gaps.");
        initMissing.setFont(UIUtils.FONT_REGULAR);
        initMissing.setForeground(UIUtils.COLOR_TEXT_MUTED);
        initMissing.setBorder(new EmptyBorder(6, 4, 6, 4));
        panelMissingSkills.add(initMissing);
        panelMissingSkills.add(Box.createVerticalGlue());

        JScrollPane scrollMissing = new JScrollPane(panelMissingSkills);
        scrollMissing.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollMissing.setOpaque(false);
        scrollMissing.getViewport().setOpaque(false);
        scrollMissing.getVerticalScrollBar().setUnitIncrement(10);

        missingBox.add(missingHeader, BorderLayout.NORTH);
        missingBox.add(scrollMissing, BorderLayout.CENTER);

        comparisonPanel.add(matchedBox);
        comparisonPanel.add(missingBox);

        // recommendation card
        JPanel recCard = new JPanel(new BorderLayout(6, 6));
        recCard.setBackground(Color.WHITE);
        recCard.setBorder(BorderFactory.createLineBorder(UIUtils.COLOR_BORDER, 1, true));

        JPanel recHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        recHeader.setOpaque(false);
        lblRecBadge = UIUtils.createBadge("RECOMMENDATION", new Color(219, 234, 254), UIUtils.COLOR_PRIMARY);
        lblRecTitle = new JLabel("Run analysis to view recommendation.");
        lblRecTitle.setFont(UIUtils.FONT_BOLD);
        lblRecTitle.setForeground(UIUtils.COLOR_TEXT_MAIN);
        recHeader.add(lblRecBadge);
        recHeader.add(lblRecTitle);

        txtRecRationale = new JTextArea(2, 20);
        txtRecRationale.setEditable(false);
        txtRecRationale.setFont(UIUtils.FONT_REGULAR);
        txtRecRationale.setForeground(UIUtils.COLOR_TEXT_MAIN);
        txtRecRationale.setLineWrap(true);
        txtRecRationale.setWrapStyleWord(true);
        txtRecRationale.setBackground(Color.WHITE);

        txtRecActions = new JTextArea(3, 20);
        txtRecActions.setEditable(false);
        txtRecActions.setFont(UIUtils.FONT_REGULAR);
        txtRecActions.setForeground(UIUtils.COLOR_TEXT_MAIN);
        txtRecActions.setLineWrap(true);
        txtRecActions.setWrapStyleWord(true);
        txtRecActions.setBackground(new Color(241, 245, 249));
        txtRecActions.setBorder(new CompoundBorder(
                new LineBorder(UIUtils.COLOR_BORDER, 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));

        JPanel recContent = new JPanel(new BorderLayout(4, 4));
        recContent.setOpaque(false);
        recContent.setBorder(new EmptyBorder(4, 8, 8, 8));
        recContent.add(txtRecRationale, BorderLayout.NORTH);
        recContent.add(txtRecActions, BorderLayout.CENTER);

        recCard.add(recHeader, BorderLayout.NORTH);
        recCard.add(recContent, BorderLayout.CENTER);

        // report export panel
        JPanel obsPanel = new JPanel(new BorderLayout(5, 5));
        obsPanel.setOpaque(false);
        obsPanel.setBorder(new EmptyBorder(6, 0, 0, 0));

        lblObserverStatus = new JLabel("Analysis status: Ready.");
        lblObserverStatus.setFont(UIUtils.FONT_REGULAR);
        lblObserverStatus.setForeground(UIUtils.COLOR_TEXT_MAIN);

        JPanel obsButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        obsButtons.setOpaque(false);
        btnOpenCsv = UIUtils.createSecondaryButton("Open Exported CSV");
        btnOpenCsv.setEnabled(false);
        btnOpenCsv.addActionListener(e -> openLastCsv());
        obsButtons.add(btnOpenCsv);

        obsPanel.add(lblObserverStatus, BorderLayout.WEST);
        obsPanel.add(obsButtons, BorderLayout.EAST);

        // assemble results card: metrics at top, balanced center containing comparison + recommendation, status at bottom
        resultsCard.add(metricsRow, BorderLayout.NORTH);

        JPanel centerArea = new JPanel(new BorderLayout(10, 10));
        centerArea.setOpaque(false);
        centerArea.add(comparisonPanel, BorderLayout.NORTH);
        centerArea.add(recCard, BorderLayout.CENTER);

        resultsCard.add(centerArea, BorderLayout.CENTER);
        resultsCard.add(obsPanel, BorderLayout.SOUTH);

        mainSplit.add(inputCard);
        mainSplit.add(resultsCard);

        add(headerPanel, BorderLayout.NORTH);
        add(mainSplit, BorderLayout.CENTER);
    }

    public void loadData() {
        // load programs
        comboProgram.removeAllItems();
        List<Program> progs = curriculumService.getAllPrograms();
        for (Program p : progs) {
            comboProgram.addItem(p);
        }

        // load saved job postings
        comboSavedPostings.removeAllItems();
        comboSavedPostings.addItem(null); // empty option for custom job description
        List<JobPosting> postings = postingRepository.findAll();
        for (JobPosting post : postings) {
            comboSavedPostings.addItem(post);
        }
    }

    private void onSavedPostingSelected() {
        JobPosting selected = (JobPosting) comboSavedPostings.getSelectedItem();
        if (selected != null) {
            txtJobTitle.setText(selected.getTitle());
            txtJobDesc.setText(selected.getDescription());
        }
    }

    public void executeAnalysis() {
        Program prog = (Program) comboProgram.getSelectedItem();
        if (prog == null) {
            JOptionPane.showMessageDialog(this, "Please select a training program first.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String title = txtJobTitle.getText().trim();
        String desc = txtJobDesc.getText().trim();
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a job description.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 1. Configure Extraction Strategy via Factory Method
        String extractStratType = (String) comboExtractionStrategy.getSelectedItem();
        extractionService.setStrategyByType(extractStratType);

        // 2. Extract Demanded Skills using configured strategy
        List<String> demandedSkills = extractionService.extractSkills(desc);

        // 3. Configure Recommendation Strategy via Factory Method
        String recStratType = (String) comboRecommendationStrategy.getSelectedItem();
        recommendationService.setStrategyByType(recStratType);

        // 4. Run Gap Analysis through service layer (this triggers observer notifications!)
        this.lastAnalysis = gapAnalysisService.analyze(prog, title, desc, demandedSkills);

        // 5. Update status label with generated file info
        File lastCsv = csvObserver.getLastGeneratedFile();
        if (lastCsv != null) {
            lblObserverStatus.setText("<html><b>Status:</b> Completed. Report saved to <code>" +
                    lastCsv.getName() + "</code></html>");
            btnOpenCsv.setEnabled(true);
        }
    }

    // called by ScreenDisplayObserver via callback to display analysis results
    public void displayAnalysisResults(GapAnalysis analysis) {
        if (analysis == null) return;

        this.lastAnalysis = analysis;

        // update metric cards
        lblDemandedCount.setText(String.valueOf(analysis.getDemandedSkills().size()));
        lblMatchedCount.setText(String.valueOf(analysis.getMatchedSkills().size()));
        lblMissingCount.setText(String.valueOf(analysis.getMissingSkills().size()));
        lblCoverage.setText(String.format("%.1f%%", analysis.getCoveragePercentage()));

        // update header count badges
        lblMatchedBadge.setText(analysis.getMatchedSkills().size() + " skills");
        lblMissingBadge.setText(analysis.getMissingSkills().size() + " gaps");

        // update matched skills list
        panelMatchedSkills.removeAll();
        if (analysis.getMatchedSkills().isEmpty()) {
            JLabel lblNone = new JLabel("No matched skills in curriculum.");
            lblNone.setFont(UIUtils.FONT_REGULAR);
            lblNone.setForeground(UIUtils.COLOR_TEXT_MUTED);
            lblNone.setBorder(new EmptyBorder(8, 6, 8, 6));
            panelMatchedSkills.add(lblNone);
        } else {
            for (String s : analysis.getMatchedSkills()) {
                JPanel itemCard = createSkillItemCard(s, true);
                panelMatchedSkills.add(itemCard);
                panelMatchedSkills.add(Box.createVerticalStrut(6));
            }
        }
        panelMatchedSkills.add(Box.createVerticalGlue());
        panelMatchedSkills.revalidate();
        panelMatchedSkills.repaint();

        // update missing skills list
        panelMissingSkills.removeAll();
        if (analysis.getMissingSkills().isEmpty()) {
            JLabel lblNone = new JLabel("No missing skills! Curriculum is fully aligned.");
            lblNone.setFont(UIUtils.FONT_REGULAR);
            lblNone.setForeground(new Color(21, 128, 61));
            lblNone.setBorder(new EmptyBorder(8, 6, 8, 6));
            panelMissingSkills.add(lblNone);
        } else {
            for (String s : analysis.getMissingSkills()) {
                JPanel itemCard = createSkillItemCard(s, false);
                panelMissingSkills.add(itemCard);
                panelMissingSkills.add(Box.createVerticalStrut(6));
            }
        }
        panelMissingSkills.add(Box.createVerticalGlue());
        panelMissingSkills.revalidate();
        panelMissingSkills.repaint();

        // update recommendation card
        var rec = analysis.getRecommendation();
        if (rec != null) {
            Color badgeBg;
            Color badgeFg = Color.WHITE;
            if (rec.getType() == model.Recommendation.Type.EXPAND_CURRICULUM) {
                badgeBg = UIUtils.COLOR_DANGER;
            } else if (rec.getType() == model.Recommendation.Type.CAUTIOUS_REVIEW) {
                badgeBg = new Color(79, 70, 229); // indigo
            } else {
                badgeBg = UIUtils.COLOR_SUCCESS;
            }

            lblRecBadge.setText(rec.getType().getDisplayName().toUpperCase());
            lblRecBadge.setBackground(badgeBg);
            lblRecBadge.setForeground(badgeFg);

            lblRecTitle.setText(rec.getTitle() + "  [" + rec.getStrategyUsed() + "]");
            txtRecRationale.setText("Rationale: " + rec.getRationale());
            txtRecActions.setText("Actionable Plan: " + rec.getSuggestedActions());
        }
    }

    private JPanel createSkillItemCard(String skillName, boolean matched) {
        JPanel itemCard = new JPanel(new BorderLayout(8, 0));
        itemCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        itemCard.setPreferredSize(new Dimension(100, 36));
        itemCard.setMinimumSize(new Dimension(100, 36));

        if (matched) {
            itemCard.setBackground(new Color(220, 252, 231)); // light green
            itemCard.setBorder(new CompoundBorder(
                    new LineBorder(new Color(167, 243, 208), 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));

            JLabel icon = new JLabel("✓");
            icon.setFont(UIUtils.FONT_BOLD);
            icon.setForeground(new Color(21, 128, 61));

            JLabel name = new JLabel(skillName);
            name.setFont(UIUtils.FONT_BOLD);
            name.setForeground(new Color(21, 128, 61));
            name.setToolTipText(skillName + " (Covered in Curriculum)");

            JLabel badge = new JLabel("Covered");
            badge.setFont(UIUtils.FONT_SMALL);
            badge.setForeground(new Color(22, 101, 52));

            JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            iconWrap.setOpaque(false);
            iconWrap.add(icon);
            iconWrap.setBorder(new EmptyBorder(0, 0, 0, 8));

            itemCard.add(iconWrap, BorderLayout.WEST);
            itemCard.add(name, BorderLayout.CENTER);
            itemCard.add(badge, BorderLayout.EAST);
        } else {
            itemCard.setBackground(new Color(254, 226, 226)); // light red
            itemCard.setBorder(new CompoundBorder(
                    new LineBorder(new Color(254, 202, 202), 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));

            JLabel icon = new JLabel("✗");
            icon.setFont(UIUtils.FONT_BOLD);
            icon.setForeground(new Color(185, 28, 28));

            JLabel name = new JLabel(skillName);
            name.setFont(UIUtils.FONT_BOLD);
            name.setForeground(new Color(185, 28, 28));
            name.setToolTipText(skillName + " (Skill Gap Identified)");

            JLabel badge = new JLabel("Gap");
            badge.setFont(UIUtils.FONT_SMALL);
            badge.setForeground(new Color(153, 27, 27));

            JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            iconWrap.setOpaque(false);
            iconWrap.add(icon);
            iconWrap.setBorder(new EmptyBorder(0, 0, 0, 8));

            itemCard.add(iconWrap, BorderLayout.WEST);
            itemCard.add(name, BorderLayout.CENTER);
            itemCard.add(badge, BorderLayout.EAST);
        }

        return itemCard;
    }

    private void openLastCsv() {
        File file = csvObserver.getLastGeneratedFile();
        if (file == null || !file.exists()) {
            JOptionPane.showMessageDialog(this, "No generated CSV report found yet.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            } else {
                JOptionPane.showMessageDialog(this, "Report located at: " + file.getAbsolutePath());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Report file saved at: " + file.getAbsolutePath() + "\n(" + ex.getMessage() + ")");
        }
    }
}
