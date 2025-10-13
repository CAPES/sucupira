package br.gov.capes.corporativo.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Cacheable;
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

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa uma área de conhecimento no sistema
 * 
 * @author Thiago Adelino
 */
@Entity
@Table(name="area_conhecimento",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class AreaConhecimento implements PersistDB,Comparable<AreaConhecimento> {

	/** Constante que indica a subarea não informada */
	public final static long SUB_AREA_NAO_INFORMADA = 432;
	
	/** Constante que indica a area não informada */
	public final static long AREA_NAO_INFORMADA = 82;
	
	/** Constante que indica a grande area não informada */
	public final static long GRANDE_AREA_NAO_INFORMADA = 9;

	/** Identificador da área de avaliação 'Interdisciplinar'  */
	public final static long ID_AREA_CONHECIMENTO_INTERDISCIPLINAR = 92;

	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.sq_area_conhecimento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_area_conhecimento")
	private long id;

	/** Código da Área de Conhecimento */
	@Column(name="cd_area_conhecimento",columnDefinition="char")
	private String codigo;

	/** Nome da Área de Conhecimento */
	@Column(name="nm_area_conhecimento")
	private String nome;
	
	/** Representa a Área de conhecimento Pai */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_pai")
	private AreaConhecimento areaConhecimento;

	/** O usuário que realizou a ultima alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	/** Data/hora da última alteração do registro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	/** Versão */
	@Column(name="nr_versao")
	private Short nrVersao;
	
	/** Área de Avaliação associada */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_avaliacao")
	private AreaAvaliacao areaAvaliacao;

	/** Indica o Tipo de Área de Conhecimento */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_area_conhecimento")
	private TipoAreaConhecimento tipoAreaConhecimento;
	
	/** Atributo transient onde é manipulado a string com o código e nome concatenados */
	@Transient
	private String codigoNome;
	
	/** Atributo transient onde são manipuladas as áreas de conhecimento filhas */
	@Transient
	private List<AreaConhecimento> areasFilhas;
	
	public AreaConhecimento(){
		
	}
	
	public AreaConhecimento(long id){
		this.id = id;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
	
	/**
	 * Método responsável por recuperar o código e o nome da pessoa
	 * 
	 * @return
	 */
	public String getCodigoNome(){
		if(nome != null && codigo != null){
			codigoNome = nome.trim() + " (" + codigo.trim() + ")";
			return codigoNome;
		}
		else
			return "";
	}
	
	public void setCodigoNome(String codigoNome) {
		this.codigoNome = codigoNome;
	}
	
	public boolean isInterdisciplinar(){
		return id == ID_AREA_CONHECIMENTO_INTERDISCIPLINAR;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Short getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Short nrVersao) {
		this.nrVersao = nrVersao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}

	public TipoAreaConhecimento getTipoAreaConhecimento() {
		return tipoAreaConhecimento;
	}

	public void setTipoAreaConhecimento(TipoAreaConhecimento tipoAreaConhecimento) {
		this.tipoAreaConhecimento = tipoAreaConhecimento;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public List<AreaConhecimento> getAreasFilhas() {
		return areasFilhas;
	}

	public void setAreasFilhas(List<AreaConhecimento> areasFilhas) {
		this.areasFilhas = areasFilhas;
	}

	@Override
	public String toString(){
		return getId()+"";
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
		AreaConhecimento other = (AreaConhecimento) obj;
		if (id != other.id)
			return false;
		return true;
	}

	@Override
	public int compareTo(AreaConhecimento o) {
		
		Long id1 = new Long(this.id);
		Long id2 = new Long(o.getId());
		
		return id1.compareTo(id2);
		
	}

	
}
