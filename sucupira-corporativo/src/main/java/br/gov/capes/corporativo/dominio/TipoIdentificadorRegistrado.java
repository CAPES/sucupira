package br.gov.capes.corporativo.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade que representa o tipo de documento
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="tipo_identificador_registrado",schema="corporativo")
public class TipoIdentificadorRegistrado implements PersistDB, DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado> {
	
	private static final long serialVersionUID = 4657751193560883506L;

	/** Indica qual o tipo de documento */
	public static final long CPF = 1;
	public static final long CNPJ = 2;
	public static final long PASSAPORTE = 3;
	public static final long LOGIN = 6;
	public static final long NUM_IDENTIFICACAO_GOVERNAMENTAL= 17;
	public static final long LATTES = 9;
	public static final long ORCID = 22;
	public static final long IDENTIFICADOR_CAPES = 30;
	public static final long PESSOA_FISICA_ESTRANGEIRA= 16;
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_tipo_identificador")
	private long id;
	
	/** Tipo de identificador */
	@Column(name="ds_tipo_identificador")
	private String dsTipoIdentificador;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Número da versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/**
	 * Construtor
	 */
	public TipoIdentificadorRegistrado(){
		
	}
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param id
	 */
	public TipoIdentificadorRegistrado(long id){
		this.id = id;
	}
	
	public TipoIdentificadorRegistrado(String dsTipoIdentificador) {
		this.dsTipoIdentificador = dsTipoIdentificador;
	}
	
	/**
	 * Formata o documento baseado no tipo
	 * 
	 * @param documento
	 * @param idTipoDocumento
	 * @return
	 */
	public static String formatarDocumento(String documento, long idTipoDocumento){
		if(documento != null){
			if(idTipoDocumento == TipoIdentificadorRegistrado.CNPJ)
				return StringUtil.formatarCnpjOutput(documento);
			
			if(idTipoDocumento == TipoIdentificadorRegistrado.CPF)
				return StringUtil.formatarCpfOutput(documento);
		}
			
		return documento;
	}
	
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public String getDsTipoIdentificador() {
		return dsTipoIdentificador;
	}
	public void setDsTipoIdentificador(String dsTipoIdentificador) {
		this.dsTipoIdentificador = dsTipoIdentificador;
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
	public Integer getNrVersao() {
		return nrVersao;
	}
	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}
	
	public boolean isCPF(){
		return this.id == CPF;
	}
	
	public boolean isLogin(){
		return this.id == LOGIN;
	}
	
	public boolean isCNPJ(){
		return this.id == CNPJ;
	}
	
	public boolean isPassaporte(){
		return this.id == PASSAPORTE;
	}
	
	public boolean isLattes(){
		return this.id == LATTES;
	}
	
	public boolean isIdentificadorCapes(){
		return this.id == IDENTIFICADOR_CAPES;
	}
	
	public boolean isORCID() {
		return this.id == ORCID;
	}

	public String getDescricao(){
		if(isCPF())
			return "CPF";
		if(isPassaporte())
			return "Passaporte";
		if(isCNPJ())
			return "CNPJ";
		if(this.id == TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL)
			return "Número de Identificação Governamental";
		if(isIdentificadorCapes())
			return "Identificador Capes";
			
		return "";
	}
	
	/**
	 * Dado o id do tipo do identificador registrado, retorna uma string referente a 
	 * descrição do mesmo
	 * 
	 * @param idTipo
	 * @return
	 */
	public static String getDescricao(long idTipo){
		if(idTipo == TipoIdentificadorRegistrado.CPF)
			return "CPF";
		if(idTipo == TipoIdentificadorRegistrado.PASSAPORTE)
			return "Passaporte";
		if(idTipo == TipoIdentificadorRegistrado.CNPJ)
			return "CNPJ";
		if(idTipo == TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL)
			return "Número de Identificação Governamental";
		if(idTipo == TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES)
			return "Identificador Capes";
			
		return "";
	}


    public static Long getIdTipoIdentificador(String tipo){
	    if(ValidatorUtil.isEmpty(tipo)) {
	        return null;
        }
	    if(tipo.equalsIgnoreCase("CPF"))
            return CPF;
        if(tipo.equalsIgnoreCase("CNPJ"))
            return CNPJ;
        if(tipo.equalsIgnoreCase("PASSAPORTE"))
            return PASSAPORTE;
        if(tipo.equalsIgnoreCase("IDENTIFICADOR CAPES"))
            return IDENTIFICADOR_CAPES;

        return null;
    }

	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof TipoIdentificadorRegistrado){
			if(this.getId() != 0)
				return ((TipoIdentificadorRegistrado)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public void dtoToDominio(
			br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado dto) {
		if(dto.getId() != null)
			this.setId(dto.getId());
		this.setDsTipoIdentificador(dto.getNome());
		
	}

	@Override
	public void dominioToDto(
			br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado dto) {
		if(this.getId() > 0)
			dto.setId(this.getId());
		dto.setNome(this.getDsTipoIdentificador());
		
	}
	
}
