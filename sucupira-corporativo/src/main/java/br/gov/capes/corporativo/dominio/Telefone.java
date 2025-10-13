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

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDateTime;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.FinalidadeEndereco;
import br.gov.capes.cadastropessoas.modelo.TipoFisico;

/**
 * Entidade que representa os Telefones usados
 * 
 *  @author Mário Melo, Thiago Adelino
 * 
 */
@Entity
@Table(name="telefone",schema="corporativo")
@Immutable
public class Telefone implements DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.Telefone>{

	public static final String CD_PAIS_BRASIL = "55";
	
	public static final char CS_TIPO_FAX = 'X';
	
	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.sq_telefone",allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_telefone")
	private long id;
	
	/** Tipo físico */
	@Column(name="cs_tipo_fisico",columnDefinition="char")
	private char csTipoFisico;
	
	/** Código do país */
	@Column(name="cd_pais",columnDefinition="char")
	private String cdPais;
	
	/** Prefixo nacional */
	@Column(name="cd_prefixo_nacional",columnDefinition="char")
	private Character cdPrefixoNacional;
	
	/** Código de área */
	@Column(name="cd_area",columnDefinition="char")
	private String cdArea;

	/** Número do Telefone */
	@Column(name="nr_telefone")
	private String nrTelefone;
	
	/** Número do ramal do telefone */
	@Column(name="ds_ramal",columnDefinition="char")
	private String dsRamal;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Indica a principal finalidade */
	@Column(name="in_principal_finalidade",columnDefinition="char")
	private char inPrincipalFinalidade;
	
	/** Associa uma pessoa ao telefone */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa")
	private Pessoa pessoa;
	
	/** Associa a finalidade do endereço ao telefone */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_finalidade_endereco")
	private TipoFinalidadeEndereco tipoFinalidadeEndereco;
	
	/** Data e hora da última alteração */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public char getCsTipoFisico() {
		return csTipoFisico;
	}

	public void setCsTipoFisico(char csTipoFisico) {
		this.csTipoFisico = csTipoFisico;
	}

	public String getCdPais() {
		return cdPais;
	}

	public void setCdPais(String cdPais) {
		this.cdPais = cdPais;
	}

	public Character getCdPrefixoNacional() {
		return cdPrefixoNacional;
	}

	public void setCdPrefixoNacional(Character cdPrefixoNacional) {
		this.cdPrefixoNacional = cdPrefixoNacional;
	}

	public String getCdArea() {
		return cdArea;
	}

	public void setCdArea(String cdArea) {
		this.cdArea = cdArea;
	}

	public String getNrTelefone() {
		return nrTelefone;
	}

	public void setNrTelefone(String nrTelefone) {
		this.nrTelefone = nrTelefone;
	}
	
	/**
	 * Retorna o número de telefone com o código de área
	 * 
	 * @return
	 */
	public String getDescricao(){
		if(cdArea == null && nrTelefone == null){
			return "";
		}
		StringBuilder builder = new StringBuilder();
		builder.append("(");
		if(ValidatorUtil.isNotEmpty(cdArea)){
			builder.append(cdArea.trim());
		}
		builder.append(") ");
		builder.append(nrTelefone.trim());
		return builder.toString();
	}

	public String getDsRamal() {
		return dsRamal;
	}

	public void setDsRamal(String dsRamal) {
		this.dsRamal = dsRamal;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}

	public char getInPrincipalFinalidade() {
		return inPrincipalFinalidade;
	}

	public void setInPrincipalFinalidade(char inPrincipalFinalidade) {
		this.inPrincipalFinalidade = inPrincipalFinalidade;
	}

	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
	}

	public TipoFinalidadeEndereco getTipoFinalidadeEndereco() {
		return tipoFinalidadeEndereco;
	}

	public void setTipoFinalidadeEndereco(
			TipoFinalidadeEndereco tipoFinalidadeEndereco) {
		this.tipoFinalidadeEndereco = tipoFinalidadeEndereco;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	@Override
	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.Telefone dto) {
		this.setCdArea(dto.getCodigoArea());
		this.setCdPais(dto.getCodigoPais());
		this.setDsRamal(dto.getRamal());
		this.setNrTelefone(dto.getTelefone());
		this.setCsTipoFisico(dto.getTipoFisico().getValor().charAt(0));
		this.setDsUsuarioUltimaAlteracao(dto.getUsuarioUltimaAlteracao());
		
		if(dto.getDataUltimaAlteracao() != null)
			this.setDhUltimaAlteracao(dto.getDataUltimaAlteracao().toDate());
		
		if(dto.getFinalidadeEndereco() != null){
			this.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco());
			this.getTipoFinalidadeEndereco().dtoToDominio(dto.getFinalidadeEndereco());
		}
		if(dto.getId() != null && dto.getId() > 0)
			this.setId(dto.getId());
		
		if(dto.getPrefixoNacional() != null)
			this.setCdPrefixoNacional(String.valueOf(dto.getPrefixoNacional()).charAt(0));
		
	}

	@Override
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.Telefone telefoneDTO) {
		telefoneDTO.setCodigoArea(this.getCdArea());
		telefoneDTO.setCodigoPais(this.getCdPais());
		if(this.getDhUltimaAlteracao() != null)
			telefoneDTO.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.getDhUltimaAlteracao()));
		
		
		if(this.getTipoFinalidadeEndereco() != null){
			telefoneDTO.setFinalidadeEndereco(new FinalidadeEndereco());
			this.getTipoFinalidadeEndereco().dominioToDto(telefoneDTO.getFinalidadeEndereco());
		}
			
		if(this.getId() > 0)
			telefoneDTO.setId(this.getId());
		if(this.getCdPrefixoNacional() != null)
			telefoneDTO.setPrefixoNacional(String.valueOf(this.getCdPrefixoNacional()));
		telefoneDTO.setRamal(this.getDsRamal());
		telefoneDTO.setTelefone(this.getNrTelefone());
		
		if(this.csTipoFisico == 'F')
			telefoneDTO.setTipoFisico(TipoFisico.FIXO);
		else if(this.csTipoFisico == 'C')
			telefoneDTO.setTipoFisico(TipoFisico.CELULAR);
		else if(this.csTipoFisico == 'X')
			telefoneDTO.setTipoFisico(TipoFisico.FAX);
		
		if(this.getPessoa() != null){
			if(this.getPessoa() instanceof PessoaFisica)
				telefoneDTO.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaFisica());
			if(this.getPessoa() instanceof PessoaJuridica)
				telefoneDTO.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaJuridica());
			
			telefoneDTO.getPessoa().setId(this.getPessoa().getId());
		}
		
		telefoneDTO.setUsuarioUltimaAlteracao(this.getDsUsuarioUltimaAlteracao());
		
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
		
		if(obj instanceof Telefone){
			if(this.getId() != 0)
				return ((Telefone)obj).getId() == this.getId();
		}
		return false;
	}
}
