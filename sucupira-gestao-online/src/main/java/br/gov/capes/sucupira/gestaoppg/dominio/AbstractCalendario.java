package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;
import javax.persistence.SequenceGenerator;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;

@MappedSuperclass
public class AbstractCalendario implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_calendario_evento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_calendario_evento")
	protected long id;
	
	/** Representa a denominação de evento */
	@Column(name="ds_calendario")
	protected String denominacao;
	
	/** Representa o evento */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_evento")
	protected Evento evento;
	
	/** Representa a data de exclusão do evento do calendário */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_exclusao")
	protected Date dataExclusao;
	
	/** Representa a data de início de evento */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dt_inicio")
	protected Date dataInicial;
	
	/** Representa a data de fim de evento */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_fim")
	protected Date dataFinal;
	
	/** Indica se o evento publico */
	@Column(name="in_publico")
	protected Boolean publico;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	protected Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	protected String dsUsuarioUltimaAlteracao;

	/** Representa a hora inicio de evento */
	@Transient
	protected Date horaInicial;
	
	/** Representa a hora de fim de evento */
	@Transient
	protected Date horaFinal;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}
	
	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}

	public Evento getEvento() {
		return evento;
	}

	public void setEvento(Evento evento) {
		this.evento = evento;
	}

	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public Boolean getPublico() {
		return publico;
	}

	public void setPublico(Boolean publico) {
		this.publico = publico;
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

	public Date getHoraInicial() {
		return horaInicial;
	}

	public void setHoraInicial(Date horaInicial) {
		this.horaInicial = horaInicial;
	}

	public Date getHoraFinal() {
		return horaFinal;
	}

	public void setHoraFinal(Date horaFinal) {
		this.horaFinal = horaFinal;
	}

	/**
	 * Retorna a descrição referente ao período
	 * 
	 * @return
	 */
	public String getDescricaoPeriodo(){
		return CalendarUtil.format(dataInicial, "dd/MM/yyyy HH:mm") + "hs à " + CalendarUtil.format(dataFinal, "dd/MM/yyyy HH:mm")+"hs";
	}

	public void populaHoraCalendario(){
		
		if(ValidatorUtil.isEmpty(horaInicial))
			horaInicial = (Date) dataInicial.clone();
		
		if(ValidatorUtil.isEmpty(horaFinal))
			horaFinal = (Date) dataFinal.clone();
		
		String horaMinutosSegundosInicio = CalendarUtil.getHoraMinutosSegundos(dataInicial);
		horaInicial = CalendarUtil.setHoraMinutosSegundos(horaInicial, horaMinutosSegundosInicio);
		
		String horaMinutosSegundosFim = CalendarUtil.getHoraMinutosSegundos(dataFinal);
		horaFinal = CalendarUtil.setHoraMinutosSegundos(horaFinal, horaMinutosSegundosFim);

	}
	
}
