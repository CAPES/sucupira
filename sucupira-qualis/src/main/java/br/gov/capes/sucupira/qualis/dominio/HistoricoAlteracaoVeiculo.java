package br.gov.capes.sucupira.qualis.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa o histórico da alterações de títulos de veículos e issns.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="historico_alteracao_veiculo",schema="ppg_qualis")
public class HistoricoAlteracaoVeiculo implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_historico_alteracao_veiculo", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_historico_alteracao_veiculo")
	private long id;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_identificador_veiculo")
	private IdentificadorVeiculo identificador;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_veiculo_publicacao")
	private VeiculoPublicacao veiculo;
	
	@Column(name="cd_identificador_anterior")
	private String identificadorAnterior;
	
	@Column(name="cd_identificador_atual")
	private String identificadorAtual;
	
	@Column(name="ds_titulo_anterior")
	private String tituloAnterior;
	
	@Column(name="ds_titulo_atual")
	private String tituloAtual;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public IdentificadorVeiculo getIdentificador() {
		return identificador;
	}

	public void setIdentificador(IdentificadorVeiculo identificador) {
		this.identificador = identificador;
	}

	public VeiculoPublicacao getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(VeiculoPublicacao veiculo) {
		this.veiculo = veiculo;
	}

	public String getIdentificadorAnterior() {
		return identificadorAnterior;
	}

	public void setIdentificadorAnterior(String identificadorAnterior) {
		this.identificadorAnterior = identificadorAnterior;
	}

	public String getIdentificadorAtual() {
		return identificadorAtual;
	}

	public void setIdentificadorAtual(String identificadorAtual) {
		this.identificadorAtual = identificadorAtual;
	}

	public String getTituloAnterior() {
		return tituloAnterior;
	}

	public void setTituloAnterior(String tituloAnterior) {
		this.tituloAnterior = tituloAnterior;
	}

	public String getTituloAtual() {
		return tituloAtual;
	}

	public void setTituloAtual(String tituloAtual) {
		this.tituloAtual = tituloAtual;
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
	
}