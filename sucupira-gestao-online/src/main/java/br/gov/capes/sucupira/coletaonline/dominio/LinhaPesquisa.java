package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade que representa a linha de pesquisa
 * 
 * @author Bernardo Souza
 *
 */
@Entity
@Table(name="linha_pesquisa", schema="ppg_online")
public class LinhaPesquisa implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_linha_pesquisa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_linha_pesquisa")
	private long id;

	/** Representa o programa de pós-graduação associado a linha de pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;

	/** Representa a denominação da linha de pesquisa */
	@Column(name="NM_LINHA_PESQUISA")
	private String nome;

	/** Representa a área de concentação do programa de pós graduação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_concentracao_programa")
	private AreaConcentracaoPrograma areaConcentracaoPrograma;
	
	/** Representa a descrição da linha de pesquisa */
	@Column(name="DS_LINHA_PESQUISA")
	private String descricao;

	/** Data de início de vigência da linha de pesquisa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio")
	private Date dhInicio;
	
	/** Data de fim da vigência da linha de pesquisa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dhFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Produções ligadas a linha de pesquisa */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="linhaPesquisa")
	private List<Producao> producoes;
	
	/** Projetos de pesquisa associados a linha de pesquisa */
	@Transient
	private List<ProjetoPesquisa> projetosPesquisa;
	
	/** Trabalhos de conclusão ligados a linha de pesquisa */
	@Transient
	private List<TrabalhoConclusao> trabalhosConclusao;
	
	/** Transient que indica se possui referência */
	@Transient
	private boolean possuiReferencia;
	
	/** Transient que indica seleção */
	@Transient
	private Boolean selecionado;
	
	@Transient
	private Long idAreaConcentracaoPrograma;
	
	@Transient
	private String nomeAreaConcentracaoPrograma;
	
	@Transient
	private long idPrograma;
	
	

	/**
	 * Construtor padrão
	 */
	public LinhaPesquisa(){
		programa = new Programa();
		areaConcentracaoPrograma = new AreaConcentracaoPrograma();
	}
	
	public LinhaPesquisa(long id) {
		this.id = id;	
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
		
		if(obj instanceof LinhaPesquisa){
			if(this.getId() != 0)
				return ((LinhaPesquisa)obj).getId() == this.getId();
		}
		return false;
	}
	
	public String getNomeLinhaArea(){
		return String.format("%s - %s", nome, getNomeArea());
	}
	
	public String getNomeArea(){
		return ValidatorUtil.isEmpty(areaConcentracaoPrograma) || ValidatorUtil.isEmpty(areaConcentracaoPrograma.getNome()) ? "Não Associada" : areaConcentracaoPrograma.getNome();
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

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public AreaConcentracaoPrograma getAreaConcentracaoPrograma() {
		return areaConcentracaoPrograma;
	}

	public void setAreaConcentracaoPrograma(AreaConcentracaoPrograma areaConcentracaoPrograma) {
		this.areaConcentracaoPrograma = areaConcentracaoPrograma;
	}

	public Date getDhInicio() {
		return dhInicio;
	}

	public void setDhInicio(Date dhInicio) {
		this.dhInicio = dhInicio;
	}

	public Date getDhFim() {
		return dhFim;
	}

	public void setDhFim(Date dhFim) {
		this.dhFim = dhFim;
	}

	public List<ProjetoPesquisa> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public boolean isPossuiReferencia() {
		return possuiReferencia;
	}

	public void setPossuiReferencia(boolean possuiReferencia) {
		this.possuiReferencia = possuiReferencia;
	}

	public Boolean getSelecionado() {
		return selecionado;
	}

	public void setSelecionado(Boolean selecionado) {
		this.selecionado = selecionado;
	}
	
	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}

	public List<TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public Long getIdAreaConcentracaoPrograma() {
		return idAreaConcentracaoPrograma;
	}

	public void setIdAreaConcentracaoPrograma(Long idAreaConcentracaoPrograma) {
		this.idAreaConcentracaoPrograma = idAreaConcentracaoPrograma;
	}

	public String getNomeAreaConcentracaoPrograma() {
		return nomeAreaConcentracaoPrograma;
	}

	public void setNomeAreaConcentracaoPrograma(String nomeAreaConcentracaoPrograma) {
		this.nomeAreaConcentracaoPrograma = nomeAreaConcentracaoPrograma;
	}

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}
	

	
}
