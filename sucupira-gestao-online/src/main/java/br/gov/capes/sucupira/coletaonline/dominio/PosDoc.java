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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Representa as informações dos pos-doc.
 * Representa um subconjunto de pessoa.
 * É uma associação de relacionamento de pessoa física com o programa instituição ensino definida por um período.
 */
@Entity
@Table(name="POS_DOC", schema="PPG_ONLINE")
public class PosDoc implements PersistDBLog, IPessoaCategoriaMembro {

    /**
     * Identificador único da entidade Pós-Doc.
     */
    @Id
    @SequenceGenerator(name="seqGenerator", sequenceName="PPG_ONLINE.SQ_POS_DOC", allocationSize=1)
    @GeneratedValue(strategy=GenerationType.SEQUENCE, generator="seqGenerator")
    @Column(name="ID_POS_DOC", nullable=false)
    private long id;

    /**
     * Indica se o Pós-Doc é vinculado a alguma Instituição de Ensino de Origem e se sim, qual é essa {@link InstituicaoEnsino}.
     */
    @ManyToOne
    @JoinColumn(name="ID_INSTITUICAO_ENSINO_ORIGEM")
    private InstituicaoEnsino instituicaoEnsinoOrigem;

    /**
     * Representa a associação entre o Pós-Doc e a entidade {@link Programa}.
     */
    @ManyToOne
    @JoinColumn(name="ID_RELACIONAMENTO", nullable=false)
    private RelacionamentoPessoa relacionamentoPessoa;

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

    @Transient
    private List<PosDocVinculo> vinculos;
    
    @Transient
    private PosDocVinculo vinculoAtual;
    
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

    @Transient
    private List<ProjetoPesquisa> projetos;

    @Transient
    private List<Producao> producoes;

    @Transient
    private List<TrabalhoConclusao> trabalhosConclusao;

    @Transient
    private ParticipacoesPessoaPrograma participacoesPessoaPrograma;
    
	/** Transient que representa uma coleção de Docentes vinculados a turma */
	@Transient
	private Collection<DocenteTurma> docentesTurma;
	
	/** Mapa que armazena os períodos de Mestrado e Doutorado do PosDoc no programa */
	@Transient
	private Map<String, String> mapaDiscentePeriodos;

    @Transient
    private long idAddPosDoc;
    
    @Transient
    private long idGrauAcademico;

    public PosDoc (long id) {
        this.id = id;
    }

    public PosDoc() {
        instituicaoEnsinoOrigem = new InstituicaoEnsino();
        relacionamentoPessoa = new RelacionamentoPessoa();
        relacionamentoPessoa.setSuperPapel(new PapelPessoa());
        relacionamentoPessoa.getSuperPapel().setPessoa(new PessoaJuridica());
        relacionamentoPessoa.setSubPapel(new PapelPessoa());
        relacionamentoPessoa.getSubPapel().setPessoa(new PessoaFisica());
        programaInstituicaoEnsino = new ProgramaInstituicaoEnsino();
        programa = new Programa();
        mapaDiscentePeriodos = new HashMap<String, String>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PosDoc)) return false;
        PosDoc posDoc = (PosDoc) o;
        return id == posDoc.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public Pessoa getPessoa() {
        return relacionamentoPessoa.getSubPapel().getPessoa();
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

    public InstituicaoEnsino getInstituicaoEnsinoOrigem() {
        return instituicaoEnsinoOrigem;
    }

    public void setInstituicaoEnsinoOrigem(InstituicaoEnsino instituicaoEnsinoOrigem) {
        this.instituicaoEnsinoOrigem = instituicaoEnsinoOrigem;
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

    public long getIdAddPosDoc() {
        return idAddPosDoc;
    }

    public void setIdAddPosDoc(long idAddPosDoc) {
        this.idAddPosDoc = idAddPosDoc;
    }

	public Collection<DocenteTurma> getDocentesTurma() {
		return docentesTurma;
	}

	public void setDocentesTurma(Collection<DocenteTurma> docentesTurma) {
		this.docentesTurma = docentesTurma;
	}

	public String getPeriodo(Date inicio, Date fim){
		
		return CalendarUtil.formatDate(inicio) + " a " + CalendarUtil.formatDate(fim);
	}

	public Map<String, String> getMapaDiscentePeriodos() {
		return mapaDiscentePeriodos;
	}

	public void setMapaDiscentePeriodos(Map<String, String> mapaDiscentePeriodos) {
		this.mapaDiscentePeriodos = mapaDiscentePeriodos;
	}
	
	public List<PosDocVinculo> getVinculos() {
		return vinculos;
	}

	public void setVinculos(List<PosDocVinculo> vinculos) {
		this.vinculos = vinculos;
	}

	public PosDocVinculo getVinculoAtual() {
		return vinculoAtual;
	}

	public void setVinculoAtual(PosDocVinculo vinculoAtual) {
		this.vinculoAtual = vinculoAtual;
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

	public boolean isVinculado() {
        if (ValidatorUtil.isEmpty(getVinculoAtual().getDataFim()) || CalendarUtil.isContidoPeriodo(new Date(), getVinculoAtual().getDataInicio(), getVinculoAtual().getDataFim()))
            return true;
        return false;
    }

	public long getIdGrauAcademico() {
		return idGrauAcademico;
	}

	public void setIdGrauAcademico(long idGrauAcademico) {
		this.idGrauAcademico = idGrauAcademico;
	}
	
	
	
}