package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorSubDiligencia;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Bean responsável por centralizar as ações referentes ao Prazo Expirado
 * de Análise de Diligência
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class AnaliseDiligenciaPrazoExpiradoMBean extends
		AbstractDiligenciaMBean implements ConsultadorDiligencia{

	private static final String FORM = "/avaliacao/diligencia/formAnaliseDiligenciaExpirada";
	
	private static final String TRANSACAO = "cursosNovos_diligenciaPrazoExpirado_analisar";
	
	/** Representa às validações de regra de negócio referentes a 
	 * sub diligência */
	@EJB
	private ProcessadorSubDiligencia processador;
	
	/** Representa às validações de regra de negócio referentes a Diligência de documento */
	@EJB
	private ProcessadorDiligenciaDocumento processadorDocumento;
	
	/** Representa às ações referentes à consulta de diligência */
	@Inject
	private ConsultadorDiligenciaMBean consultador;
	
	/** Representa a validação de dados de CPF e Senha */
	@Inject
	private ConfirmacaoCpfSenha confirmacao;
	
	/** Representa a sub diligência para análise */
	private SubDiligencia subDiligencia;
	
	/** Indica o tipo de sub diligência */
	private long tipoSubDiligencia;
	
	/** Indica o anexo do formulário*/
	private UploadedFile anexo;
	
	/** Indica o documento para anexo */
	private Arquivo documento;
	
	/**
	 * Construtor padrão
	 */
	public AnaliseDiligenciaPrazoExpiradoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os dados
	 */
	private void reset(){
		obj = null;
		subDiligencia = null;
		tipoSubDiligencia = 0;
		
		documento = null;
		anexo = null;
	}
	
	@Override
	public void setDiligencia(AbstractDiligencia abstractDiligencia)
			throws Exception {
		reset();
		setObj(abstractDiligencia);
		if(obj.getSubDiligencias() != null && !obj.getSubDiligencias().isEmpty()){
			
			for (SubDiligencia sub : obj.getSubDiligencias()){
				
				sub.setDocumentos(getGenericDao().findByField(DiligenciaDocumento.class, "subDiligencia.id", sub.getId()));
				sub.setHistorico(getGenericDao().findByField(SituacaoSubDiligencia.class, "subDiligencia.id", sub.getId(), "dataCadastro","DESC" ));
				sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
			}
		}
		
	}

	@Override
	public String iniciarConsulta() throws Exception {
		
		consultador.reset();
		consultador.setOperacao(false);
		consultador.setConsultador(this);
		consultador.setExibirAreaCombo(false);
		consultador.setBloquearArea(false);
		consultador.setCheckArea(false);
		consultador.setStatusDiligencia(Diligencia.EM_PROCESSO_DILIGENCIA);
		consultador.setCheckStatus(true);
		consultador.setDisabledStatus(true);

		consultador.setSituacoes(new ArrayList<Long>());
		consultador.getSituacoes().add(TipoSituacaoSubDiligencia.PRAZO_DE_RESPOSTA_EXPIRADO);
		
		return consultador.consultar();
	}

	@Override
	public String iniciarOperacaoDiligencia() throws Exception {
		reset();
		consultador.reset();
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Selecionar");
		consultador.setConsultador(this);
		consultador.setExibirAreaCombo(false);
		consultador.setBloquearArea(false);
		consultador.setCheckArea(false);
		consultador.setStatusDiligencia(Diligencia.EM_PROCESSO_DILIGENCIA);
		consultador.setCheckStatus(true);
		consultador.setDisabledStatus(true);

		consultador.setSituacoes(new ArrayList<Long>());
		consultador.getSituacoes().add(TipoSituacaoSubDiligencia.PRAZO_DE_RESPOSTA_EXPIRADO);
		
		return consultador.consultar();
	}

	@Override
	public String finalizarOperacaoDiligencia() throws Exception {
		iniciarOperacao();
		setTiposDiligencia();
		return redirect(FORM);
	}

	private void setTiposDiligencia() {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		if (ValidatorUtil.isNotEmpty(obj.getSubDiligencias())){
			
			for (SubDiligencia sub : obj.getSubDiligencias())
				itens.add(new SelectItem(sub.getId(), sub.getTipoSubDiligencia().getNome()));
			
		}
		setListaTiposSudDiligencia(itens);
	}
	
	/**
	 * Método responsável por selecionar uma sub diligência
	 * 
	 * @param e
	 * @throws ArqException
	 */
	public void selecionarSubDiligencia(ValueChangeEvent e) throws ArqException{
		
		long idSub = (long) e.getNewValue();
		
		if (idSub !=0) {
			for (SubDiligencia sub : obj.getSubDiligencias()){
				if (sub.getId() == idSub){
					subDiligencia = sub;
					documento = null;
					anexo = null;
					break;
				}
			}
		} else {
			documento = null;
			anexo = null;
			subDiligencia = null;
			obj.getDiligencia().setJustificativa(null);
		}
		
	}
	
	/**
	 * Método responsável verificar os campos não preenchidos
	 * 
	 * @return
	 */
	public boolean validar(){
		
		erros = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(subDiligencia))
			erros.addErro("É necessário selecionar uma diligência para continuar.");
		
		if (ValidatorUtil.isEmpty(tipoSubDiligencia))
			erros.addErro("É necessário selecionar um tipo de diligência para continuar.");
		
		
		ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(),"Parecer",erros);
		ValidatorUtil.validateMaxCaracteres(obj.getDiligencia().getJustificativa(), 4000, "Parecer",erros);
		
		confirmacao.validate(erros);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Método responsável por recusar uma diligência
	 * 
	 * @return
	 * @throws Exception
	 */
	public String recusar() throws Exception{
		
		checkTransacao(TRANSACAO);
		
		if (!validar())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		processador.analisarSubDiligenciaExpirada(subDiligencia, obj, documento, TipoSituacaoSubDiligencia.SOLICITACAO_RECUSADO_CAPES);
		
		addMensagemInformacao("Diligência Recusada com Sucesso!");
		
		obj.getDiligencia().setJustificativa(null);
		
		subDiligencia = null;
		documento = null;
		anexo = null;
		removerTipoDiligencia(tipoSubDiligencia);
		tipoSubDiligencia = 0;
		
		if (getTiposSubDiligencia().isEmpty()){
			return iniciarOperacaoDiligencia();
		}
		
		return FORM;
	}
	
	/**
	 * Método responsável por retornar uma diligência ao coordenador
	 * de proposta
	 * 
	 * @return
	 * @throws Exception
	 */
	public String retornarCoordProposta() throws Exception{
		
		checkTransacao(TRANSACAO);
		
		if (!validar())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		long tipoSituacao = 0;
		
		if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaDocumental())
			tipoSituacao = TipoSituacaoSubDiligencia.ENVIADA;
		else if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaVisita())
			tipoSituacao = TipoSituacaoSubDiligencia.AGUARDANDO_DEFINICAO_DATA_VISITA;
		
		processador.analisarSubDiligenciaExpirada(subDiligencia, obj, documento,tipoSituacao);
		
		addMensagemInformacao("Diligência Retornada ao Coordenador de Proposta com Sucesso!");
		
		obj.getDiligencia().setJustificativa(null);
		
		subDiligencia = null;
		documento = null;
		anexo = null;
		removerTipoDiligencia(tipoSubDiligencia);
		tipoSubDiligencia = 0;
		
		if (getTiposSubDiligencia().isEmpty()){
			return iniciarOperacaoDiligencia();
		}
		
		return FORM;
	}

	/**
	 * Método responsável por retornar diligência ao coordenador de área
	 * 
	 * @return
	 * @throws Exception
	 */
	public String retornarCoordArea() throws Exception{
		checkTransacao(TRANSACAO);
		
		if (!validar())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		processador.analisarSubDiligenciaExpirada(subDiligencia, obj, documento, TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA);

		addMensagemInformacao("Diligência Retornada ao Coordenador de Área com Sucesso!");
		
		obj.getDiligencia().setJustificativa(null);
		
		subDiligencia = null;
		documento = null;
		anexo = null;
		removerTipoDiligencia(tipoSubDiligencia);
		tipoSubDiligencia = 0;
		
		if (getTiposSubDiligencia().isEmpty()){
			return iniciarOperacaoDiligencia();
		}
		
		return FORM;
	}
	
	/**
	 * Método responsável pelo anexo de documento
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	public String anexarDocumento() throws Exception, ArqException{
		documento = anexarArquivo(anexo);
		
		if(!isExisteAnexo())
			return null;
		
		return null;
	}
	
	/**
	 * Método responsável por cancelar operação
	 * 
	 * @return
	 * @throws Exception
	 */
	public String cancelarOperacao() throws Exception{
		
		if (isExisteAnexo())
			removerAnexo();
		
		return iniciarOperacaoDiligencia();
	}
	
	/**
	 * Método responsável por remover o documento
	 * 
	 * @param arquivo
	 * @throws Exception
	 */
	public void removerAnexo() throws Exception{
		if(documento != null && !documento.isEmpty()){
			documento = null;
		}
	}
	
	/**
	 * Método responsável pela exibição de mensagens referentes anexo de arquivos
	 * 
	 * @param anexo
	 * @return
	 * @throws Exception
	 */
	private Arquivo anexarArquivo(UploadedFile anexo) throws Exception{
		if(anexo == null){
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return null;
		}
		
		if(!validaExtensao(anexo)){
			addMensagemErro("Não é possível anexar este documento. Não são aceitos documentos com essa extensão.");
			return null;
		}
		
		if(anexo.getSize() > 5242880){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 5MB.");
			return null;
		}
		
		return new Arquivo(anexo);
	}
	
	/**
	 * Responsável por validar quais tipos de arquivos é possível anexar.
	 * 
	 * @param anexo
	 * @return
	 */
	public boolean validaExtensao(UploadedFile anexo){
		List<String> extensoes = new ArrayList<String>();
		
		extensoes.add("txt");
		extensoes.add("doc");
		extensoes.add("docx");
		extensoes.add("odt");
		extensoes.add("pdf");
		extensoes.add("jpeg");
		extensoes.add("jpg");
		extensoes.add("png");
		extensoes.add("gif");
		extensoes.add("bmp");
		
		for(String extensao : extensoes)
			if(anexo.getName().toLowerCase().endsWith(extensao))
				return true;
		
		return false;
	}
	
	/**
	 * Verifica se existe anexo
	 * 
	 * @return
	 */
	public boolean isExisteAnexo(){
		return documento != null && !documento.getNome().isEmpty();
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
	}

	public long getTipoSubDiligencia() {
		return tipoSubDiligencia;
	}

	public void setTipoSubDiligencia(long tipoSubDiligencia) {
		this.tipoSubDiligencia = tipoSubDiligencia;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

	public Arquivo getDocumento() {
		return documento;
	}

	public void setDocumento(Arquivo documento) {
		this.documento = documento;
	}
	
}