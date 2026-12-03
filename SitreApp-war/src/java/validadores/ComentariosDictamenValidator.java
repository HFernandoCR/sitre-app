package validadores;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import logica_negocio.Constantes;

/** Exige comentarios cuando el dictamen elegido es "Requiere cambios". */
@FacesValidator("comentariosDictamen")
public class ComentariosDictamenValidator implements Validator<Object> {

    private static final String ID_RESULTADO = "resultado";

    @Override
    public void validate(FacesContext contexto, UIComponent componente, Object valor)
            throws ValidatorException {
        UIComponent hermano = componente.findComponent(ID_RESULTADO);
        if (!(hermano instanceof UIInput)) {
            return;
        }
        // El resultado va antes en el árbol: ya está validado y su valor es el enviado
        Object resultado = ((UIInput) hermano).getLocalValue();
        boolean sinTexto = valor == null || valor.toString().trim().isEmpty();
        if (Constantes.REVISION_CON_COMENTARIOS.equals(resultado) && sinTexto) {
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Debes escribir comentarios cuando el anteproyecto requiere cambios.", null));
        }
    }
}
