package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.TipoVinculo;

/**
 * Entidade que representa uma atividade de atuação
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="atividade_atuacao", schema="ppg_online")
public class AtividadeAtuacao implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_ATIVIDADE_ATUACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_atividade_atuacao")
	private long id;
	
	/** Representa o tipo de expectativa de atuação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_tp_expectativa_atuacao")
	private TipoExpectativaAtuacao tipoExpectativaAtuacao;
	
	/** Representa o trabalho de conclusão */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_trabalho_conclusao")
	private TrabalhoConclusao trabalhoConclusao;
	
	/** Representa o tipo de entidade de atuação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_tipo_entidade")
	private TipoEntidadeAtuacao tipoEntidadeAtuacao;
	
	/** Indica o tipo de vínculo */
	@Column(name="tp_vinculo")
	private Long tpVinculo;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	
	public String getDsTpVinculo(){
		return TipoVinculo.getDenominacaoById(tpVinculo);
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TrabalhoConclusao getTrabalhoConclusao() {
		return trabalhoConclusao;
	}

	public void setTrabalhoConclusao(TrabalhoConclusao trabalhoConclusao) {
		this.trabalhoConclusao = trabalhoConclusao;
	}

	public Long getTpVinculo() {
		return tpVinculo;
	}

	public void setTpVinculo(Long tpVinculo) {
		this.tpVinculo = tpVinculo;
	}

	public TipoExpectativaAtuacao getTipoExpectativaAtuacao() {
		return tipoExpectativaAtuacao;
	}

	public void setTipoExpectativaAtuacao(TipoExpectativaAtuacao tipoExpectativaAtuacao) {
		this.tipoExpectativaAtuacao = tipoExpectativaAtuacao;
	}

	public TipoEntidadeAtuacao getTipoEntidadeAtuacao() {
		return tipoEntidadeAtuacao;
	}

	public void setTipoEntidadeAtuacao(TipoEntidadeAtuacao tipoEntidadeAtuacao) {
		this.tipoEntidadeAtuacao = tipoEntidadeAtuacao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}
	
}
