package com.br.Dto.Request;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class presencaRequest {

    private UUID atletaId;
    private UUID eventoId;
    private Boolean presente;

}
