package br.gov.capes.sucupirabase.mensagem.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupirabase.mensagem.dominio.Mensagem;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorMensagem extends ProcessadorSucupira {

	private void validate(Mensagem m) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (m == null)
			throw new NegocioException("Os dados da mensagem não foram preenchidos.");
		
		if (ValidatorUtil.isEmpty(m.getTitulo())
				|| ValidatorUtil.isEmpty(m.getDescricao())
				|| ValidatorUtil.isEmpty(m.getDhInicio()))
			throw new NegocioException("Dados obrigatórios da mensagem não foram preenchidos.");
		
		if (ValidatorUtil.isNotEmpty(m.getDhFim()))
			if (m.getDhFim().before(m.getDhInicio()))
				lista.addErro("A data/hora de ínicio da mensagem deve ser anterior ou igual a data/hora de fim.");
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	public void cadastrar(Mensagem m) throws NegocioException, DAOException {
		validate(m);
		save(m);
	}
	
	public void excluir(Mensagem m) throws DAOException {
		remove(m);
	}
	
}
