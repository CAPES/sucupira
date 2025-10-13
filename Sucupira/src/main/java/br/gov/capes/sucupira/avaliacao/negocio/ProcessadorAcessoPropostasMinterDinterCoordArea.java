package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.Date;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sucupira.avaliacao.dao.AcessoPropostasMinterDinterCoordAreaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AcessoPropostasMinterDinterCoordArea;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações de regara de negócio que envolvem o acesso
 * às propostas Minter/Dinter pelo coordenador de área
 * 
 * @author Breno Pessoa
 *
 */
@Stateless
public class ProcessadorAcessoPropostasMinterDinterCoordArea extends ProcessadorSucupira {
	
	@Inject
	private AcessoPropostasMinterDinterCoordAreaDao dao;
	
	/**
	 * Responsável por cadastrar uma permissão para o coordenador de área.
	 * 
	 * @param permissao
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void cadastrar(Date dataInicial, Date dataFinal, AreaAvaliacao area, TipoEtapa tipoEtapa, long tipoAcesso, Map<PropostaMinterDinter, Boolean> propostas, EventoSAE evento) throws DAOException, NegocioException{
		Map<Long, AcessoPropostasMinterDinterCoordArea> mapaPermissoes = dao.findByAreaProposta(area.getId(), tipoEtapa.getId(), tipoAcesso, CollectionUtil.toList(propostas.keySet()),null);
		
		for(PropostaMinterDinter proposta : propostas.keySet()){
			AcessoPropostasMinterDinterCoordArea permissao = new AcessoPropostasMinterDinterCoordArea();
			
			if(mapaPermissoes.containsKey(proposta.getId())){
				permissao = mapaPermissoes.get(proposta.getId());
				
				if(propostas.get(proposta)){
					AcessoPropostasMinterDinterCoordArea permDB = dao.findByPrimaryKey(permissao);
					if(ValidatorUtil.isNotEmpty(permDB)){
						
						permDB.setTipoAcesso(tipoAcesso);
						permDB.setTipoEtapa(tipoEtapa);
						permDB.setDataInicial(dataInicial);
						permDB.setDataFinal(dataFinal);
						if (ValidatorUtil.isNotEmpty(evento))
							permDB.setEventoSAE(evento.getId());
						dao.update(permDB);
					}
					else throw new NegocioException("Erro ao atualizar as permissões");
					
				}else{
					AcessoPropostasMinterDinterCoordArea permDB = dao.findByPrimaryKey(permissao);
					if(ValidatorUtil.isNotEmpty(permDB)){
						
						permDB.setTipoAcesso(tipoAcesso);
						permDB.setTipoEtapa(tipoEtapa);
						permDB.setDataInicial(dataInicial);
						permDB.setDataFinal(dataFinal);
						
						dao.remove(permDB);
					}
					else throw new NegocioException("Erro ao atualizar as permissões");
				}
			}else if(propostas.get(proposta)){
				permissao.setDataInicial(dataInicial);
				permissao.setDataFinal(dataFinal);
				permissao.setAreaAvaliacao(area);
				permissao.setTipoEtapa(tipoEtapa);
				permissao.setTipoAcesso(tipoAcesso);
				permissao.setProposta(proposta);
				if (ValidatorUtil.isNotEmpty(evento))
					permissao.setEventoSAE(evento.getId());
				dao.save(permissao);
			}
		}
	}

}
