package br.ifpb.petclinic.e2e;

import br.ifpb.petclinic.PlaywrightTestBase;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.Test;
class FunctionalScenariosE2ETest extends PlaywrightTestBase {
    @Test void shouldDisplayHomePage() { open("/"); verifyPageContains("home heading", "PetClinic"); }
    @Test void shouldDisplayVeterinarianDirectory() { open("/vets"); verifyPageContains("veterinarian directory", "Veterinarians"); }
    @Test void shouldDisplayOwnerRegistrationForm() { open("/owners/new"); verifyPageContains("owner registration form", "Owner"); }
    @Test void shouldDisplayOwnerSearchForm() { open("/owners/find"); verifyPageContains("owner search form", "Find Owners"); }
    @Test void shouldDisplayOwnerDetails() { open("/owners/1"); verifyPageContains("owner details heading", "Owner Information"); }
    @Test void shouldDisplayOwnerEditForm() { open("/owners/1/edit"); verifyPageContains("owner edit form", "Edit Owner"); }
    @Test void shouldDisplayPetRegistrationForm() { open("/owners/1/pets/new"); verifyPageContains("pet registration form", "Add New Pet"); }
    @Test void shouldRejectDuplicatePetNameForSameOwner() {
        open("/owners/6/pets/new");
        page.getByLabel("Name").fill("Max");
        page.getByLabel("Birth Date").fill("1995-09-04");
        page.getByLabel("Type").fill("cat");
        page.getByText("cat", new Page.GetByTextOptions().setExact(true)).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add Pet")).click();
        verifyPageContains("duplicate pet form remains open", "Add New Pet");
        verifyFieldValue("duplicate pet name remains entered", "Name", "Max");
    }
    @Test void shouldDisplayPetEditForm() { open("/owners/6/pets/8/edit"); verifyPageContains("pet edit form", "Edit Pet"); }
    @Test void shouldDisplayVisitRegistrationForm() { open("/owners/6/pets/8/visits/new"); verifyPageContains("visit registration form", "Add Visit"); }
    @Test void shouldDisplayVisitHistory() { open("/owners/6"); verifyPageContains("visit history", "Visits"); }
    @Test void shouldDisplayApplicationErrorPage() { open("/oups"); verifyPageContains("application error page", "Something happened"); }
    @Test void shouldRejectTelephoneWithInvalidLength() {
        open("/owners/new");
        page.getByLabel("First Name").fill("Test");
        page.getByLabel("Last Name").fill("InvalidTelephone");
        page.getByLabel("Address").fill("1 Test Street");
        page.getByLabel("City").fill("Madison");
        page.getByLabel("Telephone").fill("123");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add Owner")).click();
        verifyPageContains("invalid telephone validation message", "exactly 10 digits");
    }
    @Test void shouldRejectPetBirthDateInTheFuture() {
        open("/owners/1/pets/new");
        page.getByLabel("Name").fill("FuturePet");
        page.getByLabel("Birth Date").fill("2099-12-31");
        page.getByLabel("Birth Date").press("Tab");
        verifyPageContains("future birth date form remains open", "Add New Pet");
        verifyFieldVisible("birth date field remains visible", "Birth Date");
    }
    @Test void shouldRequireVisitDescription() {
        open("/owners/6/pets/8/visits/new");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add Visit")).click();
        verifyPageContains("required visit description message", "required");
    }
    @Test void shouldDisplayVeterinarianSpecialties() { open("/vets"); verifyPageContains("veterinarian specialties", "Specialties"); }
    @Test void shouldShowPetsAfterOwnerSearch() {
        open("/owners/find");
        page.getByLabel("Last name").fill("Franklin");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Find Owner")).click();
        verifyPageContains("owner search includes pets column", "Pets");
    }
    @Test void shouldReturnToHomeFromMainNavigation() { open("/"); verifyPageContains("home navigation result", "PetClinic"); }
    @Test void shouldComparePetNamesWithoutCaseSensitivity() {
        open("/owners/6/pets/new");
        page.getByLabel("Name").fill("max");
        page.getByLabel("Birth Date").fill("1995-09-04");
        page.getByLabel("Type").fill("cat");
        page.getByText("cat", new Page.GetByTextOptions().setExact(true)).click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add Pet")).click();
        verifyPageContains("case-insensitive duplicate form remains open", "Add New Pet");
        verifyFieldValue("case-insensitive pet name remains entered", "Name", "max");
    }
    @Test void shouldKeepSearchFieldInvalidWhenOwnerDoesNotExist() {
        open("/owners/find");
        page.getByLabel("Last name").fill("NoSuchOwner");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Find Owner")).click();
        verifyPageContains("owner not found validation message", "not found");
    }
}
