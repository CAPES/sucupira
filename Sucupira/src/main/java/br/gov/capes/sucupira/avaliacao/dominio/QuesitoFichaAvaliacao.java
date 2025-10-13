package br.gov.capes.sucupira.avaliacao.dominio;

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
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Representa um quesito da ficha de avaliação
 * Um quesito é um agrupador de perguntas a serem realizadas na avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="quesito_ficha_avaliacao", schema="ppg_avaliacao")
public class QuesitoFichaAvaliacao implements PersistDBLog, ICloneable<QuesitoFichaAvaliacao>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_quesito_ficha_avaliacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_quesito_ficha_avaliacao")
	private long id;
	
	/** Representa a ficha de avaliação para preenchimento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao")
	private FichaAvaliacao ficha;
	
	/** Nome do quesito da ficha de avaliação */
	@Column(name="nm_quesito_ficha_avaliacao")
	private String nome;
	
	/** Ordem do quesito da ficha de avaliação */
	@Column(name="nr_ordem")
	private long ordem;
	
	/** Representa o grupo de conceito avaliador da ficha */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_grupo_conceito_item")
	private GrupoConceito grupo;
	
	/** Verifica se um quesito é ponderável */
	@Column(name="in_ponderavel")
	private boolean ponderavel;
	
	/** Peso mínimo (nota) do quesito */
	@Column(name="vl_peso_minimo")
	private double pesoMinimo;
	
	/** Peso máximo (nota) do quesito */
	@Column(name="vl_peso_maximo")
	private double pesoMaximo;
	
	/** Verifica a excelência */
	@Column(name="in_excelencia")
	private boolean excelencia;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Associa uma lista de itens do quesito da ficha de avaliação
	 * ao questio ficha de avaliação */
	@OneToMany(mappedBy = "quesito")
	private List<ItemQuesitoFichaAvaliacao> itens;
	
	/** Representa os itens removidos da ficha de avaliação */
	@Transient
	private List<ItemQuesitoFichaAvaliacao> itensRemovidos;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		ficha = new FichaAvaliacao();
		grupo = new GrupoConceito();
		itens = new ArrayList<ItemQuesitoFichaAvaliacao>();
	}
	
	public QuesitoFichaAvaliacao clone(){
		QuesitoFichaAvaliacao quesito = CloneUtil.clone(this);
		
		quesito.ficha = CloneUtil.cloneCloneable(this.ficha);
		quesito.grupo = CloneUtil.cloneCloneable(this.grupo);
		quesito.itens = null;
		
		return quesito;
	}
	
	/**
	 * Verifica se o peso passado está compreendido entre os pesos mínimo e máximo
	 * 
	 * @param peso
	 * @return
	 */
	public boolean isPesoAceito(double peso){
		return (peso >= this.pesoMinimo && peso <= this.pesoMaximo);
	}
	
	/**
	 * Retorna a descrição dos pesos do quesito
	 * 
	 * @return
	 */
	public String getDescricaoPesos(){
		if(this.ponderavel)
			return this.pesoMinimo + " - " + this.pesoMaximo;
		else
			return "-";
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaAvaliacao getFicha() {
		return ficha;
	}

	public void setFicha(FichaAvaliacao ficha) {
		this.ficha = ficha;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public long getOrdem() {
		return ordem;
	}

	public void setOrdem(long ordem) {
		this.ordem = ordem;
	}

	public GrupoConceito getGrupo() {
		return grupo;
	}

	public void setGrupo(GrupoConceito grupo) {
		this.grupo = grupo;
	}

	public boolean isPonderavel() {
		return ponderavel;
	}

	public void setPonderavel(boolean ponderavel) {
		this.ponderavel = ponderavel;
	}

	public double getPesoMinimo() {
		return pesoMinimo;
	}

	public void setPesoMinimo(double pesoMinimo) {
		this.pesoMinimo = pesoMinimo;
	}

	public double getPesoMaximo() {
		return pesoMaximo;
	}

	public void setPesoMaximo(double pesoMaximo) {
		this.pesoMaximo = pesoMaximo;
	}

	public boolean isExcelencia() {
		return excelencia;
	}

	public void setExcelencia(boolean excelencia) {
		this.excelencia = excelencia;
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

	public List<ItemQuesitoFichaAvaliacao> getItens() {
		return itens;
	}

	public void setItens(List<ItemQuesitoFichaAvaliacao> itens) {
		this.itens = itens;
	}

	public List<ItemQuesitoFichaAvaliacao> getItensRemovidos() {
		return itensRemovidos;
	}

	public void setItensRemovidos(List<ItemQuesitoFichaAvaliacao> itensRemovidos) {
		this.itensRemovidos = itensRemovidos;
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
		
		if(obj instanceof QuesitoFichaAvaliacao){
			if(this.getId() != 0)
				return ((QuesitoFichaAvaliacao)obj).getId() == this.getId();
		}
		return false;
	}

}