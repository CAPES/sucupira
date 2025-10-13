package br.gov.capes.sucupira.lattes.jsf;

import javax.inject.Named;

import br.gov.capes.arq.jsf.AbstractMBean;

/**
 * Responsável pelas mensagens exibidas nas telas dos casos de uso da importação lattes.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
public class MensagemImportacaoLattes extends AbstractMBean{
	
	/**
	 * Retorna o texto explicativo para as produções
	 * 
	 * @return
	 */
	public String getTextoExplicativoProducao(){
		return 	"As produções abaixo são provenientes do Currículos Lattes do docente selecionado. Clique no ícone importar <img src=\"" + 
			getCurrentRequest().getContextPath() + "/images/imp.png\"/> para verificar a situação de cada uma delas. " +
			"<br/>As produções que forem importadas serão deslocadas para o final da página." + 
			"<br/>ATENÇÃO: Após a importação do lattes, verifique na lista de produções intelectuais se ainda existem pendências de preenchimento, " +
			"sinalizadas com o ícone<img src=\"" + getCurrentRequest().getContextPath() + "/images/exclamacao.png\"/>";
	}
	
	/**
	 * Retorna o texto explicativo para os autores
	 * 
	 * @return
	 */
	public String getTextoExplicativoAutores(){
		return "Clique no ícone <img src=\""+ getCurrentRequest().getContextPath() + "/images/associado.png\"/> " +
			"para associar o(s) autor(es) da(s) produção(ões) à(s) categoria(s) cadastrada(s) em seu Programa. " +
			"<br/>Caso o (co)autor não esteja cadastrado, cadastre-o ou registre-o com a opção “Sem Categoria”.";
	}
	
	/**
	 * Retorna o texto explicativo para a tela de associação de autores e produções
	 * 
	 * @return
	 */
	public String getTextoExplicativoAssociacaoProducao(){
		return "Já existe uma produção importada com título similar. Clique na lupa para ver os detalhes dessa produção. Se quiser substituir a produção já importada pela atual, " +
				"selecione a produção abaixo e clique em <i>Associar produções</i>; caso contrário, ignore a informação e importe a nova produção normalmente";
	}
	
	public String getTextoExplicativoBuscaPessoasFora(){
		return "Se o sistema não encontrou o coautor, realize a consulta por partes do nome, abreviatura ou CPF. Os demais filtros podem ser utilizados para o refinamento da busca.";
	}
	
}