package com.esd.academicerp.helper;

import com.esd.academicerp.exception.BusinessRuleException;

import java.util.Locale;

/**
 * Degree programmes and the roll-number prefix / duration of each.
 * The type is derived from the domain's program name, e.g.
 * "iMTech CSE" / "iM.Tech ECE" -> IMTECH -> prefix "IMT".
 */
public enum ProgramType {

    IMTECH("IMT", 5),
    MTECH("MT", 2),
    MS("MS", 3),
    PHD("PH", 5);

    private final String rollPrefix;
    private final int durationYears;

    ProgramType(String rollPrefix, int durationYears) {
        this.rollPrefix = rollPrefix;
        this.durationYears = durationYears;
    }

    public String getRollPrefix() {
        return rollPrefix;
    }

    public int getDurationYears() {
        return durationYears;
    }

    /**
     * Works out the programme from a domain's program text. Dots, spaces and case are ignored,
     * so "iM.Tech CSE", "IMTech ECE" and "imtech cse" are all IMTECH.
     */
    public static ProgramType fromProgram(String program) {
        if (program == null || program.isBlank()) {
            throw new BusinessRuleException("Domain has no program name, so a roll number cannot be generated");
        }
        String key = program.toUpperCase(Locale.ROOT).replaceAll("[^A-Z]", "");
        if (key.startsWith("IMTECH")) return IMTECH;
        if (key.startsWith("MTECH"))  return MTECH;
        if (key.startsWith("MS"))     return MS;
        if (key.startsWith("PHD"))    return PHD;
        throw new BusinessRuleException("Cannot determine the roll-number prefix for program '" + program
                + "'. Program must start with iMTech, MTech, MS or PhD.");
    }
}
