package br.ifpb.petclinic.unit;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import br.ifpb.petclinic.DetailedTestWatcher;
import br.ifpb.petclinic.EvidenceAssertions;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.samples.petclinic.owner.Owner;

import java.util.Set;
import java.util.stream.Stream;

/**
 * UT-03 (CT013, FR-06): validação de telefone. Executa as restrições declaradas na
 * entidade {@link Owner} da aplicação com Bean Validation puro, sem contexto Spring.
 */
@ExtendWith(DetailedTestWatcher.class)
@Epic("Unit tests")
@Feature("UT-03 (CT013, FR-06) Telephone validation")
class OwnerTelephoneValidationTest {
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    static Stream<Arguments> telephones() {
        return Stream.of(
                Arguments.of("1234567890", "valid"),
                Arguments.of("123456789", "invalid"),
                Arguments.of("12345678901", "invalid"),
                Arguments.of("12345abcde", "invalid"),
                Arguments.of("", "invalid"),
                Arguments.of("   ", "invalid"));
    }

    @ParameterizedTest(name = "telephone {0} -> {1}")
    @MethodSource("telephones")
    @DisplayName("UT-03 telephone validation")
    void shouldValidateTelephone(String telephone, String expected) {
        Owner owner = new Owner();
        owner.setFirstName("Test");
        owner.setLastName("Owner");
        owner.setAddress("1 Test Street");
        owner.setCity("Madison");
        owner.setTelephone(telephone);

        Set<ConstraintViolation<Owner>> violations = VALIDATOR.validateProperty(owner, "telephone");

        EvidenceAssertions.equals("telephone validation result", expected, violations.isEmpty() ? "valid" : "invalid");
    }
}
