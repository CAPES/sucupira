package br.gov.capes.corporativo.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.ClasseCNAE;
import br.gov.capes.cadastropessoas.modelo.StatusJuridico;
import br.gov.capes.cadastropessoas.modelo.SubClasseCNAE;

/**
 * Entidade que representa a Pessoa Jurídica
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="pessoa_juridica", schema="corporativo")
@PrimaryKeyJoinColumn(name="id_pessoa_juridica",referencedColumnName="id_pessoa")
@Immutable
@DiscriminatorValue(Pessoa.TIPO_JURIDICA)
public class PessoaJuridica extends Pessoa implements DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.Pessoa>{

	/** Indica o nome de fantasia pessoa jurídica */
	@Column(name="nm_fantasia_pessoa_juridica")
	private String nmFantasiaPessoaJuridica;
	
	/** Representa o status Jurídico */
	@Column(name="cs_status_juridico",columnDefinition="char")
	private char csStatusJuridico;
	
	/** Indica a data de fechamento */
	@Column(name="DT_FECHAMENTO")
	private Date dataFechamento;
	
	/** Indica a sigla do nome de pessoa jurídica */
	@Column(name="sg_pessoa_juridica")
	private String sgPessoaJuridica;
	
	/** Representa a CNAE (Classificação Nacional de Atividades Econômicas) */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_classe_cnae")
	private CNAEClasse cnaeClasse;
	
	/** Representa a SubClasse CNAE (Classificação Nacional de Atividades Econômicas) */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_subclasse_cnae")
	private CNAESubClasse cnaeSubClasse;
	
	/** Representa a natureza jurídica */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_natureza_juridica")
	private NaturezaJuridica naturezaJuridica;
	
	/** Indica o porte/tamanho da empresa */
	@Column(name="cs_porte_empresa",columnDefinition="char")
	private String csPorteEmpresa;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que indica o status Jurídico */
	@Transient 
	private String statusJuridico;
	
	/** Transient que representa endereço eletrônico */
	@Transient
	private EnderecoURL enderecoUrl;
	
	/**
	 * Construtor
	 */
	public PessoaJuridica(){
		
	}
	
	public PessoaJuridica(br.gov.capes.cadastropessoas.modelo.PessoaJuridica pj){
		this.dtoToDominio(pj);
	}
	
	/**
	 * Método que retorna a denominação do status Jurídico, para exibição
	 * 
	 * @return
	 */
	public String getDenominacaoCsStatusJuridico(){
		return TipoStatusJuridico.getDenominacaoById(csStatusJuridico);
	}
	
	public String getNmFantasiaPessoaJuridica() {
		return nmFantasiaPessoaJuridica;
	}

	public void setNmFantasiaPessoaJuridica(String nmFantasiaPessoaJuridica) {
		this.nmFantasiaPessoaJuridica = nmFantasiaPessoaJuridica;
	}

	public char getCsStatusJuridico() {
		return csStatusJuridico;
	}

	public void setCsStatusJuridico(char csStatusJuridico) {
		this.csStatusJuridico = csStatusJuridico;
	}

	public String getSgPessoaJuridica() {
		return sgPessoaJuridica;
	}

	public void setSgPessoaJuridica(String sgPessoaJuridica) {
		this.sgPessoaJuridica = sgPessoaJuridica;
	}

	public String getCsPorteEmpresa() {
		return csPorteEmpresa;
	}

	public void setCsPorteEmpresa(String csPorteEmpresa) {
		this.csPorteEmpresa = csPorteEmpresa;
	}

	public CNAEClasse getCnaeClasse() {
		return cnaeClasse;
	}

	public void setCnaeClasse(CNAEClasse cnaeClasse) {
		this.cnaeClasse = cnaeClasse;
	}

	public CNAESubClasse getCnaeSubClasse() {
		return cnaeSubClasse;
	}

	public void setCnaeSubClasse(CNAESubClasse cnaeSubClasse) {
		this.cnaeSubClasse = cnaeSubClasse;
	}

	public NaturezaJuridica getNaturezaJuridica() {
		return naturezaJuridica;
	}

	public void setNaturezaJuridica(NaturezaJuridica naturezaJuridica) {
		this.naturezaJuridica = naturezaJuridica;
	}

	public Date getDataFechamento() {
		return dataFechamento;
	}

	public void setDataFechamento(Date dataFechamento) {
		this.dataFechamento = dataFechamento;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public String getStatusJuridico() {
		return this.statusJuridico;
	}

	public void setStatusJuridico(String statusJuridico) {
		this.statusJuridico = statusJuridico;
	}
	
	@Override
	public void dtoToDominio(
			br.gov.capes.cadastropessoas.modelo.Pessoa dtoAux) {
		br.gov.capes.cadastropessoas.modelo.PessoaJuridica dto = (br.gov.capes.cadastropessoas.modelo.PessoaJuridica) dtoAux;
		super.dtoToDominio(dto);
		this.setNmPessoa(dto.getNome());
		this.setNmPessoaFiscal(dto.getNome());
		this.setNmFantasiaPessoaJuridica(dto.getNomeFantasia());
		
		//Classe e Subclasse Cnae
		
		if(dto.getClasse() != null){
			this.setCnaeClasse(new CNAEClasse());
			this.getCnaeClasse().dtoToDominio(dto.getClasse());
		}
		
		if(dto.getSubClasse() != null){
			this.setCnaeSubClasse(new CNAESubClasse());
			this.getCnaeSubClasse().dtoToDominio(dto.getSubClasse());
		}
		
		if(dto.getNaturezaJuridica() != null){
			this.setNaturezaJuridica(new NaturezaJuridica());
			this.getNaturezaJuridica().dtoToDominio(dto.getNaturezaJuridica());
		}
		
		if(dto.getDataUltimaAlteracao() != null){
			this.setDhUltimaAlteracao(dto.getDataUltimaAlteracao().toDate());
		}
		
		this.setNrVersao(dto.getVersao());
		
		this.setDsUsuarioUltimaAlteracao(dto.getUsuarioUltimaAlteracao());
		
		if(dto.getId() != null){
			this.setId(dto.getId());
		}
		
	}

	@Override
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.Pessoa dtoAux) {
		if(dtoAux == null)
			return;
		
		br.gov.capes.cadastropessoas.modelo.PessoaJuridica dto = (br.gov.capes.cadastropessoas.modelo.PessoaJuridica) dtoAux;
		
		if(ValidatorUtil.isEmpty(cnaeClasse)) {
			cnaeClasse = null;
		}
		if(ValidatorUtil.isEmpty(cnaeSubClasse)) {
			cnaeSubClasse = null;
		}
		if(ValidatorUtil.isEmpty(naturezaJuridica)) {
			naturezaJuridica = null;
		}
		if(!ValidatorUtil.isEmpty(naturezaJuridica) && ValidatorUtil.isEmpty(naturezaJuridica.getTipoNaturezaJuridica())) {
			naturezaJuridica.setTipoNaturezaJuridica(null);
		}
		
		dto.setVersao(getNrVersao());
		
		super.dominioToDto(dto);
		
		if(this.getCnaeClasse() != null){
			dto.setClasse(new ClasseCNAE());
			this.getCnaeClasse().dominioToDto(dto.getClasse());
		}
		
		if(this.getCnaeSubClasse() != null){
			dto.setSubClasse(new SubClasseCNAE());
			this.getCnaeSubClasse().dominioToDto(dto.getSubClasse());
		}
			
		
		if(this.getDataFechamento() != null){
			dto.setDataFechamento(LocalDate.fromDateFields(this.getDataFechamento()));
		}
		if(this.getDhUltimaAlteracao() != null){
			dto.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.getDhUltimaAlteracao()));
		}
		
		if(this.getId() > 0){
			dto.setId(this.getId());
		}
		
		if(this.getNaturezaJuridica() != null) {
			dto.setNaturezaJuridica(new br.gov.capes.cadastropessoas.modelo.NaturezaJuridica());
			this.getNaturezaJuridica().dominioToDto(dto.getNaturezaJuridica());
		}
		
		dto.setNome(this.getNmPessoa());
		dto.setNomeFantasia(this.getNmFantasiaPessoaJuridica());
		
		
		dto.setPorteEmpresa(this.getCsPorteEmpresa());
		dto.setSigla(this.getSgPessoaJuridica());
		
		if(this.getDenominacaoCsStatusJuridico() != null){
			if(this.getCsStatusJuridico() == 'P'){
				dto.setStatusJuridico(StatusJuridico.PARTICULAR);
			}
			if(this.getCsStatusJuridico() == 'M'){
				dto.setStatusJuridico(StatusJuridico.MUNICIPAL);
			}
			if(this.getCsStatusJuridico() == 'F'){
				dto.setStatusJuridico(StatusJuridico.FEDERAL);
			}
			if(this.getCsStatusJuridico() == 'E'){
				dto.setStatusJuridico(StatusJuridico.ESTADUAL);
			}
		}
		
	}

	public EnderecoURL getEnderecoUrl() {
		return enderecoUrl;
	}

	public void setEnderecoUrl(EnderecoURL enderecoUrl) {
		this.enderecoUrl = enderecoUrl;
	}

	public String getDescricao(){
		StringBuilder sb = new StringBuilder();
		
		if (ValidatorUtil.isNotEmpty(getIdentificadorRegistrado())){
			sb.append(getIdentificadorRegistrado().getNumeroIdentificadorRegistradoFormatado());
			sb.append(" ");
		}
		
		sb.append(getNmPessoa());
		
		if (nmFantasiaPessoaJuridica != null){
			sb.append(" (");
			sb.append(nmFantasiaPessoaJuridica);
			sb.append(")");
		}
		
		return sb.toString();
	}
	
}
