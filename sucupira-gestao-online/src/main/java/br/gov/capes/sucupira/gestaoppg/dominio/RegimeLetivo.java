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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o Regime Letivo
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="REGIME_LETIVO",schema="PPG_GESTAO")
public class RegimeLetivo implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_regime_letivo", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_REGIME_LETIVO")
	private long id;
	
	/** Indica o tipo de regime letivo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_TIPO_REGIME_LETIVO")
	private TipoRegimeLetivo tipoRegimeLetivo;	
	
	/** Indica o código do regime letivo */
	@Column(name="CD_REGIME_LETIVO")
	private Integer codigoRegimeLetivo;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Construtor */
	public RegimeLetivo(){
		tipoRegimeLetivo = new TipoRegimeLetivo();
	}
	
	@Override
	public long getId() {		
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;		
	}

	public TipoRegimeLetivo getTipoRegimeLetivo() {
		return tipoRegimeLetivo;
	}

	public void setTipoRegimeLetivo(TipoRegimeLetivo tipoRegimeLetivo) {
		this.tipoRegimeLetivo = tipoRegimeLetivo;
	}

	public Integer getCodigoRegimeLetivo() {
		return codigoRegimeLetivo;
	}

	public void setCodigoRegimeLetivo(Integer codigoRegimeLetivo) {
		this.codigoRegimeLetivo = codigoRegimeLetivo;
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
		
		if(obj instanceof RegimeLetivo){
			if(this.getId() != 0)
				return ((RegimeLetivo)obj).getId() == this.getId();
		}
		return false;
	}
	
}
