package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Indica os possíveis tipos de solicitações do coordenador
 *  
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="tipo_sol_alteracao", schema="ppg_gestao")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoSolicitacao implements PersistDBLog {
	
	/** Constante que indica o Descredenciamento de Curso/Programa */
	public final static long DESATIVACAO_CURSO_PROGRAMA = 1;
	
	/** Constante que indica a Solicitação de Mudança de Área do programa */
	public final static long MUDANCA_AREA_BASICA = 2;
	
	/** Constante que indica a Solicitação de Mudança de nome do Programa */
	public final static long MUDANCA_NOME_PROGRAMA = 3;
	
	/** Constante que indica a Solicitação de Mudança de nome de curso do Programa */
	public final static long MUDANCA_NOME_CURSO = 4;
	
	/** Constante que indica a Solicitação de Mudança de data de funcionamento de curso do Programa */
	public final static long MUDANCA_DATA_INICIO_CURSO = 5;
	
	/** Constante que indica o Cadastro de Financiador */
	public final static long CADASTRO_FINANCIADOR = 6;
	
	/** Constante que indica o Cadastro de Veículo */
	public final static long CADASTRO_VEICULO = 7;
	
	/** Constante que indica o Cadastro de Programa Fomento Externo */
	public final static long CADASTRO_PROGRAMA_FOMENTO_EXTERNO = 8;
	
	/** Constante que indica o InÃ­cio de Funcionamento de Curso */
	public final static long INICIO_FUNCIONAMENTO_CURSO = 9;
	
	/** Constante que indica a alteração do início de um programa minter/dinter */
	public final static long INICIO_MINTER_DINTER = 10;
	
	/** Constante que indica a alteração do fim de um programa minter/dinter */
	public final static long FIM_MINTER_DINTER = 11;
	
	public final static long MUDANCA_MODALIDADE = 13;
	
	/** Constante que indica a solicitação de minter/dinter/turma fora de sede */
	public final static long MINTER_DINTER_TURMA_FORA_SEDE = 14;
	
	/** Constante que indica a Solicitação de Mudança de nome do Programa */
    public final static long MUDANCA_NOME = 15;
    
    public final static long PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES = 16;
	
	/** Constante que indica a alteração do fim de um programa minter/dinter */
	public final static long FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES = 17;

	public final static long MUDANCA_MODALIDADE_ENSINO = 18;
	
	public final static long INDICACAO_DA_AREA_CAPES = 19;
	
	public final static long SOLICITACAO_EVENTUAL = 20;
	
	/** Chave Primária */
	@Id
	@Column(name="ID_TP_SOL_ALTERACAO")
	private long id;
	
	/** Indica a descrição do tipo da solicitação */
	@Column(name="DS_TIPO_SOLICITACAO_ALTERACAO")
	private String descricao;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Nome da sequência utilizado para gerar o número da solicitação */
	@Column(name="NM_SEQUENCIA_NUMERO")
	private String nomeSequencia;
	
	/** Ano da sequência utilizado para gerar o número da solicitação */
	@Column(name="AN_SEQUENCIA_NUMERO")
	private int anoSequencia;

	public TipoSolicitacao() {
	}

	public TipoSolicitacao(long id) {
		this.id = id;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}
	
	/**
	 * Indica que o tipo de solicitação é Descredenciamento de Curso/Programa
	 * 
	 * @return
	 */
	public boolean isDescredenciamento(){
		return id == DESATIVACAO_CURSO_PROGRAMA;
	}
	
	/**
	 * Indica que o tipo de solicitação é de Mudança de Área do programa
	 * 
	 * @return
	 */
	public boolean isMudancaArea(){
		return id == MUDANCA_AREA_BASICA;
	}
	
	public boolean isMudancaModalidade() {
		return id == MUDANCA_MODALIDADE;
	}
	
	public boolean isMudancaModalidadeEnsino() {
		return id == MUDANCA_MODALIDADE_ENSINO;
	}
	
	/**
	 * Indica que o tipo da solicitação é de Mudança de Nome do Programa
	 * 
	 * @return
	 */
	public boolean isMudancaNomePrograma(){
		return id == MUDANCA_NOME_PROGRAMA;
	}
	
	public boolean isMudancaNome(){
		return id == MUDANCA_NOME;
	}
	
	/**
	 * Indica que o tipo da solicitação é de Mudança de Nome do Curso
	 * 
	 * @return
	 */
	public boolean isMudancaNomeCurso(){
		return id == MUDANCA_NOME_CURSO;
	}
	
	/**
	 * Indica que o tipo da solicitação é de Mudança de Data de Inicio do Curso
	 * 
	 * @return
	 */
	public boolean isMudancaDataCurso(){
		return id == MUDANCA_DATA_INICIO_CURSO;
	}
	
	/**
	 * Verifica se é mudança de ínicio de funcionamento
	 * @return
	 */
	public boolean isMudancaNomeOrDataCurso(){
		return 	isMudancaNomeCurso() || isMudancaDataCurso();
	}
	
	/**
	 * Indica que o tipo da solicitação é Cadastro de Financiador
	 * 
	 * @return
	 */
	public boolean isCadastroFinanciador(){
		return id == CADASTRO_FINANCIADOR;
	}
	
	/**
	 * Indica que o tipo da solicitação é Início de Funcionamento de Curso
	 * 
	 * @return
	 */
	public boolean isInicioFuncionamentoCurso(){
		return id == INICIO_FUNCIONAMENTO_CURSO;
	}
	
	/**
	 * Indica que o tipo da solicitação é de Cadastro de Veículo
	 * 
	 * @return
	 */
	public boolean isCadastroVeiculo(){
		return id == CADASTRO_VEICULO;
	}
	
	/**
	 * Indica que o tipo da solicitação é de início de minter/dinter
	 * @return
	 */
	public boolean isInicioMinterDinter(){
		return id == INICIO_MINTER_DINTER;
	}
	
	/**
	 * Indica que o tipo da solicitação é de fim de minter/dinter
	 * @return
	 */
	public boolean isFimMinterDinter(){
		return id == FIM_MINTER_DINTER;
	}
	
	public boolean isFimPCI(){
		return id == FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES;
	}
	
	public boolean isIndicaoAreaCapes() {
		return id == INDICACAO_DA_AREA_CAPES;
	}
	
	@Override
	public String toString(){
		if(descricao != null && !descricao.isEmpty())
			return descricao;
		else
			return "";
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

	public String getNomeSequencia() {
		return nomeSequencia;
	}

	public void setNomeSequencia(String nomeSequencia) {
		this.nomeSequencia = nomeSequencia;
	}

	public int getAnoSequencia() {
		return anoSequencia;
	}

	public void setAnoSequencia(int anoSequencia) {
		this.anoSequencia = anoSequencia;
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
		
		if(obj instanceof TipoSolicitacao){
			if(this.getId() != 0)
				return ((TipoSolicitacao)obj).getId() == this.getId();
		}
		return false;
	}
	
}
