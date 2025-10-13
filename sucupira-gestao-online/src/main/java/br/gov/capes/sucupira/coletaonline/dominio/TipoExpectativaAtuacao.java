package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o tipo da expectativa da atuação
 * 
 * @author Rafael Santos
 *
 */
@Entity
@Table(name="tp_expectativa_atuacao", schema="ppg_online")
public class TipoExpectativaAtuacao implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_tp_expectativa_atuacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tp_expectativa_atuacao")
	private long id;
	
	/** Representa a denominação da expectativa de atuação */
	@Column(name="nm_expectativa_atuacao")
	private String nmExpectativaAtuacao;
	
	/** Indica o início da atuação */
	@Column(name="dh_inicio")
	private Date dhInicio;
	
	/** Indica o fim da atuação */
	@Column(name="dh_fim")	
	private Date dhFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmExpectativaAtuacao() {
		return nmExpectativaAtuacao;
	}

	public void setNmExpectativaAtuacao(String nmExpectativaAtuacao) {
		this.nmExpectativaAtuacao = nmExpectativaAtuacao;
	}

	public Date getDhInicio() {
		return dhInicio;
	}

	public void setDhInicio(Date dhInicio) {
		this.dhInicio = dhInicio;
	}

	public Date getDhFim() {
		return dhFim;
	}

	public void setDhFim(Date dhFim) {
		this.dhFim = dhFim;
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
