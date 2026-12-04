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
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * UT-05 (CT015, FR-20): a visita exige descrição e data. Executa o tratamento do formulário
 * de visita da aplicação (Bean Validation e a regra de data do controller) com repositório simulado.
 */
@Epic("Unit tests")
@Feature("UT-05 (CT015, FR-20) Visit description and date required")
class VisitDescriptionValidationTest extends WebLayerTestBase {

    static Stream<Arguments> visits() {
        String today = LocalDate.now().toString();
        return Stream.of(
                Arguments.of("", today, "rejected", "description"),
                Arguments.of("   ", today, "rejected", "description"),
                Arguments.of("Vacina", today, "accepted", null),
                Arguments.of("Vacina", "", "rejected", "date"));
    }

    @BeforeEach
    void setUpOwnerWithPet() {
        Owner owner = new Owner();
        owner.setId(1);
        owner.setFirstName("Jean");
        owner.setLastName("Coleman");
        Pet pet = new Pet();
        pet.setName("Max");
        owner.addPet(pet);
        pet.setId(1);
        given(owners.findById(1)).willReturn(Optional.of(owner));
    }

    @ParameterizedTest(name = "description {0}, date {1} -> {2}")
    @MethodSource("visits")
    @DisplayName("UT-05 visit description and date are required")
    void shouldRequireVisitDescriptionAndDate(String description, String date, String expectedOutcome,
            String rejectedField) throws Exception {
        MvcResult result = mockMvc.perform(post("/owners/1/pets/1/visits/new")
                .param("date", date)
                .param("description", description)).andReturn();

        EvidenceAssertions.equals("visit form outcome", expectedOutcome, outcome(result, "visit"));
        if (rejectedField != null) {
            EvidenceAssertions.isTrue("visit field '" + rejectedField + "' is flagged",
                    bindingResult(result, "visit").hasFieldErrors(rejectedField));
        }
    }
}
