package br.gov.capes.sucupira.ppgcoleta.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;

/**
 * Entidade que relaciona as regras de verificação com o calendário evento
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="regra_calendario", schema="ppg_coleta")
public class RegraCalendario implements PersistDBLog{
	
	/** Constantes que indicam os parâmetros do programa e calendário */
	public final static String PARAMETRO_PROGRAMA = "@idPrograma";
	public final static String PARAMETRO_CALENDARIO = "@idCalendario";
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_regra_calendario", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_regra_calendario")
	private long id;
	
	/** Representa o calendário de evento */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_CALENDARIO_EVENTO")
	private CalendarioEvento calendarioEvento;
	
	/** Representa a regra de verificação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_REGRA_VERIFICACAO")
	private RegraVerificacao regraVerificacao;
	
	/** Indica se está ativo */
	@Column(name = "IN_ATIVO")
	private boolean inAtivo;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public CalendarioEvento getCalendarioEvento() {
		return calendarioEvento;
	}

	public void setCalendarioEvento(CalendarioEvento calendarioEvento) {
		this.calendarioEvento = calendarioEvento;
	}

	public RegraVerificacao getRegraVerificacao() {
		return regraVerificacao;
	}

	public void setRegraVerificacao(RegraVerificacao regraVerificacao) {
		this.regraVerificacao = regraVerificacao;
	}

	public boolean isInAtivo() {
		return inAtivo;
	}

	public void setInAtivo(boolean inAtivo) {
		this.inAtivo = inAtivo;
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
