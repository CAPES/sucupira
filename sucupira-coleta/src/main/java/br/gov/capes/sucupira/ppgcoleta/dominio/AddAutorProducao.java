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
 * Representa uma foto dos principais dados do autor de uma produção intelectual
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_producao_autor", schema="ppg_coleta")
public class AddAutorProducao implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_PRODUCAO_AUTOR", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_autor_producao")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Representa os principais dados de produção intelectual e trabalho de conculusão */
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
	
	/** Indica o número de ordem de produção */
	@Column(name="nr_ordem")
	private long numeroOrdem;
	
	/** Indica o nome do autor */
	@Column(name="NM_AUTOR")
	private String nomeAutor;
	
	/** Indica a abreviatura do nome do autor */
	@Column(name="NM_ABNT_AUTOR")
	private String abreviatura;
	
	/** Identificador da área de conhecimento */
	@Column(name="id_area_conhecimento")
	private Long idAreaConhecimento;
	
	/** Indica o nome da área de conhecimento */
	@Column(name="nm_area_conhecimento")
	private String nomeAreaConhecimento;
	
	/** Identificador da Natureza de Atuação */
	@Column(name="ID_NATUREZA_ATUACAO")
	private Long idNaturezaAtuacao;
	
	/** Indica o nome da Natureza de Atuação */
	@Column(name="nm_natureza_atuacao")
	private String nomeNaturezaAtuacao;
	
	/** Identificador do País */
	@Column(name="id_pais")
	private Long idPais;
	
	/** Indica o nome do País */
	@Column(name="nm_pais")
	private String nomePais;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que indica o docente */
	@Transient
	private long idDocente;
	
	/** Transient que indica o discente */
	@Transient
	private long idDiscente;
	
	/** Transient que indica o participante externo */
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

	public long getNumeroOrdem() {
		return numeroOrdem;
	}

	public void setNumeroOrdem(long numeroOrdem) {
		this.numeroOrdem = numeroOrdem;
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
	 * Identifica de qual categoria o Autor pertence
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
			return "Discente - " +addDiscente.getNmGrauAcademico();
		else if(!ValidatorUtil.isEmpty(addParticipante))
			return "Participante Externo";
		else if (ValidatorUtil.isNotEmpty(addPosDoc))
			return "Pós-Doc";
        else if (ValidatorUtil.isNotEmpty(addEgresso))
            return "Egresso - " +addEgresso.getNmGrauAcademico();
		else
			return "Sem Categoria";
	}
	
	/**
	 * Recupera o nome do Autor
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
		else if(nomeAutor != null)
			return nomeAutor;
		else
			return "";
	}
	
	/**
	 * Retorna a abreviatura do nome do Autor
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
		else if(abreviatura != null)
			return abreviatura;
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
		
		if(obj instanceof AddAutorProducao){
			if(this.getId() != 0)
				return ((AddAutorProducao)obj).getId() == this.getId();
		}
		return false;
	}

	public String getNomeAutor() {
		return nomeAutor;
	}

	public void setNomeAutor(String nomeAutor) {
		this.nomeAutor = nomeAutor;
	}

	public Long getIdAreaConhecimento() {
		return idAreaConhecimento;
	}

	public void setIdAreaConhecimento(Long idAreaConhecimento) {
		this.idAreaConhecimento = idAreaConhecimento;
	}

	public String getNomeAreaConhecimento() {
		return nomeAreaConhecimento;
	}

	public void setNomeAreaConhecimento(String nomeAreaConhecimento) {
		this.nomeAreaConhecimento = nomeAreaConhecimento;
	}

	public Long getIdNaturezaAtuacao() {
		return idNaturezaAtuacao;
	}

	public void setIdNaturezaAtuacao(Long idNaturezaAtuacao) {
		this.idNaturezaAtuacao = idNaturezaAtuacao;
	}

	public String getNomeNaturezaAtuacao() {
		return nomeNaturezaAtuacao;
	}

	public void setNomeNaturezaAtuacao(String nomeNaturezaAtuacao) {
		this.nomeNaturezaAtuacao = nomeNaturezaAtuacao;
	}

	public Long getIdPais() {
		return idPais;
	}

	public void setIdPais(Long idPais) {
		this.idPais = idPais;
	}

	public String getNomePais() {
		return nomePais;
	}

	public void setNomePais(String nomePais) {
		this.nomePais = nomePais;
	}

	public void setAbreviatura(String abreviatura) {
		this.abreviatura = abreviatura;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

    public AddEgresso getAddEgresso() {   return addEgresso; }

    public void setAddEgresso(AddEgresso addEgresso) {   this.addEgresso = addEgresso;    }

    public long getIdEgresso() { return idEgresso; }

    public void setIdEgresso(long idEgresso) { this.idEgresso = idEgresso; }

}
