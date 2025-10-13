package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.sucupira.coletaonline.dao.ConteudoMetadadoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocumentoMetadadoDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioDinamicoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.DocumentoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioDinamico;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioDinamico;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorConteudoMetadado;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por realizar as operações em Conteúdo Metadado dentro de uma lista de
 * Detalhe Metadado do Programa
 * 
 * @author Bernardo Souza
 *
 */
@Named("conteudoMetadadoMBean")
@ConversationScoped
public class ConteudoMetadadoMBean extends ColetaOnlineMBean<ConteudoMetadado> {
	
	/** Transação usada nas operações do bean */
	private static final String TRANSACAO = "coletaOnline.propostaPrograma.gerenciar";
	
	public final static String FORM = "/coleta_online/proposta/formPropostaPrograma";
	
	/** Responsável pelo controle da persistência de dados referente ao Conteúdo de Metadados */
	@EJB
	private ProcessadorConteudoMetadado processadorConteudoMetadado;
	
	/** Indica uma lista de Metadados de Programa */
	private List<MetadadosPrograma> listaMetadadosPrograma;
	
	/** Lista de documentos anexados */
	private List<DocumentoMetadado> documentos;
	
	private UploadedFile anexo;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Representa os Metadados de Programa ativos */
	private MetadadosPrograma metadadosAtivo;
	
	/** Filtro do ano */
	private int ano;
	
	private long periodo;
	
	private boolean isExibirConsultaPorAno;
	
	private boolean isProgramaAtivo;
	
	private Evento evento;
	
	private FormularioMetadadoPrograma formulario;
	
	/**
	 * Contrutor padrão
	 */
	public ConteudoMetadadoMBean(){
		ano = CalendarUtil.getAnoAtual();
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset() {
		obj = new ConteudoMetadado();
		ano = 0;
		periodo = 0;
		isExibirConsultaPorAno = false;
		evento = new Evento();
		listaMetadadosPrograma = new ArrayList<MetadadosPrograma>();
		formulario = new FormularioMetadadoPrograma();
	}
	
	public String entrarPreenchimentoProposta(){
		checkTransacao(TRANSACAO);
		reset();
		return redirect(FORM);
	}
	
	/**
	 * Responsável por iniciar o cadastro de um coordenador de programa
	 * 
	 * @return
	 */
	public String preencherConteudoMetadado() {
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		setIsProgramaAtivo();
		if(ano == 0 && periodo == 0){
			reset();
			documentos = getDao(DocumentoMetadadoDao.class).getDocumentosById(getProgramaAtual().getId(), null);
						
			return redirect(FORM);
		}
			
		
		metadadosAtivo = null;
		listaMetadadosPrograma = new ArrayList<MetadadosPrograma>();
		
		formulario = getDao(FormularioMetadadoProgramaDao.class).findProjetadoColetaOnline(ano, periodo, getProgramaAtual().getModalidade().getId(), 
				ProgramaUtil.isProgramaEmAssociacao(getProgramaAtual()), getProgramaAtual().isProgramaFormacao());
		
		documentos = getDao(DocumentoMetadadoDao.class).getDocumentosById(getProgramaAtual().getId(), periodo > 0 ? periodo : null);
		
		if(ValidatorUtil.isNotEmpty(formulario) && ValidatorUtil.isNotEmpty(formulario.getMetadados())) {
			
			listaMetadadosPrograma = formulario.getMetadados();
			
			List<DetalheMetadadoPrograma> listaDetalhes = new ArrayList<DetalheMetadadoPrograma>();
			if(!formulario.isAvancado()) {
				for (MetadadosPrograma m : formulario.getMetadados()) {
					listaDetalhes.addAll(m.getDetalhesMetadadoPrograma());
				}
			}else {
				for (MetadadosPrograma m : formulario.getMetadados()) {
					m.setItens(getDao(FormularioDinamicoProgramaDao.class).findItensComValores(m.getId(), getProgramaAtual().getId()));
				}
			}
			if(ValidatorUtil.isNotEmpty(listaDetalhes)) {
				//Pega todas as respostas do programa dadas aos detalhes dos quesitos.
				List<ConteudoMetadado> conteudosAtivos = getDao(ConteudoMetadadoDao.class).findAllAtivosByDetalhesProgProjetado(listaDetalhes, getProgramaAtual().getId());
				ConteudoMetadado conteudoAtivo = null;
				
				for (MetadadosPrograma m : listaMetadadosPrograma) {
					for (DetalheMetadadoPrograma d : m.getDetalhesMetadadoPrograma()) {
						conteudoAtivo = findConteudoByDetalhe(conteudosAtivos, d);
						
						if(conteudoAtivo == null) {
							d.setConteudoMetadadoAtual(new ConteudoMetadado());
							d.getConteudoMetadadoAtual().setDetalheMetadado(d);
							d.getConteudoMetadadoAtual().setPrograma(getProgramaAtual());
						} else {
							if(conteudoAtivo.getVlConteudoMetadado().equals(" "))
								conteudoAtivo.setVlConteudoMetadado("");
							d.setConteudoMetadadoAtual(conteudoAtivo);
							
							//Controla a variável do combo de acordo com a resposta cadastrada
							d.setInRespostaSim(!("Não.").equalsIgnoreCase(conteudoAtivo.getVlConteudoMetadado()));
						}
					}
				}
			}
			
			setMetadadosAtivo(1);
		}
		
		return redirect(FORM);
	}
	
	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}
	
	public String anexarDocumento() throws IOException, DAOException, SQLException, ServicoDocumentosException, NegocioException{
		
		if (!arquivoMBean.validateDocumento(anexo))
			return null;
		
		Arquivo arquivoAnexo = new Arquivo(anexo);
		DocumentoMetadado doc = new DocumentoMetadado();
		doc.setArquivo(arquivoAnexo);
		doc.setDhCadastro(new Date());
		doc.setPrograma(getProgramaAtual());
		doc.setPeriodoAvaliacao(periodo > 0 ? periodo : null); 
		
		try {
			processadorConteudoMetadado.anexarDocumento(doc);
			documentos.add(doc);
			anexo = null;
		} catch (DAOException e) {
			anexo = null;
			addMensagemErro(e.getMessage());
		}
		
		return null;
	}
	
	public String removerAnexo(long idDocumentoMetadados){
		DocumentoMetadado docRem = null;
		for (DocumentoMetadado doc : documentos){
			if (doc.getId() == idDocumentoMetadados){
				docRem = doc;
				break;
			}
		}
		try {
			processadorConteudoMetadado.removerAnexo(docRem);
			documentos.remove(docRem);
		} catch (DAOException e) {
			addMensagemErro(e.getMessage());
		}
		
		return null;
	}
	
	/**
	 * Método responsável por recuperar o conteúdo de Metadado do Programa
	 * 
	 * @param conteudos
	 * @param d
	 * @return
	 */
	private ConteudoMetadado findConteudoByDetalhe(List<ConteudoMetadado> conteudos, DetalheMetadadoPrograma d) {
		for (ConteudoMetadado c : conteudos) {
			if(c.getDetalheMetadado() != null && c.getDetalheMetadado().getId() == d.getId()){
				if(c.getVlConteudoMetadado().equals(" "))
					c.setVlConteudoMetadado("");
				return c;
			}
				
		}
		
		return null;
	}
	
	public List<SelectItem> getComboPeriodo(){
		return toSelectItens(getDao(CalendarioEventoDao.class).findPeriodoAvaliacao(), "id", "label");		
	}

	/**
	 * Método responsável por retornar uma aba na página do formulário sem utilizar o botão do navegador
	 * 
	 * @return
	 */
	public String voltar() {		
		
		if(utilizouBotaoVoltarNavegador()) {
			addMensagemErro("Você utilizou o botão voltar do navegador. Por favor, reinicie os procedimentos.");
			return cancelar();
		}
		
		if(metadadosAtivo == null || metadadosAtivo.getNrOrdemApresentacao() == 1)
			return null;
		
		setMetadadosAtivo(metadadosAtivo.getNrOrdemApresentacao() - 1);
		
		return FORM;
	}
	
	/**
	 * Método responsável por avançar uma aba na página do formulário sem utilizar o botão do navegador
	 * 
	 * @return
	 * @throws Exception
	 */
	public String avancar() throws Exception {
		
		if(utilizouBotaoVoltarNavegador()) {
			addMensagemErro("Você utilizou o botão voltar do navegador. Por favor, reinicie os procedimentos.");
			return cancelar();
		}		
		
		for(DetalheMetadadoPrograma d :metadadosAtivo.getDetalhesMetadadoPrograma()){
			if(d.isInHabilitaConteudo() && !d.isInRespostaSim()){
				d.getConteudoMetadadoAtual().setVlConteudoMetadado("Não.");
			}
		}
		
		validarCadastro();
		
		if(formulario.isAvancado()) {
			preparaValor(metadadosAtivo.getItens());
			processadorConteudoMetadado.cadastrarAlterar(metadadosAtivo.getItens());
		}else
			processadorConteudoMetadado.cadastrarAlterar(metadadosAtivo.getDetalhesMetadadoPrograma(), getProgramaAtual());
		
		if(isBotaoCadastrar()) {
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Proposta de Programa relacionado ao ano de " + getAno());			
			return cancelar();
		}
		setMetadadosAtivo(metadadosAtivo.getNrOrdemApresentacao() + 1);
		
		return FORM;
	}
	
	private void preparaValor(List<ItemFormularioDinamico> itens) {
		for (ItemFormularioDinamico item : itens) {
			if(!ValidatorUtil.isEmpty(item.getValor()) || !ValidatorUtil.isEmpty(item.getValorData())) {
				ValorItemFormularioDinamico valor = item.getValorItem();
				valor.setItem(item);
				valor.setEvento(formulario.getEvento());
				valor.setPrograma(getProgramaAtual());
				valor.setTextoValor(item.getValor());
				if(valor.getId() == 0) {
					valor.setDataCadastro(new Date());
				}
				item.setValorItem(valor);
				
				if((item.getTipoDado().isAutocomplete()) && item.getIdValor() > 0 ) {			
					valor.setValor(String.valueOf(item.getValor()));
					valor.setIdValorClasse(item.getIdValor());
				}
				if(item.getTipoDado().isCombo() && item.getIdValor() > 0) {
					valor.setValor(String.valueOf(item.getValor()));
					valor.setIdValorClasse(item.getIdValor());
					valor.setListaValorItem(item.getListaValor());				
					ListaValorItemFormulario listaValorItemFormulario = new ListaValorItemFormulario();
					listaValorItemFormulario.setId(item.getIdValor());				
					valor.setListaItem(listaValorItemFormulario);
				}
				if(item.getTipoDado().isData()) {
					if(item.getValorData() !=null){
						SimpleDateFormat out = new SimpleDateFormat("dd/MM/yyyy");
						valor.setValor(out.format(item.getValorData()));
					}else
						valor.setValor("");
				}
			}			
		}
	}
	
	private boolean utilizouBotaoVoltarNavegador() {
		Long ordemApresentacao = getParameterLong("ordemApresentacao");
		if(ordemApresentacao.longValue() != metadadosAtivo.getNrOrdemApresentacao()) {
			return true;
		}
		return false;		
	}
	
	/**
	 * Realiza a validação dos dados informados na proposta
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	private void validarCadastro() throws NegocioException {
		processadorConteudoMetadado.validaMetadadosPrograma(metadadosAtivo);
	}

	/** 
	 * Seta o quesito a ser mostrado atualmente na view
	 * 
	 * @param ordem
	 */
	private void setMetadadosAtivo(long ordem) {
		if(metadadosAtivo != null && metadadosAtivo.getNrOrdemApresentacao() == ordem)
			return;
		
		metadadosAtivo = null;
		
		if(ValidatorUtil.isNotEmpty(listaMetadadosPrograma)) {
			for (MetadadosPrograma m : listaMetadadosPrograma) {
				if(m.getNrOrdemApresentacao() == ordem) {
					metadadosAtivo = m;
					for (DetalheMetadadoPrograma detMeta : metadadosAtivo.getDetalhesMetadadoPrograma()) {
						ConteudoMetadado c = detMeta.getConteudoMetadadoAtual();
						if(c.getVlConteudoMetadado() == null || c.getVlConteudoMetadado().equals(" "))
							c.setVlConteudoMetadado("");
					}
					break;
				}
			}
			
			//Garantir que um metadados ficará sempre ativo
			if(metadadosAtivo == null )
				metadadosAtivo = listaMetadadosPrograma.get(0);
		}
	}

	@Override
	public String cancelar() {
		reset();
		
		return super.cancelar();
	}
	
	/**
	 * Verifica de acordo com o id de um {@link MetadadosPrograma} se a aba ativa no momento é a 
	 * desse item
	 * 
	 * @param idMetadados
	 * @return
	 */
	public boolean isAbaAtiva(int idMetadados) {
		if(metadadosAtivo == null)
			return false;
		return idMetadados == metadadosAtivo.getId();
	}
	
	/**
	 * Verifica se deve ser mostrado o botão voltar no formulário
	 * 
	 * @return
	 */
	public boolean isMostraBotaoVoltar() {
		return metadadosAtivo != null && metadadosAtivo.getNrOrdemApresentacao() > 1 &&  listaMetadadosPrograma.size() > 1;
	}
	
	/**
	 * Verifica se o item e do tipo condicional
	 * 
	 * @param item
	 * @return
	 */
	public boolean isMostrarItemCondicional(ItemFormularioDinamico item) {
		if (item == null)
			return false;	
		
		if(ValidatorUtil.isEmpty(item.getIdItemCondicional()) || ValidatorUtil.isEmpty(item.getValorItemCondicional()))
			return true;
		
		if(ValidatorUtil.isNotEmpty(item.getIdItemCondicional())) {
			for (MetadadosPrograma metadado : formulario.getMetadados()) {
				for(ItemFormularioDinamico i : metadado.getItens()) {
					if(item.getIdItemCondicional() == i.getId()) {
						try {
							Long valor = Long.parseLong(item.getValorItemCondicional());
							return valor == i.getIdValor();
						} catch (Exception e) {
							if(item.getValorItemCondicional().equals(i.getValor()))
								return true;						
							return false;
						}
					}
				}
			}
		}
		
		return false;
	}
	public boolean isOrigemItemCondicional(ItemFormularioDinamico item) {
		
		for (MetadadosPrograma metadado : formulario.getMetadados()) {
			for(ItemFormularioDinamico i : metadado.getItens()) {
				if(!ValidatorUtil.isEmpty(i.getIdItemCondicional()) || !ValidatorUtil.isEmpty(i.getValorItemCondicional())) {
					if(!ValidatorUtil.isEmpty(i.getIdItemCondicional()) && i.getIdItemCondicional().longValue()== item.getId()) {
						return true;
					}
				}
			}
		}
		return false;
	}
	/**
	 * Responsável por manipular o combo de inRespostaSim com o textArea
	 * 
	 * @param e
	 */
	public void changeComboInRespostaSim(AjaxBehaviorEvent e){
		Integer index_metadado = getParameterInt("index_metadado");
		
		if(index_metadado != null){
			if(metadadosAtivo.getDetalhesMetadadoPrograma().get(index_metadado).isInHabilitaConteudo()){
				if(metadadosAtivo.getDetalhesMetadadoPrograma().get(index_metadado).isInRespostaSim()){
					if(metadadosAtivo.getDetalhesMetadadoPrograma().get(index_metadado).getConteudoMetadadoAtual().getVlConteudoMetadado() == null ||
							metadadosAtivo.getDetalhesMetadadoPrograma().get(index_metadado).getConteudoMetadadoAtual().getVlConteudoMetadado().equals("Não."))
						metadadosAtivo.getDetalhesMetadadoPrograma().get(index_metadado).getConteudoMetadadoAtual().setVlConteudoMetadado("");
				}
			}
		}
	}
	
	/**
	 * Verifica se o botão de cadastro deve ser mostrado no lugar do de avanço
	 * 
	 * @return
	 */
	public boolean isBotaoCadastrar() {
		return metadadosAtivo != null && metadadosAtivo.getNrOrdemApresentacao() == listaMetadadosPrograma.size();
	}
	
	public boolean isExibirAnexos() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITA_DOCUMENTO_PROPOSTA)
				&& !isExibirConsultaPorAno;
	}
	
	public List<SelectItem> getPeriodosAvaliacao() {
		return toSelectItens(getDao(CalendarioEventoDao.class).findPeriodosAvaliacaoAnosBaseCalendario(), "id", "label");		
	}
	
	public List<SelectItem> getAnosFormulario() {
		return toSelectItens(getDao(FormularioMetadadoProgramaDao.class).getAnosFormulario());		
	}
	
	public void alterarValoresConsulta() {
		periodo = 0;
		listaMetadadosPrograma = new ArrayList<MetadadosPrograma>();
		formulario = new FormularioMetadadoPrograma();
		documentos = new ArrayList<DocumentoMetadado>();
	}
	
	public void alterarValoresConsultaPeriodo() {
		isExibirConsultaPorAno = false;
		setExibirConsultaPorAno(false);
		ano = 0;
		listaMetadadosPrograma = new ArrayList<MetadadosPrograma>();
		formulario = new FormularioMetadadoPrograma();
		documentos = new ArrayList<DocumentoMetadado>();
	}

	public List<MetadadosPrograma> getListaMetadadosPrograma() {
		return listaMetadadosPrograma;
	}

	public void setListaMetadadosPrograma(List<MetadadosPrograma> listaMetadadosPrograma) {
		this.listaMetadadosPrograma = listaMetadadosPrograma;
	}

	public MetadadosPrograma getMetadadosAtivo() {
		return metadadosAtivo;
	}

	public void setMetadadosAtivo(MetadadosPrograma metadadosAtivo) {
		this.metadadosAtivo = metadadosAtivo;
	}

	@Override
	public String preAlterar() throws Exception {
		return null;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public List<DocumentoMetadado> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<DocumentoMetadado> documentos) {
		this.documentos = documentos;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

	public Evento getEvento() {
		return evento;
	}

	public void setEvento(Evento evento) {
		this.evento = evento;
	}

	public FormularioMetadadoPrograma getFormulario() {
		return formulario;
	}

	public void setFormulario(FormularioMetadadoPrograma formulario) {
		this.formulario = formulario;
	}

	public boolean isExibirConsultaPorAno() {
		return isExibirConsultaPorAno;
	}

	public void setExibirConsultaPorAno(boolean isExibirConsultaPorAno) {
		this.isExibirConsultaPorAno = isExibirConsultaPorAno;
	}

	public long getPeriodo() {
		return periodo;
	}

	public void setPeriodo(long periodo) {
		this.periodo = periodo;
	}
	
	

}
