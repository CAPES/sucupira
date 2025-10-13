package br.gov.capes.sucupira.pcn.dominio;

import java.util.List;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Check;

import br.gov.capes.sucupira.gestaoppg.dominio.AbstractCalendario;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioModalidadePrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

@Entity
@Table(name="calendario_evento",schema="ppg_gestao")
@Check(constraints="id_evento IN ("+Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO+", "+Evento.PROPOSTA_CURSOS_NOVOS_PROFISSIONAL+")")
public class CalendarioCursosNovos extends AbstractCalendario {

	/** Representa uma coleção de associações de calendário com modalidades */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="calendario")
	private List<CalendarioModalidadePrograma> calendarioModalidadesPrograma;
	
	@Transient
	private List<ProgramaModalidade> modalidades;

	public List<ProgramaModalidade> getModalidades() {
		return modalidades;
	}

	public void setModalidades(List<ProgramaModalidade> modalidades) {
		this.modalidades = modalidades;
	}

	public List<CalendarioModalidadePrograma> getCalendarioModalidadesPrograma() {
		return calendarioModalidadesPrograma;
	}

	public void setCalendarioModalidadesPrograma(
			List<CalendarioModalidadePrograma> calendarioModalidadesPrograma) {
		this.calendarioModalidadesPrograma = calendarioModalidadesPrograma;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof CalendarioCursosNovos){
			if(this.getId() != 0)
				return this.id == ((CalendarioCursosNovos) obj).id;
		}
		
		return false;
	}
}
