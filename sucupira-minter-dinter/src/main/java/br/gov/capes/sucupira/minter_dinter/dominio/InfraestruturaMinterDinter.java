package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * 
 * Entidade responsável por guardar informações sobre a infraestrutura de um programa minter dinter
 * @author Rafael Amorim
 *
 */
@Entity
@Table(schema="ppg_minter_dinter", name="infraestrutura_minter_dinter")
public class InfraestruturaMinterDinter implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_INFRAESTRUTURA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_infraestrutura_minter_dint")
	private long id;
	
	/** Guarda informações sobre os laboratórios */
	@Column(name="tx_laboratorio")
	private String laboratorios;
	
	/** Guarda informações sobre a biblioteca */
	@Column(name="tx_biblioteca")
	private String biblioteca;
	
	/** Indica se a ies receptora tem acesso ao portal de periódicos */
	@Column(name="in_ies_receptora_acesso_period")
	private boolean iesReceptoraAcessoPeriodicos;
	
	/** Guarda informações de outros recursos do projeto minter dinter */
	@Column(name="tx_outro_recurso")
	private String outros;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getLaboratorios() {
		return laboratorios;
	}

	public void setLaboratorios(String laboratorios) {
		this.laboratorios = laboratorios;
	}

	public String getBiblioteca() {
		return biblioteca;
	}

	public void setBiblioteca(String biblioteca) {
		this.biblioteca = biblioteca;
	}
	
	public boolean isIesReceptoraAcessoPeriodicos() {
		return iesReceptoraAcessoPeriodicos;
	}

	public void setIesReceptoraAcessoPeriodicos(boolean iesReceptoraAcessoPeriodicos) {
		this.iesReceptoraAcessoPeriodicos = iesReceptoraAcessoPeriodicos;
	}

	public String getOutros() {
		return outros;
	}

	public void setOutros(String outros) {
		this.outros = outros;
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
