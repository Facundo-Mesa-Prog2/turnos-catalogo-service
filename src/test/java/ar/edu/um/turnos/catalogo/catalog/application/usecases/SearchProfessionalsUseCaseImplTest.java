package ar.edu.um.turnos.catalogo.catalog.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.um.turnos.catalogo.catalog.domain.model.Professional;
import ar.edu.um.turnos.catalogo.catalog.domain.model.ProfessionalCategory;
import ar.edu.um.turnos.catalogo.catalog.domain.model.ProfessionalWithCategory;
import ar.edu.um.turnos.catalogo.catalog.domain.model.page.PageRequest;
import ar.edu.um.turnos.catalogo.catalog.domain.model.page.PageResult;
import ar.edu.um.turnos.catalogo.catalog.domain.ports.out.ProfessionalCategoryRepository;
import ar.edu.um.turnos.catalogo.catalog.domain.ports.out.ProfessionalRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SearchProfessionalsUseCaseImplTest {

    @Mock
    private ProfessionalRepository professionalRepository;

    @Mock
    private ProfessionalCategoryRepository categoryRepository;

    @InjectMocks
    private SearchProfessionalsUseCaseImpl useCase;

    @Test
    @DisplayName("convierte el texto vacio en null para no filtrar por nombre")
    void textoVacioSeConvierteEnNull() {
        PageRequest pageRequest = PageRequest.builder().page(0).size(20).build();
        when(professionalRepository.search(any(), any(), any())).thenReturn(PageResult.<Professional>builder().content(List.of()).build());

        useCase.searchProfessionals(101L, "   ", pageRequest);

        ArgumentCaptor<String> textCaptor = ArgumentCaptor.forClass(String.class);
        verify(professionalRepository).search(eq(101L), textCaptor.capture(), eq(pageRequest));
        assertThat(textCaptor.getValue()).isNull();
    }

    @Test
    @DisplayName("quita los espacios sobrantes del texto de busqueda")
    void textoSeRecorta() {
        PageRequest pageRequest = PageRequest.builder().page(0).size(20).build();
        when(professionalRepository.search(any(), any(), any())).thenReturn(PageResult.<Professional>builder().content(List.of()).build());

        useCase.searchProfessionals(null, "  torres  ", pageRequest);

        ArgumentCaptor<String> textCaptor = ArgumentCaptor.forClass(String.class);
        verify(professionalRepository).search(eq(null), textCaptor.capture(), eq(pageRequest));
        assertThat(textCaptor.getValue()).isEqualTo("torres");
    }

    @Test
    @DisplayName("cada profesional viene con el nombre de su categoria, buscando cada categoria una sola vez")
    void cadaProfesionalTraeSuCategoria() {
        PageRequest pageRequest = PageRequest.builder().page(0).size(20).build();
        Professional romina = Professional.builder().id(218L).firstName("Romina").lastName("Acosta").categoryId(107L).build();
        Professional juan = Professional.builder().id(219L).firstName("Juan").lastName("Diaz").categoryId(107L).build();
        when(professionalRepository.search(any(), any(), any())).thenReturn(
            PageResult.<Professional>builder().content(List.of(romina, juan)).totalElements(2).page(0).size(20).build()
        );
        when(categoryRepository.findById(107L)).thenReturn(
            Optional.of(ProfessionalCategory.builder().id(107L).name("Cardiologia").build())
        );

        PageResult<ProfessionalWithCategory> result = useCase.searchProfessionals(null, null, pageRequest);

        assertThat(result.getContent()).extracting(item -> item.getCategory().getName()).containsExactly("Cardiologia", "Cardiologia");
        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(categoryRepository, times(1)).findById(107L);
    }
}
