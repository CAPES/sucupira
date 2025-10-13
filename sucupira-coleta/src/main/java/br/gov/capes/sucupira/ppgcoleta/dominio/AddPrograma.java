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
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;

/**
 * Representa uma foto dos principais dados de programa
 *  
 * @author Jusabe Samuel
 */
@Entity
@Table(name="add_foto_programa", schema="ppg_coleta")
public class AddPrograma implements PersistDBColeta{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_FOTO_PROGRAMA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_foto_programa")
	private long id;
	
	/** Representa a situação de envio da foto no programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa_situacao")
	private AddProgramaSituacao situacaoAtual;
	
	/** Identificador do calendário de evento */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_calendario_evento")
	private CalendarioEvento calendario;
	
	/** Identificador da clientela programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_clientela_programa")
	private ClientelaPrograma clientelaPrograma;
	
	/** Identificador da clientela detalhe período */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_clientela_detalhe_periodo")
	private ClientelaDetalhePeriodo clientelaDetalhePeriodo;
	
	/** Identificador do Programa */
	@Column(name="id_programa")
	private long idPrograma;
	
	/** Indica a data de adição da foto */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_foto")
	private Date dataFoto;
	
	/** Indica o código de programa */
	@Column(name="cd_programa")
	private String codigoPrograma;
	
	/** Indica o nome do programa */
	@Column(name="nm_programa")
	private String nomePrograma;
	
	/** Indica o nome do programa */
	@Column(name="nm_programa_ingles")
	private String nomeProgramaIngles;
	
	/** Indica o nome da modalidade do programa */
	@Column(name="nm_modalidade")
	private String nomeModalidade;
	
	/** Identificador da modalidade */
	@Column(name="id_modalidade")
	private long idModalidade;
	
	/** Indica o nome do tipo de regime letivo */
	@Column(name="nm_tp_regime_letivo_programa")
	private String nomeTipoRegimeLetivo;
	
	/** Identificador da área básica */
	@Column(name="id_area")
	private long idAreaBasica;
	
	/** Indica código de área básica */
	@Column(name="cd_area")
	private String codigoAreaBasica;
	
	/** Indica o nome de área básica */
	@Column(name="nm_area")
	private String nomeAreaBasica;
	
	/** Identificador da área de conhecimento */
	@Column(name="id_grande_area_conhecimento")
	private long idGrandeAreaConhecimento;
	
	/** Indica o código da grande área de conhecimento */
	@Column(name="cd_grande_area_conhecimento")
	private String codigoGrandeAreaConhecimento;
	
	/** Indica o nome da grande área de conhecimento */
	@Column(name="nm_grande_area_conhecimento")
	private String nomeGrandeAreaConhecimento;
	
	/** Identificador da área de avaliação */
	@Column(name="id_area_avaliacao")
	private long idAreaAvaliacao;
	
	/** Indica o nome da área de avaliação */
	@Column(name="nm_area_avaliacao")
	private String nomeAreaAvaliacao;
	
	/** Indica a situação do programa */
	@Column(name="ds_situacao_programa")
	private String situacaoPrograma;
	
	/** Indica a data da situação do programa */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_situacao_programa")
	private Date dataSituacaoPrograma;
	
	/** Indica a observação sobre o programa */
	@Lob
	@Column(name="ds_observacao_programa",columnDefinition="clob")
	private String observacaoPrograma;
	
	/** Indica se o programa é de formação para professores (PROFs) */
	@Column(name="IN_PROGRAMA_FORMACAO")
	private boolean programaFormacao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	//16/11/21 Inicio
	/** Data e hora da última migração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_migracao")
	private Date dhMigracao;
	
	/** Tipo Migração */
	@Column(name="tp_migracao")
	private Long tipoMigracao;

	@Column(name="id_migracao_programa")
	private Long idMigracaoPrograma;
	//fim

	/** Identificador da modalidade de ensino*/
	@Column(name="id_modalidade_ensino")
	private Long idModalidadeEnsino;
	
	/** Indica o nome da modalidade de ensino */
	@Column(name="nm_modalidade_ensino")
	private String nomeModalidadeEnsino;
	
	/** Representa os cursos do programa */
	@OneToMany(mappedBy = "addPrograma", fetch= FetchType.LAZY)
	private List<AddCurso> addCursos;
	
	/** Representa as IES ligadas ao programa */
	@OneToMany(mappedBy = "addPrograma", fetch= FetchType.LAZY)
	private List<AddProgramaIes> addProgramaInstituicoes;
	
	/** Representa o histórico de situação do envio */
	@OneToMany(mappedBy = "addPrograma", fetch= FetchType.LAZY)
	private List<AddProgramaSituacao> situacoes;
	
	@OneToMany(mappedBy = "addPrograma", fetch= FetchType.LAZY)
	private List<AddContexto> addContextos;
	
	/** Corresponde a Ies principal do programa */
	@Transient
	private AddProgramaIes addProgramaIesPrincipal;
	
	@Transient
	private boolean selecionado;
	
	@Transient
	private FilaProcessamento fila;
	
	
	public AddPrograma(){
		
	}
	
	public AddPrograma(long id){
		this.id = id;
	}
	
	/**
	 * Retorna a data de recomendação do programa, baseado na menor data de funcionamento prevista
	 * @return
	 */
	public Date getDataRecomendacao(){
		Date recomendacao = null;
		
		if(ValidatorUtil.isNotEmpty(addCursos)){
			for(AddCurso c : addCursos){
				if(c.getDataRecomendacao() != null && (recomendacao == null || recomendacao.getTime() > c.getDataRecomendacao().getTime()))
					recomendacao = c.getDataRecomendacao();
			}
			
			if(recomendacao == null){
				for(AddCurso c : addCursos){
					if(c.getDataPrevistaFuncionamento() != null && (recomendacao == null || recomendacao.getTime() > c.getDataPrevistaFuncionamento().getTime()))
						recomendacao = c.getDataPrevistaFuncionamento();
				}
			}
		}
		
		return recomendacao;
	}
	
	public String getNomeCodigoPrograma(){
		return nomePrograma + " ("+codigoPrograma+")";
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddProgramaSituacao getSituacaoAtual() {
		return situacaoAtual;
	}

	public void setSituacaoAtual(AddProgramaSituacao situacaoAtual) {
		this.situacaoAtual = situacaoAtual;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendarioEvento) {
		this.calendario = calendarioEvento;
	}

	public ClientelaPrograma getClientelaPrograma() {
		return clientelaPrograma;
	}

	public void setClientelaPrograma(ClientelaPrograma clientelaPrograma) {
		this.clientelaPrograma = clientelaPrograma;
	}

	public ClientelaDetalhePeriodo getClientelaDetalhePeriodo() {
		return clientelaDetalhePeriodo;
	}

	public void setClientelaDetalhePeriodo(ClientelaDetalhePeriodo clientelaDetalhePeriodo) {
		this.clientelaDetalhePeriodo = clientelaDetalhePeriodo;
	}

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public Date getDataFoto() {
		return dataFoto;
	}

	public void setDataFoto(Date dataFoto) {
		this.dataFoto = dataFoto;
	}

	public String getCodigoPrograma() {
		return codigoPrograma;
	}

	public void setCodigoPrograma(String codigoPrograma) {
		this.codigoPrograma = codigoPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getNomeProgramaIngles() {
		return nomeProgramaIngles;
	}

	public void setNomeProgramaIngles(String nomeProgramaIngles) {
		this.nomeProgramaIngles = nomeProgramaIngles;
	}

	public String getNomeModalidade() {
		return nomeModalidade;
	}

	public void setNomeModalidade(String nomeModalidade) {
		this.nomeModalidade = nomeModalidade;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public String getNomeTipoRegimeLetivo() {
		return nomeTipoRegimeLetivo;
	}

	public void setNomeTipoRegimeLetivo(String nomeTipoRegimeLetivo) {
		this.nomeTipoRegimeLetivo = nomeTipoRegimeLetivo;
	}

	public long getIdAreaBasica() {
		return idAreaBasica;
	}

	public void setIdAreaBasica(long idAreaBasica) {
		this.idAreaBasica = idAreaBasica;
	}

	public String getCodigoAreaBasica() {
		return codigoAreaBasica;
	}

	public void setCodigoAreaBasica(String codigoAreaBasica) {
		this.codigoAreaBasica = codigoAreaBasica;
	}

	public String getNomeAreaBasica() {
		return nomeAreaBasica;
	}

	public void setNomeAreaBasica(String nomeAreaBasica) {
		this.nomeAreaBasica = nomeAreaBasica;
	}

	public long getIdGrandeAreaConhecimento() {
		return idGrandeAreaConhecimento;
	}

	public void setIdGrandeAreaConhecimento(long idGrandeAreaConhecimento) {
		this.idGrandeAreaConhecimento = idGrandeAreaConhecimento;
	}

	public String getCodigoGrandeAreaConhecimento() {
		return codigoGrandeAreaConhecimento;
	}

	public void setCodigoGrandeAreaConhecimento(String codigoGrandeAreaConhecimento) {
		this.codigoGrandeAreaConhecimento = codigoGrandeAreaConhecimento;
	}

	public String getNomeGrandeAreaConhecimento() {
		return nomeGrandeAreaConhecimento;
	}

	public void setNomeGrandeAreaConhecimento(String nomeGrandeAreaConhecimento) {
		this.nomeGrandeAreaConhecimento = nomeGrandeAreaConhecimento;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public String getNomeAreaAvaliacao() {
		return nomeAreaAvaliacao;
	}

	public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
		this.nomeAreaAvaliacao = nomeAreaAvaliacao;
	}

	public String getSituacaoPrograma() {
		return situacaoPrograma;
	}

	public void setSituacaoPrograma(String situacaoPrograma) {
		this.situacaoPrograma = situacaoPrograma;
	}

	public Date getDataSituacaoPrograma() {
		return dataSituacaoPrograma;
	}

	public void setDataSituacaoPrograma(Date dataSituacaoPrograma) {
		this.dataSituacaoPrograma = dataSituacaoPrograma;
	}

	public String getObservacaoPrograma() {
		return observacaoPrograma;
	}

	public void setObservacaoPrograma(String observacaoPrograma) {
		this.observacaoPrograma = observacaoPrograma;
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

	public List<AddCurso> getAddCursos() {
		return addCursos;
	}

	public void setAddCursos(List<AddCurso> addCursos) {
		this.addCursos = addCursos;
	}

	public List<AddProgramaSituacao> getSituacoes() {
		return situacoes;
	}

	public void setSituacoes(List<AddProgramaSituacao> situacoes) {
		this.situacoes = situacoes;
	}

	public List<AddProgramaIes> getAddProgramaInstituicoes() {
		return addProgramaInstituicoes;
	}

	public void setAddProgramaInstituicoes(List<AddProgramaIes> addProgramaInstituicoes) {
		this.addProgramaInstituicoes = addProgramaInstituicoes;
	}

	public AddProgramaIes getAddProgramaIesPrincipal() {
		return addProgramaIesPrincipal;
	}

	public void setAddProgramaIesPrincipal(AddProgramaIes addProgramaIesPrincipal) {
		this.addProgramaIesPrincipal = addProgramaIesPrincipal;
	}

	public List<AddContexto> getAddContextos() {
		return addContextos;
	}

	public void setAddContextos(List<AddContexto> addContextos) {
		this.addContextos = addContextos;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public boolean isProgramaFormacao() {
		return programaFormacao;
	}

	public void setProgramaFormacao(boolean programaFormacao) {
		this.programaFormacao = programaFormacao;
	}

	
	
	public Date getDhMigracao() {
		return dhMigracao;
	}

	public void setDhMigracao(Date dhMigracao) {
		this.dhMigracao = dhMigracao;
	}

	

	public Long getTipoMigracao() {
		return tipoMigracao;
	}

	public void setTipoMigracao(Long tipoMigracao) {
		this.tipoMigracao = tipoMigracao;
	}

	public Long getIdMigracaoPrograma() {
		return idMigracaoPrograma;
	}

	public void setIdMigracaoPrograma(Long idMigracaoPrograma) {
		this.idMigracaoPrograma = idMigracaoPrograma;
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
		
		if(obj instanceof AddPrograma){
			if(this.getId() != 0)
				return ((AddPrograma)obj).getId() == this.getId();
		}
		return false;
	}

	public FilaProcessamento getFila() {
		return fila;
	}

	public void setFila(FilaProcessamento fila) {
		this.fila = fila;
	}

	public long getIdModalidadeEnsino() {
		return idModalidadeEnsino;
	}

	public void setIdModalidadeEnsino(Long idModalidadeEnsino) {
		this.idModalidadeEnsino = idModalidadeEnsino;
	}

	public String getNomeModalidadeEnsino() {
		return nomeModalidadeEnsino;
	}

	public void setNomeModalidadeEnsino(String nomeModalidadeEnsino) {
		this.nomeModalidadeEnsino = nomeModalidadeEnsino;
	}
}
