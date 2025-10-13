package br.gov.capes.sucupira.minter_dinter.solicitacao.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.componente.interfaces.ComponenteFileUploadListener;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_minter_dinter.adapter.mbean.ISolicitacaoProgramaMinterDinterMBean;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.MunicipioDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EPortadorNecessidadesEspeciais;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.helper.CorporativoConverter;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dao.PessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.jsf.ComponenteCadastroPessoa;
import br.gov.capes.sucupira.coletaonline.jsf.ComponenteCadastroPessoaMBean;
import br.gov.capes.sucupira.coletaonline.jsf.PessoaHelper;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf.ConsultadorSolicitacaoMBean;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoMinterDinterInstituicao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.solicitacao.dao.SolicitacaoProgramaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.solicitacao.helper.SolicitacaoProgramaMinterDinterHelper;
import br.gov.capes.sucupira.minter_dinter.solicitacao.helper.TipoMinterDinterHelper;
import br.gov.capes.sucupira.minter_dinter.solicitacao.mensagem.MensagemNegocioSolicitacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.solicitacao.negocio.ProcessadorSolicitacaoMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsavel por controlar a interface de entrada de dados do caso de uso Solicitação de Programa Minter/Dinter/Turma Fora de Sede
 * @author taekob
 *
 */
@Named
@ViewScoped
public class SolicitacaoProgramaMinterDinterMBean extends SucupiraMBean<SolicitacaoProgramaMinterDinter> implements Serializable, 
	ISolicitacaoProgramaMinterDinterMBean<SolicitacaoCoordenador>, ComponenteCadastroPessoa, ComponenteFileUploadListener {
	
	private static final long serialVersionUID = 5664521424172329238L;

	private static final String LISTAGEM = "/gestao_minter_dinter/solicitacao/listagemSolicitacao";
	
	private static final String FORMULARIO = "/gestao_minter_dinter/solicitacao/formSolicitacao";
	
	@Inject
	private SolicitacaoProgramaMinterDinterDao dao;

    @Inject
    private MunicipioDao daoMunicipio;
	
	/** Responsável pelo cadastro de pessoa */
	@Inject
	private ComponenteCadastroPessoaMBean componenteCadastroPessoas;
	
	@Inject
	private ServicoPessoa servicoPessoa;
	
	@Inject
	private ConfirmacaoCpfSenha confirmacao;
	
	@Inject
	private ConsultadorSolicitacaoProgramaMinterDinterMBean consultador;
	
	@Inject
	private ComprovanteSolicitacaoProgramaMinterDinterMBean comprovante;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	@Inject
	private ConsultadorSolicitacaoMBean consultadorSolicitacao;
	
	@EJB
	private ProcessadorSolicitacaoMinterDinter processador;
	
	private ProgramaInstituicaoEnsino programaIes;
	
	private Map<GrauAcademico, Curso> cursos;
	
	private List<SolicitacaoProgramaMinterDinter> solicitacoes;
	
	private boolean coordenadorProgramaEProjeto;
	
	private UploadedFile uploadedFile;
	
	private UploadedFile uploadedFileDocumentoFirmado;
	
	private UploadedFile uploadedFileFormaCaptacao;
	
	private List<SolicitacaoDocumento> anexos;
	
	private boolean concordaComProposta;

    private boolean checkLegalidadeInternacional;
	
	private SolicitacaoMinterDinterInstituicao solicitacaoInstituicao;
	
	public SolicitacaoProgramaMinterDinterMBean() {
	}

	@PostConstruct
	public void inicia() throws DAOException, NegocioException{

		checkTransacao(SolicitacaoProgramaMinterDinterHelper.TRANSACAO_SOLICITACAO);
		
		obj = new SolicitacaoProgramaMinterDinter();
		obj.setMunicipio(new Municipio());
		objView = new SolicitacaoProgramaMinterDinter();
        objView.setMunicipio(new Municipio());
		
		programaIes = (ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes();
		cursos = getDao(CursoDao.class).findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId());

		anexos = new ArrayList<SolicitacaoDocumento>();
		uploadedFile = null;
		concordaComProposta = false;
		solicitacaoInstituicao = new SolicitacaoMinterDinterInstituicao();

		iniciaComponenteCadastroPessoas();
		
		if (isExisteParametro("idSolicitacao")){
			long idSolicitacao = getParameterLong("idSolicitacao");
			getGenericDao().checkExitencia(SolicitacaoProgramaMinterDinter.class, idSolicitacao);
			
			obj = getGenericDao().findByPrimaryKey(SolicitacaoProgramaMinterDinter.class, idSolicitacao);
            obj.setInstituicoes(getGenericDao().findByField(SolicitacaoMinterDinterInstituicao.class, "solicitacaoMinterDinter.id", obj.getId()));

            List<Long> idsPessoa = new ArrayList<Long>();
            for (SolicitacaoMinterDinterInstituicao solicitacaoMinterDinterInstituicao : obj.getInstituicoes()) {
                idsPessoa.add(solicitacaoMinterDinterInstituicao.getCoordenadorReceptora().getId());
            }

            if(ValidatorUtil.isNotEmpty(idsPessoa)) {

                Map<Long, CorreioEletronicoPre> mapaEmails = getDao(CorreioEletronicoPreDao.class).findMapaCorreioEletronicoByPessoa(idsPessoa);
                Map<Long, IdentificadorRegistradoPre> mapaIdentificadores = getDao(IdentificadorRegistradoPreDao.class).findUltimoIdentificadorByPessoas(idsPessoa);

                for (SolicitacaoMinterDinterInstituicao solicitacaoMinterDinterInstituicao : obj.getInstituicoes()) {
                    solicitacaoMinterDinterInstituicao.getCoordenadorReceptora().setCorreioEletronico(mapaEmails.get(solicitacaoMinterDinterInstituicao.getCoordenadorReceptora().getId()));
                    solicitacaoMinterDinterInstituicao.getCoordenadorReceptora().setIdentificador(mapaIdentificadores.get(solicitacaoMinterDinterInstituicao.getCoordenadorReceptora().getId()));
                }
            }

			coordenadorProgramaEProjeto = obj.getCoordenadorPromotora().equals(getUsuarioLogado().getCoordenador().getPessoaFisica());
			
			atualizarValoresPessoa(null);
			
			List<SolicitacaoDocumento> documentos = getGenericDao().findByField(SolicitacaoDocumento.class, "solicitacao.id", obj.getSolicitacao().getId());
			
			for (SolicitacaoDocumento doc : documentos){
				try {
					doc.setArquivo(new Arquivo(arquivoMBean.recuperaInformacoesArquivo(doc.getIdDocumento())));
					anexos.add(doc);
				} catch (ServicoDocumentosException e) {
					throw new NegocioException("Ocorreu um erro ao carregar os anexos da solicitação.",e);
				}
			}
			
			Iterator<SolicitacaoDocumento> docs = anexos.iterator();
			while(docs.hasNext()) {
				SolicitacaoDocumento doc = docs.next();
				
				if(doc.getTipoDocumento().getId() == TipoDocumento.DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER) {
					obj.setDocumentoFirmado(doc);
					docs.remove();
				}
					
				if(doc.getTipoDocumento().getId() == TipoDocumento.INDICACAO_FORMA_FINANCIAMENTO_MINTER_DINTER) {
					obj.setDocumentoFormaCaptacao(doc);
					docs.remove();
				}
			}
			
			if (obj.getMunicipio() == null) {
				obj.setMunicipio(new Municipio());
			}
			
		} else {
			coordenadorProgramaEProjeto = true;
			obj.setCoordenadorPromotora(getUsuarioLogado().getCoordenador().getPessoaFisica());
			
			obj.setDocumentoFirmado(new SolicitacaoDocumento());
			obj.getDocumentoFirmado().setTipoDocumento(new TipoDocumento(TipoDocumento.DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER));
			
			obj.setDocumentoFormaCaptacao(new SolicitacaoDocumento());
			obj.getDocumentoFormaCaptacao().setTipoDocumento(new TipoDocumento(TipoDocumento.INDICACAO_FORMA_FINANCIAMENTO_MINTER_DINTER));
			
		}
		carregarDadosCoordenador();
		
		iniciarConversacao();
	}
	
	public String iniciaSolicitacao(){
		if (getUsuarioLogado().coordenador() && getModuloObjAtual().isPortalCoordenadorPpg()){
			CoordenadorPrograma coordenadorPrincipal = getDao(CoordenadorProgramaDao.class).findPrincipalByPrograma(getProgramaIes().getPrograma().getId());
			if (!coordenadorPrincipal.getPessoaFisica().equals(getUsuarioLogado().getPessoaFisica())){
				addMensagemErro(MensagemNegocioSolicitacaoMinterDinter.MSG003.getMensagem());
				return null;
			}
		}
		return redirect(FORMULARIO);
	}
	
	public String iniciaListagem(){
		checkTransacao(SolicitacaoProgramaMinterDinterHelper.TRANSACAO_SOLICITACAO);
		
		if (!getUsuarioLogado().coordenador() || !getModuloObjAtual().isPortalCoordenadorPpg()){
			return null;
		}
		
		ProgramaInstituicaoEnsino programIesPrincipal = getDao(ProgramaInstituicaoEnsinoDao.class).findAtivoPrincipalByProgramaInstituicaoEnsino(0, getProgramaIes().getPrograma().getId());
		
		consultador.reset();
		consultador.setExibeAreaAvaliacao(false);
		consultador.setExibeModalidade(false);
		
		consultador.setPrograma(getProgramaIes().getPrograma());
		consultador.setDisabledPrograma(true);
		consultador.setDisabledCheckPrograma(true);
		consultador.setCheckPrograma(true);
		
		consultador.setInstituicao(programIesPrincipal.getInstituicaoEnsino());
		consultador.setDisabledInstituicao(true);
		consultador.setDisabledCheckInstituicao(true);
		consultador.setCheckInstituicao(true);
		consultador.setListaIes(Arrays.asList(programIesPrincipal.getInstituicaoEnsino()));
		consultador.setExibeInstituicao(false);
		
		consultador.setTiposCombo(getTiposMinterDinterDisponiveisListagem());
		
		consultador.iniciarConversacao();
		return redirect(LISTAGEM);
	}
	
	public void atualizarValoresPessoa(AjaxBehaviorEvent e) throws DAOException {
		List<IdentificadorRegistrado> identificadores = new ArrayList<>();
		if(ValidatorUtil.isNotEmpty(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())){
			identificadores.addAll(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(	componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(),
																									componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()));
		}
		
		PessoaFisica p;
		
		if(!isEmpty(identificadores)){
			componenteCadastroPessoas.setIdentificadorRegistrado(identificadores.get(0));
			p = (PessoaFisica) servicoPessoa.recuperarPessoaServico(componenteCadastroPessoas.getIdentificadorRegistrado().getPessoa().getId());
			p.setPaisExpedidor(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor());
			p.setDsIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			p.setTipoIdentificador(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());
			
		}else{
			p = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
					componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), 
					componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId());
		}
		
		if(!isEmpty(p)){

			CorreioEletronico correio =  getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(p.getId());
			p.setEmails(getDao(CorreioEletronicoDao.class).findAllCorreioEletronicoByPessoa(p.getId()));
			
			p.getPais();			
			p.getPaisExpedidor();
			
			if (correio != null)
				componenteCadastroPessoas.setCorreioEletronico(CloneUtil.clone(correio));
			else
				componenteCadastroPessoas.setCorreioEletronico(new CorreioEletronico());

			componenteCadastroPessoas.setPortadorNecessidadesEspeciais(EPortadorNecessidadesEspeciais.valueOf(p.getNecessidadeEspecial()));
			componenteCadastroPessoas.setAbreviaturas(getDao(NomeAbntDao.class).findAllByPessoaFisica(p.getId()));
			componenteCadastroPessoas.setPessoaFisica(p);
			componenteCadastroPessoas.getPessoaFisica();
			componenteCadastroPessoas.setDisableDados(true);
		}else{

			componenteCadastroPessoas.resetPessoa();
			
			IdentificadorRegistradoPre identificador = getDao(IdentificadorRegistradoPreDao.class).findByTipoNumero(
					componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
					componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			
			if (identificador != null)
				componenteCadastroPessoas.setIdentificadorRegistrado(CorporativoConverter.parseIdentificador(identificador));
			
			PessoaFisicaPre pessoaPre = getDao(PessoaFisicaPreDao.class).findPessoaFisicaByIdentificador(
					componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
					componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			
			if (pessoaPre != null){
				pessoaPre.setNomesAbreviados(getDao(NomeAbntPreDao.class).findAllByPessoaFisica(pessoaPre.getId()));
				pessoaPre.setPaisExpedidor(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor());
				pessoaPre.setDsIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
				pessoaPre.setTipoIdentificador(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());
				
				p = CorporativoConverter.parsePessoaFisica(pessoaPre);
				
				CorreioEletronicoPre correio = getDao(CorreioEletronicoPreDao.class).findCorreioEletronicoByPessoa(pessoaPre.getId());
				if (correio != null)
					componenteCadastroPessoas.setCorreioEletronico(CorporativoConverter.parseCorreioEletronico(correio));
				else
					componenteCadastroPessoas.setCorreioEletronico(new CorreioEletronico());
				
				componenteCadastroPessoas.setPessoaFisica(p);
				componenteCadastroPessoas.getPessoaFisica();
				componenteCadastroPessoas.setAbreviaturas(p.getNomesAbreviados());
				componenteCadastroPessoas.setDisableDados(true);
				//07/04/22 - Atualizar a div com dados do identificador registrado.
				componenteCadastroPessoas.setRenderizaDivIdentificadorRegistrado(true);
			} else {
				
				try {
					if(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()){
						componenteCadastroPessoas.setDisableDados(true);
						
						componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
						
						//Se o identificador nao for vazio busca na receita
						if(!isEmpty(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
							servicoPessoa.carregarPessoaFisica(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), componenteCadastroPessoas.getPessoaFisica(), getUsuarioLogado().getLogin());
						
					}else{
						
						componenteCadastroPessoas.setDisableDados(false);
						componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais());					
					}
					
				} catch (Exception e1) {
					// Caso não encontre o cpf, significa que a pessoa não existe
					addMensagemErro("CPF informado é inválido e/ou não consta na base de dados da Receita Federal.");
					
					e1.printStackTrace();
					return;
				}
				
			}
		}

		if( !ValidatorUtil.isEmpty(p)) {
			PessoaHelper.preencherColecoesPessoa(p);
		}

		for(NomeAbnt n : componenteCadastroPessoas.getAbreviaturas())
			n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));

		if(componenteCadastroPessoas.getPessoaFisica().getPais() == null) {
			componenteCadastroPessoas.getPessoaFisica().setPais(new Pais());
		}

		if(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor() == null) {
			componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais());
		}

		componenteCadastroPessoas.atualizaAbreviatura();
	}
	
	public void alterarCoordenador(){
		obj.setCoordenadorPromotora(new PessoaFisica());
		if (coordenadorProgramaEProjeto){
			obj.setCoordenadorPromotora(getUsuarioLogado().getCoordenador().getPessoaFisica());
			carregarDadosCoordenador();
		}
	}
	
	public String selecionarCoordenador(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException{
		
		obj.setCoordenadorPromotora((getDao(PessoaDao.class).findPessoaFisicabyId(obj.getCoordenadorPromotora().getId())));
		carregarDadosCoordenador();
		
		return null;
	}
	
	public void carregarDadosCoordenador(){
		obj.setCoordenadorPromotora(getDao(PessoaDao.class).findPessoaFisicabyId(obj.getCoordenadorPromotora().getId()));
		obj.getCoordenadorPromotora().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class)
				.findByPessoaTipoIdentificador(obj.getCoordenadorPromotora().getId(), TipoIdentificadorRegistrado.CPF));
		obj.getCoordenadorPromotora().setCorreioEletronico(new CorreioEletronico());
		obj.getCoordenadorPromotora().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class)
				.findEmailPrincipal(obj.getCoordenadorPromotora().getId()));
	}
	
	public void selecionaIesReceptora(AjaxBehaviorEvent e){
		
	}
	
	private List<TipoMinterDinter> getTiposMinterDinterDisponiveis(){
		
		List<TipoMinterDinter> tipos = new ArrayList<TipoMinterDinter>();
		
		if (ValidatorUtil.isNotEmpty(cursos)){
			for (Entry<GrauAcademico, Curso> pares : cursos.entrySet()){
				tipos.addAll(TipoMinterDinterHelper.getTiposByGrauAcademico(pares.getKey()));
			}
		}
		
		return tipos;
	}
	
	private List<TipoMinterDinter> getTiposMinterDinterDisponiveisListagem(){
		
		List<TipoMinterDinter> tipos = new ArrayList<TipoMinterDinter>();
		
		if (ValidatorUtil.isNotEmpty(cursos)){
			for (Entry<GrauAcademico, Curso> pares : cursos.entrySet()){
				tipos.addAll(TipoMinterDinterHelper.getTiposByGrauAcademicoListagem(pares.getKey()));
			}
		}
		
		return tipos;
	}
	
	public void adicionaInstituicao() {
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico(), "E-mail", erros);
		
		if (ValidatorUtil.isEmpty(componenteCadastroPessoas.getAbreviaturas()))
				erros.addErro("Abreviatura: É necessário adicionar uma abreviatura.");
		
		if (ValidatorUtil.isEmpty(solicitacaoInstituicao.getInstituicao()))
			erros.addErro("Instituição Receptora: Preenchimento obrigatório.");
		
		if (ValidatorUtil.isEmpty(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
			erros.addErro("É necessário selecionar um Coordenador para a Instituição Receptora.");
		
		if (ValidatorUtil.isEmpty(componenteCadastroPessoas.getPessoaFisica().getPais()))
			erros.addErro("Nacionalidade: Preenchimento obrigatório");
		
		if(solicitacaoInstituicao.getInstituicao().equals(programaIes.getInstituicaoEnsino()))
			erros.addErro("A instituição receptora deve ser diferente da promotora.");
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return;
		}
		
		PessoaFisica p = componenteCadastroPessoas.getPessoaFisica();
		p.setIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado());
		p.setTituloPessoaFisica(null);
		
		PessoaFisicaPre coordenadorReceptora = CorporativoConverter.parsePessoaFisicaPre(p);
		coordenadorReceptora.setCorreioEletronico(CorporativoConverter.parseCorreioEletronicoPre(componenteCadastroPessoas.getCorreioEletronico()));
		coordenadorReceptora.setNomesAbreviados(CorporativoConverter.parseNomesAbntPre(componenteCadastroPessoas.getAbreviaturas()));
		
		//30/06/22 - Setar os dados de país expedidor selecionado no componente pessoa.
		if(componenteCadastroPessoas.getPessoaFisica().getPaisExpedidor() != null) {
			coordenadorReceptora.setPaisExpedidor(componenteCadastroPessoas.getPessoaFisica().getPaisExpedidor());
			coordenadorReceptora.setPais(componenteCadastroPessoas.getPessoaFisica().getPais());
			coordenadorReceptora.getIdentificador().setPaisExpedidor(componenteCadastroPessoas.getPessoaFisica().getPaisExpedidor());
		
		}else {
			coordenadorReceptora.setPaisExpedidor(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor());
			coordenadorReceptora.getIdentificador().setPaisExpedidor(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor());	
		}
		
		
		
		solicitacaoInstituicao.setCoordenadorReceptora(coordenadorReceptora);
		
		obj.getInstituicoes().add(solicitacaoInstituicao);
		
		solicitacaoInstituicao = new SolicitacaoMinterDinterInstituicao();
		
		iniciaComponenteCadastroPessoas();
	}

	private void iniciaComponenteCadastroPessoas() {
		componenteCadastroPessoas.init();
		componenteCadastroPessoas.setRenderizaAbreviatura(true);
		componenteCadastroPessoas.setRenderizaEmail(true);
		componenteCadastroPessoas.setRenderizaPNE(false);
		componenteCadastroPessoas.setRenderizaRacaCor(false);
		componenteCadastroPessoas.setAlterarPessoa(false);
		componenteCadastroPessoas.setDisableDados(false);
		componenteCadastroPessoas.setRenderizalabelIdentificador(true);
		componenteCadastroPessoas.setRenderizalabelNumero(true);
	}
	
	public void adicionaAnexo(){
		
		if (uploadedFile == null){
			addMensagemErro(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
			return;
		}
		
		try {
			Arquivo arquivo = new Arquivo(uploadedFile);
			if (!validaAnexo(arquivo))
				return;
			
			if(!anexos.isEmpty()) {
				for(SolicitacaoDocumento sd : anexos) {
					if(sd.getArquivo().getNome().equalsIgnoreCase(arquivo.getNome())) {
						addMensagemErro("O arquivo já foi anexado anteriormente");
						return;
					}
				}
			}
			
			if(ValidatorUtil.isNotEmpty(obj.getDocumentoFormaCaptacao()) && ValidatorUtil.isNotEmpty(obj.getDocumentoFormaCaptacao().getArquivo()) 
					&& ValidatorUtil.isNotEmpty(obj.getDocumentoFormaCaptacao().getArquivo().getNome()) 
					&& obj.getDocumentoFormaCaptacao().getArquivo().getNome().equalsIgnoreCase(arquivo.getNome())) {
				addMensagemErro("O arquivo já foi anexado anteriormente");
				return;
			}
			
			if(ValidatorUtil.isNotEmpty(obj.getDocumentoFirmado()) && ValidatorUtil.isNotEmpty(obj.getDocumentoFirmado().getArquivo()) 
					&& ValidatorUtil.isNotEmpty(obj.getDocumentoFirmado().getArquivo().getNome()) 
					&& obj.getDocumentoFirmado().getArquivo().getNome().equalsIgnoreCase(arquivo.getNome())) {
				addMensagemErro("O arquivo já foi anexado anteriormente");
				return;
			}
			
			SolicitacaoDocumento anexo = new SolicitacaoDocumento();
			anexo.setTipoDocumento(new TipoDocumento(TipoDocumento.OUTRO_DOCUMENTO));
			anexo.setArquivo(arquivo);
			anexos.add(anexo);
			
			uploadedFile = null;
		} catch (IOException e) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo informado.");
			e.printStackTrace();
		}

	}
	
	public void adicionaAnexoDocumentoFirmado(){
		
		if (uploadedFileDocumentoFirmado == null){
			addMensagemErro(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
			return;
		}
		
		try {
			Arquivo arquivoDocumentoFirmado = new Arquivo(uploadedFileDocumentoFirmado);
			if (!validaAnexo(arquivoDocumentoFirmado)) 
				return;
			
			if(ValidatorUtil.isNotEmpty(obj.getDocumentoFormaCaptacao()) && ValidatorUtil.isNotEmpty(obj.getDocumentoFormaCaptacao().getArquivo()) 
					&& ValidatorUtil.isNotEmpty(obj.getDocumentoFormaCaptacao().getArquivo().getNome()) 
					&& obj.getDocumentoFirmado().getArquivo().getNome().equalsIgnoreCase(obj.getDocumentoFormaCaptacao().getArquivo().getNome())) {
				addMensagemErro("O arquivo já foi anexado anteriormente");
				return;
			}
			
			if(!anexos.isEmpty()) {
				for(SolicitacaoDocumento sd : anexos) {
					if(sd.getArquivo().getNome().equalsIgnoreCase(obj.getDocumentoFirmado().getArquivo().getNome())) {
						addMensagemErro("O arquivo já foi anexado anteriormente");
						return;
					}
				}
			}
			
			obj.setDocumentoFirmado(new SolicitacaoDocumento());
			obj.getDocumentoFirmado().setTipoDocumento(new TipoDocumento(TipoDocumento.DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER));
		
			obj.getDocumentoFirmado().setArquivo(arquivoDocumentoFirmado);
			obj.getDocumentoFirmado().getArquivo().setTipo(TipoDocumento.DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER);
			uploadedFileDocumentoFirmado = null;
		} catch (IOException e) {
			addMensagemErro("Ocorreu um erro ao anexar o documento firmado entre instituição promotora e receptora.");
			e.printStackTrace();
		}

	}
	
	public void adicionaAnexoDocumentoFormaCaptacao(){
		
		if (uploadedFileFormaCaptacao == null){
			addMensagemErro(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
			return;
		}
		
		try {
			Arquivo arquivoFormaCaptacao = new Arquivo(uploadedFileFormaCaptacao);
			if (!validaAnexo(arquivoFormaCaptacao))				
				return;
			
			if(ValidatorUtil.isNotEmpty(obj.getDocumentoFirmado()) && ValidatorUtil.isNotEmpty(obj.getDocumentoFirmado().getArquivo()) 
					&& ValidatorUtil.isNotEmpty(obj.getDocumentoFirmado().getArquivo().getNome()) 
					&& obj.getDocumentoFormaCaptacao().getArquivo().getNome().equalsIgnoreCase(obj.getDocumentoFirmado().getArquivo().getNome())) {
				addMensagemErro("O arquivo já foi anexado anteriormente");
				return;
			}
			
			if(!anexos.isEmpty()) {
				for(SolicitacaoDocumento sd : anexos) {
					if(sd.getArquivo().getNome().equalsIgnoreCase(obj.getDocumentoFormaCaptacao().getArquivo().getNome())) {
						addMensagemErro("O arquivo já foi anexado anteriormente");
						return;
					}
				}
			}
			
			obj.setDocumentoFormaCaptacao(new SolicitacaoDocumento());
			obj.getDocumentoFormaCaptacao().setTipoDocumento(new TipoDocumento(TipoDocumento.INDICACAO_FORMA_FINANCIAMENTO_MINTER_DINTER));
			
			obj.getDocumentoFormaCaptacao().setArquivo(arquivoFormaCaptacao);
			obj.getDocumentoFormaCaptacao().getArquivo().setTipo(TipoDocumento.INDICACAO_FORMA_FINANCIAMENTO_MINTER_DINTER);
			
			uploadedFileFormaCaptacao = null;
		} catch (IOException e) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo de forma de captação de recursos.");
			e.printStackTrace();
		}

	}

	private boolean validaAnexo(Arquivo arquivo) {
		try {
			
			if (arquivo.isEmpty()){
				addMensagemErro(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
				return false;
			}
			
			ListaMensagens erroAnexo = new ListaMensagens();
			
			if (arquivo.getTamanho() > ArquivoUtil.mbyteToByte(ProcessadorSolicitacaoMinterDinter.TAMANHO_MAXIMO_ANEXO_MB))
				erroAnexo.addErro(MensagemNegocioSolicitacaoMinterDinter.MSG011.getMensagem(),ProcessadorSolicitacaoMinterDinter.TAMANHO_MAXIMO_ANEXO_MB);
			
			if (!ProcessadorSolicitacaoMinterDinter.EXTENSAO_VALIDAS.contains(arquivo.getExtensao().toLowerCase()))
				erroAnexo.addErro(MensagemNegocioSolicitacaoMinterDinter.MSG010.getMensagem());
			
			for ( int i = 0; i < anexos.size(); i++){
				if (anexos.get(i).getArquivo().getNome().equalsIgnoreCase(arquivo.getNome())){
					erroAnexo.addErro("O arquivo já foi anexado anteriormente.");
					break;
				}
			}
			
			if (!erroAnexo.isEmpty()){
				addMensagens(erroAnexo);
				return false;
			}
			
		} catch (Exception e1) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo informado.");
			e1.printStackTrace();
			return false;
		}
		
		return true;
	}
	
	public void removeInstituicao(SolicitacaoMinterDinterInstituicao inst) {
		if (ValidatorUtil.isNotEmpty(inst)) {
			obj.getInstituicoes().remove(inst);
			return;
		}
		
		for (int i = 0; i < obj.getInstituicoes().size(); i++) {
			if ((inst.getInstituicao().equals(obj.getInstituicoes().get(i).getInstituicao())) && 
					(inst.getCoordenadorReceptora().getIdentificador().getNumero() == obj.getInstituicoes().get(i).getCoordenadorReceptora().getIdentificador().getNumero()))
				obj.getInstituicoes().remove(i);
		}
	}
	
	public void removeAnexo(EntidadeArquivo a) {
		if (a.getId() != 0) {
			anexos.remove(a);
			return;
		}
		
		for (int i = 0; i < anexos.size(); i++) {
			if(anexos.get(i).getArquivo().getNome().equalsIgnoreCase(a.getArquivo().getNome())){
				anexos.remove(i);
				break;
			}
		}
	}
	
	public void removeAnexoDocumentoFirmado(){
		obj.setDocumentoFirmado(new SolicitacaoDocumento());
	}
	
	public void removeAnexoFormaCaptacao(){
		obj.setDocumentoFormaCaptacao(new SolicitacaoDocumento());
	}
	
	private boolean validate(){
		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getTipo(), "Tipo do Projeto", erros);
		ValidatorUtil.validateRequired(obj.getCoordenadorPromotora(), "Coordenador do Projeto", erros);
        ValidatorUtil.validateRequired(obj.getQuantidadeVagas(), "Oferta de vagas prevista", erros);
        ValidatorUtil.validateRequired(obj.getDataFim(), "Data de Fim Prevista", erros);
        ValidatorUtil.validateRequired(obj.getMunicipio(), "Local de execução do projeto", erros);
		
		if (ValidatorUtil.isEmpty(obj.getInstituicoes()))
			erros.addErro("É necessário adicionar ao menos uma Instituição Receptora.");
		
		ValidatorUtil.validateRequired(obj.getInstituicoes(), "Instituição Receptora", erros);
		
		ValidatorUtil.validateCampoDate(obj.getDataInicio(), "Data de Início Prevista", erros);
		if (ValidatorUtil.validateRequired(obj.getSolicitacao().getDescricao(), "Justificativa", erros))
			ValidatorUtil.validateMaxCaracteres(obj.getSolicitacao().getDescricao(), 4000, "Justificativa", erros);
		
		if (obj.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO || obj.getTipo().getId() == TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL
				|| obj.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO || obj.getTipo().getId() == TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL) {
			if (obj.getDocumentoFirmado().getArquivo() == null)
				erros.addErro("É necessário anexar o documento firmado entre instituição promotora e receptora.");
			
			if (obj.getDocumentoFormaCaptacao().getArquivo() == null)
				erros.addErro("É necessário anexar o documento de indicação da forma de captação de recursos.");
		}

		List<Boolean> existeIesResponsavel = new ArrayList<>();
		if(ValidatorUtil.isNotEmpty(obj.getInstituicoes())) {
			for(SolicitacaoMinterDinterInstituicao sol : obj.getInstituicoes()) {
				if(sol.getIesResponsavel())
					existeIesResponsavel.add(true);
			}
			
			if(ValidatorUtil.isEmpty(existeIesResponsavel))
				erros.addErro("É necessário selecionar uma Instituição Responsável.");
		}
		
		confirmacao.validate(erros);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		return true;
	}
	
	public String solicitar() throws NegocioException, DAOException, ArqException{
		checkTransacao(SolicitacaoProgramaMinterDinterHelper.TRANSACAO_SOLICITACAO);
		
		if (!validate())
			return null;
		
		obj.getSolicitacao().setProgramaInstituicaoEnsino(programaIes);
		
		if (ValidatorUtil.isNotEmpty(anexos))
			obj.getSolicitacao().setDocumentos(anexos);
		
		obj.getCoordenadorPromotora().setPaisExpedidor(obj.getCoordenadorPromotora().getPais());
		
		if (obj.getId() == 0)
			processador.solicitar(obj);
		else 
			processador.reEnviar(obj);
		
		addMensagemInformacao("A solicitação de %s foi enviada com sucesso.", obj.getTipo().getDescricao());
		finalizarConversacao();
		
		return comprovante.iniciaComprovante(obj);
	}
	
	public List<SelectItem> getTiposSolicitacao(){
		return toSelectItens(getGenericDao().findAll(TipoSolicitacao.class), "id", "descricao");
	}
	
	public List<SelectItem> getTiposMinterDinter(){
		return toSelectItens(getTiposMinterDinterDisponiveis(), "id", "descricao");
	}

	/**
	 * Autocomplete com os docentes que podem ser coordenador do projeto Minter Dinter
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autoCompleteDocentes(String cpfNome) throws Exception{
		return toSelectItens(getDao(DocenteDao.class).findAutoCompleteDocentePermanentePrograma(cpfNome, programaIes.getPrograma().getId()), 
				"relacionamentoPessoa.subPapel.pessoa.id", "relacionamentoPessoa.subPapel.pessoa.nomeCpf");
	}
	
	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsino programaIes) {
		this.programaIes = programaIes;
	}

	public List<SolicitacaoProgramaMinterDinter> getSolicitacoes() {
		return solicitacoes;
	}

	public void setSolicitacoes(List<SolicitacaoProgramaMinterDinter> solicitacoes) {
		this.solicitacoes = solicitacoes;
	}

	public boolean isCoordenadorProgramaEProjeto() {
		return coordenadorProgramaEProjeto;
	}

	public void setCoordenadorProgramaEProjeto(boolean isCoordenadorProgramaEProjeto) {
		this.coordenadorProgramaEProjeto = isCoordenadorProgramaEProjeto;
	}

	public ComponenteCadastroPessoaMBean getComponenteCadastroPessoas() {
		return componenteCadastroPessoas;
	}

	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}

	public void setUploadedFile(UploadedFile uploaded) {
		this.uploadedFile = uploaded;
	}

	public List<SolicitacaoDocumento> getAnexos() {
		return anexos;
	}

	public void setAnexos(List<SolicitacaoDocumento> anexos) {
		this.anexos = anexos;
	}

	public ConsultadorSolicitacaoProgramaMinterDinterMBean getConsultador() {
		return consultador;
	}

	public void setConsultador(ConsultadorSolicitacaoProgramaMinterDinterMBean consultador) {
		this.consultador = consultador;
	}
	
	public boolean isConcordaComProposta() {
		return concordaComProposta;
	}

	public void setConcordaComProposta(boolean concordaComProposta) {
		this.concordaComProposta = concordaComProposta;
	}

	@Override
	public String iniciarConsulta() throws Exception {
		consultadorSolicitacao.reset();
		consultadorSolicitacao.setConsultador(this);
		
		consultadorSolicitacao.setTipo(TipoSolicitacao.MINTER_DINTER_TURMA_FORA_SEDE);
		return iniciaListagem();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = dao.findBySolicitacao(solicitacao.getId());
		
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		
		if (consultadorSolicitacao.isView())
			return getMBean(VisualizacaoSolicitacaoProgramaMinterDinterMBean.class).iniciaVisualizacao()+"&idSolicitacao="+obj.getId();
		return iniciaSolicitacao()+"&idSolicitacao="+obj.getId();
	}
	
	public SolicitacaoMinterDinterInstituicao getSolicitacaoInstituicao() {
		return solicitacaoInstituicao;
	}

	public void setSolicitacaoInstituicao(SolicitacaoMinterDinterInstituicao solicitacaoInstituicao) {
		this.solicitacaoInstituicao = solicitacaoInstituicao;
	}

    public boolean isMostrarMensagemLegalidadeProjeto()  {
	    return isMinterDinterInternacional();
	}

	private boolean isMinterDinterInternacional() {
	    return  (
	                ValidatorUtil.isNotEmpty(obj.getTipo()) &&
                    obj.getTipo().getId() == TipoMinterDinter.MINTER_INTERNACIONAL ||
                    obj.getTipo().getId() == TipoMinterDinter.DINTER_INTERNACIONAL ||
                    obj.getTipo().getId() == TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_MESTRADO ||
                    obj.getTipo().getId() == TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_DOUTORADO
                );
    }

    public boolean isMostrarOpcaoEnvio()  {
	    if(isMinterDinterInternacional()) {
	        return concordaComProposta && checkLegalidadeInternacional;
        } else {
            return concordaComProposta;
        }
    }

	public String getMensagemLegalidadeProjeto() {
	    return  "Declaro que o projeto de implantação " + obj.getTipo().getDescricao() + " está técnica e legalmente amparado pela " +
                "legislação do país receptor estrangeiro, não demandando dos titulados complementação de estudo ou " +
                "outra providência, ressalvadas as de caráter meramente formal, para a garantia de validade plena " +
                "do título em seu país. ";
    }

    public List<SelectItem> autocompleteMunicipios(String nome) throws Exception{
        return toSelectItens(daoMunicipio.findByNome(nome), "id", "descricaoCompleta");
    }

    public boolean isCheckLegalidadeInternacional() {
        return checkLegalidadeInternacional;
    }

    public void setCheckLegalidadeInternacional(boolean checkLegalidadeInternacional) {
        this.checkLegalidadeInternacional = checkLegalidadeInternacional;
    }

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
	
	public List<SelectItem> getTiposDocumentos(){
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(TipoDocumento.OUTRO_DOCUMENTO, "Outro"));
		itens.add(new SelectItem(TipoDocumento.INDICACAO_FORMA_FINANCIAMENTO_MINTER_DINTER, "Indicação de forma de financiamento."));
		itens.add(new SelectItem(TipoDocumento.DOC_FIRMADO_RECEPTORA_PROMOTORA_MINTER_DINTER, "Documento firmado entre instituição promotora e receptora"));
		
		return itens;
	}

	public UploadedFile getUploadedFileDocumentoFirmado() {
		return uploadedFileDocumentoFirmado;
	}

	public void setUploadedFileDocumentoFirmado(UploadedFile uploadedFileDocumentoFirmado) {
		this.uploadedFileDocumentoFirmado = uploadedFileDocumentoFirmado;
	}

	public UploadedFile getUploadedFileFormaCaptacao() {
		return uploadedFileFormaCaptacao;
	}

	public void setUploadedFileFormaCaptacao(UploadedFile uploadedFileFormaCaptacao) {
		this.uploadedFileFormaCaptacao = uploadedFileFormaCaptacao;
	}
}
