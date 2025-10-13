package br.gov.capes.sucupira.gestaoppg.dominio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa o status de uma solicitação
 * 
 * @author Thalisson Muriel
 *
 */
public class StatusSolicitacao implements Serializable {
	
	/** Constante que indica o status de Enviada */
	public final static int ENVIADA = 1;
	
	/** Constante que indica o status de Autorizada */
	public final static int AUTORIZADA = 2;
	
	/** Constante que indica o status de Homologada */
	public final static int HOMOLOGADA = 3;
	
	/** Constante que indica o status de Retornada */
	public final static int RETORNADA = 4;
	
	/** Constante que indica o status de Recusada */
	public final static int RECUSADA = 5;
	
	/** Constante que indica o status para homologação pelo coordenador da área de origem */
	public final static int HOMOLOGAR_COORD_AREA_ORIGEM = 6;
	
	/** Constante que indica o status para homologação pelo coordenador da área de destino */
	public final static int HOMOLOGAR_COORD_AREA_DESTINO = 7;
	
	/** Constante que indica o status é de A PUBLICAR */
	public final static int A_PUBLICAR = 8;
	
	/** Constante que indica o status de PUBLICADA */
	public final static int PUBLICADA = 9;
	
	/** Constante que indica a espera pela avaliação do coordenador de área de avaliação do programa */
	public final static int AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO = 10;
	
	/** Constante que indica que a solicitação foi homologada pelo coordenador de área de 
	 * avaliação do programa */
	public final static int HOMOLOGADO_AREA_AVALIACAO = 11;
	
	/** Constante que indica o status de Retornada para coordenador da área de origem */
	public final static int RETORNADA_COORD_AREA_ORIGEM = 12;
	
	/** Constante que indica o status de Retornada para coordenador da área de destino */
	public final static int RETORNADA_COORD_AREA_DESTINO = 13;
	
	/** Constante que indica o status de Retornada para coordenador da área de destino */
	public final static int CANCELADA = 14;
	
	/** Indica o status da solicitação de alteração. */
	private int status;
	
	public StatusSolicitacao() {
	}
	
	public StatusSolicitacao(int status){
		this.status = status;
	}
	
	/**
	 * Responsável por retornar todas as situações das solicitações
	 * 
	 * @return
	 */
	public static List<StatusSolicitacao> getSituacoes(){
		List<StatusSolicitacao> situacoes = new ArrayList<StatusSolicitacao>();
		situacoes.add(new StatusSolicitacao(ENVIADA));
		situacoes.add(new StatusSolicitacao(AUTORIZADA));
		situacoes.add(new StatusSolicitacao(HOMOLOGADA));
		situacoes.add(new StatusSolicitacao(RETORNADA));
		situacoes.add(new StatusSolicitacao(RECUSADA));
		situacoes.add(new StatusSolicitacao(HOMOLOGAR_COORD_AREA_ORIGEM));
		situacoes.add(new StatusSolicitacao(HOMOLOGAR_COORD_AREA_DESTINO));
		situacoes.add(new StatusSolicitacao(A_PUBLICAR));
		situacoes.add(new StatusSolicitacao(PUBLICADA));
		situacoes.add(new StatusSolicitacao(AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO));
		situacoes.add(new StatusSolicitacao(HOMOLOGADO_AREA_AVALIACAO));
		situacoes.add(new StatusSolicitacao(RETORNADA_COORD_AREA_ORIGEM));
		situacoes.add(new StatusSolicitacao(RETORNADA_COORD_AREA_DESTINO));
		situacoes.add(new StatusSolicitacao(CANCELADA));
		return situacoes;
	}
	
	/**
	 * Indica a descrição do status de uma solicitação
	 * 
	 * @return
	 */
	public String getDescricao() {
		return getDescricao(status);
	}
	
	/**
	 * Dado um status, retorna a descrição do mesmo
	 * @param status
	 * @return
	 */
	public static String getDescricao(int status){
		switch (status) {
			case ENVIADA:
				return "A HOMOLOGAR PELO PRÓ-REITOR";
			case AUTORIZADA:
				return "AGUARDANDO HOMOLOGAÇÃO DA CAPES";
			case HOMOLOGADA:
				return "HOMOLOGADA";
			case RETORNADA:
				return "RETORNADA";
			case RECUSADA:
				return "RECUSADA";
			case HOMOLOGAR_COORD_AREA_ORIGEM:
				return "A HOMOLOGAR - ÁREA DE ORIGEM";
			case HOMOLOGAR_COORD_AREA_DESTINO:
				return "A HOMOLOGAR - ÁREA DE DESTINO";
			case A_PUBLICAR:
				return "A PUBLICAR";
			case PUBLICADA:
				return "PUBLICADA";
			case AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO:
				return "AGUARDANDO HOMOLOGAÇÃO DA ÁREA DE AVALIAÇÃO";
			case HOMOLOGADO_AREA_AVALIACAO:
				return "HOMOLOGADA PELA ÁREA DE AVALIAÇÃO";
			case RETORNADA_COORD_AREA_ORIGEM:
				return "RETORNADA PARA COORDENADOR DE ÁREA DE ORIGEM";
			case RETORNADA_COORD_AREA_DESTINO:
				return "RETORNADA PARA COORDENADOR DE ÁREA DE DESTINO";
			case CANCELADA:
				return "CANCELADA";
			default:
				return "";
		}
	}
	
	/**
	 * Indica que está com status de Enviado
	 * 
	 * @return
	 */
	public boolean isEnviado(){
		return status == ENVIADA;
	}
	
	/**
	 * Indica que está com status de Autorizado
	 * 
	 * @return
	 */
	public boolean isAutorizado(){
		return status == AUTORIZADA;
	}
	
	/**
	 * Indica que está com status de Homologado
	 * 
	 * @return
	 */
	public boolean isHomologado(){
		return status == HOMOLOGADA;
	}
	
	/**
	 * Indica que está com status de Retornada
	 * 
	 * @return
	 */
	public boolean isRetornada(){
		return status == RETORNADA;
	}
	
	/**
	 * Indica que está com status de Recusada
	 * 
	 * @return
	 */
	public boolean isRecusada(){
		return status == RECUSADA;
	}
	
	/**
	 * Indica que está com status para homologação do coordenador da área de origem
	 * 
	 * @return
	 */
	public boolean isHomologarAreaOrigem(){
		return status == HOMOLOGAR_COORD_AREA_ORIGEM;
	}
	
	/**
	 * Indica que está com status para homologação do coordenador da área de destino
	 * 
	 * @return
	 */
	public boolean isHomologarAreaDestino(){
		return status == HOMOLOGAR_COORD_AREA_DESTINO;
	}
	
	/**
	 * Indica que está com status de A PUBLICAR
	 * 
	 * @return
	 */
	public boolean isAPublicar(){
		return status == A_PUBLICAR;
	}
	
	/**
	 * Indica que está com status de retornada para o coordenador da área de origem
	 * 
	 * @return
	 */
	public boolean isRetornadaCoordenadorAreaOrigem(){
		return status == RETORNADA_COORD_AREA_ORIGEM;
	}
	
	/**
	 * Indica que está com status de retornada para o coordenador da área de destino
	 * 
	 * @return
	 */
	public boolean isRetornadaCoordenadorAreaDestino(){
		return status == RETORNADA_COORD_AREA_DESTINO;
	}
	
	
	/** Indica a espera pela avaliação do coordenador de área de avaliação do programa */
	public boolean isPendenteAvaliacaoCoordAreaAvaliacaoProg(){
		return status == AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO;
	}
	
	public boolean isSolicitacaoPendente() {
		if (status == ENVIADA || status == AUTORIZADA || status == RETORNADA)
			return true;
		return false;
	}
	
	public boolean isSolicitacaoConcluida() {
		if (status == RECUSADA || status == HOMOLOGADA)
			return true;
		return false;
	}
	
	/** Indica que a solicitação foi homologada pelo coordenador de área de avaliação do programa */
	public boolean isHomologadoAvaliacaoCoordAreaAvaliacaoProg(){
		return status == HOMOLOGADO_AREA_AVALIACAO;
	}
	
	/**
	 * Indica que está com status de PUBLICADA
	 * 
	 * @return
	 */
	public boolean isPublicada(){
		return status == PUBLICADA;
	}
	
	public boolean isCancelada(){
		return status == CANCELADA;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

}
