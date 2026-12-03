package ui;

import model.Program;
import model.Skill;
import service.CurriculumService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// module 1 screen: provides curriculum management for training programs and their constituent skills
public class CurriculumPanel extends JPanel {
    private final CurriculumService curriculumService;

    private JComboBox<Program> comboPrograms;
    private JLabel lblProgramDetails;
    private DefaultTableModel skillsTableModel;
    private JTable skillsTable;

    public CurriculumPanel(CurriculumService curriculumService) {
        this.curriculumService = curriculumService;

        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.COLOR_BG);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initComponents();
        loadPrograms();
    }

    private void initComponents() {
        // header
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Module 1: Curriculum Management");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.COLOR_TEXT_MAIN);

        JLabel subtitle = new JLabel("Configure training programs, program lifecycle types, and curriculum skill profiles.");
        subtitle.setFont(UIUtils.FONT_SUBTITLE);
        subtitle.setForeground(UIUtils.COLOR_TEXT_MUTED);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        // top card: Program selection and program-level actions
        JPanel programCard = UIUtils.createCard();
        programCard.setLayout(new BorderLayout(15, 15));

        JPanel progSelectRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        progSelectRow.setOpaque(false);

        JLabel lblSelect = new JLabel("Select Training Program:");
        lblSelect.setFont(UIUtils.FONT_BOLD);
        lblSelect.setForeground(UIUtils.COLOR_TEXT_MAIN);

        comboPrograms = new JComboBox<>();
        comboPrograms.setPreferredSize(new Dimension(300, 36));
        UIUtils.styleComboBox(comboPrograms);
        comboPrograms.addActionListener(e -> onProgramSelected());

        JButton btnAddProgram = UIUtils.createPrimaryButton("+ Add Program");
        btnAddProgram.addActionListener(e -> showAddProgramDialog());

        JButton btnEditProgram = UIUtils.createSecondaryButton("Edit Program");
        btnEditProgram.addActionListener(e -> showEditProgramDialog());

        JButton btnDeleteProgram = UIUtils.createDangerButton("Delete Program");
        btnDeleteProgram.addActionListener(e -> deleteSelectedProgram());

        progSelectRow.add(lblSelect);
        progSelectRow.add(comboPrograms);
        progSelectRow.add(btnAddProgram);
        progSelectRow.add(btnEditProgram);
        progSelectRow.add(btnDeleteProgram);

        lblProgramDetails = new JLabel("Select a program to view its curriculum profile.");
        lblProgramDetails.setFont(UIUtils.FONT_REGULAR);
        lblProgramDetails.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblProgramDetails.setBorder(new EmptyBorder(5, 5, 0, 0));

        programCard.add(progSelectRow, BorderLayout.NORTH);
        programCard.add(lblProgramDetails, BorderLayout.SOUTH);

        // center card: Skills Table and skill actions
        JPanel skillsCard = UIUtils.createCard();
        skillsCard.setLayout(new BorderLayout(12, 12));

        JPanel tableToolbar = new JPanel(new BorderLayout());
        tableToolbar.setOpaque(false);

        JLabel lblTableTitle = new JLabel("Curriculum Skills Profile");
        lblTableTitle.setFont(UIUtils.FONT_HEADER);
        lblTableTitle.setForeground(UIUtils.COLOR_TEXT_MAIN);

        JPanel btnSkillActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnSkillActions.setOpaque(false);

        JButton btnAddSkill = UIUtils.createSuccessButton("+ Add Skill");
        btnAddSkill.addActionListener(e -> showAddSkillDialog());

        JButton btnEditSkill = UIUtils.createSecondaryButton("Edit Skill");
        btnEditSkill.addActionListener(e -> showEditSkillDialog());

        JButton btnDeleteSkill = UIUtils.createDangerButton("Delete Skill");
        btnDeleteSkill.addActionListener(e -> deleteSelectedSkill());

        btnSkillActions.add(btnAddSkill);
        btnSkillActions.add(btnEditSkill);
        btnSkillActions.add(btnDeleteSkill);

        tableToolbar.add(lblTableTitle, BorderLayout.WEST);
        tableToolbar.add(btnSkillActions, BorderLayout.EAST);

        skillsTableModel = new DefaultTableModel(new String[]{"ID", "Skill Name", "Category", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        skillsTable = new JTable(skillsTableModel);
        UIUtils.styleTable(skillsTable);
        skillsTable.getColumnModel().getColumn(0).setMaxWidth(60);
        skillsTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        skillsTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        skillsTable.getColumnModel().getColumn(3).setPreferredWidth(350);

        skillsCard.add(tableToolbar, BorderLayout.NORTH);
        skillsCard.add(new JScrollPane(skillsTable), BorderLayout.CENTER);

        // assemble layout
        JPanel contentContainer = new JPanel(new BorderLayout(15, 15));
        contentContainer.setOpaque(false);
        contentContainer.add(programCard, BorderLayout.NORTH);
        contentContainer.add(skillsCard, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(contentContainer, BorderLayout.CENTER);
    }

    public void loadPrograms() {
        comboPrograms.removeAllItems();
        List<Program> programs = curriculumService.getAllPrograms();
        for (Program p : programs) {
            comboPrograms.addItem(p);
        }
        if (!programs.isEmpty()) {
            comboPrograms.setSelectedIndex(0);
        }
    }

    private void onProgramSelected() {
        Program selected = (Program) comboPrograms.getSelectedItem();
        if (selected == null) {
            lblProgramDetails.setText("No program selected.");
            skillsTableModel.setRowCount(0);
            return;
        }

        lblProgramDetails.setText(String.format("<html><span style='color: #0f172a;'><b>Type:</b> %s &nbsp;|&nbsp; <b>Duration:</b> %d Months &nbsp;|&nbsp; <b>Description:</b> %s</span></html>",
                selected.getProgramType(), selected.getDurationMonths(), selected.getDescription()));

        refreshSkillsTable(selected.getId());
    }

    private void refreshSkillsTable(int programId) {
        skillsTableModel.setRowCount(0);
        List<Skill> skills = curriculumService.getSkillsForProgram(programId);
        for (Skill s : skills) {
            skillsTableModel.addRow(new Object[]{
                    s.getId(),
                    s.getName(),
                    s.getCategory(),
                    s.getDescription()
            });
        }
    }

    private void showAddProgramDialog() {
        JTextField txtName = new JTextField();
        JComboBox<String> comboType = new JComboBox<>(new String[]{"3-Year Diploma (DAE)", "Short Technical Course", "Vocational Certificate"});
        JSpinner spinDuration = new JSpinner(new SpinnerNumberModel(36, 1, 60, 1));
        JTextArea txtDesc = new JTextArea(3, 20);

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.add(new JLabel("Program Name:"));
        panel.add(txtName);
        panel.add(new JLabel("Program Type:"));
        panel.add(comboType);
        panel.add(new JLabel("Duration (Months):"));
        panel.add(spinDuration);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(txtDesc));

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Training Program", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Program name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String type = (String) comboType.getSelectedItem();
            int duration = (Integer) spinDuration.getValue();
            String desc = txtDesc.getText().trim();

            curriculumService.createProgram(name, type, duration, desc);
            loadPrograms();
            JOptionPane.showMessageDialog(this, "Program '" + name + "' added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showEditProgramDialog() {
        Program selected = (Program) comboPrograms.getSelectedItem();
        if (selected == null) return;

        JTextField txtName = new JTextField(selected.getName());
        JComboBox<String> comboType = new JComboBox<>(new String[]{"3-Year Diploma (DAE)", "Short Technical Course", "Vocational Certificate"});
        comboType.setSelectedItem(selected.getProgramType());
        JSpinner spinDuration = new JSpinner(new SpinnerNumberModel(selected.getDurationMonths(), 1, 60, 1));
        JTextArea txtDesc = new JTextArea(selected.getDescription(), 3, 20);

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.add(new JLabel("Program Name:"));
        panel.add(txtName);
        panel.add(new JLabel("Program Type:"));
        panel.add(comboType);
        panel.add(new JLabel("Duration (Months):"));
        panel.add(spinDuration);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(txtDesc));

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Training Program", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Program name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Program updated = new Program(selected.getId(), name, (String) comboType.getSelectedItem(),
                    (Integer) spinDuration.getValue(), txtDesc.getText().trim());
            curriculumService.updateProgram(updated);
            loadPrograms();
        }
    }

    private void deleteSelectedProgram() {
        Program selected = (Program) comboPrograms.getSelectedItem();
        if (selected == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete program '" + selected.getName() + "' and all its curriculum skills?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            curriculumService.deleteProgram(selected.getId());
            loadPrograms();
        }
    }

    private void showAddSkillDialog() {
        Program selected = (Program) comboPrograms.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a training program first.");
            return;
        }

        JTextField txtName = new JTextField();
        JComboBox<String> comboCat = new JComboBox<>(new String[]{"Core Technical", "Safety & Compliance", "Practical Lab", "Theoretical", "Elective"});
        JTextField txtDesc = new JTextField();

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Skill Name:"));
        panel.add(txtName);
        panel.add(new JLabel("Category:"));
        panel.add(comboCat);
        panel.add(new JLabel("Description:"));
        panel.add(txtDesc);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Skill to " + selected.getName(), JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Skill name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            curriculumService.addSkillToProgram(selected.getId(), name, (String) comboCat.getSelectedItem(), txtDesc.getText().trim());
            refreshSkillsTable(selected.getId());
        }
    }

    private void showEditSkillDialog() {
        int row = skillsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a skill to edit.", "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int skillId = (Integer) skillsTableModel.getValueAt(row, 0);
        String currentName = (String) skillsTableModel.getValueAt(row, 1);
        String currentCat = (String) skillsTableModel.getValueAt(row, 2);
        String currentDesc = (String) skillsTableModel.getValueAt(row, 3);

        Program selectedProg = (Program) comboPrograms.getSelectedItem();
        if (selectedProg == null) return;

        JTextField txtName = new JTextField(currentName);
        JComboBox<String> comboCat = new JComboBox<>(new String[]{"Core Technical", "Safety & Compliance", "Practical Lab", "Theoretical", "Elective"});
        comboCat.setSelectedItem(currentCat);
        JTextField txtDesc = new JTextField(currentDesc);

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Skill Name:"));
        panel.add(txtName);
        panel.add(new JLabel("Category:"));
        panel.add(comboCat);
        panel.add(new JLabel("Description:"));
        panel.add(txtDesc);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Skill", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            Skill updated = new Skill(skillId, selectedProg.getId(), txtName.getText().trim(), (String) comboCat.getSelectedItem(), txtDesc.getText().trim());
            curriculumService.updateSkill(updated);
            refreshSkillsTable(selectedProg.getId());
        }
    }

    private void deleteSelectedSkill() {
        int row = skillsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a skill to delete.", "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int skillId = (Integer) skillsTableModel.getValueAt(row, 0);
        String skillName = (String) skillsTableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete skill '" + skillName + "' from this curriculum?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            curriculumService.deleteSkill(skillId);
            Program selectedProg = (Program) comboPrograms.getSelectedItem();
            if (selectedProg != null) {
                refreshSkillsTable(selectedProg.getId());
            }
        }
    }
}
