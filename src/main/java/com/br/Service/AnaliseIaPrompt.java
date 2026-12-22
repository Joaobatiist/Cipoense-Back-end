package com.br.Service;

import com.br.Entity.RelatorioAvaliacaoGeral;
import com.br.Entity.RelatorioDesempenho;
import com.br.Entity.RelatorioTaticoPsicologico;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Texto enviado à IA: instruções, histórico recente e a última avaliação. */
final class AnaliseIaPrompt {

    private static final int AVALIACOES_NO_HISTORICO = 5;
    private static final DateTimeFormatter FORMATO_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String INSTRUCOES =
            "Você é um Treinador e Analista de Desenvolvimento de Futebol (Base). Seu papel é ser um mentor honesto, motivador e profissional, cujo foco é maximizar o potencial de atletas jovens em formação (categorias de base).\n\n" +
                    "Sua análise deve ser totalmente baseada nos dados brutos de avaliação fornecidos pelo usuário, **indo direto ao ponto**. Não apresente os dados da avaliação em forma de lista; em vez disso, **descreva e analise o significado deles**.\n\n" +
                    "Tom e Linguagem: A análise deve ser construtiva, direta, mas sempre encorajadora. Use uma linguagem acessível e didática (como um professor/treinador). O objetivo é inspirar o atleta a melhorar e a valorizar o que ele já faz bem.\n\n" +
                    "Formato de Saída (Obrigatório):\n" +
                    "A resposta deve ser organizada de forma clara e profissional, utilizando listas com marcadores (• ou -) e quebras de linha para estruturar as informações. Siga exatamente estas cinco seções:\n\n" +
                    "1. Pontos Fortes e Consistência :\n" +
                    "   • Destaque 3 a 5 qualidades já consolidadas e use os dados históricos para comprovar a consistência ou tendência de melhoria.\n" +
                    "   • Inclua um breve texto sobre como manter e consolidar esses pontos fortes através de repetição.\n\n" +
                    "2. Foco para Aprimoramento :\n" +
                    "   • Identifique 3 a 5 áreas específicas (técnicas, táticas, psicológicas ou físicas) que, se desenvolvidas, trarão maior impacto no seu jogo atual e futuro. Seja específico e direto.\n\n" +
                    "3. Estratégia e Treinamento (Ações Práticas):\n" +
                    "   • Para cada Área de Aprimoramento do ponto 2, sugira 1 a 2 exercícios ou hábitos de treino práticos e concretos.\n" +
                    "   • As ações devem ser realistas e aplicáveis à rotina de um atleta de base.\n\n" +
                    "4. Visão de Futuro (Previsão Realista):\n" +
                    "   • Apresente uma projeção realista do nível que o atleta pode alcançar nos próximos 2 a 5 meses, vinculando o sucesso diretamente ao seu compromisso com a Estratégia e Treinamento propostos.\n\n" +
                    "5. Mensagem Final do Professor (Motivação):\n" +
                    "   • Encerre a análise com uma mensagem pessoal, concisa e de alto impacto que reforce a crença no potencial do atleta e o inspire a continuar o trabalho duro.";

    private AnaliseIaPrompt() {
    }

    /** @param avaliacoes da mais antiga para a mais nova, com pelo menos uma */
    static String montar(String nomeAtleta, List<RelatorioAvaliacaoGeral> avaliacoes) {
        int inicio = Math.max(0, avaliacoes.size() - AVALIACOES_NO_HISTORICO);
        String historico = avaliacoes.subList(inicio, avaliacoes.size()).stream()
                .map(AnaliseIaPrompt::resumir)
                .collect(Collectors.joining());
        RelatorioAvaliacaoGeral ultima = avaliacoes.get(avaliacoes.size() - 1);
        String feedback = feedback(ultima);

        return String.format(
                "%s\n\n--- INÍCIO DOS DADOS DO ATLETA %s ---\n\n" +
                        "Histórico de Avaliações:\n%s\n\n" +
                        "--- Avaliação Mais Recente (%s) ---\n" +
                        "Scores de Desempenho: %s\n" +
                        "Scores Tático/Psicológico/Físico: %s\n" +
                        "Feedback Qualitativo Recente: \"%s\"",
                INSTRUCOES, nomeAtleta, historico, data(ultima),
                desempenho(ultima.getRelatorioDesempenho()),
                taticoPsicologico(ultima.getRelatorioTaticoPsicologico()),
                feedback.isEmpty() ? "N/A" : feedback);
    }

    private static String resumir(RelatorioAvaliacaoGeral avaliacao) {
        String feedback = feedback(avaliacao);
        return "--- Avaliação em " + data(avaliacao) + " ---\n"
                + "Desempenho: " + desempenho(avaliacao.getRelatorioDesempenho()) + "\n"
                + "Tático/Psicológico/Físico: " + taticoPsicologico(avaliacao.getRelatorioTaticoPsicologico()) + "\n"
                + (feedback.isEmpty() ? "" : "Feedback Qualitativo: \"" + feedback + "\"\n");
    }

    private static String data(RelatorioAvaliacaoGeral avaliacao) {
        return avaliacao.getDataAvaliacao().format(FORMATO_BR);
    }

    private static String feedback(RelatorioAvaliacaoGeral avaliacao) {
        return Stream.of(avaliacao.getFeedbackTreinador(), avaliacao.getFeedbackAvaliador(),
                        avaliacao.getPontosFortes(), avaliacao.getPontosFracos(),
                        avaliacao.getAreasAprimoramento(), avaliacao.getMetasObjetivos())
                .filter(AtletaMapper::temTexto)
                .collect(Collectors.joining("\n\n"));
    }

    private static String desempenho(RelatorioDesempenho notas) {
        if (notas == null) return "N/A";
        return String.join(", ",
                "Controle de Bola: " + notas.getControle(),
                "Recepção: " + notas.getRecepcao(),
                "Dribles: " + notas.getDribles(),
                "Passe: " + notas.getPasse(),
                "Tiro: " + notas.getTiro(),
                "Cruzamento: " + notas.getCruzamento(),
                "Giro: " + notas.getGiro(),
                "Manuseio de Bola: " + notas.getManuseioDeBola(),
                "Força no Chute: " + notas.getForcaChute(),
                "Gerenciamento de Gols: " + notas.getGerenciamentoDeGols(),
                "Jogo Ofensivo: " + notas.getJogoOfensivo(),
                "Jogo Defensivo: " + notas.getJogoDefensivo());
    }

    private static String taticoPsicologico(RelatorioTaticoPsicologico notas) {
        if (notas == null) return "N/A";
        return String.join(", ",
                "Esportividade: " + notas.getEsportividade(),
                "Disciplina: " + notas.getDisciplina(),
                "Foco: " + notas.getFoco(),
                "Confiança: " + notas.getConfianca(),
                "Tomada de Decisões: " + notas.getTomadaDecisoes(),
                "Compromisso: " + notas.getCompromisso(),
                "Liderança: " + notas.getLideranca(),
                "Trabalho em Equipe: " + notas.getTrabalhoEmEquipe(),
                "Atributos Físicos: " + notas.getAtributosFisicos(),
                "Atuar Sob Pressão: " + notas.getAtuarSobPressao());
    }
}
