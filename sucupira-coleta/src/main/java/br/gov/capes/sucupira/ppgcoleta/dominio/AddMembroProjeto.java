package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.Date;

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

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa uma foto dos principais dados do membro do projeto
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_membro_projeto", schema="ppg_coleta")
public class AddMembroProjeto implements PersistDBColeta{
	
	private static final long serialVersionUID = -6579115196866430503L;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_membro_projeto", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_membro_projeto")
	private long id;
	
	/** Identificador do membro de projeto */
	@Column(name="id_membro_projeto")
	private long idMembroProjeto;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Representa os principais dados de linha de pesquisa, projeto e natureza de
	 *  pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_contexto")
	private AddContexto addContexto;
	
	/** Representa uma foto dos principais dados de Docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_docente")
	private AddDocente addDocente;
	
	/** Representa uma foto dos principais dados de Discente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_discente")
	private AddDiscente addDiscente;

    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_ADD_EGRESSO")
    private AddEgresso addEgresso;
	
	/** Representa uma foto dos principais dados de participante externo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_participante_externo")
	private AddParticipanteExterno addParticipante;

	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_POS_DOC")
	private AddPosDoc addPosDoc;
	
	/** Indica se o membro é responsável responsável pelo projeto */
	@Column(name="in_responsavel_projeto")
	private boolean responsavelProjeto;
	
	/** Data de início de vigência do membro do projeto */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_INICIO")
	private Date dataInicio;
	
	/** Data de fim de vigência do membro do projeto */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_FIM")
	private Date dataFim;
	
	/** Usuário que realizou a últuma alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que indica um Docente */
	@Transient
	private long idDocente;
	
	/** Transient que indica um Discente */
	@Transient
	private long idDiscente;
	
	/** Transient que indica um participante externo */
	@Transient
	private long idParticipante;

	@Transient
	private long idPosDoc;

    @Transient
    private long idEgresso;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdMembroProjeto() {
		return idMembroProjeto;
	}

	public void setIdMembroProjeto(long idMembroProjeto) {
		this.idMembroProjeto = idMembroProjeto;
	}

	public AddContexto getAddContexto() {
		return addContexto;
	}

	public void setAddContexto(AddContexto addContexto) {
		this.addContexto = addContexto;
	}

	public AddDocente getAddDocente() {
		return addDocente;
	}

	public void setAddDocente(AddDocente addDocente) {
		this.addDocente = addDocente;
	}

	public AddDiscente getAddDiscente() {
		return addDiscente;
	}

	public void setAddDiscente(AddDiscente addDiscente) {
		this.addDiscente = addDiscente;
	}

	public AddParticipanteExterno getAddParticipante() {
		return addParticipante;
	}

	public void setAddParticipante(AddParticipanteExterno addParticipante) {
		this.addParticipante = addParticipante;
	}

	public AddPosDoc getAddPosDoc() {
		return addPosDoc;
	}

	public void setAddPosDoc(AddPosDoc addPosDoc) {
		this.addPosDoc = addPosDoc;
	}

	public boolean isResponsavelProjeto() {
		return responsavelProjeto;
	}

	public void setResponsavelProjeto(boolean responsavelProjeto) {
		this.responsavelProjeto = responsavelProjeto;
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

	public long getIdDocente() {
		return idDocente;
	}

	public void setIdDocente(long idDocente) {
		this.idDocente = idDocente;
	}

	public long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(long idDiscente) {
		this.idDiscente = idDiscente;
	}

	public long getIdParticipante() {
		return idParticipante;
	}

	public void setIdParticipante(long idParticipante) {
		this.idParticipante = idParticipante;
	}

	public long getIdPosDoc() {
		return idPosDoc;
	}

	public void setIdPosDoc(long idPosDoc) {
		this.idPosDoc = idPosDoc;
	}

	/**
	 * Retorna o nome do membro do projeto
	 * 
	 * @return
	 */
	public String getNome(){
		if(!ValidatorUtil.isEmpty(addDocente))
			return addDocente.getNome();
		else if(!ValidatorUtil.isEmpty(addDiscente))
			return addDiscente.getNome();
		else if(!ValidatorUtil.isEmpty(addParticipante))
			return addParticipante.getNome();
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return addPosDoc.getNomePessoaPosDoc();
        else if (ValidatorUtil.isNotEmpty(addEgresso))
            return addEgresso.getNome();
		else
			return "";
	}
	
	/**
	 * Retorna o documento do membro do projeto
	 * 
	 * @return
	 */
	public String getDocumento(){
		if(!ValidatorUtil.isEmpty(addDocente))
			return addDocente.getNumeroDocumento();
		else if(!ValidatorUtil.isEmpty(addDiscente))
			return addDiscente.getNumeroDocumento();
		else if(!ValidatorUtil.isEmpty(addParticipante))
			return addParticipante.getNumeroDocumento();
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return addPosDoc.getNumeroDocumento();
        else if (ValidatorUtil.isNotEmpty(addEgresso))
            return addEgresso.getNumeroDocumento();
		else
			return "";
	}
	
	/**
	 * Retorna o tipo de membro do projeto, se é Docente, Discente ou Participante Externo
	 * 
	 * @return
	 */
	public Long getIdPessoa(){
		if(!ValidatorUtil.isEmpty(addDocente))
			return addDocente.getIdPessoa();
		else if(!ValidatorUtil.isEmpty(addDiscente))
			return addDiscente.getIdPessoa();
		else if(!ValidatorUtil.isEmpty(addParticipante))
			return addParticipante.getIdPessoa();
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return addPosDoc.getIdPessoaPosDoc();
		else
			return null;
	}
	
	/**
	 * Retorna a descrição se o membro é responsável pelo projeto
	 * 
	 * @return
	 */
	public String getDescricaoResponsavel(){
		return responsavelProjeto ? "Responsável" : "";
	}
	
	/**
	 * Retorna a categoria do membro do projeto
	 * 
	 * @return
	 */
	public String getCategoria(){
		if(!ValidatorUtil.isEmpty(addDocente)) {
			String categorias = "Docente - (";
			
			for(int i=0; i < addDocente.getCategorias().size(); i++) {
				if(i > 0 )
					categorias += ", ";
				
				categorias +=  addDocente.getCategorias().get(i).getDenominacao();
			}
			categorias += ")";
			
			return categorias;
		}
			
		else if(!ValidatorUtil.isEmpty(addDiscente))
			return "Discente - "+ addDiscente.getNmGrauAcademico();
		else if(!ValidatorUtil.isEmpty(addParticipante))
			return "Participante Externo";
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return "Pós-Doc";
        else if (ValidatorUtil.isNotEmpty(addEgresso))
            return "Egresso - "+ addEgresso.getNmGrauAcademico();
		else
			return "";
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
		
		if(obj instanceof AddMembroProjeto){
			if(this.getId() != 0)
				return ((AddMembroProjeto)obj).getId() == this.getId();
		}
		return false;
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

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

    public AddEgresso getAddEgresso() {     return addEgresso;  }

    public void setAddEgresso(AddEgresso addEgresso) {      this.addEgresso = addEgresso;  }

    public long getIdEgresso() {  return idEgresso; }

    public void setIdEgresso(long idEgresso) {  this.idEgresso = idEgresso;  }

}
