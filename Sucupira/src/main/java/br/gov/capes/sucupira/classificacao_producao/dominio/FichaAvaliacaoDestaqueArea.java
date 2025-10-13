package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;

@Entity
@Table(name="FICHA_DESTAQUE_AREA",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class FichaAvaliacaoDestaqueArea implements PersistDBLog {
	
	@Id
	@SequenceGenerator(name="seqFichaDestaqueArea", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_FICHA_DESTAQUE_AREA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqFichaDestaqueArea")
	@Column(name="ID_FICHA_DESTAQUE_AREA", nullable=false)
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_FICHA_DESTAQUE")
	private FichaAvaliacaoDestaque ficha;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_AREA_AVALIACAO")
	private AreaAvaliacao area;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "fichaDestaqueArea")
	private List<QuesitoFichaDestaqueArea> quesitos;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "fichaDestaqueArea")
	private List<ParecerFichaDestaqueArea> pareceres;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaAvaliacaoDestaque getFicha() {
		return ficha;
	}

	public void setFicha(FichaAvaliacaoDestaque ficha) {
		this.ficha = ficha;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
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

	public List<QuesitoFichaDestaqueArea> getQuesitos() {
		return quesitos;
	}

	public void setQuesitos(List<QuesitoFichaDestaqueArea> quesitos) {
		this.quesitos = quesitos;
	}

	public List<ParecerFichaDestaqueArea> getPareceres() {
		return pareceres;
	}

	public void setPareceres(List<ParecerFichaDestaqueArea> pareceres) {
		this.pareceres = pareceres;
	}
	
}
