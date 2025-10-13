package br.gov.capes.sucupira.indicadores.dominio;

import java.util.ArrayList;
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
 * Representa a associação entre os indicadores e os parâmetros utilizados.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="indicador_parametro", schema="ppg_painel_indicadores")
public class IndicadorParametro implements PersistDBLog{
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_indicador_parametro", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_indicador_parametro")
	private long id;
	
	/** Representa o indicador associado. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_indicador")
	private Indicador indicador;
	
	/** Indica o parametro associado ao indicador. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_parametro_url_indicador")
	private ParametroInd parametro;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Transient
	private ValorParametro valor;
	
	@Transient
	private List<ValorParametro> valores;
	
	@Transient
	private List<ValorParametro> valoresRemovidos;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		indicador = new Indicador();
		parametro = new ParametroInd();
	}
	
	public void inicializaDadosTransientes(){
		valor = new ValorParametro();
		valores = new ArrayList<ValorParametro>();
		valoresRemovidos = new ArrayList<ValorParametro>();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Indicador getIndicador() {
		return indicador;
	}

	public void setIndicador(Indicador indicador) {
		this.indicador = indicador;
	}

	public ParametroInd getParametro() {
		return parametro;
	}

	public void setParametro(ParametroInd parametro) {
		this.parametro = parametro;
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
	
	public ValorParametro getValor() {
		return valor;
	}

	public void setValor(ValorParametro valor) {
		this.valor = valor;
	}

	public List<ValorParametro> getValores() {
		return valores;
	}

	public void setValores(List<ValorParametro> valores) {
		this.valores = valores;
	}

	public List<ValorParametro> getValoresRemovidos() {
		return valoresRemovidos;
	}

	public void setValoresRemovidos(List<ValorParametro> valoresRemovidos) {
		this.valoresRemovidos = valoresRemovidos;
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
		
		if(obj instanceof IndicadorParametro){
			if(this.getParametro() != null && ((IndicadorParametro) obj).getParametro() != null)
				return this.getParametro().equals(((IndicadorParametro) obj).getParametro());
		}
		
		return false;
	}
	
}