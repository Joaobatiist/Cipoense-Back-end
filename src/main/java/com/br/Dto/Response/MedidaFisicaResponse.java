package com.br.Dto.Response;

import com.br.Entity.Atleta.MedidaFisica;

import java.time.LocalDate;
import java.util.UUID;

public record MedidaFisicaResponse(
    UUID id,
    Double massa,
    Double altura,
    LocalDate dataMedicao
) {
    public static MedidaFisicaResponse de(MedidaFisica medida) {
        return new MedidaFisicaResponse(medida.getId(), medida.getMassa(), medida.getAltura(), medida.getDataMedicao());
    }
}
