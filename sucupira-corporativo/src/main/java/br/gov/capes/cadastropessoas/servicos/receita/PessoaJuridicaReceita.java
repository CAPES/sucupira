package br.gov.capes.cadastropessoas.servicos.receita;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;

import br.gov.capes.corporativo.dominio.CNAEClasse;
import br.gov.capes.corporativo.dominio.CNAESubClasse;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;

/**
 * Entidade que associa os dados de uma Pessoa jurídica com os dados
 * da Receita Federal
 * 
 * @author Caio César
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class PessoaJuridicaReceita extends Pessoa {
	
	
	/** Representa o CNAE (Classificação Nacional das Atividades Econômicas) secundário */
	@XmlElementWrapper(name = "CNAESecundario")
	@XmlElement(name = "nu_cnae_secundario_rf")
	private List<String> cnaeSecundario;
	
	/** Indica o CNPJ */
    @XmlElement(name = "nu_cnpj_rf")
    private String cnpj;
    
    /** Indica o tipo de estabelecimento */
    @XmlElement(name = "tp_estabelecimento_rf")
    private String tipoEstabelecimento;
    
    /** Indica o nome empresarial */
    @XmlElement(name = "no_empresarial_rf")
    private String nomeEmpresarial;
    
    /** Indica o nome da fantasia */
    @XmlElement(name = "no_fantasia_rf")
    private String nomeFantasia;
    
    /** Indica a situação cadastral */
    @XmlElement(name = "st_cadastral_rf")
    private String situacaoCadastral;
    
    /** Indica a data da situação cadastral */
    @XmlElement(name = "dt_st_cadastral_rf")
    private String dataSituacaoCadastral;
    
    /** Indica o nome da cidade no exterior */
    @XmlElement(name = "no_cidade_exterior_rf")
    private String nomeCidadeExterior;
    
    /** Indica o código do país */
    @XmlElement(name = "co_codigo_pais_rf")
    private String codigoPais;
    
    /** Indica o nome do país */
    @XmlElement(name = "no_pais_rf")
    private String nomePais;
    
    /** Indica a natureza jurídica */
    @XmlElement(name = "co_natureza_juridica_rf")
    private String naturezaJuridica;
    
    /** Indica a data de abertura */
    @XmlElement(name = "dt_abertura_rf")
    private String dataAbertura;
    
    /** Indica a CNAE principal (Classificação Nacional das Ativadades Econômicas) */
    @XmlElement(name = "co_cnae_principal_rf")
    private String cnaePrincipal;
    
    /** Indica o CPF do responsável */
    @XmlElement(name = "nu_cpf_responsavel_rf")
    private String cpfResponsavel;
    
    /** Indica o nome do responsável */
    @XmlElement(name = "no_responsavel_rf")
    private String nomeResponsavel;
    
    /** Indica o capital social */
    @XmlElement(name = "nu_capital_social_rf")
    private String capitalSocial;
    
    /** Indica o tipo do conselho regional de contabilidade do contador */
    @XmlElement(name = "tp_crc_contador_pj_rf")
    private String tipoCrcContadorPJ;
    
    /** Indica a classificação do conselho regional de contabilidade do contador */
    @XmlElement(name = "nu_classificacao_crc_contador_pj_rf")
    private String classificacaoCrcContadorPJ;
    
    /** Indica o conselho regional de contabilidade do contador */
    @XmlElement(name = "nu_crc_contador_pj_rf")
    private String crcContadorPJ;
    
    /** Indica a sigla do estado do conselho regional de contabilidade do contador */
    @XmlElement(name = "sg_uf_crc_contador_pj_rf")
    private String siglaUfCrcContadorPJ;
    
    /** Indica o CNPJ do contador */
    @XmlElement(name = "nu_cnpj_contador_rf")
    private String cnpjContadorPJ;
    
    /** Indica o tipo do conselho regional de contabilidade do contador */
    @XmlElement(name = "tp_crc_contador_pf_rf")
    private String tipoCrcContadorPF;
    
    /** Indica a classificação do conselho regional de contabilidade do contador */
    @XmlElement(name = "nu_classificacao_crc_contador_pf_rf")
    private String classificacaoCrcContadorPF;
    
    /** Indica o conselho regional de contabilidade do contador */
    @XmlElement(name = "nu_crc_contador_pf_rf")
    private String crcContadorPF;
    
    /** Indica a sigla do estado conselho regional de contabilidade do contador */
    @XmlElement(name = "sg_uf_crc_contador_pf_rf")
    private String siglaUfCrcContadorPF;
    
    /** Indica o CPF do contador */
    @XmlElement(name = "nu_cpf_contador_rf")
    private String cpfContadorPF;
    
    /** Indica o porte da empresa */
    @XmlElement(name = "ds_porte_rf")
    private String porte;
    
    /** Indica a seleção de opção simples */
    @XmlElement(name = "ds_opcao_simples_rf")
    private String opcaoSimples;
    
    /** Indica a data da opção simples */
    @XmlElement(name = "dt_opcao_simples_rf")
    private String dataOpcaoSimples;
    
    /** Indica a data de exclusão simples */
    @XmlElement(name = "dt_exclusao_simples_rf")
    private String dataExclusaoSimples;
    
    /** Indica o CNPJ da empresa */
    @XmlElement(name = "nu_cnpj_sucedida_rf")
    private String cnpjEmpresaSucedida;
    
    /** Indica a data de Cadastro */
    @XmlElement(name = "dt_cadastro")    
    private String dataCadastro;	
 
	public String getCnpj() {
		return cnpj;
	}

	public void setCnpj(String cnpj) {
		this.cnpj = cnpj;
	}
	public String getTipoEstabelecimento() {
		return tipoEstabelecimento;
	}
	public void setTipoEstabelecimento(String tipoEstabelecimento) {
		this.tipoEstabelecimento = tipoEstabelecimento;
	}
	public String getNomeEmpresarial() {
		return nomeEmpresarial;
	}
	public void setNomeEmpresarial(String nomeEmpresarial) {
		this.nomeEmpresarial = nomeEmpresarial;
	}
	public String getNomeFantasia() {
		return nomeFantasia;
	}
	public void setNomeFantasia(String nomeFantasia) {
		this.nomeFantasia = nomeFantasia;
	}
	public String getSituacaoCadastral() {
		return situacaoCadastral;
	}
	public void setSituacaoCadastral(String situacaoCadastral) {
		this.situacaoCadastral = situacaoCadastral;
	}
	public String getDataSituacaoCadastral() {
		return dataSituacaoCadastral;
	}
	public void setDataSituacaoCadastral(String dataSituacaoCadastral) {
		this.dataSituacaoCadastral = dataSituacaoCadastral;
	}
	public String getNomeCidadeExterior() {
		return nomeCidadeExterior;
	}
	public void setNomeCidadeExterior(String nomeCidadeExterior) {
		this.nomeCidadeExterior = nomeCidadeExterior;
	}
	public String getCodigoPais() {
		return codigoPais;
	}
	public void setCodigoPais(String codigoPais) {
		this.codigoPais = codigoPais;
	}
	public String getNomePais() {
		return nomePais;
	}
	public void setNomePais(String nomePais) {
		this.nomePais = nomePais;
	}
	public String getNaturezaJuridica() {
		return naturezaJuridica;
	}
	public void setNaturezaJuridica(String naturezaJuridica) {
		this.naturezaJuridica = naturezaJuridica;
	}
	public String getDataAbertura() {
		return dataAbertura;
	}
	public void setDataAbertura(String dataAbertura) {
		this.dataAbertura = dataAbertura;
	}
	public String getCnaePrincipal() {
		return cnaePrincipal;
	}
	public void setCnaePrincipal(String cnaePrincipal) {
		this.cnaePrincipal = cnaePrincipal;
	}
	public String getCpfResponsavel() {
		return cpfResponsavel;
	}
	public void setCpfResponsavel(String cpfResponsavel) {
		this.cpfResponsavel = cpfResponsavel;
	}
	public String getNomeResponsavel() {
		return nomeResponsavel;
	}
	public void setNomeResponsavel(String nomeResponsavel) {
		this.nomeResponsavel = nomeResponsavel;
	}
	public String getCapitalSocial() {
		return capitalSocial;
	}
	public void setCapitalSocial(String capitalSocial) {
		this.capitalSocial = capitalSocial;
	}
	public String getTipoCrcContadorPJ() {
		return tipoCrcContadorPJ;
	}
	public void setTipoCrcContadorPJ(String tipoCrcContadorPJ) {
		this.tipoCrcContadorPJ = tipoCrcContadorPJ;
	}
	public String getClassificacaoCrcContadorPJ() {
		return classificacaoCrcContadorPJ;
	}
	public void setClassificacaoCrcContadorPJ(String classificacaoCrcContadorPJ) {
		this.classificacaoCrcContadorPJ = classificacaoCrcContadorPJ;
	}
	public String getCrcContadorPJ() {
		return crcContadorPJ;
	}
	public void setCrcContadorPJ(String crcContadorPJ) {
		this.crcContadorPJ = crcContadorPJ;
	}
	public String getSiglaUfCrcContadorPJ() {
		return siglaUfCrcContadorPJ;
	}
	public void setSiglaUfCrcContadorPJ(String siglaUfCrcContadorPJ) {
		this.siglaUfCrcContadorPJ = siglaUfCrcContadorPJ;
	}
	public String getCnpjContadorPJ() {
		return cnpjContadorPJ;
	}
	public void setCnpjContadorPJ(String cnpjContadorPJ) {
		this.cnpjContadorPJ = cnpjContadorPJ;
	}
	public String getTipoCrcContadorPF() {
		return tipoCrcContadorPF;
	}
	public void setTipoCrcContadorPF(String tipoCrcContadorPF) {
		this.tipoCrcContadorPF = tipoCrcContadorPF;
	}
	public String getClassificacaoCrcContadorPF() {
		return classificacaoCrcContadorPF;
	}
	public void setClassificacaoCrcContadorPF(String classificacaoCrcContadorPF) {
		this.classificacaoCrcContadorPF = classificacaoCrcContadorPF;
	}
	public String getCrcContadorPF() {
		return crcContadorPF;
	}
	public void setCrcContadorPF(String crcContadorPF) {
		this.crcContadorPF = crcContadorPF;
	}
	public String getSiglaUfCrcContadorPF() {
		return siglaUfCrcContadorPF;
	}
	public void setSiglaUfCrcContadorPF(String siglaUfCrcContadorPF) {
		this.siglaUfCrcContadorPF = siglaUfCrcContadorPF;
	}
	public String getCpfContadorPF() {
		return cpfContadorPF;
	}
	public void setCpfContadorPF(String cpfContadorPF) {
		this.cpfContadorPF = cpfContadorPF;
	}
	public String getPorte() {
		return porte;
	}
	public void setPorte(String porte) {
		this.porte = porte;
	}
	public String getOpcaoSimples() {
		return opcaoSimples;
	}
	public void setOpcaoSimples(String opcaoSimples) {
		this.opcaoSimples = opcaoSimples;
	}
	public String getDataOpcaoSimples() {
		return dataOpcaoSimples;
	}
	public void setDataOpcaoSimples(String dataOpcaoSimples) {
		this.dataOpcaoSimples = dataOpcaoSimples;
	}
	public String getDataExclusaoSimples() {
		return dataExclusaoSimples;
	}
	public void setDataExclusaoSimples(String dataExclusaoSimples) {
		this.dataExclusaoSimples = dataExclusaoSimples;
	}
	public String getCnpjEmpresaSucedida() {
		return cnpjEmpresaSucedida;
	}
	public void setCnpjEmpresaSucedida(String cnpjEmpresaSucedida) {
		this.cnpjEmpresaSucedida = cnpjEmpresaSucedida;
	}
	public String getDataCadastro() {
		return dataCadastro;
	}
	public void setDataCadastro(String dataCadastro) {
		this.dataCadastro = dataCadastro;
	}
	
	/**
	 * Método que associa uma Pesssoa a uma Pessoa Jurídica
	 * 
	 * @param pessoa
	 */
	public void pessoaToPessoa(br.gov.capes.corporativo.dominio.PessoaJuridica pessoa){
		pessoa.setNmPessoa(this.nomeEmpresarial);
		pessoa.setNmFantasiaPessoaJuridica(this.nomeFantasia);
		
		pessoa.setCnaeClasse(new CNAEClasse());
		
		pessoa.getCnaeClasse().setCdClasseCNAE(this.cnaePrincipal);
		
		pessoa.setCnaeSubClasse(new CNAESubClasse());
		pessoa.getCnaeSubClasse().setCdSubClasseCNAE(this.cnaePrincipal);
		if(!cnaeSecundario.isEmpty()){
			pessoa.getCnaeSubClasse().setCdSubClasseCNAE(this.cnaeSecundario.get(0));
		}
		
		pessoa.setNaturezaJuridica(new NaturezaJuridica());
		pessoa.getNaturezaJuridica().setCdNaturezaJuridica(this.getNaturezaJuridica());
		
	}

	public List<String> getCnaeSecundario() {
		return cnaeSecundario;
	}

	public void setCnaeSecundario(List<String> cnaeSecundario) {
		this.cnaeSecundario = cnaeSecundario;
	}
	
}