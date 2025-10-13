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

/**
 * Representa uma foto dos principais dados de linha de pesquisa, projeto e natureza de 
 * pesquisa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_contexto", schema="ppg_coleta")
public class AddContexto implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_contexto", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_contexto")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Representa os principais dados do curso */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_curso")
	private AddCurso addCurso;
	
	/** Identificador da área de concentração */
	@Column(name="id_area_concentracao")
	private Long idAreaConcentracao;
	
	/** Indica o nome da área de concentração */
	@Column(name="nm_area_concentracao")
	private String nomeAreaConcentracao;
	
	/** Indica a data de ínico da área de concentração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio_area_conc")
	private Date dataInicioArea;
	
	/** Indica a data fim da área de concentração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim_area_conc")
	private Date dataFimArea;
	
	/** Identificador da linha de pesquisa */
	@Column(name="id_linha_pesquisa")
	private Long idLinhaPesquisa;
	
	/** Indica o nome da linha de pesquisa */
	@Column(name="nm_linha_pesquisa")
	private String nomeLinhaPesquisa;
	
	/** Indica a descrição da linha de pesquisa */
	@Column(name="ds_linha_pesquisa")
	private String descricaoLinhaPesquisa;
	
	/** Indica a data de ínico da linha de pesquisa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio_linha")
	private Date dataInicioLinha;
	
	/** Indica a data fim da linha de pesquisa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim_linha")
	private Date dataFimLinha;
	
	/** Identificador do Projeto */
	@Column(name="id_projeto")
	private Long idProjeto;
	
	/** Indica o nome do Projeto */
	@Column(name="nm_projeto")
	private String nomeProjeto;
	
	/** Indica a descrição sobre o Projeto */
	@Lob
	@Column(name="ds_projeto",columnDefinition="CLOB")
	private String descricaoProjeto;
	
	/** Indica a quantidade de alunos em especialização */
	@Column(name="qt_aluno_especializacao")
	private long qtdAlunosEspecializacao;
	
	/** Identificador da Natureza de Pesquisa */
	@Column(name="id_natureza_projeto")
	private Long idNaturezaPesquisa;
	
	/** Indica o nome da natureza de Projeto */
	@Column(name="nm_natureza_projeto")
	private String nomeNaturezaProjeto;
	
	/** Indica a data de início */
	@Temporal(TemporalType.DATE)
	@Column(name="dh_inicio")
	private Date dataInicio;
	
	/** Indica a data de fim */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dataFim;
	
	/** Indica a data da situação atual */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_situacao_atual")
	private Date dataSituacaoAtual;
	
	/** Identificador do tipo da situação atual */
	@Column(name="id_tipo_situacao_atual")
	private long idTipoSituacaoAtual;
	
	/** Indica o nome do tipo da situação atual */
	@Column(name="nm_tipo_situacao_atual")
	private String nomeTipoSituacaoAtual;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa os membros de projeto */
	@OneToMany(mappedBy = "addContexto", fetch= FetchType.LAZY)
	private List<AddMembroProjeto> addMembros;
	
	/** Representa os principais dados de associação entre financiador e projeto */
	@OneToMany(mappedBy = "addContexto", fetch= FetchType.LAZY)
	private List<AddFinanciadorProjeto> addFinanciadores;
	
	/** Transient que representa o identificador de curso */
	@Transient
	private long idCurso;
	
	/**
	 * Construtor
	 */
	public AddContexto(){
		
	}
	
	public AddContexto(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddCurso getAddCurso() {
		return addCurso;
	}

	public void setAddCurso(AddCurso addCurso) {
		this.addCurso = addCurso;
	}

	public Long getIdAreaConcentracao() {
		return idAreaConcentracao;
	}

	public void setIdAreaConcentracao(Long idAreaConcentracao) {
		this.idAreaConcentracao = idAreaConcentracao;
	}

	public String getNomeAreaConcentracao() {
		return nomeAreaConcentracao;
	}

	public void setNomeAreaConcentracao(String nomeAreaConcentracao) {
		this.nomeAreaConcentracao = nomeAreaConcentracao;
	}

	public Long getIdLinhaPesquisa() {
		return idLinhaPesquisa;
	}

	public void setIdLinhaPesquisa(Long idLinhaPesquisa) {
		this.idLinhaPesquisa = idLinhaPesquisa;
	}

	public String getNomeLinhaPesquisa() {
		return nomeLinhaPesquisa;
	}

	public void setNomeLinhaPesquisa(String nomeLinhaPesquisa) {
		this.nomeLinhaPesquisa = nomeLinhaPesquisa;
	}

	public String getDescricaoLinhaPesquisa() {
		return descricaoLinhaPesquisa;
	}

	public void setDescricaoLinhaPesquisa(String descricaoLinhaPesquisa) {
		this.descricaoLinhaPesquisa = descricaoLinhaPesquisa;
	}

	public Long getIdProjeto() {
		return idProjeto;
	}

	public void setIdProjeto(Long idProjeto) {
		this.idProjeto = idProjeto;
	}

	public String getNomeProjeto() {
		return nomeProjeto;
	}

	public void setNomeProjeto(String nomeProjeto) {
		this.nomeProjeto = nomeProjeto;
	}

	public String getDescricaoProjeto() {
		return descricaoProjeto;
	}

	public void setDescricaoProjeto(String descricaoProjeto) {
		this.descricaoProjeto = descricaoProjeto;
	}

	public long getQtdAlunosEspecializacao() {
		return qtdAlunosEspecializacao;
	}

	public void setQtdAlunosEspecializacao(long qtdAlunosEspecializacao) {
		this.qtdAlunosEspecializacao = qtdAlunosEspecializacao;
	}

	public Long getIdNaturezaPesquisa() {
		return idNaturezaPesquisa;
	}

	public void setIdNaturezaPesquisa(Long idNaturezaPesquisa) {
		this.idNaturezaPesquisa = idNaturezaPesquisa;
	}

	public String getNomeNaturezaProjeto() {
		return nomeNaturezaProjeto;
	}

	public void setNomeNaturezaProjeto(String nomeNaturezaProjeto) {
		this.nomeNaturezaProjeto = nomeNaturezaProjeto;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public Date getDataSituacaoAtual() {
		return dataSituacaoAtual;
	}

	public void setDataSituacaoAtual(Date dataSituacaoAtual) {
		this.dataSituacaoAtual = dataSituacaoAtual;
	}

	public long getIdTipoSituacaoAtual() {
		return idTipoSituacaoAtual;
	}

	public void setIdTipoSituacaoAtual(long idTipoSituacaoAtual) {
		this.idTipoSituacaoAtual = idTipoSituacaoAtual;
	}

	public String getNomeTipoSituacaoAtual() {
		return nomeTipoSituacaoAtual;
	}

	public void setNomeTipoSituacaoAtual(String nomeTipoSituacaoAtual) {
		this.nomeTipoSituacaoAtual = nomeTipoSituacaoAtual;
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

	public long getIdCurso() {
		return idCurso;
	}

	public void setIdCurso(long idCurso) {
		this.idCurso = idCurso;
	}	
	
	
	public List<AddMembroProjeto> getAddMembros() {
		return addMembros;
	}

	public void setAddMembros(List<AddMembroProjeto> addMembros) {
		this.addMembros = addMembros;
	}

	public List<AddFinanciadorProjeto> getAddFinanciadores() {
		return addFinanciadores;
	}

	public void setAddFinanciadores(List<AddFinanciadorProjeto> addFinanciadores) {
		this.addFinanciadores = addFinanciadores;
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
		
		if(obj instanceof AddContexto){
			if(this.getId() != 0)
				return ((AddContexto)obj).getId() == this.getId();
		}
		return false;
	}

	public Date getDataInicioArea() {
		return dataInicioArea;
	}

	public void setDataInicioArea(Date dataInicioArea) {
		this.dataInicioArea = dataInicioArea;
	}

	public Date getDataFimArea() {
		return dataFimArea;
	}

	public void setDataFimArea(Date dataFimArea) {
		this.dataFimArea = dataFimArea;
	}

	public Date getDataInicioLinha() {
		return dataInicioLinha;
	}

	public void setDataInicioLinha(Date dataInicioLinha) {
		this.dataInicioLinha = dataInicioLinha;
	}

	public Date getDataFimLinha() {
		return dataFimLinha;
	}

	public void setDataFimLinha(Date dataFimLinha) {
		this.dataFimLinha = dataFimLinha;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

}
