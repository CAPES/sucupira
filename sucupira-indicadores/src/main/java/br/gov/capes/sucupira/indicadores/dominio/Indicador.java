package br.gov.capes.sucupira.indicadores.dominio;

import java.util.Date;
import java.util.List;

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
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa os indicadores.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="indicador", schema="ppg_painel_indicadores")
public class Indicador implements PersistDBLog{
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_indicador", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_indicador")
	private long id;
	
	/** Indica a categoria do indicador. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_categoria_indicador")
	private CategoriaIndicador categoria;
	
	/** Indica o nome do indicador. */
	@Column(name="nm_indicador")
	private String nome;
		
	/** Indica se o indicador está ativo ou não. */
	@Column(name="in_ativo")
	private boolean ativo;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Transient
	private List<IndicadorParametro> parametros;
	
	@Transient
	private List<IndicadorParametro> parametrosRemovidos;
	
	@Transient
	private SituacaoIndicador situacaoAtual;
	
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		categoria = new CategoriaIndicador();
		situacaoAtual = new SituacaoIndicador();
		situacaoAtual.setTipo(new TipoSituacaoIndicador());		
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public CategoriaIndicador getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaIndicador categoria) {
		this.categoria = categoria;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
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
	
	public List<IndicadorParametro> getParametros() {
		return parametros;
	}

	public void setParametros(List<IndicadorParametro> parametros) {
		this.parametros = parametros;
	}

	public List<IndicadorParametro> getParametrosRemovidos() {
		return parametrosRemovidos;
	}

	public void setParametrosRemovidos(List<IndicadorParametro> parametrosRemovidos) {
		this.parametrosRemovidos = parametrosRemovidos;
	}
	
	public SituacaoIndicador getSituacaoAtual() {
		return situacaoAtual;
	}

	public void setSituacaoAtual(SituacaoIndicador situacaoAtual) {
		this.situacaoAtual = situacaoAtual;
	}
	
	public boolean isPublicado(){		
		return situacaoAtual.getTipo().getId() == TipoSituacaoIndicador.PUBLICADO;		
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
		
		if(obj instanceof Indicador){
			if(this.getId() != 0)
				return ((Indicador)obj).getId() == this.getId();
		}
		
		return false;
	}

	
	
	
}