package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.coletaonline.dto.TrabalhoConclusaoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;

/**
 * Entidade que representa um docente
 * 
 * @author Thiago Adelino
 *
 */

@Entity
@Table(name="docente", schema="ppg_online")
public class Docente implements PersistDBLog, IPessoaCategoriaMembro {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_DOCENTE", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_docente")
	private long id;
	
	/** Representa o relacionamento pessoa do Docente */
	@ManyToOne
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamentoPessoa;
	
	/** Indica o programa de pós-graduação da Instituição de Ensino */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_programa_instituicao_ensino")
	private ProgramaInstituicaoEnsino programaInstituicaoEnsino;
	
	/** Indica o programa a que o docente pertence*/
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	/** Indica a data de cadastro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Indica a data última importação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_importacao")
	private Date dataUltimaImportacao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o relacionamento de ocorrência */
	@OneToMany(mappedBy="docente",fetch=FetchType.LAZY)
	private List<DocenteRelacionamentoCategoria> categorias;

    /** Associação do docente junto a programas minter dinter */
    @OneToMany(fetch=FetchType.LAZY, mappedBy="docente")
    private List<AssociacaoDocenteMinterDinter> associacaoDocenteMinterDinters;
    
    @Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_DOCENTE_IES")
	private DocenteIes associacaoIesDocenteAtual;
    

    /** Representa uma coleção de associações de Docente com a IES */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="docente")
	@OrderBy(value="dh_fim")
	private List<DocenteIes> associacoesDocente;

	/** Representa a pessoa física associado ao Docente */ 
	@Transient
	private PessoaFisica pessoaFisica;
	
	@Transient
	private List<DocenteRelacionamentoCategoria> categoriasRemovidas;
	
	/** Transient que representa uma lista de quantitavo de Docente */
	@Transient
	private List<QuantitativoDocente> quantitativosDocente = new ArrayList<QuantitativoDocente>();
	
	/** Transient que representa a categoria Docente */
	@Transient
	private CategoriaDocente categoriaDocente;	
	
	/** Transient que representa a categoria Docente */
	@Transient
	private DocenteRelacionamentoCategoria drc;
	
	/** Transient que representa uma lista Turmas */
	@Transient
	private List<Turma> turmas;
	
	/** Transient que indica o grau academico */
	@Transient
	private GrauAcademico grauAcademico;
	
	/** Transient que representa uma coleção de Docentes vinculados a turma */
	@Transient
	private Collection<DocenteTurma> docentesTurma;
	
	/** Transient que representa o vínculo atual do Docente */
	@Transient
	private VinculoEmprego vinculoAtual;
	
	/** Transient que representa a carga horária de ensino do Docente */
	@Transient
	private String cargaHoraria;
	
	/** Transient que representa um mapa do quantitativo de Docentes */
	@Transient
	private Map<Long, QuantitativoDocente> mapaQuantitativosDocente = new HashMap<Long,QuantitativoDocente>();
	
	/** Transient que representa um mapa com a categoria de Docentes */
	@Transient
	private Map<Long, CategoriaDocente> mapaCategoriaDocente = new HashMap<Long,CategoriaDocente>();
	
	/** Transient que representa um mapa com as produções intelectuais dos Docentes */
	@Transient
	private Map<Long,Producao> mapaProducoesDocente = new HashMap<Long, Producao>();
	
	/** Transient que representa um mapa com os vínculos de emprego do Docente */
	@Transient
	private Map<Long,VinculoEmprego> mapaVinculoEmpregoDocente = new HashMap<Long, VinculoEmprego>();
	
	/** Transient que representa um mapa com os tipos de produção */
	@Transient
	private Map<TipoProducao, Integer> mapaTipoProducaoTotal = new HashMap<TipoProducao,Integer>();
	
	/** Transient que representa um Docente em afastamento */
	@Transient
	private DocenteAfastamento afastamentoAtual;
	
	/** Transient que representa o quantitativo de Docente */
	@Transient
	private QuantitativoDocente quantitativoAtual;
	
	/** Transient que representa o identificador da categoria do Docente */
	@Transient
	private long idRelDocenteCategoria;
	
	/** Transient que representa uma coleção de vínculos de emprego do Docente */
	@Transient
	private Collection<VinculoEmprego> vinculosDeEmprego;
	
	/** Transient que representa uma coleção de Docentes em afastamento */
	@Transient
	private Collection<DocenteAfastamento> afastamentos;
	
	/** Transient que representa uma coleção de Orientações */
	@Transient
	private Collection<Orientacao> orientacoes;
	
	/** Transient que representa uma coleção de projetos de pesquisa */
	@Transient
	private Collection<ProjetoPesquisa> projetos;
	
	/** Transient que representa uma coleção de produções intelectuais */
	@Transient
	private Collection<Producao> producoes;
	
	/** Transient que representa uma coleção de trabalhos de conclusão */
	@Transient
	private Collection<TrabalhoConclusao> trabalhosConclusao;
	
	/** Indica se o docente foi selecionado em uma listagem */
	@Transient
	private boolean selecionado;
	
	/** Quantidade de horas de dedicação semanal na instituição. Usado no projeto minter/dinter */
	@Transient
	private long qtHorasIes;
	
	/** Quantidade de horas de dedicação semanal no programa. Usado no projeto minter/dinter */
	@Transient
	private long qtHorasPrograma;
	
	@Transient
	private SicaBolsaPessoa sicaBolsaPessoa;

	@Transient
    private List<ProgramaMinterDinter> programaMinterDinters;
	
	@Transient
	private List<TrabalhoConclusaoDto> tccs;
	
	@Transient
	private String numeroOrcid;
	
	@Transient 
	private long idVinculoEmprego;
	
	@Transient 
	private Date dtAdmissao;
	
	@Transient
	private Date dtDesligamento;
	
	@Transient
	private String tipoIdentificadorRegistrado;
	
	@Transient
	private String dSIdentificadorRegistrado;
	
	@Transient 
	public long idIES;
	
	@Transient
	private String siglaIES;
	
	@Transient
	private long idDocente;
	
	@Transient
	private long idGrauAcademico;
	
	
	
	
	
	
	public Docente(long id){
		this();
		this.id = id;
	}
	
	public Docente(){
		relacionamentoPessoa = new RelacionamentoPessoa();
		relacionamentoPessoa.setSubPapel(new PapelPessoa());
		relacionamentoPessoa.getSubPapel().setPessoa(new PessoaFisica());
		relacionamentoPessoa.getSubPapel().setTipoPapel(new TipoPapelPessoa());		
		relacionamentoPessoa.setSuperPapel(new PapelPessoa());
		relacionamentoPessoa.getSuperPapel().setPessoa(new InstituicaoEnsino());
		relacionamentoPessoa.getSuperPapel().setTipoPapel(new TipoPapelPessoa());	
		categoriaDocente = new CategoriaDocente();
		grauAcademico = new GrauAcademico();
		pessoaFisica = new PessoaFisica();
		pessoaFisica.setPais(new Pais());
		programa = new Programa();
		associacaoIesDocenteAtual = new DocenteIes();
	}
	
	public void init(){
		associacaoIesDocenteAtual = new DocenteIes();
		associacaoIesDocenteAtual.setRelacionamento(new RelacionamentoPessoa());
		associacaoIesDocenteAtual.getRelacionamento().setSubPapel(new PapelPessoa());
		associacaoIesDocenteAtual.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
		associacaoIesDocenteAtual.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
		
	}
	
	/**
	 * Método responsável por recuperar a categoria do Docente
	 * 
	 * @return
	 */
	public CategoriaDocente getCategoriaDocenteMapa() {
		
		if( ! ValidatorUtil.isEmpty(categoriaDocente)) {
			return categoriaDocente;
		}
		
		Collection<CategoriaDocente> categoriasDocente = new ArrayList<CategoriaDocente>();
		
		categoriasDocente.addAll((Collection<CategoriaDocente>)mapaCategoriaDocente.values());	
		
		Collections.sort((List<CategoriaDocente>)categoriasDocente, new Comparator<CategoriaDocente>() {
			@Override
			public int compare(CategoriaDocente obj1, CategoriaDocente obj2) {					
				return ((Long)obj1.getId()).compareTo(obj2.getId());
			}
			
		});
		
		
		categoriaDocente = categoriasDocente.iterator().next();
		
		return categoriaDocente;
	}
	
	/**
	 * Método responsável por recuperar a titulação do Docente
	 * 
	 * @return
	 */
	public TituloPessoaFisica getTituloMapa() {
		
		if(pessoaFisica.getMapaTitulos().isEmpty()){
			return new TituloPessoaFisica();
		}
		
		if( ! ValidatorUtil.isEmpty(pessoaFisica.getTituloPessoaFisica())) {
			return pessoaFisica.getTituloPessoaFisica();
		}
		
		Collection<TituloPessoaFisica> titulos = new ArrayList<TituloPessoaFisica>();
		
		titulos.addAll((Collection<TituloPessoaFisica>)pessoaFisica.getMapaTitulos().values());	
		
		Collections.sort((List<TituloPessoaFisica>)titulos, new Comparator<TituloPessoaFisica>() {
			@Override
			public int compare(TituloPessoaFisica obj1, TituloPessoaFisica obj2) {					
				return ((Long)obj1.getId()).compareTo(obj2.getId());
			}
			
		});
				
		pessoaFisica.setTituloPessoaFisica((TituloPessoaFisica)titulos.iterator().next());
		
		return pessoaFisica.getTituloPessoaFisica();
		
		
	}
	
	/**
	 * Método responsável por recuperar uma lista dos Docentes com vínculo de emprego
	 * 
	 * @return
	 */
	public List<VinculoEmprego> getVinculosEmpregoMapa() {
		
		if(mapaVinculoEmpregoDocente.isEmpty()){
			return new ArrayList<VinculoEmprego>();
		}
		
		List<VinculoEmprego> vinculos = new ArrayList<VinculoEmprego>();		
		vinculos.addAll((Collection<VinculoEmprego>)mapaVinculoEmpregoDocente.values());		
		Collections.sort(vinculos, new Comparator<VinculoEmprego>() {
			@Override
			public int compare(VinculoEmprego obj1, VinculoEmprego obj2) {
				return ((Long)obj1.getId()).compareTo(obj2.getId());
			}
			
		});
		
		return vinculos;
	}
	
	/**
	 * Método responsável por o quantitativo de Docentes
	 * 
	 * @return
	 */
	public Collection<QuantitativoDocente> getQuantitativosMapa() {
		
		if(mapaQuantitativosDocente.isEmpty()){
			return new ArrayList<QuantitativoDocente>();
		}
		
		if( ! ValidatorUtil.isEmpty(quantitativosDocente)) {
			return quantitativosDocente;
		}		
		
		Collection<QuantitativoDocente> quantitativos = new ArrayList<QuantitativoDocente>();		
		quantitativos.addAll((Collection<QuantitativoDocente>)mapaQuantitativosDocente.values());		
		Collections.sort((List<QuantitativoDocente>)quantitativos, new Comparator<QuantitativoDocente>() {
			@Override
			public int compare(QuantitativoDocente obj1, QuantitativoDocente obj2) {
				return ((Long)obj1.getId()).compareTo(obj2.getId());
			}
			
		});
		
		quantitativosDocente = (List<QuantitativoDocente>)quantitativos;
		return quantitativosDocente;
		
	}
	
	/**
	 * Recupera o nome do Docente
	 * 
	 * @return
	 */
	public String getNome(){
		if(getPapelPessoa() != null && getPapelPessoa().getPessoa() != null)
			return getPapelPessoa().getPessoa().getNmPessoa();
		else if( ! ValidatorUtil.isEmpty(pessoaFisica.getNmPessoa())) {
			return pessoaFisica.getNmPessoa();
		} else {
			return "";
		}
		
	}
	
	public void setNome(String nome){
		if(getPapelPessoa() != null && getPapelPessoa().getPessoa() != null)
			getPapelPessoa().getPessoa().setNmPessoa(nome);		
	}
	
	public Long anoDesativacao() {
		if (ValidatorUtil.isEmpty(categorias))
			return null;
		
		long anoDesativacao = 0;
		
		for (DocenteRelacionamentoCategoria c : categorias) {
			if (ValidatorUtil.isNotEmpty(c.getDtFim())) {
				if (c.getDtFim().after(new Date()))
					return null;
				if (CalendarUtil.getAno(c.getDtFim()) > anoDesativacao)
					anoDesativacao = CalendarUtil.getAno(c.getDtFim());
			} else
				return null;
		}
		
		return anoDesativacao;
	}

	public PapelPessoa getPapelPessoa() {
		return relacionamentoPessoa.getSubPapel();
	}

	public void setPapelPessoa(PapelPessoa papelPessoa) {
		relacionamentoPessoa.setSubPapel(papelPessoa);
	}
	
	public Pessoa getPessoa() {
		return relacionamentoPessoa.getSubPapel().getPessoa();
	}
	
	public void setPessoa(Pessoa pessoa) {
		relacionamentoPessoa.getSubPapel().setPessoa(pessoa);
	}
	
	public String getIes(){
		return relacionamentoPessoa.getSuperPapel().getPessoa().getNmPessoa();
	}
	
	public void setNomeIes(String nomeIes){
		relacionamentoPessoa.getSuperPapel().getPessoa().setNmPessoa(nomeIes);
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public List<QuantitativoDocente> getQuantitativosDocente() {
		return quantitativosDocente;
	}

	public void setQuantitativosDocente(
			List<QuantitativoDocente> quantitativosDocente) {
		this.quantitativosDocente = quantitativosDocente;
	}

	public CategoriaDocente getCategoriaDocente() {
		return categoriaDocente;
	}

	public void setCategoriaDocente(CategoriaDocente categoriaDocente) {
		this.categoriaDocente = categoriaDocente;
	}

	public String getCargaHoraria() {
		return cargaHoraria;
	}

	public void setCargaHoraria(String cargaHoraria) {
		this.cargaHoraria = cargaHoraria;
	}

	public List<Turma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<Turma> turmas) {
		this.turmas = turmas;
	}

	public Map<Long, QuantitativoDocente> getMapaQuantitativosDocente() {
		return mapaQuantitativosDocente;
	}

	public void setMapaQuantitativosDocente(
			Map<Long, QuantitativoDocente> mapaQuantitativosDocente) {
		this.mapaQuantitativosDocente = mapaQuantitativosDocente;
	}

	public Map<Long, CategoriaDocente> getMapaCategoriaDocente() {
		return mapaCategoriaDocente;
	}

	public void setMapaCategoriaDocente(
			Map<Long, CategoriaDocente> mapaCategoriaDocente) {
		this.mapaCategoriaDocente = mapaCategoriaDocente;
	}

	public Map<Long, Producao> getMapaProducoesDocente() {
		return mapaProducoesDocente;
	}

	public void setMapaProducoesDocente(Map<Long, Producao> mapaProducoesDocente) {
		this.mapaProducoesDocente = mapaProducoesDocente;
	}

	public Map<Long, VinculoEmprego> getMapaVinculoEmpregoDocente() {
		return mapaVinculoEmpregoDocente;
	}

	public void setMapaVinculoEmpregoDocente(
			Map<Long, VinculoEmprego> mapaVinculoEmpregoDocente) {
		this.mapaVinculoEmpregoDocente = mapaVinculoEmpregoDocente;
	}

	public Map<TipoProducao, Integer> getMapaTipoProducaoTotal() {
		return mapaTipoProducaoTotal;
	}
	
	public Integer getTotalProducoesTipo(TipoProducao tipo) {
		return mapaTipoProducaoTotal.get(tipo);
	}


	public void setMapaTipoProducaoTotal(
			Map<TipoProducao, Integer> mapaTipoProducaoTotal) {
		this.mapaTipoProducaoTotal = mapaTipoProducaoTotal;
	}
	
	
	public Collection<TipoProducao> getTiposProducaoDoMapa() {
		Collection<TipoProducao> tipos = new ArrayList<TipoProducao>();
		tipos.addAll(mapaTipoProducaoTotal.keySet());
		return tipos;
	}


	public long getId() {
		return id;
	}


	public void setId(long id) {
		this.id = id;
	}


	public RelacionamentoPessoa getRelacionamentoPessoa() {
		return relacionamentoPessoa;
	}


	public void setRelacionamentoPessoa(RelacionamentoPessoa relacionamentoPessoa) {
		this.relacionamentoPessoa = relacionamentoPessoa;
	}


	public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
		return programaInstituicaoEnsino;
	}

	public void setProgramaInstituicaoEnsino(
			ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
	}
	
	public PapelPessoa getSuperPapel() {
		return this.relacionamentoPessoa.getSuperPapel();
	}

	public void setSuperPapel(PapelPessoa superPapel) {
		this.relacionamentoPessoa.setSuperPapel(superPapel);
	}

	public PapelPessoa getSubPapel() {
		return relacionamentoPessoa.getSubPapel();
	}

	public void setSubPapel(PapelPessoa subPapel) {
		this.relacionamentoPessoa.setSubPapel(subPapel);
	}


	public VinculoEmprego getVinculoAtual() {
		return vinculoAtual;
	}


	public void setVinculoAtual(VinculoEmprego vinculoAtual) {
		this.vinculoAtual = vinculoAtual;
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
	public DocenteAfastamento getAfastamentoAtual() {
		return afastamentoAtual;
	}


	public void setAfastamentoAtual(DocenteAfastamento afastamentoAtual) {
		this.afastamentoAtual = afastamentoAtual;
	}


	public QuantitativoDocente getQuantitativoAtual() {
		return quantitativoAtual;
	}


	public void setQuantitativoAtual(QuantitativoDocente quantitativoAtual) {
		this.quantitativoAtual = quantitativoAtual;
	}
	
	public long getIdRelDocenteCategoria() {
		return idRelDocenteCategoria;
	}


	public void setIdRelDocenteCategoria(long idRelDocenteCategoria) {
		this.idRelDocenteCategoria = idRelDocenteCategoria;
	}
	
	/**
	 * Recupera a descrição do Docente
	 * 
	 * @return
	 */
	public String getDescricaoDocente(){
		String descricao = new String();
		
		descricao += getNome();
		
		if(!ValidatorUtil.isEmpty(categoriaDocente))
			descricao += " (" + categoriaDocente.getDenominacao() + ")";
		
		return descricao; 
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
		
		if(obj instanceof Docente){
			if(this.getId() != 0)
				return ((Docente)obj).getId() == this.getId();
		}
		return false;
	}


	public Date getDataCadastro() {
		return dataCadastro;
	}


	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}


	public Collection<VinculoEmprego> getVinculosDeEmprego() {
		return vinculosDeEmprego;
	}


	public void setVinculosDeEmprego(Collection<VinculoEmprego> vinculosDeEmprego) {
		this.vinculosDeEmprego = vinculosDeEmprego;
	}


	public Collection<DocenteAfastamento> getAfastamentos() {
		return afastamentos;
	}


	public void setAfastamentos(Collection<DocenteAfastamento> afastamentos) {
		this.afastamentos = afastamentos;
	}


	public Collection<Orientacao> getOrientacoes() {
		return orientacoes;
	}


	public void setOrientacoes(Collection<Orientacao> orientacoes) {
		this.orientacoes = orientacoes;
	}


	public Collection<ProjetoPesquisa> getProjetos() {
		return projetos;
	}


	public void setProjetos(Collection<ProjetoPesquisa> projetos) {
		this.projetos = projetos;
	}


	public Collection<Producao> getProducoes() {
		return producoes;
	}


	public void setProducoes(Collection<Producao> producoes) {
		this.producoes = producoes;
	}


	public Collection<DocenteTurma> getDocentesTurma() {
		return docentesTurma;
	}


	public void setDocentesTurma(Collection<DocenteTurma> docentesTurma) {
		this.docentesTurma = docentesTurma;
	}


	public Collection<TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}


	public void setTrabalhosConclusao(
			Collection<TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}


	public Date getDataUltimaImportacao() {
		return dataUltimaImportacao;
	}


	public void setDataUltimaImportacao(Date dataUltimaImportacao) {
		this.dataUltimaImportacao = dataUltimaImportacao;
	}

	public List<DocenteRelacionamentoCategoria> getCategorias() {
		return categorias;
	}

	public void setCategorias(List<DocenteRelacionamentoCategoria> categorias) {
		this.categorias = categorias;
	}

	public List<DocenteRelacionamentoCategoria> getCategoriasRemovidas() {
		return categoriasRemovidas;
	}

	public void setCategoriasRemovidas(
			List<DocenteRelacionamentoCategoria> categoriasRemovidas) {
		this.categoriasRemovidas = categoriasRemovidas;
	}
	
	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}
	
	public long getQtHorasIes() {
		return qtHorasIes;
	}

	public void setQtHorasIes(long qtHorasIes) {
		this.qtHorasIes = qtHorasIes;
	}

	public long getQtHorasPrograma() {
		return qtHorasPrograma;
	}

	public void setQtHorasPrograma(long qtHorasPrograma) {
		this.qtHorasPrograma = qtHorasPrograma;
	}

	public DocenteRelacionamentoCategoria getDrc() {
		return drc;
	}

	public void setDrc(DocenteRelacionamentoCategoria drc) {
		this.drc = drc;
	}

	public String getDescricaoCategorias() {
		String descricao = "";
		
		if(ValidatorUtil.isNotEmpty(categorias)) {
			int i = 0;
			for(DocenteRelacionamentoCategoria drc : categorias) {
				i++;
				descricao += "<b>"  + drc.getCategoriaDocente().getDenominacao() + "</b>" + " (" + StringUtil.formataData(drc.getDtInicio()) ;
				if(drc.getDtFim() == null) {
					descricao += ")";
				} else {
					descricao += ", " + StringUtil.formataData(drc.getDtFim()) + ")";
				}
				if(i != categorias.size()) {
					descricao += ", ";
				}
				
			}
		}
		
		return descricao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public SicaBolsaPessoa getSicaBolsaPessoa() {
		return sicaBolsaPessoa;
	}

	public void setSicaBolsaPessoa(SicaBolsaPessoa sicaBolsaPessoa) {
		this.sicaBolsaPessoa = sicaBolsaPessoa;
	}

	public SicaBolsa getSicaBolsa() {
		if(sicaBolsaPessoa != null)
			return sicaBolsaPessoa.getSicaBolsa();
		return null;
	}

	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
	}

    public List<AssociacaoDocenteMinterDinter> getAssociacaoDocenteMinterDinters() {
        return associacaoDocenteMinterDinters;
    }

    public void setAssociacaoDocenteMinterDinters(List<AssociacaoDocenteMinterDinter> associacaoDocenteMinterDinters) {
        this.associacaoDocenteMinterDinters = associacaoDocenteMinterDinters;
    }

    public List<ProgramaMinterDinter> getProgramaMinterDinters() {
        return programaMinterDinters;
    }

    public void setProgramaMinterDinters(List<ProgramaMinterDinter> programaMinterDinters) {
        this.programaMinterDinters = programaMinterDinters;
    }
    
    public boolean isVinculado() {
    	if(ValidatorUtil.isEmpty(categorias))
    		return false;
    	
    	for(DocenteRelacionamentoCategoria categoria : categorias) {
    		if(categoria.getDtFim() == null)
    			return true;
    	}
    	return false;
    }

	public DocenteIes getAssociacaoIesDocenteAtual() {
		return associacaoIesDocenteAtual;
	}

	public void setAssociacaoIesDocenteAtual(DocenteIes associacaoIesDocenteAtual) {
		this.associacaoIesDocenteAtual = associacaoIesDocenteAtual;
	}

	public List<DocenteIes> getAssociacoesDocente() {
		return associacoesDocente;
	}

	public void setAssociacoesDocente(List<DocenteIes> associacoesDocente) {
		this.associacoesDocente = associacoesDocente;
	}

	public List<TrabalhoConclusaoDto> getTccs() {
		return tccs;
	}

	public void setTccs(List<TrabalhoConclusaoDto> tccs) {
		this.tccs = tccs;
	}

	public String getNumeroOrcid() {
		return numeroOrcid;
	}

	public void setNumeroOrcid(String numeroOrcid) {
		this.numeroOrcid = numeroOrcid;
	}

	public long getIdVinculoEmprego() {
		return idVinculoEmprego;
	}

	public void setIdVinculoEmprego(long idVinculoEmprego) {
		this.idVinculoEmprego = idVinculoEmprego;
	}

	public Date getDtAdmissao() {
		return dtAdmissao;
	}

	public void setDtAdmissao(Date dtAdmissao) {
		this.dtAdmissao = dtAdmissao;
	}

	public Date getDtDesligamento() {
		return dtDesligamento;
	}

	public void setDtDesligamento(Date dtDesligamento) {
		this.dtDesligamento = dtDesligamento;
	}

	public String getTipoIdentificadorRegistrado() {
		return tipoIdentificadorRegistrado;
	}

	public void setTipoIdentificadorRegistrado(String tipoIdentificadorRegistrado) {
		this.tipoIdentificadorRegistrado = tipoIdentificadorRegistrado;
	}

	public String getdSIdentificadorRegistrado() {
		return dSIdentificadorRegistrado;
	}

	public void setdSIdentificadorRegistrado(String dSIdentificadorRegistrado) {
		this.dSIdentificadorRegistrado = dSIdentificadorRegistrado;
	}

	public long getIdIES() {
		return idIES;
	}

	public void setIdIES(long idIES) {
		this.idIES = idIES;
	}

	public String getSiglaIES() {
		return siglaIES;
	}

	public void setSiglaIES(String siglaIES) {
		this.siglaIES = siglaIES;
	}

	public long getIdDocente() {
		return idDocente;
	}

	public void setIdDocente(long idDocente) {
		this.idDocente = idDocente;
	}

	public long getIdGrauAcademico() {
		return idGrauAcademico;
	}

	public void setIdGrauAcademico(long idGrauAcademico) {
		this.idGrauAcademico = idGrauAcademico;
	}

	

	
	
	 
	


}