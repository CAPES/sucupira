package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorConclusaoAvaliacaoPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

@Named
@SessionScoped
public class ConcluirAvaliacaoProgramaMBean extends SucupiraMBean<FichaAvaliacaoPrograma>{

	private static final String FORM = "/avaliacao_programas/concluirAvaliacao/formConcluirAvaliacaoPrograma";
	
	private static final String TRANSACAO = "avaliacaoPrograma_concluirAvaliacao_gerenciar";
	
	private static final String TRANSACAO_RECON = "avaliacaoPrograma_concluirAvaliacaoReconsideracao_gerenciar";
	
	@Inject
	private ConsultadorFichaAvaliacaoProgramaMBean consultador;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	@Inject
	private ProcessadorAvaliacaoHelper helper;
	
	@Inject
	private ConfirmacaoCpfSenha autenticacao;
	
	@EJB
	private ProcessadorConclusaoAvaliacaoPrograma processador;
	
	private List<FichaAvaliacaoPrograma> fichas;
	
	private boolean reconsideracao;
	
	private void reset(){
		fichas = new ArrayList<FichaAvaliacaoPrograma>();
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		reconsideracao = false;
	}
	
	public String iniciar(){
		checkTransacao(TRANSACAO);
		
		reset();
		consultador.reset();
		consultador.getControladorFiltrosAvaliacao().setExibeNumeroAno(false);
		consultador.getControladorFiltrosAvaliacao().setCheckTipo(true);
		consultador.getControladorFiltrosAvaliacao().setCheckPeriodo(false);
		consultador.getControladorFiltrosAvaliacao().setDisableTipoAvaliacao(true);
		consultador.getControladorFiltrosAvaliacao().setDisableCheckTipoAvaliacao(true);
		
		consultador.getControladorFiltrosAvaliacao().setExibeEtapa(false);
		consultador.getControladorFiltrosAvaliacao().setExibePeriodo(false);
		consultador.getControladorFiltrosAvaliacao().setExibeSelecionaMultiplos(true);
		consultador.getControladorFiltrosAvaliacao().setExibeSituacao(false);
		consultador.getControladorFiltrosAvaliacao().setExibeRelatorioLote(false);
		
		consultador.getControladorFiltrosAvaliacao().setObj(new FichaAvaliacaoPrograma());
		consultador.getControladorFiltrosAvaliacao().setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		consultador.setQntColeta(0L);
		consultador.setDataInicio(null);
		consultador.setNotasAtuaisAdicionadas(new ArrayList<String>());
		consultador.setNotasAvaliacaoAdicionadas(new ArrayList<String>());
		
		consultador.iniciarConversacao();
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		controladorPaginacao.iniciarConversacao();
		
		return redirect(FORM);
	}
	
	public String iniciarReconsideracao(){
		checkTransacao(TRANSACAO_RECON);
		
		reset();
		reconsideracao = true;
		consultador.getControladorFiltrosAvaliacao().reset();
		consultador.getControladorFiltrosAvaliacao().setExibeNumeroAno(false);
		consultador.getControladorFiltrosAvaliacao().setCheckTipo(true);
		consultador.getControladorFiltrosAvaliacao().setDisableTipoAvaliacao(true);
		consultador.getControladorFiltrosAvaliacao().setDisableCheckTipoAvaliacao(true);
		consultador.getControladorFiltrosAvaliacao().setExibeReconsideracao(false);
		consultador.getControladorFiltrosAvaliacao().setExibeEtapa(false);
		consultador.getControladorFiltrosAvaliacao().setExibePeriodo(false);
		consultador.getControladorFiltrosAvaliacao().setExibeSituacao(false);
		consultador.getControladorFiltrosAvaliacao().setExibeSelecionaMultiplos(true);
		
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.getControladorFiltrosAvaliacao().setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		consultador.iniciarConversacao();
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		controladorPaginacao.iniciarConversacao();
		
		return redirect(FORM);
	}

	
	public String consultar() throws Exception{
		
		if (!consultador.valida())
			return null;
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		consultador.getControladorFiltrosAvaliacao().setMapaSelecionados(new HashMap<AbstractFichaAvaliacao, Boolean>());
		carregarDadosListagem();
		
		if (ValidatorUtil.isEmpty(fichas)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return FORM;
	}
	
	public String concluirAvaliacao() throws NegocioException, DAOException{
		checagemTransacao();
		
		List<FichaAvaliacaoPrograma> fichasSelecionadas = (List<FichaAvaliacaoPrograma>) consultador.getControladorFiltrosAvaliacao().getFichasSelecionadas();
		if(!valida(fichasSelecionadas))
			return null;
		
		if (!reconsideracao){
			processador.concluirAvaliacaoPrograma(fichasSelecionadas, getUsuarioLogado());
			addMensagemInformacao("O processo de conclusão da avaliação de programa foi inicializado. O resultado será informado por e-mail.");
		} else {
			processador.concluirReconsideracaoAvaliacaoPrograma(fichasSelecionadas, getUsuarioLogado());
			addMensagemInformacao("O processo de conclusão da reconsideração da avaliação de programa foi inicializado. O resultado será informado por e-mail.");
		}
		
		consultador.finalizarConversacao();
		controladorPaginacao.finalizarConversacao();
		
		if (reconsideracao)
			return iniciarReconsideracao();
		
		return iniciar();
			
	}

	private boolean valida(List<FichaAvaliacaoPrograma> fichasSelecionadas) throws NegocioException {
		erros = new ListaMensagens();
		
		if (fichasSelecionadas.isEmpty())
			erros.addErro("Nenhum registro foi selecionado. É obrigatório selecionar ao menos um item para prosseguir.");
		
		autenticacao.validate(getUsuarioLogado().getPessoaFisica(), erros);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		if (!reconsideracao){
			fichas = getDao(FichaAvaliacaoProgramaDao.class).findDisponivelConclusao(consultador.getControladorFiltrosAvaliacao().getIdIesConsulta(), 
					consultador.getControladorFiltrosAvaliacao().getNomeProgramaConsulta(), consultador.getControladorFiltrosAvaliacao().getIdModalidadeConsulta(), 
					consultador.getControladorFiltrosAvaliacao().getIdPeriodoConsulta(), consultador.getControladorFiltrosAvaliacao().getIdEtapaConsulta(), 
					consultador.getControladorFiltrosAvaliacao().getIdAreaConsulta(), consultador.getControladorFiltrosAvaliacao().isSomenteReconsideracao(), 
					helper.getDataPublicacaoMaximaConclusaoProgramas(), consultador.isCheckAssociacao() ? consultador.isEmAssociacao() : false, 
					consultador.isCheckDataInicio() ? consultador.getOperadorDataInicio() : null, consultador.isCheckDataInicio() ? consultador.getDataInicio() : null,
					consultador.isCheckQntColeta() ? consultador.getOperadorQntColeta() : null, consultador.isCheckQntColeta() ? consultador.getQntColeta(): null,
					consultador.isCheckNotaAvaliacao() ? consultador.getNotasAvaliacaoAdicionadas() : new ArrayList<String>(), 
					consultador.isCheckNotaAtual() ? consultador.getNotasAtuaisAdicionadas() : null, controladorPaginacao.getPaginacao());
		} else {
			fichas = getDao(FichaAvaliacaoProgramaDao.class).findDisponivelConclusaoReconsideracao(consultador.getControladorFiltrosAvaliacao().getIdIesConsulta(), 
					consultador.getControladorFiltrosAvaliacao().getNomeProgramaConsulta(), consultador.getControladorFiltrosAvaliacao().getIdModalidadeConsulta(), 
					consultador.getControladorFiltrosAvaliacao().getIdPeriodoConsulta(), consultador.getControladorFiltrosAvaliacao().getIdEtapaConsulta(), 
					consultador.getControladorFiltrosAvaliacao().getIdAreaConsulta(), consultador.isCheckAssociacao() ? consultador.isEmAssociacao() : false, 
					consultador.isCheckDataInicio() ? consultador.getOperadorDataInicio() : null, consultador.isCheckDataInicio() ? consultador.getDataInicio() : null,
					consultador.isCheckQntColeta() ? consultador.getOperadorQntColeta() : null, consultador.isCheckQntColeta() ? consultador.getQntColeta(): null,
					consultador.isCheckNotaAvaliacao() ? consultador.getNotasAvaliacaoAdicionadas() : new ArrayList<String>(), 
					consultador.isCheckNotaAtual() ? consultador.getNotasAtuaisAdicionadas() : null,  controladorPaginacao.getPaginacao());
		}
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		if (reconsideracao){
			return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 
					TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.RECONSIDERACAO), "id", "nmPeriodoAvaliacao");
		}
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 
				TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		if (reconsideracao){
			return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, SubtipoEtapa.RECONSIDERACAO, 
					TipoEtapa.HOMOLOGACAO_CTC), "id", "nmEtapaAvaliacao");
		}
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, SubtipoEtapa.ANALISE, 
				TipoEtapa.HOMOLOGACAO_CTC), "id", "nmEtapaAvaliacao");
	}

	private void checagemTransacao(){
		if(reconsideracao)
			checkTransacao(TRANSACAO_RECON);
		else
			checkTransacao(TRANSACAO);
	}
	
	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(
			ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public List<FichaAvaliacaoPrograma> getFichas() {
		return fichas;
	}

	public void setFichas(List<FichaAvaliacaoPrograma> fichas) {
		this.fichas = fichas;
	}

	public ConsultadorFichaAvaliacaoProgramaMBean getConsultador() {
		return consultador;
	}

	public void setConsultador(ConsultadorFichaAvaliacaoProgramaMBean consultador) {
		this.consultador = consultador;
	}

	public boolean isReconsideracao() {
		return reconsideracao;
	}
	
}
