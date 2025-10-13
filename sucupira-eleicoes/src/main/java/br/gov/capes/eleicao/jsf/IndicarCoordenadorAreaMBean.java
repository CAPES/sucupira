package br.gov.capes.eleicao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.eleicao.dao.AreaAvaliacaoDao;
import br.gov.capes.eleicao.dao.EventoIndicacaoDao;
import br.gov.capes.eleicao.dao.IndicarCoordenadorAreaDao;
import br.gov.capes.eleicao.dao.PessoaElegivelDao;
import br.gov.capes.eleicao.dao.PessoaEleitorDao;
import br.gov.capes.eleicao.dominio.DadosPessoaElegivel;
import br.gov.capes.eleicao.dominio.Elegivel;
import br.gov.capes.eleicao.dominio.Eleitor;
import br.gov.capes.eleicao.dominio.EventoIndicacao;
import br.gov.capes.eleicao.dominio.Indicacao;
import br.gov.capes.eleicao.negocio.ProcessadorIndicarCoordenadorArea;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve a indicação de coordenador de área.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@ConversationScoped
public class IndicarCoordenadorAreaMBean extends SucupiraMBean<Indicacao>{
	
	private final static String TRANSACAO = "eleicoes_indicarCoordenadorArea_gerenciar";
	
	public final static String CADASTRAR = "/eleicao/indicarCoordenadorArea/formIndicarCoordenadorArea";
	
	public final static String LISTAGEM = "/eleicao/indicarCoordenadorArea/listaIndicarCoordenadorArea";
	
	public final static String VIEW = "/eleicao/indicarCoordenadorArea/viewIndicarCoordenadorArea";
	
	@EJB
	private ProcessadorIndicarCoordenadorArea processador;
	
	private Eleitor pessoaEleitor;
	
	private Elegivel pessoaElegivel;
	
	private List<Indicacao> indicacoes;
	
	private List<Indicacao> indicacoesRemovidas;
	
	private List<EventoIndicacao> eventos;
	
	private EventoIndicacao eventoSelecionado;
	
	private AreaAvaliacao areaSelecionada;
	
	private Programa programaSelecionado;
	
	private boolean habilitaAreaAvaliacao;
	
	/**
	 * Construtor padrão.
	 */
	public IndicarCoordenadorAreaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		eventoSelecionado = new EventoIndicacao();
		
		pessoaEleitor = new Eleitor();
		
		inicializaPessoaElegivel();
		
		eventos = new ArrayList<EventoIndicacao>();
		indicacoes = new ArrayList<Indicacao>();
		indicacoesRemovidas = new ArrayList<Indicacao>();
		
		habilitaAreaAvaliacao = false;
		areaSelecionada = new AreaAvaliacao();
		programaSelecionado = new Programa();
	}
	
	private void inicializaPessoaElegivel(){
		pessoaElegivel = new Elegivel();
		pessoaElegivel.inicializaDados();
		pessoaElegivel.setDados(new DadosPessoaElegivel());
	}
	
	/**
	 * Responsável por redirecionar para a listagem de eventos de indicação de coordenador de área.
	 * 
	 * @return
	 * @throws Exception 
	 * @throws DAOException 
	 */
	public String iniciar() throws DAOException, Exception{
		//checkTransacao(TRANSACAO);
		
		reset();
		
		iniciarOperacao();
		
		
		if(ValidatorUtil.isEmpty(getUsuarioLogado().getCoordenador()) && !getInfoUsuario().getAcesso().isAssociacaoSociedadeCientifica()){
			addMensagemErro("O usuário não é coordenador de nenhum programa vigente.");
			return null;
		}
		
		if (getAreasAvaliacao().size() == 0){
			addMensagemErro("A indicação de coordenador de área deve ser realizada pela instituição coordenadora do programa em forma associativa.");
			return null;
		}
		
		eventos = getDao(EventoIndicacaoDao.class).findByIdEleitor(getUsuarioLogado().getId());
		
		if(ValidatorUtil.isEmpty(eventos)){
			addMensagemErro("Não existe nenhum evento vigente em que o usuário esteja vinculado.");
			return null;
		}
		
		
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Recupera os dados do evento de indicação selecionado.
	 * 
	 * @param evento
	 */
	private void recuperarDadosEventoSelecionado(EventoIndicacao evento){
		eventoSelecionado = getGenericDao().findByPrimaryKey(evento);
	}
	
	/**
	 * Recupera os dados das indicações do eleitor em um evento de indicação.
	 * 
	 * @param evento
	 * @throws DAOException 
	 */
	private void recuperarDadosIndicacao(EventoIndicacao evento, Eleitor pessoaEleitor) throws DAOException{
		
		if (programaSelecionado != null && programaSelecionado.getId() > 0 && isModuloCoordenadorPrograma()){
			
			areaSelecionada = programaSelecionado.getAreaConhecimento().getAreaAvaliacao();

			indicacoes = getGenericDao().findByFields(Indicacao.class, new String[]{"eventoIndicacao.id", "eleitor.id","area.id", "programa.id", "ativo"}, 
					new Object[]{evento.getId(), pessoaEleitor.getId(), areaSelecionada.getId(), programaSelecionado.getId(),true});
			
		} else {
			
			List<Indicacao> lista = getGenericDao().findByFields(Indicacao.class, new String[]{"eventoIndicacao.id", "eleitor.id","area.id", "ativo"}, 
					new Object[]{evento.getId(), pessoaEleitor.getId(), areaSelecionada.getId(), true});
			
			indicacoes = new ArrayList<>();
			
			for (Indicacao i : lista){
				if (i.getPrograma() == null || i.getPrograma().getId() == 0)
					indicacoes.add(i);
			}
				
			
		}
			
		
		if(ValidatorUtil.isNotEmpty(indicacoes)){
			List<Long> idsDocentes = new ArrayList<Long>();
			for(Indicacao i : indicacoes)
				idsDocentes.add(i.getDocenteElegivel().getId());
			
			Map<Long, Elegivel> mapaElegiveis = getDao(PessoaElegivelDao.class).findByEventoDocentes(eventoSelecionado.getId(), idsDocentes);
			
			for(Indicacao i : indicacoes)
				i.setElegivel(mapaElegiveis.get(i.getElegivel().getId()));
		}
	}
	
	/**
	 * Responsável por visualizar os dados de um evento de indicação.
	 * 
	 * @param idEvento
	 * @return
	 * @throws DAOException 
	 */
	public String visualizar(EventoIndicacao evento) throws DAOException{
		recuperarDadosEventoSelecionado(evento);
		pessoaEleitor = getDao(PessoaEleitorDao.class).findByEventoPessoa(evento.getId(), getUsuarioLogado().getPessoaFisica().getId());
		if (isAssociacaoOuSociedadeCientifica() && !isModuloCoordenadorPrograma())
			areaSelecionada = getGenericDao().findByPrimaryKey(areaSelecionada);
		else {
			programaSelecionado = getGenericDao().findByPrimaryKey(programaSelecionado);
			areaSelecionada = programaSelecionado.getAreaConhecimento().getAreaAvaliacao();
		}
		
		recuperarDadosIndicacao(evento, pessoaEleitor);
		return redirect(VIEW);
	}
	
	/**
	 * Responsável por selecionar um evento de indicação de coordenador de área.
	 * 
	 * @param evento
	 * @return
	 * @throws DAOException 
	 */
	public String preIndicar(EventoIndicacao evento) throws DAOException{
		recuperarDadosEventoSelecionado(evento);
		
		habilitaAreaAvaliacao = false;
		
		pessoaEleitor = getDao(PessoaEleitorDao.class).findByEventoPessoa(evento.getId(), getUsuarioLogado().getPessoaFisica().getId());
		
		if (isAssociacaoOuSociedadeCientifica() && !isModuloCoordenadorPrograma())
			areaSelecionada = getGenericDao().findByPrimaryKey(areaSelecionada);
		else {
			programaSelecionado = getGenericDao().findByPrimaryKey(programaSelecionado);
			areaSelecionada = programaSelecionado.getAreaConhecimento().getAreaAvaliacao();
		}
		
		recuperarDadosIndicacao(evento, pessoaEleitor);
		
		return redirect(CADASTRAR);
	}
	
	/**
	 * Responsável por realizar a indicação de uma pessoa.
	 */
	public void adicionarIndicacao(){
		erros = new ListaMensagens();
		int qtdMesmoPrograma = 0;
		
		if(ValidatorUtil.isEmpty(pessoaEleitor.getEventoIndicacao().getId()) || ValidatorUtil.isEmpty(pessoaElegivel.getDados().getDocente().getId())){
			erros.addErro("Selecione o docente na lista!");
			addMensagens(erros);
			return;
		}
		pessoaElegivel = getDao(PessoaElegivelDao.class).findByEventoDocente(pessoaEleitor.getEventoIndicacao().getId(), pessoaElegivel.getDados().getDocente().getId());

		if(isModuloCoordenadorPrograma() && programaSelecionado.getId() == pessoaElegivel.getDados().getPrograma().getId())
			qtdMesmoPrograma++;

		ValidatorUtil.validateRequired(pessoaElegivel.getDados().getDocente(), "Nome do Indicado", erros);
		ValidatorUtil.validateRequired(areaSelecionada, "Área de Avaliação", erros);

		if(indicacoes.size() == pessoaEleitor.getGrupo().getQtdMaxIndicacoes()){
			erros.addErro("Não é possível adicionar mais docentes.");
		}

		for(Indicacao i : indicacoes){
			if(i.getElegivel().getDados().getIdentificador().equals(pessoaElegivel.getDados().getIdentificador())){
				erros.addErro("Esta pessoa já foi adicionada anteriormente.");
			}

			if(isModuloCoordenadorPrograma() && getUsuarioLogado().getPrograma().getId() == i.getElegivel().getDados().getPrograma().getId())
				qtdMesmoPrograma++;
		}

		if(isModuloCoordenadorPrograma() && pessoaEleitor.getGrupo().getQtdMaxDocenteMesmoPrograma() < qtdMesmoPrograma)
			erros.addErro("O limite de indicados do mesmo programa foi excedido.");

		if(!erros.isEmpty()){
			addMensagens(erros);
			return;
		}else{
			//Indicacao indicacao = getDao(IndicarCoordenadorAreaDao.class).findByEventoEleitor(eventoSelecionado.getId(), pessoaEleitor.getId(), pessoaElegivel.getId());

			//if(ValidatorUtil.isEmpty(indicacao)){
				Indicacao indicacao = new Indicacao();
				indicacao.setEventoIndicacao(eventoSelecionado);
				indicacao.setEleitor(pessoaEleitor);
				indicacao.setElegivel(getDao(PessoaElegivelDao.class).findByEventoDocente(eventoSelecionado.getId(), pessoaElegivel.getDados().getDocente().getId()));
				indicacao.setDocenteElegivel(pessoaElegivel.getDados().getDocente());				
				if (isAssociacaoOuSociedadeCientifica() && !isModuloCoordenadorPrograma())
					indicacao.setPrograma(null);
				else{
					indicacao.setPrograma(getGenericDao().findByPrimaryKey(programaSelecionado));
					areaSelecionada = programaSelecionado.getAreaConhecimento().getAreaAvaliacao();
				}
				indicacao.setArea(areaSelecionada);
			//}

			indicacoes.add(indicacao);

			inicializaPessoaElegivel();
		}
	}
	
	/**
	 * Responsável por remover uma indicação.
	 * 
	 * @param indicacao
	 */
	public void removerIndicacao(Indicacao indicacao){
		int j = 0;
		for(Indicacao ind : indicacoes){
			if(indicacao.getElegivel().getDados().getDocente().equals(ind.getElegivel().getDados().getDocente())){
				indicacoes.remove(j);
				indicacoesRemovidas.add(ind);
				break;
			}
			j++;
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	public boolean validate(){
		erros = new ListaMensagens();
		
		if((indicacoes.size() < pessoaEleitor.getGrupo().getQtdMinIndicacoes() && indicacoes.size() > pessoaEleitor.getGrupo().getQtdMaxIndicacoes()))
			erros.addErro("Deverão ser indicados no mínimo " + pessoaEleitor.getGrupo().getQtdMinIndicacoes() + " e no máximo " + pessoaEleitor.getGrupo().getQtdMaxIndicacoes() + " docentes.");
		
		else if(indicacoes.size() > pessoaEleitor.getGrupo().getQtdMaxIndicacoes())
			erros.addErro("Indique no máximo " + pessoaEleitor.getGrupo().getQtdMaxIndicacoes() + " docentes.");
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Responsável por realizar a indicação de coordenadores de área.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cadastrar() throws Exception{
		try {
//			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;
			
			processador.cadastrar(pessoaEleitor, indicacoes, indicacoesRemovidas);
			
			addMensagemInformacao("Indicação salva com sucesso.");
			
			finalizarOperacao();
			
			return iniciar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	private AreaAvaliacao getAreaAvaliacao(){
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		if(isAssociacaoOuSociedadeCientifica() && !isModuloCoordenadorPrograma())
			areas = getDao(AreaAvaliacaoDao.class).findAreasBySociedade(getUsuarioLogado().getId());
		else
			areas = getDao(AreaAvaliacaoDao.class).findAreaCoordProgramaByIdPessoa(getUsuarioLogado().getPessoaFisica().getId());
		
		if(areas.size() == 1){
			habilitaAreaAvaliacao = false;
			return areas.get(0);
		}
		else{
			habilitaAreaAvaliacao = true;
			return new AreaAvaliacao();
		}
	}
	
	public List<SelectItem> pessoasElegiveis(String nome) throws Exception {
		return toSelectItens(getDao(PessoaElegivelDao.class).findByEventoNomePessoa(eventoSelecionado.getId(), nome), "dados.docente.id", "descricao") ;
	}
	
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException, Exception{
		if(isAssociacaoOuSociedadeCientifica() && !isModuloCoordenadorPrograma())
			return toSelectItens(getDao(AreaAvaliacaoDao.class).findAreasBySociedade(getUsuarioLogado().getId()), "id", "nome");
		else{
			return toSelectItens(getDao(AreaAvaliacaoDao.class).findAreaCoordProgramaByIdPessoa(getUsuarioLogado().getPessoaFisica().getId()), "id", "nome");
		}
	}
	
	public Collection<SelectItem> getProgramas(){
		
		return toSelectItens(getDao(IndicarCoordenadorAreaDao.class).findProgramasByIdPessoaCoordenador(getUsuarioLogado().getPessoaFisica().getId()), "id", "descricao");
		
	}
	
	public boolean isAssociacaoOuSociedadeCientifica(){
		return getDadosAcesso().isAssociacaoSociedadeCientifica();
	}
	
	public String getTextoExplicativoIndicacao(){
		return "Deverão ser indicados no mínimo " + pessoaEleitor.getGrupo().getQtdMinIndicacoes() + " e no máximo " + pessoaEleitor.getGrupo().getQtdMaxIndicacoes() + " docentes.";
	}
	
	public Elegivel getPessoaElegivel() {
		return pessoaElegivel;
	}

	public void setPessoaElegivel(Elegivel pessoaElegivel) {
		this.pessoaElegivel = pessoaElegivel;
	}

	public List<Indicacao> getIndicacoes() {
		return indicacoes;
	}

	public void setIndicacoes(List<Indicacao> indicacoes) {
		this.indicacoes = indicacoes;
	}

	public List<EventoIndicacao> getEventos() {
		return eventos;
	}

	public void setEventos(List<EventoIndicacao> eventos) {
		this.eventos = eventos;
	}

	public EventoIndicacao getEventoSelecionado() {
		return eventoSelecionado;
	}

	public void setEventoSelecionado(EventoIndicacao eventoSelecionado) {
		this.eventoSelecionado = eventoSelecionado;
	}

	public AreaAvaliacao getAreaSelecionada() {
		return areaSelecionada;
	}

	public void setAreaSelecionada(AreaAvaliacao areaSelecionada) {
		this.areaSelecionada = areaSelecionada;
	}

	public boolean isHabilitaAreaAvaliacao() {
		return habilitaAreaAvaliacao;
	}

	public Programa getProgramaSelecionado() {
		return programaSelecionado;
	}

	public void setProgramaSelecionado(Programa programaSelecionado) {
		this.programaSelecionado = programaSelecionado;
	}

	public void setHabilitaAreaAvaliacao(boolean habilitaAreaAvaliacao) {
		this.habilitaAreaAvaliacao = habilitaAreaAvaliacao;
	}
	
}