package br.gov.capes.sucupira.gestaoppg.dominio;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CalendarioEventoAdapter;


/**
 * Entidade que representa os dados de calendário de evento
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="calendario_evento",schema="ppg_gestao")
public class CalendarioEvento extends AbstractCalendario implements CalendarioEventoAdapter{
	
	/** Representa a data de fim de homologação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim_homologacao")
	private Date dataFinalHomologacao;

	/** Representa o ano base do evento */
	@Column(name="an_base")
	private Integer anoBase;
	
	/** Representa a hora referente de homologação */
	@Transient
	private Date horaHomologacao;
	
	public CalendarioEvento(){
		
	}
	
	public CalendarioEvento(long id){
		this.id = id;
	}

	public Integer getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(Integer anoBase) {
		this.anoBase = anoBase;
	}

	public String getDataInicialDesc(){
		return CalendarUtil.format(dataInicial, "dd/MM/yyyy HH:mm");
	}

	public String getDataFinalDesc(){
		return CalendarUtil.format(dataFinal, "dd/MM/yyyy HH:mm");
	}
	
	public String getDataHomologDesc(){
		if(dataFinalHomologacao == null)
			return "-";
		return CalendarUtil.format(dataFinalHomologacao, "dd/MM/yyyy HH:mm");
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof CalendarioEvento){
			if(this.getId() != 0)
				return ((CalendarioEvento)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public void populaHoraCalendario(){
		
		super.populaHoraCalendario();
		
		if(evento.isColetaInformacao() && dataFinalHomologacao != null){
			if(ValidatorUtil.isEmpty(horaHomologacao))
				horaHomologacao = (Date) dataFinalHomologacao.clone();
			
			String horaMinutosHomolog = CalendarUtil.getHoraMinutosSegundos(dataFinalHomologacao);
			horaHomologacao = CalendarUtil.setHoraMinutosSegundos(horaHomologacao, horaMinutosHomolog);
		}
	}

	public Date getDataFinalHomologacao() {
		return dataFinalHomologacao;
	}

	public void setDataFinalHomologacao(Date dataFinalHomologacao) {
		this.dataFinalHomologacao = dataFinalHomologacao;
	}

	public Date getHoraHomologacao() {
		return horaHomologacao;
	}

	public void setHoraHomologacao(Date horaHomologacao) {
		this.horaHomologacao = horaHomologacao;
	}

}
