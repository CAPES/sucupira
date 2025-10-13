package br.gov.capes.sucupira.qualis.negocio;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.transaction.HeuristicMixedException;
import javax.transaction.HeuristicRollbackException;
import javax.transaction.NotSupportedException;
import javax.transaction.RollbackException;
import javax.transaction.SystemException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dao.AcessoVeiculoPublicacaoDao;
import br.gov.capes.sucupira.qualis.dao.ColetaDao;
import br.gov.capes.sucupira.qualis.dao.ComissaoClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.SituacaoFaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.AcessoVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadora;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadoraEventoArea;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.MovimentoAcessoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve o acesso aos veículos de publicação.
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorAcessoVeiculoPublicacao extends ProcessadorSucupira{
	
	@Inject
	private ProcessadorFaseEventoArea processadorFaseEventoArea;
	
	@Inject
	private ProcessadorClassificacaoVeiculo processadorClassificacao;
	
	public void iniciarProcessamento(MovimentoAcessoVeiculo movimento) throws Exception{
		try {
			getInfoUsuario().newUsuario(movimento.getUsuario());
			
			preCadastrar(movimento);
			
			cadastrar(movimento);
		} catch (Exception e) {
			atualizaSituacaoAnterior(movimento.getArea(), movimento.getEvento(), movimento.getUsuario());
		}
	}
	
	/**
	 * 
	 * @param movimento
	 * @throws Exception
	 */
	private void preCadastrar(MovimentoAcessoVeiculo movimento) throws Exception{
		movimento.setEvento(getGenericDao().findByPrimaryKey(movimento.getEvento()));
		movimento.getEvento().getAnosEvento().iterator();
		
		movimento.setFase(getDao(FaseEventoAreaDao.class).findByAreaEvento(movimento.getArea().getId(), movimento.getEvento().getId()));
		
		if(ValidatorUtil.isEmpty(movimento.getIdsVeiculosColeta()))
			movimento.setIdsVeiculosColeta(getDao(ColetaDao.class).findIdsVeiculosColetaByAreaAno(movimento.getArea().getId(), movimento.getAnosEventos()));
		
		if(ValidatorUtil.isEmpty(movimento.getAcessosExistentes()))
			movimento.setAcessosExistentes(getDao(AcessoVeiculoPublicacaoDao.class).findByEvento(movimento.getEvento().getId(), movimento.getArea().getId()));
		
		if(ValidatorUtil.isEmpty(movimento.getCheckedPeriodicos()) && ValidatorUtil.isNotEmpty(movimento.getIdsVeiculosColeta())){
			for(Long id : movimento.getIdsVeiculosColeta()){
				VeiculoPublicacao v = new VeiculoPublicacao();
				v.setId(id);
				if(!movimento.getCheckedPeriodicos().containsKey(v))
					movimento.getCheckedPeriodicos().put(v, Boolean.TRUE);
			}
		}
		
		if(ValidatorUtil.isNotEmpty(movimento.getAcessosExistentes())){
			for(AcessoVeiculoPublicacao a : movimento.getAcessosExistentes())
				if(movimento.getCheckedPeriodicos().containsKey(a.getVeiculo()))
					a.setAcessoCoordenador(movimento.getCheckedPeriodicos().get(a.getVeiculo()));
		}
		
		for(VeiculoPublicacao v: movimento.getVeiculosByCheckedPeriodicos()){
			if(!movimento.isContemAcesso(v)){
				AcessoVeiculoPublicacao a = new AcessoVeiculoPublicacao();
				a.setVeiculo(v);
				a.setEventoArea(movimento.getFase());
				a.setAcessoCoordenador(movimento.getCheckedPeriodicos().get(v));
				a.setDhUltimaAlteracao(new Date());
				a.setDsUsuarioUltimaAlteracao(movimento.getUsuario().getLogin());
				movimento.getAcessosExistentes().add(a);
			}
		}
	}
	
	/**
	 * Responsável por realizar o cadastrado das classificações e acessos de veículos.
	 * 
	 * @param evento
	 * @param area
	 * @param acessos
	 * @param usuario
	 * @throws Exception
	 */
	private void cadastrar(MovimentoAcessoVeiculo movimento) throws Exception{
		try {
			cadastrarAcessoCoordenador(movimento.getAcessosExistentes());
			
			List<ClassificacaoVeiculo> classificacoes = processadorClassificacao.cadastrarClassificacoes(movimento.getFase(), movimento.getVeiculosByAcessosExistentes());
			
			for(AcessoVeiculoPublicacao a : movimento.getAcessosExistentes()){
				for(ClassificacaoVeiculo c : classificacoes){
					if(c.getVeiculo().equals(a.getVeiculo())){
						c.setAcesso(a);
						break;
					}
				}
			}
			
			processadorClassificacao.identificarVeiculosUnificados(movimento.getFase(), new SubtipoProducao(SubtipoProducao.ARTIGO_EM_PERIODICO), classificacoes);
			processadorClassificacao.identificarNaoPeriodicos(movimento.getArea().getId(), classificacoes);
			
			atualizaSituacaoAguardandoLiberacaoCoordenador(movimento.getFase());
			
			enviarMensagemSucesso(movimento.getFase(), movimento.getUsuario());
		} catch (Exception e) {
			enviarMensagemErro(movimento.getFase(), movimento.getUsuario(), e);
			throw new Exception(e);
		} finally {
		}
	}
	
	private void cadastrarAcessoCoordenador(List<AcessoVeiculoPublicacao> acessos) throws Exception{
		List<AcessoVeiculoPublicacao> acessosComissao = new ArrayList<AcessoVeiculoPublicacao>();
		
		//Atualiza os acessos existentes
		for(AcessoVeiculoPublicacao a : acessos){
			if(!a.isAcessoCoordenador() && ValidatorUtil.isNotEmpty(a)){
				a.setAcessoCoordenador(false);
				a.setAcessoComissao(false);
				acessosComissao.add(a);
			}
		}
		
		save(acessos);
		
		removeAcessoComissao(acessosComissao);
	}
	
	/**
	 * Responsável por remover o acesso dos consultores de uma comissão ao remover o acesso do coordenador de área referente a esta.
	 * 
	 * @param acessos
	 * @throws DAOException 
	 */
	private void removeAcessoComissao(List<AcessoVeiculoPublicacao> acessos) throws DAOException{
		if(ValidatorUtil.isEmpty(acessos))
			return;
		
		Collection<Long> idsEventos = new ArrayList<Long>();
		Collection<Long> idsAreas = new ArrayList<Long>();
		
		for(AcessoVeiculoPublicacao a : acessos){
			idsEventos.add(a.getEventoArea().getEvento().getId());
			idsAreas.add(a.getEventoArea().getArea().getId());
		}
		
		List<ComissaoClientelaQualis> comissao = getDao(ComissaoClientelaQualisDao.class).findByEventosAreas(idsEventos, idsAreas);
		
		if(isNotEmpty(comissao))
			getGenericDao().updateField(ComissaoClientelaQualis.class, CollectionUtil.getIds(comissao), "acesso", false);
	}
	
	private void atualizaSituacaoAguardandoLiberacaoCoordenador(FaseEventoArea faseEventoArea) throws SystemException, NotSupportedException, DAOException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException{
		processadorFaseEventoArea.atualizaSituacaoAguardandoLiberacaoCoordenador(faseEventoArea);
	}
	
	private void atualizaSituacaoAnterior(AreaAvaliacao area, EventoClassificacao evento, UsuarioSucupira usuario) throws SystemException, NotSupportedException, DAOException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException{
		TipoSituacaoFaseEventoArea situacaoAnterior = getDao(SituacaoFaseEventoAreaDao.class).findSituacaoAnteriorASituacaoAtual(evento.getId(), area.getId());
		
		processadorFaseEventoArea.atualizaSituacaoErroLiberacaoCoordenador(area, evento);
		processadorFaseEventoArea.atualizarSituacao(area, evento, situacaoAnterior.getId());
	}
	
	private void enviarMensagemSucesso(FaseEventoArea faseEventoArea, UsuarioSucupira usuario) throws DAOException{
		String conteudo = "Prezado(a) Gestor(a) DAV,<br><br> " +
				"foi permitido o acesso ao coordenador da área de avaliação <b>" + faseEventoArea.getArea().getNome().toUpperCase() + 
				"</b> para o evento <b>" + faseEventoArea.getEvento().getNome().toUpperCase() + "</b>.";
		
		enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getId()), "Liberação de Acesso Coordenador de Área", conteudo);
	}
	
	private void enviarMensagemErro(FaseEventoArea faseEventoArea, UsuarioSucupira usuario, Exception e) throws DAOException{
		String conteudo = "Prezado(a) Gestor(a) DAV,<br><br> " +
				"ocorreu um problema durante a liberação de acesso ao coordenador de área para o " +
				"evento de classificação <b>" + faseEventoArea.getEvento().getNome().toUpperCase() + "</b> e " +
				"área de avaliação <b>" + faseEventoArea.getArea().getNome().toUpperCase() + "</b> às " +
				StringUtil.formataHora(Calendar.getInstance().getTime());
		
		conteudo += "<br><br>==================================================================<br><br>" +
				"<p><b>Erro Ocorrido</b></p>";
		
		conteudo += e.toString()+"<br>";
		
		for(StackTraceElement ste : e.getStackTrace())
			conteudo += ste.toString()+"<br>";
		
		enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getId()), "Liberação de Acesso Coordenador de Área", conteudo);
		
		e.printStackTrace();
	}
	
	/**
	 * Responsável por cadastrar/remover o acesso aos consultores de uma comissão.
	 * 
	 * @param comissao
	 * @param acessos
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrarAcessoComissao(EventoClassificacao evento, AreaAvaliacao area, List<ComissaoClientelaQualis> comissao, List<AcessoVeiculoPublicacao> acessos, List<BaseIndexadora> bases) throws NegocioException, DAOException{
		for(ComissaoClientelaQualis c : comissao)
			getGenericDao().updateField(ComissaoClientelaQualis.class, c.getId(), "acesso", c.isAcesso());
		
		Collection<Long> idsAcessoPermitido = new ArrayList<Long>();
		Collection<Long> idsAcessoNaoPermitido = new ArrayList<Long>();
		
		for(AcessoVeiculoPublicacao a : acessos){
			if(a.isAcessoComissao())
				idsAcessoPermitido.add(a.getId());
			else
				idsAcessoNaoPermitido.add(a.getId());
		}
		
		if(isNotEmpty(idsAcessoPermitido))
			getGenericDao().updateField(AcessoVeiculoPublicacao.class, idsAcessoPermitido, "acessoComissao", true);
		
		if(isNotEmpty(idsAcessoNaoPermitido))
			getGenericDao().updateField(AcessoVeiculoPublicacao.class, idsAcessoNaoPermitido, "acessoComissao", false);		
		
		gerenciarAssociacoesbaseIndexadora(evento, area, bases);		
		
		processadorFaseEventoArea.atualizaSituacaoAguardandoLiberacaoConsultor(area, evento);
	}
	
	/**
	 * Responsável por associar a base indexadora ao evento e área de avaliação.
	 * 
	 * @param evento
	 * @param area
	 * @param bases
	 * @throws DAOException
	 */
	private void gerenciarAssociacoesbaseIndexadora(EventoClassificacao evento, AreaAvaliacao area, List<BaseIndexadora> bases) throws DAOException {
		//Faz as remoções se a base não foi selecionada
		FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());		
		
		List<BaseIndexadoraEventoArea> associacoesBanco = getGenericDao().findByField(BaseIndexadoraEventoArea.class, "faseEvento.id", faseEventoArea.getId());
		
		List<BaseIndexadoraEventoArea> associacoesBaseRemocao = new ArrayList<BaseIndexadoraEventoArea>();
		
		for(BaseIndexadoraEventoArea associacaoBanco : associacoesBanco) {
			boolean selecionada = false;
			for(BaseIndexadora base : bases) {
				if(base.getId() == associacaoBanco.getBaseIndexadora().getId() && 
						faseEventoArea.getId() == associacaoBanco.getFaseEvento().getId() 
						&& base.isSelecionada()) {
					selecionada  = true;
				}
			}
			
			if(!selecionada)
				associacoesBaseRemocao.add(associacaoBanco);
		}
		
		if(ValidatorUtil.isNotEmpty(associacoesBaseRemocao))
			remove(associacoesBaseRemocao);
		
		List<BaseIndexadoraEventoArea> associacoes = new ArrayList<BaseIndexadoraEventoArea>();
		
		//Faz as inserções se não houver associação no banco
		for(BaseIndexadora base : bases) {
			if(base.isSelecionada()) {
				
				boolean possuiAssociacao = false; 
				for(BaseIndexadoraEventoArea associacaoBanco : associacoesBanco)
					if(associacaoBanco.getBaseIndexadora().getId() == base.getId())
						possuiAssociacao = true;
				
				if(!possuiAssociacao) {
					BaseIndexadoraEventoArea associacao = new BaseIndexadoraEventoArea();
					associacao.setFaseEvento(faseEventoArea);
					associacao.setBaseIndexadora(base);
					associacoes.add(associacao);
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(associacoes))
			save(associacoes);
	}
	
}