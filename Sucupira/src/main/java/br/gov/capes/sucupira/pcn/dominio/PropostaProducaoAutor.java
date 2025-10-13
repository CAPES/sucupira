package br.gov.capes.sucupira.pcn.dominio;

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
 * Entidade que representa o autor da produção
 * 
 * 
 * @author Felipe Gama
 * 
 */



@Entity
@Table(name="prop_producao_autor",schema="ppg_pcn")
public class PropostaProducaoAutor implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_producao_autor", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PROP_PRODUCAO_AUTOR")
	private long id;
	
	/** Indica a proposta Produção */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PROP_PRODUCAO_DOCENTE")
	private PropostaProducao propostaProducao;
	
	/**Indica o nome do autor da proposta da produção*/
	@Column(name ="NM_PROP_PRODUCAO_AUTOR")
	private String nmAutor;
	
	/**Indica abreviatura do autor do lattes*/
	@Column(name ="NM_ABNT_PROP_PRODUCAO_AUTOR")
	private String nmAbnt;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaProducao getPropostaProducao() {
		return propostaProducao;
	}

	public void setPropostaProducao(PropostaProducao propostaProducao) {
		this.propostaProducao = propostaProducao;
	}

	public String getNmAutor() {
		return nmAutor;
	}

	public void setNmAutor(String nmAutor) {
		this.nmAutor = nmAutor;
	}

	public String getNmAbnt() {
		return nmAbnt;
	}

	public void setNmAbnt(String nmAbnt) {
		this.nmAbnt = nmAbnt;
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
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PropostaProducaoAutor){
			if(this.getId() != 0)
				return ((PropostaProducaoAutor)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
}
