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

import br.gov.capes.comum.ppg_coleta.adapter.dominio.FilaProcessamentoAdapter;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade responsável por controlar o processamento do envio do coleta
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="fila_processamento", schema="ppg_coleta")
public class FilaProcessamento implements FilaProcessamentoAdapter {

	/** Atributos que indicam a situação do processamento */
	public final static int NAO_PROCESSADO = 1;
	public final static int EM_PROCESSAMENTO = 2;
	public final static int PROCESSAMENTO_CONCLUIDO = 3;
	public final static int ERRO_PROCESSAMENTO = 4;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_fila_processamento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_fila_processamento")
	private long id;
	
	/** Representa o programa que solicitou o envio do coleta */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa a clientela em que o programa está contido quando foi solicitado o envio */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_clientela_programa")
	private ClientelaPrograma clientelaPrograma;

	/** Representa o coordenador de programa */
	@ManyToOne
	@JoinColumn(name="id_relacionamento_programa_ies")
	private CoordenadorPrograma coordenador;
	
	/** Indica a situação da fila de processamento */
	@Column(name="situacao")
	private int situacao;
	
	/** Indica o número de solicitação de processamento */
	@Column(name="NR_SOLICITACAO_PROCESSAMENTO")
	private long numero;
	
	/** Indica o ano de solicitação */
	@Column(name="AN_SOLICITACAO_PROCESSAMENTO")
	private int ano;
	
	/** Indica o usuário logado do coordenador */
	@Column(name="DS_LOGIN")
	private String loginCoordenador;
	
	/** Indica o email do coordenador */
	@Column(name="ds_correio_eletronico")
	private String emailCoordenador;
	
	/** Usuário que realizou a última altera */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	/**
	 * Construtor
	 */
	public FilaProcessamento(){
		
	}
	
	public FilaProcessamento(long id){
		this.id = id;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public int getSituacao() {
		return situacao;
	}

	public void setSituacao(int situacao) {
		this.situacao = situacao;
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

	public CoordenadorPrograma getCoordenador() {
		return coordenador;
	}

	public void setCoordenador(CoordenadorPrograma coordenador) {
		this.coordenador = coordenador;
	}

	public String getLoginCoordenador() {
		return loginCoordenador;
	}

	public void setLoginCoordenador(String loginCoordenador) {
		this.loginCoordenador = loginCoordenador;
	}

	public String getEmailCoordenador() {
		return emailCoordenador;
	}

	public void setEmailCoordenador(String emailCoordenador) {
		this.emailCoordenador = emailCoordenador;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}
	
	public String getNumeroAno(){
		return (numero>0 ? numero : "-") + "/" + (ano>0 ? ano : "-");
	}
	
	/**
	 * Retorna a situação da fila de processamento
	 * 
	 * @return
	 */
	public String getDsSituacao(){
		if(situacao == NAO_PROCESSADO)
			return "Não processado";
		else if(situacao == EM_PROCESSAMENTO)
			return "Em processamento";
		else if(situacao == PROCESSAMENTO_CONCLUIDO)
			return "Processamento concluído";
		else if(situacao == ERRO_PROCESSAMENTO)
			return "Erro no processamento";
			
		return "-";
	}
	
	/**
	 * Retorna a situação do processamento
	 * 
	 * @return
	 */
	public static String getDsSituacao(int idSituacao){
		if(idSituacao == NAO_PROCESSADO)
			return "Não processado";
		else if(idSituacao == EM_PROCESSAMENTO)
			return "Em processamento";
		else if(idSituacao == PROCESSAMENTO_CONCLUIDO)
			return "Processamento concluído";
		else if(idSituacao == ERRO_PROCESSAMENTO)
			return "Erro no processamento";
			
		return "-";
	}
	
	public boolean isSituacaoErro(){
		return situacao == ERRO_PROCESSAMENTO;
	}
	
	public boolean isSituacaoConcluido(){
		return situacao == PROCESSAMENTO_CONCLUIDO;
	}
	
	public boolean isSituacaoEmProcessamento(){
		return situacao == EM_PROCESSAMENTO;
	}
	
	public boolean isSituacaoNaoProcessado() {
		return situacao == NAO_PROCESSADO;
	}
	
	@Override
	public long NAO_PROCESSADO() {
		return NAO_PROCESSADO;
	}
	
	@Override
	public long ERRO_PROCESSAMENTO() {
		return ERRO_PROCESSAMENTO;
	}
	
	@Override
	public long PROCESSAMENTO_CONCLUIDO() {
		return PROCESSAMENTO_CONCLUIDO;
	}
	
	@Override
	public long EM_PROCESSAMENTO() {
		return EM_PROCESSAMENTO;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public ClientelaPrograma getClientelaPrograma() {
		return clientelaPrograma;
	}

	public void setClientelaPrograma(ClientelaPrograma clientelaPrograma) {
		this.clientelaPrograma = clientelaPrograma;
	}
	
}