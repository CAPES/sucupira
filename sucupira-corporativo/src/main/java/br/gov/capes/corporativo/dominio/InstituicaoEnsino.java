package br.gov.capes.corporativo.dominio;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.faces.model.SelectItem;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;

import br.gov.capes.cadastropessoas.modelo.OrganizacaoAcademica;
import br.gov.capes.cadastropessoas.modelo.SituacaoInstituicao;

/**
 * Entidade que representa a Instituição de Ensino
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="instituicao_ensino",schema="corporativo")
@PrimaryKeyJoinColumn(name="id_instituicao_ensino",referencedColumnName="id_pessoa_juridica")
@Immutable
@DiscriminatorValue(Pessoa.TIPO_IES)
public class InstituicaoEnsino extends PessoaJuridica implements Comparable<InstituicaoEnsino>{
	
	/** Código da instituição de ensino */
	@Column(name="cd_instituicao_ensino")
	private String cdInstituicaoEnsino;

	/** Situação da instituição de ensino */
	@Column(name="cs_situacao_instituicao")
	private String csSituacaoInstituicao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Long versao;
	
	/** Status jurídico da instituição de ensino */
	@Column(name="cs_status_juridico")
	private Character statusJuridicoIes;
	
	/** Instituição de ensino CAPES */
	@Column(name="cd_instituicao_capes")
	private String cdInstituicaoCapes;
	
	
	@Column(name="an_igc")
	private Short anIgc;
	
	@Column(name="nr_continuo_igc")
	private BigDecimal nrContinuoIgc;
	
	@Column(name="nr_faixa_igc")
	private Short nrFaixaIgc;
	
	/** Código da organização acadêmica */
	@Column(name="cd_organizacao_academica")
	private Long cdOrganizacaoAcademica;
	
	/** Tipo da instituição de ensino */
	@ManyToOne
	@JoinColumn(name="ID_TIPO_INSTITUICAO")
	private TipoInstituicao tipoInstituicao;
	
	/** Data da fundação da instituição de ensino */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_CRIACAO")
	private Date dtCriacao;
	
	/** Data da implantação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_implantacao")
	private Date dtImplatacao;
	
	/** Código do identificador Capes */
	@Column(name="cd_identificacao_capes")
	private String cdIdentificadorCapes;
	
	/** Coordenada da latitude */
	@Column(name="nr_latitude")
	private Double nrLatitude;
	
	/** Coordenada da longitude */
	@Column(name="nr_longitude")
	private Double nrLongitude;
	
	/** Sigla da instituição de ensino */
	@Column(name="sg_instituicao_ensino")
	private String sgInstituicaoEnsino;
	
	/** Transient de seleção */
	@Transient
	private boolean selecionado;
	
	/**
	 * Construtor
	 */
	public InstituicaoEnsino(){
		
	}
	
	public InstituicaoEnsino(long id){
		setId(id);
	}
	
	public InstituicaoEnsino(br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino ies){
		this.dtoToDominio(ies);
	}
	public String getCdInstituicaoEnsino() {
		return cdInstituicaoEnsino;
	}

	public void setCdInstituicaoEnsino(String cdInstituicaoEnsino) {
		this.cdInstituicaoEnsino = cdInstituicaoEnsino;
	}

	public String getSgInstituicaoEnsino() {
		return sgInstituicaoEnsino;
	}
	
	/**
	 * Retorna Sigla do Nome de uma Pessoa
	 * 
	 * @return
	 */
	public String getNomeSigla(){
		String nomeSigla = "";
		if(!isEmpty(getNmPessoa()))
			nomeSigla += getNmPessoa();
		if(!isEmpty(getSgInstituicaoEnsino()))
			nomeSigla += " ("+getSgInstituicaoEnsino()+")";
		return nomeSigla;
	}

	public void setSgInstituicaoEnsino(String sgInstituicaoEnsino) {
		this.sgInstituicaoEnsino = sgInstituicaoEnsino;
	}

	public String getCsSituacaoInstituicao() {
		return csSituacaoInstituicao;
	}

	public void setCsSituacaoInstituicao(String csSituacaoInstituicao) {
		this.csSituacaoInstituicao = csSituacaoInstituicao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public String getCdInstituicaoCapes() {
		return cdInstituicaoCapes;
	}

	public void setCdInstituicaoCapes(String cdInstituicaoCapes) {
		this.cdInstituicaoCapes = cdInstituicaoCapes;
	}

	public Short getAnIgc() {
		return anIgc;
	}

	public void setAnIgc(Short anIgc) {
		this.anIgc = anIgc;
	}

	public Short getNrFaixaIgc() {
		return nrFaixaIgc;
	}

	public void setNrFaixaIgc(Short nrFaixaIgc) {
		this.nrFaixaIgc = nrFaixaIgc;
	}

	public Long getCdOrganizacaoAcademica() {
		return cdOrganizacaoAcademica;
	}

	public void setCdOrganizacaoAcademica(Long cdOrganizacaoAcademica) {
		this.cdOrganizacaoAcademica = cdOrganizacaoAcademica;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public BigDecimal getNrContinuoIgc() {
		return nrContinuoIgc;
	}

	public void setNrContinuoIgc(BigDecimal nrContinuoIgc) {
		this.nrContinuoIgc = nrContinuoIgc;
	}
	
	
	@Override
	public String toString(){
		return getNomeSigla();
	}
	/**
	 * Retorna o código do nome
	 * 
	 * @return
	 */
	public String getCodigoNome(){
		String codNome = "";
		if(!isEmpty(getCdInstituicaoCapes()))
			codNome += getCdInstituicaoCapes();
		if(!isEmpty(getNmPessoa()))
			codNome += " " + getNmPessoa().trim();
		if(!isEmpty(getSgInstituicaoEnsino()))
			codNome += " (" + getSgInstituicaoEnsino() + ")";
		
		return codNome;
	}

	public TipoInstituicao getTipoInstituicao() {
		return tipoInstituicao;
	}

	public void setTipoInstituicao(TipoInstituicao tipoInstituicao) {
		this.tipoInstituicao = tipoInstituicao;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public Character getStatusJuridicoIes() {
		return statusJuridicoIes;
	}

	public void setStatusJuridicoIes(Character statusJuridicoIes) {
		this.statusJuridicoIes = statusJuridicoIes;
	}
	@Override
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.Pessoa iesDTOAux){
		
		br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino iesDTO = (br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino) iesDTOAux;
		
		super.dominioToDto(iesDTO);
		
		iesDTO.setCodInstituicao(this.getCdInstituicaoEnsino());	
		
		if(this.getCsSituacaoInstituicao().equals("A")) {
			iesDTO.setSituacaoInstituicao(SituacaoInstituicao.ATIVA);
		} else if(this.getCsSituacaoInstituicao().equals("I")) {
			iesDTO.setSituacaoInstituicao(SituacaoInstituicao.INATIVA);
		} 
		
		iesDTO.setUsuarioUltimaAlteracao(this.getDsUsuarioUltimaAlteracao());
		
		if(this.getDhUltimaAlteracao() != null)
			iesDTO.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.getDhUltimaAlteracao()));
		
		iesDTO.setVersao(this.getNrVersao());
		iesDTO.setStatusJuridico(StatusJuridicoIes.getStatusCorporativo(this.getCsStatusJuridico()));
		iesDTO.setCodigoCapes(this.getCdInstituicaoCapes());
		
		if(this.getAnIgc() != null)
			iesDTO.setAnoIGC(this.getAnIgc().intValue());
		if(this.getNrContinuoIgc() != null)
			iesDTO.setContinuoIGC(this.getNrContinuoIgc().intValue());
		if(this.getNrFaixaIgc() != null)
			iesDTO.setFaixaIGC(this.getNrFaixaIgc().intValue());
		
		if (this.getCdOrganizacaoAcademica() != null) {
			iesDTO.setOrganizacaoAcademica(new OrganizacaoAcademica());
			iesDTO.getOrganizacaoAcademica().setId(this.getCdOrganizacaoAcademica().longValue());
		}
		
		if(this.getTipoInstituicao() != null){
			iesDTO.setTipoInstituicao(new br.gov.capes.cadastropessoas.modelo.TipoInstituicao());
			this.getTipoInstituicao().dominioToDto(iesDTO.getTipoInstituicao());
		}
		
		if(this.dtCriacao != null)
			iesDTO.setCriadaEm(LocalDate.fromDateFields(this.dtCriacao));
		
		if(this.dtImplatacao != null)
			iesDTO.setImplantadaEm(LocalDate.fromDateFields(this.dtImplatacao));
		
		iesDTO.setCodigoIdentificacaoCapes(this.cdIdentificadorCapes);
		iesDTO.setLatitude(this.nrLatitude);
		iesDTO.setLongitude(this.nrLongitude);
		
		
		iesDTO.setSigla(this.getSgInstituicaoEnsino());
		
	}
	
	@Override
	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.Pessoa iesDTOAux){
		
		br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino iesDTO = (br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino) iesDTOAux;
		super.dtoToDominio(iesDTO);
		if(iesDTO.getId() != null)
			this.setId(iesDTO.getId());
		
		if(iesDTO.getAnoIGC() != null)
			this.setAnIgc(iesDTO.getAnoIGC().shortValue());
		if(iesDTO.getContinuoIGC() != null)
			this.setNrContinuoIgc(BigDecimal.valueOf(iesDTO.getContinuoIGC()));
		if(iesDTO.getFaixaIGC() != null)
			this.setNrFaixaIgc(iesDTO.getFaixaIGC().shortValue());
		
		this.setCdInstituicaoCapes(iesDTO.getCodigoCapes());
		this.setSgInstituicaoEnsino(iesDTO.getSigla());
		this.setCdInstituicaoEnsino(iesDTO.getCodInstituicao());		
		
		if(iesDTO.getSituacaoInstituicao().equals(SituacaoInstituicao.ATIVA)) {
			this.setCsSituacaoInstituicao("A");
		} else if(iesDTO.getSituacaoInstituicao().equals(SituacaoInstituicao.INATIVA)) {
			this.setCsSituacaoInstituicao("I");
		}		
		
		if(iesDTO.getOrganizacaoAcademica() != null && iesDTO.getOrganizacaoAcademica().getId() != null)
			this.setCdOrganizacaoAcademica(iesDTO.getOrganizacaoAcademica().getId());
		this.setDsUsuarioUltimaAlteracao(iesDTO.getUsuarioUltimaAlteracao());
		if(iesDTO.getDataUltimaAlteracao() != null)
			this.setDhUltimaAlteracao(iesDTO.getDataUltimaAlteracao().toDate());
		this.setNrVersao(iesDTO.getVersao());
		
		
		if(iesDTO.getTipoInstituicao() != null){
			this.setTipoInstituicao(new TipoInstituicao());
			this.getTipoInstituicao().dtoToDominio(iesDTO.getTipoInstituicao());
		}
		
		if(iesDTO.getCriadaEm() != null)
			this.dtCriacao = iesDTO.getCriadaEm().toDate();
		
		if(iesDTO.getImplantadaEm() != null)
			this.dtImplatacao = iesDTO.getImplantadaEm().toDate();
		
		this.cdIdentificadorCapes = iesDTO.getCodigoIdentificacaoCapes();
		this.nrLatitude = iesDTO.getLatitude();
		this.nrLongitude = iesDTO.getLongitude();
		
		this.statusJuridicoIes = iesDTO.getStatusJuridico().getValor().charAt(0);
	}
	
	/**
	 * Retorna o status jurídico
	 * 
	 * @param status
	 * @return
	 */
	public static String getDsStatusJuridico(String status){
		if(status == null || status.equals("") || status.equals("-"))
			return "-";
		
		if(status.equals("E"))
			return "Pública Estadual";
		if(status.equals("F"))
			return "Pública Federal";
		if(status.equals("M"))
			return "Pública Municipal";
		if(status.equals("U"))
			return "Pública";
		if(status.equals("P"))
			return "Particular";
		
		return "-";
	}
	
	/**
	 * Retorna o status jurídico
	 * 
	 * @param status
	 * @return
	 */
	public String getDsStatusJuridico(){
		if(this.statusJuridicoIes == null || this.statusJuridicoIes.toString().equals("") || this.statusJuridicoIes.equals('-'))
			return "-";
		
		if(this.statusJuridicoIes.equals('E'))
			return "Pública Estadual";
		if(this.statusJuridicoIes.equals('F'))
			return "Pública Federal";
		if(this.statusJuridicoIes.equals('M'))
			return "Pública Municipal";
		if(this.statusJuridicoIes.equals('U'))
			return "Pública";
		if(this.statusJuridicoIes.equals('P'))
			return "Particular";
		
		return "-";
	}
	
	/**
	 * Recupera o status jurídico para popular no combo
	 * 
	 * @return
	 */
	public static List<SelectItem> getComboStatusJuridico(){
		List<SelectItem> combo = new ArrayList<SelectItem>();
		
		combo.add(new SelectItem("-", "--SELECIONE--"));
		combo.add(new SelectItem("E", "Pública Estadual"));
		combo.add(new SelectItem("F", "Pública Federal"));
		combo.add(new SelectItem("M", "Pública Municipal"));
		combo.add(new SelectItem("U", "Pública"));
		combo.add(new SelectItem("P", "Particular"));
		
		return combo;
	}
	
	/**
	 * Retorna o código do nome do país
	 * 
	 * @return
	 */
	public String getCodigoNomePais(){
		String codNome = "";
		if(!isEmpty(getCdInstituicaoCapes()))
			codNome += getCdInstituicaoCapes();
		if(!isEmpty(getNmPessoa()))
			codNome += " " + getNmPessoa().trim();
		if(!isEmpty(getSgInstituicaoEnsino()))
			codNome += " (" + getSgInstituicaoEnsino() + ")";
		if(!isEmpty(getPais().getNmPais()))
			codNome += " - " + getPais().getNmPais().trim();
		return codNome;
	}

	public Long getVersao() {
		return versao;
	}

	public void setVersao(Long versao) {
		this.versao = versao;
	}

	public Date getDtCriacao() {
		return dtCriacao;
	}

	public void setDtCriacao(Date dtCriacao) {
		this.dtCriacao = dtCriacao;
	}

	public Date getDtImplatacao() {
		return dtImplatacao;
	}

	public void setDtImplatacao(Date dtImplatacao) {
		this.dtImplatacao = dtImplatacao;
	}

	public String getCdIdentificadorCapes() {
		return cdIdentificadorCapes;
	}

	public void setCdIdentificadorCapes(String cdIdentificadorCapes) {
		this.cdIdentificadorCapes = cdIdentificadorCapes;
	}

	public Double getNrLatitude() {
		return nrLatitude;
	}

	public void setNrLatitude(Double nrLatitude) {
		this.nrLatitude = nrLatitude;
	}

	public Double getNrLongitude() {
		return nrLongitude;
	}

	public void setNrLongitude(Double nrLongitude) {
		this.nrLongitude = nrLongitude;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + this.getId());
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof InstituicaoEnsino){
			if(this.getId() != 0)
				return ((InstituicaoEnsino)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public int compareTo(InstituicaoEnsino o) {
		Long id1 = new Long(this.getId());
		Long id2 = new Long(o.getId());
		
		return id1.compareTo(id2);
	}
	
}
