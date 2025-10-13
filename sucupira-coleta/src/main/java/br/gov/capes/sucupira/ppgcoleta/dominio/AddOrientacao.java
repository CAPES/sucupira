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
 * Representa uma foto dos principais dados de uma orientação.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_orientacao", schema="ppg_coleta")
public class AddOrientacao implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_orientacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_orientacao")
	private long id;
	
	/** Identificador da orientação */
	@Column(name="id_orientacao")
	private long idOrientacao;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Representa uma foto dos principais dados do Docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_docente")
	private AddDocente addDocente;
	
	/** Representa uma foto dos principais dados do Participante Externo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_participante_externo")
	private AddParticipanteExterno addParticipante;

	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_POS_DOC")
	private AddPosDoc addPosDoc;
	
	/** Representa uma foto dos principais dados do Discente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_discente")
	private AddDiscente addDiscente;

	/** Indica a data de início da Orientação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_inicio_orientacao")
	private Date dataInicio;
	
	/** Indica a data de fim da Orientação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim_orientacao")
	private Date dataFim;
	
	/** Indica se é a Instituição de Ensino principal */
	@Column(name="in_principal")
	private boolean principal;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que indica o Docente */
	@Transient
	private long idDocente;
	
	/** Transient que indica o Participante Externo */
	@Transient
	private long idParticipante;

	@Transient
	private long idPosDoc;
	
	/**
	 * Construtor
	 */
	public AddOrientacao(){
		
	}
	
	public AddOrientacao(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdOrientacao() {
		return idOrientacao;
	}

	public void setIdOrientacao(long idOrientacao) {
		this.idOrientacao = idOrientacao;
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

	public boolean isPrincipal() {
		return principal;
	}

	public void setPrincipal(boolean principal) {
		this.principal = principal;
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
	 * Método que retorna o tipo de Orientador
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
		else if(!ValidatorUtil.isEmpty(addParticipante))
			return "Participante Externo";
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return "Pós-Doc";
		else
			return "";
	}
	
	/**
	 * Método que retorna com o nome do orientador
	 * 
	 * @return
	 */
	public String getNome(){
		if(!ValidatorUtil.isEmpty(addDocente))
			return addDocente.getNome();
		else if(!ValidatorUtil.isEmpty(addParticipante))
			return addParticipante.getNome();
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return addPosDoc.getNomePessoaPosDoc();
		else
			return "";
	}
	
	/**
	 * Responsável por retornar se o orientador é Docente ou Participante Externo
	 * 
	 * @return
	 */
	public Long getIdPessoaOrientador(){
		if(!ValidatorUtil.isEmpty(addDocente))
			return addDocente.getIdPessoa();
		else if(!ValidatorUtil.isEmpty(addParticipante))
			return addParticipante.getIdPessoa();
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return addPosDoc.getIdPessoaPosDoc();
		else
			return new Long(0);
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
		
		if(obj instanceof AddOrientacao){
			if(this.getId() != 0)
				return ((AddOrientacao)obj).getId() == this.getId();
		}
		return false;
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

}
