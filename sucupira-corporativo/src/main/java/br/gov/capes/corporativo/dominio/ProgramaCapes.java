package br.gov.capes.corporativo.dominio;

import java.text.Collator;
import java.util.Date;
import java.util.Locale;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa um programa CAPES
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="programa_capes",schema="corporativo")
public class ProgramaCapes implements PersistDB, Comparable<ProgramaCapes>{
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_programa_capes")
	private long id;
	
	/** Nome do programa CAPES */
	@Column(name="nm_programa_capes")
	private String nmProgramaCapes;
	
	/** Sigla do programa CAPES */
	@Column(name="sg_programa_capes")
	private String sgProgramaCapes;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	public ProgramaCapes(){
		
	}
	
	public ProgramaCapes(long id){
		this.id = id;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmProgramaCapes() {
		return nmProgramaCapes;
	}

	public void setNmProgramaCapes(String nmProgramaCapes) {
		this.nmProgramaCapes = nmProgramaCapes;
	}

	public String getSgProgramaCapes() {
		return sgProgramaCapes;
	}

	public void setSgProgramaCapes(String sgProgramaCapes) {
		this.sgProgramaCapes = sgProgramaCapes;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ProgramaCapes other = (ProgramaCapes) obj;
		if (id != other.id)
			return false;
		return true;
	}

	@Override
	public int compareTo(ProgramaCapes o) {
		Collator cot = Collator.getInstance(new Locale("pt", "BR"));
	    if (o != null) {
	         return cot.compare(this.getNmProgramaCapes().toUpperCase(), o.getNmProgramaCapes().toUpperCase());
	    } else {
	         return 0;
	    }
	}
	
	
}
