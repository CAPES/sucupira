package br.gov.capes.sucupira.qualis.negocio;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;
import javax.transaction.UserTransaction;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.ComissaoClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.QualisSaveUpdateBatchDao;
import br.gov.capes.sucupira.qualis.dominio.CalculoEstatisticaProducaoQualis;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SituacaoClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoClassificacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as indicações de classificação de veículos.
 *
 * @author Igor Linnik
 *
 */
@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorClassificacaoProducao extends ProcessadorSucupira{
	
	@Inject
	private ProcessadorFaseEventoArea processadorFaseEventoArea;
	
	@Inject
	private ProcessadorArquivoPublico processadorArquivoPublico;
	
	@Resource
	private UserTransaction tx;
	
	/**
	 * Responsável por realizar a indicação de classificação de veículos pelo consultor da comissão.
	 * 
	 * @param evento
	 * @param area
	 * @param subtipoProducao
	 * @param producoes
	 * @throws Exception
	 */
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void sugerirClassificacoes(EventoClassificacao evento, AreaAvaliacao area, SubtipoProducao subtipoProducao, List<AddProducao> producoes) throws Exception{
		
		ComissaoClientelaQualis consultor = getDao(ComissaoClientelaQualisDao.class).findByEventoArea(getUsuarioLogado().getId(), evento.getId(), area.getId());
		FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
		
		Map<AddProducao, ClassificacaoProducao> mapaProducoesClassificacao = getDao(ClassificacaoProducaoDao.class).findMapaProducoesClassificacao(faseEventoArea.getId());
		
		try {
			tx.setTransactionTimeout(60*60);
			tx.begin();
			
			Collection<Long> idsSugestaoSemEstrato = new ArrayList<Long>();			
			
			for(AddProducao producao : producoes){
				ClassificacaoProducao classificacao = mapaProducoesClassificacao.get(producao);
				
				if(producao.getTransientsQualis().get("sugestao") == null)
					producao.getTransientsQualis().put("sugestao", new SugestaoClassificacaoProducao());
				
				if(ValidatorUtil.isEmpty(((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")))){
					if(ValidatorUtil.isEmpty(((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")).getEstrato()))
						((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")).setEstrato(null);
					
					((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")).setClassificacao(classificacao);
					((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")).setConsultor(consultor);
					((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")).setProducao(producao);
					
					save(((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")));
				}else{
					if(isNotEmpty(((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")).getEstrato()))
						getGenericDao().updateField(SugestaoClassificacaoProducao.class, ((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")).getId(), "estrato.id", ((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")).getEstrato().getId());
					else{
						idsSugestaoSemEstrato.add(((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")).getId());
						((SugestaoClassificacaoProducao)producao.getTransientsQualis().get("sugestao")).setEstrato(new Estrato());
					}					
				}
			}
			
			if(isNotEmpty(idsSugestaoSemEstrato))
				getGenericDao().updateField(SugestaoClassificacaoProducao.class, idsSugestaoSemEstrato, "estrato.id", null);			
			
			processadorFaseEventoArea.atualizaSituacaoEmClassificacao(faseEventoArea);
			
			tx.commit();
		} catch (Exception e) {
			tx.rollback();
			throw new ArqException(e);
		}
	}
	
	/**
	 * Responsável por apenas salvar o valor informado para as classificações de veículos.
	 * 
	 * @param classificacoes
	 * @throws Exception 
	 */
	public void salvarClassificacoes(List<ClassificacaoProducao> classificacoes) throws Exception{
		try {
			if(isNotEmpty(classificacoes)){
				FaseEventoArea faseEventoArea = classificacoes.get(0).getFaseEvento();
				
				getDao(QualisSaveUpdateBatchDao.class).save(classificacoes);
				
				processadorFaseEventoArea.atualizaSituacaoEmClassificacao(faseEventoArea);
			}
		} catch (SQLException e) {
			throw e;
		}
	}
	
	/**
	 * Responsável por homologar as classificações de veículos.
	 * 
	 * @param classificacoes
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void homologarClassificacoes(List<ClassificacaoProducao> classificacoes) throws NegocioException, DAOException{
		validaIndices(classificacoes);
		
		FaseEventoArea fase = null;
		
		for(ClassificacaoProducao c : classificacoes){
			fase = c.getFaseEvento();
			
			if(ValidatorUtil.isEmpty(c.getEstrato())){
				getGenericDao().updateFields(ClassificacaoProducao.class, c.getId(), new String[]{"estrato.id"}, new Object[]{null});
				c.setEstrato(new Estrato());
			}
			else
				getGenericDao().updateFields(ClassificacaoProducao.class, c.getId(), new String[]{"estrato.id"}, new Object[]{c.getEstrato().getId()});
		}
		
		processadorFaseEventoArea.atualizaSituacaoHomologada(fase);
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
	 * Responsável por publicar as classificações de uma determinada área e evento de classificação.
	 * 
	 * @param area
	 * @param evento
	 * @return 
	 * @throws Exception 
	 */
	public void publicar(Collection<AreaAvaliacao> areas, EventoClassificacao evento) throws Exception{
		for(AreaAvaliacao area : areas)
			processadorFaseEventoArea.atualizaSituacaoPublicada(area, evento);
		
		processadorArquivoPublico.gerarArquivoClassificacaoProducao(evento, areas, getUsuarioLogado());
	}
	
	/**
	 * Atualiza a situação de uma classificação de veículos.
	 * 
	 * @param classificacao
	 * @param idTipoSituacaoClassificacao
	 * @throws DAOException
	 */
	public void atualizarSituacaoClassificacao(ClassificacaoProducao classificacao, long idTipoSituacaoClassificacao) throws DAOException{
		if(ValidatorUtil.isNotEmpty(classificacao)){
			SituacaoClassificacaoProducao situacao = new SituacaoClassificacaoProducao();
			situacao.setClassificacao(classificacao);
			situacao.setTipo(new TipoSituacaoClassificacao(idTipoSituacaoClassificacao));
			save(situacao);
			
			getGenericDao().updateField(ClassificacaoProducao.class, classificacao.getId(), "situacao.id", situacao.getId());
			
			classificacao.setSituacao(situacao);		
			
		}
	}
	
	/**
	 * Realiza o cálculo dos índices das classificações de veículos.
	 * 
	 * @param classificacoes
	 * @return
	 */
	public CalculoEstatisticaProducaoQualis calculaIndices(List<ClassificacaoProducao> classificacoes){
		return new CalculoEstatisticaProducaoQualis(classificacoes);
	}
	
	/**
	 * Valida os Ã­ndices informados na homologaÃ§Ã£o das classificaÃ§Ãµes de veÃ­culos.
	 * 
	 * @throws NegocioException
	 */
	private void validaIndices(List<ClassificacaoProducao> classificacoes) throws NegocioException{
		for(ClassificacaoProducao c : classificacoes)
			if( ValidatorUtil.isEmpty(c.getEstrato()))
				throw new NegocioException("É necessário preencher todos os estratos das produções.");
		
		CalculoEstatisticaProducaoQualis estatistica = calculaIndices(classificacoes);
		
		if(! estatistica.isA1MenorA2())
			throw new NegocioException("Estrato A2 deve ser maior do que A1.");
		
		if(! estatistica.isA2MenorB1())
			throw new NegocioException("Estrato B1 deve ser maior do que A2.");		
		
	}
		
	public void removeClassificacoes(FaseEventoArea fase, Collection<AddProducao> producoes) throws DAOException{
		if(ValidatorUtil.isEmpty(fase) || ValidatorUtil.isEmpty(producoes))
			return;
		
		List<ClassificacaoProducao> classificacoes = getDao(ClassificacaoProducaoDao.class).findIdsByFaseVeiculos(fase.getId(), producoes);
		
		for(ClassificacaoProducao c : classificacoes){
			getGenericDao().remove(SugestaoClassificacaoProducao.class, new String[]{"classificacao.id"}, new Object[]{c.getId()});

			getGenericDao().updateFields(ClassificacaoProducao.class, c.getId(), new String[]{"situacao"}, new Object[]{null});

			getGenericDao().remove(SituacaoClassificacaoProducao.class, new String[]{"classificacao.id"}, new Object[]{c.getId()});

			getGenericDao().remove(c);
		}
	}
	
}