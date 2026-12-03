package strategy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

// extracts skills by checking predefined direct keyword occurrences in job text
public class KeywordExtractionStrategy implements SkillExtractionStrategy {

    // predefined dictionary of technical skills taught across TEVTA programs
    private static final List<String> PREDEFINED_KEYWORDS = Arrays.asList(
            "Electrical Wiring",
            "Circuit Design",
            "Motor Control",
            "Power Systems",
            "Electrical Safety",
            "Troubleshooting",
            "Refrigeration",
            "Air Conditioning",
            "Compressor Overhaul",
            "Gas Charging",
            "HVAC Troubleshooting",
            "CAD Drafting",
            "Lathe Operation",
            "Welding",
            "Thermodynamics",
            "Mechanical Maintenance",
            "CNC Programming",
            "PCB Soldering",
            "Hardware Troubleshooting",
            "Screen Replacement",
            "Firmware Flashing",
            "Circuit Testing",
            "Domestic Wiring",
            "Earthing",
            "Circuit Breaker Installation",
            "Multimeter Testing"
    );

    @Override
    public List<String> extract(String jobDescription) {
        if (jobDescription == null || jobDescription.isBlank()) {
            return new ArrayList<>();
        }

        Set<String> matched = new LinkedHashSet<>();
        String normalized = jobDescription.toLowerCase();

        for (String skill : PREDEFINED_KEYWORDS) {
            String pattern = "\\b" + Pattern.quote(skill.toLowerCase()) + "\\b";
            if (Pattern.compile(pattern).matcher(normalized).find()) {
                matched.add(skill);
            }
        }

        return new ArrayList<>(matched);
    }

    @Override
    public String getStrategyName() {
        return "Keyword-Based Extraction";
    }

    @Override
    public String getDescription() {
        return "Scans job text for exact, predefined technical skill keyword occurrences.";
    }
}
