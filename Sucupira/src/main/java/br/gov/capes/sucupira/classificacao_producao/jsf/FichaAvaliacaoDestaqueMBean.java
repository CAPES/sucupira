package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.AgendaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorFichaAvaliacaoDestaque;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class FichaAvaliacaoDestaqueMBean extends SucupiraMBean<FichaAvaliacaoDestaque> {

	private static final String FORM_FICHA_AVALIACAO = "/classificacao_producao/ficha_avaliacao_destaque/formFichaAvaliacaoDestaque";
	private static final String FORM_QUESITOS = "/classificacao_producao/ficha_avaliacao_destaque/formQuesitoFichaDestaque";
	private static final String FORM_PARECER_FICHA = "/classificacao_producao/ficha_avaliacao_destaque/formParecerFichaDestaque";
	private static final String FORM_RESUMO = "/classificacao_producao/ficha_avaliacao_destaque/formResumoFichaDestaque";
    private static final String LISTAGEM = "/classificacao_producao/ficha_avaliacao_destaque/listaFichaAvaliacaoDestaque";
    private final static String TRANSACAO = "sucupira_manterFichaAvaliacaoDestaque_gerenciar";
    
	@Inject
	private ArquivoMBean arquivoMBean;
	
	@Inject
	private EventoIndicacaoDestaqueDao eventoDestaqueDao;
	
	@Inject
	private FichaAvaliacaoDestaqueDao dao;
	
	@EJB
	private ProcessadorFichaAvaliacaoDestaque processador;
    		
    private UploadedFile anexo;
    
    private EventoIndicacaoDestaque evento;
    
    private QuesitoFichaDestaque quesito;
    
    private ItemFichaDestaque item;
    
    private String nomeNovoParecer;
    
    private boolean alterarQuesito;
    private boolean alterarItem;
    
    private boolean checkEvento;
    private boolean checkTipoEvento;
    
    private long filtroIdEvento;
    private long filtroIdTipoEvento;
    
    private List<FichaAvaliacaoDestaque> fichas;
    
    private FichaAvaliacaoDestaque copiaFichaBanco;
    
    // mapas que guardam os ids das fichas e se os botões de alterar e remover delas estarão desabilitados na listagem
    private Map<Long, Boolean> mapaDesabilitarRemover;
    private Map<Long, Boolean> mapaDesabilitarAlterar;
    private Map<Long, Boolean> mapaDesabilitarInativar;
        
    public void reset() {
    	obj = new FichaAvaliacaoDestaque();
    	obj.setQuesitos(new ArrayList<QuesitoFichaDestaque>());
    	obj.setPareceres(new ArrayList<ParecerFichaDestaque>());
    	evento = new EventoIndicacaoDestaque();
    	copiaFichaBanco = new FichaAvaliacaoDestaque();
    	
    	resetFormularios();
    }
    
    public void resetConsulta() {
    	checkEvento = false;
    	checkTipoEvento = false;
    	filtroIdEvento = 0;
    	filtroIdTipoEvento = 0;
    	
    	fichas = new ArrayList<>();
    }
    
    public void resetFormularios() {
    	quesito = new QuesitoFichaDestaque();
    	item = new ItemFichaDestaque();
    	nomeNovoParecer = "";
    	quesito.setPareceres(new ArrayList<ParecerFichaDestaque>());
    	quesito.setItens(new ArrayList<ItemFichaDestaque>());
    	alterarQuesito = false;
    	alterarItem = false;
    }
    
    public String listar(){
		checkTransacao(TRANSACAO);
    	
    	return consultar();
	}
    
    public String consultar() {
    	checkTransacao(TRANSACAO);
    	
    	ListaMensagens lista = new ListaMensagens();
    	
    	if (checkEvento && filtroIdEvento <= 0)
    		lista.addErro("Evento de indicação de destaques: Campo selecionado deve ser de preenchimento obrigatório.");
    	
    	if (checkTipoEvento && filtroIdTipoEvento <= 0)
    		lista.addErro("Tipo de evento: Campo selecionado deve ser de preenchimento obrigatório.");
    		
    	if(!lista.isEmpty()){
			addMensagens(lista);
			return LISTAGEM;
		}
    	
    	setPaginacao(new PaginacaoListagem(1));
    	
    	carregarDadosListagem();
    	
    	if (ValidatorUtil.isEmpty(fichas))
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
    	else
    		carregarMapasDesabilitarBotoes();
    	
    	return redirect(LISTAGEM);
    }
    
    public void carregarDadosListagem() {
    	fichas = dao.findGeral(	checkEvento ? filtroIdEvento : 0, 
    							checkTipoEvento ? filtroIdTipoEvento : 0,
								0,
								false,
    							getPaginacao());
    }
    
    private void carregarMapasDesabilitarBotoes() {
    	List<Long> idsEventos = new ArrayList<>();
    	List<Long> idsFichas = new ArrayList<>();
    	mapaDesabilitarAlterar = new HashMap<Long, Boolean>();
    	mapaDesabilitarRemover = new HashMap<Long, Boolean>();
    	mapaDesabilitarInativar = new HashMap<Long, Boolean>();
    	
    	for (FichaAvaliacaoDestaque f : fichas) {
    		idsEventos.add(f.getEvento().getId());
    		idsFichas.add(f.getId());
    	}
    	
    	List<AgendaAvaliacaoDestaque> agendas = getGenericDao().findByField(AgendaAvaliacaoDestaque.class, "evento.id", idsEventos);
    	List<FichaAvaliacaoDestaqueArea> fichasArea = getGenericDao().findByField(FichaAvaliacaoDestaqueArea.class, "ficha.id", idsFichas);
    	
    	for (FichaAvaliacaoDestaque f : fichas) {
    		mapaDesabilitarAlterar.put(f.getId(), false);
    		mapaDesabilitarRemover.put(f.getId(), false);
    		mapaDesabilitarInativar.put(f.getId(), false);
    		
    		for (AgendaAvaliacaoDestaque agenda : agendas) {
    			if (agenda.getEvento().getId() == f.getEvento().getId()) {
    				mapaDesabilitarAlterar.put(f.getId(), true);
    				mapaDesabilitarRemover.put(f.getId(), true);
    			}
    		}
    		
    		for (FichaAvaliacaoDestaqueArea fichaArea : fichasArea) {
    			if (fichaArea.getFicha().getId() == f.getId()) {
    				mapaDesabilitarAlterar.put(f.getId(), true);
    				mapaDesabilitarRemover.put(f.getId(), true);
    				mapaDesabilitarInativar.put(f.getId(), true);
    			}    				
    		}
    	}
    	
    }
    
    public String iniciarCadastro() {
		checkTransacao(TRANSACAO);
    	reset();
    	iniciarOperacao();
    	return redirect(FORM_FICHA_AVALIACAO);
    }
    
    public String copiarFicha(FichaAvaliacaoDestaque ficha) throws ServicoDocumentosException {
    	checkTransacao(TRANSACAO);
    	reset();
    	
    	carregarDadosFicha(ficha);
    	zerarIdentificadoresDeDadosDoObj();
    	
    	return redirect(FORM_FICHA_AVALIACAO);
    }
    
    private void carregarDadosFicha(FichaAvaliacaoDestaque ficha) throws ServicoDocumentosException {
    	obj = getGenericDao().findByPrimaryKey(ficha);
    	
    	if (obj.getIdDocumento() != null && obj.getIdDocumento() > 0)
    		obj.setArquivo(arquivoMBean.getArquivo(obj.getIdDocumento()));
    	    	
    	obj.setQuesitos(getGenericDao().findByField(QuesitoFichaDestaque.class, "fichaDestaque.id", ficha.getId(), "ordem", "ASC"));
    	obj.setPareceres(getGenericDao().findByField(ParecerFichaDestaque.class, "fichaDestaque.id", ficha.getId(), "ordem", "ASC"));
    	for (QuesitoFichaDestaque q : obj.getQuesitos()) {
    		q.setItens(getGenericDao().findByField(ItemFichaDestaque.class, "quesito.id", q.getId(), "ordem", "ASC"));
    		q.setPareceres(getGenericDao().findByField(ParecerFichaDestaque.class, "quesitoDestaque.id", q.getId(), "ordem", "ASC"));
    	}
    }
    
    private void zerarIdentificadoresDeDadosDoObj() {
    	obj.setId(0);
    	
    	for (QuesitoFichaDestaque q : obj.getQuesitos()) {
    		q.setId(0);
    		q.setFichaDestaque(obj);
    		for (ItemFichaDestaque item : q.getItens()) {
    			item.setId(0);
    			item.setQuesito(q);
    		}
    		for (ParecerFichaDestaque parecer : q.getPareceres()) {
    			parecer.setId(0);
    			parecer.setQuesitoDestaque(q);
    		}
    	}
    	
    	for (ParecerFichaDestaque parecer : obj.getPareceres()) {
			parecer.setId(0);
			parecer.setFichaDestaque(obj);
		}
    }
    
    public String preAlterar(FichaAvaliacaoDestaque ficha) throws ServicoDocumentosException {
    	
    	reset();
    	carregarDadosFicha(ficha);
    	
    	copiaFichaBanco.setPareceres((List<ParecerFichaDestaque>) CloneUtil.clone(obj.getPareceres()));
    	copiaFichaBanco.setQuesitos((List<QuesitoFichaDestaque>) CloneUtil.clone(obj.getQuesitos()));
    	for (QuesitoFichaDestaque quesitoBanco : copiaFichaBanco.getQuesitos()) {
    		for (QuesitoFichaDestaque quesito : obj.getQuesitos()) {
    			if (quesito.getId() == quesitoBanco.getId()) {
    				quesitoBanco.setItens((List<ItemFichaDestaque>) CloneUtil.clone(quesito.getItens()));
    				quesitoBanco.setPareceres((List<ParecerFichaDestaque>) CloneUtil.clone(quesito.getPareceres()));
    			}
    		}
    	}
    	
    	evento = obj.getEvento();
    	    	
    	return redirect(FORM_FICHA_AVALIACAO);
    }
    
    public String ativarInativar(FichaAvaliacaoDestaque ficha) throws DAOException, NegocioException {
    	
    	processador.ativarInativar(ficha);
    	
    	addMensagemInformacao(ficha.isAtivo() ? MensagensArquitetura.DESATIVADO_COM_SUCESSO : MensagensArquitetura.ATIVADO_COM_SUCESSO, "Ficha de avaliação");
    	
    	return consultar();
    }
    
    public String remover(FichaAvaliacaoDestaque ficha) throws DAOException {
    	checkTransacao(TRANSACAO);
		processador.remover(ficha);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Ficha de avaliação");
		return consultar();
    }
    
    public String cadastrar() throws DAOException {
		checkTransacao(TRANSACAO);
    	
    	processador.cadastrar(obj, copiaFichaBanco);
		
    	addMensagemInformacao( 	obj.getId() == 0 ? MensagensArquitetura.CADASTRADO_COM_SUCESSO : MensagensArquitetura.ALTERADO_COM_SUCESSO, 
    							"Ficha de avaliação de destaques");
    	    		
    	finalizarOperacao();
    	
    	return consultar();
    }
    
    public String avancarParaQuesitos() {
    	
    	if (!validaAbaFichaAvaliacao())
    		return null;
    	
    	resetFormularios();
    	
    	return FORM_QUESITOS;
    }
    
	public String avancarParaPareceresFicha() {
	    	
    	if (!validaAbaQuesito())
    		return null;
    	
    	resetFormularios();
    	
    	return FORM_PARECER_FICHA;
    }

	public String avancarParaResumo() {
		
		if (!validaAbaPareceresFicha())
			return null;
		
		resetFormularios();		

		obj.setEvento(getGenericDao().findByPrimaryKey(EventoIndicacaoDestaque.class, evento.getId()));
		
		return FORM_RESUMO;
	}
    
    public String voltarParaFichaAvaliacao(){
    	resetFormularios();
		return redirect(FORM_FICHA_AVALIACAO);
	}
    
    public String voltarParaQuesitos(){
    	resetFormularios();
		return redirect(FORM_QUESITOS);
	}
    
    public String voltarParaPareceresFicha(){
    	resetFormularios();
		return redirect(FORM_PARECER_FICHA);
	}
    
    public boolean validaItem() {
    	erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(item.getTitulo() , "Título do item", erros);
		
		for (ItemFichaDestaque i : quesito.getItens()) {
			if (item.getOrdem() != i.getOrdem() && i.getTitulo().equalsIgnoreCase(item.getTitulo()))
				erros.addErro("Este item já foi incluído.");
		}
		
		addMensagens(erros);
		
		return erros.isEmpty();		
    }
    
    public boolean validaParecerQuesito() {
    	
    	erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(nomeNovoParecer, "Parecer", erros);
		
		for (ParecerFichaDestaque parecer : quesito.getPareceres()) {
			if (parecer.getDescricao().equalsIgnoreCase(nomeNovoParecer))
				erros.addErro("Este parecer já foi incluído.");
		}
		
		addMensagens(erros);
		
		return erros.isEmpty();	
    }
    
    public boolean validaQuesito() {
    	
    	erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(quesito.getNome(), "Título do quesito", erros);
		
		for (QuesitoFichaDestaque q : obj.getQuesitos()) {
			if (q.getOrdem() != quesito.getOrdem() && q.getNome().equalsIgnoreCase(quesito.getNome()))
				erros.addErro("Este quesito já foi incluído.");
		}
		
		if (quesito.getItens().size() < 1)
			erros.addErro("Informe pelo menos um item para o quesito");
		
		if (quesito.getPareceres().size() < 2)
			erros.addErro("Informe pelo menos dois pareceres para o quesito");
		
		addMensagens(erros);
		
		return erros.isEmpty();	
    }
    
    public boolean validaParecerFicha() {
    	
    	erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(nomeNovoParecer, "Parecer", erros);
		
		for (ParecerFichaDestaque parecer : obj.getPareceres()) {
			if (parecer.getDescricao().equalsIgnoreCase(nomeNovoParecer))
				erros.addErro("Este parecer já foi incluído.");
		}
		
		addMensagens(erros);
		
		return erros.isEmpty();	
    }
    
    public String adicionarItem() {
    	
    	if (!validaItem())
    		return null;
    	
    	if (!existeItem(item)) {
    		item.setOrdem(quesito.getItens().size()+1);    		
    		item.setQuesito(quesito);
    		quesito.getItens().add(item);
    	}
    	
    	item = new ItemFichaDestaque();
    	alterarItem = false;
    	
    	return null;
    }
    
    public String adicionarQuesito() {

    	if (!validaQuesito())
    		return null;
    	
    	if (!existeQuesito(quesito)) {
    		quesito.setOrdem(obj.getQuesitos().size()+1);
    		quesito.setFichaDestaque(obj);
    		obj.getQuesitos().add(quesito);
    	}
    	
    	resetFormularios();
    	
    	alterarQuesito = false;
    	return null;    	
    }
    
    public String adicionarParecerQuesito() {
    	
    	if (!validaParecerQuesito())
    		return null;
    	
    	ParecerFichaDestaque parecer = new ParecerFichaDestaque();
    	parecer.setDescricao(nomeNovoParecer);
    	parecer.setQuesitoDestaque(quesito);
    	parecer.setOrdem(quesito.getPareceres().size()+1);
    	
    	quesito.getPareceres().add(parecer);
    	nomeNovoParecer = "";
    	
    	return null;
    }
    
    public String adicionarParecerFicha() {
    	
    	if (!validaParecerFicha())
    		return null;
    	
    	ParecerFichaDestaque parecer = new ParecerFichaDestaque();
    	parecer.setDescricao(nomeNovoParecer);
    	parecer.setFichaDestaque(obj);
    	parecer.setOrdem(obj.getPareceres().size()+1);
    	
    	obj.getPareceres().add(parecer);
    	nomeNovoParecer = "";
    	
    	return null;
    }
    
    public void atualizarQuesito(QuesitoFichaDestaque q){
    	alterarQuesito = true;
		quesito = q;
	}
    
    public void atualizarItem(ItemFichaDestaque i){
    	alterarItem = true;
		item = i;
	}
    
    public void removerItem(ItemFichaDestaque i) {
    	int indice = -1;
    	
		for (ItemFichaDestaque item : quesito.getItens()) {
			if (item.getOrdem() == i.getOrdem())
				indice = quesito.getItens().indexOf(item);
			
			if (item.getOrdem() > i.getOrdem())
				item.setOrdem(item.getOrdem()-1);
		}
		
		if (indice > -1)
			quesito.getItens().remove(indice);
    	
    }
    
    public void removerQuesito(QuesitoFichaDestaque q) {
    	
    	int indice = -1;
    	
		for (QuesitoFichaDestaque quesito : obj.getQuesitos()) {
			if (quesito.getOrdem() == q.getOrdem())
				indice = obj.getQuesitos().indexOf(quesito);
			
			if (quesito.getOrdem() > q.getOrdem())
				quesito.setOrdem(quesito.getOrdem()-1);
		}
		
		if (indice > -1)
			obj.getQuesitos().remove(indice);
    	
    }
    
    public void removerParecerQuesito(ParecerFichaDestaque p) {
    	
    	int indice = -1;
    	
		for (ParecerFichaDestaque parecer : quesito.getPareceres()) {
			if (parecer.getOrdem() == p.getOrdem())
				indice = quesito.getPareceres().indexOf(parecer);
			
			if (parecer.getOrdem() > p.getOrdem())
				parecer.setOrdem(parecer.getOrdem()-1);
		}
		
		if (indice > -1)
			quesito.getPareceres().remove(indice);
    	
    }
    
    public void removerParecerFicha(ParecerFichaDestaque p) {
    	
    	int indice = -1;
    	
		for (ParecerFichaDestaque parecer : obj.getPareceres()) {
			if (parecer.getOrdem() == p.getOrdem())
				indice = obj.getPareceres().indexOf(parecer);
			
			if (parecer.getOrdem() > p.getOrdem())
				parecer.setOrdem(parecer.getOrdem()-1);
		}
		
		if (indice > -1)
			obj.getPareceres().remove(indice);
    	
    }
    
    public void moverCimaQuesito() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
		if(ordem == 1)
			return;
		
		QuesitoFichaDestaque q1 = obj.getQuesitos().get(ordem-2);
		QuesitoFichaDestaque q2 = obj.getQuesitos().get(ordem-1);
		
		q1.setOrdem(ordem);
		q2.setOrdem(ordem-1);
		
		obj.getQuesitos().set(ordem-1, q1);
		obj.getQuesitos().set(ordem-2, q2);
    	
    }
    
    public void moverBaixoQuesito() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
		if(ordem == obj.getQuesitos().size())
			return;
		
		QuesitoFichaDestaque q1 = obj.getQuesitos().get(ordem-1);
		QuesitoFichaDestaque q2 = obj.getQuesitos().get(ordem);
		
		q1.setOrdem(ordem+1);
		q2.setOrdem(ordem);
		
		obj.getQuesitos().set(ordem, q1);
		obj.getQuesitos().set(ordem-1, q2);
    	
    }
    
    public void moverCimaItem() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
		if(ordem == 1)
			return;
		
		ItemFichaDestaque i1 = quesito.getItens().get(ordem-2);
		ItemFichaDestaque i2 = quesito.getItens().get(ordem-1);
		
		i1.setOrdem(ordem);
		i2.setOrdem(ordem-1);
		
		quesito.getItens().set(ordem-1, i1);
		quesito.getItens().set(ordem-2, i2);
    	
    }
    
    public void moverBaixoItem() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
		if(ordem == quesito.getItens().size())
			return;
		
		ItemFichaDestaque i1 = quesito.getItens().get(ordem-1);
		ItemFichaDestaque i2 = quesito.getItens().get(ordem);
		
		i1.setOrdem(ordem+1);
		i2.setOrdem(ordem);
		
		quesito.getItens().set(ordem, i1);
		quesito.getItens().set(ordem-1, i2);
    	
    }
    
    public void moverCimaParecerQuesito() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
		if(ordem == 1)
			return;
		
		ParecerFichaDestaque p1 = quesito.getPareceres().get(ordem-2);
		ParecerFichaDestaque p2 = quesito.getPareceres().get(ordem-1);
				
		p1.setOrdem(ordem);
		p2.setOrdem(ordem-1);
		
		quesito.getPareceres().set(ordem-1, p1);
		quesito.getPareceres().set(ordem-2, p2);
    	
    }
    
    public void moverBaixoParecerQuesito() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
		if(ordem == quesito.getPareceres().size())
			return;
		
		ParecerFichaDestaque p1 = quesito.getPareceres().get(ordem-1);
		ParecerFichaDestaque p2 = quesito.getPareceres().get(ordem);
		
		p1.setOrdem(ordem+1);
		p2.setOrdem(ordem);
		
		quesito.getPareceres().set(ordem, p1);
		quesito.getPareceres().set(ordem-1, p2);
    	
    }
    
    public void moverCimaParecerFicha() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
		if(ordem == 1)
			return;
		
		ParecerFichaDestaque p1 = obj.getPareceres().get(ordem-2);
		ParecerFichaDestaque p2 = obj.getPareceres().get(ordem-1);
				
		p1.setOrdem(ordem);
		p2.setOrdem(ordem-1);
		
		obj.getPareceres().set(ordem-1, p1);
		obj.getPareceres().set(ordem-2, p2);
    	
    }
    
    public void moverBaixoParecerFicha() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
		if(ordem == quesito.getPareceres().size())
			return;
		
		ParecerFichaDestaque p1 = obj.getPareceres().get(ordem-1);
		ParecerFichaDestaque p2 = obj.getPareceres().get(ordem);
		
		p1.setOrdem(ordem+1);
		p2.setOrdem(ordem);
		
		obj.getPareceres().set(ordem, p1);
		obj.getPareceres().set(ordem-1, p2);
    	
    }
    
    private boolean existeQuesito(QuesitoFichaDestaque quesito){
		for(QuesitoFichaDestaque q : obj.getQuesitos()){
			if(q.getNome().equalsIgnoreCase(quesito.getNome()))
				return true;
		}
		return false;
	}

	private boolean existeItem(ItemFichaDestaque item){
		for(ItemFichaDestaque i : quesito.getItens()){
			if(i.getTitulo().equalsIgnoreCase(item.getTitulo()))
				return true;
		}
		return false;
	}
        
    private boolean validaAbaFichaAvaliacao() {
    	ListaMensagens lista = new ListaMensagens();
    	
    	ValidatorUtil.validateRequired(obj.getNome(), "Título da ficha", lista);
    	ValidatorUtil.validateRequired(evento, "Evento de indicação de destaques", lista);
    	ValidatorUtil.validateRequired(obj.isPermiteInclusaoQuesito(), "Permitir inclusão de novos quesitos pelo coordenador de área", lista);
    	
    	if (ValidatorUtil.isNotEmpty(obj.getNome()) && existeFichaMesmoNome())
    		lista.addErro("Já existe uma ficha de avaliação de destaque com o nome informado.");
    	
    	addMensagens(lista);
		
		return lista.isEmpty();
    }
    
    private boolean validaAbaQuesito() {
    	
    	ListaMensagens lista = new ListaMensagens();
    	
    	if (obj.getQuesitos().size() < 1)
    		lista.addErro("Informe pelo menos um quesito para a ficha de avaliação.");
    	
    	for (QuesitoFichaDestaque q : obj.getQuesitos()) {
    		List<String> nomes = new ArrayList<String>();
    		for (ParecerFichaDestaque p : q.getPareceres()) {
    			if (nomes.contains(p.getDescricao()))
    				lista.addErro("Não é possível adicionar mais de um parecer com o mesmo nome no quesito '" + q.getNome() + "'");
    			else
    				nomes.add(p.getDescricao());
    		}
    	}
    	
    	addMensagens(lista);
		
		return lista.isEmpty();
    }
    
    private boolean validaAbaPareceresFicha() {
    	ListaMensagens lista = new ListaMensagens();
    	
    	if (obj.getPareceres().size() < 2)
    		lista.addErro("Informe pelo menos dois pareceres para a ficha de avaliação.");
    	
		List<String> nomes = new ArrayList<String>();
		for (ParecerFichaDestaque p : obj.getPareceres()) {
			if (nomes.contains(p.getDescricao()))
				lista.addErro("Não é possível adicionar mais de um parecer com o mesmo nome na ficha.");
			else
				nomes.add(p.getDescricao());
		}
    	
    	addMensagens(lista);
		
		return lista.isEmpty();
    }
        
    private boolean existeFichaMesmoNome() {
    	return dao.existeFichaComNome(obj.getId(), obj.getNome());
    }
        
    private boolean validateDocumento() throws DAOException, SQLException, ServicoDocumentosException, IOException {
		
		ListaMensagens lista = new ListaMensagens();
		
		if(anexo == null){
			lista.addErro("Será necessário informar um documento");
		
		}else{
			//Limite é de 10 Megas
			if(anexo.getSize() > 10485760)
				lista.addErro("Não é possível anexar um arquivo cujo tamanho seja superior a 10MB");
			
			String formato = anexo.getName().substring(anexo.getName().lastIndexOf('.'));
			if (!formato.equalsIgnoreCase(".doc") && !formato.equalsIgnoreCase(".docx") && !formato.equalsIgnoreCase(".odt") && !formato.equalsIgnoreCase(".pdf"))
				lista.addErro("Não é possível anexar este arquivo. Extensão inválida.");
			

		}
			
		addMensagens(lista);
		
		return lista.isEmpty();
	}
    
    public String adicionarAnexo() throws Exception {
		
		if(!validateDocumento())
			return null;
		
		obj.setIdDocumento(null);
		obj.setArquivo(new Arquivo(anexo));
		
		return FORM_FICHA_AVALIACAO;
	}

    public void removerDocumento() {
		obj.setIdDocumento(null);
		obj.setArquivo(null);
	}
    
	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}
    
	public Collection<SelectItem> getEventosIndicacaoSemFicha() throws Exception {
		List<EventoIndicacaoDestaque> eventos = new ArrayList<EventoIndicacaoDestaque>();
		
		if (obj.getId() > 0 && obj.getEvento().getId() > 0)
			eventos.add(evento);
		
		eventos.addAll(eventoDestaqueDao.findEventosDestaquesSemFichaAtiva());
		
		return toSelectItens(eventos, "id", "nome");
	}
	
	public Collection<SelectItem> getAllEventosIndicacao() throws Exception {
		return toSelectItens(eventoDestaqueDao.findAll(EventoIndicacaoDestaque.class, "nome","ASC" ), "id", "nome");
	}
	
	public Collection<SelectItem> getAllTiposEventoIndicacao() throws Exception {
		return toSelectItens(eventoDestaqueDao.findAll(TipoEventoIndicacaoDestaque.class, "nome","ASC" ), "id", "nome");
	}

	public QuesitoFichaDestaque getQuesito() {
		return quesito;
	}

	public void setQuesito(QuesitoFichaDestaque quesito) {
		this.quesito = quesito;
	}

	public ItemFichaDestaque getItem() {
		return item;
	}

	public void setItem(ItemFichaDestaque item) {
		this.item = item;
	}

	public String getNomeNovoParecer() {
		return nomeNovoParecer;
	}

	public void setNomeNovoParecer(String nomeNovoParecer) {
		this.nomeNovoParecer = nomeNovoParecer;
	}

	public boolean isAlterarQuesito() {
		return alterarQuesito;
	}

	public void setAlterarQuesito(boolean alterarQuesito) {
		this.alterarQuesito = alterarQuesito;
	}

	public boolean isAlterarItem() {
		return alterarItem;
	}

	public void setAlterarItem(boolean alterarItem) {
		this.alterarItem = alterarItem;
	}
	
	public String getTituloBarraPareceres() {
		if (obj.getEvento().getTipoEvento().isEventoIndicacaoEgresso())
			return "Pareceres para o egresso";
		else 
			return "Pareceres para a(o) produção/trabalho de conclusão";
	}

	public boolean isCheckEvento() {
		return checkEvento;
	}

	public void setCheckEvento(boolean checkEvento) {
		this.checkEvento = checkEvento;
	}

	public boolean isCheckTipoEvento() {
		return checkTipoEvento;
	}

	public void setCheckTipoEvento(boolean checkTipoEvento) {
		this.checkTipoEvento = checkTipoEvento;
	}

	public long getFiltroIdEvento() {
		return filtroIdEvento;
	}

	public void setFiltroIdEvento(long filtroIdEvento) {
		this.filtroIdEvento = filtroIdEvento;
	}

	public long getFiltroIdTipoEvento() {
		return filtroIdTipoEvento;
	}

	public void setFiltroIdTipoEvento(long filtroIdTipoEvento) {
		this.filtroIdTipoEvento = filtroIdTipoEvento;
	}

	public List<FichaAvaliacaoDestaque> getFichas() {
		return fichas;
	}

	public void setFichas(List<FichaAvaliacaoDestaque> fichas) {
		this.fichas = fichas;
	}
	
	public EventoIndicacaoDestaque getEvento() {
		return evento;
	}

	public void setEvento(EventoIndicacaoDestaque evento) {
		this.evento = evento;
	}

	public boolean isPermiteAlterar(FichaAvaliacaoDestaque f) {
		
		if (mapaDesabilitarAlterar == null || !mapaDesabilitarAlterar.containsKey(f.getId()))
			return false;
		
		return !mapaDesabilitarAlterar.get(f.getId());
	}
	
	public boolean isPermiteDesativar(FichaAvaliacaoDestaque f) {
		
		if (mapaDesabilitarInativar == null || !mapaDesabilitarInativar.containsKey(f.getId()))
			return false;
		
		return !mapaDesabilitarInativar.get(f.getId());
	}
	
	public boolean isPermiteRemover(FichaAvaliacaoDestaque f) {
		
		if (mapaDesabilitarRemover == null || !mapaDesabilitarRemover.containsKey(f.getId()))
			return false;
		
		return !mapaDesabilitarRemover.get(f.getId());
	}

	public Map<Long, Boolean> getMapaDesabilitarRemover() {
		return mapaDesabilitarRemover;
	}

	public void setMapaDesabilitarRemover(Map<Long, Boolean> mapaDesabilitarRemover) {
		this.mapaDesabilitarRemover = mapaDesabilitarRemover;
	}

	public Map<Long, Boolean> getMapaDesabilitarAlterar() {
		return mapaDesabilitarAlterar;
	}

	public void setMapaDesabilitarAlterar(Map<Long, Boolean> mapaDesabilitarAlterar) {
		this.mapaDesabilitarAlterar = mapaDesabilitarAlterar;
	}

	public Map<Long, Boolean> getMapaDesabilitarInativar() {
		return mapaDesabilitarInativar;
	}

	public void setMapaDesabilitarInativar(Map<Long, Boolean> mapaDesabilitarInativar) {
		this.mapaDesabilitarInativar = mapaDesabilitarInativar;
	}
	
}
