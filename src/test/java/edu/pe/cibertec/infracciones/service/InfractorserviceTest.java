package edu.pe.cibertec.infracciones.service;

import edu.pe.cibertec.infracciones.model.*;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.service.impl.InfractorServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class InfractorServiceTest {

    @Mock
    private InfractorRepository infractorRepository;

    @Mock
    private MultaRepository multaRepository;

    @InjectMocks
    private InfractorServiceImpl infractorService;

    @Test
    void verificarBloqueo_noDebeBloquear() {

        Infractor infractor = new Infractor();
        infractor.setId(1L);
        infractor.setBloqueado(false);

        Multa m1 = new Multa(); m1.setEstado(EstadoMulta.VENCIDA);
        Multa m2 = new Multa(); m2.setEstado(EstadoMulta.VENCIDA);
        Multa m3 = new Multa(); m3.setEstado(EstadoMulta.PAGADA);
        Multa m4 = new Multa(); m4.setEstado(EstadoMulta.PAGADA);
        Multa m5 = new Multa(); m5.setEstado(EstadoMulta.PAGADA);

        when(infractorRepository.findById(1L)).thenReturn(Optional.of(infractor));
        when(multaRepository.findByInfractor_Id(1L))
                .thenReturn(List.of(m1, m2, m3, m4, m5));

        infractorService.verificarBloqueo(1L);

        assertFalse(infractor.isBloqueado());
    }
}