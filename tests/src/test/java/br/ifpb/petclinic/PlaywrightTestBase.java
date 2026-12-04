package br.ifpb.petclinic;

import io.qameta.allure.Allure;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.ByteArrayInputStream;

/**
 * Controla um navegador Chromium real contra o PetClinic em execução
 * (PETCLINIC_URL, padrão http://localhost:8080).
 */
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

    /** Anexa a tela final de cada teste E2E ao relatório Allure e depois fecha a página. */
    @AfterEach
    void closePage() {
        if (page == null) {
            return;
        }
        try {
            byte[] screenshot = page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
            Allure.addAttachment("Final screen (" + page.url() + ")", "image/png",
                    new ByteArrayInputStream(screenshot), "png");
        } catch (RuntimeException screenshotFailure) {
            Allure.addAttachment("Screenshot unavailable", screenshotFailure.getMessage());
        } finally {
            page.close();
        }
    }

    @AfterAll
    static void stopBrowser() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    protected void open(String path) {
        page.navigate(baseUrl + path);
    }

    protected Locator button(String name) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name).setExact(true));
    }

    protected void click(String buttonName) {
        button(buttonName).click();
    }

    protected Locator heading() {
        return page.locator("h2").first();
    }

    /** Mensagem de validação exibida junto a um campo do formulário. */
    protected Locator fieldMessage(String fieldId) {
        return page.locator("div.col-sm-10:has(#" + fieldId + ") > .help-inline");
    }

    protected void verifyPageContains(String label, String expected) {
        EvidenceAssertions.pageContains(label, page, expected);
    }

    protected void verifyText(String label, Locator locator, String expected) {
        EvidenceAssertions.locatorHasText(label, locator, expected);
    }

    protected void verifyFieldValue(String label, String fieldId, String expected) {
        EvidenceAssertions.equals(label, expected, page.locator("#" + fieldId).inputValue());
    }

    protected void verifyVisible(String label, Locator locator) {
        EvidenceAssertions.isTrue(label, locator.first().isVisible());
    }
}
