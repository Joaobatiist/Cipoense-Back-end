package com.br.Entity.Atleta;

import com.br.Entity.Usuario;
import com.br.Entity.Comunicado;
import com.br.Entity.Evento;
import com.br.Entity.Presenca;
import com.br.Enums.CategoriaDocumento;
import com.br.Enums.StatusAtleta;
import com.br.Enums.Posicao;
import com.br.Enums.SubDivisao;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;

/** Atleta do clube. O login fica em Usuario; saúde, escola, medidas e arquivos têm entidade própria. */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "atleta")
public class Atleta {

    /** Sorteia a matrícula no primeiro salvamento. */
    @PrePersist
    public void gerarMatricula() {
        if (this.matricula == null) {
            this.matricula = (int) (Math.random() * 1000000);
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Login: nome, email, senha e role ficam em Usuario
    @OneToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.ALL)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    // Dados cadastrais

    @Column(name = "matricula", nullable = false, unique = true)
    private Integer matricula;

    @Column(name = "data_de_nascimento")
    private LocalDate dataNascimento;

    @Column(name = "cpf", unique = true, length = 11)
    private String cpf;

    @Column(name = "endereco")
    private String endereco;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "responsavel_id")
    private Responsavel responsavel;

    // Dados do clube

    @Enumerated(EnumType.STRING)
    private Posicao posicao;

    @Enumerated(EnumType.STRING)
    private SubDivisao subDivisao;

    @Column(name = "isencao")
    private boolean isencao;

    @Column(name = "is_apto_para_jogar", nullable = false)
    private Boolean isAptoParaJogar = true;

    @Enumerated(EnumType.STRING)
    @ColumnDefault("'ATIVO'")
    @Column(name = "status", nullable = false, length = 20)
    private StatusAtleta status = StatusAtleta.ATIVO;

    // Saúde, escola, medidas e arquivos: cada assunto na sua tabela

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ficha_saude_id", unique = true)
    private FichaSaude fichaSaude = new FichaSaude();

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "dados_escolares_id", unique = true)
    private DadosEscolares dadosEscolares = new DadosEscolares();

    @BatchSize(size = 100)
    @OneToMany(mappedBy = "atleta", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<MedidaFisica> medidas = new HashSet<>();

    @BatchSize(size = 100)
    @OneToMany(mappedBy = "atleta", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<DocumentoAtleta> documentos = new HashSet<>();

    // Relacionamentos com o resto do sistema
    @ManyToMany(mappedBy = "destinatariosAtletas")
    private Set<Comunicado> comunicadosRecebidos = new HashSet<>();
    @ManyToMany(mappedBy = "atletasEscalados")
    private Set<Evento> eventos = new HashSet<>();
    @OneToMany(mappedBy = "atleta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Presenca> presencas;

    // Atalhos de leitura; para alterar, use getUsuario()
    public String getNome() {
        return usuario != null ? usuario.getNome() : null;
    }

    public String getEmail() {
        return usuario != null ? usuario.getEmail() : null;
    }

    /** Medida mais recente, ou null se nunca foi medido. */
    public MedidaFisica getMedidaAtual() {
        return medidas.stream().max(Comparator.comparing(MedidaFisica::getDataMedicao)).orElse(null);
    }

    /** Foto e PDF principal são únicos por atleta. */
    public Optional<DocumentoAtleta> buscarDocumento(CategoriaDocumento categoria) {
        return documentos.stream().filter(d -> d.getCategoria() == categoria).findFirst();
    }

    public FichaSaude getFichaSaude() {
        if (fichaSaude == null) fichaSaude = new FichaSaude();
        return fichaSaude;
    }

    public DadosEscolares getDadosEscolares() {
        if (dadosEscolares == null) dadosEscolares = new DadosEscolares();
        return dadosEscolares;
    }

    public int getIdade() {
        return dataNascimento != null ? Period.between(dataNascimento, LocalDate.now()).getYears() : 0;
    }
}
