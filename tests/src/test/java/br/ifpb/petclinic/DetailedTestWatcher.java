package br.ifpb.petclinic;

import io.qameta.allure.Allure;
import io.qameta.allure.model.Status;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Grava um bloco de evidência por teste executado em target/execution-evidence.txt:
 * o nome do teste, o resultado e cada verificação registrada via {@link EvidenceAssertions}.
 */
public final class DetailedTestWatcher implements TestWatcher {
    private static final Path REPORT = Path.of("target", "execution-evidence.txt");
    private static final String SEPARATOR = "============================================================\n";
    private static final ThreadLocal<List<String>> CHECKS = ThreadLocal.withInitial(ArrayList::new);
    /** Cores ANSI só no console; defina NO_COLOR para desligar. O arquivo de relatório fica sem cor. */
    private static final boolean COLOR = System.getenv("NO_COLOR") == null;
    private static final String GREEN = "\u001B[1;32m";
    private static final String RED = "\u001B[1;31m";
    private static final String YELLOW = "\u001B[1;33m";
    private static final String RESET = "\u001B[0m";
    private static int passed;
    private static int failed;
    private static int skipped;

    static {
        initializeReport();
        Runtime.getRuntime().addShutdownHook(new Thread(DetailedTestWatcher::writeSummary));
    }

    /** Evidência informativa (sem aprovação ou reprovação própria). */
    public static void recordCheck(String label, Object expected, Object actual) {
        recordCheck(label, expected, actual, true);
    }

    /** Linha de evidência no arquivo de relatório e passo aprovado ou reprovado no Allure. */
    public static void recordCheck(String label, Object expected, Object actual, boolean passed) {
        String check = label + " | expected: " + expected + " | actual: " + actual;
        CHECKS.get().add("- " + check);
        Allure.step(check, passed ? Status.PASSED : Status.FAILED);
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        passed++;
        writeTest(context, "PASS", null);
        System.out.println(paint(GREEN, "[PASS]") + " " + testName(context));
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        failed++;
        writeTest(context, "FAIL", cause.getMessage());
        System.out.println(paint(RED, "[FAIL]") + " " + testName(context) + "\n       "
                + paint(RED, firstLine(cause.getMessage())));
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        skipped++;
        writeTest(context, "ABORTED", cause == null ? null : cause.getMessage());
        System.out.println(paint(YELLOW, "[ABORTED]") + " " + testName(context));
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        skipped++;
        writeTest(context, "SKIPPED", reason.orElse("test disabled"));
        System.out.println(paint(YELLOW, "[SKIPPED]") + " " + testName(context));
    }

    private static String paint(String color, String text) {
        return COLOR ? color + text + RESET : text;
    }

    /** Erros do Playwright trazem um call log longo; o console mostra só a primeira linha. */
    private static String firstLine(String message) {
        if (message == null) {
            return "";
        }
        String line = message.strip().lines().findFirst().orElse("");
        return line.length() <= 220 ? line : line.substring(0, 220) + "...";
    }

    /** Nome da classe e nome de exibição; casos parametrizados levam também o nome do método. */
    private static String testName(ExtensionContext context) {
        String name = context.getDisplayName();
        Optional<ExtensionContext> parent = context.getParent();
        if (parent.isPresent() && parent.get().getTestMethod().isPresent()) {
            name = parent.get().getDisplayName() + " " + name;
        }
        return context.getRequiredTestClass().getSimpleName() + "." + name;
    }

    private static synchronized void writeTest(ExtensionContext context, String result, String detail) {
        StringBuilder block = new StringBuilder()
                .append(SEPARATOR)
                .append("TEST: ").append(testName(context)).append('\n')
                .append("RESULT: ").append(result).append('\n');
        if (detail != null) {
            block.append("ERROR DETAIL: ").append(detail).append('\n');
        }
        block.append("EVIDENCE:\n");
        List<String> checks = CHECKS.get();
        if (checks.isEmpty()) {
            block.append("- No detailed check recorded\n");
        } else {
            checks.forEach(check -> block.append(check).append('\n'));
        }
        block.append('\n');
        CHECKS.remove();
        append(block.toString());
    }

    private static void initializeReport() {
        try {
            Files.createDirectories(REPORT.getParent());
            Files.writeString(REPORT, "TEST EVIDENCE REPORT\n\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private static synchronized void writeSummary() {
        append(SEPARATOR + "EXECUTION SUMMARY\n"
                + "PASS: " + passed + " | FAIL: " + failed + " | SKIPPED: " + skipped + "\n");
    }

    private static void append(String text) {
        try {
            Files.writeString(REPORT, text, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not write the evidence report", exception);
        }
    }
}
