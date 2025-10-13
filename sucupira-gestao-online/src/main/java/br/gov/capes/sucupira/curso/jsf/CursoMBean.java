package br.gov.capes.sucupira.curso.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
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
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.coletaonline.jsf.ColetaOnlineMBean;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.curso.dominio.DocumentoCursoPPG;
import br.gov.capes.sucupira.curso.negocio.ProcessadorCurso;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * MBean responsável pelas operações de CRUD sobre {@link Curso} 
 * @author Jusabe Samuel
 */
@Named
@ConversationScoped
public class CursoMBean extends ColetaOnlineMBean<Curso> {

	private final String TRANSACAO_GERENCIAR_PROGRAMA = "gestaoppg.programas.gerenciar";
	private final String TRANSACAO_GERENCIAR_PROGRAMA_ONLINE = "coletaOnline.dadosCadastraisPrograma.gerenciar";
	
	@EJB
	private ProcessadorCurso processadorCurso;
	
	/** Responsável pelas operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Indica o arquivo anexado a um curso */
	private UploadedFile anexo;
	
	private List<DocumentoCursoPPG> documentosRemovidos;
	
	/** Indica se está sendo visualizado pela DAV */
	private boolean viewDav;

	private boolean suspensaoTemporaria;
	
	@PostConstruct
	private void init() {
		documentosRemovidos = new ArrayList<>();
	}
	
	private void reset(){
		obj = new Curso();
		obj.setSituacaoCurso(new SituacaoCurso());
		obj.getSituacaoCurso().setTipoSituacao(new TipoSituacao());
	}
	
	/**
	 * preenche os dados do curso para ser visualizado
	 * @throws DAOException
	 * @throws ServicoDocumentosException
	 */
	public void visualizar() throws DAOException, ServicoDocumentosException{
		long idCurso = getParameterLong("id_curso");
		viewDav = getParameterBoolean("is_dav");
		getGenericDao().checkExitencia(Curso.class, idCurso);
		
		iniciarOperacao();
		
		objView = getGenericDao().findByPrimaryKey(Curso.class, idCurso);
		objView.setPortarias(getDao(PortariaDao.class).findByCurso(objView.getId()));
		
		if(ValidatorUtil.isNotEmpty(objView.getIdDocumento())){
			objView.setArquivoDocumento(arquivoMBean.getArquivo(objView.getIdDocumento()));
		}
		
		if(ValidatorUtil.isNotEmpty(objView.getIdProposta())) 
			objView.setNumeroProcessoSei(getDao(CursoDao.class).findNumeroSEIRecursoByIdPropostaPrograma(objView.getIdProposta()));

	}
	
	/**
	 * Ponto de entrada para alterar um curso
	 * @return
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 */
	public String preAlterar() throws DAOException, ServicoDocumentosException {
		checkTransacao(TRANSACAO_GERENCIAR_PROGRAMA, TRANSACAO_GERENCIAR_PROGRAMA_ONLINE);
		
		long idCurso = getParameterLong("id_curso");
		getGenericDao().checkExitencia(Curso.class, idCurso);
		
		iniciarOperacao();
		suspensaoTemporaria = getDao(CursoDao.class).findExistePortariaSuspensaoTemporariaCurso(idCurso);

		obj = getGenericDao().findByPrimaryKey(Curso.class, idCurso);
		obj.getPrograma().setAreasConcentracaoPrograma(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(obj.getPrograma().getId()));

		setAreasProgramaSelecionadas(obj);
		
		setDocumentosCurso();
		
		CursoConceito cursoConceito = getDao(CursoConceitoDao.class).findByCurso(obj.getId());
		if(cursoConceito != null){
			obj.setCsConceito(cursoConceito.getCsConceito());
		}
		
		return null;
	}

	private void setDocumentosCurso() throws ServicoDocumentosException {
		
		obj.setDocumentosCurso(getGenericDao().findByField(DocumentoCursoPPG.class, "idCurso", obj.getId()));

		if(ValidatorUtil.isNotEmpty(obj.getIdDocumento())) {
			boolean isAddDocumento = true;
			for(DocumentoCursoPPG d : obj.getDocumentosCurso())
				if(d.getIdDocumento() == obj.getIdDocumento())
					isAddDocumento = false;
			
			if(isAddDocumento) {
				DocumentoCursoPPG doc = new DocumentoCursoPPG();			
				doc.setIdDocumento(obj.getIdDocumento());
				doc.setIdCurso(obj.getId());
				obj.getDocumentosCurso().add(doc);
			}
		}

		for(DocumentoCursoPPG d : obj.getDocumentosCurso())
			d.setArquivo(arquivoMBean.getArquivo(d.getIdDocumento()));
	}
	
	/**
	 * Seta para true as áreas de concentração do programa já selecionadas
	 * @param curso
	 */
	private void setAreasProgramaSelecionadas(Curso curso) {
		List<AreaConcentracaoProgramaCurso> areasCurso = getDao(AreaConcentracaoProgramaCursoDao.class).findByCursoArea(curso.getId(), 0);
		
		if(ValidatorUtil.isNotEmpty(areasCurso)){
			for(AreaConcentracaoPrograma areaPrograma : curso.getPrograma().getAreasConcentracaoPrograma()){
				for(AreaConcentracaoProgramaCurso areaCurso : areasCurso){
					if(areaPrograma.equals(areaCurso.getAreaConcentracaoPrograma())){
						areaPrograma.setSelecionado(true);
						break;
					}
				}
			}
		}
	}

	/**
	 * Ponto de entrada para se cadastrar um novo curso
	 * @param programa
	 */
	public void preCadastrar(Programa programa){
		checkTransacao(TRANSACAO_GERENCIAR_PROGRAMA, TRANSACAO_GERENCIAR_PROGRAMA_ONLINE);
		
		iniciarOperacao();
		
		reset();
		
		obj.setPrograma(programa);
		obj.getPrograma().setAreasConcentracaoPrograma(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(programa.getId()));
		
	}

	/**
	 * Valida os dados de preenchimento do curso
	 * @return
	 * @throws IOException 
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	private void validate() throws IOException, DAOException, SQLException, ServicoDocumentosException, NegocioException{
		processadorCurso.validaDadosObrigatorios(obj);
	}
	
	/**
	 * Cadastrar um curso no programa
	 * @author césar.awawdeh - 11/01/2024 
	 * https://redmine.capes.gov.br/issues/57431 - Melhorias da funcionalidade "Suspender temporariamente programas de pós-graduação'
	 * 
	 * @return
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public boolean cadastrar() throws DAOException, IOException, SQLException, ServicoDocumentosException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR_PROGRAMA, TRANSACAO_GERENCIAR_PROGRAMA_ONLINE);

		validate();

		boolean isCadastrar = obj.getId() == 0;
		
		//Regra para validar se tem portaria, validação ocorre somente para modalidade profissional
		if(obj.getSituacaoCurso().getTipoSituacao() != null && obj.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.SUSPENSAO_TEMPORARIA && obj.getPrograma().getModalidade().isProfissional()){
			if(!suspensaoTemporaria && !isCadastrar){
				addMensagemErro("Não é possível suspender temporariamente. Portaria não encontrada.");
				return false;
			}
		}
		//Regra para validar suspensção temporária somente para profissional
		if(obj.getSituacaoCurso().getTipoSituacao() != null && obj.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.SUSPENSAO_TEMPORARIA && !obj.getPrograma().getModalidade().isProfissional()){
				addMensagemErro("A suspensão poderá ser efetuada exclusivamente para programas da modalidade profissional.");
				return false;
		}
				
		Date dataPublicacaoPortaria = getDao(CursoDao.class).findDataPublicacaoPortariaSuspensaoTemporariaCurso(obj.getId());
		
		//Regra para validar a data da alteração com a data da portaria
		if(dataPublicacaoPortaria != null && dataPublicacaoPortaria.after(new Date()) ) {
			addMensagemErro("A suspensão deve ser posterior à data de publicação do ato normativo.");
			return false;
		}

		obj.getSituacaoCurso().setTipoSituacao(getGenericDao().findByPrimaryKey(obj.getSituacaoCurso().getTipoSituacao()));

		obj.setDocumentosRemovidos(documentosRemovidos);
		
		processadorCurso.cadastrar(obj);
		
		if(isCadastrar)
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Curso");
		else
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Curso");
		
		finalizarOperacao();
		
		return true;
	}
	
	/**
	 * Valida o arquivo que foi solicitado o upload
	 * @return
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws IOException 
	 */
	private boolean validateDocumento() throws DAOException, SQLException, ServicoDocumentosException, IOException {
		
		ListaMensagens lista = new ListaMensagens();
		
		if(anexo == null){
			lista.addErro("Será necessário informar um documento");
		
		}else{
			//Limite é de 5 Megas
			if(anexo.getSize() > 5242880)
				lista.addErro("Não é possível anexar um arquivo cujo tamanho seja superior a 100MB");
			
			Arquivo arquivo = new Arquivo(anexo);
			if(!arquivoMBean.existeExtensaoArquivo(arquivo)) 
				lista.addErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());
			
			for(DocumentoCursoPPG doc : obj.getDocumentosCurso()) 
				if(doc.getArquivo().getNome().equals(anexo.getName()))
					lista.addErro("Este documento já foi anexado.");
		}
			
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável por adicionar um arquivo a ser anexado
	 * 
	 * @return
	 * @throws Exception
	 */
	public void addDocumento() throws Exception {
		
		if(!validateDocumento())
			return;
		
		DocumentoCursoPPG documento = new DocumentoCursoPPG();
		documento.setIdCurso(obj.getId());
		documento.setArquivo(new Arquivo(anexo));
		
		obj.getDocumentosCurso().add(documento);
	}
	
	/**
	 * Responsável por remover um arquivo anexado
	 */
	public void removerDocumento(DocumentoCursoPPG doc) {
		if(doc.getId() != 0)
			documentosRemovidos.add(doc);
		
		obj.setIdDocumento(null);
		obj.setArquivoDocumento(null);
		obj.getDocumentosCurso().remove(doc);
	}

	/**
	 * Retorna um combo com as situações do curso
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getComboSituacao() throws Exception {
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		if(getUsuarioLogado().isUsuarioDav() && obj.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.SUSPENSAO_TEMPORARIA) {
			
			itens.add(new SelectItem(TipoSituacao.EM_FUNCIONAMENTO, "Em Funcionamento"));
		}else {
			
			itens.add(new SelectItem(TipoSituacao.PROJETO, "Em Projeto"));		
			if(isAlterar()){
				itens.add(new SelectItem(TipoSituacao.EM_FUNCIONAMENTO, "Em Funcionamento")); 
				itens.add(new SelectItem(TipoSituacao.EM_DESATIVACAO, "Em Desativação"));
				itens.add(new SelectItem(TipoSituacao.DESATIVADO, "Desativado"));
				itens.add(new SelectItem(TipoSituacao.PERDA_EFICACIA, "Perda de Eficácia"));
				itens.add(new SelectItem(TipoSituacao.SUSPENSAO_TEMPORARIA, "Suspensão Temporária"));
			}
		}
		return itens;		
	}
	
	public boolean isViewDav() {
		return viewDav;
	}

	public void setViewDav(boolean viewDav) {
		this.viewDav = viewDav;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

}
