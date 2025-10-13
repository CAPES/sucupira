package br.gov.capes.corporativo.dominio;

import java.io.Serializable;
import java.util.Collection;
import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.CascadeType;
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

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;

/**
 *  Entidade responsável por representar as Áreas de Avaliação 
 *  
 *  @author Mário Melo
 * 
 */
@Entity
@Table(name="area_avaliacao",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class AreaAvaliacao implements PersistDB, Serializable , Comparable<AreaAvaliacao> {
	
	/** Identificador máximo de uma área de avaliação permitido utilizar no sistema */
	public final static long ID_MAXIMO_AREA_CONHECIMENTO = 99;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.sq_area_avaliacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_area_avaliacao")
	private long id;
	
	/** Nome da área de avaliação */
	@Column(name="nm_area_avaliacao")
	private String nome;
	
	/** Coordenador da área de avaliação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_coordenador")
	private PessoaFisica coordenador;
	
	/** Representa coordenador adjunto */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_adjunto")
	private PessoaFisica adjunto;
	
	/** Representa coordenador adjunto profissional */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PESSOA_ADJUNTO_PROFIS")
	private PessoaFisica adjuntoProfissional;
	
	/** Número da cota */
	@Column(name="nr_cota")
	private Short nrCota;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Short nrVersao;
	
	/** Email relacionado a área de avaliação */
	@Column(name="ds_email_area_avaliacao")
	private String email;
	
	/** Áreas de conhecimento relacionada a área de avaliação */
	@OneToMany(mappedBy="areaAvaliacao", cascade=CascadeType.ALL)
	private Collection<AreaAvaliacaoConhecimento> areasConhecimento;
	
	/** Indica as áreas de conhecimento que foram removidas */
	@Transient
	private Collection<AreaAvaliacaoConhecimento> areasConhecimentoRemovidas;
	
	@Transient
	private boolean disable;
	
	@Transient
	private CoordenacaoArea coordenadorArea;
	
	@Transient
	private CoordenacaoArea coordenadorAdjunto;
	
	@Transient
	private CoordenacaoArea coordenadorAdjuntoProfissional;
	
	@Transient
	private String grandeArea;
	
	public String getGrandeArea() {
		return grandeArea;
	}

	public void setGrandeArea(String grandeArea) {
		this.grandeArea = grandeArea;
	}

	public AreaAvaliacao(long id){
		this.id = id;
	}
	
	public AreaAvaliacao(long id, String nome){
		this.id = id;
		this.nome = nome;
	}
	
	public AreaAvaliacao(){
		
	}
	
	public long getId() {
		return this.id;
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

	/**
	 * Método responsável por recuperar o nome e o código da pessoa
	 * 
	 * @return
	 */
	public String getCodigoNome(){
		if(nome != null )
			return nome.trim() ;
		else
			return "";
	}

	public PessoaFisica getCoordenador() {
		return coordenador;
	}

	public void setCoordenador(PessoaFisica coordenador) {
		this.coordenador = coordenador;
	}

	public PessoaFisica getAdjunto() {
		return adjunto;
	}

	public void setAdjunto(PessoaFisica adjunto) {
		this.adjunto = adjunto;
	}

	public Short getNrCota() {
		return nrCota;
	}

	public void setNrCota(Short nrCota) {
		this.nrCota = nrCota;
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

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public Collection<AreaAvaliacaoConhecimento> getAreasConhecimento() {
		return areasConhecimento;
	}

	public void setAreasConhecimento(
			Collection<AreaAvaliacaoConhecimento> areasConhecimento) {
		this.areasConhecimento = areasConhecimento;
	}

	public Collection<AreaAvaliacaoConhecimento> getAreasConhecimentoRemovidas() {
		return areasConhecimentoRemovidas;
	}

	public void setAreasConhecimentoRemovidas(
			Collection<AreaAvaliacaoConhecimento> areasConhecimentoRemovidas) {
		this.areasConhecimentoRemovidas = areasConhecimentoRemovidas;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof AreaAvaliacao){
			if(this.getId() != 0)
				return ((AreaAvaliacao)obj).getId() == this.getId();
		}
		return false;
	}

	public PessoaFisica getAdjuntoProfissional() {
		return adjuntoProfissional;
	}

	public void setAdjuntoProfissional(PessoaFisica adjuntoProfissional) {
		this.adjuntoProfissional = adjuntoProfissional;
	}

	@Override
	public int compareTo(AreaAvaliacao o) {
		
		return nome.compareToIgnoreCase(o.getNome());
	}

	public boolean isDisable() {
		return disable;
	}

	public void setDisable(boolean disable) {
		this.disable = disable;
	}

	public CoordenacaoArea getCoordenadorArea() {
		return coordenadorArea;
	}

	public void setCoordenadorArea(CoordenacaoArea coordenadorArea) {
		this.coordenadorArea = coordenadorArea;
	}

	public CoordenacaoArea getCoordenadorAdjunto() {
		return coordenadorAdjunto;
	}

	public void setCoordenadorAdjunto(CoordenacaoArea coordenadorAdjunto) {
		this.coordenadorAdjunto = coordenadorAdjunto;
	}

	public CoordenacaoArea getCoordenadorAdjuntoProfissional() {
		return coordenadorAdjuntoProfissional;
	}

	public void setCoordenadorAdjuntoProfissional(
			CoordenacaoArea coordenadorAdjuntoProfissional) {
		this.coordenadorAdjuntoProfissional = coordenadorAdjuntoProfissional;
	}
	
}
