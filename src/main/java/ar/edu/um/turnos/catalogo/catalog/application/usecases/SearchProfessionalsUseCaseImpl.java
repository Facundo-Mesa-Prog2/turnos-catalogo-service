package ar.edu.um.turnos.catalogo.catalog.application.usecases;

import ar.edu.um.turnos.catalogo.catalog.domain.model.Professional;
import ar.edu.um.turnos.catalogo.catalog.domain.model.ProfessionalCategory;
import ar.edu.um.turnos.catalogo.catalog.domain.model.ProfessionalWithCategory;
import ar.edu.um.turnos.catalogo.catalog.domain.model.page.PageRequest;
import ar.edu.um.turnos.catalogo.catalog.domain.model.page.PageResult;
import ar.edu.um.turnos.catalogo.catalog.domain.ports.in.SearchProfessionalsUseCase;
import ar.edu.um.turnos.catalogo.catalog.domain.ports.out.ProfessionalCategoryRepository;
import ar.edu.um.turnos.catalogo.catalog.domain.ports.out.ProfessionalRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SearchProfessionalsUseCaseImpl implements SearchProfessionalsUseCase {

    private final ProfessionalRepository professionalRepository;
    private final ProfessionalCategoryRepository categoryRepository;

    @Override
    public PageResult<ProfessionalWithCategory> searchProfessionals(Long categoryId, String text, PageRequest pageRequest) {
        String normalizedText = (text == null || text.isBlank()) ? null : text.trim();
        PageResult<Professional> page = professionalRepository.search(categoryId, normalizedText, pageRequest);

        // Cada categoria se busca una sola vez por pagina, aunque la compartan varios profesionales.
        Map<Long, ProfessionalCategory> categories = new HashMap<>();
        List<ProfessionalWithCategory> content = page
            .getContent()
            .stream()
            .map(professional ->
                ProfessionalWithCategory.builder().professional(professional).category(categoryOf(professional, categories)).build()
            )
            .toList();

        return PageResult.<ProfessionalWithCategory>builder()
            .content(content)
            .totalElements(page.getTotalElements())
            .page(page.getPage())
            .size(page.getSize())
            .build();
    }

    private ProfessionalCategory categoryOf(Professional professional, Map<Long, ProfessionalCategory> categories) {
        Long id = professional.getCategoryId();
        if (id == null) {
            return null;
        }
        return categories.computeIfAbsent(id, key -> categoryRepository.findById(key).orElse(null));
    }
}
