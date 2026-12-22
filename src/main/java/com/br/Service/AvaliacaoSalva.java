package com.br.Service;

import java.util.UUID;

/** Avisa que uma avaliação do atleta foi gravada e a análise da IA precisa ser refeita. */
record AvaliacaoSalva(UUID atletaId) {
}
