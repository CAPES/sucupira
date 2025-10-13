package br.gov.capes.sucupira.qualis.negocio;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoVeiculoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.QualisSaveUpdateBatchDao;
import br.gov.capes.sucupira.qualis.dao.UnificacaoVeiculosDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.CalculoEstatisticaQualis;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.SituacaoClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as indicações de classificação de veículos.
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorClassificacaoVeiculo extends ProcessadorSucupira{
	
	@Inject
	private ProcessadorFaseEventoArea processadorFaseEventoArea;
	
	@Inject
	private ProcessadorVeiculo processadorVeiculo;
	
	/**
	 * Responsável por cadastrar as classificações de veículos de um determinado evento e área.
	 * 
	 * @param faseEventoArea
	 * @param usuario
	 * @throws Exception
	 */
	public List<ClassificacaoVeiculo> cadastrarClassificacoes(FaseEventoArea faseEventoArea, List<VeiculoPublicacao> veiculos) throws Exception{
		Map<VeiculoPublicacao, ClassificacaoVeiculo> mapaVeiculosClassificacao = getDao(ClassificacaoVeiculoDao.class).findMapaVeiculosClassificacao(faseEventoArea.getId());
		
		Map<Long, VeiculoPublicacao> veiculosInfo = getDao(VeiculoPublicacaoQualisDao.class).findMapaInfoVeiculos(CollectionUtil.getIds(veiculos));
		Map<Long, String> veiculosIssnL = getDao(VeiculoPublicacaoQualisDao.class).findMapaIssnL(CollectionUtil.getIds(veiculos));
		
		List<ClassificacaoVeiculo> classificacoes = new ArrayList<ClassificacaoVeiculo>();
		
		if(isNotEmpty(veiculos)){
			for(VeiculoPublicacao veiculo : veiculos){
				ClassificacaoVeiculo classificacao = mapaVeiculosClassificacao.get(veiculo);
				
				if(ValidatorUtil.isEmpty(classificacao)){
					classificacao = new ClassificacaoVeiculo();
					classificacao.setVeiculo(veiculo);
					classificacao.setFaseEvento(faseEventoArea);
					classificacao.setSubtipoProducao(new SubtipoProducao(SubtipoProducao.ARTIGO_EM_PERIODICO));
					classificacao.setOrigem("I");
					classificacao.setEstrato(null);
					classificacao.setPeriodico(true);
					
					classificacao.setTituloVeiculo(veiculosInfo.get(veiculo.getId()).getTitulo());
					
					if(veiculosInfo.get(veiculo.getId()) != null && veiculosInfo.get(veiculo.getId()).getIdentificador() != null)
						classificacao.setIssn(veiculosInfo.get(veiculo.getId()).getIdentificador().getCodigo());
					
					String issnL = veiculosIssnL.get(veiculo.getId());
					if(ValidatorUtil.isNotEmpty(issnL))
						classificacao.setIssnL(issnL);
					
					classificacoes.add(classificacao);
				}
			}
			
			save(classificacoes);
		}
		
		return classificacoes;
	}
	
	/**
	 * Responsável por realizar a indicação de classificação de veículos pelo consultor da comissão.
	 * 
	 * @param evento
	 * @param area
	 * @param subtipoProducao
	 * @param veiculos
	 * @throws Exception
	 */
	public void sugerirClassificacoes(EventoClassificacao evento, AreaAvaliacao area, SubtipoProducao subtipoProducao, ComissaoClientelaQualis consultor, List<VeiculoPublicacao> veiculos) throws Exception{
		FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
		
		Collection<Long> idsSugestaoSemEstrato = new ArrayList<Long>();
		
		Collection<Long> idsClasificacaoPeriodico = new ArrayList<Long>();
		Collection<Long> idsClasificacaoNaoPeriodico = new ArrayList<Long>();
		
		Collection<SugestaoClassificacaoVeiculo> sugestoes = new ArrayList<SugestaoClassificacaoVeiculo>();
		
		for(VeiculoPublicacao veiculo : veiculos){
			if(ValidatorUtil.isEmpty(veiculo.getSugestao())){
				if(ValidatorUtil.isEmpty(veiculo.getSugestao().getEstrato()))
					veiculo.getSugestao().setEstrato(null);
				
				if(veiculo.getSugestao().getClassificacao().isPeriodico())
					idsClasificacaoPeriodico.add(veiculo.getSugestao().getClassificacao().getId());
				else
					idsClasificacaoNaoPeriodico.add(veiculo.getSugestao().getClassificacao().getId());
				
				veiculo.getSugestao().setConsultor(consultor);
				veiculo.getSugestao().setVeiculo(veiculo);
				
				sugestoes.add(veiculo.getSugestao());
			}else{
				if(isNotEmpty(veiculo.getSugestao().getEstrato()))
					getGenericDao().updateField(SugestaoClassificacaoVeiculo.class, veiculo.getSugestao().getId(), "estrato.id", veiculo.getSugestao().getEstrato().getId());
				else{
					idsSugestaoSemEstrato.add(veiculo.getSugestao().getId());
					veiculo.getSugestao().setEstrato(new Estrato());
				}
				
				if(veiculo.getSugestao().getClassificacao().isPeriodico())
					idsClasificacaoPeriodico.add(veiculo.getSugestao().getClassificacao().getId());
				else
					idsClasificacaoNaoPeriodico.add(veiculo.getSugestao().getClassificacao().getId());
			}
		}
		
		save(sugestoes);
		
		if(isNotEmpty(idsSugestaoSemEstrato))
			getGenericDao().updateField(SugestaoClassificacaoVeiculo.class, idsSugestaoSemEstrato, "estrato.id", null);
		
		if(isNotEmpty(idsClasificacaoPeriodico))
			getGenericDao().updateField(ClassificacaoVeiculo.class, idsClasificacaoPeriodico, "periodico", true);
		
		if(isNotEmpty(idsClasificacaoNaoPeriodico))
			getGenericDao().updateField(ClassificacaoVeiculo.class, idsClasificacaoNaoPeriodico, "periodico", false);
		
		processadorFaseEventoArea.atualizaSituacaoEmClassificacao(faseEventoArea);
	}
	
	private IdentificadorVeiculo getIssnL(VeiculoPublicacao veiculoPrincipal, List<VeiculoPublicacao> veiculosUnificados){
		IdentificadorVeiculo issnL = null;
		
		if(ValidatorUtil.isNotEmpty(veiculoPrincipal.getIdentificadorL()))
			issnL = veiculoPrincipal.getIdentificadorL();
		
		for(VeiculoPublicacao v : veiculosUnificados){
			if(issnL == null && ValidatorUtil.isNotEmpty(v.getIdentificadorL()))
				issnL = v.getIdentificadorL();
		}
		
		return issnL;
	}
	
	/**
	 * Responsável por unificar dois veículos de publicação pelo consultor de área.
	 * 
	 * @param classificacao
	 * @param veiculoUnificado
	 * @throws Exception 
	 */
	public void unificarVeiculosPublicacao(EventoClassificacao evento, AreaAvaliacao area, SubtipoProducao subtipoProducao, ComissaoClientelaQualis consultor, VeiculoPublicacao veiculoPrincipal, List<VeiculoPublicacao> veiculosUnificacao) throws Exception{
		sugerirClassificacoes(evento, area, subtipoProducao, consultor, veiculosUnificacao);
		
		IdentificadorVeiculo issnL = getIssnL(veiculoPrincipal, veiculosUnificacao);
		
		for(int i = 0; i < veiculosUnificacao.size(); i++){
			VeiculoPublicacao v = veiculosUnificacao.get(i);
			if(!veiculoPrincipal.equals(v)){
				
				getGenericDao().updateFields(ClassificacaoVeiculo.class, v.getSugestao().getClassificacao().getId(), 
						new String[]{"veiculoUnificado.id","issnL"}, 
						new Object[]{veiculoPrincipal.getId(), issnL != null ? issnL.getCodigo() : null});
				
				v.getSugestao().getClassificacao().setVeiculoUnificado(veiculoPrincipal);
				
				if(issnL != null)
					v.getSugestao().getClassificacao().setIssnL(issnL.getCodigo());
				else
					v.getSugestao().getClassificacao().setIssnL(null);
				
				if(ValidatorUtil.isEmpty(veiculoPrincipal.getVeiculosUnificados()))
					veiculoPrincipal.setVeiculosUnificados(new ArrayList<VeiculoPublicacao>());
				
				if(!veiculoPrincipal.equals(v) && !veiculoPrincipal.getVeiculosUnificados().contains(v))
					veiculoPrincipal.getVeiculosUnificados().add(v);
			}
		}
		
		processadorVeiculo.atualizaIssnLUnificacao(veiculoPrincipal, veiculosUnificacao);
	}
	
	/**
	 * Responsável por unificar dois veículos de publicação pelo coordenador de área.
	 * 
	 * @param classificacoesUnificadas
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void unificarVeiculosPublicacao(ClassificacaoVeiculo classificacaoPrincipal, List<ClassificacaoVeiculo> classificacoesUnificadas) throws DAOException, NegocioException{
		validaUnificacao(classificacoesUnificadas);
		
		List<VeiculoPublicacao> veiculosUnificados = new ArrayList<VeiculoPublicacao>();
		
		for(ClassificacaoVeiculo c : classificacoesUnificadas){
			veiculosUnificados.add(c.getVeiculo());
			
			if(!classificacaoPrincipal.equals(c)){
				c.setEstrato(classificacaoPrincipal.getEstrato().clone());
				c.setPeriodico(classificacaoPrincipal.isPeriodico());
				c.setVeiculoUnificado(classificacaoPrincipal.getVeiculo());
				c.getVeiculo().setIdentificadorL(classificacaoPrincipal.getVeiculo().getIdentificadorL());
				
				if(ValidatorUtil.isEmpty(c.getEstrato())){
					getGenericDao().updateFields(ClassificacaoVeiculo.class, c.getId(), new String[]{"veiculoUnificado.id","estrato.id","periodico"}, 
						new Object[]{classificacaoPrincipal.getVeiculo().getId(),null,classificacaoPrincipal.isPeriodico()});
					c.setEstrato(new Estrato());
				}
				else
					getGenericDao().updateFields(ClassificacaoVeiculo.class, c.getId(), new String[]{"veiculoUnificado.id","estrato.id","periodico"}, 
						new Object[]{classificacaoPrincipal.getVeiculo().getId(),classificacaoPrincipal.getEstrato().getId(),classificacaoPrincipal.isPeriodico()});
			}else{
				if(ValidatorUtil.isEmpty(c.getEstrato())){
					getGenericDao().updateFields(ClassificacaoVeiculo.class, c.getId(), new String[]{"estrato.id","periodico"}, new Object[]{null,c.isPeriodico()});
					c.setEstrato(new Estrato());
				}
				else
					getGenericDao().updateFields(ClassificacaoVeiculo.class, c.getId(), new String[]{"estrato.id","periodico"}, new Object[]{c.getEstrato().getId(),c.isPeriodico()});
			}
			
			if(ValidatorUtil.isEmpty(classificacaoPrincipal.getVeiculo().getVeiculosUnificados()))
				classificacaoPrincipal.getVeiculo().setVeiculosUnificados(new ArrayList<VeiculoPublicacao>());
			
			if(!classificacaoPrincipal.getVeiculo().equals(c.getVeiculo()) && !classificacaoPrincipal.getVeiculo().getVeiculosUnificados().contains(c.getVeiculo()))
				classificacaoPrincipal.getVeiculo().getVeiculosUnificados().add(c.getVeiculo());
		}
		
		IdentificadorVeiculo issnL = getIssnL(classificacaoPrincipal.getVeiculo(), veiculosUnificados);
		
		getGenericDao().updateField(ClassificacaoVeiculo.class, CollectionUtil.getIds(classificacoesUnificadas), "issnL", issnL != null ? issnL.getCodigo() : null);
		
		processadorVeiculo.atualizaIssnLUnificacao(classificacaoPrincipal.getVeiculo(), veiculosUnificados);
	}
	
	/**
	 * Responsável por remover a unificação entre veículos.
	 * 
	 * @param classificacao
	 * @throws DAOException
	 */
	public void desunificarVeiculosPublicacao(VeiculoPublicacao v, List<VeiculoPublicacao> veiculosUnificados) throws DAOException{
		desunificarVeiculosPublicacao(v, veiculosUnificados, v.getSugestao().getClassificacao().getFaseEvento().getId());
		processadorVeiculo.atualizaIssnLDesunificacao(v, veiculosUnificados);
	}
	
	/**
	 * Responsável por remover a unificação entre veículos.
	 * 
	 * @param classificacao
	 * @throws DAOException
	 */
	public void desunificarVeiculosPublicacao(ClassificacaoVeiculo c, List<VeiculoPublicacao> veiculosUnificados) throws DAOException{
		desunificarVeiculosPublicacao(c.getVeiculo(), veiculosUnificados, c.getFaseEvento().getId());
		processadorVeiculo.atualizaIssnLDesunificacao(c.getVeiculo(), veiculosUnificados);
	}
	
	/**
	 * Responsável por remover a unificação entre veículos.
	 * 
	 * @param idVeiculoUnificado
	 * @param idFaseEventoArea
	 * @throws DAOException
	 */
	private void desunificarVeiculosPublicacao(VeiculoPublicacao v, List<VeiculoPublicacao> veiculosUnificados, Long idFaseEventoArea) throws DAOException{
		getGenericDao().updateFields(ClassificacaoVeiculo.class, new String[]{"veiculoUnificado.id","issnL"}, new Object[]{null,null}, 
				new String[]{"veiculoUnificado.id","faseEvento.id"}, new Object[]{v.getId(),idFaseEventoArea});
	}
	
	/**
	 * Responsável por unificar os veículos de acordo com as classificações anteriores.
	 * 
	 * @param area
	 * @param classificacoesUnificadas
	 * @throws DAOException
	 */
	public void identificarVeiculosUnificados(FaseEventoArea fase, SubtipoProducao subtipoProducao, List<ClassificacaoVeiculo> classificacoesUnificadas) throws DAOException{
		if(ValidatorUtil.isNotEmpty(classificacoesUnificadas)){
			List<Long> idsVeiculosClassificacoes = new ArrayList<Long>();
			for(ClassificacaoVeiculo c : classificacoesUnificadas)
				if(c.isAcessoCoordenador())
					idsVeiculosClassificacoes.add(c.getVeiculo().getId());
			
			Map<Long, List<Long>> mapaUnificacoesVeiculos = getDao(UnificacaoVeiculosDao.class).findVeiculosUnificadosByArea(fase.getArea().getId(), idsVeiculosClassificacoes);
			
			List<Long> listaVeiculosClassificacao = new ArrayList<Long>();
			
			if(ValidatorUtil.isNotEmpty(mapaUnificacoesVeiculos)){
				for(ClassificacaoVeiculo c : classificacoesUnificadas)
					listaVeiculosClassificacao.add(c.getVeiculo().getId());
				
				for(Entry<Long, List<Long>> entry : mapaUnificacoesVeiculos.entrySet()){
					Long idVeiculoPrincipal = entry.getKey();
					
					if(listaVeiculosClassificacao.contains(idVeiculoPrincipal)){
						List<Long> listaVeiculosUnificados = mapaUnificacoesVeiculos.get(idVeiculoPrincipal);
						
						for(Long idVeiculoUnificado : listaVeiculosUnificados){
							if(listaVeiculosClassificacao.contains(idVeiculoUnificado))
								getGenericDao().updateFields(ClassificacaoVeiculo.class, new String[]{"veiculoUnificado.id"}, new Object[]{idVeiculoPrincipal}, 
									new String[]{"faseEvento.id","subtipoProducao.id","veiculo.id"}, new Object[]{fase.getId(),subtipoProducao.getId(),idVeiculoUnificado});
						}
					}
				}
			}
		}
	}
	
	/**
	 * Responsável por identificar os veículos não periódicos.
	 * 
	 * @param idArea
	 * @param classificacoes
	 * @throws DAOException
	 */
	public void identificarNaoPeriodicos(long idArea, List<ClassificacaoVeiculo> classificacoes) throws DAOException{
		if(ValidatorUtil.isNotEmpty(classificacoes)){
			List<Long> veiculosNaoPeriodicos = getDao(UnificacaoVeiculosDao.class).findVeiculosNaoPeriodicos(idArea);
			
			Collection<Long> idsClassificacoes = new ArrayList<Long>();
			
			if(ValidatorUtil.isNotEmpty(veiculosNaoPeriodicos))
				for(ClassificacaoVeiculo c : classificacoes)
					if(veiculosNaoPeriodicos.contains(c.getVeiculo().getId()))
						idsClassificacoes.add(c.getId());
			
			if(ValidatorUtil.isNotEmpty(idsClassificacoes))
				getGenericDao().updateField(ClassificacaoVeiculo.class, idsClassificacoes, "in_periodico", Boolean.FALSE);
		}
	}
	
	/**
	 * Responsável por apenas salvar o valor informado para as classificações de veículos.
	 * 
	 * @param classificacoes
	 * @throws SQLException 
	 * @throws DAOException 
	 */
	public void salvarClassificacoes(List<ClassificacaoVeiculo> classificacoes) throws SQLException, DAOException{
		if(ValidatorUtil.isNotEmpty(classificacoes)){
			FaseEventoArea faseEventoArea = classificacoes.get(0).getFaseEvento();
			
			getDao(QualisSaveUpdateBatchDao.class).saveClassificacoesVeiculo(classificacoes);
			
			processadorFaseEventoArea.atualizaSituacaoEmClassificacao(faseEventoArea);
		}
	}
	
	/**
	 * Responsável por homologar as classificações de veículos.
	 * 
	 * @param classificacoes
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws SQLException 
	 */
	public void homologarClassificacoes(List<ClassificacaoVeiculo> classificacoes) throws NegocioException, DAOException, SQLException{
		if(ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoVeiculo c : classificacoes)
				if(c.isPeriodico() && ValidatorUtil.isEmpty(c.getEstrato()))
					throw new NegocioException("É necessário preencher todos os estratos de veículos indicados como periódicos.");
			
			FaseEventoArea fase = classificacoes.get(0).getFaseEvento();
			
			getDao(QualisSaveUpdateBatchDao.class).saveClassificacoesVeiculo(classificacoes);
			
			processadorFaseEventoArea.atualizaSituacaoHomologada(fase);
		}
	}
	
	/**
	 * Responsável por estornar as classificações de uma determinada área e evento de classificação.
	 * 
	 * @param area
	 * @param evento
	 * @param justificativa
	 * @throws DAOException
	 */
	public void estornar(AreaAvaliacao area, EventoClassificacao evento, String justificativa) throws DAOException{
		processadorFaseEventoArea.atualizaSituacaoEstornada(area, evento, justificativa);
	}
	
	/**
	 * Responsável por atualizar o título e issn das classificações no momento da publicação.
	 * 
	 * @param mapaClassificacoes
	 * @throws SQLException 
	 */
	public void atualizaClassificacoesPublicacao(Map<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> mapaClassificacoes) throws SQLException{
		getDao(QualisSaveUpdateBatchDao.class).updateClassificacoesVeiculo(mapaClassificacoes);
	}
	
	/**
	 * Realiza o cálculo dos índices das classificações de veículos.
	 * 
	 * @param classificacoes
	 * @return
	 */
	private CalculoEstatisticaQualis calculaIndices(List<ClassificacaoVeiculo> classificacoes){
		return new CalculoEstatisticaQualis(classificacoes);
	}

	/**
	 * Responsável por validar os veículos unificados.
	 * 
	 * @param classificacoesUnificadas
	 * @throws NegocioException
	 */
	private void validaUnificacao(List<ClassificacaoVeiculo> classificacoesUnificadas) throws NegocioException{
		if(classificacoesUnificadas.size() <= 1)
			throw new NegocioException("Para realizar a unificação é necessário selecionar pelo menos dois veículos.");
		
		ClassificacaoVeiculo classificacaoPrincipal = classificacoesUnificadas.get(0);
		for(ClassificacaoVeiculo c : classificacoesUnificadas)
			if(c.getEstrato().getValor() != classificacaoPrincipal.getEstrato().getValor())
				throw new NegocioException("Para realizar a unificação é necessário selecionar apenas veículos com o mesmo estrato.");
	}
	
	public void removeClassificacoes(FaseEventoArea fase, Collection<VeiculoPublicacao> veiculos) throws DAOException{
		if(ValidatorUtil.isEmpty(fase) || ValidatorUtil.isEmpty(veiculos))
			return;
		
		List<ClassificacaoVeiculo> classificacoes = getDao(ClassificacaoVeiculoDao.class).findIdsByFaseVeiculos(fase.getId(), veiculos);
		
		for(ClassificacaoVeiculo c : classificacoes){
			getGenericDao().remove(SugestaoClassificacaoVeiculo.class, new String[]{"classificacao.id"}, new Object[]{c.getId()});

			getGenericDao().updateFields(ClassificacaoVeiculo.class, c.getId(), new String[]{"situacao"}, new Object[]{null});

			getGenericDao().remove(SituacaoClassificacaoVeiculo.class, new String[]{"classificacao.id"}, new Object[]{c.getId()});

			getGenericDao().remove(c);
		}
	}
	
}