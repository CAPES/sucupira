package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeComArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * Entidade que representa uma Subdiligência
 * 
 * @author Taeko Elias
 *
 */
@Entity
@Table(name="sub_diligencia", schema="ppg_avaliacao")
public class SubDiligencia implements PersistDBLog,EntidadeComArquivo {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_sub_diligencia", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_sub_diligencia")
	private long id;
	
	/** Representa os dados de diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_diligencia")
	private Diligencia diligencia;
	
	/** Representa o tipo de sub diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_sub_diligencia")
	private TipoSubDiligencia tipoSubDiligencia;
	
	/** Representa a situação de sub diligência */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_situacao_sub_diligencia")
	private SituacaoSubDiligencia situacaoSubDiligencia;
	
	/** Indica a data da visita */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_visita")
	private Date dataVisita;
	
	/** Indica a data de fim da visita */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_fim")
	private Date dataFim;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient responsável pelos documentos referentes a diligência */
	@Transient
	private List<DiligenciaDocumento> documentos;
	
	/** Transient que representa o histórico de diligências */
	@Transient
	private List<SituacaoSubDiligencia> historico;
	
	/** Transient que representa a justificativa de sub diligência */
	@Transient
	private String justificativa;
	
	/** Transient que representa a comissão de diligência */
	@Transient
	private List<RelacionamentoPessoa> comissaoVisita;
	
	@Transient
	private ClientelaVisita clientelaVisita;
	
	@Transient
	private List<Arquivo> documentosAdicionados;
	
	@Transient
	private List<Arquivo> documentosRemovidos;
	
	/**
	 * Inicializa os dados
	 */
	public void inicializarDados(){
		diligencia = new Diligencia();
		tipoSubDiligencia = new TipoSubDiligencia();
		situacaoSubDiligencia = new SituacaoSubDiligencia();
		situacaoSubDiligencia.inicializarDados();
		documentos = new ArrayList<DiligenciaDocumento>();
	}
	
	@Override
	public long getId() {
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public Diligencia getDiligencia() {
		return diligencia;
	}

	public void setDiligencia(Diligencia diligencia) {
		this.diligencia = diligencia;
	}

	public TipoSubDiligencia getTipoSubDiligencia() {
		return tipoSubDiligencia;
	}

	public void setTipoSubDiligencia(TipoSubDiligencia tipoSubDiligencia) {
		this.tipoSubDiligencia = tipoSubDiligencia;
	}

	public SituacaoSubDiligencia getSituacaoSubDiligencia() {
		return situacaoSubDiligencia;
	}

	public void setSituacaoSubDiligencia(SituacaoSubDiligencia situacaoSubDiligencia) {
		this.situacaoSubDiligencia = situacaoSubDiligencia;
	}

	public Date getDataVisita() {
		return dataVisita;
	}

	public void setDataVisita(Date dataVisita) {
		this.dataVisita = dataVisita;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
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

	public List<DiligenciaDocumento> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<DiligenciaDocumento> documentos) {
		this.documentos = documentos;
	}

	public List<SituacaoSubDiligencia> getHistorico() {
		return historico;
	}

	public void setHistorico(List<SituacaoSubDiligencia> historico) {
		this.historico = historico;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof SubDiligencia){
			if(this.getId() != 0)
				return ((SubDiligencia)obj).getId() == this.getId();
		}
		return false;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public List<RelacionamentoPessoa> getComissaoVisita() {
		return comissaoVisita;
	}

	public void setComissaoVisita(List<RelacionamentoPessoa> comissaoVisita) {
		this.comissaoVisita = comissaoVisita;
	}

	@Override
	public String getDescritorArquivo() {
		return diligencia.getNumeroDiligencia()+"_"+diligencia.getAnoDiligencia()+"_"+ tipoSubDiligencia.getNome();
	}

	@Override
	public List<? extends EntidadeArquivo> getArquivos() {
		return documentos;
	}

	@Override
	public List<? extends EntidadeArquivo> getArquivosRemovidos() {
		return null;
	}

	public List<Arquivo> getDocumentosAdicionados() {
		return documentosAdicionados;
	}

	public void setDocumentosAdicionados(List<Arquivo> arquivosAdicionados) {
		this.documentosAdicionados = arquivosAdicionados;
	}

	public List<Arquivo> getDocumentosRemovidos(){
		return documentosRemovidos;
	}
	
	public void setDocumentosRemovidos(List<Arquivo> arquivosRemovidos) {
		this.documentosRemovidos = arquivosRemovidos;
	}

	public ClientelaVisita getClientelaVisita() {
		return clientelaVisita;
	}

	public void setClientelaVisita(ClientelaVisita clientelaVisita) {
		this.clientelaVisita = clientelaVisita;
	}
	
}