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

import br.gov.capes.comum.ppg_gestao.adapter.dominio.DetalhePortariaAdapter;
import br.gov.capes.sucupira.curso.dominio.Curso;

/**
 * Entidade que representa o detalhe da portaria
 * 
 * @author Cristiano Alves
 *
 */
@Entity
@Table(name="DETALHE_PORTARIA",schema="ppg_gestao")
public class DetalhePortaria implements DetalhePortariaAdapter{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_detalhe_portaria", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_DETALHE_PORTARIA")
	private long id;

	/** *Associa a entidade Portaria a entidade DetalhePortaria */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PORTARIA")
	private Portaria portaria;

	/** Associa a entidade Curso a entidade DetalhePortaria */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_CURSO")
	private Curso curso;

	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Portaria getPortaria() {
		return portaria;
	}

	public void setPortaria(Portaria portaria) {
		this.portaria = portaria;
	}

	public Curso getCurso() {
		return curso;
	}

	public void setCurso(Curso curso) {
		this.curso = curso;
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
		
		if(obj instanceof DetalhePortaria){
			if(this.getId() != 0){
				return ((DetalhePortaria)obj).getId() == this.getId();
			
			}else if(this.getCurso() != null && ((DetalhePortaria)obj).getCurso() != null){
				return ((DetalhePortaria)obj).getCurso().getId() == this.getCurso().getId();
			}
		}
		return false;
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
}