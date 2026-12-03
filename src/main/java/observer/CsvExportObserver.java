package observer;

import model.GapAnalysis;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// observer that automatically generates and exports a structured CSV report upon analysis completion
public class CsvExportObserver implements AnalysisObserver {
    private final String exportDirectory;
    private File lastGeneratedFile;
    private String lastStatusMessage;

    public CsvExportObserver() {
        this("reports");
    }

    public CsvExportObserver(String exportDirectory) {
        this.exportDirectory = exportDirectory;
        try {
            Files.createDirectories(Paths.get(exportDirectory));
        } catch (IOException e) {
            System.err.println("Could not create reports directory: " + e.getMessage());
        }
    }

    // generates csv output independently when event is published
    @Override
    public void onAnalysisCompleted(AnalysisEvent event) {
        if (event == null || event.getGapAnalysis() == null) {
            return;
        }

        GapAnalysis analysis = event.getGapAnalysis();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String safeProgName = analysis.getProgram() != null
                ? analysis.getProgram().getName().replaceAll("[^a-zA-Z0-9.-]", "_")
                : "General";

        String fileName = String.format("%s/gap_report_%s_%s.csv", exportDirectory, safeProgName, timestamp);
        File csvFile = new File(fileName);

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {
            writer.println("# TEVTA Skill-to-Industry Demand Matching System - Gap Analysis Report");
            writer.println("# Generated at," + analysis.getTimestamp());
            writer.println();
            writer.println("Section,Attribute,Value");
            writer.println("Program,Name,\"" + escapeCsv(analysis.getProgram() != null ? analysis.getProgram().getName() : "N/A") + "\"");
            writer.println("Program,Type,\"" + escapeCsv(analysis.getProgram() != null ? analysis.getProgram().getProgramType() : "N/A") + "\"");
            writer.println("Program,Duration (Months)," + (analysis.getProgram() != null ? analysis.getProgram().getDurationMonths() : "N/A"));
            writer.println("Industry,Job Title,\"" + escapeCsv(analysis.getJobTitle()) + "\"");
            writer.println("Industry,Demanded Skills Count," + analysis.getDemandedSkills().size());
            writer.println("Analysis,Matched Skills Count," + analysis.getMatchedSkills().size());
            writer.println("Analysis,Missing Skills Count," + analysis.getMissingSkills().size());
            writer.println("Analysis,Coverage Percentage,\"" + String.format("%.2f%%", analysis.getCoveragePercentage()) + "\"");
            writer.println("Recommendation,Strategy,\"" + escapeCsv(analysis.getRecommendation().getStrategyUsed()) + "\"");
            writer.println("Recommendation,Category,\"" + escapeCsv(analysis.getRecommendation().getType().getDisplayName()) + "\"");
            writer.println("Recommendation,Title,\"" + escapeCsv(analysis.getRecommendation().getTitle()) + "\"");
            writer.println("Recommendation,Rationale,\"" + escapeCsv(analysis.getRecommendation().getRationale()) + "\"");
            writer.println("Recommendation,Actionable Plan,\"" + escapeCsv(analysis.getRecommendation().getSuggestedActions()) + "\"");
            writer.println();
            writer.println("Skill Category,Skill Name,Status in Curriculum");

            for (String skill : analysis.getMatchedSkills()) {
                writer.println("Demanded Skill,\"" + escapeCsv(skill) + "\",Matched (Covered in Curriculum)");
            }
            for (String skill : analysis.getMissingSkills()) {
                writer.println("Demanded Skill,\"" + escapeCsv(skill) + "\",Missing (Skill Gap Detected)");
            }

            this.lastGeneratedFile = csvFile;
            this.lastStatusMessage = "Report generated: " + csvFile.getAbsolutePath();
            System.out.println("[CsvExportObserver] " + lastStatusMessage);

        } catch (IOException e) {
            this.lastStatusMessage = "CSV generation error: " + e.getMessage();
            System.err.println("[CsvExportObserver] " + lastStatusMessage);
        }
    }

    public File getLastGeneratedFile() {
        return lastGeneratedFile;
    }

    public String getLastStatusMessage() {
        return lastStatusMessage;
    }

    @Override
    public String getObserverName() {
        return "CSV Export Observer";
    }

    private String escapeCsv(String input) {
        if (input == null) return "";
        return input.replace("\"", "\"\"");
    }
}
