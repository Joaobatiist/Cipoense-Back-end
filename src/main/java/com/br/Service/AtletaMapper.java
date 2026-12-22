package com.br.Service;

import com.br.Dto.Response.AtletaProfileResponse;
import com.br.Entity.Atleta.Atleta;
import com.br.Entity.Atleta.DadosEscolares;
import com.br.Entity.Atleta.DocumentoAtleta;
import com.br.Entity.Atleta.FichaSaude;
import com.br.Entity.Atleta.MedidaFisica;
import com.br.Entity.Atleta.Responsavel;
import com.br.Enums.CategoriaDocumento;
import com.br.Security.CustomUserDetails;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Monta a ficha do atleta e decide o que cada cargo vê nela. */
final class AtletaMapper {

    private static final DateTimeFormatter FORMATO_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private AtletaMapper() {
    }

    static AtletaProfileResponse para(CustomUserDetails usuario, Atleta atleta) {
        return usuario.isGestao() ? paraGestao(atleta) : paraTecnico(atleta);
    }

    /** Ficha completa: gestão ou o próprio atleta. */
    static AtletaProfileResponse paraGestao(Atleta atleta) {
        return paraTecnico(atleta).toBuilder()
                .cpf(atleta.getCpf())
                .endereco(atleta.getEndereco())
                .isencao(atleta.isIsencao())
                .documentoPdfUrl(url(atleta, CategoriaDocumento.PDF_PRINCIPAL))
                .documentos(atleta.getDocumentos().stream()
                        .filter(documento -> documento.getCategoria() == CategoriaDocumento.OUTRO)
                        .map(AtletaMapper::paraDto)
                        .toList())
                .build();
    }

    /** O que o técnico precisa no treino: sem CPF, endereço, isenção e documentos. */
    static AtletaProfileResponse paraTecnico(Atleta atleta) {
        FichaSaude saude = atleta.getFichaSaude();
        DadosEscolares escola = atleta.getDadosEscolares();
        MedidaFisica medida = atleta.getMedidaAtual();
        Responsavel responsavel = atleta.getResponsavel();

        return AtletaProfileResponse.builder()
                .id(atleta.getId())
                .matricula(atleta.getMatricula())
                .nome(atleta.getNome())
                .email(atleta.getEmail())
                .dataNascimento(atleta.getDataNascimento() != null ? atleta.getDataNascimento().format(FORMATO_BR) : null)
                .fotoUrl(url(atleta, CategoriaDocumento.FOTO))
                .subDivisao(atleta.getSubDivisao())
                .posicao(atleta.getPosicao())
                .isAptoParaJogar(atleta.getIsAptoParaJogar())
                .massa(medida != null ? medida.getMassa() : null)
                .altura(medida != null ? medida.getAltura() : null)
                .tipoSanguineo(saude.getTipoSanguineo())
                .alergias(saude.getAlergias())
                .problemaDeSaude(saude.getProblemaDeSaude())
                .escola(escola.getEscola())
                .contatoEscola(escola.getContatoEscola())
                .anoEscolar(escola.getAnoEscolar())
                .horarioDeAula(escola.getHorarioDeAula())
                .nomeResponsavel(responsavel != null ? responsavel.getNome() : null)
                .contatoResponsavel(responsavel != null ? responsavel.getTelefone() : null)
                .contatoExtra(responsavel != null ? responsavel.getContatoExtra() : null)
                .build();
    }

    static AtletaProfileResponse.DocumentoDto paraDto(DocumentoAtleta documento) {
        return new AtletaProfileResponse.DocumentoDto(
                documento.getId(), documento.getNome(), documento.getUrl(), documento.getTipo());
    }

    private static String url(Atleta atleta, CategoriaDocumento categoria) {
        return atleta.buscarDocumento(categoria).map(DocumentoAtleta::getUrl).orElse(null);
    }

    /** Aceita dd/MM/yyyy (tela) e yyyy-MM-dd (ISO). */
    static LocalDate lerData(String texto) {
        if (!temTexto(texto)) return null;
        try {
            return LocalDate.parse(texto, FORMATO_BR);
        } catch (DateTimeParseException e) {
            try {
                return LocalDate.parse(texto);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Data de nascimento inválida. Use DD/MM/AAAA ou AAAA-MM-DD.");
            }
        }
    }

    static boolean temTexto(String texto) {
        return texto != null && !texto.isBlank();
    }
}
