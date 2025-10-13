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
 * Representa uma foto dos principais dados dos membros da banca de um trabalho de 
 * conclusão de curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_producao_banca", schema="ppg_coleta")
public class AddBancaProducao implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_PRODUCAO_BANCA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_producao_banca")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Representa os principais dados de produção intelectual e trabalho de conclusão */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_producao_intelectual")
	private AddProducao addProducao;
	
	/** Representa os principais dados do Docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_docente")
	private AddDocente addDocente;
	
	/** Representa os principais dados do Discente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_discente")
	private AddDiscente addDiscente;
	
	/** Representa os principais dados do Participante Externo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_participante_externo")
	private AddParticipanteExterno addParticipante;

	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_POS_DOC")
	private AddPosDoc addPosDoc;

    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_ADD_EGRESSO")
    private AddEgresso addEgresso;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora que foi realizada a última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que indica a produção intelectual */
	@Transient
	private long idProducao;
	
	/** Transient que indica o Docente */
	@Transient
	private long idDocente;
	
	/** Transient que indica o Discente */
	@Transient
	private long idDiscente;
	
	/** Transient que indica o Participante Externo */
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

	public AddProducao getAddProducao() {
		return addProducao;
	}

	public void setAddProducao(AddProducao addProducao) {
		this.addProducao = addProducao;
	}

	public AddDocente getAddDocente() {
		return addDocente;
	}

	public void setAddDocente(AddDocente addDocente) {
		this.addDocente = addDocente;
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

	public long getIdProducao() {
		return idProducao;
	}

	public void setIdProducao(long idProducao) {
		this.idProducao = idProducao;
	}

	public long getIdDocente() {
		return idDocente;
	}

	public void setIdDocente(long idDocente) {
		this.idDocente = idDocente;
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
	
	/**
	 * Identifica qual o tipo de Autor
	 * 
	 * @return
	 */
	public String getCategoria(){
		if(!ValidatorUtil.isEmpty(addDocente)) {
			if(ValidatorUtil.isEmpty(addDocente.getCategorias()))
				return "Docente";
			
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
			return "Discente - " + addDiscente.getNmGrauAcademico();
		else if(!ValidatorUtil.isEmpty(addParticipante))
			return "Participante Externo";
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return "Pós-Doc";
        else if (ValidatorUtil.isNotEmpty(addEgresso))
            return "Egresso - " + addEgresso.getNmGrauAcademico();
		else
			return "";
	}
	
	/**
	 * Retorna o nome do Autor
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
	 * Retorna o nome abreviado do Autor
	 * 
	 * @return
	 */
	public String getAbreviatura(){
		if(!ValidatorUtil.isEmpty(addDocente))
			return addDocente.getNomeAbnt();
		else if(!ValidatorUtil.isEmpty(addDiscente))
			return addDiscente.getAbreviatura();
		else if(!ValidatorUtil.isEmpty(addParticipante))
			return addParticipante.getAbreviatura();
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return addPosDoc.getAbreviatura();
        else if (ValidatorUtil.isNotEmpty(addEgresso))
            return addEgresso.getAbreviatura();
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
		
		if(obj instanceof AddBancaProducao){
			if(this.getId() != 0)
				return ((AddBancaProducao)obj).getId() == this.getId();
		}
		return false;
	}

	public long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(long idDiscente) {
		this.idDiscente = idDiscente;
	}

	public AddDiscente getAddDiscente() {
		return addDiscente;
	}

	public void setAddDiscente(AddDiscente addDiscente) {
		this.addDiscente = addDiscente;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

    public AddEgresso getAddEgresso() {    return addEgresso;  }

    public void setAddEgresso(AddEgresso addEgresso) {    this.addEgresso = addEgresso;  }

    public long getIdEgresso() { return idEgresso; }

    public void setIdEgresso(long idEgresso) { this.idEgresso = idEgresso; }
}
