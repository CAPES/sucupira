package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa a situação da solicitação de mudança de área de uma proposta
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="situacao_prop_mudanca_area", schema="ppg_avaliacao")
public class SituacaoMudancaAreaProposta implements PersistDBLog{
	
	/** Constante que indica a situação é solicitada pelo coordenador */
	public final static long SOLICITADA_PELO_CONSULTOR = 1;
	
	/** Constante que indica a situação é solicitada pelo coordenador */
	public final static long SOLICITADA_PELO_COORDENADOR = 2;
	
	/** Constante que indica o status de Homologação */
	public final static long HOMOLOGADA = 3;
	
	/** Constante que indica o status de Recusada */
	public final static long RECUSADA = 4;
	
	/** Constante que indica a situação é recusada pelo coordenador */
	public final static long RECUSADA_PELO_COORDENADOR_AREA_ORIGEM = 5;
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_situacao_prop_mudanca_area")
	private long id;
	
	/** Descrição da situação da solicitação */
	@Column(name="ds_situacao_prop_mudanca_area")
	private String descricao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Construtor
	 */
	public SituacaoMudancaAreaProposta(){
		
	}
	
	public SituacaoMudancaAreaProposta(long id){
		this.id = id;
	}
	
	/**
	 * Indica que está solicitada.
	 * 
	 * @return
	 */
	public static boolean isSolicitada(long id){
		return id == SOLICITADA_PELO_CONSULTOR || id == SOLICITADA_PELO_COORDENADOR;
	}
	
	public static List<Long> getSolicitadas(){
		List<Long> lista = new ArrayList<Long>();
		
		lista.add(SOLICITADA_PELO_CONSULTOR);
		lista.add(SOLICITADA_PELO_COORDENADOR);
		
		return lista;
	}
	
	/**
	 * Indica se está solicitada
	 * 
	 * @return
	 */
	public boolean isSolicitada(){
		return id == SOLICITADA_PELO_CONSULTOR || id == SOLICITADA_PELO_COORDENADOR;
	}
	
	/**
	 * Indica se está solicitada pelo consultor
	 * 
	 * @return
	 */
	public boolean isSolicitadaConsultor(){
		return id == SOLICITADA_PELO_CONSULTOR;
	}
	
	/**
	 * Indica se está solicitada pelo coordenador
	 * 
	 * @return
	 */
	public boolean isSolicitadaCoordenador(){
		return id == SOLICITADA_PELO_COORDENADOR;
	}
	
	/**
	 * Indica que está homologada
	 * 
	 * @return
	 */
	public boolean isHomologada(){
		return id == HOMOLOGADA;
	}
	
	/**
	 * Indica que está recusada
	 * 
	 * @return
	 */
	public boolean isRecusada(){
		return id == RECUSADA;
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
	
}