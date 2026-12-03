package br.ifpb.petclinic;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Assertions that print the observed value and the expected value. */
public final class EvidenceAssertions {
    private EvidenceAssertions() {
    }

    public static void equals(String label, Object expected, Object actual) {
        System.out.printf("[CHECK] %s | esperado: %s | obtido: %s%n", label, expected, actual);
        assertEquals(expected, actual, label);
    }

    public static void contains(String label, String actual, String expectedFragment) {
        boolean found = actual.contains(expectedFragment);
        System.out.printf("[CHECK] %s | esperado: contém '%s' | obtido: %s%n",
                label, expectedFragment, found ? "fragmento encontrado" : "fragmento ausente");
        assertTrue(found, label + " | texto obtido: " + actual);
    }

    public static void isTrue(String label, boolean actual) {
        System.out.printf("[CHECK] %s | esperado: true | obtido: %s%n", label, actual);
        assertTrue(actual, label);
    }

    public static void pageContains(String label, Page page, String expectedFragment) {
        Locator matchingText = page.getByText(expectedFragment,
                new Page.GetByTextOptions().setExact(false));
        matchingText.first().waitFor();
        int matches = matchingText.count();
        System.out.printf("[CHECK] %s | esperado: texto contém '%s' | obtido: %d elemento(s) encontrado(s)%n",
                label, expectedFragment, matches);
        assertTrue(matches > 0, label + " | texto esperado ausente: " + expectedFragment);
    }
}
