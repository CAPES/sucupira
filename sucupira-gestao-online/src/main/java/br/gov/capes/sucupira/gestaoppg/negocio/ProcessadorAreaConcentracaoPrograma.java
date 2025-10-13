package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador para cuidar das regras de negócio de {@link AreaConcentracaoPrograma} 
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorAreaConcentracaoPrograma extends ProcessadorSucupira{

	@Inject
	private AreaConcentracaoProgramaDao areaConcentracaoDao;
	
	@Inject
	private LinhaPesquisaDao linhaPesquisaDao;
	
	
	
	public ProcessadorAreaConcentracaoPrograma() {
		super();
	}

	public ProcessadorAreaConcentracaoPrograma(AreaConcentracaoProgramaDao areaConcentracaoDao,
			LinhaPesquisaDao linhaPesquisaDao) {
		super();
		this.areaConcentracaoDao = areaConcentracaoDao;
		this.linhaPesquisaDao = linhaPesquisaDao;
	}

	public void validateAreas(Collection<AreaConcentracaoPrograma> areas) throws NegocioException{
		
		if(isEmpty(areas)){
			return;
		}
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		boolean existeAreaVigenciaAberta = false;
		
		HashMap<AreaConcentracaoPrograma, List<LinhaPesquisa>> mapaAreaLinha = linhaPesquisaDao.findByAreaConcentracao(SucupiraUtil.getIdsObjetos(areas));
		
		for(AreaConcentracaoPrograma area : areas){
			
			if(ValidatorUtil.isEmpty(area.getNome())){
				lista.addErro("Existe uma ou mais áreas de concentração com o nome vazio.");
			}
			
			if(!ValidatorUtil.validaDate(area.getDataInclusao())){
				lista.addErro("Existe uma ou mais áreas de concentração com a data de início inválida ou vazia.");
			}
			
			if(!CalendarUtil.isOrdemTemporal(area.getDataInclusao(), area.getDataExclusao(), true)){
				lista.addErro("A data de início da área de concentração deve ser posterior ou igual a data de fim.");
			}
			
			if(CalendarUtil.isPosteriorDataAtual(area.getDataInclusao())){
				lista.addErro("A data de início da área de concentração deve ser anterior ou igual a data atual.");
			}
			
			if(area.getDataExclusao() == null){
				existeAreaVigenciaAberta = true;
			}
			
			List<LinhaPesquisa> linhas = mapaAreaLinha.get(area);
			if(isNotEmpty(linhas)){
				for(LinhaPesquisa linha : linhas){
					if(!PeriodoUtil.isInicioFimContidoPeriodo(linha.getDhInicio(), linha.getDhFim(), area.getDataInclusao(), area.getDataExclusao())){
						
						lista.addErro(	String.format("A vigência da linha de pesquisa %s (%s a %s) deve está contida na vigência da área de concentração %s (%s a %s).", 
										linha.getNome(),
										StringUtil.formataData(linha.getDhInicio(), "-"),
										StringUtil.formataData(linha.getDhFim(), "-"),
										area.getNome(), 
										StringUtil.formataData(area.getDataInclusao(), "-"), 
										StringUtil.formataData(area.getDataExclusao(), "-")));
						
					}
				}
			}
			
		}
		
		if(!existeAreaVigenciaAberta){
			lista.addErro("É necessário que haja pelo menos uma área de concentração com vigência em aberto.");
		}
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}
	
	/**
	 * Salva ou atualiza as áreas de concentração de um programa
	 * @param programa
	 * @param areas
	 * @throws DAOException
	 */
	public void saveAreas(Programa programa, List<AreaConcentracaoPrograma> areas) throws DAOException{

		if(isNotEmpty(areas)){		
			for(AreaConcentracaoPrograma area : areas){
				if(area.getId() == 0){
					area.setPrograma(programa);
				}
				save(area);
			}
		}
		
	}
	
	/**
	 * Remove as áreas de concentração
	 * @param areasRemovidas
	 * @throws DAOException 
	 */
	public void removerAreas(List<AreaConcentracaoPrograma> areasRemovidas) throws DAOException{
		
		if(isNotEmpty(areasRemovidas)){
			for(AreaConcentracaoPrograma area : areasRemovidas){
				if(area.getId() > 0){
					remove(area);
				}
			}
		}
		
	}

	public void setLinhaPesquisaDao(LinhaPesquisaDao linhaPesquisaDao) {
		this.linhaPesquisaDao = linhaPesquisaDao;
	}
	
	public LinhaPesquisaDao getLinhaPesquisaDao() {
		return linhaPesquisaDao;
	}
	
	public Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> migraAreaConcentracaoPrograma(List<AreaConcentracaoPrograma> areas, 
			Programa programaOrigem, Programa programaDestino) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(areas))
			throw new NegocioException("Não foram informadas áreas de concentração para migração.");
		
		List<AreaConcentracaoPrograma> areasBanco = areaConcentracaoDao.findByPrograma(programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (AreaConcentracaoPrograma area : areas){
			if (!areasBanco.contains(area))
				erros.addErro("A área de concentração "+area.getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara = new HashMap<>();
		for (AreaConcentracaoPrograma area : areas){
			AreaConcentracaoPrograma novaArea = CloneUtil.clone(area);
			novaArea.setId(0);
			novaArea.setPrograma(programaDestino);
			
			areaDePara.put(area, novaArea);
		}
		
		try {
			validateAreas(areaDePara.values());
			save(areaDePara.values());
		} catch (Exception e) {
			
			if (e instanceof NegocioException){
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar as áreas de concentração migradas.", e);
				ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				throw ex;
			}
			
			throw new NegocioException("Ocorreu um erro ao salvar as áreas de concentração migradas.", e);
		}
		
		return areaDePara;
	}
	
	public Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> fundiAreaConcentracaoPrograma(List<AreaConcentracaoPrograma> areas, 
			Date dataReferencia, Programa programaOrigem, Programa programaDestino) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(areas))
			throw new NegocioException("Não foram informadas áreas de concentração para migração.");
		
		List<AreaConcentracaoPrograma> areasBanco = areaConcentracaoDao.findByPrograma(programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (AreaConcentracaoPrograma area : areas){
			if (!areasBanco.contains(area))
				erros.addErro("A área de concentração "+area.getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			
			if (!MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, area.getDataInclusao(), area.getDataExclusao()))
				erros.addErro("O período da área de concentração "+area.getNome().toUpperCase()+" está fora da data de referência da fusão ("+CalendarUtil.formatDate(dataReferencia)+").");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		List<AreaConcentracaoPrograma> areasDestino = areaConcentracaoDao.findByPrograma(programaDestino.getId());
		
		Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara = new HashMap<>();
		Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDeParaExistentes = new HashMap<>();
		externo:for (AreaConcentracaoPrograma area : areas){
			
			for (AreaConcentracaoPrograma areaDestino : areasDestino){
				if (area.getNome().trim().toUpperCase().equals(areaDestino.getNome().trim().toUpperCase())){
					areaDeParaExistentes.put(area, areaDestino);
					continue externo;
				}
			}
			
			AreaConcentracaoPrograma novaArea = CloneUtil.clone(area);
			novaArea.setId(0);
			novaArea.setPrograma(programaDestino);
			novaArea.setDataInclusao(dataReferencia);
			
			areaDePara.put(area, novaArea);
		}
		
		try {
			validateAreas(areaDePara.values());
			save(areaDePara.values());
			areaDePara.putAll(areaDeParaExistentes);
		} catch (Exception e) {
			if (e instanceof NegocioException){
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar as áreas de concentração migradas.", e);
				ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				throw ex;
			}
			
			throw new NegocioException("Ocorreu um erro ao salvar as áreas de concentração migradas.", e);
		}
		
		return areaDePara;
	}
}
