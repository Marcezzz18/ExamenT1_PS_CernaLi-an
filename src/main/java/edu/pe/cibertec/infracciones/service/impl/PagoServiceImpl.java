package edu.pe.cibertec.infracciones.service.impl;

import edu.pe.cibertec.infracciones.dto.PagoResponseDTO;
import edu.pe.cibertec.infracciones.exception.MultaNotFoundException;
import edu.pe.cibertec.infracciones.exception.PagoYaRealizadoException;
import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Pago;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.PagoRepository;
import edu.pe.cibertec.infracciones.service.IPagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PagoServiceImpl implements IPagoService {

    private final PagoRepository pagoRepository;
    private final MultaRepository multaRepository;

    @Override
    public PagoResponseDTO procesarPago(Long multaId) {

        // 1. Buscar multa
        Multa multa = multaRepository.findById(multaId)
                .orElseThrow(() -> new MultaNotFoundException(multaId));

        // 2. Validar si ya está pagada
        if (multa.getEstado() == EstadoMulta.PAGADA) {
            throw new PagoYaRealizadoException(multaId);
        }

        LocalDate hoy = LocalDate.now();
        double monto = multa.getMonto();

        double descuento = 0.0;
        double recargo = 0.0;

        // 3. DESCUENTO → si paga el mismo día (escenario 3)
        if (hoy.isEqual(multa.getFechaEmision())) {
            descuento = monto * 0.20;
        }

        // 4. RECARGO → si está vencida (escenario 4)
        if (hoy.isAfter(multa.getFechaVencimiento())) {
            recargo = monto * 0.15;
        }

        // 5. Calcular monto final
        double montoPagado = monto - descuento + recargo;

        // 6. Crear pago
        Pago pago = new Pago();
        pago.setMontoPagado(montoPagado);
        pago.setFechaPago(hoy);
        pago.setDescuentoAplicado(descuento);
        pago.setRecargo(recargo);
        pago.setMulta(multa);

        pagoRepository.save(pago);

        // 7. Actualizar estado multa
        multa.setEstado(EstadoMulta.PAGADA);
        multaRepository.save(multa);

        return mapToResponse(pago);
    }

    @Override
    public List<PagoResponseDTO> obtenerPagosPorInfractor(Long infractorId) {
        return pagoRepository.findByMulta_Infractor_Id(infractorId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private PagoResponseDTO mapToResponse(Pago pago) {
        PagoResponseDTO dto = new PagoResponseDTO();
        dto.setId(pago.getId());
        dto.setMontoPagado(pago.getMontoPagado());
        dto.setFechaPago(pago.getFechaPago());
        dto.setDescuentoAplicado(pago.getDescuentoAplicado());
        dto.setRecargo(pago.getRecargo());
        dto.setMultaId(pago.getMulta().getId());
        return dto;
    }
}