package br.gov.capes.sucupira.qualis.negocio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dao.AcessoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.AcessoVeiculoPublicacaoDao;
import br.gov.capes.sucupira.qualis.dao.BaseIndexadoraDao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadora;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadoraEventoArea;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioBaseProducao;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioBaseVeiculo;
import br.gov.capes.sucupira.qualis.relatorio.RelatorioBaseProducaoXLS;
import br.gov.capes.sucupira.qualis.relatorio.RelatorioBaseVeiculoXLS;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar a geração dos relatórios de classificação de veículos em xls.
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelatorioClassificacao extends ProcessadorSucupira{
	
	private static final int HASH_PASSWORD_XLS = -5973;
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComissao(DadosRelatorioBaseVeiculo dados) throws Exception{
		FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(dados.getArea().getId(), dados.getEvento().getId());
		List<BaseIndexadoraEventoArea> associacoesBanco = getGenericDao().findByField(BaseIndexadoraEventoArea.class, "faseEvento.id", faseEventoArea.getId());		
		
		if(ValidatorUtil.isNotEmpty(associacoesBanco)){
			List<BaseIndexadora> bases = new ArrayList<BaseIndexadora>();
			
			for(BaseIndexadoraEventoArea associacao : associacoesBanco)
				bases.add(associacao.getBaseIndexadora());
			
			dados.setVeiculosBase(getDao(BaseIndexadoraDao.class).findByEventoVeiculos(faseEventoArea.getId(), dados.getVeiculos(), bases));
		}
		
		return new AsyncResult<SucupiraTempFile>(new RelatorioBaseVeiculoXLS(dados).gerarComissao());
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioIndicacaoComissao(DadosRelatorioBaseProducao dados) throws Exception{
		return new AsyncResult<SucupiraTempFile>(new RelatorioBaseProducaoXLS(dados).gerarComissao());
	}

	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioCoordenador(DadosRelatorioBaseVeiculo dados) throws Exception {
		FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(dados.getArea().getId(), dados.getEvento().getId());
		List<BaseIndexadoraEventoArea> associacoesBanco = getGenericDao().findByField(BaseIndexadoraEventoArea.class, "faseEvento.id", faseEventoArea.getId());		
		
		if(ValidatorUtil.isNotEmpty(associacoesBanco)){
			List<BaseIndexadora> bases = new ArrayList<BaseIndexadora>();
			
			for(BaseIndexadoraEventoArea associacao : associacoesBanco)
				bases.add(associacao.getBaseIndexadora());
			
			dados.setVeiculosBase(getDao(BaseIndexadoraDao.class).findByEventoVeiculos(faseEventoArea.getId(), dados.getVeiculos(), bases));
		}
		
		return new AsyncResult<SucupiraTempFile>(new RelatorioBaseVeiculoXLS(dados).gerarCoordenador());
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioClassificacaoCoordenador(DadosRelatorioBaseProducao dados) throws Exception {
		return new AsyncResult<SucupiraTempFile>(new RelatorioBaseProducaoXLS(dados).gerarCoordenador());
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioDav(DadosRelatorioBaseVeiculo dados) throws Exception {
		List<VeiculoPublicacao> veiculos = getDao(AcessoVeiculoPublicacaoDao.class).findComAcessoByFaseEventoArea(dados.getArea().getId(), dados.getEvento().getId());
		
		if(ValidatorUtil.isEmpty(veiculos))
			return null;
		
		dados.setVeiculos(veiculos);
		
		FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(dados.getArea().getId(), dados.getEvento().getId());
		List<BaseIndexadoraEventoArea> associacoesBanco = getGenericDao().findByField(BaseIndexadoraEventoArea.class, "faseEvento.id", faseEventoArea.getId());		
		List<BaseIndexadora> bases = new ArrayList<BaseIndexadora>();
		
		//Bases obrigatórias caso relatório gerado pela DAV
		BaseIndexadora  baseJCR = new BaseIndexadora();
		BaseIndexadora  SCImago = new BaseIndexadora();
		baseJCR.setId(BaseIndexadora.JCR);
		SCImago.setId(BaseIndexadora.SCImago);
		bases.add(baseJCR);
		bases.add(SCImago);
		
		if(ValidatorUtil.isNotEmpty(associacoesBanco) || ValidatorUtil.isNotEmpty(bases)){
			for(BaseIndexadoraEventoArea associacao : associacoesBanco)
				bases.add(associacao.getBaseIndexadora());
			
			dados.setVeiculosBase(getDao(BaseIndexadoraDao.class).findByEventoVeiculos(faseEventoArea.getId(), veiculos, bases));
		}
		
		return new AsyncResult<SucupiraTempFile>(new RelatorioBaseVeiculoXLS(dados).gerarDav());
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioProducaoDav(DadosRelatorioBaseProducao dados) throws Exception {
		List<AddProducao> producoes = getDao(AcessoProducaoDao.class).findComAcessoByFaseEventoArea(dados.getArea().getId(), dados.getEvento().getId());
		
		List<Long> idsProducoes = new ArrayList<Long>();
		
		if(ValidatorUtil.isNotEmpty(producoes)){
			for(AddProducao p : producoes)
				idsProducoes.add(p.getId());
			
			Map<Long, List<AddAutorProducao>> mapAutores = getDao(ClassificacaoProducaoDao.class).findAutoresProducao(idsProducoes);
			for(AddProducao p : producoes)
				p.setAutores(mapAutores.get(p.getId()));
		}
		
		if(ValidatorUtil.isEmpty(producoes))
			return null;
		
		dados.setProducoes(producoes);
		
		return new AsyncResult<SucupiraTempFile>(new RelatorioBaseProducaoXLS(dados).gerarDav());
	}
	
	public Future<SucupiraTempFile> gerarRelatorioTodasAreasVeiculos(DadosRelatorioBaseVeiculo dados) throws Exception {
		List<VeiculoPublicacao> veiculos = new ArrayList<VeiculoPublicacao>();
		
		for(Entry<Long, List<VeiculoPublicacao>> entry : dados.getMapaAreaVeiculos().entrySet())
			veiculos.addAll(entry.getValue());
		
		System.out.println("Recuperando Dados das Bases Indexadoras...");
		
		dados.setVeiculosBase(getDao(BaseIndexadoraDao.class).findByVeiculos(CalendarUtil.getAnoAtual(), veiculos));
		dados.setVeiculos(veiculos);
		
		System.out.println("Dados das Bases Indexadoras Recuperados...");
		
		RelatorioBaseVeiculoXLS relatorioBaseVeiculoXLS = new RelatorioBaseVeiculoXLS(dados);
		
		return new AsyncResult<SucupiraTempFile>(relatorioBaseVeiculoXLS.gerarTodosVeiculosPorArea());
	}
	
	public void verificaRelatorioValido(int hashPassword) throws NegocioException{
		if(hashPassword != HASH_PASSWORD_XLS)
			throw new NegocioException("Este não é um arquivo válido para realizar a importação das classificações.");
	}
	
}