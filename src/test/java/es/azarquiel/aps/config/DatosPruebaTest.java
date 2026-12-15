package es.azarquiel.aps.config;

import es.azarquiel.aps.model.*;
import es.azarquiel.aps.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatosPruebaTest {

    @Mock PlanRepository planes;
    @Mock UsuarioRepository usuarios;
    @Mock CategoriaRepository categorias;
    @Mock ContenidoRepository contenidos;
    @Mock FavoritoRepository favoritos;
    @Mock ValoracionRepository valoraciones;
    @Mock Environment environment;

    @InjectMocks DatosPrueba datos;

    private void simularGuardado() {
        when(planes.save(any(Plan.class))).thenAnswer(i -> i.getArgument(0));
        when(usuarios.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        when(categorias.save(any(Categoria.class))).thenAnswer(i -> i.getArgument(0));
        when(contenidos.save(any(Contenido.class))).thenAnswer(i -> i.getArgument(0));
        when(favoritos.save(any(Favorito.class))).thenAnswer(i -> i.getArgument(0));
        when(valoraciones.save(any(Valoracion.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void cargaAutomaticaInsertaTreintaRegistrosRelacionados() {
        when(environment.matchesProfiles("debug")).thenReturn(false);
        simularGuardado();

        datos.inicializar();

        ArgumentCaptor<Plan> captorPlan = ArgumentCaptor.forClass(Plan.class);
        ArgumentCaptor<Usuario> captorUsuario = ArgumentCaptor.forClass(Usuario.class);
        ArgumentCaptor<Categoria> captorCategoria = ArgumentCaptor.forClass(Categoria.class);
        ArgumentCaptor<Contenido> captorContenido = ArgumentCaptor.forClass(Contenido.class);
        ArgumentCaptor<Favorito> captorFavorito = ArgumentCaptor.forClass(Favorito.class);
        ArgumentCaptor<Valoracion> captorValoracion = ArgumentCaptor.forClass(Valoracion.class);

        verify(planes, times(3)).save(captorPlan.capture());
        verify(usuarios, times(6)).save(captorUsuario.capture());
        verify(categorias, times(4)).save(captorCategoria.capture());
        verify(contenidos, times(8)).save(captorContenido.capture());
        verify(favoritos, times(3)).save(captorFavorito.capture());
        verify(valoraciones, times(6)).save(captorValoracion.capture());

        List<Plan> planesGuardados = captorPlan.getAllValues();
        List<Usuario> usuariosGuardados = captorUsuario.getAllValues();
        List<Categoria> categoriasGuardadas = captorCategoria.getAllValues();
        List<Contenido> contenidosGuardados = captorContenido.getAllValues();

        assertTrue(usuariosGuardados.stream()
                .filter(u -> u.getRol() == Usuario.Rol.CLIENTE)
                .allMatch(u -> planesGuardados.contains(u.getPlan())));
        assertTrue(contenidosGuardados.stream()
                .allMatch(c -> categoriasGuardadas.contains(c.getCategoria())));
        assertTrue(captorFavorito.getAllValues().stream()
                .allMatch(f -> usuariosGuardados.contains(f.getUsuario())
                        && contenidosGuardados.contains(f.getContenido())));
        assertTrue(captorValoracion.getAllValues().stream()
                .allMatch(v -> usuariosGuardados.contains(v.getUsuario())
                        && contenidosGuardados.contains(v.getContenido())));
    }

    @Test
    void perfilDebugNoCargaDatosAlInicializar() {
        when(environment.matchesProfiles("debug")).thenReturn(true);

        datos.inicializar();

        verifyNoInteractions(planes, usuarios, categorias, contenidos, favoritos, valoraciones);
    }

    @Test
    void cargaManualRealizaLasMismasInserciones() {
        simularGuardado();

        datos.cargar();

        verify(planes, times(3)).save(any(Plan.class));
        verify(usuarios, times(6)).save(any(Usuario.class));
        verify(categorias, times(4)).save(any(Categoria.class));
        verify(contenidos, times(8)).save(any(Contenido.class));
        verify(favoritos, times(3)).save(any(Favorito.class));
        verify(valoraciones, times(6)).save(any(Valoracion.class));
        verifyNoInteractions(environment);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5})
    void rechazaCargaSiAlgunaTablaContieneRegistros(int tabla) {
        switch (tabla) {
            case 0 -> when(planes.count()).thenReturn(1L);
            case 1 -> when(usuarios.count()).thenReturn(1L);
            case 2 -> when(categorias.count()).thenReturn(1L);
            case 3 -> when(contenidos.count()).thenReturn(1L);
            case 4 -> when(favoritos.count()).thenReturn(1L);
            case 5 -> when(valoraciones.count()).thenReturn(1L);
            default -> throw new IllegalArgumentException();
        }

        assertThrows(IllegalStateException.class, datos::cargar);

        verify(planes, never()).save(any(Plan.class));
        verify(usuarios, never()).save(any(Usuario.class));
        verify(categorias, never()).save(any(Categoria.class));
        verify(contenidos, never()).save(any(Contenido.class));
        verify(favoritos, never()).save(any(Favorito.class));
        verify(valoraciones, never()).save(any(Valoracion.class));
    }
}
