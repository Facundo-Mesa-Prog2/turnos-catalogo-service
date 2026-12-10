package ar.edu.um.turnos.catalogo.catalog.domain.ports.in;

import ar.edu.um.turnos.catalogo.catalog.domain.model.ProfessionalWithCategory;
import ar.edu.um.turnos.catalogo.catalog.domain.model.page.PageRequest;
import ar.edu.um.turnos.catalogo.catalog.domain.model.page.PageResult;

public interface SearchProfessionalsUseCase {
    PageResult<ProfessionalWithCategory> searchProfessionals(Long categoryId, String text, PageRequest pageRequest);
}
