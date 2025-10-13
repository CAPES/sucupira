package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o tipo da agência formento
 * 
 * @author Daniel Cunha
 *
 */

@Entity
@Table(name="TIPO_AGENCIA_FOMENTO",schema="PPG_GESTAO")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoAgenciaFomento implements PersistDBLog {
	
	
	public static final long  ORGAO_FEDERAL = 1;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_tipo_agencia_fomento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TIPO_AGENCIA_FOMENTO")
	private long id;
	
	/** Indica o nome do tipo da agência de fomento */
	@Column(name="NM_TIPO_AGENCIA_FOMENTO")
	private String nomeTipoAgenciaFomento;
	
	/** Indica se agência está ativa */
	@Column(name="IN_ATIVO")
	private boolean ativo;
	
	/** Indica se agência é estrangeira */
	@Column(name="IN_ESTRANGEIRO")
	private boolean estrangeiro;
	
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

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	public boolean isEstrangeiro() {
		return estrangeiro;
	}

	public void setEstrangeiro(boolean estrangeiro) {
		this.estrangeiro = estrangeiro;
	}

	public String getNomeTipoAgenciaFomento() {
		return nomeTipoAgenciaFomento;
	}

	public void setNomeTipoAgenciaFomento(String nomeTipoAgenciaFomento) {
		this.nomeTipoAgenciaFomento = nomeTipoAgenciaFomento;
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
