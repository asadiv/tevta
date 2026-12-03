package ui;

import model.Program;
import repository.PostingRepository;
import service.CurriculumService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// displays system overview, high-level metrics, quick actions, and registered programs
public class DashboardPanel extends JPanel {
    private final CurriculumService curriculumService;
    private final PostingRepository postingRepository;
    private final MainFrame mainFrame;

    private JLabel lblProgramCount;
    private JLabel lblSkillCount;
    private JLabel lblPostingCount;
    private JLabel lblTradesCount;

    private DefaultTableModel programsTableModel;

    public DashboardPanel(CurriculumService curriculumService, PostingRepository postingRepository, MainFrame mainFrame) {
        this.curriculumService = curriculumService;
        this.postingRepository = postingRepository;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initComponents();
        refreshMetrics();
    }

    private void initComponents() {
        // header
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Administrative Dashboard");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.COLOR_TEXT_MAIN);

        JLabel subtitle = new JLabel("TEVTA Technical Institute Skill-to-Industry Demand Matching Portal");
        subtitle.setFont(UIUtils.FONT_SUBTITLE);
        subtitle.setForeground(UIUtils.COLOR_TEXT_MUTED);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        // metrics grid (4 clean metric cards)
        JPanel metricsPanel = new JPanel(new GridLayout(1, 4, 18, 18));
        metricsPanel.setOpaque(false);

        JPanel p1 = UIUtils.createMetricCard("Training Programs", "0", UIUtils.COLOR_PRIMARY, "Active TEVTA Diplomas & Courses");
        JPanel p2 = UIUtils.createMetricCard("Curriculum Skills", "0", UIUtils.COLOR_SUCCESS, "Accredited competencies taught");
        JPanel p3 = UIUtils.createMetricCard("Industry Postings", "0", UIUtils.COLOR_WARNING, "Market job descriptions recorded");
        JPanel p4 = UIUtils.createMetricCard("Trades & Sectors", "4 Sectors", new Color(124, 58, 237), "Electrical, Mechanical, HVACR, IT");

        lblProgramCount = (JLabel) ((BorderLayout) p1.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        lblSkillCount = (JLabel) ((BorderLayout) p2.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        lblPostingCount = (JLabel) ((BorderLayout) p3.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        lblTradesCount = (JLabel) ((BorderLayout) p4.getLayout()).getLayoutComponent(BorderLayout.CENTER);

        metricsPanel.add(p1);
        metricsPanel.add(p2);
        metricsPanel.add(p3);
        metricsPanel.add(p4);

        // top container holding header and metrics
        JPanel topContainer = new JPanel(new BorderLayout(15, 15));
        topContainer.setOpaque(false);
        topContainer.add(headerPanel, BorderLayout.NORTH);
        topContainer.add(metricsPanel, BorderLayout.CENTER);

        // center: quick actions card (spanning full width cleanly)
        JPanel actionsCard = UIUtils.createCard();
        actionsCard.setLayout(new BorderLayout(10, 12));

        JLabel actionsHeader = new JLabel("System Operations & Workflow");
        actionsHeader.setFont(UIUtils.FONT_HEADER);
        actionsHeader.setForeground(UIUtils.COLOR_TEXT_MAIN);

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        buttonsPanel.setOpaque(false);

        JButton btnCurriculum = UIUtils.createPrimaryButton("1. Curriculum Mgmt");
        btnCurriculum.addActionListener(e -> mainFrame.navigateTo(MainFrame.CARD_CURRICULUM));

        JButton btnExtraction = UIUtils.createPrimaryButton("2. Skill Extraction");
        btnExtraction.addActionListener(e -> mainFrame.navigateTo(MainFrame.CARD_EXTRACTION));

        JButton btnAnalysis = UIUtils.createPrimaryButton("3. Run Gap Analysis");
        btnAnalysis.addActionListener(e -> mainFrame.navigateTo(MainFrame.CARD_ANALYSIS));

        JButton btnRefresh = UIUtils.createSecondaryButton("Refresh Dashboard");
        btnRefresh.addActionListener(e -> refreshMetrics());

        buttonsPanel.add(btnCurriculum);
        buttonsPanel.add(btnExtraction);
        buttonsPanel.add(btnAnalysis);
        buttonsPanel.add(btnRefresh);

        actionsCard.add(actionsHeader, BorderLayout.NORTH);
        actionsCard.add(buttonsPanel, BorderLayout.CENTER);

        // bottom panel: programs overview table (prominently displayed)
        JPanel tableCard = UIUtils.createCard();
        tableCard.setLayout(new BorderLayout(10, 10));

        JLabel tableHeader = new JLabel("Current Registered Training Programs in SQLite Database");
        tableHeader.setFont(UIUtils.FONT_HEADER);
        tableHeader.setForeground(UIUtils.COLOR_TEXT_MAIN);

        programsTableModel = new DefaultTableModel(new String[]{"ID", "Program Name", "Type / Duration", "Skills Count", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(programsTableModel);
        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setMaxWidth(110);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        // assemble layout
        add(topContainer, BorderLayout.NORTH);
        add(actionsCard, BorderLayout.CENTER);
        add(tableCard, BorderLayout.SOUTH);
    }

    public void refreshMetrics() {
        int progCount = curriculumService.getProgramCount();
        int skillCount = curriculumService.getTotalSkillCount();
        int postCount = postingRepository.count();

        lblProgramCount.setText(String.valueOf(progCount));
        lblSkillCount.setText(String.valueOf(skillCount));
        lblPostingCount.setText(String.valueOf(postCount));
        lblTradesCount.setText("4 Sectors");

        // populate table
        programsTableModel.setRowCount(0);
        List<Program> programs = curriculumService.getAllPrograms();
        for (Program p : programs) {
            programsTableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getProgramType() + " (" + p.getDurationMonths() + "m)",
                    p.getSkills().size(),
                    p.getDescription()
            });
        }
    }
}
