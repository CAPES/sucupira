
package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa a configuração da avaliação 
 * 
 * @author Breno Pessoa
 *
 */
@Entity
@Table( schema = "PPG_AVALIACAO" , name = "CONFIGURACAO_AVALIACAO")
public class ConfiguracaoAvaliacao implements PersistDBLog , Comparable<ConfiguracaoAvaliacao> {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_AVALIACAO.SQ_CONFIGURACAO_AVALIACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name = "ID_CONFIGURACAO_AVALIACAO")
	private long id;
	
	/** Representa a denominação da avaliação */
	@Column(name = "NM_CONFIGURACAO_AVALIACAO" ,nullable = false)
	private String nome;
	
	/** Representa o valor da configuração */
	@Column(name = "DS_VALOR_CONFIGURACAO" ,nullable = false)
	private String valor;
	
	/** Representa a descrição da avaliação */
	@Column(name = "DS_CONFIGURACAO_AVALIACAO" ,nullable = false)
	private String descricao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "DS_USUARIO_ULTIMA_ALTERACAO" ,nullable = false)
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_ULTIMA_ALTERACAO" ,nullable = false)
	private Date dhUltimaAlteracao;
	
	/** Indica se a avaliação está ativa */
	@Column(name = "IN_ATIVO")
	private boolean ativo;

	/**
	 * Construtor
	 */
	public ConfiguracaoAvaliacao() {
		this.nome = new String();
		this.valor = new String();
		this.descricao = new String();
		this.ativo = true;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUusuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUusuarioUltimaAlteracao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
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
		ConfiguracaoAvaliacao other = (ConfiguracaoAvaliacao) obj;
		if (id != other.id)
			return false;
		return true;
	}

	@Override
	public int compareTo(ConfiguracaoAvaliacao o) {
		return nome.compareToIgnoreCase(o.getNome());
	}
	
}

