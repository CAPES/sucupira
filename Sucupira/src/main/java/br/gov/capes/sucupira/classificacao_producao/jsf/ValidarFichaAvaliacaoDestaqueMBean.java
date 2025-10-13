package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaAvaliacaoDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaAvaliacaoDestaqueAreaDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorValidarFichaAvaliacaoDestaque;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class ValidarFichaAvaliacaoDestaqueMBean extends SucupiraMBean<FichaAvaliacaoDestaque> {
	
	private static final String LISTAGEM = "/classificacao_producao/validar_ficha_destaques/listaValidarFichaAvaliacaoDestaque";
	private static final String FORM = "/classificacao_producao/validar_ficha_destaques/formValidarFichaAvaliacaoDestaque";
	private static final String FORM_ITEM = "/classificacao_producao/validar_ficha_destaques/formAdicionarItemValidarFichaDestaque";
	private static final String FORM_QUESITO = "/classificacao_producao/validar_ficha_destaques/formAdicionarQuesitoValidarFichaDestaque";
	private static final String FORM_RESUMO = "/classificacao_producao/validar_ficha_destaques/formResumoValidarFichaDestaque";
	private static final String TRANSACAO = "sucupira_validarFichaAvaliacaoDestaque_gerenciar";
	
	@Inject
	private FichaAvaliacaoDestaqueDao fichaDestaqueDao;
	
	@Inject
	private FichaAvaliacaoDestaqueAreaDao dao;
	
	@EJB
	private ProcessadorValidarFichaAvaliacaoDestaque processador;
	
	private List<FichaAvaliacaoDestaqueAreaDto> fichas;
	
	private List<ItemFichaDestaque> novosItens;
	
	private List<QuesitoFichaDestaque> novosQuesitos;
	
	private AreaAvaliacao area;
	
	private QuesitoFichaDestaque quesito;
    
    private ItemFichaDestaque item;
	
	private boolean checkEvento;
	private boolean checkArea;
	private boolean checkIdFicha;
    
    private long filtroIdEvento;
    private long filtroIdArea;
    private long filtroIdFicha;
    
    private boolean alterarQuesito;
    private boolean alterarItem;
    
    private int tamanhoAtualItensExistentes;
    private int tamanhoAtualQuesitosExistentes;
    
    private String nomeNovoParecer;
    
	private void reset() {
		
		fichas = new ArrayList<FichaAvaliacaoDestaqueAreaDto>();
		obj = new FichaAvaliacaoDestaque();
		novosItens = new ArrayList<>();
		novosQuesitos = new ArrayList<>();
		item = new ItemFichaDestaque();
		quesito = new QuesitoFichaDestaque();
		
		area = new AreaAvaliacao();
		checkArea = true;
		
		filtroIdArea = 0;
		filtroIdFicha = 0;
		filtroIdEvento = 0;
		checkArea = true;
		checkEvento = false;
		checkIdFicha = false;
		
		alterarItem = false;
		alterarQuesito = false;
		
		if (getUsuarioLogado().getCoordenadorArea().getAreas().size() == 1)
			filtroIdArea = getUsuarioLogado().getCoordenadorArea().getAreas().get(0).getId();
		
	}
	
	private void resetFormularioNovoQuesito() {
		quesito = new QuesitoFichaDestaque();
    	item = new ItemFichaDestaque();
    	nomeNovoParecer = "";
    	quesito.setPareceres(new ArrayList<ParecerFichaDestaque>());
    	quesito.setItens(new ArrayList<ItemFichaDestaque>());
    	alterarQuesito = false;
    	alterarItem = false;
	}
	
	public String iniciarCadastro(FichaAvaliacaoDestaqueAreaDto dto) {
		checkTransacao(TRANSACAO);
    	reset();
    	
    	carregarDadosFicha(dto.getIdFicha());
    	area = getGenericDao().findByPrimaryKey(AreaAvaliacao.class, filtroIdArea);
    	
    	return redirect(FORM);
    }
	
	public String listar(){
		checkTransacao(TRANSACAO);
		
		reset();
    	
    	return consultar();
	}
	
	private void carregarDadosFicha(long idFicha) {
		obj = getGenericDao().findByPrimaryKey(FichaAvaliacaoDestaque.class, idFicha);
    	
		obj.setQuesitos(getGenericDao().findByField(QuesitoFichaDestaque.class, "fichaDestaque.id", obj.getId(), "ordem", "ASC"));
		obj.setPareceres(getGenericDao().findByField(ParecerFichaDestaque.class, "fichaDestaque.id", obj.getId(), "ordem", "ASC"));
    	for (QuesitoFichaDestaque q : obj.getQuesitos()) {
    		q.setItens(getGenericDao().findByField(ItemFichaDestaque.class, "quesito.id", q.getId(), "ordem", "ASC"));
    		q.setPareceres(getGenericDao().findByField(ParecerFichaDestaque.class, "quesitoDestaque.id", q.getId(), "ordem", "ASC"));
    	}
    	
    }
	
	public String finalizarNovosItens() {
		
		List<ItemFichaDestaque> listaAtualItens = new ArrayList<>();
		for (ItemFichaDestaque i : quesito.getItens()) {
			if (i.getId() > 0)
				listaAtualItens.add(i);
		}
		
		listaAtualItens.addAll(novosItens);
		
		quesito.setItens(listaAtualItens);
		
		return FORM;
	}
	
	public void removerItem(ItemFichaDestaque i) {
		int indice = -1;
    	QuesitoFichaDestaque quesito = null;
		for (QuesitoFichaDestaque q : obj.getQuesitos()) {
			if (q.getOrdem() == i.getQuesito().getOrdem())
				quesito = q;
		}
		
		if (quesito != null) {
			for (ItemFichaDestaque item : quesito.getItens()) {
				if (item.getOrdem() == i.getOrdem())
					indice = quesito.getItens().indexOf(item);
				
				if (item.getOrdem() > i.getOrdem())
					item.setOrdem(item.getOrdem()-1);
			}
			
			if (indice > -1)
				quesito.getItens().remove(indice);
		}
	}
	
	public void removerItemNovo(ItemFichaDestaque i) {
		int indice = -1;
    	
		for (ItemFichaDestaque item : novosItens) {
			if (item.getOrdem() == i.getOrdem())
				indice = novosItens.indexOf(item);
			
			if (item.getOrdem() > i.getOrdem())
				item.setOrdem(item.getOrdem()-1);
		}
		
		if (indice > -1)
			novosItens.remove(indice);
	}
	
	public void removerItemNovoQuesitoNovo(ItemFichaDestaque i) {
		int indice = -1;
    	
		for (ItemFichaDestaque item : quesito.getItens()) {
			if (item.getOrdem() == i.getOrdem())
				indice = quesito.getItens().indexOf(item);
			
			if (item.getOrdem() > i.getOrdem())
				item.setOrdem(item.getOrdem()-1);
		}
		
		if (indice > -1)
			quesito.getItens().remove(indice);

		addMensagemInformacao("Item excluído com sucesso");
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
	
	public void removerQuesitoNovo(QuesitoFichaDestaque q) {
		
		int indice = -1;
    	
		for (QuesitoFichaDestaque quesito : novosQuesitos) {
			if (quesito.getOrdem() == q.getOrdem())
				indice = novosQuesitos.indexOf(quesito);
			
			if (quesito.getOrdem() > q.getOrdem())
				quesito.setOrdem(quesito.getOrdem()-1);
		}
		
		if (indice > -1)
			novosQuesitos.remove(indice);
		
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
	
	public String preInserirItem(QuesitoFichaDestaque q) {
		
		quesito = q;
		item = new ItemFichaDestaque();
		
		novosItens = new ArrayList<ItemFichaDestaque>();
		
		for (ItemFichaDestaque i : quesito.getItens()) {
			if (i.getId() == 0)
				novosItens.add(i);
		}
		
		atualizaTamanhoAtualItensExistentes();
		
		return redirect(FORM_ITEM);
	}
	
	public String adicionarItem() {
		
		if (!validaItem())
			return null;
    	
    	if (!existeItem(item)) {
    		item.setQuesito(quesito);
    		
    		item.setOrdem(tamanhoAtualItensExistentes + novosItens.size() + 1);    		
    		novosItens.add(item);
    	}
    	
    	item = new ItemFichaDestaque();
    	alterarItem = false;
	
    	return null;
	}
	
	public String adicionarItemNovoQuesito() {
		
		if (!validaItem())
			return null;
    	
    	if (!existeItem(item) && !alterarItem) {
    		item.setQuesito(quesito);
			item.setOrdem(quesito.getItens().size()+1);
			quesito.getItens().add(item);
    	} else {
    		int index = (int) item.getOrdem()-1;
    		quesito.getItens().get(index).setTitulo(item.getTitulo());
    	}
    	
    	String msg = alterarItem ? "alterado" : "adicionado";
    	addMensagemInformacao("Item " + msg + " com sucesso");
    	
    	item = new ItemFichaDestaque();
    	alterarItem = false;
	
    	return null;
	}
	
	public boolean validaItem() {
    	erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(item.getTitulo() , "Título do item", erros);
		
		for (ItemFichaDestaque i : quesito.getItens()) {
			if (item.getOrdem() != i.getOrdem() && i.getTitulo().trim().equalsIgnoreCase(item.getTitulo().trim()))
				erros.addErro("Este item já foi incluído.");
		}
		
		if (erros.isEmpty()) {
			for (ItemFichaDestaque i : novosItens) {
				if (item.getOrdem() != i.getOrdem() && i.getTitulo().trim().equalsIgnoreCase(item.getTitulo().trim()))
					erros.addErro("Este item já foi incluído.");
			}
		}
		
		addMensagens(erros);
		
		return erros.isEmpty();		
    }
	
	public boolean validaQuesito() {
    	
    	erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(quesito.getNome(), "Título do quesito", erros);
		
		for (QuesitoFichaDestaque q : obj.getQuesitos()) {
			if (q.getOrdem() != quesito.getOrdem() && q.getNome().trim().equalsIgnoreCase(quesito.getNome().trim()))
				erros.addErro("Este quesito já foi incluído.");
		}
		
		if (erros.isEmpty()) {
			for (QuesitoFichaDestaque q : novosQuesitos) {
				if (q.getOrdem() != quesito.getOrdem() && q.getNome().trim().equalsIgnoreCase(quesito.getNome().trim()))
					erros.addErro("Este quesito já foi incluído.");
			}
		}
		
		if (quesito.getItens().size() < 1)
			erros.addErro("Informe pelo menos um item para o quesito");
		
		if (quesito.getPareceres().size() < 2)
			erros.addErro("Informe pelo menos dois pareceres para o quesito");
		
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
	
	private boolean existeItem(ItemFichaDestaque item){
		for(ItemFichaDestaque i : novosItens){
			if(i.getTitulo().equalsIgnoreCase(item.getTitulo()))
				return true;
		}
		
		return false;
	}
	
	private boolean existeQuesito(QuesitoFichaDestaque quesito){
		for(QuesitoFichaDestaque q : novosQuesitos){
			if(q.getNome().equalsIgnoreCase(quesito.getNome()))
				return true;
		}
		return false;
	}
	
	public void atualizarItem(ItemFichaDestaque i){
    	alterarItem = true;
		item = CloneUtil.clone(i);
	}
	
	public void atualizarQuesito(QuesitoFichaDestaque q){
    	alterarQuesito = true;
		quesito = CloneUtil.clone(q);
	}
	
	public void moverCimaQuesito() {
		
		int ordem = getParameterInt("ordemAtual");
		
		if(ordem <= tamanhoAtualQuesitosExistentes + 1)
			return;
		
		QuesitoFichaDestaque q1 = novosQuesitos.get(ordem-2-tamanhoAtualQuesitosExistentes);
		QuesitoFichaDestaque q2 = novosQuesitos.get(ordem-1-tamanhoAtualQuesitosExistentes);
		
		q1.setOrdem(ordem);
		q2.setOrdem(ordem-1);
		
		novosQuesitos.set(ordem-1-tamanhoAtualQuesitosExistentes, q1);
		novosQuesitos.set(ordem-2-tamanhoAtualQuesitosExistentes, q2);
		
    }
    
    public void moverBaixoQuesito() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
    	if(ordem == tamanhoAtualQuesitosExistentes + novosQuesitos.size())
			return;
		
		QuesitoFichaDestaque q1 = novosQuesitos.get(ordem-1-tamanhoAtualQuesitosExistentes);
		QuesitoFichaDestaque q2 = novosQuesitos.get(ordem-tamanhoAtualQuesitosExistentes);
		
		q1.setOrdem(ordem+1);
		q2.setOrdem(ordem);
		
		novosQuesitos.set(ordem-tamanhoAtualQuesitosExistentes, q1);
		novosQuesitos.set(ordem-1-tamanhoAtualQuesitosExistentes, q2);
    	
    }
    
    public void moverCimaItem() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
		if(ordem <= tamanhoAtualItensExistentes + 1)
			return;
		
		ItemFichaDestaque i1 = novosItens.get(ordem-2-tamanhoAtualItensExistentes);
		ItemFichaDestaque i2 = novosItens.get(ordem-1-tamanhoAtualItensExistentes);
		
		i1.setOrdem(ordem);
		i2.setOrdem(ordem-1);
		
		novosItens.set(ordem-1-tamanhoAtualItensExistentes, i1);
		novosItens.set(ordem-2-tamanhoAtualItensExistentes, i2);
    	
    }
    
    public void moverBaixoItem() {
    	
    	int ordem = getParameterInt("ordemAtual");
		
		if(ordem == tamanhoAtualItensExistentes + novosItens.size())
			return;
		
		ItemFichaDestaque i1 = novosItens.get(ordem-1-tamanhoAtualItensExistentes);
		ItemFichaDestaque i2 = novosItens.get(ordem-tamanhoAtualItensExistentes);
		
		i1.setOrdem(ordem+1);
		i2.setOrdem(ordem);
		
		novosItens.set(ordem-tamanhoAtualItensExistentes, i1);
		novosItens.set(ordem-1-tamanhoAtualItensExistentes, i2);
    	
    }
    
    public void moverCimaItemNovoQuesito() {
    	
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
    
    public void moverBaixoItemNovoQuesito() {
    	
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
	
	public String preInserirQuesito() {

		resetFormularioNovoQuesito();
		
		novosQuesitos = new ArrayList<QuesitoFichaDestaque>();
		
		for (QuesitoFichaDestaque q : obj.getQuesitos()) {
			if (q.getId() == 0)
				novosQuesitos.add(q);
		}
		
		atualizaTamanhoAtualQuesitosExistentes();
		
		return redirect(FORM_QUESITO);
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
    	
    	addMensagemInformacao("Parecer adicionado com sucesso");
    	
    	return null;
    }
	
	public String adicionarQuesito() {
		
		if (!validaQuesito())
    		return null;
    	
    	if (!existeQuesito(quesito) && !alterarQuesito) {
    		quesito.setOrdem(tamanhoAtualQuesitosExistentes + novosQuesitos.size() + 1);
    		quesito.setFichaDestaque(obj);
    		novosQuesitos.add(quesito);
    	} else {
    		for(QuesitoFichaDestaque q : novosQuesitos)
    			if(quesito.getOrdem() == q.getOrdem())
    				q.setNome(quesito.getNome());
    	}
    	
    	String msg = alterarQuesito ? "alterado" : "adicionado";
    	addMensagemInformacao("Quesito " + msg + " com sucesso");
    	
    	resetFormularioNovoQuesito();
    	
    	alterarQuesito = false;
    	return null;  
	}
	
	public String consultar() {
		
		if (!validaConsulta())
			return null;
		
		setPaginacao(new PaginacaoListagem(1));
        carregarDadosListagem();

        area = new AreaAvaliacao(filtroIdArea);
        
        if (ValidatorUtil.isEmpty(fichas))
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
        return LISTAGEM;
	}
	
	public String finalizarNovosQuesitos() {
		
		List<QuesitoFichaDestaque> listaAtualQuesitos = new ArrayList<QuesitoFichaDestaque>();
		for (QuesitoFichaDestaque q : obj.getQuesitos()) {
			if (q.getId() > 0)
				listaAtualQuesitos.add(q);
		}
		
		listaAtualQuesitos.addAll(novosQuesitos);
		
		obj.setQuesitos(listaAtualQuesitos);
		
		return redirect(FORM);
	}
	
	public void carregarDadosListagem() {
		
		fichas = new ArrayList<FichaAvaliacaoDestaqueAreaDto>();
		
		List<FichaAvaliacaoDestaque> fichasDestaque = fichaDestaqueDao.findGeral(	checkEvento ? filtroIdEvento : 0, 
																					0,
																					checkIdFicha ? filtroIdFicha : 0, 
																					true,
																					getPaginacao());
		
		if(ValidatorUtil.isEmpty(fichasDestaque))
			return;
		
		List<FichaAvaliacaoDestaqueArea> fichasArea = dao.findFichasAreaByFichasEIdArea(fichasDestaque, filtroIdArea);
		
		for (FichaAvaliacaoDestaque ficha : fichasDestaque) {
			
			FichaAvaliacaoDestaqueAreaDto dto = new FichaAvaliacaoDestaqueAreaDto();
			dto.setIdFicha(ficha.getId());
			dto.setNomeEvento(ficha.getEvento().getNome());
			dto.setNomeFicha(ficha.getNome());
			
			for (FichaAvaliacaoDestaqueArea fichaArea : fichasArea) {
				if (ficha.getId() == fichaArea.getFicha().getId()) {
					dto.setIdFichaArea(fichaArea.getId());
					break;
				}
			}
			
			fichas.add(dto);
			
		}
	}
	
	private boolean validaConsulta() {
        erros = new ListaMensagens();

        if (checkEvento && filtroIdEvento == 0)
        	erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Evento de indicação de destaques");
        
        if (filtroIdArea == 0)
        	erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Área de avaliação");
        
        if (checkEvento && filtroIdEvento == 0)
        	erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Título da ficha de avaliação");

        if (!erros.isEmpty())
            addMensagens(erros);

        return erros.isEmpty();
    }
	
	private void atualizaTamanhoAtualItensExistentes() {

		tamanhoAtualItensExistentes = 0;
		if (quesito != null && ValidatorUtil.isNotEmpty(quesito.getItens())) {
			for (ItemFichaDestaque i : quesito.getItens()) {
				if (i.getId() > 0)
					tamanhoAtualItensExistentes++;
			}
		}
	}
	
	private void atualizaTamanhoAtualQuesitosExistentes() {

		tamanhoAtualQuesitosExistentes = 0;
		if (ValidatorUtil.isNotEmpty(obj.getQuesitos())) {
			for (QuesitoFichaDestaque q : obj.getQuesitos()) {
				if (q.getId() > 0)
					tamanhoAtualQuesitosExistentes++;
			}
		}
	}
	
	public String voltarParaTelaEdicao(){
    	
		return redirect(FORM);
	}
	
	public String avancarParaResumo() {
		
		if (!validaFicha())
			return null;
		
		return FORM_RESUMO;
	}
	
	private boolean validaFicha() {
		
		erros = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(obj.getQuesitos()) || obj.getQuesitos().size() < 1)
			erros.addErro("Informe pelo menos um quesito para a ficha de avaliação.");
		else {
			for (QuesitoFichaDestaque q : obj.getQuesitos()) {
				if (ValidatorUtil.isEmpty(q.getItens()) || q.getItens().size() < 1)
					erros.addErro("Informe pelo menos um item para o quesito");
			}
		}
		
		
		
		addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	public String cadastrar() throws DAOException {
		
		processador.cadastrar(obj, area.getId());
		
		addMensagemInformacao(MensagensArquitetura.VALIDADA_COM_SUCESSO, "Ficha de avaliação de destaques");

		return consultar();
	}
	
	public Collection<SelectItem> getAllEventosIndicacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(EventoIndicacaoDestaque.class, "nome","ASC" ), "id", "nome");
	}
	
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
	}
	
	public Collection<SelectItem> getAllFichas() throws Exception {
		return toSelectItens(getGenericDao().findAll(FichaAvaliacaoDestaque.class, "nome","ASC" ), "id", "nome");
	}
	
	public String getDescricaoBotaoItem() {
		return alterarItem ? "Alterar item" : "Adicionar item";
	}
	
	public String getDescricaoBotaoQuesito() {
		return alterarQuesito ? "Alterar quesito" : "Adicionar quesito";
	}

	public boolean isCheckEvento() {
		return checkEvento;
	}

	public void setCheckEvento(boolean checkEvento) {
		this.checkEvento = checkEvento;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public long getFiltroIdEvento() {
		return filtroIdEvento;
	}

	public void setFiltroIdEvento(long filtroIdEvento) {
		this.filtroIdEvento = filtroIdEvento;
	}

	public long getFiltroIdArea() {
		return filtroIdArea;
	}

	public void setFiltroIdArea(long filtroIdArea) {
		this.filtroIdArea = filtroIdArea;
	}

	public long getFiltroIdFicha() {
		return filtroIdFicha;
	}

	public void setFiltroIdFicha(long filtroIdFicha) {
		this.filtroIdFicha = filtroIdFicha;
	}

	public List<FichaAvaliacaoDestaqueAreaDto> getFichas() {
		return fichas;
	}

	public void setFichas(List<FichaAvaliacaoDestaqueAreaDto> fichas) {
		this.fichas = fichas;
	}

	public boolean isCheckIdFicha() {
		return checkIdFicha;
	}

	public void setCheckIdFicha(boolean checkIdFicha) {
		this.checkIdFicha = checkIdFicha;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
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

	public List<ItemFichaDestaque> getNovosItens() {
		return novosItens;
	}

	public void setNovosItens(List<ItemFichaDestaque> novosItens) {
		this.novosItens = novosItens;
	}

	public List<QuesitoFichaDestaque> getNovosQuesitos() {
		return novosQuesitos;
	}

	public void setNovosQuesitos(List<QuesitoFichaDestaque> novosQuesitos) {
		this.novosQuesitos = novosQuesitos;
	}

	public int getTamanhoAtualItensExistentes() {
		return tamanhoAtualItensExistentes;
	}

	public void setTamanhoAtualItensExistentes(int tamanhoAtualItensExistentes) {
		this.tamanhoAtualItensExistentes = tamanhoAtualItensExistentes;
	}

	public int getTamanhoAtualQuesitosExistentes() {
		return tamanhoAtualQuesitosExistentes;
	}

	public void setTamanhoAtualQuesitosExistentes(int tamanhoAtualQuesitosExistentes) {
		this.tamanhoAtualQuesitosExistentes = tamanhoAtualQuesitosExistentes;
	}

	public String getNomeNovoParecer() {
		return nomeNovoParecer;
	}

	public void setNomeNovoParecer(String nomeNovoParecer) {
		this.nomeNovoParecer = nomeNovoParecer;
	}
	
	public boolean isDesativarComboAreas() {
		return getUsuarioLogado().getCoordenadorArea().getAreas().size() <= 1; 
	}
	
	public String getTituloBarraPareceres() {
		if (obj.getEvento().getTipoEvento().isEventoIndicacaoEgresso())
			return "Pareceres para o egresso";
		else 
			return "Pareceres para a(o) produção/trabalho de conclusão";
	}
	
}
