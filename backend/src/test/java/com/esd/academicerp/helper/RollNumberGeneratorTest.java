package com.esd.academicerp.helper;

import com.esd.academicerp.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RollNumberGeneratorTest {

    @Test
    void programTypeIsDerivedFromProgramName() {
        assertEquals(ProgramType.IMTECH, ProgramType.fromProgram("iMTech CSE"));
        assertEquals(ProgramType.IMTECH, ProgramType.fromProgram("iM.Tech ECE"));
        assertEquals(ProgramType.MTECH, ProgramType.fromProgram("M.Tech CSE"));
        assertEquals(ProgramType.MTECH, ProgramType.fromProgram("MTech ECE"));
        assertEquals(ProgramType.MS, ProgramType.fromProgram("MS by Research CSE"));
        assertEquals(ProgramType.PHD, ProgramType.fromProgram("PhD CSE"));
    }

    @Test
    void unknownProgramIsRejected() {
        assertThrows(BusinessRuleException.class, () -> ProgramType.fromProgram("BTech CSE"));
        assertThrows(BusinessRuleException.class, () -> ProgramType.fromProgram(" "));
        assertThrows(BusinessRuleException.class, () -> ProgramType.fromProgram(null));
    }

    @Test
    void formatPadsSequenceToThreeDigits() {
        assertEquals("IMT2024001", RollNumberGenerator.format("IMT2024", 1));
        assertEquals("MT2024042", RollNumberGenerator.format("MT2024", 42));
        assertEquals("MS2024999", RollNumberGenerator.format("MS2024", 999));
    }

    @Test
    void highestSequenceIgnoresNonMatchingRollNumbers() {
        List<String> rolls = Arrays.asList("IMT2024001", "IMT2024007", "IMT2024003", "IMT20240099", "IMT2024ABC", null);
        assertEquals(7, RollNumberGenerator.highestSequence("IMT2024", rolls));
        assertEquals(0, RollNumberGenerator.highestSequence("MT2024", List.of()));
    }
}
