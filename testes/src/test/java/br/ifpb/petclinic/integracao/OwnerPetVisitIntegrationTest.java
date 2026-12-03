package br.ifpb.petclinic.integracao;

import br.ifpb.petclinic.PlaywrightTestBase;
import org.junit.jupiter.api.Test;
class OwnerPetVisitIntegrationTest extends PlaywrightTestBase {
    @Test void shouldSearchOwnerAndOpenPetContext() {
        open("/owners/find");
        page.getByLabel("Last name").fill("Coleman");
        page.getByText("Find Owner", new com.microsoft.playwright.Page.GetByTextOptions().setExact(true)).click();
        verifyPageContains("owner details after search", "Owner Information");
        verifyPageContains("searched owner pet", "Max");
    }

    @Test void shouldRejectDuplicatePetDuringOwnerPetIntegration() {
        open("/owners/6/pets/new");
        page.getByLabel("Name").fill("Max");
        page.getByLabel("Birth Date").fill("1995-09-04");
        page.getByLabel("Type").fill("cat");
        page.getByText("cat", new com.microsoft.playwright.Page.GetByTextOptions().setExact(true)).click();
        page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                new com.microsoft.playwright.Page.GetByRoleOptions().setName("Add Pet")).click();
        verifyPageContains("duplicate pet integration form remains open", "Add New Pet");
        verifyFieldValue("duplicate pet integration name remains entered", "Name", "Max");
    }

    @Test void shouldKeepOwnerSearchInvalidWhenNoMatchExists() {
        open("/owners/find");
        page.getByLabel("Last name").fill("NoSuchOwner");
        page.getByText("Find Owner", new com.microsoft.playwright.Page.GetByTextOptions().setExact(true)).click();
        verifyPageContains("integration search not found message", "not found");
    }
}
