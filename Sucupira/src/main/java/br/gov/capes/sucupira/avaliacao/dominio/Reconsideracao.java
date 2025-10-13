package br.gov.capes.sucupira.avaliacao.dominio;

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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeComArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.avaliacao.helper.ParecerDto;

/**
 * Entidade que representa a reconsideração da proposta
 * 
 * @author Jusabe Samuel, Thalisson Muriel
 *
 */
@Entity
@Table(name="reconsideracao", schema="ppg_avaliacao")
public class Reconsideracao implements PersistDBLog,EntidadeComArquivo{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.sq_reconsideracao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_reconsideracao")
	private long id;
	
	/** Representa os dados preechidos de uma ficha de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao_preenchida")
	private FichaAvaliacaoPreenchida preenchimentoFicha;
	
	/** Representa pessoa física */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoa;
	
	/** Representa o relator do parecer final da reconsideração emitido pelo CTC */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_relator_ctc")
	private PessoaFisica pessoaRelator;

	/** Representa o parecer do coordenador que solicitou a proposta */
	@Lob
	@Column(name="tx_parecer", columnDefinition="clob")
	private String parecer;
	
	/** Representa o parecer do pró-reitor da instituição da proposta */
	@Lob
	@Column(name="tx_parecer_pro_reitor", columnDefinition="clob")
	private String parecerProReitor;
	
	/** Representa a qualidade de dados */
	@Lob
	@Column(name="tx_qualidade_dados", columnDefinition="clob")
	private String qualidadeDados;
	
	/** Indica se o curso de mestrado da proposta foi aprovada */
	@Column(name="in_aprovada_mestrado")
	private Integer aprovadaMestrado;

	/** Representa a nota em relação ao curso de mestrado da proposta */
	@Column(name="vl_nota_mestrado")
	private long notaMestrado;
	
	/** Indica se o curso de doutorado da proposta foi aprovada */
	@Column(name="in_aprovada_doutorado")
	private Integer aprovadaDoutorado;

	/** Representa a nota em relação ao curso de doutorado da proposta */
	@Column(name="vl_nota_doutorado")
	private long notaDoutorado;
	
	/** Indica se o curso de mestrado da proposta foi aprovada pelo CTC*/
	@Column(name="in_aprovada_mestrado_ctc")
	private Integer aprovadaMestradoCtc;

	/** Representa a nota dada pelo CTC em relação ao curso de mestrado da proposta */
	@Column(name="vl_nota_mestrado_ctc")
	private long notaMestradoCtc;
	
	/** Indica se o curso de doutorado da proposta foi aprovada pelo CTC*/
	@Column(name="in_aprovada_doutorado_ctc")
	private Integer aprovadaDoutoradoCtc;

	/** Representa a nota dada pelo CTC em relação ao curso de doutorado da proposta */
	@Column(name="vl_nota_doutorado_ctc")
	private long notaDoutoradoCtc;
	
	/** Representa o item de conceito de mestrado */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_conceito_final_mestrado")
	private ItemGrupoConceito conceitoFinalMestrado;
	
	/** Representa o item de conceito de doutorado */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_conceito_final_doutorado")
	private ItemGrupoConceito conceitoFinalDoutorado;
	
	/** Representa o item de conceito de doutorado */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_conceito_qualidade")
	private ItemGrupoConceito conceitoQualidade;
	
	/** Indica se é um programa elegível */
	@Column(name="in_programa_elegivel")
	private boolean programaElegivel;
	
	/** Representa a justificativa do parecer da avaliação de reconsideração da proposta */
	@Lob
	@Column(name="tx_justificativa", columnDefinition="clob")
	private String justificativa;
	
	/** Representa a justificativa do parecer da avaliação pelo CTC de reconsideração da proposta */
	@Lob
	@Column(name="tx_justificativa_ctc", columnDefinition="clob")
	private String justificativaCtc;
	
	/** Representa um complemento ao parecer dado na avaliação pelo CTC de reconsideração da proposta */
	@Lob
	@Column(name="tx_complemento_ctc", columnDefinition="clob")
	private String complementoCtc;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Dara e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	/** Dara e hora da última alteração */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_disponivel")
	private Date dataDisponivel;
	
	/** Transient que representa os documentos */
	@Transient
	private List<ReconsideracaoDocumento> documentos;
	
	/** Transient que representa uma lista de diligências de reconsideração */
	@Transient
	private List<AbstractDiligencia> diligenciasReconsideracao;
	
	/** Transient que representa uma lista de diligências de reconsideração - CTC */
	@Transient
	private List<AbstractDiligencia> diligenciasReconsideracaoCTC;
	
	/** Transient que representa a comissão de Reconsideracao */
	@Transient
	private List<ContextoRelacionamento> comissaoReconsideracao;
	
	@Transient
	private ParecerDto parecerPrimeiroRelator;
	
	@Transient
	private ParecerDto parecerSegundoRelator;
	
	public void inicializarDados(){
		conceitoFinalMestrado = new ItemGrupoConceito();
		conceitoFinalDoutorado = new ItemGrupoConceito();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public String getParecer() {
		return parecer;
	}

	public void setParecer(String parecer) {
		this.parecer = parecer;
	}

	public String getParecerProReitor() {
		return parecerProReitor;
	}

	public void setParecerProReitor(String parecerProReitor) {
		this.parecerProReitor = parecerProReitor;
	}

	public FichaAvaliacaoPreenchida getPreenchimentoFicha() {
		return preenchimentoFicha;
	}

	public void setPreenchimentoFicha(FichaAvaliacaoPreenchida preenchimentoFicha) {
		this.preenchimentoFicha = preenchimentoFicha;
	}

	public boolean isAprovadaMestrado() {
		return aprovadaMestrado.equals(1);
	}

	public void setAprovadaMestrado(Boolean aprovadaMestrado) {
		this.aprovadaMestrado = aprovadaMestrado ? 1 : 0;
	}
	
	public Integer getAprovadaMestradoB() {
		return aprovadaMestrado;
	}

	public void setAprovadaMestradoB(Integer aprovadaMestrado) {
		this.aprovadaMestrado = aprovadaMestrado;
	}
	
	public long getNotaMestrado() {
		return notaMestrado;
	}

	public void setNotaMestrado(long notaMestrado) {
		this.notaMestrado = notaMestrado;
	}

	public boolean isAprovadaDoutorado() {
		return aprovadaDoutorado.equals(1);
	}

	public void setAprovadaDoutorado(Boolean aprovadaDoutorado) {
		this.aprovadaDoutorado = aprovadaDoutorado ? 1 : 0;
	}
	
	public Integer getAprovadaDoutoradoB() {
		return aprovadaDoutorado;
	}

	public void setAprovadaDoutoradoB(Integer aprovadaDoutorado) {
		this.aprovadaDoutorado = aprovadaDoutorado;
	}

	public long getNotaDoutorado() {
		return notaDoutorado;
	}

	public void setNotaDoutorado(long notaDoutorado) {
		this.notaDoutorado = notaDoutorado;
	}

	public boolean isAprovadaMestradoCtc() {
		return aprovadaMestradoCtc.equals(1);
	}

	public void setAprovadaMestradoCtc(Boolean aprovadaMestradoCtc) {
		this.aprovadaMestradoCtc = aprovadaMestradoCtc ? 1 : 0;
	}
	
	public Integer getAprovadaMestradoCtcB() {
		return aprovadaMestradoCtc;
	}

	public void setAprovadaMestradoCtcB(Integer aprovadaMestradoCtc) {
		this.aprovadaMestradoCtc = aprovadaMestradoCtc;
	}

	public long getNotaMestradoCtc() {
		return notaMestradoCtc;
	}

	public void setNotaMestradoCtc(long notaMestradoCtc) {
		this.notaMestradoCtc = notaMestradoCtc;
	}

	public boolean isAprovadaDoutoradoCtc() {
		return aprovadaDoutoradoCtc.equals(1);
	}

	public void setAprovadaDoutoradoCtc(Boolean aprovadaDoutoradoCtc) {
		this.aprovadaDoutoradoCtc = aprovadaDoutoradoCtc ? 1 : 0;
	}
	
	public Integer getAprovadaDoutoradoCtcB() {
		return aprovadaDoutoradoCtc;
	}

	public void setAprovadaDoutoradoCtcB(Integer aprovadaDoutoradoCtc) {
		this.aprovadaDoutoradoCtc = aprovadaDoutoradoCtc;
	}

	public long getNotaDoutoradoCtc() {
		return notaDoutoradoCtc;
	}

	public void setNotaDoutoradoCtc(long notaDoutoradoCtc) {
		this.notaDoutoradoCtc = notaDoutoradoCtc;
	}

	public ItemGrupoConceito getConceitoFinalMestrado() {
		return conceitoFinalMestrado;
	}

	public void setConceitoFinalMestrado(ItemGrupoConceito conceitoFinalMestrado) {
		this.conceitoFinalMestrado = conceitoFinalMestrado;
	}

	public ItemGrupoConceito getConceitoFinalDoutorado() {
		return conceitoFinalDoutorado;
	}

	public void setConceitoFinalDoutorado(ItemGrupoConceito conceitoFinalDoutorado) {
		this.conceitoFinalDoutorado = conceitoFinalDoutorado;
	}

	public boolean isProgramaElegivel() {
		return programaElegivel;
	}

	public void setProgramaElegivel(
			boolean programaElegivel) {
		this.programaElegivel = programaElegivel;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public String getJustificativaCtc() {
		return justificativaCtc;
	}

	public void setJustificativaCtc(String justificativaCtc) {
		this.justificativaCtc = justificativaCtc;
	}

	public String getComplementoCtc() {
		return complementoCtc;
	}

	public void setComplementoCtc(String complementoCtc) {
		this.complementoCtc = complementoCtc;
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
	
	public List<AbstractDiligencia> getDiligenciasReconsideracao() {
		return diligenciasReconsideracao;
	}

	public void setDiligenciasReconsideracao(
			List<AbstractDiligencia> diligenciasReconsideracao) {
		this.diligenciasReconsideracao = diligenciasReconsideracao;
	}

	public List<AbstractDiligencia> getDiligenciasReconsideracaoCTC() {
		return diligenciasReconsideracaoCTC;
	}

	public void setDiligenciasReconsideracaoCTC(
			List<AbstractDiligencia> diligenciasReconsideracaoCTC) {
		this.diligenciasReconsideracaoCTC = diligenciasReconsideracaoCTC;
	}

	public List<ContextoRelacionamento> getComissaoReconsideracao() {
		return comissaoReconsideracao;
	}

	public void setComissaoReconsideracao(
			List<ContextoRelacionamento> comissaoReconsideracao) {
		this.comissaoReconsideracao = comissaoReconsideracao;
	}

	public Date getDataDisponivel() {
		return dataDisponivel;
	}

	public void setDataDisponivel(Date dataDisponivel) {
		this.dataDisponivel = dataDisponivel;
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
		
		if(obj instanceof Reconsideracao){
			if(this.getId() != 0)
				return ((Reconsideracao)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public String getDescritorArquivo() {
		// TODO Auto-generated method stub
		return null;
	}
	
	public void setDocumentos(List<ReconsideracaoDocumento> documentos) {
		this.documentos = documentos;
	}
	
	public List<ReconsideracaoDocumento> getDocumentos() {
		return documentos;
	}

	@Override
	public List<? extends EntidadeArquivo> getArquivos() {
		// TODO Auto-generated method stub
		return documentos;
	}

	@Override
	public List<? extends EntidadeArquivo> getArquivosRemovidos() {
		// TODO Auto-generated method stub
		return null;
	}

	public ParecerDto getParecerPrimeiroRelator() {
		return parecerPrimeiroRelator;
	}

	public void setParecerPrimeiroRelator(ParecerDto parecerPrimeiroRelator) {
		this.parecerPrimeiroRelator = parecerPrimeiroRelator;
	}

	public ParecerDto getParecerSegundoRelator() {
		return parecerSegundoRelator;
	}

	public void setParecerSegundoRelator(ParecerDto parecerSegundoRelator) {
		this.parecerSegundoRelator = parecerSegundoRelator;
	}

	public ItemGrupoConceito getConceitoQualidade() {
		return conceitoQualidade;
	}

	public void setConceitoQualidade(ItemGrupoConceito conceitoQualidade) {
		this.conceitoQualidade = conceitoQualidade;
	}

	public String getQualidadeDados() {
		return qualidadeDados;
	}

	public void setQualidadeDados(String qualidadeDados) {
		this.qualidadeDados = qualidadeDados;
	}

	public PessoaFisica getPessoaRelator() {
		return pessoaRelator;
	}

	public void setPessoaRelator(PessoaFisica pessoaRelator) {
		this.pessoaRelator = pessoaRelator;
	}
	
}