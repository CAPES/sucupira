package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Representa as informações dos egressos.ID_ADD_EGRRESSO
 */
@Entity
@Table(name="EGRESSO", schema="PPG_ONLINE")
public class Egresso implements PersistDBLog, IPessoaCategoriaMembro {


    public final static long TOTAL_ANOS_ANTERIORES = 5;

    /**
     * Identificador único da entidade Pós-Doc.
     */
    @Id
    @SequenceGenerator(name="seqGenerator", sequenceName="PPG_ONLINE.SQ_EGRESSO", allocationSize=1)
    @GeneratedValue(strategy=GenerationType.SEQUENCE, generator="seqGenerator")
    @Column(name="ID_EGRESSO", nullable=false)
    private long id;

    /**
     * Representa a associação entre o Pós-Doc e a entidade {@link Programa}.
     */
    @ManyToOne
    @JoinColumn(name="ID_RELACIONAMENTO", nullable=false)
    private RelacionamentoPessoa relacionamentoPessoa;

    /** Representa as informações do Discente */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @OneToOne
    @JoinColumn(name="id_discente")
    private Discente discente;

    /**
     * Representa a associação entre o Pos-Doc e a entidade {@link ProgramaInstituicaoEnsino}.
     */
    @ManyToOne
    @JoinColumn(name="ID_PROGRAMA_INSTITUICAO_ENSINO", nullable=false)
    private ProgramaInstituicaoEnsino programaInstituicaoEnsino;

    /**
     * Representa a associação entre o Pos-Doc e a entidade {@link Programa}.
     */
    @ManyToOne
    @JoinColumn(name="ID_PROGRAMA", nullable=false)
    private Programa programa;

    @Column(name="AN_EGRESSO", nullable=false)
    private int ano;

    /**
     * Data e Hora da ultima alteração feita na entidade.
     */
    @Column(name="DH_ULTIMA_ALTERACAO", nullable=false)
    private Date dhUltimaAlteracao;

    /**
     * Usuário que fez ultima alteração na entidade.
     */
    @Column(name="DS_USUARIO_ULTIMA_ALTERACAO", nullable=false)
    private String dsUsuarioUltimaAlteracao;

    @OneToOne
    @JoinColumn(name="id_trabalho_conclusao")
    private TrabalhoConclusao trabalhoConclusao;

    @Transient
    private List<ProjetoPesquisa> projetos;

    @Transient
    private List<Producao> producoes;

    @Transient
    private List<TrabalhoConclusao> trabalhosConclusao;

    @Transient
    private ParticipacoesPessoaPrograma participacoesPessoaPrograma;

    @Transient
    private long idAddEgresso;
    
    /** Transient que representa uma coleção de Docentes vinculados a turma */
	@Transient
	private Collection<DocenteTurma> docentesTurma;
	
	/** Mapa que armazena os períodos de Mestrado e Doutorado do PosDoc no programa */
	@Transient
	private Map<String, String> mapaDiscentePeriodos;

	@Transient
    private boolean comParticipacoes;

	@Transient
    private Date dataTitulacao;

    public Egresso (long id) {
        this.id = id;
    }

    public Egresso() {

        relacionamentoPessoa = new RelacionamentoPessoa();
        relacionamentoPessoa.setSuperPapel(new PapelPessoa());
        relacionamentoPessoa.getSuperPapel().setPessoa(new PessoaJuridica());
        relacionamentoPessoa.setSubPapel(new PapelPessoa());
        relacionamentoPessoa.getSubPapel().setPessoa(new PessoaFisica());
        programaInstituicaoEnsino = new ProgramaInstituicaoEnsino();
        programa = new Programa();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Egresso)) return false;
        Egresso egresso = (Egresso) o;
        return id == egresso.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public Pessoa getPessoa() {
        return relacionamentoPessoa.getSubPapel().getPessoa();
    }

    public String getDescricaoEgressoNivel() {
        return getPessoa().getNmPessoa() + " (" + discente.getGrauAcademico().getDenominacao() + ")";
    }

    public PessoaFisica getPessoaFisica() {
        return (PessoaFisica) relacionamentoPessoa.getSubPapel().getPessoa();
    }

    @Override
    public long getId() {
        return id;
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }

    public RelacionamentoPessoa getRelacionamentoPessoa() {
        return relacionamentoPessoa;
    }

    public void setRelacionamentoPessoa(RelacionamentoPessoa relacionamentoPessoa) {
        this.relacionamentoPessoa = relacionamentoPessoa;
    }

    public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
        return programaInstituicaoEnsino;
    }

    public void setProgramaInstituicaoEnsino(ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
        this.programaInstituicaoEnsino = programaInstituicaoEnsino;
    }

    public Programa getPrograma() {
        return programa;
    }

    public void setPrograma(Programa programa) {
        this.programa = programa;
    }


    @Override
    public Date getDhUltimaAlteracao() {
        return dhUltimaAlteracao;
    }

    @Override
    public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
        this.dhUltimaAlteracao = dhUltimaAlteracao;
    }

    @Override
    public String getDsUsuarioUltimaAlteracao() {
        return dsUsuarioUltimaAlteracao;
    }

    @Override
    public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
        this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
    }

    public List<Producao> getProducoes() {
        return producoes;
    }

    public void setProducoes(List<Producao> producoes) {
        this.producoes = producoes;
    }

    public List<ProjetoPesquisa> getProjetos() {
        return projetos;
    }

    public void setProjetos(List<ProjetoPesquisa> projetos) {
        this.projetos = projetos;
    }

    public List<TrabalhoConclusao> getTrabalhosConclusao() {
        return trabalhosConclusao;
    }

    public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
        this.trabalhosConclusao = trabalhosConclusao;
    }

    public ParticipacoesPessoaPrograma getParticipacoesPessoaPrograma() {
        return participacoesPessoaPrograma;
    }

    public void setParticipacoesPessoaPrograma(ParticipacoesPessoaPrograma participacoesPessoaPrograma) {
        this.participacoesPessoaPrograma = participacoesPessoaPrograma;
    }

    public long getIdAddEgresso() {
        return idAddEgresso;
    }

    public void setIdAddEgresso(long idAddEgresso) {
        this.idAddEgresso = idAddEgresso;
    }

    public int getAno() {  return ano;  }

    public void setAno(int ano) { this.ano = ano; }

    public Discente getDiscente() {
        return discente;
    }

    public void setDiscente(Discente discente) {
        this.discente = discente;
    }

	public Collection<DocenteTurma> getDocentesTurma() {
		return docentesTurma;
	}

	public void setDocentesTurma(Collection<DocenteTurma> docentesTurma) {
		this.docentesTurma = docentesTurma;
	}
	
	public Map<String, String> getMapaDiscentePeriodos() {
		return mapaDiscentePeriodos;
	}

	public void setMapaDiscentePeriodos(Map<String, String> mapaDiscentePeriodos) {this.mapaDiscentePeriodos = mapaDiscentePeriodos;}

    public boolean isComParticipacoes() {return comParticipacoes;}

    public void setComParticipacoes(boolean comParticipacoes) {this.comParticipacoes = comParticipacoes;}

    public Date getDataTitulacao() {return dataTitulacao;}

    public void setDataTitulacao(Date dataTitulacao) {this.dataTitulacao = dataTitulacao;}

    public String getPeriodo(Date inicio, Date fim){
		
		if (inicio.equals(fim))
			return CalendarUtil.formatDate(inicio) + " a ";
		
		return CalendarUtil.formatDate(inicio) + " a " + CalendarUtil.formatDate(fim);
	}
	
	public void setMapaMestradoDoutoradoPeriodos(Map<Long, List<DiscenteSituacaoCurso>> mapaDiscentePeriodos) {
		
		Map<String, String> mapa = new HashMap<>();
		for (Long idGrau : mapaDiscentePeriodos.keySet()){
			
			String periodo = getPeriodo(mapaDiscentePeriodos.get(idGrau).get(0).getData(),
					mapaDiscentePeriodos.get(idGrau).get(mapaDiscentePeriodos.get(idGrau).size()-1).getData());
			
			GrauAcademico grau = new GrauAcademico(idGrau);
			mapa.put(GrauAcademico.getDescricao(idGrau), periodo);
		}
		
		this.mapaDiscentePeriodos = mapa;
	}

    public TrabalhoConclusao getTrabalhoConclusao() {return trabalhoConclusao;}
    public void setTrabalhoConclusao(TrabalhoConclusao trabalhoConclusao) {this.trabalhoConclusao = trabalhoConclusao;}

}