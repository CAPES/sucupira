package br.gov.capes.sucupira.indicadores.dominio;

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
import br.gov.capes.arq.util.StringUtil;

/**
 * Responsável por armazenar os possíveis valores para cada parâmetro em cada indicador.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="valor_parametro", schema="ppg_painel_indicadores")
public class ValorParametro implements PersistDBLog, Comparable<ValorParametro>{
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_valor_parametro", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_valor_parametro")
	private long id;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_indicador_parametro")
	private IndicadorParametro indicadorParametro;
	
	/** Indica a descrição do valor do parâmetro. */
	@Column(name="ds_valor_parametro")
	private String descricao;
	
	/** Indica valor do parâmetro utilizado na construção da URL do indicador. */
	@Column(name="vl_parametro")
	private String valor;
	
	/** Indica se é o valor padrão do parâmetro no indicador. */
	@Column(name="in_valor_padrao")
	private boolean padrao;
	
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

	public IndicadorParametro getIndicadorParametro() {
		return indicadorParametro;
	}

	public void setIndicadorParametro(IndicadorParametro indicadorParametro) {
		this.indicadorParametro = indicadorParametro;
	}
	
	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}
	
	public boolean isPadrao() {
		return padrao;
	}

	public void setPadrao(boolean padrao) {
		this.padrao = padrao;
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
		
		if(obj instanceof ValorParametro){
			if(this.getDescricao() != null)
				return ((ValorParametro)obj).getDescricao().equalsIgnoreCase(this.getDescricao());
		}
		
		return false;
	}
	
	@Override
	public int compareTo(ValorParametro v) {
		return StringUtil.equalsIgnoreCase(descricao, v.getDescricao()) ? 0 : 1;
	}
	
}