package br.gov.capes.sucupira.pcn.dominio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class StatusSolicitacaoCancelamento implements Serializable {
		
		/** Constante que indica o status de Aguardando Homologação */
		public final static int AGUARDANDO_HOMOLOGACAO = 1;
		
		/** Constante que indica o status de Recusado */
		public final static int RECUSADO = 2;
		
		/** Constante que indica o status de Homologado */
		public final static int HOMOLOGADO = 3;
		
		/** Indica o status da solicitação de alteração. */
		private int status;
		
		public StatusSolicitacaoCancelamento(int status){
			this.status = status;
		}
		
		/**
		 * Responsável por retornar todas as situações das solicitações
		 * 
		 * @return
		 */
		public static List<StatusSolicitacaoCancelamento> getSituacoes(){
			List<StatusSolicitacaoCancelamento> situacoes = new ArrayList<StatusSolicitacaoCancelamento>();
			situacoes.add(new StatusSolicitacaoCancelamento(AGUARDANDO_HOMOLOGACAO));
			situacoes.add(new StatusSolicitacaoCancelamento(RECUSADO));
			situacoes.add(new StatusSolicitacaoCancelamento(HOMOLOGADO));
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
				case AGUARDANDO_HOMOLOGACAO:
					return "AGUARDANDO HOMOLOGAÇÃO DA CAPES";
				case RECUSADO:
					return "RECUSADO";
				case HOMOLOGADO:
					return "HOMOLOGADO";
				default:
					return "";
			}
		}
		
		/**
		 * Indica que está com status de Enviado
		 * 
		 * @return
		 */
		public boolean isAguardandoHomologacao(){
			return status == AGUARDANDO_HOMOLOGACAO;
		}
		
		/**
		 * Indica que está com status de Autorizado
		 * 
		 * @return
		 */
		public boolean isRecusado(){
			return status == RECUSADO;
		}
		
		/**
		 * Indica que está com status de Homologado
		 * 
		 * @return
		 */
		public boolean isHomologado(){
			return status == HOMOLOGADO;
		}
		
		public int getStatus() {
			return status;
		}

		public void setStatus(int status) {
			this.status = status;
		}

	}
