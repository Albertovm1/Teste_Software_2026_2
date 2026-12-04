package br.ifpb.petclinic.e2e;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import br.ifpb.petclinic.DetailedTestWatcher;
import br.ifpb.petclinic.PlaywrightTestBase;
import com.microsoft.playwright.Locator;
import org.junit.jupiter.api.Test;

/**
 * Cenários E2E (CT001 a CT012) em navegador real. Nenhum deles altera dados:
 * todo formulário enviado aqui é um que a aplicação deve rejeitar.
 * Dados de exemplo: dono 1 George Franklin; dono 6 Jean Coleman com os pets Samantha e Max (pet 8).
 */
@Epic("E2E tests")
class FunctionalScenariosE2ETest extends PlaywrightTestBase {

    // Navegação e geral (CT001, CT012)

    @Test
    @Feature("Navigation")
    @Story("CT001 Navigation through the system")
    void shouldDisplayHomePage() {
        open("/");
        verifyText("home heading", heading(), "Welcome");
        verifyVisible("home illustration", page.locator("img[src*='pets.png']"));
    }

    @Test
    @Feature("Navigation")
    @Story("CT012 Error handling and return to the home page")
    void shouldReturnToHomeFromMainNavigation() {
        open("/oups");
        page.locator("#main-navbar a[title='home page']").click();
        verifyText("home heading after clicking Home", heading(), "Welcome");
        DetailedTestWatcher.recordCheck("url after clicking Home", baseUrl + "/", page.url());
    }

    @Test
    @Feature("Navigation")
    @Story("CT012 Error handling and return to the home page")
    void shouldDisplayApplicationErrorPage() {
        open("/oups");
        verifyText("error page heading", heading(), "Something happened");
    }

    // Veterinários (CT002)

    @Test
    @Feature("Veterinarians")
    @Story("CT002 Veterinarians and specialties")
    void shouldDisplayVeterinarianDirectory() {
        open("/vets.html");
        verifyText("veterinarians heading", heading(), "Veterinarians");
        verifyText("first veterinarian listed", page.locator("#vets tbody tr").first(), "James Carter");
        verifyText("another veterinarian listed", page.locator("#vets tbody"), "Helen Leary");
    }

    @Test
    @Feature("Veterinarians")
    @Story("CT002 Veterinarians and specialties")
    void shouldDisplayVeterinarianSpecialties() {
        open("/vets.html");
        Locator linda = specialtiesOf("Linda Douglas");
        verifyText("Linda Douglas specialty: dentistry", linda, "dentistry");
        verifyText("Linda Douglas specialty: surgery", linda, "surgery");
        verifyText("veterinarian without specialties", specialtiesOf("James Carter"), "none");
    }

    // Tutores (CT003 a CT006)

    @Test
    @Feature("Owners")
    @Story("CT003 Owner registration")
    void shouldDisplayOwnerRegistrationForm() {
        open("/owners/new");
        verifyText("owner form heading", heading(), "Owner");
        for (String field : new String[] {"firstName", "lastName", "address", "city", "telephone"}) {
            verifyVisible("field " + field, page.locator("#" + field));
        }
        verifyVisible("Add Owner button", button("Add Owner"));
    }

    @Test
    @Feature("Owners")
    @Story("CT003 Owner registration")
    void shouldRejectTelephoneWithInvalidLength() {
        open("/owners/new");
        page.locator("#firstName").fill("Test");
        page.locator("#lastName").fill("InvalidTelephone");
        page.locator("#address").fill("1 Test Street");
        page.locator("#city").fill("Madison");
        page.locator("#telephone").fill("123");
        click("Add Owner");
        verifyText("invalid telephone message", fieldMessage("telephone"), "exactly 10 digits");
    }

    @Test
    @Feature("Owners")
    @Story("CT004 Owner search")
    void shouldDisplayOwnerSearchForm() {
        open("/owners/find");
        verifyText("search heading", heading(), "Find Owners");
        verifyVisible("last name field", page.locator("#lastName"));
        verifyVisible("Find Owner button", button("Find Owner"));
    }

    @Test
    @Feature("Owners")
    @Story("CT004 Owner search")
    void shouldKeepSearchFieldInvalidWhenOwnerDoesNotExist() {
        open("/owners/find");
        page.locator("#lastName").fill("NoSuchOwner");
        click("Find Owner");
        verifyText("search field message", fieldMessage("lastName"), "not found");
        verifyFieldValue("search term kept in the field", "lastName", "NoSuchOwner");
    }

    @Test
    @Feature("Owners")
    @Story("CT004 Owner search")
    void shouldShowPetsAfterOwnerSearch() {
        open("/owners/find");
        page.locator("#lastName").fill("Davis");
        click("Find Owner");
        verifyText("results table has a Pets column", page.locator("#owners thead"), "Pets");
        verifyText("Betty Davis pets", page.locator("#owners tr:has-text('Betty Davis') td").last(), "Basil");
        verifyText("Harold Davis pets", page.locator("#owners tr:has-text('Harold Davis') td").last(), "Iggy");
    }

    @Test
    @Feature("Owners")
    @Story("CT005 Owner details")
    void shouldDisplayOwnerDetails() {
        open("/owners/1");
        verifyText("owner details heading", heading(), "Owner Information");
        Locator details = page.locator("table").first();
        verifyText("owner name", details, "George Franklin");
        verifyText("owner address", details, "110 W. Liberty St.");
        verifyText("owner city", details, "Madison");
        verifyText("owner telephone", details, "6085551023");
    }

    @Test
    @Feature("Owners")
    @Story("CT006 Owner update")
    void shouldDisplayOwnerEditForm() {
        open("/owners/1/edit");
        verifyText("owner edit heading", heading(), "Owner");
        verifyFieldValue("first name prefilled", "firstName", "George");
        verifyFieldValue("telephone prefilled", "telephone", "6085551023");
        verifyVisible("Update Owner button", button("Update Owner"));
    }

    // Animais (CT007 a CT009)

    @Test
    @Feature("Pets")
    @Story("CT007 Pet registration")
    void shouldDisplayPetRegistrationForm() {
        open("/owners/1/pets/new");
        verifyText("pet form heading", heading(), "New Pet");
        verifyText("owner shown on the form", page.locator("form"), "George Franklin");
        verifyVisible("type selector", page.locator("select#type"));
        verifyVisible("Add New Pet button", button("Add New Pet"));
    }

    @Test
    @Feature("Pets")
    @Story("CT008 Duplicate pet name")
    void shouldRejectDuplicatePetNameForSameOwner() {
        submitPetForJeanColeman("Max", "2015-01-01");
        verifyText("duplicate name message", fieldMessage("name"), "already exists");
        verifyFieldValue("name kept in the field", "name", "Max");
    }

    @Test
    @Feature("Pets")
    @Story("CT008 Duplicate pet name")
    void shouldComparePetNamesWithoutCaseSensitivity() {
        submitPetForJeanColeman("max", "2015-01-01");
        verifyText("duplicate name message for a different case", fieldMessage("name"), "already exists");
        verifyFieldValue("name kept in the field", "name", "max");
    }

    @Test
    @Feature("Pets")
    @Story("CT007 Pet registration")
    void shouldRejectPetBirthDateInTheFuture() {
        submitPetForJeanColeman("FuturePet", "2099-12-31");
        verifyText("future birth date message", fieldMessage("birthDate"), "invalid date");
    }

    @Test
    @Feature("Pets")
    @Story("CT009 Pet update")
    void shouldDisplayPetEditForm() {
        open("/owners/6/pets/8/edit");
        verifyText("pet edit heading", heading(), "Pet");
        verifyFieldValue("pet name prefilled", "name", "Max");
        verifyVisible("Edit Pet button", button("Edit Pet"));
    }

    // Visitas (CT010, CT011)

    @Test
    @Feature("Visits")
    @Story("CT010 Visit registration")
    void shouldDisplayVisitRegistrationForm() {
        open("/owners/6/pets/8/visits/new");
        verifyText("visit form heading", heading(), "New Visit");
        verifyText("pet shown on the form", page.locator("table").first(), "Max");
        verifyText("owner shown on the form", page.locator("table").first(), "Jean Coleman");
        verifyVisible("Add Visit button", button("Add Visit"));
    }

    @Test
    @Feature("Visits")
    @Story("CT010 Visit registration")
    void shouldRequireVisitDescription() {
        open("/owners/6/pets/8/visits/new");
        page.locator("#description").fill("");
        click("Add Visit");
        Locator message = fieldMessage("description");
        message.first().waitFor();
        DetailedTestWatcher.recordCheck("description message text", "any message", message.first().innerText());
        verifyVisible("description field flagged as required", message);
    }

    @Test
    @Feature("Visits")
    @Story("CT011 Visit history")
    void shouldDisplayVisitHistory() {
        open("/owners/6");
        verifyText("pets and visits section", page.locator("h2").nth(1), "Pets and Visits");
        Locator maxVisits = page.locator("tr:has(dd:text-is('Max')) table.table-condensed");
        verifyText("Max visit on 2013-01-02", maxVisits, "rabies shot");
        verifyText("Max visit on 2013-01-03", maxVisits, "neutered");
    }

    private Locator specialtiesOf(String veterinarian) {
        return page.locator("#vets tr:has-text('" + veterinarian + "') td").nth(1);
    }

    private void submitPetForJeanColeman(String name, String birthDate) {
        open("/owners/6/pets/new");
        page.locator("#name").fill(name);
        page.locator("#birthDate").fill(birthDate);
        page.locator("#type").selectOption("cat");
        click("Add New Pet");
    }
}
