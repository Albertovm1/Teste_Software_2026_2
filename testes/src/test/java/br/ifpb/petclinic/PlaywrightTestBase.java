package br.ifpb.petclinic;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(DetailedTestWatcher.class)
public abstract class PlaywrightTestBase {
    protected static Playwright playwright;
    protected static Browser browser;
    protected Page page;
    protected String baseUrl;

    @BeforeAll
    static void startBrowser() {
        playwright = Playwright.create();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(headless));
    }

    @BeforeEach
    void openPage() {
        baseUrl = System.getenv().getOrDefault("PETCLINIC_URL", "http://localhost:8080");
        page = browser.newPage();
        page.setDefaultTimeout(10_000);
    }

    @AfterEach
    void closePage() {
        if (page != null) page.close();
    }

    @AfterAll
    static void stopBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    protected void open(String path) {
        page.navigate(baseUrl + path);
    }

    protected void verifyPageContains(String label, String expected) {
        EvidenceAssertions.pageContains(label, page, expected);
    }

    protected void verifyFieldValue(String label, String fieldLabel, String expected) {
        EvidenceAssertions.equals(label, expected, page.getByLabel(fieldLabel).inputValue());
    }

    protected void verifyFieldVisible(String label, String fieldLabel) {
        EvidenceAssertions.isTrue(label, page.getByLabel(fieldLabel).isVisible());
    }
}
