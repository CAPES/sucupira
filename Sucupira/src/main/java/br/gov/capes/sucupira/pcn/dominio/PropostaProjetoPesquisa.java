package br.gov.capes.sucupira.pcn.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Representa uma linha de pesquisa de uma proposta.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_projeto_pesquisa", schema="ppg_pcn")
public class PropostaProjetoPesquisa implements PersistDBLog, ICloneable<PropostaProjetoPesquisa>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_projeto_pesquisa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_projeto_pesquisa")
	private long id;
	
	/** Representa a proposta de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma propostaPrograma;
	
	/** Representa a proposta de linha de pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_linha_pesquisa")
	private PropostaLinhaPesquisa propostaLinha;
	
	/** Representa o nome de um projeto de pesquisa */
	@Column(name="nm_prop_projeto_pesquisa")
	private String nome;
	
	/** Representa a descrição de um projeto de pesquisa */
	@Lob
	@Column(name="ds_prop_projeto_pesquisa")
	private String descricao;
	
	/** Indica a data de início do projeto de pesquisa */
	@Column(name="dt_inicio")
	private Date inicio;
	
	/** Representa a descrição sobre o financiador */
	@Column(name="ds_agencia_fomento")
	private String descricaoFinanciador;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica os docentes associados ao projeto */
	@OneToMany(mappedBy = "propostaProjeto")
	private List<PropostaDocenteProjeto> docentes;
	
	/** Indica os docentes removidos do projeto */
	@Transient
	private List<PropostaDocenteProjeto> docentesRemovidos;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		propostaLinha = new PropostaLinhaPesquisa();
		docentes = new ArrayList<PropostaDocenteProjeto>();
		docentesRemovidos = new ArrayList<PropostaDocenteProjeto>();
	}

	public PropostaProjetoPesquisa clone(){
		PropostaProjetoPesquisa propProjeto = CloneUtil.clone(this);
		propProjeto.propostaPrograma = CloneUtil.clone(this.propostaPrograma);
		propProjeto.propostaLinha = CloneUtil.clone(this.propostaLinha);
		propProjeto.docentes = (List<PropostaDocenteProjeto>) CloneUtil.clone(this.docentes);
		
		return propProjeto;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
	}

	public PropostaLinhaPesquisa getPropostaLinha() {
		return propostaLinha;
	}

	public void setPropostaLinha(PropostaLinhaPesquisa propostaLinha) {
		this.propostaLinha = propostaLinha;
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

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public String getDescricaoFinanciador() {
		return descricaoFinanciador;
	}

	public void setDescricaoFinanciador(String descricaoFinanciador) {
		this.descricaoFinanciador = descricaoFinanciador;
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
	
	public List<PropostaDocenteProjeto> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<PropostaDocenteProjeto> docentes) {
		this.docentes = docentes;
	}

	public List<PropostaDocenteProjeto> getDocentesRemovidos() {
		return docentesRemovidos;
	}

	public void setDocentesRemovidos(List<PropostaDocenteProjeto> docentesRemovidos) {
		this.docentesRemovidos = docentesRemovidos;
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
		
		if(obj instanceof PropostaProjetoPesquisa){
			if(this.getId() != 0)
				return ((PropostaProjetoPesquisa)obj).getId() == this.getId();
		}
		return false;
	}

}
