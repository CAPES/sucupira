package br.gov.capes.sucupira.indicadores.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa os parâmetros utilizados pelos indicadores.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="parametro_url_indicador", schema="ppg_painel_indicadores")
public class ParametroInd implements PersistDBLog, Comparable<ParametroInd>{
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_parametro_url_indicador", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_parametro_url_indicador")
	private long id;
	
	/** Indica o nome do parâmetro. */
	@Column(name="nm_parametro")
	private String nome;
	
	/** Indica a descrição do parâmetro. */
	@Lob
	@Column(name="ds_parametro", columnDefinition = "clob")
	private String descricao;
	
	/** Indica o nome que o parâmetro irá utilizar na url. */
	@Column(name="nm_parametro_url")
	private String url;
	
	/** Indica o tipo do parâmetro. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_parametro")
	private TipoParametro tipoParametro;
	
	/** Indica se o parâmetro está ativo ou não. */
	@Column(name="in_ativo")
	private boolean ativo;
	
	/** Indica se o parâmetro é visível ou não. */
	@Column(name="in_visivel")
	private boolean visivel;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Transient
	private String valor;
	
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

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public TipoParametro getTipoParametro() {
		return tipoParametro;
	}

	public void setTipoParametro(TipoParametro tipoParametro) {
		this.tipoParametro = tipoParametro;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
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
	
	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}

	public boolean isVisivel() {
		return visivel;
	}

	public void setVisivel(boolean visivel) {
		this.visivel = visivel;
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
		
		if(obj instanceof ParametroInd)
			if(ValidatorUtil.isNotEmpty(this.getNome()) && ValidatorUtil.isNotEmpty(((ParametroInd)obj).getNome()))
				return ((ParametroInd)obj).getNome().equalsIgnoreCase(this.getNome());
		
		return false;
	}
	
	@Override
	public int compareTo(ParametroInd p) {
		return StringUtil.equalsIgnoreCase(nome, p.getNome()) ? 0 : 1;
	}
	
}