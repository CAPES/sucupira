package br.gov.capes.sucupira.avaliacao.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.AcessoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AcessoAvaliacaoPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorAcessoAvaliacaoPrograma extends ProcessadorSucupira {

	public void cadastrar(AcessoAvaliacaoPrograma acesso) throws DAOException, NegocioException{
		
		valida(acesso);
		
		AcessoAvaliacaoPrograma acessoBase = getDao(AcessoAvaliacaoProgramaDao.class).findByContextoAvaliacao(acesso.getClientela().getId());
		if (ValidatorUtil.isNotEmpty(acessoBase)){
			acessoBase.setInicio(acesso.getInicio());
			acessoBase.setFim(acesso.getFim());
			update(acessoBase);
		} else {
			save(acesso);
		}
	}

	private void valida(AcessoAvaliacaoPrograma acesso) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (acesso == null)
			throw new NegocioException("Não foi possível realizar a liberação de acesso a comissão.");
		
		if (ValidatorUtil.isEmpty(acesso.getClientela()))
			lista.addErro("É necessário informar a agenda/clientela para realizar a liberação do acesso aos programas.");
		
		if (ValidatorUtil.isEmpty(acesso.getInicio()))
			lista.addErro("É necessário informar a data inicial da liberação do acesso a comissão.");
		
		if (ValidatorUtil.isNotEmpty(acesso.getFim())){
			if(!ValidatorUtil.validateCampoDate(acesso.getFim(), "", null))
				lista.addErro("A data final de acesso está em um formato inválido.");
			
			if(!ValidatorUtil.validaOrdemTemporalDatas(acesso.getInicio(), acesso.getFim(), false, "Período do Acesso", null))
				lista.addErro("As datas de inicial e final de acesso não apresenta ordem temporal correta (data inicial anterior a data final).");
			
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
}
