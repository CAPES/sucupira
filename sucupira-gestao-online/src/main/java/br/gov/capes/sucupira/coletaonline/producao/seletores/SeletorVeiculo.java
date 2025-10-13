package br.gov.capes.sucupira.coletaonline.producao.seletores;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IIdentificadorVeiculoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IVeiculoPublicacaoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.IdentificadorVeiculoAdapter;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;


/**
 * 
 * Seletor da Entidade Veículo
 * 
 * @author Thiago Adelino
 *
 */
@Named
@ApplicationScoped
public class SeletorVeiculo extends AbstractSeletor{
	
	private static final long serialVersionUID = 942399961153621701L;

	@Inject
	private IVeiculoPublicacaoDao veiculoPublicacaoDao;
	
	@Inject
	private IIdentificadorVeiculoDao identificadorVeiculoDao;
	
	public List<SelectItem> listaItens(String valor) throws Exception {
		if(ValidatorUtil.isEmpty(valor))
			return toSelectItens(new ArrayList<>(), "id", "identificadorTitulo");
		else {
			if(ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITA_CONSULTA_OTIMIZADA_QUALIS))
				return toSelectItens(veiculoPublicacaoDao.findByTituloCodigoOtimizado(valor), "id", "identificadorTitulo");
			else return toSelectItens(veiculoPublicacaoDao.findByTituloCodigo(valor), "id", "identificadorTitulo");
		}
	}
	
	public String getValor(String valor) throws Exception {
		String retorno = "";
		
		if(!ValidatorUtil.isEmpty(valor) && !valor.equals("0")){
			retorno = veiculoPublicacaoDao.findTituloById(Long.parseLong(valor));
			IdentificadorVeiculoAdapter ident = identificadorVeiculoDao.findByVeiculo(Long.parseLong(valor));
			if(ident!=null && ident.getCodigo()!=null)
				retorno = "("+ident.getCodigo() + ") " + retorno;
		}
		return retorno;
	}
	
}