package br.ifpb.petclinic.integration;

import br.ifpb.petclinic.DetailedTestWatcher;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.MessageSource;
import org.springframework.samples.petclinic.PetClinicApplication;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.Locale;

/**
 * Contexto completo da aplicação: controllers, validadores, templates, repositórios JPA e
 * banco reais (H2 embarcado por padrão; PostgreSQL com o perfil "postgres"). Nada é simulado.
 * Cada teste roda numa transação desfeita ao final, então o banco fica como estava.
 */
@SpringBootTest(classes = PetClinicApplication.class)
@AutoConfigureMockMvc
@Transactional
@ExtendWith(DetailedTestWatcher.class)
abstract class IntegrationTestBase {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected OwnerRepository ownerRepository;

    @Autowired
    private MessageSource messageSource;

    protected Owner saveOwner(String firstName, String lastName) {
        Owner owner = new Owner();
        owner.setFirstName(firstName);
        owner.setLastName(lastName);
        owner.setAddress("1 Integration Street");
        owner.setCity("Madison");
        owner.setTelephone("6085550000");
        return ownerRepository.saveAndFlush(owner);
    }

    /** A mensagem que o usuário vê junto ao campo depois de um envio rejeitado. */
    protected String fieldErrorMessage(MvcResult result, String modelAttribute, String field) {
        BindingResult errors = (BindingResult) result.getModelAndView().getModel()
                .get(BindingResult.MODEL_KEY_PREFIX + modelAttribute);
        FieldError error = errors == null ? null : errors.getFieldError(field);
        return error == null ? "no error on '" + field + "'" : messageSource.getMessage(error, Locale.ENGLISH);
    }

    protected static int idFromRedirect(String redirectedUrl) {
        return Integer.parseInt(redirectedUrl.substring(redirectedUrl.lastIndexOf('/') + 1));
    }
}
