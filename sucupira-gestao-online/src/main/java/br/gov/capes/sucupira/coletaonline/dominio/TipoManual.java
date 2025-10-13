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
 * Entidade que representa um tipo de manual
 * 
 * @author Rafael Amorim
 *
 */

@Entity
@Table(name="tipo_manual", schema="ppg_online")
public class TipoManual implements PersistDBLog{

	public static final long MANUAL_COLETA = 1;
	public static final long MANUAL_APCN = 2;
	public static final long MANUAL_OUTROS = 3;
	public static final long BOLETIM = 4;
	public static final long OFICIO = 5;
	public static final long PORTARIA = 6;
	public static final long TUTORIAL = 7;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_online.sq_tipo_manual", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tipo_manual")
	private long id;
	
	/** Atributo que descreve o tipo de manual */
	@Column(name="nm_tipo_manual")
	private String nome;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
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
