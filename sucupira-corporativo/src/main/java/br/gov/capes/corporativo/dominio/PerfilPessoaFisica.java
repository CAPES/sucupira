package br.gov.capes.corporativo.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade que representa um pefil de uma pessoa física
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="DOCUMENTO_PESSOA",schema="CORPORATIVO")
public class PerfilPessoaFisica implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "CORPORATIVO.SQ_DOCUMENTO_PESSOA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PESSOA_DOCUMENTO")
	private long id;
	
	/** Representa a pessoa física */
	@OneToOne
	@JoinColumn(name="ID_PESSOA",updatable=false)
	private PessoaFisica pessoaFisica;
	
	/** Identificador do arquivo */
	@Column(name="ID_DOCUMENTO")
	private long idArquivo;
	
	/** Indica se está inativo */
	@Column(name="in_excluido")
	private char inativo;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdArquivo() {
		return idArquivo;
	}

	public void setIdArquivo(long idArquivo) {
		this.idArquivo = idArquivo;
	}
	
	/**
	 * Verifica se está inativo
	 * 
	 * @return
	 */
	public boolean isInativo(){
		if(!ValidatorUtil.isEmpty(inativo))
			return inativo == 'S' ? true : false;
		return false;
	}

	public char getInativo() {
		return inativo;
	}

	public void setInativo(char inativo) {
		this.inativo = inativo;
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return this.dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return this.dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

}