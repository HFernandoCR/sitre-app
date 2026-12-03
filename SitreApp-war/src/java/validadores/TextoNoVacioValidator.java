package validadores;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

/** Rechaza textos que, al recortarlos, quedan vacíos (solo espacios). */
@FacesValidator("textoNoVacio")
public class TextoNoVacioValidator implements Validator<Object> {

    private static final String ETIQUETA_POR_DEFECTO = "obligatorio";

    @Override
    public void validate(FacesContext contexto, UIComponent componente, Object valor)
            throws ValidatorException {
        if (valor instanceof String && ((String) valor).trim().isEmpty()) {
            Object etiqueta = componente.getAttributes().get("label");
            String nombre = etiqueta == null || etiqueta.toString().trim().isEmpty()
                ? ETIQUETA_POR_DEFECTO : etiqueta.toString();
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "El campo " + nombre + " no puede estar vacío ni contener solo espacios.", null));
        }
    }
}
