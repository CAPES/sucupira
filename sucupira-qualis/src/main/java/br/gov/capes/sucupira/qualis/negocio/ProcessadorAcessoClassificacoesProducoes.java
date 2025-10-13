package br.gov.capes.sucupira.qualis.negocio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dao.AcessoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.ColetaDao;
import br.gov.capes.sucupira.qualis.dao.ComissaoClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.ProducaoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.AcessoProducao;
import br.gov.capes.sucupira.qualis.dominio.AnoEventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.MovimentoAcessoProducao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorAcessoClassificacoesProducoes extends AbstractProcessadorAcesso{
	
	@Inject
	private ProcessadorClassificacaoProducao processadorClassificacao;
	
	private List<AddProducao> producoes;
	
	@Asynchronous
	public void processar(MovimentoAcessoProducao movimento) throws Exception {
		validate(movimento);
		
		try {
			atualizaSituacaoLiberandoAcesso(movimento.getArea(), movimento.getEvento(), movimento.getUsuario());
			
			preCadastrar(movimento);
			
			cadastrar(movimento.getEvento(), movimento.getArea(), movimento.isMarcarTodos(), movimento.getCheckedProducoes(), movimento.getAcessosExistentes(), movimento.getUsuario());
		} catch (Exception e) {
			atualizaSituacaoAnterior(movimento.getArea(), movimento.getEvento(), movimento.getUsuario());
		}
	}
	
	private void preCadastrar(MovimentoAcessoProducao movimento){
		movimento.setEvento(getGenericDao().findByPrimaryKey(movimento.getEvento()));
		movimento.getEvento().getAnosEvento().iterator();
		
		Collection<Integer> anos = new ArrayList<Integer>();
		for(AnoEventoClassificacao a : movimento.getEvento().getAnosEvento())
			anos.add(a.getAno());
		
		producoes = getDao(ProducaoPublicacaoQualisDao.class).findByArea(movimento.getArea().getId(), null, null , anos, null);
		
		if(ValidatorUtil.isNotEmpty(producoes)){
			if (movimento.isMarcarTodos()){
				for(AddProducao p : producoes){
					if(!movimento.getCheckedProducoes().containsKey(p)){
						movimento.getCheckedProducoes().put(p, true);
					}
				}
			}
			else{
				for(AddProducao p : producoes){
					for(AcessoProducao a : movimento.getAcessosExistentes()){
						int i = producoes.indexOf(a.getProducao());
						if(i >= 0)
							movimento.getCheckedProducoes().put(producoes.get(i), a.isAcessoCoordenador());
						if(!movimento.getCheckedProducoes().containsKey(p)){
							movimento.getCheckedProducoes().put(p, false);
						}
					}
				}
			}
		}
		
		if(movimento.getProducoesColeta() == null || ValidatorUtil.isEmpty(movimento.getProducoesColeta()))
			movimento.setProducoesColeta(getDao(ColetaDao.class).findInfoProducoesArtisticasColetaByAreaAno(movimento.getArea().getId(), anos));
		
		if(movimento.getAcessosExistentes() == null || ValidatorUtil.isEmpty(movimento.getAcessosExistentes()))
			movimento.setAcessosExistentes(getDao(AcessoProducaoDao.class).findByEvento(movimento.getEvento().getId(), movimento.getArea().getId()));
		
		if(ValidatorUtil.isEmpty(movimento.getCheckedProducoes()) && ValidatorUtil.isNotEmpty(movimento.getProducoesColeta())){
			for(AddProducao p : movimento.getProducoesColeta()){
				if(!movimento.getCheckedProducoes().containsKey(p))
					movimento.getCheckedProducoes().put(p, Boolean.TRUE);
			}
		}
		
		if(ValidatorUtil.isNotEmpty(movimento.getAcessosExistentes())){
			for(AcessoProducao a : movimento.getAcessosExistentes())
				if(movimento.getCheckedProducoes().containsKey(a.getProducao()))
					a.setAcessoCoordenador(movimento.getCheckedProducoes().get(a.getProducao()));
		}
	}
	
	private void cadastrar(EventoClassificacao evento, AreaAvaliacao area, boolean todosSelecionados, Map<AddProducao, Boolean> checkedProducoes, List<AcessoProducao> acessos, UsuarioSucupira usuario) throws Exception{
		if(ValidatorUtil.isEmpty(acessos))
			acessos = new ArrayList<AcessoProducao>();
		
		List<AddProducao> producoes = new ArrayList<AddProducao>();
		
		for(AddProducao p : checkedProducoes.keySet())
			producoes.add(p);
		
		FaseEventoArea fase = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
		
		for(AddProducao p: producoes){
			if(!isContemAcesso(p, acessos)){
				AcessoProducao a = new AcessoProducao();
				a.setProducao(p);
				a.setProducaoIntelectual(p.getIdProducao());
				a.setEventoArea(fase);
				a.setAcessoCoordenador(checkedProducoes.get(p));
				acessos.add(a);
			}
		}
		
		alterar(evento, area, acessos, usuario);
	}
	
	private boolean isContemAcesso(AddProducao p, List<AcessoProducao> acessos){
		if(ValidatorUtil.isNotEmpty(acessos)){
			for(AcessoProducao a : acessos){
				if(a.getProducao().equals(p))
					return true;
			}
		}
		return false;
	}
	
	/**
	 * Responsável por realizar cadastrar as classificações e acessos de veículos.
	 * 
	 * @param evento
	 * @param area
	 * @param acessos
	 * @param usuario
	 * @throws Exception
	 */
	private void alterar(EventoClassificacao evento, AreaAvaliacao area, List<AcessoProducao> acessos, UsuarioSucupira usuario) throws Exception{
		FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
		
		try {
			activateSessionContext(usuario);
			
			beginTransaction();
			
			cadastrarAcessoCoordenador(acessos);
			
			cadastrarClassificacoes(faseEventoArea);
			
			atualizaSituacaoAguardandoLiberacaoCoordenador(faseEventoArea);
			
			commitTransaction();
			
			enviarMensagemSucesso(faseEventoArea, usuario);
		} catch (Exception e) {
			rollback();
			enviarMensagemErro(faseEventoArea, usuario, e);
			throw new Exception(e);
		} finally {
			deactivateSessionContext();
		}
	}
	
	/**
	 * Responsável por cadastrar/remover o acesso aos coordenadores de área.
	 * 
	 * @param acessos
	 * @throws Exception
	 */
	private void cadastrarAcessoCoordenador(List<AcessoProducao> acessos) throws Exception{
		List<AcessoProducao> acessosComissao = new ArrayList<AcessoProducao>();
		
		producoes = new ArrayList<AddProducao>();
		
		//Atualiza os acessos existentes
		for(AcessoProducao a : acessos){
			if(!a.isAcessoCoordenador() && ValidatorUtil.isNotEmpty(a)){
				a.setAcessoCoordenador(false);
				a.setAcessoComissao(false);
				acessosComissao.add(a);
			}
			
			if(a.getId() == 0) {
				a.setAcessoComissao(false);
			}
			
			saveOrUpdate(a);
			
			producoes.add(a.getProducao());
		}
		
		removeAcessoComissao(acessosComissao);
	}
	
	/**
	 * Responsável por remover o acesso dos consultores de uma comissão ao remover o acesso do coordenador de área referente a esta.
	 * 
	 * @param acessos
	 * @throws DAOException 
	 */
	private void removeAcessoComissao(List<AcessoProducao> acessos) throws DAOException{
		if(ValidatorUtil.isEmpty(acessos))
			return;
		
		Collection<Long> idsEventos = new ArrayList<Long>();
		Collection<Long> idsAreas = new ArrayList<Long>();
		
		FaseEventoArea fase = new FaseEventoArea();
		Collection<AddProducao> producoes = new ArrayList<AddProducao>();
		
		for(AcessoProducao a : acessos){
			idsEventos.add(a.getEventoArea().getEvento().getId());
			idsAreas.add(a.getEventoArea().getArea().getId());
			
			fase = a.getEventoArea();
			producoes.add(a.getProducao());
		}
		
		List<ComissaoClientelaQualis> comissao = getDao(ComissaoClientelaQualisDao.class).findByEventosAreas(idsEventos, idsAreas);
		
		if(isNotEmpty(comissao))
			getGenericDao().updateField(ComissaoClientelaQualis.class, CollectionUtil.getIds(comissao), "acesso", false);
		
		processadorClassificacao.removeClassificacoes(fase, producoes);
		
		if(isNotEmpty(producoes))
			for(AddProducao p : producoes)
				this.producoes.remove(p);
	}
	
	/**
	 * Responsável por cadastrar as classificações de veículos de um determinado evento e área.
	 * 
	 * @param faseEventoArea
	 * @param usuario
	 * @throws Exception
	 */
	private void cadastrarClassificacoes(FaseEventoArea faseEventoArea) throws Exception{
		Map<AddProducao, ClassificacaoProducao> mapaProducaoClassificacao = getDao(ClassificacaoProducaoDao.class).findMapaProducoesClassificacao(faseEventoArea.getId());
		
		if(isNotEmpty(producoes)){
			for(AddProducao p : producoes){
				ClassificacaoProducao classificacao = mapaProducaoClassificacao.get(p);
				
				if(ValidatorUtil.isEmpty(classificacao)){
					classificacao = new ClassificacaoProducao();
					classificacao.setProducao(p);
					classificacao.setProducaoIntelectual(p.getIdProducao());
					classificacao.setNomeProducao(p.getNome());
					classificacao.setDataProducao(p.getDataProducao());
					classificacao.setFaseEvento(faseEventoArea);
					classificacao.setSubtipoProducao(new SubtipoProducao(p.getIdSubtipoProducao()));
					classificacao.setEstrato(null);
					
					save(classificacao);
				}
			}
		}
	}
	
}