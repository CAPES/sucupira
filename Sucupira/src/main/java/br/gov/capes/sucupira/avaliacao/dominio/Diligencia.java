package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Representa uma diligência, ou seja, uma solicitação de correção de alguma pendência
 * presente na ficha de avaliação durante alguma etapa da avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="diligencia", schema="ppg_avaliacao")
public class Diligencia implements PersistDBLog, ICloneable<Diligencia>{

	private static final long serialVersionUID = -1115085574609090552L;

	public static final long EM_PROCESSO_DILIGENCIA = 1;
	public static final String EM_PROCESSO_DILIGENCIA_DESC = "EM PROCESSO DE DILIGÊNCIA";
	public static final long DILIGENCIA_RESPONDIDA_HOMOLOGADA = 2;
	public static final String DILIGENCIA_RESPONDIDA_HOMOLOGADA_DESC = "DILIGÊNCIA RESPONDIDA - HOMOLOGADA";
	public static final long DILIGENCIA_RESPONDIDA_RECUSADA = 3;
	public static final String DILIGENCIA_RESPONDIDA_RECUSADA_DESC = "DILIGÊNCIA RESPONDIDA - RECUSADA";
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_diligencia", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_diligencia")
	private long id;
	
	/** Número da diligência */
	@Column(name="nr_diligencia")
	private long numero;
	
	/** Representa o ano da diligência */
	@Column(name="an_diligencia")
	private long ano;
	
	/** Representa o tipo de etapa de diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_etapa")
	private TipoEtapa tipoEtapa;
	
	/** Representa o subtipo de etapa de diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_subtp_etapa")
	private SubtipoEtapa subtipoEtapa;
	
	/** Representa a ficha de avaliação preenchida */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao_preenchida")
	private FichaAvaliacaoPreenchida fichaAvalPreenchida;
	
	/** Justificativa da diligência */
	@Lob
	@Column(name="ds_diligencia", columnDefinition="CLOB")
	private String justificativa;
	
	/** Indica o status da diligência */
	@Column(name="st_diligencia")
	private long statusDiligencia;
	
	/** Data de cadastro da diligência */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	/**
	 * Método responsável por incializar os dados
	 */
	public void inicializarDados(){
		setTipoEtapa(new TipoEtapa());
		setSubtipoEtapa(new SubtipoEtapa());
		setFichaAvalPreenchida(new FichaAvaliacaoPreenchida());
		getFichaAvalPreenchida().inicializaDados();
	}
	
	public Diligencia clone(){
		Diligencia diligencia = CloneUtil.clone(this);
		
		diligencia.tipoEtapa = CloneUtil.clone(this.tipoEtapa);
		diligencia.fichaAvalPreenchida = CloneUtil.clone(this.fichaAvalPreenchida);
		
		return diligencia;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}
	
	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}

	public long getNumeroDiligencia() {
		return numero;
	}

	public void setNumeroDiligencia(long numeroDiligencia) {
		this.numero = numeroDiligencia;
	}

	public long getAnoDiligencia() {
		return ano;
	}

	public void setAnoDiligencia(long anoDiligencia) {
		this.ano = anoDiligencia;
	}

	public String getNumeroAno(){
		return numero + "/" + ano;
	}
	
	public FichaAvaliacaoPreenchida getFichaAvalPreenchida() {
		return fichaAvalPreenchida;
	}

	public void setFichaAvalPreenchida(FichaAvaliacaoPreenchida fichaAvalPreenchida) {
		this.fichaAvalPreenchida = fichaAvalPreenchida;
	}

	public long getStatusDiligencia() {
		return statusDiligencia;
	}

	public void setStatusDiligencia(long statusDiligencia) {
		this.statusDiligencia = statusDiligencia;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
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
	
	public boolean isEmProcessoDiligencia(){
		return statusDiligencia == EM_PROCESSO_DILIGENCIA;
	}
	
	public boolean isDiligenciaFinalizada(){
		return statusDiligencia == DILIGENCIA_RESPONDIDA_HOMOLOGADA || statusDiligencia == DILIGENCIA_RESPONDIDA_RECUSADA;
	}
	
	public boolean isDiligenciaHomologada(){
		return statusDiligencia == DILIGENCIA_RESPONDIDA_HOMOLOGADA;
	}
	
	public boolean isDiligenciaRecusada(){
		return statusDiligencia == DILIGENCIA_RESPONDIDA_RECUSADA;
	}
	
	/**
	 * Recupera o status da diligência 
	 * 
	 * @return
	 */
	public String getNomeStatus(){
		if (isEmProcessoDiligencia())
			return EM_PROCESSO_DILIGENCIA_DESC;
		else if (isDiligenciaHomologada())
			return DILIGENCIA_RESPONDIDA_HOMOLOGADA_DESC;
		else if (isDiligenciaRecusada())
			return DILIGENCIA_RESPONDIDA_RECUSADA_DESC;
		else
			return "NÃO INFORMADO";
	}
	
	public boolean isDiligenciaCTC(){
		return tipoEtapa.getId() == TipoEtapa.HOMOLOGACAO_CTC;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof Diligencia){
			if(this.getId() != 0)
				return ((Diligencia)obj).getId() == this.getId();
		}
		return false;
	}

	public SubtipoEtapa getSubtipoEtapa() {
		return subtipoEtapa;
	}

	public void setSubtipoEtapa(SubtipoEtapa subtipoEtapa) {
		this.subtipoEtapa = subtipoEtapa;
	}
}