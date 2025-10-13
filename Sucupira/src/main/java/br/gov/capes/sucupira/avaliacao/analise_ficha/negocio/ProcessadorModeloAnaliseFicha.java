package br.gov.capes.sucupira.avaliacao.analise_ficha.negocio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.davi.DaviService;
import br.gov.capes.davi.dto.ModeloAnaliseDTO;
import br.gov.capes.davi.dto.ModeloTipoAnaliseDTO;
import br.gov.capes.davi.modelo.ECategoriaAnalise;
import br.gov.capes.davi.modelo.ETipoModelo;
import br.gov.capes.davi.modelo.ModeloAnalise;
import br.gov.capes.davi.modelo.ModeloTipoAnalise;
import br.gov.capes.davi.modelo.TipoAnalise;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dao.ModeloAnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dominio.ModeloAnaliseFicha;

@Stateless
public class ProcessadorModeloAnaliseFicha {

	@Inject
	private ModeloAnaliseFichaDao dao;
	
	@Inject
	private DaviService service;
	
	private void cargaInicial() throws NegocioException {
		List<ModeloAnaliseFicha> modelos = montaModelosAnaliseFicha();
		try {
			dao.saveOrUpdateAll(modelos);
		} catch (DAOException e) {
			throw new NegocioException("Ocorreu um erro ao salvar os dados do modelo de análise das fichas.",e);
		}
	}
	
	public void atualizaCarga() throws NegocioException {
		List<ModeloAnaliseFicha> modelosBanco = dao.findAll();
		if (modelosBanco == null || modelosBanco.isEmpty()) {
			cargaInicial();
		} else {
			
			List<ModeloAnaliseFicha> modelosServico = montaModelosAnaliseFicha();
			
			List<ModeloAnaliseFicha> modelosRemover = new ArrayList<ModeloAnaliseFicha>();
			for (ModeloAnaliseFicha modeloBanco : modelosBanco) {
				
				boolean existe = false;
				for (ModeloAnaliseFicha modeloServico : modelosServico) {
					
					if (modeloServico.getTipoAnaliseId() == modeloBanco.getTipoAnaliseId()
							&& modeloServico.getModeloAnaliseId() == modeloBanco.getModeloAnaliseId()
							&& modeloServico.getModeloTipoAnaliseId() == modeloBanco.getModeloTipoAnaliseId()) {
						existe = true;
						
						modeloBanco.setNome(modeloServico.getNome());
						modeloBanco.setModelo(modeloServico.getModelo());
					}
				}
				
				if (!existe) {
					modelosRemover.add(modeloBanco);
				}
			}
			
			List<ModeloAnaliseFicha> modelosAdicionar = new ArrayList<ModeloAnaliseFicha>();
			for (ModeloAnaliseFicha modeloServico : modelosServico) {
				
				boolean existe = false;
				for (ModeloAnaliseFicha modeloBanco : modelosBanco) {
					
					if (modeloServico.getTipoAnaliseId() == modeloBanco.getTipoAnaliseId()
							&& modeloServico.getModeloAnaliseId() == modeloBanco.getModeloAnaliseId()
							&& modeloServico.getModeloTipoAnaliseId() == modeloBanco.getModeloTipoAnaliseId()) {
						existe = true;
						
						modeloBanco.setNome(modeloServico.getNome());
						modeloBanco.setModelo(modeloServico.getModelo());
					}
				}
				
				if (!existe) {
					modelosAdicionar.add(modeloServico);
				}
			}
			
			if (!modelosRemover.isEmpty()) {
				modelosBanco.removeAll(modelosRemover);
				try {
					dao.deleteAll(modelosRemover);
				} catch (DAOException e) {
					throw new NegocioException("Ocorreu um erro ao apagar os dados do modelo de análise das fichas desatualizados.",e);
				}
			}
			
			if (!modelosAdicionar.isEmpty()) {
				modelosBanco.addAll(modelosAdicionar);
			}
			
			if (!modelosBanco.isEmpty()) {				
				try {
					dao.saveOrUpdateAll(modelosBanco);
				} catch (DAOException e) {
					throw new NegocioException("Ocorreu um erro ao salvar os novos dados do modelo de análise das fichas.",e);
				}
			}
				
		}
	}
	
	public void ativaDesativa(ModeloAnaliseFicha modelo) throws NegocioException {
		
		if (modelo == null) {
			throw new NegocioException("Os dados do modelo não foram informados.");
		}
		
		if (!dao.exists(modelo.getId())) {
			throw new NegocioException("O modelo informado não existe.");
		}
		
		try {
			dao.atualizaCampo(modelo.getId(), "ativo", !modelo.isAtivo());
			modelo.setAtivo(!modelo.isAtivo());
		} catch (DAOException e) {
			throw new NegocioException("Ocorreu um erro ao ativar/desativar o modelo selecionado.");
		}
	}
	
	private List<ModeloAnaliseFicha> montaModelosAnaliseFicha() throws NegocioException {
		
		List<TipoAnalise> tipos = service.getTiposAnalise();
		
		List<ModeloTipoAnalise> modelosTipo = new ArrayList<>();
		List<ECategoriaAnalise> categoriasIA = Arrays.asList(ECategoriaAnalise.LLM, ECategoriaAnalise.RAG);
		for (TipoAnalise tipo : tipos) {
			if (categoriasIA.contains(tipo.getCategoriaAnalise())) {
				modelosTipo.addAll(service.getModelosTipoAnalise(tipo.getId(),0,null));
			}
		}
		
		List<ModeloAnalise> modelosAnalise = service.getModelosAnalise();
		Map<Long,ModeloAnalise> mapaModelos = formataModeloAnalise(modelosAnalise);
		
		List<ModeloAnaliseFicha> modelosAtualizados = new ArrayList<ModeloAnaliseFicha>();
		for (TipoAnalise tipo : tipos) {
			if (!categoriasIA.contains(tipo.getCategoriaAnalise())) {
				continue;
			}
			
			boolean isTipoComModelo = false;
			for (ModeloTipoAnalise modeloTipo : modelosTipo) {
				if (modeloTipo.getTipoAnalise().getId() != tipo.getId()) {
					continue;
				}
				
				ModeloAnalise modeloAnalise = mapaModelos.get(modeloTipo.getModeloAnalise().getId());
				
				ModeloAnaliseFicha modelo = new ModeloAnaliseFicha();
				modelo.setTipoAnaliseId(tipo.getId());
				modelo.setTipoAnaliseNome(tipo.getNome());
				modelo.setAtivo(true);
				modelo.setModeloTipoAnaliseId(modeloTipo.getId());
				modelo.setModeloAnaliseId(modeloAnalise.getId());
				modelo.setNome(modeloAnalise.getNome());
				modelo.setModelo(modeloAnalise.getModelo());
				modelosAtualizados.add(modelo);
				
				isTipoComModelo = true;
			}
			
			if (!isTipoComModelo) {
				ModeloAnaliseFicha modelo = new ModeloAnaliseFicha();
				modelo.setTipoAnaliseId(tipo.getId());
				modelo.setTipoAnaliseNome(tipo.getNome());
				modelo.setNome(tipo.getNome());
				modelo.setModelo("");
				modelo.setAtivo(true);
				modelosAtualizados.add(modelo);
			}
		}
		
		return modelosAtualizados;
	}


	private Map<Long,ModeloAnalise> formataModeloAnalise(List<ModeloAnalise> modelos) {
		Map<Long,ModeloAnalise> mapaModelos = new HashMap<>();
		for (ModeloAnalise modelo : modelos) {
			mapaModelos.put(modelo.getId(), modelo);
		}
		return mapaModelos;
	}
	
	private void cadastrar(ModeloAnaliseFicha modeloAnaliseFicha) throws NegocioException {
		
		ModeloAnaliseDTO modeloDto = new ModeloAnaliseDTO();
		modeloDto.setNome(modeloAnaliseFicha.getNome());
		modeloDto.setModelo(modeloAnaliseFicha.getModelo());
		modeloDto.setTipoModelo(ETipoModelo.ESTATICO.toString());
		
		ModeloTipoAnaliseDTO modeloTipoDto = new ModeloTipoAnaliseDTO();
		modeloTipoDto.setTipoAnaliseId(modeloAnaliseFicha.getTipoAnaliseId());
		modeloTipoDto.setPadrao(false);
		
		ModeloAnaliseFicha modeloBanco = dao.findAtivoByTipoAnalise(modeloAnaliseFicha.getTipoAnaliseId());
		if (modeloBanco != null) {
			dao.detach(modeloBanco);
			
			modeloAnaliseFicha.setId(modeloBanco.getId());
			
			ModeloAnalise modeloServico = service.getOneModeloAnalise(modeloBanco.getModeloAnaliseId());
			if (modeloServico != null) {				
				ModeloAnalise modeloAnalise = service.alteraModeloAnalise(modeloBanco.getModeloAnaliseId(), modeloDto);
				modeloAnaliseFicha.setModeloAnaliseId(modeloAnalise.getId());
			} else {
				ModeloAnalise modeloAnalise = service.criaModeloAnalise(modeloDto);
				modeloAnaliseFicha.setModeloAnaliseId(modeloAnalise.getId());
			}
			
			List<ModeloTipoAnalise> modeloTipoServico = service.getModelosTipoAnalise(modeloAnaliseFicha.getTipoAnaliseId(), 
					modeloAnaliseFicha.getModeloAnaliseId(), false);
			if (modeloTipoServico != null && !modeloTipoServico.isEmpty()) {
				modeloAnaliseFicha.setModeloTipoAnaliseId(modeloTipoServico.iterator().next().getId());
			} else {
				modeloTipoDto.setModeloAnaliseId(modeloAnaliseFicha.getModeloAnaliseId());
				
				ModeloTipoAnalise modeloTipoAnalise = service.criaModetloTipoAnalise(modeloTipoDto);
				modeloAnaliseFicha.setModeloTipoAnaliseId(modeloTipoAnalise.getId());
			}
			
		} else {
			ModeloAnalise modeloAnalise = service.criaModeloAnalise(modeloDto);
			modeloAnaliseFicha.setModeloAnaliseId(modeloAnalise.getId());
			
			modeloTipoDto.setModeloAnaliseId(modeloAnalise.getId());
			ModeloTipoAnalise modeloTipoAnalise = service.criaModetloTipoAnalise(modeloTipoDto);
			modeloAnaliseFicha.setModeloTipoAnaliseId(modeloTipoAnalise.getId());
		}
		
		try {
			modeloAnaliseFicha.setAtivo(true);
			dao.saveOrUpdate(modeloAnaliseFicha);
		} catch (DAOException e) {
			throw new NegocioException("Ocorreu um erro ao salvar os dados do modelo de análise das fichas.",e);
		}
	}
	
}
