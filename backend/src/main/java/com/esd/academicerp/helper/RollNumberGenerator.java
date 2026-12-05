package com.esd.academicerp.helper;

import com.esd.academicerp.entity.Domain;
import com.esd.academicerp.exception.BusinessRuleException;
import com.esd.academicerp.repo.StudentRepo;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds roll numbers of the form  PREFIX + BATCH + 3-digit sequence,
 * e.g. IMT2024001, IMT2024002, MT2024001, MS2024001.
 * <p>
 * The sequence is shared by every domain with the same prefix and batch
 * (iMTech CSE and iMTech ECE of 2024 both draw from IMT2024xxx), so roll
 * numbers stay unique across domains.
 */
@Component
public class RollNumberGenerator {

    static final int SEQUENCE_DIGITS = 3;
    static final int MAX_SEQUENCE = 999;

    private final StudentRepo studentRepo;

    public RollNumberGenerator(StudentRepo studentRepo) {
        this.studentRepo = studentRepo;
    }

    /** e.g. "IMT2024" for iMTech CSE, batch 2024. */
    public String prefixFor(Domain domain) {
        return ProgramType.fromProgram(domain.getProgram()).getRollPrefix() + domain.getBatch();
    }

    /** Next free roll number for the domain. Call it while holding the batch lock (see StudentService). */
    public String nextRollNumber(Domain domain) {
        String prefix = prefixFor(domain);
        int next = highestSequence(prefix, studentRepo.findRollNumbersStartingWith(prefix)) + 1;
        if (next > MAX_SEQUENCE) {
            throw new BusinessRuleException("All roll numbers for " + prefix + "xxx are used up");
        }
        return format(prefix, next);
    }

    static String format(String prefix, int sequence) {
        return prefix + String.format("%0" + SEQUENCE_DIGITS + "d", sequence);
    }

    /** Highest sequence among roll numbers that exactly match PREFIX + 3 digits (others are ignored). */
    static int highestSequence(String prefix, List<String> rollNumbers) {
        Pattern pattern = Pattern.compile("^" + Pattern.quote(prefix) + "(\\d{" + SEQUENCE_DIGITS + "})$");
        int max = 0;
        for (String roll : rollNumbers) {
            if (roll == null) continue;
            Matcher m = pattern.matcher(roll);
            if (m.matches()) {
                max = Math.max(max, Integer.parseInt(m.group(1)));
            }
        }
        return max;
    }
}
