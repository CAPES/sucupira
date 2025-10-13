package br.gov.capes.sucupira.pcn.negocio;

import java.util.Date;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.pcn.dao.AcessoPropostasCoordAreaDao;
import br.gov.capes.sucupira.pcn.dominio.AcessoPropostasCoordArea;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócios que envolve
 * as permissões dos coordenadores de área para visualização das propostas de
 * novos cursos
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorAcessoPropostasCoordArea extends ProcessadorSucupira{
	
	@Inject
	private AcessoPropostasCoordAreaDao dao;
	
	/**
	 * Responsável por cadastrar uma permissão para o coordenador de área
	 * 
	 * @param permissao
	 * @throws DAOException 
	 */
	public void cadastrar(Date dataInicial, Date dataFinal, AreaAvaliacao area, TipoEtapa tipoEtapa, long tipoAcesso, Map<PropostaPrograma, Boolean> propostas, EventoSAE evento) throws DAOException{
		long idEventoSAE = evento == null ? 0L : evento.getId(); 
		Map<Long, AcessoPropostasCoordArea> mapaPermissoes = dao.findByAreaProposta(area.getId(), tipoEtapa.getId(), tipoAcesso, idEventoSAE, CollectionUtil.toList(propostas.keySet()));
		
		for(PropostaPrograma proposta : propostas.keySet()){
			AcessoPropostasCoordArea permissao = new AcessoPropostasCoordArea();
			
			if(mapaPermissoes.containsKey(proposta.getId())){
				permissao = mapaPermissoes.get(proposta.getId());
				
				if(propostas.get(proposta)){
					permissao.setTipoAcesso(tipoAcesso);
					permissao.setTipoEtapa(tipoEtapa);
					permissao.setDataInicial(dataInicial);
					permissao.setDataFinal(dataFinal);
					if (ValidatorUtil.isNotEmpty(evento))
						permissao.setEventoSAE(evento.getId());
					dao.update(permissao);
				}else{
					dao.remove(permissao);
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