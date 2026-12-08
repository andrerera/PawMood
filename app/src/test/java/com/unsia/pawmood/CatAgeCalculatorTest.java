package com.unsia.pawmood;

import com.unsia.pawmood.util.CareLogValidator;
import com.unsia.pawmood.util.CatAgeCalculator;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Sesi 4 (3.2 App Testing): Local Unit Test JUnit 4 untuk konversi usia AAHA/AAFP 2021
 * dan validasi input PawMood.
 */
@RunWith(JUnit4.class)
public class CatAgeCalculatorTest {

    private CatAgeCalculator calculator;
    private CareLogValidator validator;

    @Before
    public void setUp() {
        calculator = new CatAgeCalculator();
        validator = new CareLogValidator();
    }

    @After
    public void tearDown() {
        calculator = null;
        validator = null;
    }

    @Test
    public void toHumanYears_firstAndSecondYear_matchesAahaGuideline() {
        assertEquals(15.0, calculator.toHumanYears(1.0), 0.001);
        assertEquals(24.0, calculator.toHumanYears(2.0), 0.001);
    }

    @Test
    public void toHumanYears_adultAndSenior_matchesAahaGuideline() {
        assertEquals(36.0, calculator.toHumanYears(5.0), 0.001);
        assertEquals(56.0, calculator.toHumanYears(10.0), 0.001);
        assertEquals(76.0, calculator.toHumanYears(15.0), 0.001);
    }

    @Test
    public void toHumanYears_floatingPointHalfYear_withinDelta() {
        // 2.5 tahun = 24 + (0.5 * 4) = 26.0 tahun manusia
        assertEquals(26.0, calculator.toHumanYears(2.5), 0.001);
        // 0.5 tahun (6 bulan) = 7.5 tahun manusia (interpolasi linear tahun pertama)
        assertEquals(7.5, calculator.toHumanYears(0.5), 0.001);
    }

    @Test
    public void getLifeStage_returnsCorrectAahaCategory() {
        assertTrue(calculator.getLifeStage(0.5).startsWith("Kitten"));
        assertTrue(calculator.getLifeStage(3.0).startsWith("Young Adult"));
        assertTrue(calculator.getLifeStage(8.0).startsWith("Mature Adult"));
        assertTrue(calculator.getLifeStage(12.0).startsWith("Senior"));
    }

    @Test
    public void validator_validatesCatNameDateAndAge() {
        assertTrue(validator.isValidCatName("Mochi"));
        assertFalse(validator.isValidCatName("M"));
        assertTrue(validator.isValidDate("15/12/2026"));
        assertFalse(validator.isValidDate("2026-12-15"));
        assertTrue(validator.isValidAgeInput("2.5"));
        assertFalse(validator.isValidAgeInput("-1"));
    }
}
