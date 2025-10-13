package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.sucupira.coletaonline.dominio.DocumentoMetadado;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDetalhe;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;



/**
 * Representa uma ficha de avaliação de um programa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_avaliacao_programa", schema="ppg_avaliacao")
public class FichaAvaliacaoPrograma extends AbstractFichaAvaliacao{
	
	/** Identificador do programa da ficha de avaliação */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_ficha_avaliacao_proposta", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_avaliacao_programa")
	private long id;
	
	/** Representa o programa avaliado */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Indica a data de reunião */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_reuniao")
	private Date dataReuniao;
	
	/** Representa a data de homologação de ficha de avaliação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_recomendacao")
	private Date dataHomologacao;
	
	/** Representa a data de homologação de ficha de reconsideração da avaliação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_recomendacao_recon")
	private Date dataHomologacaoReconsideracao;
	
	@Column(name="in_desmembramento_curso")
	private boolean desmembramentoCurso;
	
	@Column(name="in_desmembramento_curso_recon")
	private boolean desmembramentoCursoReconsideracao;
	
	@Column(name="in_desmembra_curso_ctc")
	private boolean desmembramentoCursoCtc;
	
	@Column(name="in_desmembra_curso_recon_ctc")
	private boolean desmembramentoCursoReconsideracaoCtc;
	
	@Transient
	private AvaliacaoPrograma avaliacaoPrograma;
	
	@Transient
	private List<DocumentacaoDetalhe> documentacaoAvaliacao;
	
	@Transient
	private List<DocumentoMetadado> documentosAnexados;
	
	@Transient
	private Map<CalendarioEvento, Long> envios;
	
	@Transient
	private List<RecursoAvaliacaoPrograma> recursos;
	
	@Transient
	private Long vlNotaMestradoCtc;
	
	@Transient
	private Long vlNotaRecurso;
	
	@Transient
	private long vlNotaCtc;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		preenchimentoFicha = new FichaAvaliacaoPreenchida();
		programa = new Programa();
		avaliacaoPrograma = new AvaliacaoPrograma();
		documentacaoAvaliacao = new ArrayList<DocumentacaoDetalhe>();
		documentosAnexados = new ArrayList<DocumentoMetadado>();
		envios = new HashMap<CalendarioEvento, Long>();
	}
	
	@Override
	public Long getTipoAvaliacao() {
		return TipoAvaliacao.AVALIACAO_DE_PROGRAMAS;
	}
	
	@Override
	public String getInstituicaoEnsino() {
		if (programa != null && programa.getIesPrincipal() != null)
			return programa.getIesPrincipal().getNomeSigla();
		else
			return "";
	}

	@Override
	public String getNomePrograma() {
		if (programa != null)
			return programa.getDescricao();
		return "";
	}

	@Override
	public String getModalidade() {
		if (programa != null && programa.getModalidade() != null)
			return programa.getModalidade().getNome();
		return "";
	}

	@Override
	public String getAreaAvaliacao() {
		if (programa != null && programa.getAreaConhecimento() != null)
			return programa.getAreaConhecimento().getAreaAvaliacao().getNome();
		return "";
	}
	
	@Override
	public String getSituacaoEntidade() {
		if (avaliacaoPrograma != null && avaliacaoPrograma.getSituacao() != null)
			return avaliacaoPrograma.getSituacao().getTipo().getDescricao();
		return "";
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	@Override
	public String getNumeroAno() {
		return "";
	}

	public Date getDataReuniao() {
		return dataReuniao;
	}

	public void setDataReuniao(Date dataReuniao) {
		this.dataReuniao = dataReuniao;
	}

	public Date getDataHomologacao() {
		return dataHomologacao;
	}

	public void setDataHomologacao(Date dataHomologacao) {
		this.dataHomologacao = dataHomologacao;
	}

	public Date getDataHomologacaoReconsideracao() {
		return dataHomologacaoReconsideracao;
	}

	public void setDataHomologacaoReconsideracao(Date dataHomologacaoReconsideracao) {
		this.dataHomologacaoReconsideracao = dataHomologacaoReconsideracao;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}
	
	public Programa getPrograma() {
		return programa;
	}

	public AvaliacaoPrograma getAvaliacaoPrograma() {
		return avaliacaoPrograma;
	}

	public void setAvaliacaoPrograma(AvaliacaoPrograma avaliacaoPrograma) {
		this.avaliacaoPrograma = avaliacaoPrograma;
	}

	public List<DocumentacaoDetalhe> getDocumentacaoAvaliacao() {
		return documentacaoAvaliacao;
	}

	public void setDocumentacaoAvaliacao(
			List<DocumentacaoDetalhe> documentacaoAvaliacao) {
		this.documentacaoAvaliacao = documentacaoAvaliacao;
	}

	public Map<CalendarioEvento, Long> getEnvios() {
		return envios;
	}

	public void setEnvios(Map<CalendarioEvento, Long> envios) {
		this.envios = envios;
	}

	public boolean isDesmembramentoCurso() {
		return desmembramentoCurso;
	}

	public void setDesmembramentoCurso(boolean desmembramentoCurso) {
		this.desmembramentoCurso = desmembramentoCurso;
	}

	public boolean isDesmembramentoCursoReconsideracao() {
		return desmembramentoCursoReconsideracao;
	}

	public void setDesmembramentoCursoReconsideracao(
			boolean desmembramentoCursoReconsideracao) {
		this.desmembramentoCursoReconsideracao = desmembramentoCursoReconsideracao;
	}

	public boolean isDesmembramentoCursoCtc() {
		return desmembramentoCursoCtc;
	}

	public void setDesmembramentoCursoCtc(boolean desmembramentoCursoCtc) {
		this.desmembramentoCursoCtc = desmembramentoCursoCtc;
	}

	public boolean isDesmembramentoCursoReconsideracaoCtc() {
		return desmembramentoCursoReconsideracaoCtc;
	}

	public void setDesmembramentoCursoReconsideracaoCtc(
			boolean desmembramentoCursoReconsideracaoCtc) {
		this.desmembramentoCursoReconsideracaoCtc = desmembramentoCursoReconsideracaoCtc;
	}
	
	@Override
	public int hashCode() {
		return (int)(this.id ^ (this.id >>> 32));
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof FichaAvaliacaoPrograma){
			return this.getId() != 0 && ((FichaAvaliacaoPrograma) obj).getId() == getId();
		}
		return false;
	}

	public List<DocumentoMetadado> getDocumentosAnexados() {
		return documentosAnexados;
	}

	public void setDocumentosAnexados(List<DocumentoMetadado> documentosAnexados) {
		this.documentosAnexados = documentosAnexados;
	}

	public List<RecursoAvaliacaoPrograma> getRecursos() {
		return recursos;
	}

	public void setRecursos(List<RecursoAvaliacaoPrograma> recursos) {
		this.recursos = recursos;
	}

	public Long getVlNotaMestradoCtc() {
		return vlNotaMestradoCtc;
	}

	public void setVlNotaMestradoCtc(Long vlNotaMestradoCtc) {
		this.vlNotaMestradoCtc = vlNotaMestradoCtc;
	}

	public Long getVlNotaRecurso() {
		return vlNotaRecurso;
	}

	public void setVlNotaRecurso(Long vlNotaRecurso) {
		this.vlNotaRecurso = vlNotaRecurso;
	}

	public long getVlNotaCtc() {
		return vlNotaCtc;
	}

	public void setVlNotaCtc(long vlNotaCtc) {
		this.vlNotaCtc = vlNotaCtc;
	}

	

	

	

}