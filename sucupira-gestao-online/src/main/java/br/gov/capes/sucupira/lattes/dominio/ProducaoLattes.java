package br.gov.capes.sucupira.lattes.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="PRODUCAO_LATTES", schema="PPG_INTEGRACAO_LATTES")
public class ProducaoLattes implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_INTEGRACAO_LATTES.SQ_PRODUCAO_LATTES", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PRODUCAO_LATTES")
	private long id;
	
	@Column(name="CD_SEQUENCIA_PRODUCAO_LATTES")
	private String cdSeqProdLattes;
	
	@Lob
	@Column(name="TX_XML_DETALHAMENTO", columnDefinition="CLOB")
	private String xmlProducao;
	
	@Column(name="AN_BASE")
	private int ano;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_NATUREZA_PRODUCAO")
	private TipoProducao tipo;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_TIPO_PRODUCAO")
	private SubtipoProducao subtipo;
	
	@Column(name="DS_TITULO_PRODUCAO")
	private String titulo;
	
	@Column(name="in_grande_colaboracao")
	private Boolean grandeColaboracao;
	
	@Column(name="in_cadastro_todos_autores")
	private Boolean cadastroTodosAutores;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Transient
	private List<AutorProducaoLattes> autoresLattes;
	
	@Transient
	private CurriculoProducaoLattes curriculoProducaoLattes;
	
	@Transient
	private CurriculoLattes curriculo;
	
	@Transient
	private Producao producao;
	
	@Transient
	private FormularioProducao formulario;
	
	@Transient
	private List<AssociacaoProducao> associacoesProducao;
	
	@Transient
	private boolean pendenteProducao;
	
	@Transient
	private boolean pendenteAutor;
	
	public void inicializa(){
		tipo = new TipoProducao();
		subtipo = new SubtipoProducao();
		curriculo = new CurriculoLattes();
		curriculoProducaoLattes = new CurriculoProducaoLattes();
		producao = new Producao();
		autoresLattes = new ArrayList<AutorProducaoLattes>();
		associacoesProducao = new ArrayList<AssociacaoProducao>();
	}
	
	public void populaProducaoIntelectual(){
		producao = new Producao();
		producao.setIdProducaoLattes(Long.parseLong(cdSeqProdLattes));
		producao.setFormulario(formulario);
		producao.setTipo(tipo);
		producao.setSubtipo(subtipo);
		producao.setNome(titulo);
		producao.setDataProducao(CalendarUtil.criarData(ano+"", "yyyy"));
		producao.setAutores(new ArrayList<AutorProducao>());
		
		if(ValidatorUtil.isNotEmpty(autoresLattes))
			for(AutorProducaoLattes a : autoresLattes)
				producao.getAutores().add(a.getAutor());
	}
	
	public String getNomeAutores(){
		String nomes = "";
		if(ValidatorUtil.isNotEmpty(autoresLattes)){
			int cont = 0;
			for(AutorProducaoLattes a: autoresLattes){
				cont++;
				nomes += a.getNome();
				if(cont < autoresLattes.size())
					nomes +=" <br/> ";
			}
		}
		
		return nomes;
	}
	
	public boolean isPossuiPeriodico(){
		return producao.getSubtipo() != null && producao.getSubtipo().isArtigoEmPeriodico();
	}
	
	public String getNomePeriodico(){
		String nome = new String();
		
		if(producao != null){
			if(producao.getSubtipo() != null && producao.getSubtipo().isArtigoEmPeriodico()){
				for(ItemFormularioProducao item : producao.getFormulario().getItens()){
					if(item.getCampoLattes() != null && item.getCampoLattes().trim().equals("ISSN")){
						nome += item.getValor();
						break;
					}
				}
			}
		}
		
		return nome;
	}
	
	public boolean isJaImportada(){
		return ValidatorUtil.isNotEmpty(curriculoProducaoLattes) 
			&& ValidatorUtil.isNotEmpty(curriculoProducaoLattes.getProducao());
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getCdSeqProdLattes() {
		return cdSeqProdLattes;
	}

	public void setCdSeqProdLattes(String cdSeqProdLattes) {
		this.cdSeqProdLattes = cdSeqProdLattes;
	}

	public String getXmlProducao() {
		return xmlProducao;
	}

	public void setXmlProducao(String xmlProducao) {
		this.xmlProducao = xmlProducao;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}
	
	public TipoProducao getTipo() {
		return tipo;
	}

	public void setTipo(TipoProducao tipo) {
		this.tipo = tipo;
	}

	public SubtipoProducao getSubtipo() {
		return subtipo;
	}

	public void setSubtipo(SubtipoProducao subtipo) {
		this.subtipo = subtipo;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public CurriculoLattes getCurriculo() {
		return curriculo;
	}

	public void setCurriculo(CurriculoLattes curriculo) {
		this.curriculo = curriculo;
	}

	public CurriculoProducaoLattes getCurriculoProducaoLattes() {
		return curriculoProducaoLattes;
	}

	public void setCurriculoProducaoLattes(CurriculoProducaoLattes curriculoProducaoLattes) {
		this.curriculoProducaoLattes = curriculoProducaoLattes;
	}

	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
	}

	public List<AutorProducaoLattes> getAutoresLattes() {
		return autoresLattes;
	}

	public void setAutoresLattes(List<AutorProducaoLattes> autoresLattes) {
		this.autoresLattes = autoresLattes;
	}

	public FormularioProducao getFormulario() {
		return formulario;
	}

	public void setFormulario(FormularioProducao formulario) {
		this.formulario = formulario;
	}

	public List<AssociacaoProducao> getAssociacoesProducao() {
		return associacoesProducao;
	}

	public void setAssociacoesProducao(List<AssociacaoProducao> associacoesProducao) {
		this.associacoesProducao = associacoesProducao;
	}

	public Boolean getCadastroTodosAutores() {
		return cadastroTodosAutores;
	}

	public void setCadastroTodosAutores(Boolean cadastroTodosAutores) {
		this.cadastroTodosAutores = cadastroTodosAutores;
	}

	public Boolean getGrandeColaboracao() {
		return grandeColaboracao;
	}

	public void setGrandeColaboracao(Boolean grandeColaboracao) {
		this.grandeColaboracao = grandeColaboracao;
	}

	public boolean isPendenteProducao() {
		return pendenteProducao;
	}

	public void setPendenteProducao(boolean pendenteProducao) {
		this.pendenteProducao = pendenteProducao;
	}

	public boolean isPendenteAutor() {
		return pendenteAutor;
	}

	public void setPendenteAutor(boolean pendenteAutor) {
		this.pendenteAutor = pendenteAutor;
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
		
		if(this.getCdSeqProdLattes() == null
			|| this.getTitulo() == null 
			|| this.getTipo() == null 
			|| this.getSubtipo() == null)
			return false;
		
		if(obj instanceof ProducaoLattes){
			ProducaoLattes producaoComparate = ((ProducaoLattes)obj);
			
			if(producaoComparate.getCdSeqProdLattes() == null
				||producaoComparate.getTitulo() == null 
				|| producaoComparate.getTipo() == null 
				|| producaoComparate.getSubtipo() == null)
				return false;
			
			if(this.getAno() == producaoComparate.getAno()
				&& this.getCdSeqProdLattes().trim().equals(producaoComparate.getCdSeqProdLattes().trim())
				&& this.getTitulo().trim().equals(producaoComparate.getTitulo().trim())
				&& this.getTipo().equals(producaoComparate.getTipo())
				&& this.getSubtipo().equals(producaoComparate.getSubtipo()))
				return true;
		}
		
		return false;
	}
	
}