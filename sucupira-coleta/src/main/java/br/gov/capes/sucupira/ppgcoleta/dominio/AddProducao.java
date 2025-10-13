package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.Date;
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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

/**
 * Representa uma foto dos principais dados de produção intelectual e trabalho de conslusão
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_producao_intelectual", schema="ppg_coleta")
public class AddProducao implements PersistDBColeta, Comparable<AddProducao>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_PRODUCAO_INTELECTUAL", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_producao_intelectual")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa_ies")
	private AddProgramaIes addProgramaIes;
	
	/** Representa os principais dados de linha de pesquisa, projeto e natureza de pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_contexto")
	private AddContexto addContexto;
	
	/** Identificador da produção */
	@Column(name="id_producao_intelectual")
	private long idProducao;
	
	/** Indica o nome da produção */
	@Column(name="nm_producao")
	private String nome;
	
	/** Indica a data da produção */
	@Column(name="dt_producao")
	private Date dataProducao;
	
	/** Identificador do tipo de produção */
	@Column(name="id_tipo_producao")
	private long idTipoProducao;
	
	/** Indica o tipo de produção */
	@Column(name="nm_tipo_producao")
	private String tipoProducao;
	
	/** Identificador do sub tipo da produção */
	@Column(name="id_subtipo_producao")
	private long idSubtipoProducao;
	
	/** Indica o sub tipo de produção */
	@Column(name="nm_subtipo_producao")
	private String subtipoProducao;
	
	/** Identificador do formulário */
	@Column(name="ID_FORMULARIO_PRODUCAO")
	private long idFormulario;
	
	/** Indica o nome de formulário */
	@Column(name="nm_formulario")
	private String nomeFormulario;
	
	/** Indica se o trabalho está vinculado com produção */
	@Column(name="in_trabalho_vinculado")
	private boolean trabalhoVinculado;
	
	/** Indica a data da produção */
	@Column(name="dt_defesa")
	private Date dataDefesa;
	
	/** Indica o resumo de produção */
	@Column(name="tx_resumo",columnDefinition="clob")
	private String resumo;
	
	/** Indica as palavras chave associada a produção */
	@Column(name="tx_palavra_chave")
	private String palavrasCrave;
	
	/** Indica um texto relacionado à produção */
	@Column(name="tx_abstract",columnDefinition="clob")
	private String textoAbstract;
	
	/** Palavra chave */
	@Column(name="tx_keyword")
	private String keywords;
	
	/** Volume */
	@Column(name="nr_volume")
	private String volume;
	
	/** Indica a quantidade de páginas de produção */
	@Column(name="qt_pagina")
	private long paginas;
	
	/** Identificador do idioma */
	@Column(name="id_idioma")
	private long idIdioma;
	
	/** Indica o idioma da produção */
	@Column(name="ds_idioma")
	private String idioma;
	
	/** Indica a biblioteca depositária */
	@Column(name="ds_biblioteca_depositaria")
	private String bibliotecaDepositaria;
	
	/** Identificador do tipo do vínculo */
	@Column(name="id_tp_vinculo")
	private long idTipoVinculo;
	
	/** Indica o tipo de vínculo */
	@Column(name="nm_tp_vinculo")
	private String tipoVinculo;
	
	/** Identificador da atividade de atuação */
	@Column(name="id_atividade_atuacao")
	private long idAtividadeAtuacao;
	
	/** Indica a atividade de atuação */
	@Column(name="nm_atividade_atuacao")
	private String atividadeAtuacao;
	
	/** Identificador expectativa de atuação */
	@Column(name="id_tp_expectativa_atuacao")
	private long idExpectativaAtuacao;
	
	/** Indica a expectativa de atuação */
	@Column(name="nm_expectativa_atuacao")
	private String expectativaAtuacao;
	
	/** Identificador do tipo de entidade */
	@Column(name="id_tipo_entidade")
	private long idTipoEntidade;
	
	/** Indica o tipo de entidade */
	@Column(name="nm_tp_entidade")
	private String tipoEntidade;
	
	/** Indica se o trabalho é da mesma áreade atuação */
	@Column(name="in_trabalho_mesma_area")
	private boolean trabalhoMesmaArea;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** ID do documento do trabalho de conclusão */
	@Column(name="ID_DOCUMENTO")
	private Long idArquivo;
	
	/** Boolean que diz se o discente autoriza a publicação do trabalho de conclusão */
	@Column(name="IN_DIVULGACAO_AUTORIZADA")
	private boolean divulgacaoAutorizada;
	
	/** Representa os principais dados de autores de produção intelectual */
	@OneToMany(mappedBy = "addProducao", fetch= FetchType.LAZY)
	private List<AddAutorProducao> autores;
	
	/** Representa os principais dados dos membros da banca de trabalho conclusão de curso */
	@OneToMany(mappedBy = "addProducao", fetch= FetchType.LAZY)
	private List<AddBancaProducao> banca;
	
	/** Representa os principais dados de formulário de uma produção intelectual */
	@OneToMany(mappedBy = "addProducao", fetch= FetchType.LAZY)
	private List<AddDetalheProducao> detalhes;
	
	/** Representa os financiadores do produção intelectual */
	@OneToMany(mappedBy = "addProducao", fetch= FetchType.LAZY)
	private List<AddFinanciadorProducao> financiadores;
	
	/** Produções associadas ao trabalho de conclusão*/
	@OneToMany(mappedBy = "addTrabalhoConclusao", fetch= FetchType.LAZY)
	private List<AddTrabalhoProducao> producoesAssociadas;
	
	/** Identifica se o orientador principal participou da banca. */
	@Column(name="in_orient_participou_banca")
	private boolean orienPrincipalPartBanca;
	
	/** Indica se a produção está glosada */
	@Column(name="in_glosa")
	private boolean glosa;
	
	/** Representa os principais dados de produção intelectual e trabalho de conclusão */
	@Transient
	private AddProducao addTrabalhoConclusao;
	
	/** Mapa com transients do qualis */
	@Transient
	private Map<String, Object> transientsQualis;
	
	/** Transient que representa seleção */
	@Transient
	private boolean selecionada;
	
	/** Representa o orientador principal da produção */
	@Transient
	private AddAutorProducao addAutorPrincipal;
	
	@Transient
	private AddOrientacaoTcc addOrientacaoTcc;
	
	@Transient
	private long idProjetoPesquisa;
	
	@Transient
	private long idLinhaPesquisa;
	
	@Transient
	private long idAreaConcentracao;
	
	@Transient
	private long idProgramaOrigemMigracao;
	
	/**
	 * Construtor
	 */
	public AddProducao(){
		
	}
	
	public AddProducao(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddProgramaIes getAddProgramaIes() {
		return addProgramaIes;
	}

	public void setAddProgramaIes(AddProgramaIes addProgramaIes) {
		this.addProgramaIes = addProgramaIes;
	}

	public AddContexto getAddContexto() {
		return addContexto;
	}

	public void setAddContexto(AddContexto addContexto) {
		this.addContexto = addContexto;
	}

	public long getIdProducao() {
		return idProducao;
	}

	public void setIdProducao(long idProducao) {
		this.idProducao = idProducao;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Date getDataProducao() {
		return dataProducao;
	}

	public void setDataProducao(Date dataProducao) {
		this.dataProducao = dataProducao;
	}

	public long getIdTipoProducao() {
		return idTipoProducao;
	}

	public void setIdTipoProducao(long idTipoProducao) {
		this.idTipoProducao = idTipoProducao;
	}

	public String getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(String tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public long getIdSubtipoProducao() {
		return idSubtipoProducao;
	}

	public void setIdSubtipoProducao(long idSubtipoProducao) {
		this.idSubtipoProducao = idSubtipoProducao;
	}

	public String getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(String subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public Date getDataDefesa() {
		return dataDefesa;
	}

	public void setDataDefesa(Date dataDefesa) {
		this.dataDefesa = dataDefesa;
	}

	public String getResumo() {
		return resumo;
	}

	public void setResumo(String resumo) {
		this.resumo = resumo;
	}

	public String getPalavrasCrave() {
		return palavrasCrave;
	}

	public void setPalavrasCrave(String palavrasCrave) {
		this.palavrasCrave = palavrasCrave;
	}

	public String getTextoAbstract() {
		return textoAbstract;
	}

	public void setTextoAbstract(String textoAbstract) {
		this.textoAbstract = textoAbstract;
	}

	public String getKeywords() {
		return keywords;
	}

	public void setKeywords(String keywords) {
		this.keywords = keywords;
	}

	public String getVolume() {
		return volume;
	}

	public void setVolume(String volume) {
		this.volume = volume;
	}

	public long getPaginas() {
		return paginas;
	}

	public void setPaginas(long paginas) {
		this.paginas = paginas;
	}

	public long getIdIdioma() {
		return idIdioma;
	}

	public void setIdIdioma(long idIdioma) {
		this.idIdioma = idIdioma;
	}

	public String getIdioma() {
		return idioma;
	}

	public void setIdioma(String idioma) {
		this.idioma = idioma;
	}

	public String getBibliotecaDepositaria() {
		return bibliotecaDepositaria;
	}

	public void setBibliotecaDepositaria(String bibliotecaDepositaria) {
		this.bibliotecaDepositaria = bibliotecaDepositaria;
	}

	public long getIdTipoVinculo() {
		return idTipoVinculo;
	}

	public void setIdTipoVinculo(long idTipoVinculo) {
		this.idTipoVinculo = idTipoVinculo;
	}

	public String getTipoVinculo() {
		return tipoVinculo;
	}

	public void setTipoVinculo(String tipoVinculo) {
		this.tipoVinculo = tipoVinculo;
	}

	public long getIdAtividadeAtuacao() {
		return idAtividadeAtuacao;
	}

	public void setIdAtividadeAtuacao(long idAtividadeAtuacao) {
		this.idAtividadeAtuacao = idAtividadeAtuacao;
	}

	public String getAtividadeAtuacao() {
		return atividadeAtuacao;
	}

	public void setAtividadeAtuacao(String atividadeAtuacao) {
		this.atividadeAtuacao = atividadeAtuacao;
	}

	public long getIdExpectativaAtuacao() {
		return idExpectativaAtuacao;
	}

	public void setIdExpectativaAtuacao(long idExpectativaAtuacao) {
		this.idExpectativaAtuacao = idExpectativaAtuacao;
	}

	public String getExpectativaAtuacao() {
		return expectativaAtuacao;
	}

	public void setExpectativaAtuacao(String expectativaAtuacao) {
		this.expectativaAtuacao = expectativaAtuacao;
	}

	public long getIdTipoEntidade() {
		return idTipoEntidade;
	}

	public void setIdTipoEntidade(long idTipoEntidade) {
		this.idTipoEntidade = idTipoEntidade;
	}

	public String getTipoEntidade() {
		return tipoEntidade;
	}

	public void setTipoEntidade(String tipoEntidade) {
		this.tipoEntidade = tipoEntidade;
	}

	public boolean isTrabalhoMesmaArea() {
		return trabalhoMesmaArea;
	}

	public void setTrabalhoMesmaArea(boolean trabalhoMesmaArea) {
		this.trabalhoMesmaArea = trabalhoMesmaArea;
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

	public List<AddAutorProducao> getAutores() {
		return autores;
	}

	public void setAutores(List<AddAutorProducao> autores) {
		this.autores = autores;
	}

	public String getNomeFormulario() {
		return nomeFormulario;
	}

	public void setNomeFormulario(String nomeFormulario) {
		this.nomeFormulario = nomeFormulario;
	}

	public AddProducao getAddTrabalhoConclusao() {
		return addTrabalhoConclusao;
	}

	public void setAddTrabalhoConclusao(AddProducao addTrabalhoConclusao) {
		this.addTrabalhoConclusao = addTrabalhoConclusao;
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
		
		if(obj instanceof AddProducao){
			if(this.getId() != 0)
				return ((AddProducao)obj).getId() == this.getId();
		}
		return false;
	}

	public long getIdFormulario() {
		return idFormulario;
	}

	public void setIdFormulario(long idFormulario) {
		this.idFormulario = idFormulario;
	}

	public boolean isTrabalhoVinculado() {
		return trabalhoVinculado;
	}

	public void setTrabalhoVinculado(boolean trabalhoVinculado) {
		this.trabalhoVinculado = trabalhoVinculado;
	}

	public List<AddBancaProducao> getBanca() {
		return banca;
	}

	public void setBanca(List<AddBancaProducao> banca) {
		this.banca = banca;
	}

	public List<AddDetalheProducao> getDetalhes() {
		return detalhes;
	}

	public void setDetalhes(List<AddDetalheProducao> detalhes) {
		this.detalhes = detalhes;
	}

	public boolean getOrienPrincipalPartBanca() {
		return orienPrincipalPartBanca;
	}

	public void setOrienPrincipalPartBanca(boolean orienPrincipalPartBanca) {
		this.orienPrincipalPartBanca = orienPrincipalPartBanca;
	}

	public List<AddTrabalhoProducao> getProducoesAssociadas() {
		return producoesAssociadas;
	}

	public void setProducoesAssociadas(List<AddTrabalhoProducao> producoesAssociadas) {
		this.producoesAssociadas = producoesAssociadas;
	}

	@Override
	public int compareTo(AddProducao o) {
		return nome.compareToIgnoreCase(o.getNome());
	}

	public Map<String, Object> getTransientsQualis() {
		return transientsQualis;
	}

	public void setTransientsQualis(Map<String, Object> transientsQualis) {
		this.transientsQualis = transientsQualis;
	}

	public boolean isSelecionada() {
		return selecionada;
	}

	public void setSelecionada(boolean selecionada) {
		this.selecionada = selecionada;
	}

	public AddAutorProducao getAddAutorPrincipal() {
		return addAutorPrincipal;
	}

	public void setAddAutorPrincipal(AddAutorProducao addAutorPrincipal) {
		this.addAutorPrincipal = addAutorPrincipal;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

	public AddOrientacaoTcc getAddOrientacaoTcc() {
		return addOrientacaoTcc;
	}

	public void setAddOrientacaoTcc(AddOrientacaoTcc addOrientacaoTcc) {
		this.addOrientacaoTcc = addOrientacaoTcc;
	}

	public List<AddFinanciadorProducao> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(List<AddFinanciadorProducao> financiadores) {
		this.financiadores = financiadores;
	}

	public long getIdProjetoPesquisa() {
		return idProjetoPesquisa;
	}

	public void setIdProjetoPesquisa(long idProjetoPesquisa) {
		this.idProjetoPesquisa = idProjetoPesquisa;
	}

	public long getIdLinhaPesquisa() {
		return idLinhaPesquisa;
	}

	public void setIdLinhaPesquisa(long idLinhaPesquisa) {
		this.idLinhaPesquisa = idLinhaPesquisa;
	}

	public long getIdAreaConcentracao() {
		return idAreaConcentracao;
	}

	public void setIdAreaConcentracao(long idAreaConcentracao) {
		this.idAreaConcentracao = idAreaConcentracao;
	}
	
	public boolean isGlosa() {
		return glosa;
	}

	public void setGlosa(boolean glosa) {
		this.glosa = glosa;
	}

	public Long getIdArquivo() {
		return idArquivo;
	}

	public void setIdArquivo(Long idArquivo) {
		this.idArquivo = idArquivo;
	}

	public boolean isDivulgacaoAutorizada() {
		return divulgacaoAutorizada;
	}

	public void setDivulgacaoAutorizada(boolean divulgacaoAutorizada) {
		this.divulgacaoAutorizada = divulgacaoAutorizada;
	}
	
	public Integer getAnoProducao() {
		if (getDataProducao() != null)
			return CalendarUtil.getAno(getDataProducao());
		
		return 0;
	}

	public boolean isTrabalhoConclusao() {
		return idTipoProducao == TipoProducao.TRABALHO_CONCLUSAO;
	}

	public long getIdProgramaOrigemMigracao() {
		return idProgramaOrigemMigracao;
	}

	public void setIdProgramaOrigemMigracao(long idProgramaOrigemMigracao) {
		this.idProgramaOrigemMigracao = idProgramaOrigemMigracao;
	}

}
