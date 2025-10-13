package br.gov.capes.sucupira.ppgcoleta.dominio;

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

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;

/**
 * Representa uma foto os dados de uma proposta Minter/Dinter
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_minter_dinter", schema="ppg_coleta")
public class AddMinterDinter implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_minter_dinter", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ADD_MINTER_DINTER")
	private long id;
	
	/** Identificador da proposta minter/dinter */
	@Column(name="ID_MINTER_DINTER")
	private long idMinterDinter;
	
	/** Indica a foto do Programa/Instituição Mantenedora. */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_FOTO_PROGRAMA_IES")
	private AddProgramaIes addProgramaIes;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_FOTO_PROGRAMA")
	private AddPrograma addPrograma;
	
	/** Indica o tipo do programa: Minter ou Dinter */
	@Column(name="TP_MINTER_DINTER")
	private long tipoPrograma;
	
	/** Indica o código da proposta */
	@Column(name="CD_PROPOSTA")
	private String codigoProposta;
	
	/** Indica o início da vigência do programa */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO")
	private Date inicio;
	
	/** Indica o fim da vigência do programa */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM")
	private Date fim;

	@Column(name="NR_VAGA_PREVISTO")
	private Long numeroVagasPrevisto;

	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO_PREVISTO")
	private Date inicioPrevisto;

	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_PREVISTO")
	private Date fimPrevisto;

	@Column(name="ID_MUNICIPIO_EXECUCAO")
	private Long idMunicipioExecucao;

	@Column(name="NM_MUNICIPIO_EXECUCAO")
	private String nomeMunicipioExecucao;

	@Column(name="ID_UF_EXECUCAO")
	private Long idUfExecucao;

	@Column(name="NM_UF_EXECUCAO")
	private String nmUfExecucao;

	@Column(name="SG_UF_EXECUCAO")
	private String sgUfExecucao;

	@Column(name="ID_PESSOA_COORD_PROMO")
	private Long idPessoaCoordPromo;

	@Column(name="NM_PESSOA_COORD_PROMO")
	private String nmPessoaCoordPromo;

	@Column(name="ID_TP_IDENT_COORD_PROMO")
	private Long idTpIdentCoordPromo;

	@Column(name="NM_TP_IDENT_COORD_PROMO")
	private String nmTpIdentCoordPromo;

	@Column(name="DS_IDENT_COORD_PROMO")
	private String dsIdentCoordPromo;

	@Column(name="TX_PLANO_ACADEMICO")
	private String planoAcademico;

	@Column(name="TX_INFRAESTRUTURA")
	private String infraestrutura;

	@Column(name="TX_CRONOGRAMA")
	private String cronograma;

	@Column(name="TX_OBSERVACOES")
	private String observacoes;

	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica o tipo do programa. */
	@Transient
	private TipoMinterDinter tipo;

	@OneToMany(mappedBy = "addMinterDinter", fetch=FetchType.LAZY)
	private List<AddMinterDinterInstituicao> instituicoes;
	
	/**
	 * Construtor
	 */
	public AddMinterDinter(){
		this.addPrograma = new AddPrograma();
		this.addProgramaIes = new AddProgramaIes();
	}
	
	public AddMinterDinter(long id){
		this.id = id;
	}
	
	/**
	 * Retorna com a descrição do Programa
	 * 
	 * @return
	 */
	public String getDescricao(){
		tipo = new TipoMinterDinter(tipoPrograma);
		return "(" + tipo.getDescricao() + ") " + codigoProposta;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdMinterDinter() {
		return idMinterDinter;
	}

	public void setIdMinterDinter(long idMinterDinter) {
		this.idMinterDinter = idMinterDinter;
	}

	public AddProgramaIes getAddProgramaIes() {
		return addProgramaIes;
	}

	public void setAddProgramaIes(AddProgramaIes addProgramaIes) {
		this.addProgramaIes = addProgramaIes;
	}

	public long getTipoPrograma() {
		return tipoPrograma;
	}

	public void setTipoPrograma(long tipoPrograma) {
		this.tipoPrograma = tipoPrograma;
	}

	public String getCodigoProposta() {
		return codigoProposta;
	}

	public void setCodigoProposta(String codigoProposta) {
		this.codigoProposta = codigoProposta;
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public Date getFim() {
		return fim;
	}

	public void setFim(Date fim) {
		this.fim = fim;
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

	public TipoMinterDinter getTipo() {
		tipo = new TipoMinterDinter((int)tipoPrograma);
		return tipo;
	}

	public void setTipo(TipoMinterDinter tipo) {
		this.tipo = tipo;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

	public List<AddMinterDinterInstituicao> getInstituicoes() {
		return instituicoes;
	}

	public void setInstituicoes(List<AddMinterDinterInstituicao> instituicoes) {
		this.instituicoes = instituicoes;
	}

	public Long getNumeroVagasPrevisto() {
		return numeroVagasPrevisto;
	}

	public void setNumeroVagasPrevisto(Long numeroVagasPrevisto) {
		this.numeroVagasPrevisto = numeroVagasPrevisto;
	}

	public Date getInicioPrevisto() {
		return inicioPrevisto;
	}

	public void setInicioPrevisto(Date inicioPrevisto) {
		this.inicioPrevisto = inicioPrevisto;
	}

	public Date getFimPrevisto() {
		return fimPrevisto;
	}

	public void setFimPrevisto(Date fimPrevisto) {
		this.fimPrevisto = fimPrevisto;
	}

	public Long getIdMunicipioExecucao() {
		return idMunicipioExecucao;
	}

	public void setIdMunicipioExecucao(Long idMunicipioExecucao) {
		this.idMunicipioExecucao = idMunicipioExecucao;
	}

	public String getNomeMunicipioExecucao() {
		return nomeMunicipioExecucao;
	}

	public void setNomeMunicipioExecucao(String nomeMunicipioExecucao) {
		this.nomeMunicipioExecucao = nomeMunicipioExecucao;
	}

	public Long getIdUfExecucao() {
		return idUfExecucao;
	}

	public void setIdUfExecucao(Long idUfExecucao) {
		this.idUfExecucao = idUfExecucao;
	}

	public String getNmUfExecucao() {
		return nmUfExecucao;
	}

	public void setNmUfExecucao(String nmUfExecucao) {
		this.nmUfExecucao = nmUfExecucao;
	}

	public String getSgUfExecucao() {
		return sgUfExecucao;
	}

	public void setSgUfExecucao(String sgUfExecucao) {
		this.sgUfExecucao = sgUfExecucao;
	}

	public Long getIdPessoaCoordPromo() {
		return idPessoaCoordPromo;
	}

	public void setIdPessoaCoordPromo(Long idPessoaCoordPromo) {
		this.idPessoaCoordPromo = idPessoaCoordPromo;
	}

	public String getNmPessoaCoordPromo() {
		return nmPessoaCoordPromo;
	}

	public void setNmPessoaCoordPromo(String nmPessoaCoordPromo) {
		this.nmPessoaCoordPromo = nmPessoaCoordPromo;
	}

	public Long getIdTpIdentCoordPromo() {
		return idTpIdentCoordPromo;
	}

	public void setIdTpIdentCoordPromo(Long idTpIdentCoordPromo) {
		this.idTpIdentCoordPromo = idTpIdentCoordPromo;
	}

	public String getNmTpIdentCoordPromo() {
		return nmTpIdentCoordPromo;
	}

	public void setNmTpIdentCoordPromo(String nmTpIdentCoordPromo) {
		this.nmTpIdentCoordPromo = nmTpIdentCoordPromo;
	}

	public String getDsIdentCoordPromo() {
		return dsIdentCoordPromo;
	}

	public void setDsIdentCoordPromo(String dsIdentCoordPromo) {
		this.dsIdentCoordPromo = dsIdentCoordPromo;
	}

	public String getPlanoAcademico() {
		return planoAcademico;
	}

	public void setPlanoAcademico(String planoAcademico) {
		this.planoAcademico = planoAcademico;
	}

	public String getInfraestrutura() {
		return infraestrutura;
	}

	public void setInfraestrutura(String infraestrutura) {
		this.infraestrutura = infraestrutura;
	}

	public String getCronograma() {
		return cronograma;
	}

	public void setCronograma(String cronograma) {
		this.cronograma = cronograma;
	}

	public String getObservacoes() {
		return observacoes;
	}

	public void setObservacoes(String observacoes) {
		this.observacoes = observacoes;
	}
}
