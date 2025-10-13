package br.gov.capes.cadastropessoas.servicos.receita;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

/**
 * Entidade que associa os dados de uma Pessoa Física com os dados da Receita Federal 
 * 
 * @author Caio César
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class PessoaFisicaReceita extends Pessoa {
	
	/** Nome da Pessoa Física */
    @XmlElement(name = "no_pessoa_rf")
    private String nome;
    
    /** CPF da Pessoa Física */
    @XmlElement(name = "nu_cpf_rf")
    private String cpf;
    
    /** Nome da Mãe da Pessoa Física */
    @XmlElement(name = "no_mae_rf")
    private String nomeMae;
    
    /** Data de Nascimento da Pessoa Física */
    @XmlElement(name = "dt_nascimento_rf")
    private String dataNascimento;
    
    /** Gênero da Pessoa Física */
    @XmlElement(name = "sg_sexo_rf")
    private String sexo;
    
    /** Número do Título de Eleitor */
    @XmlElement(name = "nu_titulo_eleitor_rf")
    private String tituloEleitor;

    /** Representa o residente de outro país */
    @XmlElement(name = "st_indicador_residente_ext_rf")
    private String residenteExterior;
    
    /** Código do País Exterior */
    @XmlElement(name = "co_pais_residente_exterior_rf")
    private String codigoPaisExterior;
    
    /** Nome do àís Exterior */
    @XmlElement(name = "no_pais_residente_exterior_rf")
    private String nomePaisExterior;

    /** Representa a situação cadastral da Pessoa Física */
    @XmlElement(name = "st_cadastro_rf")
    private String situacaoCadastral;
    
    /** Ano da certidão de óbito */
    @XmlElement(name = "nu_ano_obito_rf")
    private String anoObito;
    
    /** Código da Natureza de Ocupação */
    @XmlElement(name = "co_natureza_ocupacao_rf")
    private String codigoNaturezaOcupacao;
    
    /** Código de Ocupação */
    @XmlElement(name = "co_ocupacao_principal_rf")
    private String codigoOcupacao;
    
    /** Exercício de Ocupação */
    @XmlElement(name = "nu_ano_exercicio_ocupacao_rf")
    private String exercicioOcupacao;
    
    /** Representa o código da unidade administrativa */
    @XmlElement(name = "co_uidade_administrativa_rf")
    private String codigoUnidadeAdministrativa;
    
    /** Data de inscrição do CPF */
    @XmlElement(name = "dt_inscricao_atualizacao_cpf_rf")
    private String dataInscricaoCpf;
    
    /** Representa o número do documento de identidade */
    @XmlElement(name = "nu_rg")
    private String rg;
    
    /** Data de Emissão do documento de identidade */
    @XmlElement(name = "dt_emissao_rg")
    private String dataEmissaoRg;
    
    /** Órgão Emissor do documento de identidade */
    @XmlElement(name = "ds_orgao_expedidor_rg")
    private String orgaoEmissorRg;

    /** Indica se a Pessoa Física é estrangeira */
    @XmlElement(name = "st_indicador_estrangeiro_rf")
    private boolean estrangeiro;

    /** Representa a data de cadastro */
    @XmlElement(name = "dt_cadastro")
    private String dataCadastro;
    
    /** Transient que representa a data formatada */
    private transient SimpleDateFormat dateFormat;

    /**
     * Construtor
     */
    public PessoaFisicaReceita() {
        dateFormat = new SimpleDateFormat("yyyyMMdd");
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getNomeMae() {
        return nomeMae;
    }

    public void setNomeMae(String nomeMae) {
        this.nomeMae = nomeMae;
    }
    
    /**
     * Recupera a data de Nascimento
     * 
     * @return
     */
    public Date getDataNascimento() {
        try {
            return dateFormat.parse(dataNascimento);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getTituloEleitor() {
        return tituloEleitor;
    }

    public void setTituloEleitor(String tituloEleitor) {
        this.tituloEleitor = tituloEleitor;
    }

    public String getResidenteExterior() {
        return residenteExterior;
    }

    public void setResidenteExterior(String residenteExterior) {
        this.residenteExterior = residenteExterior;
    }

    public String getCodigoPaisExterior() {
        return codigoPaisExterior;
    }

    public void setCodigoPaisExterior(String codigoPaisExterior) {
        this.codigoPaisExterior = codigoPaisExterior;
    }

    public String getNomePaisExterior() {
        return nomePaisExterior;
    }

    public void setNomePaisExterior(String nomePaisExterior) {
        this.nomePaisExterior = nomePaisExterior;
    }

    public String getSituacaoCadastral() {
        return situacaoCadastral;
    }

    public void setSituacaoCadastral(String situacaoCadastral) {
        this.situacaoCadastral = situacaoCadastral;
    }

    public String getAnoObito() {
        return anoObito;
    }

    public void setAnoObito(String anoObito) {
    	this.anoObito = anoObito;
    }

    public String getCodigoNaturezaOcupacao() {
        return codigoNaturezaOcupacao;
    }

    public void setCodigoNaturezaOcupacao(String codigoNaturezaOcupacao) {
        this.codigoNaturezaOcupacao = codigoNaturezaOcupacao;
    }

    public String getCodigoOcupacao() {
        return codigoOcupacao;
    }

    public void setCodigoOcupacao(String codigoOcupacao) {
        this.codigoOcupacao = codigoOcupacao;
    }

    public String getExercicioOcupacao() {
        return exercicioOcupacao;
    }

    public void setExercicioOcupacao(String exercicioOcupacao) {
        this.exercicioOcupacao = exercicioOcupacao;
    }

    public String getCodigoUnidadeAdministrativa() {
        return codigoUnidadeAdministrativa;
    }

    public void setCodigoUnidadeAdministrativa(String codigoUnidadeAdministrativa) {
        this.codigoUnidadeAdministrativa = codigoUnidadeAdministrativa;
    }
    
    /**
     * Recupera a data de Inscrição do CPF
     * 
     * @return
     */
    public Date getDataInscricaoCpf() {
        try {
            return dateFormat.parse(dataInscricaoCpf);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getRg() {
        return rg;
    }

    public void setRg(String rg) {
        this.rg = rg;
    }

    public String getDataEmissaoRg() {
        return dataEmissaoRg;
    }

    public void setDataEmissaoRg(String dataEmissaoRg) {
        this.dataEmissaoRg = dataEmissaoRg;
    }

    public String getOrgaoEmissorRg() {
        return orgaoEmissorRg;
    }

    public void setOrgaoEmissorRg(String orgaoEmissorRg) {
        this.orgaoEmissorRg = orgaoEmissorRg;
    }

    public boolean isEstrangeiro() {
        return estrangeiro;
    }

    public void setEstrangeiro(boolean estrangeiro) {
        this.estrangeiro = estrangeiro;
    }

    /**
     * Responsável por retornar a data de cadastro
     * 
     * @return
     */
    public Date getDataCadastro() {
        try {
            return dateFormat.parse(dataCadastro);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void pessoaToPessoa(br.gov.capes.corporativo.dominio.PessoaFisica pessoaFisica){
    	pessoaFisica.setNmPessoa(this.nome);
    	pessoaFisica.setDtNascimento(this.getDataNascimento());
    	pessoaFisica.setTpGenero(this.sexo);
    }
    
}