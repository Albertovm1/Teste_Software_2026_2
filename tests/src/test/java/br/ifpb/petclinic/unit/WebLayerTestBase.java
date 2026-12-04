package br.ifpb.petclinic.unit;

import br.ifpb.petclinic.DetailedTestWatcher;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Import;
import org.springframework.samples.petclinic.PetClinicApplication;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.PetTypeFormatter;
import org.springframework.samples.petclinic.owner.PetTypeRepository;
import org.springframework.samples.petclinic.vet.VetRepository;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.validation.BindingResult;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Camada web isolada: rodam os controllers, validadores, formatadores e templates
 * Thymeleaf reais da aplicação, enquanto todo repositório é um mock do Mockito. Nenhum
 * banco nem servidor HTTP sobe, então cada teste exercita uma única unidade de comportamento.
 */
@WebMvcTest
@ContextConfiguration(classes = PetClinicApplication.class)
@Import(PetTypeFormatter.class)
@ExtendWith(DetailedTestWatcher.class)
abstract class WebLayerTestBase {
    private static final Pattern TABLE_CELL = Pattern.compile("<td[^>]*>(.*?)</td>", Pattern.DOTALL);

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    private MessageSource messageSource;

    @MockitoBean
    protected OwnerRepository owners;

    @MockitoBean
    protected PetTypeRepository petTypes;

    @MockitoBean
    protected VetRepository vets;

    /**
     * Texto visível da célula de tabela que fica {@code offset} células depois de {@code anchor}
     * (offset 0 é a primeira célula que começa depois da âncora).
     */
    protected static String cellTextAfter(String html, String anchor, int offset) {
        int start = html.indexOf(anchor);
        if (start < 0) {
            throw new AssertionError("Anchor not found in the rendered page: " + anchor);
        }
        Matcher cell = TABLE_CELL.matcher(html);
        cell.region(start + anchor.length(), html.length());
        for (int i = 0; i <= offset; i++) {
            if (!cell.find()) {
                throw new AssertionError("No table cell " + offset + " after: " + anchor);
            }
        }
        return cell.group(1).replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").strip();
    }

    /**
     * "accepted" quando o formulário redirecionou, senão "rejected". Os campos marcados
     * pela aplicação são registrados como evidência.
     */
    protected static String outcome(MvcResult result, String modelAttribute) {
        boolean accepted = result.getResponse().getStatus() / 100 == 3;
        if (!accepted) {
            DetailedTestWatcher.recordCheck("fields flagged by the application", "-",
                    bindingResult(result, modelAttribute).getFieldErrors().stream()
                            .map(error -> error.getField() + " (" + error.getCode() + ")")
                            .toList());
        }
        return accepted ? "accepted" : "rejected";
    }

    /** O resultado de binding de um atributo do modelo após um envio rejeitado. */
    protected static BindingResult bindingResult(MvcResult result, String modelAttribute) {
        Object errors = result.getModelAndView().getModel().get(BindingResult.MODEL_KEY_PREFIX + modelAttribute);
        if (errors == null) {
            throw new AssertionError("No binding result for '" + modelAttribute + "'");
        }
        return (BindingResult) errors;
    }

    /** A mensagem que o usuário vê para um erro de campo, resolvida como a aplicação resolve. */
    protected String fieldErrorMessage(MvcResult result, String modelAttribute, String field) {
        var error = bindingResult(result, modelAttribute).getFieldError(field);
        return error == null ? "no error" : messageSource.getMessage(error, Locale.ENGLISH);
    }
}
