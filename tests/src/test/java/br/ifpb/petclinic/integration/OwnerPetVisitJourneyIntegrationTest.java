package br.ifpb.petclinic.integration;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import br.ifpb.petclinic.EvidenceAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** IT-01 (CT018; FR-04, FR-14, FR-18, FR-11, FR-22): jornada de tutor, animal e visita. */
@Epic("Integration tests")
@Feature("IT-01 (CT018) Owner, pet and visit journey")
class OwnerPetVisitJourneyIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("IT-01 register owner, add pet, book visit and open the owner record")
    void shouldRegisterOwnerPetAndVisitAndShowThemOnOwnerRecord() throws Exception {
        String visitDate = LocalDate.now().plusDays(1).toString();

        MvcResult ownerCreated = mockMvc.perform(post("/owners/new")
                .param("firstName", "Journey")
                .param("lastName", "Integration")
                .param("address", "42 Journey Road")
                .param("city", "Madison")
                .param("telephone", "6085554242")).andReturn();
        verifyConfirmation("owner saved", ownerCreated, "New Owner Created");
        int ownerId = idFromRedirect(ownerCreated.getResponse().getRedirectedUrl());

        MvcResult petAdded = mockMvc.perform(post("/owners/{ownerId}/pets/new", ownerId)
                .param("name", "Rex")
                .param("birthDate", "2020-05-10")
                .param("type", "dog")).andReturn();
        verifyConfirmation("pet saved", petAdded, "New Pet has been Added");

        Owner stored = ownerRepository.findById(ownerId).orElseThrow();
        Pet rex = stored.getPet("Rex");
        EvidenceAssertions.isTrue("pet persisted for the owner", rex != null && rex.getId() != null);

        MvcResult visitBooked = mockMvc.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", ownerId, rex.getId())
                .param("date", visitDate)
                .param("description", "Annual checkup")).andReturn();
        verifyConfirmation("visit saved", visitBooked, "Your visit has been booked");
        EvidenceAssertions.equals("visits persisted for the pet", 1, rex.getVisits().size());

        String ownerRecord = mockMvc.perform(get("/owners/{ownerId}", ownerId))
                .andReturn().getResponse().getContentAsString();
        EvidenceAssertions.contains("owner record shows the name", ownerRecord, "Journey Integration");
        EvidenceAssertions.contains("owner record shows the address", ownerRecord, "42 Journey Road");
        EvidenceAssertions.contains("owner record shows the telephone", ownerRecord, "6085554242");
        EvidenceAssertions.contains("owner record shows the pet", ownerRecord, "Rex");
        EvidenceAssertions.contains("owner record shows the pet birth date", ownerRecord, "2020-05-10");
        EvidenceAssertions.contains("owner record shows the pet type", ownerRecord, "dog");
        EvidenceAssertions.contains("owner record shows the visit date", ownerRecord, visitDate);
        EvidenceAssertions.contains("owner record shows the visit description", ownerRecord, "Annual checkup");
    }

    /** A gravação redirecionou, trouxe uma confirmação e a página seguinte a exibe. */
    private void verifyConfirmation(String step, MvcResult saved, String expectedMessage) throws Exception {
        EvidenceAssertions.equals(step + ": response status", 302, saved.getResponse().getStatus());
        EvidenceAssertions.equals(step + ": confirmation notification", expectedMessage,
                saved.getFlashMap().get("message"));
        String nextPage = mockMvc.perform(get(saved.getResponse().getRedirectedUrl()).flashAttrs(saved.getFlashMap()))
                .andReturn().getResponse().getContentAsString();
        EvidenceAssertions.contains(step + ": notification displayed", nextPage, expectedMessage);
    }
}
