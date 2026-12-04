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
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.Pet;

import java.util.List;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** UT-02 (CT017, FR-07): rótulo de nomes de animais exibido para cada tutor na busca. */
@Epic("Unit tests")
@Feature("UT-02 (CT017, FR-07) Pet names label in owner search")
class OwnerPetNamesLabelTest extends WebLayerTestBase {

    static Stream<Arguments> petNames() {
        return Stream.of(
                Arguments.of(List.of(), ""),
                Arguments.of(List.of("Rex"), "Rex"),
                Arguments.of(List.of("Rex", "Mia"), "Rex, Mia"));
    }

    @ParameterizedTest(name = "pets {0} -> {1}")
    @MethodSource("petNames")
    @DisplayName("UT-02 pet names label in owner search")
    void shouldFormatPetNamesLabel(List<String> petNames, String expectedLabel) throws Exception {
        Owner target = owner(1, "Target");
        petNames.forEach(name -> {
            Pet pet = new Pet();
            pet.setName(name);
            target.addPet(pet);
        });
        // Um segundo resultado mantém a aplicação na lista, em vez de abrir a ficha do tutor.
        Owner other = owner(2, "Other");
        given(owners.findByLastNameStartingWith(eq("Label"), any(Pageable.class)))
                .willReturn(new PageImpl<>(List.of(target, other)));

        String html = mockMvc.perform(get("/owners").param("lastName", "Label"))
                .andReturn().getResponse().getContentAsString();

        // Células depois do nome do tutor: endereço, cidade, telefone, animais.
        EvidenceAssertions.equals("pet names label rendered for the owner", expectedLabel,
                cellTextAfter(html, ">Target Label</a>", 3));
    }

    private static Owner owner(int id, String firstName) {
        Owner owner = new Owner();
        owner.setId(id);
        owner.setFirstName(firstName);
        owner.setLastName("Label");
        owner.setAddress("1 Test Street");
        owner.setCity("Madison");
        owner.setTelephone("1234567890");
        return owner;
    }
}
