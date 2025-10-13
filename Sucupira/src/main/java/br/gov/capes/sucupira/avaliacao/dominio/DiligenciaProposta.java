package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Representa uma diligência de avaliação de novos cursos
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="diligencia_proposta", schema="ppg_avaliacao")
public class DiligenciaProposta extends AbstractDiligencia implements ICloneable<DiligenciaProposta>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_diligencia_proposta", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_diligencia_proposta")
	private long id;
	
	/** Representa a proposta de diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;

	/**
	 * Construtor
	 */
	public DiligenciaProposta() {
	}
	
	/**
	 * Responsável por incializar os objetos
	 */
	public void inicializarDados(){
		setProposta(new PropostaPrograma());
		setDiligencia(new Diligencia());
		getDiligencia().inicializarDados();
		setSubDiligencias(new ArrayList<SubDiligencia>());
	}
	
	public DiligenciaProposta clone(){
		DiligenciaProposta diligenciaProposta = CloneUtil.clone(this);
		
		diligenciaProposta.proposta = CloneUtil.cloneCloneable(this.proposta);
		diligenciaProposta.diligencia = CloneUtil.cloneCloneable(this.diligencia);
		
		return diligenciaProposta;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getProposta() {
		return proposta;
	}

	public void setProposta(PropostaPrograma proposta) {
		this.proposta = proposta;
	}

	@Override
	public long getTipoDiligencia() {
		return TipoDiligencia.DILIGENCIA_PROPOSTA;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof DiligenciaProposta){
			if(this.getId() != 0)
				return ((DiligenciaProposta) obj).getId() == this.getId();
		}
		return false;
	}
	
}