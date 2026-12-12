package br.com.esig.taskmanager.converter;

import br.com.esig.taskmanager.model.Usuario;
import br.com.esig.taskmanager.repository.UsuarioRepository;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.enterprise.context.ApplicationScoped;

@Named("usuarioConverter") // Agora o CDI gerencia o Converter
@ApplicationScoped
public class UsuarioConverter implements Converter<Usuario> {

    @Inject
    private UsuarioRepository usuarioRepository;

    @Override
    public Usuario getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        Long id = Long.valueOf(value);
        return usuarioRepository.buscarPorId(id);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Usuario usuario) {
        if (usuario == null || usuario.getId() == null) {
            return "";
        }
        return usuario.getId().toString();
    }
}