package br.ifpb.petclinic.integration;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import br.ifpb.petclinic.EvidenceAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.validation.BindingResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** IT-02 (CT019, FR-15): nomes de animais são únicos por tutor, sem diferenciar maiúsculas. */
@Epic("Integration tests")
@Feature("IT-02 (CT019, FR-15) Duplicate pet name")
class DuplicatePetNameIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("IT-02 duplicate pet name is rejected for the same owner, ignoring case, and accepted for another owner")
    void shouldRejectCaseInsensitiveDuplicateForSameOwnerOnly() throws Exception {
        Owner ownerA = saveOwner("Owner", "Alpha");
        Owner ownerB = saveOwner("Owner", "Bravo");
        MvcResult rexForA = addPet(ownerA, "Rex");
        EvidenceAssertions.equals("setup: 'Rex' saved for owner A", 302, rexForA.getResponse().getStatus());

        MvcResult lowercaseForA = addPet(ownerA, "rex");
        EvidenceAssertions.equals("'rex' for owner A: form is shown again", 200, lowercaseForA.getResponse().getStatus());
        BindingResult errors = (BindingResult) lowercaseForA.getModelAndView().getModel()
                .get(BindingResult.MODEL_KEY_PREFIX + "pet");
        EvidenceAssertions.isTrue("'rex' for owner A: name field is flagged", errors.hasFieldErrors("name"));
        EvidenceAssertions.contains("'rex' for owner A: name field message",
                fieldErrorMessage(lowercaseForA, "pet", "name"), "already exists");
        EvidenceAssertions.equals("owner A still has a single pet", 1,
                ownerRepository.findById(ownerA.getId()).orElseThrow().getPets().size());

        MvcResult rexForB = addPet(ownerB, "Rex");
        EvidenceAssertions.equals("'Rex' for owner B: accepted", 302, rexForB.getResponse().getStatus());
        EvidenceAssertions.isTrue("'Rex' persisted for owner B",
                ownerRepository.findById(ownerB.getId()).orElseThrow().getPet("Rex") != null);
    }

    private MvcResult addPet(Owner owner, String name) throws Exception {
        return mockMvc.perform(post("/owners/{ownerId}/pets/new", owner.getId())
                .param("name", name)
                .param("birthDate", "2021-03-15")
                .param("type", "dog")).andReturn();
    }
}
