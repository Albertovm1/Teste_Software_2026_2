package br.ifpb.petclinic;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class EvidenceAssertions {
    private EvidenceAssertions() {
    }

    public static void equals(String label, Object expected, Object actual) {
        DetailedTestWatcher.recordCheck(label, expected, actual);
        assertEquals(expected, actual, label);
    }

    public static void contains(String label, String actual, String expectedFragment) {
        boolean found = actual.contains(expectedFragment);
        DetailedTestWatcher.recordCheck(label, "contém '" + expectedFragment + "'",
                found ? "fragmento encontrado" : "fragmento ausente");
        assertTrue(found, label + " | texto obtido: " + actual);
    }

    public static void isTrue(String label, boolean actual) {
        DetailedTestWatcher.recordCheck(label, true, actual);
        assertTrue(actual, label);
    }

    public static void pageContains(String label, Page page, String expectedFragment) {
        Locator matchingText = page.getByText(expectedFragment,
                new Page.GetByTextOptions().setExact(false));
        matchingText.first().waitFor();
        int matches = matchingText.count();
        DetailedTestWatcher.recordCheck(label, "texto contém '" + expectedFragment + "'",
                matches + " elemento(s) encontrado(s)");
        assertTrue(matches > 0, label + " | texto esperado ausente: " + expectedFragment);
    }
}
