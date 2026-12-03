package ui;

import factory.ExtractionStrategyFactory;
import model.JobPosting;
import repository.PostingRepository;
import service.SkillExtractionService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// module 2 screen: provides job description input, strategy selection, skill extraction, and job posting persistence
public class JobPostingPanel extends JPanel {
    private final SkillExtractionService extractionService;
    private final PostingRepository postingRepository;

    private JComboBox<String> comboPresets;
    private JTextField txtTitle;
    private JTextArea txtDescription;
    private JComboBox<String> comboStrategy;
    private JLabel lblStrategyDescription;

    private JPanel panelExtractedChips;
    private JLabel lblSkillCount;
    private List<String> currentExtractedSkills = new ArrayList<>();

    private DefaultTableModel postingsTableModel;
    private JTable postingsTable;

    public JobPostingPanel(SkillExtractionService extractionService, PostingRepository postingRepository) {
        this.extractionService = extractionService;
        this.postingRepository = postingRepository;

        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initComponents();
        loadSavedPostings();
    }

    private void initComponents() {
        // header
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Module 2: Job Posting & Skill Extraction");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.COLOR_TEXT_MAIN);

        JLabel subtitle = new JLabel("Enter industry requirements and extract competencies using keyword or synonym-aware strategies.");
        subtitle.setFont(UIUtils.FONT_SUBTITLE);
        subtitle.setForeground(UIUtils.COLOR_TEXT_MUTED);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        // main 2-column layout: left is extraction form, right is saved postings table
        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        splitPanel.setOpaque(false);

        // left card: Input & Extraction
        JPanel leftCard = UIUtils.createCard();
        leftCard.setLayout(new BorderLayout(12, 12));

        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setOpaque(false);

        // sample presets selector
        JPanel presetRow = new JPanel(new BorderLayout(8, 5));
        presetRow.setOpaque(false);
        JLabel lblPreset = new JLabel("Load Sample Demonstration Job:");
        lblPreset.setFont(UIUtils.FONT_BOLD);
        lblPreset.setForeground(UIUtils.COLOR_TEXT_MAIN);

        comboPresets = new JComboBox<>(new String[]{
                "-- Select a Sample Job Posting --",
                "Electrical Technician (Standard Industry Demand)",
                "Electrical Technician with Aliases (Wiring, Fault Finding, Power Distribution)",
                "HVAC Maintenance Specialist (Refrigeration & Cooling)",
                "Mechanical Maintenance Assembler (Welding, Machining, CAD)"
        });
        UIUtils.styleComboBox(comboPresets);
        comboPresets.addActionListener(e -> onPresetSelected());
        presetRow.add(lblPreset, BorderLayout.NORTH);
        presetRow.add(comboPresets, BorderLayout.CENTER);

        // job title field
        JPanel titleRow = new JPanel(new BorderLayout(8, 5));
        titleRow.setOpaque(false);
        titleRow.setBorder(new EmptyBorder(8, 0, 0, 0));
        JLabel lblJobTitle = new JLabel("Job Title:");
        lblJobTitle.setFont(UIUtils.FONT_BOLD);
        lblJobTitle.setForeground(UIUtils.COLOR_TEXT_MAIN);

        txtTitle = new JTextField();
        UIUtils.styleInputField(txtTitle);
        txtTitle.setPreferredSize(new Dimension(200, 36));
        titleRow.add(lblJobTitle, BorderLayout.NORTH);
        titleRow.add(txtTitle, BorderLayout.CENTER);

        // job description area
        JPanel descRow = new JPanel(new BorderLayout(8, 5));
        descRow.setOpaque(false);
        descRow.setBorder(new EmptyBorder(8, 0, 0, 0));
        JLabel lblDesc = new JLabel("Job Description / Requirements:");
        lblDesc.setFont(UIUtils.FONT_BOLD);
        lblDesc.setForeground(UIUtils.COLOR_TEXT_MAIN);

        txtDescription = new JTextArea(6, 20);
        txtDescription.setFont(UIUtils.FONT_REGULAR);
        txtDescription.setForeground(UIUtils.COLOR_TEXT_MAIN);
        txtDescription.setBackground(Color.WHITE);
        txtDescription.setCaretColor(UIUtils.COLOR_TEXT_MAIN);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane scrollDesc = new JScrollPane(txtDescription);
        scrollDesc.setBorder(new LineBorder(UIUtils.COLOR_BORDER, 1, true));
        descRow.add(lblDesc, BorderLayout.NORTH);
        descRow.add(scrollDesc, BorderLayout.CENTER);

        // strategy selection row
        JPanel stratRow = new JPanel(new BorderLayout(8, 5));
        stratRow.setOpaque(false);
        stratRow.setBorder(new EmptyBorder(10, 0, 0, 0));
        JLabel lblStrat = new JLabel("Skill Extraction Strategy:");
        lblStrat.setFont(UIUtils.FONT_BOLD);
        lblStrat.setForeground(UIUtils.COLOR_TEXT_MAIN);

        comboStrategy = new JComboBox<>(ExtractionStrategyFactory.getAvailableStrategies().toArray(new String[0]));
        UIUtils.styleComboBox(comboStrategy);
        comboStrategy.setPreferredSize(new Dimension(250, 34));
        comboStrategy.addActionListener(e -> onStrategyChanged());

        lblStrategyDescription = new JLabel("Strategy note...");
        lblStrategyDescription.setFont(UIUtils.FONT_REGULAR);
        lblStrategyDescription.setForeground(UIUtils.COLOR_TEXT_MUTED);

        stratRow.add(lblStrat, BorderLayout.NORTH);
        stratRow.add(comboStrategy, BorderLayout.CENTER);
        stratRow.add(lblStrategyDescription, BorderLayout.SOUTH);

        formContainer.add(presetRow);
        formContainer.add(titleRow);
        formContainer.add(descRow);
        formContainer.add(stratRow);

        // action buttons
        JPanel actionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionsRow.setOpaque(false);

        JButton btnExtract = UIUtils.createPrimaryButton("Extract Demanded Skills");
        btnExtract.addActionListener(e -> executeExtraction());

        JButton btnSavePosting = UIUtils.createSuccessButton("Save Job Posting");
        btnSavePosting.addActionListener(e -> saveCurrentPosting());

        actionsRow.add(btnExtract);
        actionsRow.add(btnSavePosting);

        // extracted skills section
        JPanel extractedSection = new JPanel(new BorderLayout(6, 6));
        extractedSection.setOpaque(false);
        extractedSection.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel extractedHeader = new JPanel(new BorderLayout());
        extractedHeader.setOpaque(false);
        JLabel lblExtractedTitle = new JLabel("Extracted Demanded Skills");
        lblExtractedTitle.setFont(UIUtils.FONT_HEADER);
        lblExtractedTitle.setForeground(UIUtils.COLOR_TEXT_MAIN);

        lblSkillCount = UIUtils.createBadge("0 skills", new Color(226, 232, 240), UIUtils.COLOR_TEXT_MAIN);
        extractedHeader.add(lblExtractedTitle, BorderLayout.WEST);
        extractedHeader.add(lblSkillCount, BorderLayout.EAST);

        panelExtractedChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        panelExtractedChips.setBackground(new Color(248, 250, 252));
        panelExtractedChips.setBorder(BorderFactory.createLineBorder(UIUtils.COLOR_BORDER, 1, true));
        panelExtractedChips.setPreferredSize(new Dimension(300, 95));

        JScrollPane scrollChips = new JScrollPane(panelExtractedChips);
        scrollChips.setPreferredSize(new Dimension(300, 95));

        extractedSection.add(extractedHeader, BorderLayout.NORTH);
        extractedSection.add(scrollChips, BorderLayout.CENTER);

        leftCard.add(formContainer, BorderLayout.NORTH);
        leftCard.add(actionsRow, BorderLayout.CENTER);
        leftCard.add(extractedSection, BorderLayout.SOUTH);

        // right card: Saved Job Postings table
        JPanel rightCard = UIUtils.createCard();
        rightCard.setLayout(new BorderLayout(12, 12));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel lblTable = new JLabel("Saved Industry Job Postings in SQLite");
        lblTable.setFont(UIUtils.FONT_HEADER);
        lblTable.setForeground(UIUtils.COLOR_TEXT_MAIN);

        JPanel tableButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        tableButtons.setOpaque(false);
        JButton btnLoad = UIUtils.createSecondaryButton("Load Selected");
        btnLoad.addActionListener(e -> loadSelectedPostingIntoForm());

        JButton btnDelete = UIUtils.createDangerButton("Delete");
        btnDelete.addActionListener(e -> deleteSelectedPosting());

        tableButtons.add(btnLoad);
        tableButtons.add(btnDelete);

        tableHeader.add(lblTable, BorderLayout.WEST);
        tableHeader.add(tableButtons, BorderLayout.EAST);

        postingsTableModel = new DefaultTableModel(new String[]{"ID", "Job Title", "Extracted Skills", "Created Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        postingsTable = new JTable(postingsTableModel);
        UIUtils.styleTable(postingsTable);
        postingsTable.getColumnModel().getColumn(0).setMaxWidth(50);
        postingsTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        postingsTable.getColumnModel().getColumn(2).setPreferredWidth(220);

        rightCard.add(tableHeader, BorderLayout.NORTH);
        rightCard.add(new JScrollPane(postingsTable), BorderLayout.CENTER);

        splitPanel.add(leftCard);
        splitPanel.add(rightCard);

        add(headerPanel, BorderLayout.NORTH);
        add(splitPanel, BorderLayout.CENTER);

        onStrategyChanged();
    }

    private void onStrategyChanged() {
        String selectedStrat = (String) comboStrategy.getSelectedItem();
        // updates service strategy dynamically via factory
        extractionService.setStrategyByType(selectedStrat);
        lblStrategyDescription.setText(extractionService.getStrategy().getDescription());
    }

    private void onPresetSelected() {
        int idx = comboPresets.getSelectedIndex();
        if (idx == 1) {
            txtTitle.setText("Electrical Technician");
            txtDescription.setText("We are looking for an electrical technician with experience in electrical wiring, circuit maintenance, motor control, troubleshooting and power distribution.");
        } else if (idx == 2) {
            txtTitle.setText("Electrical Technician (Aliases Test)");
            txtDescription.setText("Seeking candidate skilled in wiring, wire installation, circuitry, fault finding, power distribution, and defect diagnosis.");
        } else if (idx == 3) {
            txtTitle.setText("HVAC Maintenance Specialist");
            txtDescription.setText("Looking for HVAC expert for chiller and cooling system maintenance, air conditioning, refrigeration repair, and compressor overhaul.");
        } else if (idx == 4) {
            txtTitle.setText("Mechanical Maintenance Assembler");
            txtDescription.setText("Requires experience in welding (mig welding, arc welding), machining, lathe operation, autocad drafting, and mechanical maintenance.");
        }
    }

    public void executeExtraction() {
        String desc = txtDescription.getText().trim();
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a job description first.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        onStrategyChanged(); // ensure strategy is synchronized
        currentExtractedSkills = extractionService.extractSkills(desc);

        panelExtractedChips.removeAll();
        if (currentExtractedSkills.isEmpty()) {
            JLabel lblEmpty = new JLabel("No matching technical skills found for current strategy.");
            lblEmpty.setFont(UIUtils.FONT_REGULAR);
            lblEmpty.setForeground(UIUtils.COLOR_TEXT_MUTED);
            panelExtractedChips.add(lblEmpty);
            lblSkillCount.setText("0 skills");
        } else {
            lblSkillCount.setText(currentExtractedSkills.size() + " skills");
            for (String s : currentExtractedSkills) {
                // high contrast dark navy text on light blue chip badge
                JLabel chip = UIUtils.createBadge(s, new Color(219, 234, 254), new Color(30, 58, 138));
                panelExtractedChips.add(chip);
            }
        }

        panelExtractedChips.revalidate();
        panelExtractedChips.repaint();
    }

    private void saveCurrentPosting() {
        String title = txtTitle.getText().trim();
        String desc = txtDescription.getText().trim();

        if (title.isEmpty() || desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Job title and description are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (currentExtractedSkills.isEmpty()) {
            executeExtraction();
        }

        JobPosting posting = new JobPosting(0, title, desc, currentExtractedSkills, null);
        postingRepository.save(posting);
        loadSavedPostings();
        JOptionPane.showMessageDialog(this, "Job posting '" + title + "' saved successfully with " +
                currentExtractedSkills.size() + " extracted skills!", "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    public void loadSavedPostings() {
        postingsTableModel.setRowCount(0);
        List<JobPosting> list = postingRepository.findAll();
        for (JobPosting p : list) {
            postingsTableModel.addRow(new Object[]{
                    p.getId(),
                    p.getTitle(),
                    String.join(", ", p.getExtractedSkills()),
                    p.getCreatedAt()
            });
        }
    }

    private void loadSelectedPostingIntoForm() {
        int row = postingsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a job posting from the table first.");
            return;
        }

        int id = (Integer) postingsTableModel.getValueAt(row, 0);
        postingRepository.findById(id).ifPresent(p -> {
            txtTitle.setText(p.getTitle());
            txtDescription.setText(p.getDescription());
            executeExtraction();
        });
    }

    private void deleteSelectedPosting() {
        int row = postingsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a job posting to delete.");
            return;
        }

        int id = (Integer) postingsTableModel.getValueAt(row, 0);
        String title = (String) postingsTableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this, "Delete job posting '" + title + "'?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            postingRepository.deleteById(id);
            loadSavedPostings();
        }
    }
}
