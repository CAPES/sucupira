package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dao.AreaConcentracaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.LinhaPesquisaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.AreaConcentracaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.LinhaPesquisaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações das áreas de concentração do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorAreasConcentracaoProjetoMinterDinter extends ProcessadorSucupira {

	@Inject
	AreaConcentracaoMinterDinterDao daoArea;
	
	@Inject
	private LinhaPesquisaMinterDinterDao daoLinha;
	
	public void cadastrar(PropostaMinterDinter projeto, List<AreaConcentracaoMinterDinter> areas, List<LinhaPesquisaMinterDinter> linhas) throws DAOException{

		atualizarAreas(projeto, areas);
		
		atualizarLinhas(projeto, linhas);
		
	}

	private void atualizarAreas(PropostaMinterDinter projeto, List<AreaConcentracaoMinterDinter> areas) throws DAOException {
		List<AreaConcentracaoMinterDinter> areasBanco = daoArea.findByProjeto(projeto.getId());
		List<AreaConcentracaoMinterDinter> areasRemovidas = new ArrayList<AreaConcentracaoMinterDinter>();
		
		if (areas != null){
			for (AreaConcentracaoMinterDinter area : areas){
				
				boolean existeArea = false;
				for (AreaConcentracaoMinterDinter areaBanco : areasBanco){
					if (area.getIdAreaConcentracao() == areaBanco.getIdAreaConcentracao()){
						if (area.isSelecionada())
							update(area);
						else 
							areasRemovidas.add(area);
						existeArea = true;
						break;
					}
				}
				if (!existeArea && area.isSelecionada()){
					area.setProposta(projeto);
					save(area);
				}
				
			}
		}
		
		if (ValidatorUtil.isNotEmpty(areasRemovidas)){
			List<LinhaPesquisaMinterDinter> linhasBanco = daoLinha.findByProjetoAreasConcentracao(projeto.getId(), SucupiraUtil.getIdsObjetos(areasRemovidas));
			for (LinhaPesquisaMinterDinter linha : linhasBanco)
				remove(linha);
			
			for (AreaConcentracaoMinterDinter area : areasRemovidas)
				remove(area);
		}
	}
	
	private void atualizarLinhas(PropostaMinterDinter projeto, List<LinhaPesquisaMinterDinter> linhas) throws DAOException{
		
		List<AreaConcentracaoMinterDinter> areasBanco = getDao(AreaConcentracaoMinterDinterDao.class).findByProjeto(projeto.getId());
		List<LinhaPesquisaMinterDinter> linhasBanco = getDao(LinhaPesquisaMinterDinterDao.class).findByProjeto(projeto.getId());
		
		if (linhas != null){
			for (LinhaPesquisaMinterDinter linha : linhas){
				linha.setProjeto(projeto);
				boolean existeLinha = false;
				for (LinhaPesquisaMinterDinter linhaBanco : linhasBanco){
					if (linha.getIdLinhaPesquisa() == linhaBanco.getIdLinhaPesquisa()){
						if (linha.isSelecionada())
							update(linha);
						else
							remove(linha);
						existeLinha = true;
						break;
					}
				}
				if (!existeLinha && linha.isSelecionada()){
					for (AreaConcentracaoMinterDinter area : areasBanco){
						if (linha.getAreaConcentracao().getIdAreaConcentracao() == area.getIdAreaConcentracao()){
							linha.setAreaConcentracao(area);
							break;
						}
					}
					save(linha);
				}
			}
		}
	}

}
