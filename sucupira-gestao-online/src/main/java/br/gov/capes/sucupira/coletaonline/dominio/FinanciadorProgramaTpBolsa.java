package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que relaciona financiador do programa e tipo de financiamento
 * 
 * @author Jusabe Samuel
 *
 */
public class FinanciadorProgramaTpBolsa implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@Column(name="ID_PROGRAMA_TP_BOLSA")
	private long id;
	
	/** Representa o programa financiador */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_PROGRAMA_AGENCIA_FOMENTO", referencedColumnName="id_programa_financiador")
	private ProgramaFinanciador programaFinanciador;
	
	/** Identificador do tipo de financimento */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_TIPO_FINANCIAMENTO")
	private TipoFinanciamento tipoFinanciamento;
	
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

	public ProgramaFinanciador getProgramaFinanciador() {
		return programaFinanciador;
	}

	public void setProgramaFinanciador(ProgramaFinanciador programaFinanciador) {
		this.programaFinanciador = programaFinanciador;
	}

	public TipoFinanciamento getTipoFinanciamento() {
		return tipoFinanciamento;
	}

	public void setTipoFinanciamento(TipoFinanciamento tipoFinanciamento) {
		this.tipoFinanciamento = tipoFinanciamento;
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
