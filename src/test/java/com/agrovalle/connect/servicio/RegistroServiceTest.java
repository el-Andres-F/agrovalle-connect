package com.agrovalle.connect.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.dto.RegistroRequest;
import com.agrovalle.connect.dto.TipoUsuario;
import com.agrovalle.connect.excepcion.RegistroDuplicadoException;
import com.agrovalle.connect.excepcion.RegistroInvalidoException;
import com.agrovalle.connect.modelo.Productor;
import com.agrovalle.connect.modelo.Comprador;
import com.agrovalle.connect.modelo.Vendedor;
import com.agrovalle.connect.repositorio.CompradorRepository;
import com.agrovalle.connect.repositorio.ProductorRepository;
import com.agrovalle.connect.repositorio.VendedorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegistroServiceTest {

    @Mock
    private ProductorRepository productorRepository;

    @Mock
    private CompradorRepository compradorRepository;

    @Mock
    private VendedorRepository vendedorRepository;

    @InjectMocks
    private RegistroService registroService;

    @Test
    void registroProductorValidoPersisteYDevuelveRespuesta() {
        when(productorRepository.existsByCedula("12345678")).thenReturn(false);
        when(productorRepository.save(any(Productor.class))).thenAnswer(invocation -> {
            Productor productor = invocation.getArgument(0);
            productor.setId(42L);
            return productor;
        });
        RegistroRequest datos = new RegistroRequest(TipoUsuario.PRODUCTOR, "Ana", "Palmira",
            "12345678", null, null, null, null, null, null);

        var respuesta = registroService.registrar(datos);

        assertEquals(42L, respuesta.id());
        assertEquals(TipoUsuario.PRODUCTOR, respuesta.tipo());
        verify(productorRepository).save(any(Productor.class));
    }

    @Test
    void cedulaInvalidaFallaAntesDeConsultarRepositorio() {
        RegistroRequest datos = new RegistroRequest(TipoUsuario.PRODUCTOR, "Ana", "Palmira",
            "12A", null, null, null, null, null, null);

        assertThrows(RegistroInvalidoException.class, () -> registroService.registrar(datos));

        verify(productorRepository, never()).existsByCedula(any());
    }

    @Test
    void cedulaDuplicadaEsRechazada() {
        when(productorRepository.existsByCedula("12345678")).thenReturn(true);
        RegistroRequest datos = new RegistroRequest(TipoUsuario.PRODUCTOR, "Ana", "Palmira",
            "12345678", null, null, null, null, null, null);

        assertThrows(RegistroDuplicadoException.class, () -> registroService.registrar(datos));

        verify(productorRepository, never()).save(any(Productor.class));
    }

    @Test
    void registroNuloEsRechazado() {
        assertThrows(RegistroInvalidoException.class, () -> registroService.registrar(null));
        verify(productorRepository, never()).save(any(Productor.class));
    }

    @Test
    void registroCompradorValidoGuardaHashDeContrasena() {
        when(compradorRepository.existsByCorreo("ana@example.com")).thenReturn(false);
        when(compradorRepository.save(any(Comprador.class))).thenAnswer(invocation -> invocation.getArgument(0));
        RegistroRequest datos = new RegistroRequest(TipoUsuario.COMPRADOR, "Ana", null,
                null, "ANA@example.com", "3001234567", "segura123", " Apellido ", null, null);

        var respuesta = registroService.registrar(datos);

        assertEquals(TipoUsuario.COMPRADOR, respuesta.tipo());
        verify(compradorRepository).save(any(Comprador.class));
    }

    @Test
    void registroVendedorGuardaSolicitudPendienteConContrasenaCifrada() {
        when(vendedorRepository.existsByCorreo("maria@example.com")).thenReturn(false);
        when(compradorRepository.existsByCorreo("maria@example.com")).thenReturn(false);
        when(vendedorRepository.save(any(Vendedor.class))).thenAnswer(invocation -> {
            Vendedor vendedor = invocation.getArgument(0);
            vendedor.setId(17L);
            return vendedor;
        });
        RegistroRequest datos = new RegistroRequest(TipoUsuario.VENDEDOR, "Maria", "Palmira",
                null, "Maria@example.com", "3001234567", "segura123", "Lopez", null, "Tienda Maria");

        var respuesta = registroService.registrar(datos);

        ArgumentCaptor<Vendedor> captor = ArgumentCaptor.forClass(Vendedor.class);
        verify(vendedorRepository).save(captor.capture());
        assertEquals(17L, respuesta.id());
        assertEquals(TipoUsuario.VENDEDOR, respuesta.tipo());
        assertEquals(Boolean.FALSE, captor.getValue().getActivo());
        assertEquals("Tienda Maria", captor.getValue().getNombreTienda());
        assertNotEquals("segura123", captor.getValue().getContrasenaHash());
    }

    @Test
    void correoInvalidoSeRechazaAntesDeGuardar() {
        RegistroRequest datos = new RegistroRequest(TipoUsuario.COMPRADOR, "Ana", null,
                null, "correo-invalido", "3001234567", "segura123", null, null, null);

        assertThrows(RegistroInvalidoException.class, () -> registroService.registrar(datos));

        verify(compradorRepository, never()).save(any(Comprador.class));
    }

    @Test
    void registroPublicoNoPermiteTipoAdministrador() {
        RegistroRequest datos = new RegistroRequest(TipoUsuario.ADMIN, "Admin", null,
                null, null, null, null, null, null, null);

        assertThrows(RegistroInvalidoException.class, () -> registroService.registrar(datos));
    }

    @Test
    void productorSinNombreEsRechazado() {
        RegistroRequest datos = new RegistroRequest(TipoUsuario.PRODUCTOR, " ", "Palmira",
                "12345678", null, null, null, null, null, null);

        assertThrows(RegistroInvalidoException.class, () -> registroService.registrar(datos));

        verify(productorRepository, never()).save(any(Productor.class));
    }

    @Test
    void compradorConTelefonoInvalidoEsRechazado() {
        RegistroRequest datos = new RegistroRequest(TipoUsuario.COMPRADOR, "Ana", null,
                null, "ana@example.com", "12345", "segura123", null, null, null);

        assertThrows(RegistroInvalidoException.class, () -> registroService.registrar(datos));

        verify(compradorRepository, never()).save(any(Comprador.class));
    }

    @Test
    void compradorConContrasenaDebilEsRechazado() {
        RegistroRequest datos = new RegistroRequest(TipoUsuario.COMPRADOR, "Ana", null,
                null, "ana@example.com", "3001234567", "12345678", null, null, null);

        assertThrows(RegistroInvalidoException.class, () -> registroService.registrar(datos));

        verify(compradorRepository, never()).save(any(Comprador.class));
    }

    @Test
    void correoDeCompradorDuplicadoEsRechazado() {
        when(compradorRepository.existsByCorreo("ana@example.com")).thenReturn(true);
        RegistroRequest datos = new RegistroRequest(TipoUsuario.COMPRADOR, "Ana", null,
                null, "ANA@example.com", "3001234567", "segura123", null, null, null);

        assertThrows(RegistroDuplicadoException.class, () -> registroService.registrar(datos));

        verify(compradorRepository, never()).save(any(Comprador.class));
    }
}
