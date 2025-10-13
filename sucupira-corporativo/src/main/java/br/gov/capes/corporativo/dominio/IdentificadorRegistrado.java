package br.gov.capes.corporativo.dominio;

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

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.StringUtil;

/**
 * Entidade que representa um identificador (Documento) Associado a uma pessoa
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="identificador_registrado",schema="corporativo")
@Immutable
public class IdentificadorRegistrado implements PersistDBLog, DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado> {
	
	
	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.SQ_IDENTIFICADOR_REGISTRADO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_IDENTIFICADOR_REGISTRADO")
	private long id;
	
	/** Reperesenta a pessoa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) 
	@ManyToOne
	@JoinColumn(name="id_pessoa",insertable=false,updatable=false)
	private Pessoa pessoa;
	
	/** Número do documento */
	@Column(name="ds_identificador_registrado")
	private String numeroIdentificadorRegistrado;
	
	/** Tipo do documento */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_identificador")
	private TipoIdentificadorRegistrado tipoIdentificadorRegistrado;
	
	/** Nome do órgão expedidor */
	@Column(name="nm_orgao_expedidor")
	private String nomeOrgaoExpedidor;
	
	/** Início da validade do documento */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_inicio_validade")
	private Date inicioValidade;
	
	/** Fim da validade do documento */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_fim_validade")
	private Date fimValidade;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;	
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Versão */
	@Column(name = "nr_versao")
	private Integer nrVersao;
	
	/** País expedidor do documento */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pais_expedidor")
	private Pais paisExpedidor;
	
	/** Estado expedidor do documento */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_uf_orgao_expedidor")
	private Uf ufOrgaoExpediror;
	
	/** Data da expedição */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_expedicao")
	private Date dataExpedicao;
	
	
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	
	public String getNumeroIdentificadorRegistrado() {
		return numeroIdentificadorRegistrado;
	}
	
	/**
	 * Método que informa se o Documento é CNPJ ou CPF
	 * 
	 * @return
	 */
	public String getNumeroIdentificadorRegistradoFormatado(){
		if(tipoIdentificadorRegistrado!=null && tipoIdentificadorRegistrado.getId() == TipoIdentificadorRegistrado.CNPJ)
			return StringUtil.formatarCnpjOutput(numeroIdentificadorRegistrado);
		if(tipoIdentificadorRegistrado!=null && tipoIdentificadorRegistrado.getId() == TipoIdentificadorRegistrado.CPF)
			return StringUtil.formatarCpfOutput(numeroIdentificadorRegistrado);
		return numeroIdentificadorRegistrado;
	}
	
	public void setNumeroIdentificadorRegistrado(
			String numeroIdentificadorRegistrado) {
		this.numeroIdentificadorRegistrado = numeroIdentificadorRegistrado;
	}
	
	public TipoIdentificadorRegistrado getTipoIdentificadorRegistrado() {
		return tipoIdentificadorRegistrado;
	}
	
	public void setTipoIdentificadorRegistrado(
			TipoIdentificadorRegistrado tipoIdentificadorRegistrado) {
		this.tipoIdentificadorRegistrado = tipoIdentificadorRegistrado;
	}
	
	/**
	 * Méotodo recupera a Descrição do tipo do documento
	 * 
	 * @return
	 */
	public String getDescricaoTipoIdentificador(){
		if(tipoIdentificadorRegistrado != null)
			return TipoIdentificadorRegistrado.getDescricao(tipoIdentificadorRegistrado.getId());
		else
			return "";
	}
	
	public String getNomeOrgaoExpedidor() {
		return nomeOrgaoExpedidor;
	}
	public void setNomeOrgaoExpedidor(String nomeOrgaoExpedidor) {
		this.nomeOrgaoExpedidor = nomeOrgaoExpedidor;
	}
	public Date getInicioValidade() {
		return inicioValidade;
	}
	public void setInicioValidade(Date inicioValidade) {
		this.inicioValidade = inicioValidade;
	}
	public Date getFimValidade() {
		return fimValidade;
	}
	public void setFimValidade(Date fimValidade) {
		this.fimValidade = fimValidade;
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
	public Pais getPaisExpedidor() {
		return paisExpedidor;
	}
	public void setPaisExpedidor(Pais paisExpedidor) {
		this.paisExpedidor = paisExpedidor;
	}
	public Uf getUfOrgaoExpediror() {
		return ufOrgaoExpediror;
	}
	public void setUfOrgaoExpediror(Uf ufOrgaoExpediror) {
		this.ufOrgaoExpediror = ufOrgaoExpediror;
	}
	public Date getDataExpedicao() {
		return dataExpedicao;
	}
	public void setDataExpedicao(Date dataExpedicao) {
		this.dataExpedicao = dataExpedicao;
	}
	public Pessoa getPessoa() {
		return pessoa;
	}
	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		IdentificadorRegistrado other = (IdentificadorRegistrado) obj;
		if(this.getId() != 0)
			return other.getId() == this.getId();
		if (numeroIdentificadorRegistrado == null) {
			if (other.numeroIdentificadorRegistrado != null)
				return false;
		} else if (!numeroIdentificadorRegistrado.equalsIgnoreCase(other.numeroIdentificadorRegistrado))
			return false;
		if (tipoIdentificadorRegistrado == null) {
			if (other.tipoIdentificadorRegistrado != null)
				return false;
		} else if (!tipoIdentificadorRegistrado.equals(other.tipoIdentificadorRegistrado))
			return false;
		return true;
	}
	
	@Override
	public void dtoToDominio(
			br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado dto) {
		if(dto.getDataExpedicao() != null){
			this.setDataExpedicao(dto.getDataExpedicao().toDate());
		}
		if(dto.getDataUltimaAlteracao() != null){
			this.setDhUltimaAlteracao(dto.getDataUltimaAlteracao().toDate());
		}
		this.setDsUsuarioUltimaAlteracao(dto.getUsuarioUltimaAlteracao());
		if(dto.getDataFimValidade() != null){
			this.setFimValidade(dto.getDataFimValidade().toDate());
		}
		if(dto.getId() != null){
			this.setId(dto.getId());
		}
		if(dto.getDataInicioValidade() != null){
			this.setInicioValidade(dto.getDataInicioValidade().toDate());
		}
		this.setNomeOrgaoExpedidor(dto.getOrgaoExpedidor());
		this.setNumeroIdentificadorRegistrado(dto.getIdentificador());
		
		//Pais
		this.setPaisExpedidor(new Pais());
		if(dto.getPaisExpedidor() != null){
			this.getPaisExpedidor().dtoToDominio(dto.getPaisExpedidor());
		}
		
		//Tipo identificador
		if(dto.getTipoIdentificadorRegistrado() != null){
			this.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			this.getTipoIdentificadorRegistrado().dtoToDominio(dto.getTipoIdentificadorRegistrado());
		}
		
		//Uf expedidor
		if(dto.getUfOrgaoExpedidor() != null){
			this.setUfOrgaoExpediror(new Uf());
			this.getUfOrgaoExpediror().dtoToDominio(dto.getUfOrgaoExpedidor());
		}
		
	}
	@Override
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado dto) {
		
		if(this.getId() > 0){
			dto.setId(this.getId());
		}
		
		dto.setIdentificador(this.getNumeroIdentificadorRegistrado());
		dto.setOrgaoExpedidor(this.getNomeOrgaoExpedidor());
		dto.setUsuarioUltimaAlteracao(this.getDsUsuarioUltimaAlteracao());
		
		if(this.getDataExpedicao() != null){
			dto.setDataExpedicao(LocalDate.fromDateFields(this.getDataExpedicao()));
		}
		
		if(this.getDhUltimaAlteracao() != null){
			dto.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.getDhUltimaAlteracao()));
		}
		
		if(this.getPaisExpedidor() != null){
			br.gov.capes.cadastropessoas.modelo.Pais paisDTO = new br.gov.capes.cadastropessoas.modelo.Pais();
			this.getPaisExpedidor().paisToPaisDTO(paisDTO);
			dto.setPaisExpedidor(paisDTO);
		}
		
		if(this.getUfOrgaoExpediror() != null){
			br.gov.capes.cadastropessoas.modelo.Uf ufDTO = new br.gov.capes.cadastropessoas.modelo.Uf();
			this.getUfOrgaoExpediror().dominioToDto(ufDTO);
			dto.setUfOrgaoExpedidor(ufDTO);
		}
		
		if(this.getTipoIdentificadorRegistrado() != null){
			br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado tipoDTO = new br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado();
			this.getTipoIdentificadorRegistrado().dominioToDto(tipoDTO);
			dto.setTipoIdentificadorRegistrado(tipoDTO);
		}
		
	}
	
}
