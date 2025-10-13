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

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

/**
 * Representa uma foto dos principais dados da bolsa do discente
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="add_bolsa_discente", schema="ppg_coleta")
public class AddBolsaDiscente implements PersistDBColeta{

    public static final long BOLSA_SAC_LEGADO = 1;
    public static final long BOLSA_EXTERIOR_LEGADO = 2;
    public static final long BOLSA_SGB_CAPES = 3;
    public static final long BOLSA_SCBA = 4;
    public static final long BOLSA_DECLARATORIA = 5;
    public static final long BOLSA_SGB_FNDE = 6;
    public static final long BOLSA_CNPQ = 7;
    public static final long BOLSA_SAC = 8;

	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_bolsa_discente", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ADD_BOLSA_DISCENTE")
	private long id;
	
	/** Representa os principais dados de Discente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_DISCENTE")
	private AddDiscente addDiscente;
	
	/** Identificador do Financiador */
	@Column(name="TP_BOLSA")
	private Long tipoBolsa;

    /** Identificador do Financiador */
    @Column(name="ID_FINANCIADOR")
    private Long idFinanciador;
	
	/** Indica o nome do Financiador */
	@Column(name="NM_FINANCIADOR")
	private String nomeFinanciador;
	
	/** Identificador do Tipo de Documento */
	@Column(name="ID_TP_IDENTIF_FINANCIADOR")
	private Long idTipoDocumento;
	
	/** Indica o tipo de Documento */
	@Column(name="NM_TP_IDENTIF_FINANCIADOR")
	private String tipoDocumento;
	
	/** Indica o número do Documento */
	@Column(name="NR_DOCUMENTO_FINANCIADOR")
	private String numeroDocumento;
	
	/** Identificador do Programa Capes */
	@Column(name="ID_PROGRAMA_CAPES")
	private Long idProgramaCapes;
	
	/** Indica o nome do Programa Capes */
	@Column(name="NM_PROGRAMA_CAPES")
	private String nmProgramaCapes;
	
	/** Indica a sigla do nome do Programa Capes */
	@Column(name="SG_PROGRAMA_CAPES")
	private String sgProgramaCapes;
	
	/** Identificador da Instituição de Ensino */
	@Column(name="ID_IES")
	private long idIes;
	
	/** Indica a sigla do nome de uma Instituição de Ensino */
	@Column(name="SG_IES")
	private String sgIes;
	
	/** Indica o nome da Instituição de Ensino */
	@Column(name="NM_IES")
	private String nmIes;
	
	/** Indica a situação do Discente */
	@Column(name="DS_SITUACAO")
	private String situacao;
	
	/** Indica a data de início de vigência da bolsa */
	@Column(name="DT_INICIO")
	private Date dataInicio;
	
	/** Indica a data de fim de vigência da bolsa */
	@Column(name="DT_FIM")
	private Date dataFim;
	
	@Column(name="NM_MODALIDADE_BOLSA")
	private String modalidadeBolsa;	
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddDiscente getAddDiscente() {
		return addDiscente;
	}

	public void setAddDiscente(AddDiscente addDiscente) {
		this.addDiscente = addDiscente;
	}

	public Long getIdFinanciador() {
		return idFinanciador;
	}

	public void setIdFinanciador(Long idFinanciador) {
		this.idFinanciador = idFinanciador;
	}

	public Long getIdProgramaCapes() {
		return idProgramaCapes;
	}

	public void setIdProgramaCapes(Long idProgramaCapes) {
		this.idProgramaCapes = idProgramaCapes;
	}

	public String getNmProgramaCapes() {
		return nmProgramaCapes;
	}

	public void setNmProgramaCapes(String nmProgramaCapes) {
		this.nmProgramaCapes = nmProgramaCapes;
	}

	public String getSgProgramaCapes() {
		return sgProgramaCapes;
	}

	public void setSgProgramaCapes(String sgProgramaCapes) {
		this.sgProgramaCapes = sgProgramaCapes;
	}

	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}

	public String getSgIes() {
		return sgIes;
	}

	public void setSgIes(String sgIes) {
		this.sgIes = sgIes;
	}

	public String getNmIes() {
		return nmIes;
	}

	public void setNmIes(String nmIes) {
		this.nmIes = nmIes;
	}
	
	public String getSiglaOuNomeIes(){
		return (sgIes != null ? sgIes : nmIes);
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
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
	

	public String getModalidadeBolsa() {
		return modalidadeBolsa;
	}

	public void setModalidadeBolsa(String modalidadeBolsa) {
		this.modalidadeBolsa = modalidadeBolsa;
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

	public Long getIdTipoDocumento() {
		return idTipoDocumento;
	}

	public void setIdTipoDocumento(Long idTipoDocumento) {
		this.idTipoDocumento = idTipoDocumento;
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

	public String getNomeFinanciador() {
		return nomeFinanciador;
	}

	public void setNomeFinanciador(String nomeFinanciador) {
		this.nomeFinanciador = nomeFinanciador;
	}
	
	/**
	 * Recupera o tipo de Documento Formatado
	 * 
	 * @return
	 */
	public String getNomeDocumentoFinanciador(){

	    if(nomeFinanciador == null || idTipoDocumento == null || numeroDocumento == null) {
	        return "";
        }
		
		String documentoFormatado = "";
		
		if(idTipoDocumento == TipoIdentificadorRegistrado.CNPJ)
			documentoFormatado =  StringUtil.formatarCnpjOutput(numeroDocumento);
		else if(idTipoDocumento == TipoIdentificadorRegistrado.CPF)
			documentoFormatado =  StringUtil.formatarCpfOutput(numeroDocumento);
		else
			documentoFormatado = numeroDocumento;
		
		return nomeFinanciador + " (" + documentoFormatado + ")";
	}
	
	/**
	 * Método responsável em retornar o nome do Programa Capes
	 * 
	 * @return
	 */
	public String getNomeSiglaProgramaCapes(){
		
		if(nmProgramaCapes == null && sgProgramaCapes == null)
			return "";
		
		if (nmProgramaCapes == null)
			return sgProgramaCapes;
		
		return nmProgramaCapes + " (" + sgProgramaCapes + ")";
	}
	
	/**
	 * Método responsável por retornar o nome da Instituição de Ensino
	 * 
	 * @return
	 */
	public String getNomeSiglaIes(){
		return nmIes + " (" + sgIes + ")";
	}
	
	/**
	 * Método responsável em recuperar o período de realização da bolsa pelo Discente
	 * 
	 * @return
	 */
	public String getPeriodo(){
		String retorno = "";
		
		if(dataInicio != null)
			retorno += StringUtil.formataData(dataInicio) + " a ";
		if(dataFim != null)
			retorno += StringUtil.formataData(dataFim);
		
		return retorno;
	}

    public Long getTipoBolsa() {
        return tipoBolsa;
    }

    public void setTipoBolsa(Long tipoBolsa) {
        this.tipoBolsa = tipoBolsa;
    }

    public String getTipoBolsaString() {

	    String tipo = "";

	    if(tipoBolsa == null || tipoBolsa == 0) {
	        return "-";
        }

        if(tipoBolsa == BOLSA_SAC_LEGADO || tipoBolsa == BOLSA_EXTERIOR_LEGADO || tipoBolsa == BOLSA_SGB_CAPES || 
        		tipoBolsa == BOLSA_SCBA || tipoBolsa == BOLSA_SAC) {
        	tipo = "Bolsa CAPES";
        } else if(tipoBolsa == BOLSA_DECLARATORIA) {
        	tipo = "Bolsa Declaratória";
        } else if(tipoBolsa == BOLSA_SGB_FNDE || tipoBolsa == BOLSA_CNPQ) {
            tipo = "Bolsa de Outra Agência de Fomento";
        }

        return tipo;
    }
    
    public boolean isBolsaSgbCapes(){
    	return tipoBolsa != null && tipoBolsa == BOLSA_SGB_CAPES;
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
		
		if(obj instanceof AddBolsaDiscente){
			if(this.getId() != 0)
				return ((AddBolsaDiscente)obj).getId() == this.getId();
		}
		return false;
	}
}
