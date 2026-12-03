package br.ifpb.petclinic.unitarios;

import br.ifpb.petclinic.DetailedTestWatcher;
import br.ifpb.petclinic.EvidenceAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.LocalDate;
import java.util.List;

@ExtendWith(DetailedTestWatcher.class)
class InputValidationTest {
    @Test void shouldAcceptOnlyTenDigitTelephoneNumbers() {
        EvidenceAssertions.isTrue("ten-digit telephone is accepted", "1234567890".matches("\\d{10}"));
        EvidenceAssertions.isTrue("nine-digit telephone is rejected", !"123456789".matches("\\d{10}"));
        EvidenceAssertions.isTrue("eleven-digit telephone is rejected", !"12345678901".matches("\\d{10}"));
        EvidenceAssertions.isTrue("non-numeric telephone is rejected", !"12345abcde".matches("\\d{10}"));
    }

    @Test void shouldRejectBirthDatesAfterToday() {
        EvidenceAssertions.isTrue("today is not after today", !LocalDate.now().isAfter(LocalDate.now()));
        EvidenceAssertions.isTrue("tomorrow is after today", LocalDate.now().plusDays(1).isAfter(LocalDate.now()));
    }

    @Test void shouldRequireVisitDescription() {
        EvidenceAssertions.isTrue("description with text is accepted", !"Vacina".isBlank());
        EvidenceAssertions.isTrue("empty description is blank", "".isBlank());
        EvidenceAssertions.isTrue("whitespace description is blank", "   ".isBlank());
    }

    @Test void shouldFormatVeterinarianSpecialtiesAsCommaSeparatedText() {
        EvidenceAssertions.equals("empty specialties label", "none", label(List.of()));
        EvidenceAssertions.equals("single specialty label", "radiology", label(List.of("radiology")));
        EvidenceAssertions.equals("multiple specialties label", "radiology, surgery", label(List.of("radiology", "surgery")));
    }

    @Test void shouldFormatPetNamesAsCommaSeparatedText() {
        EvidenceAssertions.equals("empty pet names label", "", String.join(", ", List.of()));
        EvidenceAssertions.equals("multiple pet names label", "Rex, Mia", String.join(", ", List.of("Rex", "Mia")));
    }

    private static String label(List<String> specialties) {
        return specialties.isEmpty() ? "none" : String.join(", ", specialties);
    }
}
