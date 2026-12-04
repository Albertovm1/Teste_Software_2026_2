package br.ifpb.petclinic.unit;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import br.ifpb.petclinic.EvidenceAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.samples.petclinic.vet.Specialty;
import org.springframework.samples.petclinic.vet.Vet;

import java.util.List;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** UT-01 (CT016, FR-03): rótulo de especialidades exibido para cada veterinário. */
@Epic("Unit tests")
@Feature("UT-01 (CT016, FR-03) Veterinarian specialties label")
class VetSpecialtiesLabelTest extends WebLayerTestBase {

    static Stream<Arguments> specialties() {
        return Stream.of(
                Arguments.of(List.of(), "none"),
                Arguments.of(List.of("radiology"), "radiology"),
                Arguments.of(List.of("radiology", "surgery"), "radiology, surgery"));
    }

    @ParameterizedTest(name = "specialties {0} -> {1}")
    @MethodSource("specialties")
    @DisplayName("UT-01 veterinarian specialties label")
    void shouldFormatVeterinarianSpecialtiesLabel(List<String> specialtyNames, String expectedLabel) throws Exception {
        Vet vet = new Vet();
        vet.setId(1);
        vet.setFirstName("Test");
        vet.setLastName("Veterinarian");
        specialtyNames.forEach(name -> {
            Specialty specialty = new Specialty();
            specialty.setName(name);
            vet.addSpecialty(specialty);
        });
        given(vets.findAll(any(Pageable.class))).willReturn(new PageImpl<>(List.of(vet)));

        String html = mockMvc.perform(get("/vets.html")).andReturn().getResponse().getContentAsString();

        EvidenceAssertions.equals("specialties label rendered for the veterinarian", expectedLabel,
                cellTextAfter(html, "Test Veterinarian</td>", 0));
    }
}
