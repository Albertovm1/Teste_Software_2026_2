package br.ifpb.petclinic;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Optional;

/** Prints an explicit result line for every JUnit test. */
public final class DetailedTestWatcher implements TestWatcher {
    @Override
    public void testSuccessful(ExtensionContext context) {
        System.out.printf(
                "[PASS] %s | resultado: PASS | esperado: todas as asserções satisfeitas%n",
                testName(context));
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        System.out.printf(
                "[FAIL] %s | resultado: FAIL | esperado: todas as asserções satisfeitas | motivo: %s%n",
                testName(context), cause.getMessage());
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        System.out.printf(
                "[ABORTED] %s | resultado: ABORTED | esperado: execução concluída%n",
                testName(context));
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        System.out.printf(
                "[SKIPPED] %s | resultado: SKIPPED | esperado: teste executado%n",
                testName(context));
    }

    private static String testName(ExtensionContext context) {
        return context.getRequiredTestClass().getSimpleName()
                + "."
                + context.getDisplayName();
    }
}
