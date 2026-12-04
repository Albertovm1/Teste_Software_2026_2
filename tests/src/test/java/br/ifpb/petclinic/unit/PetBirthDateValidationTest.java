package br.ifpb.petclinic.unit;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import br.ifpb.petclinic.EvidenceAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.PetType;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * UT-04 (CT014, FR-16): validação da data de nascimento do animal, pelo tratamento do
 * formulário da aplicação (PetValidator e a regra de data futura) com repositórios simulados.
 */
@Epic("Unit tests")
@Feature("UT-04 (CT014, FR-16) Pet birth date validation")
class PetBirthDateValidationTest extends WebLayerTestBase {

    static Stream<Arguments> birthDates() {
        LocalDate today = LocalDate.now();
        return Stream.of(
                Arguments.of("yesterday", today.minusDays(1).toString(), "accepted", null),
                Arguments.of("today", today.toString(), "accepted", null),
                Arguments.of("tomorrow", today.plusDays(1).toString(), "rejected", "invalid date"),
                Arguments.of("one year from now", today.plusYears(1).toString(), "rejected", "invalid date"),
                Arguments.of("empty", "", "rejected", "is required"));
    }

    @BeforeEach
    void setUpOwnerAndPetTypes() {
        Owner owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        given(owners.findById(1)).willReturn(Optional.of(owner));
        PetType dog = new PetType();
        dog.setId(1);
        dog.setName("dog");
        given(petTypes.findPetTypes()).willReturn(List.of(dog));
    }

    @ParameterizedTest(name = "birth date {0} -> {2}")
    @MethodSource("birthDates")
    @DisplayName("UT-04 pet birth date validation")
    void shouldValidatePetBirthDate(String description, String birthDate, String expectedOutcome,
            String expectedMessage) throws Exception {
        MvcResult result = mockMvc.perform(post("/owners/1/pets/new")
                .param("name", "Buddy")
                .param("birthDate", birthDate)
                .param("type", "dog")).andReturn();

        EvidenceAssertions.equals("form outcome for birth date " + description, expectedOutcome, outcome(result, "pet"));
        if (expectedMessage != null) {
            EvidenceAssertions.equals("birth date error message", expectedMessage,
                    fieldErrorMessage(result, "pet", "birthDate"));
        }
    }
}
