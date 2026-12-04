package br.ifpb.petclinic;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Asserções que também registram o esperado e o obtido, tanto no relatório de
 * evidências quanto como passo aprovado ou reprovado no Allure.
 */
public final class EvidenceAssertions {
    private EvidenceAssertions() {
    }

    public static void equals(String label, Object expected, Object actual) {
        DetailedTestWatcher.recordCheck(label, expected, actual, Objects.equals(expected, actual));
        assertEquals(expected, actual, label);
    }

    public static void contains(String label, String actual, String expectedFragment) {
        boolean found = actual != null && actual.contains(expectedFragment);
        DetailedTestWatcher.recordCheck(label, "contains '" + expectedFragment + "'",
                found ? "fragment found" : "fragment missing, text shown: '" + abbreviate(actual) + "'", found);
        assertTrue(found, label + " | expected to contain: '" + expectedFragment + "' | actual text: "
                + abbreviate(actual));
    }

    public static void isTrue(String label, boolean actual) {
        DetailedTestWatcher.recordCheck(label, true, actual, actual);
        assertTrue(actual, label);
    }

    public static void pageContains(String label, Page page, String expectedFragment) {
        Locator matchingText = page.getByText(expectedFragment, new Page.GetByTextOptions().setExact(false));
        matchingText.first().waitFor();
        int matches = matchingText.count();
        DetailedTestWatcher.recordCheck(label, "page text contains '" + expectedFragment + "'",
                matches + " matching element(s)", matches > 0);
        assertTrue(matches > 0, label + " | expected to contain: '" + expectedFragment + "'");
    }

    public static void locatorHasText(String label, Locator locator, String expectedFragment) {
        locator.first().waitFor();
        String actual = locator.first().innerText().strip().replaceAll("\\s+", " ");
        contains(label, actual, expectedFragment);
    }

    private static String abbreviate(String text) {
        if (text == null) {
            return "<none>";
        }
        String flat = text.strip().replaceAll("\\s+", " ");
        return flat.length() <= 160 ? flat : flat.substring(0, 160) + "...";
    }
}
