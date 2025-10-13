package br.gov.capes.sucupira.pcn.negocio;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorEnquadramento extends ProcessadorSucupira {

	@EJB
	private ProcessadorPropostaSituacao processadorPropostaSituacao;
	
	public void enquadrar(List<PropostaPrograma> propostas, String justificativa, AreaConhecimento area) throws DAOException, NegocioException{
		
		valida(propostas,area);
		Map<PropostaPrograma, String> mensagensJustificativa = new HashMap<PropostaPrograma, String>();
		//justificativa += ;
		if (ValidatorUtil.isNotEmpty(area)){
			for (PropostaPrograma p : propostas){
				
				mensagensJustificativa.put(p, justificativa + "\n[MUDANÇA DE ÁREA DE AVALIAÇÃO E CONHECIMENTO] \n\n"
								+ "A Área de Avaliação da proposta foi alterada de "+p.getAreaAvaliacao().getNome().trim()+" para "+area.getAreaAvaliacao().getNome().trim()
								+". E a Área de Conhecimento da proposta foi alterada de "+p.getAreaConhecimento().getNome().trim()+" para "+area.getNome().trim()+"."
								+"\n\n[MUDANÇA DE ÁREA DE AVALIAÇÃO E CONHECIMENTO] \n");
				
				getGenericDao().updateFields(PropostaPrograma.class, p.getId(), 
						new String[]{"areaConhecimento.id","areaAvaliacao.id","dsUsuarioUltimaAlteracao","dhUltimaAlteracao"}, 
						new Object[]{area.getId(),area.getAreaAvaliacao().getId(),getUsuarioLogado().getLogin(),new Date()});
				
				p.setAreaConhecimento(area);
				p.setAreaAvaliacao(area.getAreaAvaliacao());
			}
			
			processadorPropostaSituacao.salvaNovaSituacaoProposta(mensagensJustificativa, new TipoSituacaoProposta(TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO), 
					getUsuarioLogado().getPessoaFisica(), propostas);
		} else {
			justificativa += "\n[MUDANÇA DE ÁREA DE AVALIAÇÃO E CONHECIMENTO] \n\n"
							+"Área de avaliação e conhecimento não alteradas."
							+"\n\n[MUDANÇA DE ÁREA DE AVALIAÇÃO E CONHECIMENTO] \n";
			
			processadorPropostaSituacao.salvaNovaSituacaoProposta(justificativa, new TipoSituacaoProposta(TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO), 
					getUsuarioLogado().getPessoaFisica(), propostas);
		}
	}
	
	private void valida(List<PropostaPrograma> propostas, AreaConhecimento areaConhecimento) throws NegocioException{
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		Map<PropostaPrograma,Boolean> situacoes = getDao(PropostaSituacaoDao.class).existeSituacaoHistoricoProposta(SucupiraUtil.getIdsObjetos(propostas), 
				TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO);
		
		for (Entry<PropostaPrograma,Boolean> pares : situacoes.entrySet()){
			
			if (pares.getValue())
				erros.addErro("A proposta "+pares.getKey().getNumeroAno()+" já foi enquadrada anteriormente.");
			
		}
		
		if (ValidatorUtil.isNotEmpty(areaConhecimento)){
			if (areaConhecimento.getAreaAvaliacao().getId() >= AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO){
				erros.addErro("Área de avaliação não permitida para enquadramento.");
			}
		}
		
		if (!erros.isEmpty()){
			throw new NegocioException(erros);
		}
		
	}
	
}
