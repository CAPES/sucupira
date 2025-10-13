package br.gov.capes.sucupira.coletaonline.producao.seletores.validador;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.ClausulaSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.DescritorSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.ProjecaoSeletor;

@Named
public class DescritorSeletorValidador implements Serializable{

	public ListaMensagemNegocio valida(DescritorSeletor descritor) {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (!isContemClassePrincipal(descritor))
			erros.addErro("Entidade do seletor não selecionada.");
		
		if (!isContemClausulaFiltro(descritor))
			erros.addErro("É necessário haver ao menos uma cláusula de filtro no seletor.");
		
		if (!isContemIdentificadorSeletor(descritor))
			erros.addErro("Nenhum atributo foi selecionado como identificador do seletor.");
		
		if (!isContemValorSeletor(descritor))
			erros.addErro("Nenhum atributo foi selecionado como valor do seletor.");
		
		if (!isContemValorClausulaSeletor(descritor))
			erros.addErro("É necessário que haja um valor associado as cláusulas que não são filtros do seletor.");
		
		if (!isExpressaoValida(descritor))
			erros.addErro("É necessário que haja um parâmetro na expressão de retorno do seletor.");
		
		return erros;
	}
	
	public void validaRegrasNegocio(DescritorSeletor descritor) throws NegocioException {
		ListaMensagemNegocio erros = valida(descritor);
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	public boolean isDescritorSeletorValido(DescritorSeletor descritor) {
		return valida(descritor).isEmpty();
	}
	
	public boolean isExpressaoValida(DescritorSeletor descritor) {
		
		if (ValidatorUtil.isEmpty(descritor) || ValidatorUtil.isEmpty(descritor.getExpressao()))
			return false;
		
		if (isContemValorSeletor(descritor)) {
			Pattern padrao = Pattern.compile("\\$\\d{1,}");
			
			int i = 0;
			for (ProjecaoSeletor p : descritor.getProjecao()) {
				if (p.isVlSeletor())
					i++;
			}
			
			Matcher matcher = padrao.matcher(descritor.getExpressao());

			while (matcher.find()) {
				for (int k = 1; k <= i; k++) {
					if (matcher.group(0).contains("$"+String.valueOf(k)))
						return true;
				}
			}
		}
		
		return false;
	}
	
	public boolean isContemClassePrincipal(DescritorSeletor descritor) {
		
		return ValidatorUtil.isNotEmpty(descritor) && ValidatorUtil.isNotEmpty(descritor.getClasse());
		
	}
	
	public boolean isContemIdentificadorSeletor(DescritorSeletor descritor) {
		
		if (ValidatorUtil.isNotEmpty(descritor) && ValidatorUtil.isNotEmpty(descritor.getProjecao())){
			for (ProjecaoSeletor projecao : descritor.getProjecao()) {
				if (projecao.isIdSeletor())
					return true;
			}
		}
		return false;
	}
	
	public boolean isContemValorSeletor(DescritorSeletor descritor) {
		
		if (ValidatorUtil.isNotEmpty(descritor) && ValidatorUtil.isNotEmpty(descritor.getProjecao())){
			for (ProjecaoSeletor projecao : descritor.getProjecao()) {
				if (projecao.isVlSeletor())
					return true;
			}
		}
		return false;
	}
	
	public boolean isContemClausulaFiltro(DescritorSeletor descritor) {
		
		if (ValidatorUtil.isNotEmpty(descritor) && ValidatorUtil.isNotEmpty(descritor.getClausulas())){
			for (ClausulaSeletor clausula : descritor.getClausulas()) {
				if (clausula.isFiltro())
					return true;
			}
		}
		return false;
	}
	
	public boolean isContemValorClausulaSeletor(DescritorSeletor descritor) {
		
		if (ValidatorUtil.isNotEmpty(descritor) && ValidatorUtil.isNotEmpty(descritor.getClausulas())){
			boolean existeParam = true;
			for (ClausulaSeletor clausula : descritor.getClausulas()) {
				if (!clausula.isFiltro() && ValidatorUtil.isEmpty(clausula.getParam())) {
					existeParam = false;
					break;
				}
			}
			return existeParam;
		} else {
			return false;
		}
	}
}
