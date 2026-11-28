package test.Quiz2;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Disabled;

import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void correctFunctionFindsCharacterAtBeginning() {
        assertTrue(Quiz2.Main.containsCharacter("hello", 'h'));
    }

    @Test
    void correctFunctionFindsCharacterInMiddle() {
        assertTrue(Quiz2.Main.containsCharacter("hello", 'l'));
    }

    @Disabled("Intentional bug from Deliverable 2")
    @Test
    void correctFunctionFindsCharacterAtEnd() {
        assertTrue(Quiz2.Main.containsCharacter("hello", 'o'));
    }

    @Test
    void correctFunctionReturnsFalseWhenCharacterDoesNotExist() {
        assertFalse(Quiz2.Main.containsCharacter("hello", 'z'));
    }

    @Test
    void correctFunctionHandlesEmptyString() {
        assertFalse(Quiz2.Main.containsCharacter("", 'a'));
    }


    @Test
    void buggyFunctionFindsCharacterBeforeLastPosition() {
        assertTrue(Quiz2.Main.containsCharacterBug("hello", 'h'));
    }

    @Test
    void buggyFunctionReturnsFalseWhenCharacterDoesNotExist() {
        assertFalse(Quiz2.Main.containsCharacterBug("hello", 'z'));
    }
    
    @Disabled("Intentional bug from Deliverable 2")
    @Test
    void buggyFunctionShouldFindCharacterAtLastPosition() {
        assertTrue(Quiz2.Main.containsCharacterBug("hello", 'o'));
    }
}