package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa uma etapa de avaliação
 * 
 * @author Anelisa Diógenes
 *
 */
@Entity
@Table(name="ETAPA_AVALIACAO", schema = "ppg_avaliacao")
public class EtapaAvaliacao implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_ETAPA_AVALIACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ETAPA_AVALIACAO")
	private long id;
	
	/** Representa o período de avaliação de ficha */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_PERIODO_AVALIACAO")
	private PeriodoAvaliacao periodoAvaliacao;
	
	/** Representa o tipo de avaliação da ficha */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_TP_AVALIACAO")
	private TipoAvaliacao tipoAvaliacao;
	
	/** Representa o tipo de etapa */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_TP_ETAPA")
	private TipoEtapa tipoEtapa;
	
	/** Representa o sub tipo de etapa */
 	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_SUBTP_ETAPA")
	private SubtipoEtapa subtipoEtapa;
	
 	/** Nome da etapa de avaliação */
	@Column(name="NM_ETAPA_AVALIACAO")
	private String nmEtapaAvaliacao;
	
	/** Indica a descrição da etapa de avaliação */
	@Lob
	@Column(name="DS_ETAPA_AVALIACAO",columnDefinition="clob")
	private String descricao;
	
	/** Indica a data de início da etapa de avaliação */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_INICIO")
	private Date dataInicial;
	
	/** Indica a data de fim da etapa de avaliação */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM")
	private Date dataFinal;
	
	/** Associação da nota */
	@Column(name="IN_NOTA_ASSOCIADA")
	private boolean notaAssociada;
	
	/** Usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	/**
	 * Construtor
	 */
	public EtapaAvaliacao (){
		periodoAvaliacao = new PeriodoAvaliacao();
		tipoAvaliacao = new TipoAvaliacao();
		tipoEtapa = new TipoEtapa();
		subtipoEtapa = new SubtipoEtapa();
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		periodoAvaliacao = new PeriodoAvaliacao();
		tipoAvaliacao = new TipoAvaliacao();
		tipoEtapa = new TipoEtapa();
		subtipoEtapa = new SubtipoEtapa();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}

	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}

	public SubtipoEtapa getSubtipoEtapa() {
		return subtipoEtapa;
	}

	public void setSubtipoEtapa(SubtipoEtapa subtipoEtapa) {
		this.subtipoEtapa = subtipoEtapa;
	}

	public String getNmEtapaAvaliacao() {
		return nmEtapaAvaliacao;
	}

	public void setNmEtapaAvaliacao(String nmEtapaAvaliacao) {
		this.nmEtapaAvaliacao = nmEtapaAvaliacao;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public boolean isNotaAssociada() {
		return notaAssociada;
	}

	public void setNotaAssociada(boolean notaAssociada) {
		this.notaAssociada = notaAssociada;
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

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof EtapaAvaliacao){
			if(this.getId() != 0)
				return ((EtapaAvaliacao)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}

}
