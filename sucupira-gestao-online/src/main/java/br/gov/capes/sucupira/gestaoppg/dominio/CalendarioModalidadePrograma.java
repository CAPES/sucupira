package br.gov.capes.sucupira.gestaoppg.dominio;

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

import br.gov.capes.comum.ppg_gestao.adapter.dominio.CalendarioModalidadeProgramaAdapter;

/**
 * Representa a associação entre o calendário e a modalidade do programa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="calendario_modalidade_programa", schema="ppg_gestao")
public class CalendarioModalidadePrograma implements CalendarioModalidadeProgramaAdapter{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_calendario_modalidade_progr", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_calendario_modalidade_progr")
	private long id;
	
	/** Representa a modalidade do programa */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_modalidade")
	private ProgramaModalidade modalidade;
	
	/** Representa o calendário de evento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_calendario_evento")
	private CalendarioEvento calendario;
	
	/** Representa o usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		modalidade = new ProgramaModalidade();
		calendario = new CalendarioEvento();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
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

	public String getDescricao(){
		return this.calendario.getEvento().getDenominacao() + " (" + this.getModalidade().getNome() + ")";
	}
}
