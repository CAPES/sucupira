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
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * 
 * 
 * @author Sucupira-01
 *
 */
@Entity
@Table(name="pessoa_eleitor", schema="ppg_eleicao")
public class Eleitor implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_eleicao.sq_pessoa_eleitor", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_pessoa_eleitor")
	private long id;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoa;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento_indicacao")
	private EventoIndicacao eventoIndicacao;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_grupo_eleitor")
	private GrupoEleitor grupo;
	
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
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		pessoa = new PessoaFisica();
		eventoIndicacao = new EventoIndicacao();
		grupo = new GrupoEleitor();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public EventoIndicacao getEventoIndicacao() {
		return eventoIndicacao;
	}

	public void setEventoIndicacao(EventoIndicacao eventoIndicacao) {
		this.eventoIndicacao = eventoIndicacao;
	}

	public GrupoEleitor getGrupo() {
		return grupo;
	}

	public void setGrupo(GrupoEleitor grupo) {
		this.grupo = grupo;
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
		
		if(obj instanceof Eleitor){
			if(this.getId() != 0)
				return ((Eleitor)obj).getId() == this.getId();
		}
		return false;
	}
	
}