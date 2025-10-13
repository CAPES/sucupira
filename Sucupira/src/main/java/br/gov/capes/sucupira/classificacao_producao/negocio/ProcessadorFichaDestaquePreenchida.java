package br.gov.capes.sucupira.classificacao_producao.negocio;

import java.util.List;

import javax.annotation.Resource;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.transaction.HeuristicMixedException;
import javax.transaction.HeuristicRollbackException;
import javax.transaction.NotSupportedException;
import javax.transaction.RollbackException;
import javax.transaction.SystemException;
import javax.transaction.UserTransaction;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.AgendaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ConsultorAgendaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoSituacaoFichaDestaquePreenchida;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorFichaDestaquePreenchida extends ProcessadorSucupira {
	
	@Resource
	private UserTransaction userTransaction;
	
	@Inject
	private AgendaAvaliacaoDestaqueDao agendaDao;
	
	public FichaDestaquePreenchida criarFichaPreenchimento(FichaAvaliacaoDestaqueArea fichaArea, ConsultorAgendaDestaque consultor, long idIndicacaoEgresso, long idIndicacaoProducao) throws DAOException {
		
		FichaDestaquePreenchida fichaPreenchida = new FichaDestaquePreenchida();
		fichaPreenchida.setFichaArea(fichaArea);
		fichaPreenchida.setConsultor(consultor);
		if (idIndicacaoEgresso > 0) {
			fichaPreenchida.setIndicacaoEgresso(new IndicacaoDestaqueEgresso());
			fichaPreenchida.getIndicacaoEgresso().setId(idIndicacaoEgresso);
		} else if (idIndicacaoProducao > 0) {
			fichaPreenchida.setIndicacaoProducao(new IndicacaoDestaqueProducao(idIndicacaoProducao));
		}
		fichaPreenchida.setTipoSituacao(new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.INCOMPLETA));
		save(fichaPreenchida);
		
		carregarQuesitosDeFichaArea(fichaArea);
		carregarPareceresDeFichaArea(fichaArea);
		
		salvarQuesitosItensPareceresFichaPreenchida(fichaPreenchida, fichaArea);
		
		return fichaPreenchida;
	}
	
	private void carregarQuesitosDeFichaArea(FichaAvaliacaoDestaqueArea fichaArea) {
		fichaArea.setQuesitos(getGenericDao().findByField(QuesitoFichaDestaqueArea.class, "fichaDestaqueArea.id", fichaArea.getId()));
		for (QuesitoFichaDestaqueArea quesito : fichaArea.getQuesitos()) {
			quesito.setItens(getGenericDao().findByField(ItemFichaDestaqueArea.class, "quesitoArea.id", quesito.getId()));
			quesito.setPareceres(getGenericDao().findByField(ParecerFichaDestaqueArea.class, "quesitoDestaqueArea.id", quesito.getId()));
		}
	}

	private void carregarPareceresDeFichaArea(FichaAvaliacaoDestaqueArea fichaArea) {
		fichaArea.setPareceres(getGenericDao().findByField(ParecerFichaDestaqueArea.class, "fichaDestaqueArea.id", fichaArea.getId()));
	}
	
	private void salvarQuesitosItensPareceresFichaPreenchida(FichaDestaquePreenchida fichaPreenchida, FichaAvaliacaoDestaqueArea fichaArea) throws DAOException {
		for (QuesitoFichaDestaqueArea quesitoArea : fichaArea.getQuesitos()) {
			QuesitoFichaDestaquePreenchida q = new QuesitoFichaDestaquePreenchida();
			q.setFichaPreenchida(fichaPreenchida);
			q.setQuesitoArea(quesitoArea);
			save(q);
			for (ItemFichaDestaqueArea itemArea : quesitoArea.getItens()) {
				ItemFichaDestaquePreenchida i = new ItemFichaDestaquePreenchida();
				i.setItemArea(itemArea);
				i.setQuesitoFichaPreenchida(q);
				save(i);
			}
		}
	}
	
	public void salvarFicha(FichaDestaquePreenchida ficha, boolean isCoordenadorArea, long idEvento, long idArea, boolean isSalvarFechar) throws DAOException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException, SystemException, NotSupportedException {
		salvarDadosFichaQuesitosItens(ficha);
		
		if(ficha.getConsultor().getId() != getUsuarioLogado().getId() && !isCoordenadorArea && ficha.getTipoSituacao().isDesbloqueada())
			alterarConsultorResponsável(ficha, idEvento, idArea);
		
		if(isSalvarFechar)
			ficha.setConsultor(null);
		
		boolean fichaCompleta = isFichaCompleta(ficha);
		
		if (fichaCompleta) {
			if (isCoordenadorArea) {
				mudarSituacaoFicha(ficha, new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.PENDENTE_HOMOLOGACAO_FINALIZADA));
			} else {
				mudarSituacaoFicha(ficha, new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.FINALIZADA));
			}				
		} else {
			if (isCoordenadorArea) {
				mudarSituacaoFicha(ficha, new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.PENDENTE_HOMOLOGACAO_INCOMPLETA));
			} else {
				mudarSituacaoFicha(ficha, new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.INCOMPLETA));
			}
		}
	}
	
	private void alterarConsultorResponsável(FichaDestaquePreenchida ficha, long idEvento, long idArea) throws DAOException {
		ConsultorAgendaDestaque consultor = agendaDao.findConsultorByEventoAreaPessoa(idEvento, idArea, getUsuarioLogado().getPessoaFisica().getId());
		ficha.setConsultor(consultor);
		
		save(ficha);
	}

	public void homologarFicha(FichaDestaquePreenchida ficha) throws DAOException, NegocioException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException, SystemException, NotSupportedException {
		
		boolean fichaCompleta = isFichaCompleta(ficha);
		
		if (!fichaCompleta)
			throw new NegocioException("Para homologar a ficha, é necessário informar todos os campos obrigatórios");
		
		salvarDadosFichaQuesitosItens(ficha);
		
		mudarSituacaoFicha(ficha, new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.HOMOLOGADA));
	}
	
	public void disponibilizarFichaParaHomologacao(FichaDestaquePreenchida ficha) throws DAOException, NegocioException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException, SystemException, NotSupportedException {
		
		boolean fichaCompleta = isFichaCompleta(ficha);
		
		if (!fichaCompleta)
			throw new NegocioException("Para disponibilizar a ficha para homologação, é necessário informar todos os campos obrigatórios");
		
		salvarDadosFichaQuesitosItens(ficha);
		
		mudarSituacaoFicha(ficha, new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.DISPONIBILIZADA_PARA_HOMOLOGACAO));
	}
	
	public void homologarFichasSelecionadasPorIds(List<Long> idsFichasPreenchidas) throws DAOException {
			
		getGenericDao().updateField(FichaDestaquePreenchida.class, idsFichasPreenchidas, "tipoSituacao.id", TipoSituacaoFichaDestaquePreenchida.HOMOLOGADA);
	}
	
	public void disponibilizarFichasSelecionadasParaHomologacao(List<Long> idsFichasPreenchidas) throws DAOException {
		getGenericDao().updateField(FichaDestaquePreenchida.class, idsFichasPreenchidas, "tipoSituacao.id", TipoSituacaoFichaDestaquePreenchida.DISPONIBILIZADA_PARA_HOMOLOGACAO);
	}
	
	private void salvarDadosFichaQuesitosItens(FichaDestaquePreenchida ficha) throws DAOException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException, SystemException, NotSupportedException {
		
		if (ficha.getParecer() != null && ficha.getParecer().getId() == 0)
			ficha.setParecer(null);
		
		save(ficha);
		
		for (QuesitoFichaDestaquePreenchida quesito : ficha.getQuesitos()) {
			if (quesito.getParecerArea() != null && quesito.getParecerArea().getId() == 0)
				quesito.setParecerArea(null);
				
			save(quesito);
			
			for (ItemFichaDestaquePreenchida item : quesito.getItens()) {
				if (item.getParecerArea() != null && item.getParecerArea().getId() == 0)
					item.setParecerArea(null);
				
				save(item);
			}
			
		}		
		
//		reinicializarValoresVazios(ficha);
		
	}
	
	private void reinicializarValoresVazios(FichaDestaquePreenchida ficha) {
		if (ficha.getParecer() == null)
			ficha.setParecer(new ParecerFichaDestaqueArea());
		
		for (QuesitoFichaDestaquePreenchida quesito : ficha.getQuesitos()) {
			if (quesito.getParecerArea() == null)
				quesito.setParecerArea(new ParecerFichaDestaqueArea());
			
			for (ItemFichaDestaquePreenchida item : quesito.getItens()) {
				if (item.getParecerArea() == null)
					item.setParecerArea(new ParecerFichaDestaqueArea());
				
			}
			
		}	
	}
	
	private void mudarSituacaoFicha(FichaDestaquePreenchida ficha, TipoSituacaoFichaDestaquePreenchida tipo) throws DAOException {
		ficha.setTipoSituacao(tipo);
		save(ficha);
	}
	
	public void retornarAoConsultor(FichaDestaquePreenchida ficha) throws DAOException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException, SystemException, NotSupportedException {
		salvarDadosFichaQuesitosItens(ficha);

		ficha.setTipoSituacao(new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.RETORNADA));

		save(ficha);
	}
	
	
	
	public boolean isFichaCompleta(FichaDestaquePreenchida ficha) {
		
		if (ValidatorUtil.isEmpty(ficha.getJustificativa()) || ValidatorUtil.isEmpty(ficha.getParecer()))
			return false;
		
		for (QuesitoFichaDestaquePreenchida quesito : ficha.getQuesitos()) {
			if (quesito.getQuesitoArea().isExibeParecer() && ValidatorUtil.isEmpty(quesito.getParecerArea()))
				return false;
			
			for (ItemFichaDestaquePreenchida item : quesito.getItens()) {
				if (ValidatorUtil.isEmpty(item.getParecerArea()))
					return false;
			}
		}
		
		return true;
	}

	public void homologarFichasSelecionadas(List<FichaDestaquePreenchida> fichasSelecionadasParaHomologacao) throws DAOException {
		save(fichasSelecionadasParaHomologacao);
		
	}
	
	
}
