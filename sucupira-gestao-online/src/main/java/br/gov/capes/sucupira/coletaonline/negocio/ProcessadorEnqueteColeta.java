package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.EnqueteColetaDao;
import br.gov.capes.sucupira.coletaonline.dominio.EnqueteColeta;

/**
 * @author taeko
 * 
 * Responsável por centralizar as regras de negócio e operação sobre os registros da enquete do coleta online
 */

@Stateless
public class ProcessadorEnqueteColeta extends ProcessadorCadastro {

	@Inject
	private EnqueteColetaDao dao;
	
	public void cadastrar(EnqueteColeta enquete) throws NegocioException, DAOException{
		validate(enquete);
		enquete.setDataCadastro(new Date());
		save(enquete);
	}
	
	public void cadastrar(List<EnqueteColeta> enquetes) throws DAOException, NegocioException{
		
		for (EnqueteColeta e : enquetes)
			validate(e);
		
		Date dtCadastro = new Date();
		
		for (EnqueteColeta e : enquetes){
			e.setDataCadastro(dtCadastro);
			save(e);
		}
		
	}
	
	private void validate(EnqueteColeta enquete) throws NegocioException{
		
		ListaMensagens lista = new ListaMensagens();
		
		if (enquete == null)
			throw new NegocioException("Resposta da enquete não encontrada.");
		
		ValidatorUtil.validateRequired(enquete.getClientelaDetalhe(), lista, "Não foi encontrado o calendário associado a enquete.");
		ValidatorUtil.validateRequired(enquete.getPrograma(), lista, "Não foi encontrado o programa associado a enquete.");
		
		if (ValidatorUtil.isNotEmpty(enquete.getClientelaDetalhe()) && ValidatorUtil.isNotEmpty(enquete.getPrograma())){
			
			ValidatorUtil.validateRequired(enquete.getResposta(), lista, "Não foi encontrada a resposta da enquete para o programa '"
					+enquete.getPrograma().getDescricao()+"'.");
			
			if (dao.existeRespotaEnqueteByClientelaDetalhePeriodoPrograma(enquete.getClientelaDetalhe().getId(), enquete.getPrograma().getId()))
				lista.addErro("Já possuimos a resposta da enquete para o programa '"+enquete.getPrograma().getDescricao()
						+"' no calendário '"+enquete.getClientelaDetalhe().getCalendario().getDenominacao()+"'.");
			
		} else {
			ValidatorUtil.validateRequired(enquete.getResposta(), lista, "Nenhuma alternativa foi selecionada como resposta para enquete.");
			lista.addErro("A enquete não possui os dados necessários para o cadastro da resposta. Por favor, tente novamente.");
		}
		
		if (ValidatorUtil.isNotEmpty(enquete.getResposta()) && enquete.respostaNaoPertenceAsAlternativas())
			lista.addErro("Foi identificada uma resposta que não está presente nas alternativas.");
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
}
