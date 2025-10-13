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
import br.gov.capes.comum.ppg_coletaonline.adapter.dominio.AreaConcentracaoProgramaAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade que representa uma área de concentração do programa
 * 
 * @author Igor Linnik
 *
 */
@Entity
@Table(name="area_concentracao_programa", schema="ppg_online")
public class AreaConcentracaoPrograma implements PersistDBLog, AreaConcentracaoProgramaAdapter {

	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_AREA_CONCENTRACAO_PROGRAMA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_area_concentracao_programa")
	private long id;

	/** Nome da Área de concentração */
	@Column(name="NM_AREA_CONCENTRACAO_PROGRAMA")
	private String nome;
	
	/** Programa que o registro se encontra vinculado */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_programa")
	private Programa programa;	
	
	/** Data de inclusão do registro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInclusao;	
	
	/** Data de exclusão do registro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
	private Date dataExclusao;	
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Disciplinas que tem associação com a área */
	@OneToMany(fetch = FetchType.LAZY, mappedBy = "areaConcentracaoPrograma")
	private List<DisciplinaAreaConcentracao> disciplinasArea;
	
	/** Linha de pesquisa que tem associação com a área */
	@OneToMany(fetch = FetchType.LAZY, mappedBy = "areaConcentracaoPrograma")
	private List<LinhaPesquisa> linhas;
	
	/** Produção Intelectual que tem associação com a área */
	@OneToMany(fetch = FetchType.LAZY, mappedBy = "areaConcentracao")
	private List<Producao> producoes;
	
	/** Cursos que tem associação com a área */
	@OneToMany(fetch = FetchType.LAZY, mappedBy = "areaConcentracaoPrograma")
	private List<AreaConcentracaoProgramaCurso> areaCursos;
	
	/** Projetos que tem associação com a área */
	@Transient
	private List<ProjetoPesquisa> projetos;
	
	/** Transient que indica seleção */
	@Transient
	private boolean selecionado;
	
	/** Transient que representa as informações de pessoa */
	@Transient
	private Pessoa pessoa;
	
	/** Transient que representa as instituições de ensino vinculadas */
	@Transient
	private InstituicaoEnsino instituicaoEnsino;

	public AreaConcentracaoPrograma(long id){
		this.id = id;
	}
	
	public AreaConcentracaoPrograma(){
		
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

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public boolean getSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public Date getDataInclusao() {
		return dataInclusao;
	}

	public void setDataInclusao(Date dataInclusao) {
		this.dataInclusao = dataInclusao;
	}

	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
	}
	
	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof AreaConcentracaoPrograma){
			return ((AreaConcentracaoPrograma)obj).getId() == id;
		}
		return false;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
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

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public List<DisciplinaAreaConcentracao> getDisciplinasArea() {
		return disciplinasArea;
	}

	public void setDisciplinasArea(List<DisciplinaAreaConcentracao> disciplinasArea) {
		this.disciplinasArea = disciplinasArea;
	}

	public List<LinhaPesquisa> getLinhas() {
		return linhas;
	}

	public void setLinhas(List<LinhaPesquisa> linhas) {
		this.linhas = linhas;
	}

	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}

	public List<AreaConcentracaoProgramaCurso> getAreaCursos() {
		return areaCursos;
	}

	public void setAreaCursos(List<AreaConcentracaoProgramaCurso> areaCursos) {
		this.areaCursos = areaCursos;
	}

	public List<ProjetoPesquisa> getProjetos() {
		return projetos;
	}

	public void setProjetos(List<ProjetoPesquisa> projetos) {
		this.projetos = projetos;
	}

}
