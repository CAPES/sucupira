package br.gov.capes.sucupira.gestaoppg.dominio;

/**
 * Responsável pelas mensagens de Status de Chamado
 * 
 * @author Mário Melo
 *
 */
public class StatusChamado {
	
	/** Constante que indica o status de aberto. */
	public final static int ABERTO = 1;
	
	/** Constante que indica o status de finalizado. */
	public final static int FINALIZADO = 2;
	
	/** Constante que indica o status de respondido. */
	public final static int RESPONDIDO = 3;
	
	/** Constante que indica o status de cancelado. */
	public final static int CANCELADO = 4;
	
	public final static String getDescricao(int situacao) {
		switch (situacao) {
		case ABERTO:
			return "Aberto";
		case RESPONDIDO:
			return "Respondido";
		case FINALIZADO:
			return "Finalizado";
		case CANCELADO:
			return "Cancelado";
		default:
			return "";
		}
	}
	
}
