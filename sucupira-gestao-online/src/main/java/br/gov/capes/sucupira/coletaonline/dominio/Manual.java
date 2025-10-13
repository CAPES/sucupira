package br.gov.capes.sucupira.coletaonline.dominio;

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

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ArquivoUtil;

/**
 * Entidade que representa um manual
 * 
 * @author Rafael Amorim
 *
 */

@Entity
@Table(name="manual", schema="ppg_online")
public class Manual implements PersistDBLog {
	
	public static final long TAMANHO_MAXIMO_ARQUIVO_BYTE = ArquivoUtil.mbyteToByte(400);
	
	public static final List<String> EXTENSOES_COMPATIVEIS = new ArrayList<String>(){
		{
			add("doc");add("docx");add("odt");add("pdf");add("avi");add("mpeg");add("wmv");add("3ac");add("mp4");add("rar");add("zip");
		}
	};

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_online.sq_manual", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_manual")
	private long id;
	
	/** Representa o tipo de manual */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_manual")
	private TipoManual tipoManual;
	
	/** Identificador do documento */
	@Column(name="id_documento")
	private long idArquivo;
	
	/** Usuário que realzou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data do cadastro do manual */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_cadastro")
	private Date dhCadastro;
	
	/** Data e hora da última alteração */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica a descrição do manual */
	@Column(name="ds_manual")
	private String descricao;
	
	/** Indica se o manual é públicado*/
	@Column(name="in_publicado")
	private boolean publicado;
	
	/** Indica se o manual é públicado*/
	@Column(name="IN_PORTAL_PUBLICO")
	private boolean portalPublico; 
	
	/** Indica se o manual será visível no portal público*/
	@Column(name="IN_COORDENADOR_PPG")
	private boolean portalCoordPpg; 
	
	/** Indica se o manual será visível no portal de coordenador de ppg*/
	@Column(name="IN_COORDENADOR_AREA")
	private boolean portalCoordArea; 
	
	/** Indica se o manual será visível no portal da insituição de ensino*/
	@Column(name="IN_IES")
	private boolean portalIes; 
	
	/** Indica o número do manual*/
	@Column(name="NR_MANUAL")
	private Integer nrManual; 
	
	/** Indica o ano do manual*/
	@Column(name="AN_MANUAL")
	private Integer anoManual; 
	
	/** Indica as palavras-chave do manual*/
	@Column(name="tx_palavra_chave")
	private String palavrasChave;
	
	/** Indica se o documento deve ser apresentado no módulo "Conheça a Avaliação" do portal público */
	@Column(name="IN_AVALIACAO")
	private boolean isModuloAvaliacao; 
	
	/** Indica se o documento deve ser apresentado no módulo "Cursos avaliados e reconhecidos" do portal público */
	@Column(name="IN_CURSOS_AVALIADOS")
	private boolean isModuloCursosAvaliados; 
	
	/** Indica se o documento deve ser apresentado no módulo "Coleta Capes" do portal público */
	@Column(name="IN_COLETA_CAPES")
	private boolean isModuloColeta; 
	
	/** Indica se o documento deve ser apresentado no módulo "Avaliação Quadrienal" do portal público */
	@Column(name="IN_AVALIACAO_QUADRIENAL")
	private boolean isModuloAvaliacaoQuadrienal; 
	
	/** Indica se o documento deve ser apresentado no módulo "Apcn" do portal público */
	@Column(name="IN_APCN")
	private boolean isModuloApcn; 
	
	/** Indica se o documento deve ser apresentado no módulo "Projeto de Cooperaçoes entre instituições" do portal público */
	@Column(name="IN_PCI")
	private boolean isModuloPci; 
	
	/** Indica se o documento deve ser apresentado no módulo "Qualis" do portal público */
	@Column(name="IN_QUALIS")
	private boolean isModuloQualis; 
	
	/** Indica se o documento deve ser apresentado no módulo "Dados e Estatisticas" do portal público */
	@Column(name="IN_DADOS_ESTATISTICAS")
	private boolean isModuloDadosEstatisticas; 
	
	/** Transient que representa um arquivo */
	@Transient
	private Arquivo arquivo;
	
	/** Transient que representa se um arquivo já foi visualizado*/
	@Transient
	private boolean isVisualizado;
	
	/** Indica se o manual será visível no portal de coordenador adjunto */
	@Column(name="IN_COORDENADOR_ADJUNTO")
	private boolean portalCoordAdjunto;
	
	
	/**
	 * Construtor padrão
	 */
	public Manual() {
		super();
	}
	
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public TipoManual getTipoManual() {
		return tipoManual;
	}
	public void setTipoManual(TipoManual tipoManual) {
		this.tipoManual = tipoManual;
	}
	public long getIdArquivo() {
		return idArquivo;
	}
	public void setIdArquivo(long idArquivo) {
		this.idArquivo = idArquivo;
	}
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}
	public Date getDhCadastro() {
		return dhCadastro;
	}
	public void setDhCadastro(Date dhCadastro) {
		this.dhCadastro = dhCadastro;
	}
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}
	public String getDescricao() {
		return descricao;
	}
	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public boolean isPublicado() {
		return publicado;
	}

	public void setPublicado(boolean publicado) {
		this.publicado = publicado;
	}

	public boolean isPortalPublico() {
		return portalPublico;
	}

	public void setPortalPublico(boolean portalPublico) {
		this.portalPublico = portalPublico;
	}

	public boolean isPortalCoordPpg() {
		return portalCoordPpg;
	}

	public void setPortalCoordPpg(boolean portalCoordPpg) {
		this.portalCoordPpg = portalCoordPpg;
	}

	public boolean isPortalCoordArea() {
		return portalCoordArea;
	}

	public void setPortalCoordArea(boolean portalCoordArea) {
		this.portalCoordArea = portalCoordArea;
	}

	public boolean isPortalIes() {
		return portalIes;
	}

	public void setPortalIes(boolean portalIes) {
		this.portalIes = portalIes;
	}

	public Integer getNrManual() {
		return nrManual;
	}

	public void setNrManual(Integer nrManual) {
		this.nrManual = nrManual;
	}
	
	public String getPalavrasChave() {
		return palavrasChave;
	}

	public void setPalavrasChave(String palavrasChave) {
		this.palavrasChave = palavrasChave;
	}

	public Integer getAnoManual() {
		return anoManual;
	}

	public void setAnoManual(Integer anoManual) {
		this.anoManual = anoManual;
	}

	public boolean isModuloAvaliacao() {
		return isModuloAvaliacao;
	}

	public void setModuloAvaliacao(boolean isModuloAvaliacao) {
		this.isModuloAvaliacao = isModuloAvaliacao;
	}

	public boolean isModuloCursosAvaliados() {
		return isModuloCursosAvaliados;
	}

	public void setModuloCursosAvaliados(boolean isModuloCursosAvaliados) {
		this.isModuloCursosAvaliados = isModuloCursosAvaliados;
	}

	public boolean isModuloColeta() {
		return isModuloColeta;
	}

	public void setModuloColeta(boolean isModuloColeta) {
		this.isModuloColeta = isModuloColeta;
	}

	public boolean isModuloAvaliacaoQuadrienal() {
		return isModuloAvaliacaoQuadrienal;
	}

	public void setModuloAvaliacaoQuadrienal(boolean isModuloAvaliacaoQuadrienal) {
		this.isModuloAvaliacaoQuadrienal = isModuloAvaliacaoQuadrienal;
	}

	public boolean isModuloApcn() {
		return isModuloApcn;
	}

	public void setModuloApcn(boolean isModuloApcn) {
		this.isModuloApcn = isModuloApcn;
	}

	public boolean isModuloPci() {
		return isModuloPci;
	}

	public void setModuloPci(boolean isModuloPci) {
		this.isModuloPci = isModuloPci;
	}

	public boolean isModuloQualis() {
		return isModuloQualis;
	}

	public void setModuloQualis(boolean isModuloQualis) {
		this.isModuloQualis = isModuloQualis;
	}

	public boolean isModuloDadosEstatisticas() {
		return isModuloDadosEstatisticas;
	}

	public void setModuloDadosEstatisticas(boolean isModuloDadosEstatisticas) {
		this.isModuloDadosEstatisticas = isModuloDadosEstatisticas;
	}

	public boolean isVisualizado() {
		return isVisualizado;
	}

	public void setVisualizado(boolean isVisualizado) {
		this.isVisualizado = isVisualizado;
	}

	public boolean isPortalCoordAdjunto() {
		return portalCoordAdjunto;
	}

	public void setPortalCoordAdjunto(boolean portalCoordAdjunto) {
		this.portalCoordAdjunto = portalCoordAdjunto;
	}

	
}
