package br.ifpb.petclinic.integration;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import br.ifpb.petclinic.EvidenceAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.validation.BindingResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** IT-03 (CT020; FR-07, FR-08, FR-09, FR-10): resultados da busca de tutores. */
@Epic("Integration tests")
@Feature("IT-03 (CT020) Owner search results")
class OwnerSearchIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("IT-03a prefix with a single match opens the owner record")
    void shouldOpenOwnerRecordWhenPrefixMatchesOneOwner() throws Exception {
        Owner owner = saveOwner("Single", "Quixotesearch");

        MvcResult result = search("Quixote");

        EvidenceAssertions.equals("redirect target", "/owners/" + owner.getId(),
                result.getResponse().getRedirectedUrl());
    }

    @Test
    @DisplayName("IT-03b prefix with several matches shows the results list")
    void shouldListOwnersWhenPrefixMatchesSeveralOwners() throws Exception {
        saveOwner("First", "Zephyrsearch");
        saveOwner("Second", "Zephyrsearcher");

        MvcResult result = search("Zephyr");

        EvidenceAssertions.equals("view", "owners/ownersList", result.getModelAndView().getViewName());
        EvidenceAssertions.equals("owners listed", 2L, result.getModelAndView().getModel().get("totalItems"));
        String html = result.getResponse().getContentAsString();
        EvidenceAssertions.contains("list shows the first owner", html, "First Zephyrsearch");
        EvidenceAssertions.contains("list shows the second owner", html, "Second Zephyrsearcher");
    }

    @Test
    @DisplayName("IT-03c empty search lists every owner")
    void shouldListAllOwnersWhenSearchIsEmpty() throws Exception {
        long ownersInDatabase = ownerRepository.count();

        MvcResult result = search("");

        EvidenceAssertions.equals("view", "owners/ownersList", result.getModelAndView().getViewName());
        EvidenceAssertions.equals("owners listed equals owners in the database", ownersInDatabase,
                result.getModelAndView().getModel().get("totalItems"));
    }

    @Test
    @DisplayName("IT-03d unknown term shows 'not found' on the field and keeps the term")
    void shouldShowNotFoundAndKeepTermWhenNoOwnerMatches() throws Exception {
        MvcResult result = search("Nosuchownersearch");

        EvidenceAssertions.equals("view", "owners/findOwners", result.getModelAndView().getViewName());
        BindingResult errors = (BindingResult) result.getModelAndView().getModel()
                .get(BindingResult.MODEL_KEY_PREFIX + "owner");
        EvidenceAssertions.isTrue("last name field is flagged", errors.hasFieldErrors("lastName"));
        EvidenceAssertions.contains("search term kept in the field", result.getResponse().getContentAsString(),
                "value=\"Nosuchownersearch\"");
        EvidenceAssertions.contains("field message", fieldErrorMessage(result, "owner", "lastName"), "not found");
    }

    private MvcResult search(String lastName) throws Exception {
        return mockMvc.perform(get("/owners").param("lastName", lastName)).andReturn();
    }
}
