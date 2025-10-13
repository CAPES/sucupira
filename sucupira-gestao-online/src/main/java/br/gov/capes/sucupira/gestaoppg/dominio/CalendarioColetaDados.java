package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Collection;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.Check;

@Entity
@Table(name="calendario_evento",schema="ppg_gestao")
@Check(constraints="id_evento = "+Evento.COLETA_INFORMACAO)
public class CalendarioColetaDados extends AbstractCalendario{

	public CalendarioColetaDados() {
		setEvento(new Evento(Evento.COLETA_INFORMACAO));
	}
	
	public CalendarioColetaDados(long id) {
		this();
		this.id = id;
	}
	
	/** Representa o ano base do evento */
	@Column(name="an_base")
	private Integer anoBase;
	
	/** Indica a associação da clientela e os programas */
	@OneToMany(mappedBy = "calendario", fetch= FetchType.LAZY)
	private Collection<ClientelaPrograma> listaClientelaPrograma;

	public Integer getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(Integer anoBase) {
		this.anoBase = anoBase;
	}
	
	@Override
	public void setEvento(Evento evento){
		if(evento == null || evento.getId() != Evento.COLETA_INFORMACAO){
			throw new IllegalArgumentException("O calendário de coleta de dados só aceita o evento do tipo COLETA_INFORMACAO");
		}
		this.evento = evento;
	}

	public Collection<ClientelaPrograma> getListaClientelaPrograma() {
		return listaClientelaPrograma;
	}

	public void setListaClientelaPrograma(Collection<ClientelaPrograma> listaClientelaPrograma) {
		this.listaClientelaPrograma = listaClientelaPrograma;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof CalendarioColetaDados){
			return ((CalendarioColetaDados)obj).getId() == this.getId();
		}
		return false;
	}

}
