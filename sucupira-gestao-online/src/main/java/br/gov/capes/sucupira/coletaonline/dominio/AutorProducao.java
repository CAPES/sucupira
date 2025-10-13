package br.gov.capes.sucupira.coletaonline.dominio;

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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * Entidade que representa um Autor de Produção Intelectual.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="autor", schema="ppg_online")
public class AutorProducao implements PersistDBLog, ICloneable<AutorProducao>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_autor", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_autor")
	private long id;
	
	/** Representa relacionamento pessoa associado ao autor */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_REL_AUTOR")
	private RelacionamentoPessoa relacionamento;
	
	/** Indica a produção vinculada ao autor */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_producao_intelectual")
	private Producao producao;
	
	/** Indica o número de ordem de produção */
	@Column(name="nr_ordem")
	private long numeroOrdem;
	
	/** Indica o número da ordem de inserção do autor no lattes. */
	@Column(name="nr_ordem_lattes")
	private long numeroOrdemLattes;
	
	/** Indica o nome do autor de produção */
	@Column(name="NM_AUTOR")
	private String nomeAutor;
	
	/** Representa nome do autor no padrão ABNT */
	@Column(name="NM_ABNT_AUTOR")	
	private String nomeAbntAutor;	
	
	/** Representa a área de de conhecimento vinculado a produção */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) 
	@ManyToOne
    @JoinColumn(name="ID_AREA_CONHECIMENTO")
	private AreaConhecimento areaConhecimento;
	
	/** Indica a natureza de atuação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) 
	@ManyToOne
    @JoinColumn(name="ID_NATUREZA_ATUACAO")
	private NaturezaAtuacao naturezaAtuacao;
	
	/** Indica o país associado ao autor */
	@ManyToOne
	@JoinColumn(name="ID_PAIS")
	private Pais pais;	
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o identificador do autor associado ao currículo Lattes */
	@Transient
	private long idAutorLattes;
	
	/** Transient que representa seleção */
	@Transient
	private boolean selecionado;
	
	/** Transient que representa associação */
	@Transient
	private boolean associado;
	
	/** Transient que representa desligamento de relacionamento */
	@Transient
	private boolean criarSemRelacionamento;
	
	/** Transient que representa pessoa física */
	@Transient
	private PessoaFisica pessoaFisica;
	
	/** Transienta que indica instituição de ensino associada ao autor */
	@Transient
	private InstituicaoEnsino ies;
	
	/** Transient que representa ao documento */
	@Transient
	private String documento;
	
	@Transient
	private boolean pessoaForaPrograma;

	@Transient
    private Egresso egresso;
	
	/**
	 * Incializa os objetos
	 */
	public AutorProducao(){
		relacionamento = new RelacionamentoPessoa();
		relacionamento.setSubPapel(new PapelPessoa());
		setPessoa(new PessoaFisica());
		setCategoria(new TipoPapelPessoa());
		producao = new Producao();
		ies = new InstituicaoEnsino();
	}

	@Override
	public AutorProducao clone(){
		AutorProducao autorClone = new AutorProducao();
		autorClone.setId(this.id);
		autorClone.setRelacionamento(ValidatorUtil.isNotEmpty(this.relacionamento) ? CloneUtil.clone(this.relacionamento) : null);
		autorClone.setProducao(CloneUtil.clone(this.producao));
		autorClone.setNumeroOrdem(this.numeroOrdem);
		autorClone.setNomeAutor(ValidatorUtil.isNotEmpty(this.nomeAutor) ? this.nomeAutor : null);
		autorClone.setNomeAbntAutor(ValidatorUtil.isNotEmpty(this.nomeAbntAutor) ? this.nomeAbntAutor : null);
		autorClone.setAreaConhecimento(ValidatorUtil.isNotEmpty(this.areaConhecimento) ? CloneUtil.clone(this.areaConhecimento) : null);
		autorClone.setNaturezaAtuacao(ValidatorUtil.isNotEmpty(this.naturezaAtuacao) ? CloneUtil.clone(this.naturezaAtuacao) : null);
		autorClone.setPais(ValidatorUtil.isNotEmpty(this.pais) ? CloneUtil.clone(this.pais) : null);
		return autorClone;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}

	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
	}

	public long getNumeroOrdem() {
		return numeroOrdem;
	}

	public void setNumeroOrdem(long numeroOrdem) {
		this.numeroOrdem = numeroOrdem;
	}
	
	public long getNumeroOrdemLattes() {
		return numeroOrdemLattes;
	}

	public void setNumeroOrdemLattes(long numeroOrdemLattes) {
		this.numeroOrdemLattes = numeroOrdemLattes;
	}

	public Pessoa getPessoa() {
		if(relacionamento != null && relacionamento.getSubPapel() != null)
			return relacionamento.getSubPapel().getPessoa();
		else
			return null;
	}
	
	public void setPessoa(Pessoa pessoa) {
		if(relacionamento == null)
			relacionamento = new RelacionamentoPessoa();
		
		if(relacionamento.getSubPapel() == null)
			relacionamento.setSubPapel(new PapelPessoa());
		
		this.relacionamento.getSubPapel().setPessoa(pessoa);
	}
	
	public String getNome() {
		
		if(!ValidatorUtil.isEmpty(nomeAutor)){
			return nomeAutor;
		}
		
		return relacionamento.getSubPapel().getPessoa().getNmPessoa();
	}
	
	public TipoPapelPessoa getCategoria() {
		if (relacionamento == null || relacionamento.getSubPapel() == null)
			return null;
		
		return relacionamento.getSubPapel().getTipoPapel();
	}
	
	public String getDescricaoCategoria() {
		if (relacionamento.getSubPapel().getTipoPapel().isPosDoc())
			return "Pós-Doc";
		return relacionamento.getSubPapel().getTipoPapel().getDescricao();
	}
	
	public void setCategoria(TipoPapelPessoa categoria) {
		this.relacionamento.getSubPapel().setTipoPapel(categoria);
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
		
		if(obj instanceof AutorProducao){
			if(this.getId() != 0)
				return ((AutorProducao)obj).getId() == this.getId();
		}
		return false;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public boolean isAssociado() {
		return associado;
	}

	public void setAssociado(boolean associado) {
		this.associado = associado;
	}

	public long getIdAutorLattes() {
		return idAutorLattes;
	}

	public void setIdAutorLattes(long idAutorLattes) {
		this.idAutorLattes = idAutorLattes;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public String getNomeAutor() {
		return nomeAutor;
	}

	public void setNomeAutor(String nomeAutor) {
		this.nomeAutor = nomeAutor;
	}

	public String getNomeAbntAutor() {
		return nomeAbntAutor;
	}

	public void setNomeAbntAutor(String nomeAbntAutor) {
		this.nomeAbntAutor = nomeAbntAutor;
	}

	public boolean isCriarSemRelacionamento() {
		return criarSemRelacionamento;
	}

	public void setCriarSemRelacionamento(boolean criarSemRelacionamento) {
		this.criarSemRelacionamento = criarSemRelacionamento;
	}

	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}

	public NaturezaAtuacao getNaturezaAtuacao() {
		return naturezaAtuacao;
	}

	public void setNaturezaAtuacao(NaturezaAtuacao naturezaAtuacao) {
		this.naturezaAtuacao = naturezaAtuacao;
	}

	public Pais getPais() {
		return pais;
	}

	public void setPais(Pais pais) {
		this.pais = pais;
	}

	public String getDocumento() {
		return documento;
	}

	public void setDocumento(String documento) {
		this.documento = documento;
	}

	public boolean isPessoaForaPrograma() {
		return pessoaForaPrograma;
	}

	public void setPessoaForaPrograma(boolean pessoaForaPrograma) {
		this.pessoaForaPrograma = pessoaForaPrograma;
	}

    public Egresso getEgresso() { return egresso;  }

    public void setEgresso(Egresso egresso) {    this.egresso = egresso;  }

}
