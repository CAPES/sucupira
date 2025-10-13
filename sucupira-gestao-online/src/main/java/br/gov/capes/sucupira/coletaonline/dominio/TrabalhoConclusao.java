package br.gov.capes.sucupira.coletaonline.dominio;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Idioma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade que representa um Trabalho de Conclusão
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="trabalho_conclusao", schema="ppg_online")
public class TrabalhoConclusao extends AbstractProducao implements PersistDBLog{	

	/** Usuário que realizou a última alteração */
	private String dsUsuarioUltimaAlteracao;	

	/** Data e hora da última alteração */
	private Date dhUltimaAlteracao;	

	/** Indica o autor do trabalho de conclusão */
	private AutorProducao autorSelecionado;	

	/** Indica o orientador do trabalho de conclusão */
	private TrabalhoConclusaoOrientador orientador;

	/** Representa o idioma da produção */
	private Idioma idioma;

	/** Indica se as produções fazem parte de uma mesma área de concentração */
	private boolean mesmaArea;

	/** Indica a divulgação autorizada de uma produção */
	private boolean divulgacaoAutorizada;

	/** Representa a biblioteca depositária */
	private String dsBibliotecaDepositaria;

	/** Representa o volume */
	private String qtVolume;

	/** Representa a quantidade de páginas */
	private Long qtPagina;

	/** Representa palavras chaves */
	private String txPalavraChave;

	/** Representa palavras chave */
	private String txKeyword;

	/** Representa resumo */
	private String txResumo;

	/** Representa justificativa */
	private String dsJustificativa;

	/** Representa abstração */
	private String txAbstract;

	/** Identificação do arquivo */
	private Long idArquivo;

	/** Representa a atividade de atuação */
	private AtividadeAtuacao atividadeAtuacao;

	/** Programa associado ao trabalho de conclusão */
	protected Programa programa;

	/** Representa uma lista de membros da banca examinadora */
	private List<BancaExaminadora> membrosBancaExaminadora;

	/** Lista de membros da banca examinadora removidos */
	private List<BancaExaminadora> membrosBancaExaminadoraRemovidos;

	/** Lista de financiadores vinculados ao trabalho de conclusão */
	private List<TrabalhoConclusaoFinanciador> financiadores;	

	/** Lista de financiadores removidos vinculados ao trabalho de conclusão */
	private List<TrabalhoConclusaoFinanciador> financiadoresRemovidos;

	/** Representa as produções associadas ao trabalho de conclusão */
	private List<TrabalhoConclusaoProducao> producoesAssociadas;

	/** Representa as produções removidas do trabalho de conclusão */
	private List<TrabalhoConclusaoProducao> producoesRemovidas;

	/** Representa um arquivo */
	private Arquivo arquivo;

	private boolean orienPrincipalPartBanca; 

	public TrabalhoConclusao(){

	}

	public TrabalhoConclusao(long id){
		this.id = id;
	}

	public void init(){
		setIdioma(new Idioma());
		setProducao(new Producao());
		getProducao().setSubtipo(new SubtipoProducao());

		setTipoProducao(new TipoProducao());
		getProducao().setProjeto(new ProjetoPesquisa());

		setAtividadeAtuacao(new AtividadeAtuacao());
		getAtividadeAtuacao().setTipoExpectativaAtuacao(new TipoExpectativaAtuacao());
		getAtividadeAtuacao().setTipoEntidadeAtuacao(new TipoEntidadeAtuacao());
	}

	@Id
	@Column(name="id_trabalho_conclusao")
	public long getId() {
		return this.id;
	}

	@Column(name="id_documento")
	public Long getIdArquivo() {
		return idArquivo;
	}

	public void setIdArquivo(Long idArquivo) {
		this.idArquivo = idArquivo;
	}

	@ManyToOne
	@JoinColumn(name="id_trabalho_conclusao", insertable=false, updatable = false)
	public Producao getProducao() {
		return super.producao;
	}

	@ManyToOne
	@JoinColumn(name="id_tp_producao", referencedColumnName="ID_TP_PRODUCAO")
	public TipoProducao getTipoProducao() {
		return super.tipoProducao;
	}

	/**
	 * AutorSelecionado
	 * @return
	 */
	@Transient
	public AutorProducao getAutorSelecionado() {
		return autorSelecionado;
	}
	public void setAutorSelecionado(AutorProducao autorSelecionado) {
		this.autorSelecionado = autorSelecionado;
	}


	/**
	 * Idioma
	 * @return
	 */
	@ManyToOne
	@JoinColumn(name="id_idioma")
	public Idioma getIdioma() {
		return idioma;
	}
	public void setIdioma(Idioma idioma) {
		this.idioma = idioma;
	}	

	/**
	 * Programa do trabalho de conclusão
	 * @return
	 */
	@ManyToOne
	@JoinColumn(name="id_programa")
	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}	

	/**
	 * InTrabalhoMesmaArea
	 * @return
	 */
	@Column(name="in_trabalho_mesma_area")
	public boolean isMesmaArea() {
		return mesmaArea;
	}

	/**
	 * Divulgação do trabalho autorizada. 
	 * @return
	 */
	@Column(name="in_divulgacao_autorizada")
	public boolean isDivulgacaoAutorizada() {
		return divulgacaoAutorizada;
	}

	public void setDivulgacaoAutorizada(boolean divulgacaoAutorizada) {
		this.divulgacaoAutorizada = divulgacaoAutorizada;
	}

	/**
	 * DsBibliotecaDepositaria
	 * @return
	 */
	@Column(name="ds_biblioteca_depositaria")
	public String getDsBibliotecaDepositaria() {
		return dsBibliotecaDepositaria;
	}
	public void setDsBibliotecaDepositaria(String dsBibliotecaDepositaria) {
		this.dsBibliotecaDepositaria = dsBibliotecaDepositaria;
	}



	/**
	 * QtVolume
	 * @return
	 */
	@Column(name="qt_volume")
	public String getQtVolume() {
		return qtVolume;
	}
	public void setQtVolume(String qtVolume) {
		this.qtVolume = qtVolume;
	}	


	/**
	 * QtPagina
	 * @return
	 */
	@Column(name="qt_pagina")
	public Long getQtPagina() {
		return qtPagina;
	}
	public void setQtPagina(Long qtPagina) {
		this.qtPagina = qtPagina;
	}

	/**
	 * TxPalavraChave
	 * @return
	 */
	@Column(name="tx_palavra_chave")
	public String getTxPalavraChave() {
		return txPalavraChave;
	}
	public void setTxPalavraChave(String txPalavraChave) {
		this.txPalavraChave = txPalavraChave;
	}	

	/**
	 * TxKeyword
	 * @return
	 */
	@Column(name="tx_keyword")
	public String getTxKeyword() {
		return txKeyword;
	}

	public void setTxKeyword(String txKeyword) {
		this.txKeyword = txKeyword;
	}


	/**
	 * 
	 * @return
	 */
	@Column(name="tx_resumo",columnDefinition="CLOB NOT NULL")
	public String getTxResumo() {
		return txResumo;
	}

	public void setTxResumo(String txResumo) {
		this.txResumo = txResumo;
	}

	/**
	 * 
	 * @return
	 */
	@Column(name="ds_justificativa")
	public String getDsJustificativa() {
		return dsJustificativa;
	}

	public void setDsJustificativa(String dsJustificativa) {
			this.dsJustificativa = dsJustificativa;
	}
	/**
	 * TxAbstract
	 * @return
	 */
	@Column(name="tx_abstract",columnDefinition="CLOB")
	public String getTxAbstract() {
		return txAbstract;
	}

	public void setTxAbstract(String txAbstract) {
		this.txAbstract = txAbstract;
	}

	/** Lista de todos os membros da banca exceto o orientador do discente */
	@Transient
	public List<BancaExaminadora> getMembrosBancaSemOrientador() {

		List<BancaExaminadora> lista = new ArrayList<>();
		for (BancaExaminadora b : getMembrosBancaExaminadora()) {
			if (b.getRelacionamentoPessoa().getId() != getOrientador().getRelacionamentoOrientador().getId())
				lista.add(b);
		}

		return lista;
	}

	@OneToMany(fetch = FetchType.LAZY, mappedBy="trabalhoConclusao")
	public List<BancaExaminadora> getMembrosBancaExaminadora() {
		return membrosBancaExaminadora;
	}

	public void setMembrosBancaExaminadora(
			List<BancaExaminadora> membrosBancaExaminadora) {
		this.membrosBancaExaminadora = membrosBancaExaminadora;
	}

	@Transient
	public Collection<BancaExaminadora> getMembrosBancaExaminadoraRemovidos() {
		return membrosBancaExaminadoraRemovidos;
	}

	public void setMembrosBancaExaminadoraRemovidos(
			List<BancaExaminadora> membrosBancaExaminadoraRemovidos) {
		this.membrosBancaExaminadoraRemovidos = membrosBancaExaminadoraRemovidos;
	}

	@OneToMany(fetch = FetchType.LAZY, mappedBy="trabalhoConclusao")
	public List<TrabalhoConclusaoFinanciador> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(
			List<TrabalhoConclusaoFinanciador> financiadores) {
		this.financiadores = financiadores;
	}

	@Transient
	public List<TrabalhoConclusaoFinanciador> getFinanciadoresRemovidos() {
		return financiadoresRemovidos;
	}

	public void setFinanciadoresRemovidos(
			List<TrabalhoConclusaoFinanciador> financiadoresRemovidos) {
		this.financiadoresRemovidos = financiadoresRemovidos;
	}

	@Transient
	public AtividadeAtuacao getAtividadeAtuacao() {
		return atividadeAtuacao;
	}

	public void setAtividadeAtuacao(AtividadeAtuacao atividadeAtuacao) {
		this.atividadeAtuacao = atividadeAtuacao;
	}

	public void setMesmaArea(boolean mesmaArea) {
		this.mesmaArea = mesmaArea;
	}

	@Transient
	public TrabalhoConclusaoOrientador getOrientador() {
		return orientador;
	}

	public void setOrientador(TrabalhoConclusaoOrientador orientador) {
		this.orientador = orientador;
	}

	/* Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	/* Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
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

		if(obj instanceof TrabalhoConclusao){
			if(this.getId() != 0)
				return ((TrabalhoConclusao)obj).getId() == this.getId();
		}
		return false;
	}



	@Transient
	public Arquivo getArquivo() {
		return arquivo;
	}



	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	@Column(name="IN_ORIEN_PRINCIPAL_PART_BANCA")
	public boolean isOrienPrincipalPartBanca() {
		return orienPrincipalPartBanca;
	}

	public void setOrienPrincipalPartBanca(boolean orienPrincipalPartBanca) {
		this.orienPrincipalPartBanca = orienPrincipalPartBanca;
	}

	@OneToMany(fetch = FetchType.LAZY, mappedBy="trabalhoConclusao")
	public List<TrabalhoConclusaoProducao> getProducoesAssociadas() {
		return producoesAssociadas;
	}

	public void setProducoesAssociadas(
			List<TrabalhoConclusaoProducao> producoesAssociadas) {
		this.producoesAssociadas = producoesAssociadas;
	}

	@Transient
	public List<TrabalhoConclusaoProducao> getProducoesRemovidas() {
		return producoesRemovidas;
	}

	public void setProducoesRemovidas(
			List<TrabalhoConclusaoProducao> producoesRemovidas) {
		this.producoesRemovidas = producoesRemovidas;
	}

	/**
	 * Método responsável por preencher os dados faltantes do trabalho de conclusão
	 * para que o salvamento seja possível
	 */
	public void preencherDadosFaltantes() {
		if(isEmpty(txResumo))
			txResumo = "-";
		if(isEmpty(txPalavraChave))
			txPalavraChave = "-";
		if(isEmpty(idioma)){
			idioma = new Idioma();
			idioma.setId(Idioma.ID_PORTUGUES);
		}
	}

	/**
	 * Método responsável por preencher os dados faltantes do trabalho de conclusão
	 * para que o salvamento seja possível
	 */
	public void resetDadosObrigatorios() {
		if(!isEmpty(txResumo) && txResumo.equals("-"))
			txResumo = "";
		if(!isEmpty(txPalavraChave) && txPalavraChave.equals("-"))
			txPalavraChave = "";
		if(!isConsistente() && isEmpty(membrosBancaExaminadora))
			orienPrincipalPartBanca = true;
	}

	/**
	 * Verifica se o trabalho de conclusão é consistente ou não
	 * @return
	 */
	@Transient
	public boolean isConsistente(){
		return getProducao() != null && getProducao().isConsistente();
	}
}
