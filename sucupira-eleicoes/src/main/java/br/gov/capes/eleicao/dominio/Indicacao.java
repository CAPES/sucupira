package br.gov.capes.eleicao.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * 
 * 
 * @author Sucupira-01
 *
 */
@Entity
@Table(name="indicacao", schema="ppg_eleicao")
public class Indicacao implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_eleicao.sq_indicacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_indicacao")
	private long id;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento_indicacao")
	private EventoIndicacao eventoIndicacao;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_elegivel")
	private Elegivel elegivel;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_docente_elegivel")
	private Docente docenteElegivel;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_eleitor")
	private Eleitor eleitor;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_avaliacao")
	private AreaAvaliacao area;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Indica se o registro está ativo*/
	@Column(name="IN_ATIVO")
	private boolean ativo;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public EventoIndicacao getEventoIndicacao() {
		return eventoIndicacao;
	}

	public void setEventoIndicacao(EventoIndicacao eventoIndicacao) {
		this.eventoIndicacao = eventoIndicacao;
	}

	public Elegivel getElegivel() {
		return elegivel;
	}

	public void setElegivel(Elegivel elegivel) {
		this.elegivel = elegivel;
	}

	public Docente getDocenteElegivel() {
		return docenteElegivel;
	}

	public void setDocenteElegivel(Docente docenteElegivel) {
		this.docenteElegivel = docenteElegivel;
	}

	public Eleitor getEleitor() {
		return eleitor;
	}

	public void setEleitor(Eleitor eleitor) {
		this.eleitor = eleitor;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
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

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}
	
	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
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
		
		if(obj instanceof Indicacao){
			if(this.getId() != 0)
				return ((Indicacao)obj).getId() == this.getId();
		}
		return false;
	}
	
}