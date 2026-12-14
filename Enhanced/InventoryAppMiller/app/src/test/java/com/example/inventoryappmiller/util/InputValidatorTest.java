package com.example.inventoryappmiller.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

// Unit tests for every input rule, including the inputs that used to crash
// the original Add Item screen.
public class InputValidatorTest {

    // ----- Items -----

    @Test
    public void validItemIsTrimmedAndParsed() {
        ValidationResult result = InputValidator.validateItem("  Widgets ", " 25 ");
        assertTrue(result.isValid());
        assertEquals("Widgets", result.getName());
        assertEquals(25, result.getQuantity());
    }

    @Test
    public void zeroAndMaxQuantityAreAllowed() {
        assertTrue(InputValidator.validateItem("A", "0").isValid());
        assertTrue(InputValidator.validateItem("A",
                String.valueOf(InputValidator.MAX_QUANTITY)).isValid());
    }

    @Test
    public void emptyOrBlankNameIsRejected() {
        assertFalse(InputValidator.validateItem("", "5").isValid());
        assertFalse(InputValidator.validateItem("   ", "5").isValid());
        assertFalse(InputValidator.validateItem(null, "5").isValid());
    }

    @Test
    public void overlongNameIsRejected() {
        String longName = new String(new char[InputValidator.MAX_ITEM_NAME_LENGTH + 1])
                .replace('\0', 'x');
        assertFalse(InputValidator.validateItem(longName, "5").isValid());
    }

    @Test
    public void nonNumericQuantityIsRejectedInsteadOfCrashing() {
        assertFalse(InputValidator.validateItem("A", "abc").isValid());
        assertFalse(InputValidator.validateItem("A", "2.5").isValid());
        assertFalse(InputValidator.validateItem("A", "").isValid());
    }

    @Test
    public void overflowQuantityIsRejectedInsteadOfCrashing() {
        // Larger than Integer.MAX_VALUE: the original code threw here.
        assertFalse(InputValidator.validateItem("A", "99999999999").isValid());
    }

    @Test
    public void outOfRangeQuantityIsRejected() {
        assertFalse(InputValidator.validateItem("A", "-1").isValid());
        assertFalse(InputValidator.validateItem("A",
                String.valueOf(InputValidator.MAX_QUANTITY + 1)).isValid());
    }

    // ----- Accounts -----

    @Test
    public void validNewAccountPasses() {
        assertTrue(InputValidator.validateNewAccount("michael_m", "longenough1").isValid());
    }

    @Test
    public void shortPasswordIsRejected() {
        assertFalse(InputValidator.validateNewAccount("michael", "short").isValid());
    }

    @Test
    public void badUsernamesAreRejected() {
        assertFalse(InputValidator.validateNewAccount("ab", "longenough1").isValid());
        assertFalse(InputValidator.validateNewAccount("bad name", "longenough1").isValid());
        assertFalse(InputValidator.validateNewAccount("drop;table", "longenough1").isValid());
    }

    @Test
    public void loginOnlyRequiresBothFields() {
        assertTrue(InputValidator.validateLogin("old", "abc").isValid());
        assertFalse(InputValidator.validateLogin("", "abc").isValid());
        assertFalse(InputValidator.validateLogin("old", "").isValid());
    }

    // ----- Alert number -----

    @Test
    public void phoneNumbersAreValidatedAndNormalized() {
        assertTrue(InputValidator.validatePhoneNumber("(315) 555-0100").isValid());
        assertTrue(InputValidator.validatePhoneNumber("5556").isValid());
        assertEquals("3155550100", InputValidator.normalizePhoneNumber("(315) 555-0100"));
        assertFalse(InputValidator.validatePhoneNumber("call me").isValid());
        assertFalse(InputValidator.validatePhoneNumber("").isValid());
    }
}
