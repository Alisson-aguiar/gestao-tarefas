package br.com.esig.taskmanager.converter;

import br.com.esig.taskmanager.model.Projeto;
import br.com.esig.taskmanager.repository.ProjetoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("projetoConverter")
@ApplicationScoped
public class ProjetoConverter implements Converter<Projeto> {

    @Inject
    private ProjetoRepository projetoRepository;

    @Override
    public Projeto getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return projetoRepository.buscarPorId(Long.valueOf(value));
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Projeto projeto) {
        if (projeto == null || projeto.getId() == null) return "";
        return projeto.getId().toString();
    }
}