package br.gov.capes.sucupira.avaliacao.jsf;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFichaReconsideracao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Responsável por desbloquear uma ficha de avaliação que está sendo utilizada por algum usuário.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class DesbloquearFichaAvaliacaoMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorPreenchimentoFicha{
	
	/** Responsável pelas validações de regra referente a ficha */
	@EJB
	private ProcessadorPreenchimentoFicha processador;
	
	/** Responsável pelas validações de regra referente a ficha */
	@EJB
	private ProcessadorPreenchimentoFichaReconsideracao processadorReconsideracao;
	
	/** Responsável pelas operações de consulta referente ao consultador de ficha */
	@Inject
	private ConsultadorFichaAvaliacaoMBean consultador;
	
	/**
	 * Responsável por iniciar o desbloqueio de uma ficha de avaliação de propostas de 
	 * novos cursos
	 * 
	 * @return
	 */
	public String desbloquearFichaAvaliacaoCursosNovos(){
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.setTrazerNaoPreenchidas(false);
		consultador.setDescricao("Acesso às Fichas de Avaliação de Propostas Cursos Novos");
		consultador.setDescricaoBotaoSelecionar("Desbloquear");
		consultador.setBloqueioSelecionar(false);
		
		consultador.setTrazerFichaEmUsoPeloCtc(false);
		
		consultador.getSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.EM_USO,TipoSituacaoFichaPreenchida.EM_USO_DESC));
		consultador.getSituacaoFicha().setId(TipoSituacaoFichaPreenchida.EM_USO);
		consultador.setBloquearSituacaoFicha(true);
		consultador.setCheckSituacaoFicha(true);
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		consultador.setCheckTipo(true);
		consultador.setDisabledTipo(true);
		
		return redirect(LISTAGEM);
	}

	/**
	 * Responsável por iniciar o desbloqueio de uma ficha de avaliação de propostas de 
	 * novos cursos para o CTC
	 * 
	 * @return
	 */
	public String desbloquearFichaAvaliacaoCursosNovosParaCtc(){
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.setTrazerNaoPreenchidas(false);
		consultador.setDescricao("Acesso às Fichas de Avaliação de Propostas Cursos Novos bloqueadas no CTC");
		consultador.setDescricaoBotaoSelecionar("Desbloquear");
		consultador.setBloqueioSelecionar(false);
		
		consultador.setTrazerFichaEmUsoPeloCtc(true);
		
		consultador.getSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO_DESC));
		consultador.getSituacaoFicha().setId(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProposta.PENDENTE_ANALISE_CTC);
		consultador.setBloquearSituacaoFicha(true);
		consultador.setCheckSituacaoFicha(true);
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		consultador.setCheckTipo(true);
		consultador.setDisabledTipo(true);
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por iniciar o desbloqueio de uma ficha de avaliação de Minter/Dinter
	 * 
	 * @return
	 */
	public String desbloquearFichaAvaliacaoMinterDinter(){
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setObj(new FichaAvaliacaoMinterDinter());
		consultador.setTrazerNaoPreenchidas(false);
		consultador.setDescricao("Acesso às Fichas de Avaliação de Propostas Minter/Dinter");
		consultador.setDescricaoBotaoSelecionar("Desbloquear");
		consultador.setBloqueioSelecionar(false);
		
		consultador.setTrazerFichaEmUsoPeloCtc(false);
		
		consultador.getSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.EM_USO,TipoSituacaoFichaPreenchida.EM_USO_DESC));
		consultador.getSituacaoFicha().setId(TipoSituacaoFichaPreenchida.EM_USO);
		consultador.setBloquearSituacaoFicha(true);
		consultador.setCheckSituacaoFicha(true);
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		consultador.setCheckTipo(true);
		consultador.setDisabledTipo(true);
		
		return redirect(LISTAGEM);
	}

	/**
	 * Responsável por iniciar o desbloqueio de uma ficha de avaliação de programa
	 * 
	 * @return
	 */
	public String desbloquearFichaAvaliacaoPrograma(){
		checkTransacao("avaliacaoProgramas_fichaAvaliacao_desbloquear");
		
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		consultador.setCheckTipo(true);
		consultador.setDisabledTipo(true);
		consultador.setTrazerNaoPreenchidas(false);
		consultador.setDescricao("Acesso às Fichas de Avaliação de Programa");
		consultador.setDescricaoBotaoSelecionar("Desbloquear");
		consultador.setBloqueioSelecionar(false);
		
		consultador.setTrazerFichaEmUsoPeloCtc(false);
		
		consultador.getSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.EM_USO,TipoSituacaoFichaPreenchida.EM_USO_DESC));
		consultador.getSituacaoFicha().setId(TipoSituacaoFichaPreenchida.EM_USO);
		consultador.setBloquearSituacaoFicha(true);
		consultador.setCheckSituacaoFicha(true);
		
		return redirect(LISTAGEM);
	}
	
	public long getQtdDesbloquearFichaAvaliacaoPrograma() throws Exception {
		return consultador.getQtdFichasAvaliacao();
	}
	
	@Override
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception {
		abstractFicha = getGenericDao().findByPrimaryKey(abstractFicha);
		carregaDadosFichaAreaAvaliacao(abstractFicha);
		
		if(consultador.isTrazerFichaEmUsoPeloCtc()) {
			processador.desbloquearFichaDoCTC(abstractFicha,false);			
		}else {
			if(abstractFicha.getPreenchimentoFicha().isProgramaElegivel()) {
				abstractFicha.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class)
						.findQuesitosExcelencia(abstractFicha.getPreenchimentoFicha().getId()));
			}
			
			if (getDao(ReconsideracaoDao.class).existeReconsideracao(abstractFicha.getPreenchimentoFicha().getId()))
				processadorReconsideracao.liberarPreenchimentoFicha(abstractFicha,false);
			else
				processador.liberarPreenchimentoFicha(abstractFicha,false);
		}
		
		addMensagemInformacao("Ficha de avaliação desbloqueada com sucesso.");
		consultador.consultar();
		return redirect(LISTAGEM);
	}	
}