package br.ifpb.petclinic;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Optional;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public final class DetailedTestWatcher implements TestWatcher {
    private static final Path REPORT = Path.of("target", "execution-evidence.txt");
    private static final ThreadLocal<List<String>> CHECKS = ThreadLocal.withInitial(ArrayList::new);
    private static int passed;
    private static int failed;
    private static int skipped;

    static {
        initializeReport();
        Runtime.getRuntime().addShutdownHook(new Thread(DetailedTestWatcher::writeSummary));
    }

    public static void recordCheck(String label, Object expected, Object actual) {
        CHECKS.get().add("- " + label + " | esperado: " + expected + " | obtido: " + actual);
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        passed++;
        writeTest(context, "PASS", null);
        System.out.printf("[PASS] %s%n", testName(context));
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        failed++;
        writeTest(context, "FAIL", cause.getMessage());
        System.out.printf("[FAIL] %s: %s%n", testName(context), cause.getMessage());
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        skipped++;
        writeTest(context, "ABORTED", cause == null ? null : cause.getMessage());
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        skipped++;
        writeTest(context, "SKIPPED", reason.orElse("teste desabilitado"));
    }

    private static String testName(ExtensionContext context) {
        return context.getRequiredTestClass().getSimpleName()
                + "."
                + context.getDisplayName();
    }

    private static synchronized void writeTest(ExtensionContext context, String result, String detail) {
        try {
            Files.createDirectories(REPORT.getParent());
            if (!Files.exists(REPORT)) {
                Files.writeString(REPORT, "RELATÓRIO DE EVIDÊNCIAS DOS TESTES\n\n",
                        StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            }
            StringBuilder block = new StringBuilder();
            block.append("============================================================\n")
                    .append("TESTE: ").append(testName(context)).append('\n')
                    .append("RESULTADO: ").append(result).append('\n');
            if (detail != null) {
                block.append("DETALHE DO ERRO: ").append(detail).append('\n');
            }
            block.append("EVIDÊNCIAS:\n");
            List<String> checks = CHECKS.get();
            if (checks.isEmpty()) {
                block.append("- Nenhuma verificação detalhada registrada\n");
            } else {
                checks.forEach(check -> block.append(check).append('\n'));
            }
            block.append('\n');
            Files.writeString(REPORT, block.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            CHECKS.remove();
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível escrever o relatório de evidências", exception);
        }
    }

    private static void initializeReport() {
        try {
            Files.createDirectories(REPORT.getParent());
            Files.writeString(REPORT, "RELATÓRIO DE EVIDÊNCIAS DOS TESTES\n\n",
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private static synchronized void writeSummary() {
        try {
            if (!Files.exists(REPORT)) return;
            String summary = "============================================================\n"
                    + "RESUMO DA EXECUÇÃO\n"
                    + "PASS: " + passed + " | FAIL: " + failed + " | SKIPPED: " + skipped + "\n";
            Files.writeString(REPORT, summary, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }
}
