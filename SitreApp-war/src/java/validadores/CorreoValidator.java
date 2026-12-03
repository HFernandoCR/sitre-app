package validadores;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import logica_negocio.Reglas;

/** Valida el formato del correo con la misma regla que usa el EJB. */
@FacesValidator("correoValidator")
public class CorreoValidator implements Validator<Object> {

    @Override
    public void validate(FacesContext contexto, UIComponent componente, Object valor)
            throws ValidatorException {
        // Vacío o nulo: lo atiende required
        if (valor == null || valor.toString().trim().isEmpty()) {
            return;
        }
        if (!Reglas.esCorreoValido(valor.toString())) {
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "El correo del asesor no tiene un formato válido.", null));
        }
    }
}
