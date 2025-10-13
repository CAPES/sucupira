package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.Date;
import java.util.HashMap;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade de regra de verificação
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="regra_verificacao", schema="ppg_coleta")
public class RegraVerificacao  implements PersistDBLog{
	
	/** Constante que indica regra do tipo erro */
	public final static Character TIPO_ERRO = 'E';
	
	/** Constante que indica regra do tipo aviso */
	public final static Character TIPO_AVISO = 'A';
	
	/** Constante que indica o resultado da operação cadastrada. */
	public final static int SUCESSO = 1;
	public final static int LISTA_VAZIA = 2;
	public final static int ERRO = 3;
	public final static int VAZIO = 4;
	public final static int SQL_NAO_PERMITIDO = 5;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_regra_verificacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_regra_verificacao")
	private long id;
	
	/** Indica o nome da regra */
	@Column(name = "NM_REGRA_VERIFICACAO")
	private String nome;
	
	/** Indica a descrição sobre a regra */
	@Column(name = "DS_REGRA_VERIFICACAO")
	private String descricao;
	
	/**
	 * E -> Erro / A -> Aviso
	 */
	@Column(name = "TP_REGRA_VERIFICACAO")
	private Character tipoRegra;
	
	/** Indica a operação referente a regra */
	@Lob
	@Column(name = "TX_OPERACAO")
	private String txOperacao;
	
	/** Indica se está ativo */
	@Column(name = "IN_ATIVO")
	private boolean inAtivo;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica se o componente é selecionado */
	@Transient
	private boolean selecionado;
	
	/** Indica se possui parâmetro */
	@Transient
	private boolean possuiParametro;
	
	/** Indica o valor de parâmetro */
	@Transient
	private HashMap<String, String> parametroValor;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getTxOperacao() {
		return txOperacao;
	}

	public void setTxOperacao(String txOperacao) {
		this.txOperacao = txOperacao;
	}

	public boolean isInAtivo() {
		return inAtivo;
	}

	public void setInAtivo(boolean inAtivo) {
		this.inAtivo = inAtivo;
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

	/**
	 * Retorna a descrição sobre o tipo de regra
	 * 
	 * @return
	 */
	public String getDescricaoTipoRegra(){
		if(tipoRegra == null)
			return "";
		
		if(tipoRegra.equals(RegraVerificacao.TIPO_ERRO))
			return "Erro";
		else 
			return "Aviso";
	}
	
	public boolean isTipoErro(){
		return tipoRegra.equals('E');
	}
	
	public Character getTipoRegra() {
		return tipoRegra;
	}

	public void setTipoRegra(Character tipoRegra) {
		this.tipoRegra = tipoRegra;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public boolean isPossuiParametro() {
		return possuiParametro;
	}

	public void setPossuiParametro(boolean possuiParametro) {
		this.possuiParametro = possuiParametro;
	}

	public HashMap<String, String> getParametroValor() {
		return parametroValor;
	}

	public void setParametroValor(HashMap<String, String> parametroValor) {
		this.parametroValor = parametroValor;
	}
}
