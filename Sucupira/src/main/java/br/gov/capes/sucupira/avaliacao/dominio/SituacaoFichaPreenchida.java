package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * Representa a situação do preenchimento de uma ficha de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="situacao_ficha_preenchida", schema="ppg_avaliacao")
public class SituacaoFichaPreenchida implements PersistDBLog, ICloneable<SituacaoFichaPreenchida>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_situacao_ficha_preenchida", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_situacao_ficha_preenchida")
	private long id;
	
	/** Representa o preenchimento de uma finha de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao_preenchida")
	private FichaAvaliacaoPreenchida preenchimentoFicha;
	
	/** Representa o consultor de ficha de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa consultor;
	
	/** Representa o tipo de ficha */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_situacao_ficha_preench")
	private TipoSituacaoFichaPreenchida tipo;
	
	/** Indica a data atual da ficha */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_situacao_ficha_preenchida")
	private Date dataSituacao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Column(name="NR_IP")
	private String ip;

	public SituacaoFichaPreenchida clone(){
		SituacaoFichaPreenchida situacao = CloneUtil.clone(this);
		
		situacao.consultor = CloneUtil.cloneCloneable(this.consultor);
		situacao.tipo = CloneUtil.clone(this.tipo);
		situacao.preenchimentoFicha = CloneUtil.clone(this.preenchimentoFicha);
		
		return situacao;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaAvaliacaoPreenchida getPreenchimentoFicha() {
		return preenchimentoFicha;
	}

	public void setPreenchimentoFicha(FichaAvaliacaoPreenchida preenchimentoFicha) {
		this.preenchimentoFicha = preenchimentoFicha;
	}

	public RelacionamentoPessoa getConsultor() {
		return consultor;
	}

	public void setConsultor(RelacionamentoPessoa consultor) {
		this.consultor = consultor;
	}

	public TipoSituacaoFichaPreenchida getTipo() {
		return tipo;
	}

	public void setTipo(TipoSituacaoFichaPreenchida tipo) {
		this.tipo = tipo;
	}

	public Date getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(Date dataSituacao) {
		this.dataSituacao = dataSituacao;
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

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}
	
}