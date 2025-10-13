package br.gov.capes.sucupira.avaliacao.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
/**
 * Entidade que representa o tipo e o subtipo da etapa
 * 
 * @author Anelisa Diógenes
 *
 */
@Entity
@Table(name="TP_SUBTP_ETAPA", schema = "ppg_avaliacao")
public class TipoSubtipoEtapa{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_TP_SUBTP_ETAPA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TP_SUBTP_ETAPA")
	private long id;
	
	/** Representa o tipo de etapa */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_TP_ETAPA")
	private TipoEtapa tipoEtapa;
	
	/** Representa o subtipo da etapa */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_SUBTP_ETAPA")
	private SubtipoEtapa subtipoEtapa;

	/**
	 * Construtor
	 */
	public TipoSubtipoEtapa () {
		tipoEtapa = new TipoEtapa();
		subtipoEtapa = new SubtipoEtapa();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SubtipoEtapa getSubtipoEtapa() {
		return subtipoEtapa;
	}

	public void setSubtipoEtapa(SubtipoEtapa subtipoEtapa) {
		this.subtipoEtapa = subtipoEtapa;
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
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
		
		if(obj instanceof TipoSubtipoEtapa){
			if(this.getId() != 0)
				return ((TipoSubtipoEtapa)obj).getId() == this.getId();
		}
		return false;
	}
	
}
