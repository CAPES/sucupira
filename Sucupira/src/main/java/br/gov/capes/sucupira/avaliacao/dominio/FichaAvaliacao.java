package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

/**
 * Representa a ficha de avaliação a ser utilizada pelas áreas
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_avaliacao", schema="ppg_avaliacao")
public class FichaAvaliacao implements PersistDBLog, ICloneable<FichaAvaliacao>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_ficha_avaliacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_avaliacao")
	private long id;
	
	/** Indica o nome da ficha de avaliação */
	@Column(name="nm_ficha_avaliacao")
	private String nome;
	
	/** Representa a etapa de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_etapa_avaliacao")
	private EtapaAvaliacao etapa;
	
	/** Representa a modalidade de programa */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_modalidade")
	private ProgramaModalidade modalidade;
	
	/** Representa o grupo de conceito de ficha de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_grupo_conceito_quesito")
	private GrupoConceito grupoConceito;
	
	/** Indica se a ficha de avaliação está ativa */
	@Column(name="in_ativo")
	private boolean ativo;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que representa os quesitos de ficha de avaliação */
	@OneToMany(mappedBy = "ficha")
	private List<QuesitoFichaAvaliacao> quesitos;
	
	/** Transient que representa os quesitos removidos da ficha de avaliação */
	@Transient
	private List<QuesitoFichaAvaliacao> quesitosRemovidos;
	
	public FichaAvaliacao() {
		inicializaDados();
	}
	
	public FichaAvaliacao(long id){
		this.id = id;
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		etapa = new EtapaAvaliacao();
		modalidade = new ProgramaModalidade();
		grupoConceito = new GrupoConceito();
		quesitos = new ArrayList<QuesitoFichaAvaliacao>();
	}
	
	public FichaAvaliacao clone(){
		FichaAvaliacao fichaAvaliacao = CloneUtil.clone(this);
		
		fichaAvaliacao.etapa = CloneUtil.clone(this.etapa);
		fichaAvaliacao.modalidade = CloneUtil.clone(this.modalidade);
		fichaAvaliacao.grupoConceito = CloneUtil.cloneCloneable(this.grupoConceito);
		
		return fichaAvaliacao;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public GrupoConceito getGrupoConceito() {
		return grupoConceito;
	}

	public void setGrupoConceito(GrupoConceito grupoConceito) {
		this.grupoConceito = grupoConceito;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public List<QuesitoFichaAvaliacao> getQuesitos() {
		return quesitos;
	}

	public void setQuesitos(List<QuesitoFichaAvaliacao> quesitos) {
		this.quesitos = quesitos;
	}

	public List<QuesitoFichaAvaliacao> getQuesitosRemovidos() {
		return quesitosRemovidos;
	}

	public void setQuesitosRemovidos(List<QuesitoFichaAvaliacao> quesitosRemovidos) {
		this.quesitosRemovidos = quesitosRemovidos;
	}

}
