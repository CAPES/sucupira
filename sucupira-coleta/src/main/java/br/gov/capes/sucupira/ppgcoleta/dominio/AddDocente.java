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

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa uma foto dos principais dados do docente
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_docente", schema="ppg_coleta")
public class AddDocente implements PersistDBColeta{
	
	private static final long serialVersionUID = 3610307104336436500L;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_docente", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ADD_DOCENTE")
	private long id;
	
	/** Representa os principais dados de programa associado a Instituição de Ensino */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_FOTO_PROGRAMA_IES")
	private AddProgramaIes addProgramaIes;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Indica o identificador do Docente */
	@Column(name="ID_DOCENTE")
	private long idDocente;
	
	/** Indica o identificador da Pessoa */
	@Column(name="ID_PESSOA")
	private long idPessoa;
	
	/** Indica o identificador do Tipo de Documento */
	@Column(name="ID_TP_IDENTIFICADOR_DOCENTE")
	private long idTipoDocumento;
	
	/** Indica o tipo de Documento */
	@Column(name="NM_TP_IDENTIFICADOR_DOCENTE")
	private String tipoDocumento;
	
	/** Indica o número do Documento */
	@Column(name="NR_DOCUMENTO_DOCENTE")
	private String numeroDocumento;
	
	/** Indica o identificador do documento relacionado ao País */
	@Column(name="ID_PAIS_IDENTIFICADOR")
	private long idPaisDocumento;
	
	/** Indica o documento relacionado ao País */
	@Column(name="NM_PAIS_IDENTIFICADOR")
	private String paisDocumento;
	
	/** Indica o nome do Docente */
	@Column(name="NM_DOCENTE")
	private String nome;
	
	/** Indica o nome abreviado do Docente */
	@Column(name="NM_ABNT")
	private String nomeAbnt;
	
	/** Indica o gênero do Docente */
	@Column(name="TP_SEXO_DOCENTE")
	private String sexo;
	
	/** Indica a data de nascimento do Docente */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_NASCIMENTO_DOCENTE")
	private Date dataNascimento;
	
	/** Indica o correio eletrônico do Docente */
	@Column(name="DS_EMAIL_DOCENTE")
	private String email;
	
	/** Indica a identificador da nacionalidade */
	@Column(name="ID_PAIS_NACIONALIDADE_DOCENTE")
	private long idNacionalidade;
	
	/** Indica a nacionalidade do Docente */
	@Column(name="NM_PAIS_NACIONALIDADE_DOCENTE")
	private String nacionalidade;

	/** Identificador do grau da titulação do docente */
	@Column(name="ID_GRAU_ACADEMICO")
	private Long idGrauAcademico;
	
	/** Indica o grau acadêmico da titulação do docente */
	@Column(name="NM_GRAU_ACADEMICO")
	private String nmGrauAcademico;
	
	/** Indica a data de início de titulação do Docente */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO_TITULACAO")
	private Date dataInicioTitulacao;
	
	/** Indica a data do fim da titulação do Docente */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_TITULACAO")
	private Date dataFimTitulacao;
	
	/** Indica o identificador da área de formação */
	@Column(name="ID_AREA_CONHECIMENTO_FORMACAO")
	private long idAreaFormacao;
	
	/** Indica o código da área de formação do Docente */
	@Column(name="CD_AREA_CONHECIMENTO_FORMACAO")
	private String codigoAreaFormacao;
	
	/** Indica o nome da área de formação do Docente */
	@Column(name="NM_AREA_CONHECIMENTO_FORMACAO")
	private String nomeAreaFormacao;
	
	/** Identificador do país da titulação */
	@Column(name="ID_PAIS_IES_TITULACAO")
	private long idPaisIesTitulacao;
	
	/** Indica o nome do país onde o Docente se titulou */
	@Column(name="NM_PAIS_IES_TITULACAO")
	private String paisIesTitulacao;
	
	/** Identificador da Instituição de Ensino da titulação */
	@Column(name="ID_IES_TITULACAO")
	private long idIesTitulacao;
	
	/** Indica a sigla de nome da Instituição de Ensino da titução do Docente */
	@Column(name="SG_IES_TITULACAO")
	private String siglaIesTitulacao;
	
	/** Indica o nome da Instituição de Ensino de titução do Docente */
	@Column(name="NM_IES_TITULACAO")
	private String nomeIesTitulacao;
	
	/** Indica o tipo de vínculo */
	@Column(name="TP_VINCULO")
	private String tipoVinculo;
	
	/** Indica o nome do tipo de vínculo com a Instituição de Ensino */
	@Column(name="NM_TP_VINCULO_IES")
	private String nomeTipoVinculoIes;
	
	/** Indica a data de início do vínculo */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO_VINCULO")
	private Date dataInicioVinculo;
	
	/** Indica a data de fim do vínculo */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_VINCULO")
	private Date dataFimVinculo;
	
	/** Indica o tipo de regime de trabalho */
	@Column(name="TP_REGIME_TRABALHO")
	private String tipoRegimeTrabalho;
	
	/** Indica o regime de trabalho */
	@Column(name="NM_REGIME_TRABALHO")
	private String regimeTrabalho;
	
	/** Indica o tempo de horas do regime de trabalho */
	@Column(name="QT_HORAS_VINCULO")
	private String qtHorasVinculo;
	
	/** Identificador do motivo de afastamento do Docente */
	@Column(name="ID_MOTIVO_AFASTAMENTO")
	private Long idMotivoAfastamento;
	
	/** Indica o motivo de afastamento do Docente */
	@Column(name="DS_MOTIVO_AFASTAMENTO")
	private String motivoAfastamento;
	
	/** Indica a data de início do afastamento */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO_AFASTAMENTO")
	private Date dataInicioAfastamento;
	
	/** Indica a data de fim do afastamento */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_AFASTAMENTO")
	private Date dataFimAfastamento;
	
	/** Indica a carga horária anual de graduação do Docente */
	@Column(name="QT_CARGA_HORARIA_ANUAL_GRAD")
	private long cargaHorariaAnualGraduacao;
	
	/** INdica a orientação do doutorado do Docente */
	@Column(name="QT_ORIENTACAO_DOUTORADO")
	private long qtdOrientacaoDoutorado;
	
	/** Indica a orientação do mestrado do Docente */
	@Column(name="QT_ORIENTACAO_MESTRADO")
	private long qtdOrientacaoMestrado;
	
	/** Indica a orientação do mestrado profissional do Docente */
	@Column(name="QT_ORIENTACAO_MESTRADO_PROF")
	private long qtdOrientacaoMestradoProf;
	
	/** Indica a orientação do doutorado profissional do Docente */
	@Column(name="QT_ORIENTACAO_DOUTORADO_PROF")
	private long qtdOrientacaoDoutoradoProf;
	
	/** Indica a quantidade de Disciplinas */
	@Column(name="QT_DISCIPLINA")
	private long qtdDisciplinas;
	
	/** Indica a quantidade de horas como orientador na iniciação científica de um Docente */
	@Column(name="QT_ORIENTANDO_INICIACAO_CIENTI")
	private long qtdOrientandoIniciacaoCientifica;
	
	/** Indica a quantidade de horas como orientador no projeto final de um Docente */
	@Column(name="QT_ORIENTANDO_PROJETO_FINAL")
	private long qtdOrientandoProjetoFinal;
	
	/** Indica a quantidade de horas como orientador na tutoria pelo Docente */
	@Column(name="QT_ORIENTANDO_TUTORIA")
	private long qtdOrientandoTutoria;
	
	/** Indica o Id da Instituição de Ensino Superior do Afastamento */
	@Column(name="ID_IES_AFASTAMENTO")
	private Long idIesAfastamento;
	
	/** Indica o nome da Instituição de Ensino Superior do Afastamento */
	@Column(name="NM_IES_AFASTAMENTO")
	private String iesAfastamento;
	
	/** Indica a bolsa de produtividade do docente */
	@Column(name="CATEGORIA_BOLSA_PRODUTIVIDADE")
	private String categoriaBolsaProdutividade;
	
	/** Representa o usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa a data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica o número de ORCid */
	@Column(name="NR_ORCID_DOCENTE")
	private String numeroORCid;
	
	@OneToMany(mappedBy = "addDocente", fetch= FetchType.LAZY)
	private List<AddCategoriaDocente> categorias;

    @OneToMany(mappedBy = "addDocente", fetch= FetchType.LAZY)
    private List<AddDocenteMinterDinter> addDocenteMinterDinters;
    
    @OneToMany(mappedBy = "addDocente", fetch= FetchType.LAZY)
    private List<AddDocenteAfastamento> addDocenteAfastamentos;
    
   
	
	/**
	 * Construtor
	 */
	public AddDocente(){
		
	}
	
	public AddDocente(long id){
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

	public String getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(String tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	public String getNumeroDocumento() {
		return numeroDocumento;
	}

	public void setNumeroDocumento(String numeroDocumento) {
		this.numeroDocumento = numeroDocumento;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getSexo() {
		return sexo;
	}

	public void setSexo(String sexo) {
		this.sexo = sexo;
	}
	
	/**
	 * Determina o gênero do Docente
	 * 
	 * @return
	 */
	public String getDescricaoSexo(){
		if(ValidatorUtil.isEmpty(sexo))
			return " ";
		else if(sexo.trim().equalsIgnoreCase("M"))
			return "Masculino";
		else if(sexo.trim().equalsIgnoreCase("F"))
			return "Feminino";
		return " ";
	}

	public Date getDataNascimento() {
		return dataNascimento;
	}

	public void setDataNascimento(Date dataNascimento) {
		this.dataNascimento = dataNascimento;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public long getIdNacionalidade() {
		return idNacionalidade;
	}

	public void setIdNacionalidade(long idNacionalidade) {
		this.idNacionalidade = idNacionalidade;
	}

	public String getNacionalidade() {
		return nacionalidade;
	}

	public void setNacionalidade(String nacionalidade) {
		this.nacionalidade = nacionalidade;
	}

	public Date getDataInicioTitulacao() {
		return dataInicioTitulacao;
	}

	public void setDataInicioTitulacao(Date dataInicioTitulacao) {
		this.dataInicioTitulacao = dataInicioTitulacao;
	}

	public Date getDataFimTitulacao() {
		return dataFimTitulacao;
	}

	public void setDataFimTitulacao(Date dataFimTitulacao) {
		this.dataFimTitulacao = dataFimTitulacao;
	}

	public String getCodigoAreaFormacao() {
		return codigoAreaFormacao;
	}

	public void setCodigoAreaFormacao(String codigoAreaFormacao) {
		this.codigoAreaFormacao = codigoAreaFormacao;
	}

	public String getNomeAreaFormacao() {
		return nomeAreaFormacao;
	}

	public void setNomeAreaFormacao(String nomeAreaFormacao) {
		this.nomeAreaFormacao = nomeAreaFormacao;
	}

	public String getPaisIesTitulacao() {
		return paisIesTitulacao;
	}

	public void setPaisIesTitulacao(String paisIesTitulacao) {
		this.paisIesTitulacao = paisIesTitulacao;
	}

	public long getIdIesTitulacao() {
		return idIesTitulacao;
	}

	public void setIdIesTitulacao(long idIesTitulacao) {
		this.idIesTitulacao = idIesTitulacao;
	}

	public String getSiglaIesTitulacao() {
		return siglaIesTitulacao;
	}

	public void setSiglaIesTitulacao(String siglaIesTitulacao) {
		this.siglaIesTitulacao = siglaIesTitulacao;
	}

	public String getNomeIesTitulacaoMaxima() {
		return nomeIesTitulacao;
	}

	public void setNomeIesTitulacao(String nomeIesTitulacao) {
		this.nomeIesTitulacao = nomeIesTitulacao;
	}

	public Date getDataInicioVinculo() {
		return dataInicioVinculo;
	}

	public void setDataInicioVinculo(Date dataInicioVinculo) {
		this.dataInicioVinculo = dataInicioVinculo;
	}

	public Date getDataFimVinculo() {
		return dataFimVinculo;
	}

	public void setDataFimVinculo(Date dataFimVinculo) {
		this.dataFimVinculo = dataFimVinculo;
	}

	public String getTipoVinculo() {
		return tipoVinculo;
	}

	public void setTipoVinculo(String tipoVinculo) {
		this.tipoVinculo = tipoVinculo;
	}

	public String getRegimeTrabalho() {
		return regimeTrabalho;
	}

	public void setRegimeTrabalho(String regimeTrabalho) {
		this.regimeTrabalho = regimeTrabalho;
	}

	public long getCargaHorariaAnualGraduacao() {
		return cargaHorariaAnualGraduacao;
	}

	public void setCargaHorariaAnualGraduacao(long cargaHorariaAnualGraduacao) {
		this.cargaHorariaAnualGraduacao = cargaHorariaAnualGraduacao;
	}

	public long getQtdOrientacaoDoutorado() {
		return qtdOrientacaoDoutorado;
	}

	public void setQtdOrientacaoDoutorado(long qtdOrientacaoDoutorado) {
		this.qtdOrientacaoDoutorado = qtdOrientacaoDoutorado;
	}

	public long getQtdOrientacaoMestrado() {
		return qtdOrientacaoMestrado;
	}

	public void setQtdOrientacaoMestrado(long qtdOrientacaoMestrado) {
		this.qtdOrientacaoMestrado = qtdOrientacaoMestrado;
	}

	public long getQtdOrientacaoMestradoProf() {
		return qtdOrientacaoMestradoProf;
	}

	public void setQtdOrientacaoMestradoProf(long qtdOrientacaoMestradoProf) {
		this.qtdOrientacaoMestradoProf = qtdOrientacaoMestradoProf;
	}
	
	public long getQtdOrientacaoDoutoradoProf() {
		return qtdOrientacaoDoutoradoProf;
	}

	public void setQtdOrientacaoDoutoradoProf(long qtdOrientacaoDoutoradoProf) {
		this.qtdOrientacaoDoutoradoProf = qtdOrientacaoDoutoradoProf;
	}

	public long getQtdDisciplinas() {
		return qtdDisciplinas;
	}

	public void setQtdDisciplinas(long qtdDisciplinas) {
		this.qtdDisciplinas = qtdDisciplinas;
	}

	public long getQtdOrientandoIniciacaoCientifica() {
		return qtdOrientandoIniciacaoCientifica;
	}

	public void setQtdOrientandoIniciacaoCientifica(
			long qtdOrientandoIniciacaoCientifica) {
		this.qtdOrientandoIniciacaoCientifica = qtdOrientandoIniciacaoCientifica;
	}

	public long getQtdOrientandoProjetoFinal() {
		return qtdOrientandoProjetoFinal;
	}

	public void setQtdOrientandoProjetoFinal(long qtdOrientandoProjetoFinal) {
		this.qtdOrientandoProjetoFinal = qtdOrientandoProjetoFinal;
	}

	public long getQtdOrientandoTutoria() {
		return qtdOrientandoTutoria;
	}

	public void setQtdOrientandoTutoria(long qtdOrientandoTutoria) {
		this.qtdOrientandoTutoria = qtdOrientandoTutoria;
	}

	public String getMotivoAfastamento() {
		return motivoAfastamento;
	}

	public void setMotivoAfastamento(String motivoAfastamento) {
		this.motivoAfastamento = motivoAfastamento;
	}

	public Date getDataInicioAfastamento() {
		return dataInicioAfastamento;
	}

	public void setDataInicioAfastamento(Date dataInicioAfastamento) {
		this.dataInicioAfastamento = dataInicioAfastamento;
	}

	public Date getDataFimAfastamento() {
		return dataFimAfastamento;
	}

	public void setDataFimAfastamento(Date dataFimAfastamento) {
		this.dataFimAfastamento = dataFimAfastamento;
	}

	public long getIdAreaFormacao() {
		return idAreaFormacao;
	}

	public void setIdAreaFormacao(long idAreaFormacao) {
		this.idAreaFormacao = idAreaFormacao;
	}

	public long getIdDocente() {
		return idDocente;
	}

	public void setIdDocente(long idDocente) {
		this.idDocente = idDocente;
	}

	public long getIdPessoa() {
		return idPessoa;
	}

	public void setIdPessoa(long idPessoa) {
		this.idPessoa = idPessoa;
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

	public long getIdTipoDocumento() {
		return idTipoDocumento;
	}

	public void setIdTipoDocumento(long idTipoDocumento) {
		this.idTipoDocumento = idTipoDocumento;
	}

	public long getIdPaisDocumento() {
		return idPaisDocumento;
	}

	public void setIdPaisDocumento(long idPaisDocumento) {
		this.idPaisDocumento = idPaisDocumento;
	}

	public String getPaisDocumento() {
		return paisDocumento;
	}

	public void setPaisDocumento(String paisDocumento) {
		this.paisDocumento = paisDocumento;
	}

	public String getNomeAbnt() {
		return nomeAbnt;
	}

	public void setNomeAbnt(String nomeAbnt) {
		this.nomeAbnt = nomeAbnt;
	}

	public long getIdPaisIesTitulacao() {
		return idPaisIesTitulacao;
	}

	public void setIdPaisIesTitulacao(long idPaisIesTitulacao) {
		this.idPaisIesTitulacao = idPaisIesTitulacao;
	}

	public String getNomeTipoVinculoIes() {
		return nomeTipoVinculoIes;
	}

	public void setNomeTipoVinculoIes(String nomeTipoVinculoIes) {
		this.nomeTipoVinculoIes = nomeTipoVinculoIes;
	}

	public String getTipoRegimeTrabalho() {
		return tipoRegimeTrabalho;
	}

	public void setTipoRegimeTrabalho(String tipoRegimeTrabalho) {
		this.tipoRegimeTrabalho = tipoRegimeTrabalho;
	}

	public String getNomeIesTitulacao() {
		return nomeIesTitulacao;
	}

	public String getQtHorasVinculo() {
		return qtHorasVinculo;
	}

	public void setQtHorasVinculo(String qtHorasVinculo) {
		this.qtHorasVinculo = qtHorasVinculo;
	}
	
	public Long getIdIesAfastamento() {
		return idIesAfastamento;
	}

	public void setIdIesAfastamento(Long idIesAfastamento) {
		this.idIesAfastamento = idIesAfastamento;
	}

	public String getIesAfastamento() {
		return iesAfastamento;
	}

	public void setIesAfastamento(String iesAfastamento) {
		this.iesAfastamento = iesAfastamento;
	}

	public List<AddCategoriaDocente> getCategorias() {
		return categorias;
	}

	public void setCategorias(List<AddCategoriaDocente> categorias) {
		this.categorias = categorias;
	}

	public String getCategoriaBolsaProdutividade() {
		return categoriaBolsaProdutividade;
	}

	public void setCategoriaBolsaProdutividade(String categoriaBolsaProdutividade) {
		this.categoriaBolsaProdutividade = categoriaBolsaProdutividade;
	}

	public Long getIdGrauAcademico() {
		return idGrauAcademico;
	}

	public void setIdGrauAcademico(Long idGrauAcademico) {
		this.idGrauAcademico = idGrauAcademico;
	}

	public String getNmGrauAcademico() {
		return nmGrauAcademico;
	}

	public void setNmGrauAcademico(String nmGrauAcademico) {
		this.nmGrauAcademico = nmGrauAcademico;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

    public List<AddDocenteMinterDinter> getAddDocenteMinterDinters() {   return addDocenteMinterDinters;  }

    public void setAddDocenteMinterDinters(List<AddDocenteMinterDinter> addDocenteMinterDinters) {    this.addDocenteMinterDinters = addDocenteMinterDinters;  }

    public String getDescricaoMinterDinters() {
	    String descricao = "";

	    if(ValidatorUtil.isNotEmpty(addDocenteMinterDinters)) {
	        int total = addDocenteMinterDinters.size();
	        for(int i = 0 ; i < total ; i++) {
                AddMinterDinter md = addDocenteMinterDinters.get(i).getAddMinterDinter();
                descricao += md.getDescricao();
                if(i < total-1) {
                    descricao+=", ";
                }
            }
        }
	    return descricao;
    }

	public String getNumeroORCid() {
		return numeroORCid;
	}

	public void setNumeroORCid(String numeroORCid) {
		this.numeroORCid = numeroORCid;
	}

	public List<AddDocenteAfastamento> getAddDocenteAfastamentos() {
		return addDocenteAfastamentos;
	}

	public void setAddDocenteAfastamentos(List<AddDocenteAfastamento> addDocenteAfastamentos) {
		this.addDocenteAfastamentos = addDocenteAfastamentos;
	}

	public Long getIdMotivoAfastamento() {
		return idMotivoAfastamento;
	}

	public void setIdMotivoAfastamento(Long idMotivoAfastamento) {
		this.idMotivoAfastamento = idMotivoAfastamento;
	}

	
}
