package strategy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

// recognizes alternative industry terms, synonyms, and abbreviations, mapping them to standard curriculum skills
public class AliasExtractionStrategy implements SkillExtractionStrategy {

    // maps industry aliases/synonyms to standardized TEVTA curriculum skills
    private static final Map<String, String> ALIAS_MAP = new LinkedHashMap<>();

    static {
        // Electrical aliases
        ALIAS_MAP.put("wiring", "Electrical Wiring");
        ALIAS_MAP.put("wire installation", "Electrical Wiring");
        ALIAS_MAP.put("cabling", "Electrical Wiring");
        ALIAS_MAP.put("circuitry", "Circuit Design");
        ALIAS_MAP.put("circuit maintenance", "Circuit Design");
        ALIAS_MAP.put("pcb design", "Circuit Design");
        ALIAS_MAP.put("power distribution", "Power Systems");
        ALIAS_MAP.put("grid systems", "Power Systems");
        ALIAS_MAP.put("substation", "Power Systems");
        ALIAS_MAP.put("motor control", "Motor Control");
        ALIAS_MAP.put("motor maintenance", "Motor Control");
        ALIAS_MAP.put("drive control", "Motor Control");
        ALIAS_MAP.put("fault finding", "Troubleshooting");
        ALIAS_MAP.put("troubleshooting", "Troubleshooting");
        ALIAS_MAP.put("diagnostics", "Troubleshooting");
        ALIAS_MAP.put("defect diagnosis", "Troubleshooting");
        ALIAS_MAP.put("electrical safety", "Electrical Safety");
        ALIAS_MAP.put("osha electrical", "Electrical Safety");

        // Mechanical & HVAC aliases
        ALIAS_MAP.put("hvac", "Air Conditioning");
        ALIAS_MAP.put("air conditioning", "Air Conditioning");
        ALIAS_MAP.put("chiller", "Refrigeration");
        ALIAS_MAP.put("cooling system", "Refrigeration");
        ALIAS_MAP.put("refrigeration", "Refrigeration");
        ALIAS_MAP.put("compressor rebuild", "Compressor Overhaul");
        ALIAS_MAP.put("compressor overhaul", "Compressor Overhaul");
        ALIAS_MAP.put("refrigerant charging", "Gas Charging");
        ALIAS_MAP.put("freon filling", "Gas Charging");
        ALIAS_MAP.put("drafting", "CAD Drafting");
        ALIAS_MAP.put("autocad", "CAD Drafting");
        ALIAS_MAP.put("solidworks", "CAD Drafting");
        ALIAS_MAP.put("machining", "Lathe Operation");
        ALIAS_MAP.put("turning", "Lathe Operation");
        ALIAS_MAP.put("milling", "Lathe Operation");
        ALIAS_MAP.put("mig welding", "Welding");
        ALIAS_MAP.put("tig welding", "Welding");
        ALIAS_MAP.put("arc welding", "Welding");
        ALIAS_MAP.put("cnc", "CNC Programming");

        // Electronics & Mobile aliases
        ALIAS_MAP.put("soldering", "PCB Soldering");
        ALIAS_MAP.put("micro soldering", "PCB Soldering");
        ALIAS_MAP.put("hardware repair", "Hardware Troubleshooting");
        ALIAS_MAP.put("display repair", "Screen Replacement");
        ALIAS_MAP.put("lcd replacement", "Screen Replacement");
        ALIAS_MAP.put("flashing", "Firmware Flashing");
        ALIAS_MAP.put("software flashing", "Firmware Flashing");
        ALIAS_MAP.put("os installation", "Firmware Flashing");

        // Domestic Electrician aliases
        ALIAS_MAP.put("domestic wiring", "Domestic Wiring");
        ALIAS_MAP.put("house wiring", "Domestic Wiring");
        ALIAS_MAP.put("grounding", "Earthing");
        ALIAS_MAP.put("earthing", "Earthing");
        ALIAS_MAP.put("mcb installation", "Circuit Breaker Installation");
        ALIAS_MAP.put("breaker installation", "Circuit Breaker Installation");
        ALIAS_MAP.put("meter testing", "Multimeter Testing");
    }

    @Override
    public List<String> extract(String jobDescription) {
        if (jobDescription == null || jobDescription.isBlank()) {
            return new ArrayList<>();
        }

        Set<String> matched = new LinkedHashSet<>();
        String normalized = jobDescription.toLowerCase();

        for (Map.Entry<String, String> entry : ALIAS_MAP.entrySet()) {
            String alias = entry.getKey();
            String canonicalSkill = entry.getValue();

            String pattern = "\\b" + Pattern.quote(alias) + "\\b";
            if (Pattern.compile(pattern).matcher(normalized).find()) {
                matched.add(canonicalSkill);
            }
        }

        return new ArrayList<>(matched);
    }

    @Override
    public String getStrategyName() {
        return "Alias-Based Extraction";
    }

    @Override
    public String getDescription() {
        return "Recognizes industry synonyms, jargon, and alternative phrases (e.g. 'fault finding' -> Troubleshooting, 'power distribution' -> Power Systems).";
    }
}
