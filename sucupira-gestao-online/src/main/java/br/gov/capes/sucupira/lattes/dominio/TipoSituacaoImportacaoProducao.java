package br.gov.capes.sucupira.lattes.dominio;

/**
 * Classe que gerencia os tipos de situações possiveis de uma produção durante a importação do Lattes.
 * 
 * @author Rafael Amorim
 *
 */
public class TipoSituacaoImportacaoProducao {
	
	/** Indica que a produção foi desambiguada */
	public static final int DESAMBIGUADA_VIA_SISTEMA = 1;
	
	/** Indica que a produção tem algum autor pendente de desambiguação */
	public static final int PENDENTE_DESAMBIGUACAO_AUTOR = 2;
	
	/** Indica que a produção tem alguma desambiguação com outra produção pendente */
	public static final int PENDENTE_DESAMBIGUACAO_PRODUCAO = 3;
	
	/** Indica que a produção tem alguma desambiguação com outra produção pendente e algum autor pendente de desambiguação */
	public static final int PENDENTE_DESAMBIGUACAO_AUTOR_PRODUCAO = 4;
	
	/** Indica que a produção está confirmada */
	public static final int SEM_PENDENCIAS = 5;
	
	public static String getDescricaoNome(int id){
		if (id == DESAMBIGUADA_VIA_SISTEMA)
			return "Desambiguada Via Sistema";
		else if (id == PENDENTE_DESAMBIGUACAO_AUTOR)
			return "Existe(m) autor(es) não identificado(s)";
		else if (id == PENDENTE_DESAMBIGUACAO_PRODUCAO)
			return "Existe(m) produção(ões) semelhante(s)";
		else if (id == PENDENTE_DESAMBIGUACAO_AUTOR_PRODUCAO)
			return "Existe(m) autor(es) não identificado(s) e produção(ões) semelhante(s)";
		else if (id == SEM_PENDENCIAS)
			return "Sem Pendências";
		
		return "";
	}
	
}