package br.gov.capes.sucupira.minter_dinter.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dao.CalendarioMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.CalendarioMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.CalendarioProjetoMinterDinterHelper;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * 
 * Bean que realiza o cadastro de um novo proketo Minter Dinter
 * @author Rafael Amorim
 *
 */
@Named
@SessionScoped
public class CadastroProjetoMinterDinterMBean extends AbstractProjetoMinterDinterMBean {

	private final static String FORM = "/gestao_minter_dinter/cadastro/formCadastrarProjetoMinterDinter";
	private final static String LISTAGEM = "/gestao_minter_dinter/cadastro/listaCadastroProjetoMinterDinter";
	private final static String COMPROVANTE = "/gestao_minter_dinter/cadastro/comprovanteCadastro";
	private final static String RECIBO = "/gestao_minter_dinter/cadastro/reciboComprobatorio";
	
	private final static int MINIMO_CONCEITO_SUBMISSAO_MESTRADO = 4;
	private final static int MINIMO_CONCEITO_SUBMISSAO_DOUTORADO = 5;
	private final static int MAXIMA_QUANTIDADE_PROJETOS = 2;
	
	/** Indica o tipo do projeto */
	private TipoMinterDinter tipoProjeto;
	
	/** Representa o programa promotor */
	private Programa programaPromotor;
	
	/** Indica se o coordenador do projeto minter dinter será o coordenador do programa */
	private boolean mesmoCoordenador;
	
	/** Indica a situação usada na consulta */
	private TipoSituacaoProjeto situacao;
	
	/** Indica o nome do programa usado na consulta */
	private ProgramaInstituicaoEnsino programaConsulta;
	
	/** Indica os filtros que serão usados na consulta */
	private boolean checkNumeroAno, checkIesReceptora, checkTipo, checkPrograma, checkSituacao;
	
	/** Número do projeto para a consulta */
	private long numConsulta;
	
	/** Ano do projeto para a consulta */
	private long anoConsulta;
	
	/** Instituição de Ensino receptora usada na consulta */
	private InstituicaoEnsino iesReceptoraConsulta;
	
	/** Tipo de projeto buscado na consulta */
	private TipoMinterDinter tipoConsulta;
	
	/** Lista com os projetos minter dinter encontrados na consulta */
	private List<PropostaMinterDinter> projetos;
	
	/** Calendário de projeto minter/dinter */
	private CalendarioMinterDinter calendario;
	
	/** Lista com os programas Minter/Dinter que o programa promotor já submeteu */
	private List<ProgramaMinterDinter> programasPromotor;
	
	private CoordenadorMinterDinter coordenadorPromotora;
	
	@Inject
	private ManutencaoCadastroProjetoMinterDinterMBean projetoMBean;
	
	/** Responsavel pelas verificações de vigencia de calendário para projetos minter/dinter*/
	@Inject
	private CalendarioProjetoMinterDinterHelper calendarioHelper;
	
	/** Processador responsável pelas alterações do projeto minter dinter no banco */
	@EJB
	private ProcessadorPropostaMinterDinter processador;
	
	
	public void reset(){
		tipoProjeto = new TipoMinterDinter();
		programaPromotor = new Programa();
		mesmoCoordenador = true;
		programaConsulta = new ProgramaInstituicaoEnsino();
		situacao = new TipoSituacaoProjeto();
		coordenadorPromotora = new CoordenadorMinterDinter();
		coordenadorPromotora.setCoordenadorPromotora(true);
		
		checkIesReceptora = false;
		checkNumeroAno = false;
		checkTipo = false;
		checkPrograma = false;
		checkSituacao = false;
		numConsulta = 0;
		anoConsulta = 0;
		iesReceptoraConsulta = new InstituicaoEnsino();
		tipoConsulta = new TipoMinterDinter();
		projetos = new ArrayList<PropostaMinterDinter>();
		programasPromotor = new ArrayList<ProgramaMinterDinter>();
		
		if (getUsuarioLogado() != null && getUsuarioLogado().getCoordenador() != null && getUsuarioLogado().getCoordenador().getProgramasIes().size() <= 1){
			checkPrograma = true;
			programaConsulta = (ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes();
		}
		
		calendario = new CalendarioMinterDinter();
		
		obj = new PropostaMinterDinter();
	}
	
	private boolean validarPreCadastro(){
		ListaMensagens lista = new ListaMensagens();
		
		Programa programaPromotor = (Programa) getUsuarioLogado().getPrograma();
		
		CalendarioMinterDinter calendario = null;
		if (programaPromotor.getModalidade().isAcademica())
			calendario = getDao(CalendarioMinterDinterDao.class).findCalendarioMinterDinterAcademicoVigente();
		else if (programaPromotor.getModalidade().isProfissional())
			calendario = getDao(CalendarioMinterDinterDao.class).findCalendarioMinterDinterProfissionalVigente();
			
		if(ValidatorUtil.isEmpty(calendario)){
			lista.addErro("Não existe um calendário para submissão de projetos Minter/Dinter vigente.");
		}
		
		if(!programaPromotor.getSituacaoPrograma().getTipoSituacao().isEmFuncionamento())
			lista.addErro("Apenas programas com situação 'Em funcionamento' podem solicitar projeto Minter/Dinter.");
		
		List<CursoConceito> conceitos = getDao(CursoConceitoDao.class).findByPrograma(programaPromotor.getId());
		if (ValidatorUtil.isNotEmpty(conceitos)){
			boolean podeSubmeterProjeto = true;
			for (CursoConceito cc : conceitos){
				if (!cc.getCsConceito().equals("A") && cc.getNrConceito() < MINIMO_CONCEITO_SUBMISSAO_MESTRADO)
					podeSubmeterProjeto = false;
			}
			if (!podeSubmeterProjeto)
				lista.addErro("Apenas programas que na última Avaliação obtiveram nota igual ou superior a "+MINIMO_CONCEITO_SUBMISSAO_MESTRADO
						+" poderão submeter projetos Minter/Dinter.");
		} else {
			lista.addErro("Não foram encontrados conceitos para o programa "+programaPromotor.getDescricao());
		}
		
		if (lista.isEmpty())
			return true;
		
		addMensagens(lista);
		return false;
		
	}
	
	public String preCadastrar(){
		
		if (!validarPreCadastro())
			return null;
		
		reset();
		programaPromotor = (Programa) getUsuarioLogado().getPrograma();
		
		CoordenadorPrograma coord = getDao(CoordenadorProgramaDao.class).findCoordenadorProgramaVigenteByProgramaIes(programaPromotor.getId(), 0l, 0l);
		
		if(ValidatorUtil.isNotEmpty(coord))
			coordenadorPromotora.setPessoa(coord.getPessoa());
		else
			coordenadorPromotora.setPessoa(new PessoaFisica());
		
		if (programaPromotor.getModalidade().isAcademica())
			calendario = getDao(CalendarioMinterDinterDao.class).findCalendarioMinterDinterAcademicoVigente();
		else if (programaPromotor.getModalidade().isProfissional())
			calendario = getDao(CalendarioMinterDinterDao.class).findCalendarioMinterDinterProfissionalVigente();
		
		carregarDadosCoordenador();
		
		return FORM;
	}
	
	public String alterarCoordenador(ValueChangeEvent e){
		mesmoCoordenador = (Boolean)e.getNewValue();
		coordenadorPromotora.setPessoa(new PessoaFisica());
		if (mesmoCoordenador){
			coordenadorPromotora.setPessoa(getUsuarioLogado().getPessoaFisica());
		}
		
		return null;
	}
	
	public String selecionarCoordenador(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException{
		
		coordenadorPromotora.setPessoa(getDao(PessoaDao.class).findPessoaFisicabyId(coordenadorPromotora.getPessoa().getId()));
		carregarDadosCoordenador();
		
		return null;
	}
	
	public boolean validateConsulta(){
		
		ListaMensagens lista = new ListaMensagens();
		
		if (checkNumeroAno)
			if (numConsulta == 0 || anoConsulta == 0)
				lista.addErro( "Número/Ano: Campo selecionado deve ser de preenchimento obrigatório.");
		
		if (checkPrograma)
			if (programaConsulta == null || programaConsulta.getId() == 0)
				lista.addErro( "Programa: Campo selecionado deve ser de preenchimento obrigatório.");
		
		if (checkIesReceptora)
			if (iesReceptoraConsulta == null || iesReceptoraConsulta.getId() == 0)
				lista.addErro( "Instituição de Ensino Receptora: Campo selecionado deve ser de preenchimento obrigatório.");
		
		if (checkTipo && tipoConsulta.getId() == 0)
			lista.addErro( "Tipo do projeto: Campo selecionado deve ser de preenchimento obrigatório.");
		
		if (checkSituacao)
			if (situacao == null || situacao.getId() == 0)
				lista.addErro( "Situação: Campo selecionado deve ser de preenchimento obrigatório.");
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public String consultar() throws DAOException{
		
		if (!validateConsulta())
			return null;
		
		List<Long> idsProgramas = new ArrayList<Long>();
		if (checkPrograma){
			programaConsulta = getGenericDao().findByPrimaryKey(programaConsulta);
			idsProgramas.add(programaConsulta.getPrograma().getId());
		} else {
			if(isModuloProReitor()) {
				List<ProgramaInstituicaoEnsino> pIes = getDao(ProgramaInstituicaoEnsinoDao.class).
				findProgramaIesGeralByIesPPG(SucupiraUtil.getIdsObjetos(getUsuarioLogado().getProReitor().getInstituicoes()), 0l, true, true);
				
				for(ProgramaInstituicaoEnsino p : pIes)
					idsProgramas.add(p.getPrograma().getId());
			} else 
				for(ProgramaInstituicaoEnsinoAdapter i : getUsuarioLogado().getCoordenador().getProgramasIes())
					idsProgramas.add(i.getPrograma().getId());
		}
		
		projetos = getDao(PropostaMinterDinterDao.class).findCadastroProjetoMinterDinter(   0, 
																							(checkNumeroAno ? numConsulta : 0), 
																							(checkNumeroAno ? anoConsulta : 0), 
																							(checkIesReceptora ? iesReceptoraConsulta.getId() : 0), 
																							(checkTipo ? tipoConsulta.getId() : 0),
																							idsProgramas,
																							(checkSituacao ? situacao.getId() : 0));
		
		programasPromotor = new ArrayList<ProgramaMinterDinter>();
		
		if (getUsuarioLogado() != null && getUsuarioLogado().getCoordenador() != null){
			List<ProgramaMinterDinter> pp = new ArrayList<ProgramaMinterDinter>();
			pp = getGenericDao().findByField(ProgramaMinterDinter.class, "programaIes.programa.id", getUsuarioLogado().getCoordenador().getPrograma().getId());
			
			
			for (ProgramaMinterDinter p : pp){
				boolean jaAdd = false;
				for (PropostaMinterDinter pro : projetos){
					if (p.getCodigoProposta().trim().equals(pro.getNumeroAno().trim()))
						jaAdd = true;
				}
				if (!jaAdd)
					programasPromotor.add(p);
			}
		}
		
		
		if(ValidatorUtil.isEmpty(projetos) && ValidatorUtil.isEmpty(programasPromotor))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS_2);
		
		return LISTAGEM;
	}
	
	public String listar(){
		
		reset();
		
		return LISTAGEM;
	}
	
	public String cancelar(){
		
		return null;
	}
	
	public void carregarDadosCoordenador(){
		coordenadorPromotora.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class)
				.findByPessoaTipoIdentificador(coordenadorPromotora.getPessoa().getId(), TipoIdentificadorRegistrado.CPF));
		coordenadorPromotora.getPessoa().setCorreioEletronico(new CorreioEletronico());
		coordenadorPromotora.getPessoa().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class)
				.findEmailPrincipal(coordenadorPromotora.getPessoa().getId()));
	}
	
	public String voltarListagem(){
		reset();
		
		return LISTAGEM;
	}
	
	public String cadastrar() throws DAOException, NegocioException{
		
		if(!validateCalendario()){
			return listar();
		}
		
		if(!validate()){
			return null;
		}
		
		coordenadorPromotora.setCoordenadorPromotora(true);
		obj.setCoordenadorPromotora(coordenadorPromotora);
		obj.setPrograma(programaPromotor);
		obj.setIesPromotora(getUsuarioLogado().getIes());
		obj.setTipo(tipoProjeto);
		obj.setCalendario(calendario);
		
		processador.cadastrar(obj, isModuloProReitor());
		
		addMensagemInformacao("O Projeto foi cadastrado com sucesso!");
		addMensagemAviso("Este é seu comprovante de solicitação de Projeto Minter/Dinter que contém os dados necessários para alteração e acompanhamento do projeto. " +
				"Uma cópia deste comprovante foi enviada para o endereço de e-mail utilizado no cadastro");
				
		return redirect(COMPROVANTE);
	}
	
	public boolean validateCalendario(){
		
		ListaMensagens lista = new ListaMensagens();
		
		if(!isProjetoEmDiligenciaTecnica()){
			
			if (programaPromotor.getModalidade().isAcademica())
				calendario = getDao(CalendarioMinterDinterDao.class).findCalendarioMinterDinterAcademicoVigente();
			else if (programaPromotor.getModalidade().isProfissional())
				calendario = getDao(CalendarioMinterDinterDao.class).findCalendarioMinterDinterProfissionalVigente();
			
			if(ValidatorUtil.isEmpty(calendario)){
				lista.addErro("Não existe um calendário de projeto vigente.");
			}
		}
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public boolean validate(){
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(programaPromotor, "Programa Promotor", lista);
		ValidatorUtil.validateRequired(coordenadorPromotora.getPessoa(), "Coordenador do Projeto", lista);
		
		List<CursoConceito> conceitos = getDao(CursoConceitoDao.class).findByPrograma(programaPromotor.getId());
		Map<Long,Integer> mapaConceitos = new HashMap<Long,Integer>();
		
		if (ValidatorUtil.validateRequired(tipoProjeto, "Tipo do Projeto",lista)) {
			List<Integer> tipos = new ArrayList<Integer>();
			String tipoSelecionado = "";
			
			if (ValidatorUtil.isNotEmpty(conceitos)){
				boolean podeSubmeterProjeto = true;
				for (CursoConceito cc : conceitos){
					mapaConceitos.put(cc.getCurso().getGrauAcademico().getId(), cc.getNrConceito());
					
					if( (tipoProjeto.getId() == TipoMinterDinter.PCI_MINTER || tipoProjeto.getId() == TipoMinterDinter.PCI_MINTER_INTERNACIONAL) 
							&& ((mapaConceitos.containsKey(GrauAcademico.MESTRADO_ACADEMICO) 
									|| mapaConceitos.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL))
										&& cc.getNrConceito() < MINIMO_CONCEITO_SUBMISSAO_MESTRADO))
						podeSubmeterProjeto = false;
					else if( (tipoProjeto.getId() == TipoMinterDinter.PCI_DINTER || tipoProjeto.getId() == TipoMinterDinter.PCI_DINTER_INTERNACIONAL)
								&& (mapaConceitos.containsKey(GrauAcademico.DOUTORADO) 
										|| mapaConceitos.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL))
											&& cc.getNrConceito() < MINIMO_CONCEITO_SUBMISSAO_DOUTORADO)
						podeSubmeterProjeto = false;
				}
				
				if (!podeSubmeterProjeto)
					lista.addErro("A nota mínima para submeter projetos Minter/Dinter é " + MINIMO_CONCEITO_SUBMISSAO_MESTRADO 
							+ " para o nível de mestrado e " + MINIMO_CONCEITO_SUBMISSAO_DOUTORADO + " para o nível de doutorado.");
			} else {
				lista.addErro("Não foram encontrados conceitos para o programa "+programaPromotor.getDescricao());
			}
			
			if (tipoProjeto.getId() == TipoMinterDinter.PCI_MINTER || tipoProjeto.getId() == TipoMinterDinter.PCI_MINTER_INTERNACIONAL) {

//				Removido conforme pedido da HU #58992 no redmine

//				tipos.add(TipoMinterDinter.MINTER);
//				tipos.add(TipoMinterDinter.MINTER_DINTER);
//				tipos.add(TipoMinterDinter.MINTER_INTERNACIONAL);
//				tipos.add(TipoMinterDinter.PCI_MINTER);
//				tipos.add(TipoMinterDinter.PCI_MINTER_INTERNACIONAL);
//				tipos.add(TipoMinterDinter.PCI_MESTRADO);
//				tipos.add(TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL);
//				tipoSelecionado = getGenericDao().findByPrimaryKey(TipoMinterDinter.class, tipoProjeto.getId()).getDenominacao();
				
//				int qtdProgramasAtivos = getDao(PropostaMinterDinterDao.class).qtdProgramasMinterDinterAtivoByTiposPrograma(programaPromotor.getId(), tipos);
//				if(qtdProgramasAtivos > 0 && ((mapaConceitos.get(GrauAcademico.MESTRADO_ACADEMICO) != null && mapaConceitos.get(GrauAcademico.MESTRADO_ACADEMICO)  < 6)
//						|| (mapaConceitos.get(GrauAcademico.MESTRADO_PROFISSIONAL) != null && mapaConceitos.get(GrauAcademico.MESTRADO_PROFISSIONAL) < 6)))
//					lista.addErro("O programa promotor já possui projeto do tipo " + tipoSelecionado + " em andamento.");
				
//				if(qtdProgramasAtivos == 2)
//					lista.addErro("O programa promotor já atingiu a quantidade máxima de projetos por programa.");

//				int qtdPropostas = getDao(PropostaMinterDinterDao.class).qtdProjetoTipos(programaPromotor.getId(), tipos);
//
//				if (qtdPropostas == MAXIMA_QUANTIDADE_PROJETOS)
//					lista.addErro("O programa promotor já atingiu a quantidade máxima de propostas por programa.");
//
//				if(qtdPropostas > 0 && ((mapaConceitos.get(GrauAcademico.MESTRADO_ACADEMICO) != null && mapaConceitos.get(GrauAcademico.MESTRADO_ACADEMICO)  < 6)
//						|| (mapaConceitos.get(GrauAcademico.MESTRADO_PROFISSIONAL) != null && mapaConceitos.get(GrauAcademico.MESTRADO_PROFISSIONAL) < 6)))
//					lista.addErro("O programa promotor já atingiu a quantidade máxima de propostas por programa.");
				
				if (!mapaConceitos.containsKey(GrauAcademico.MESTRADO_ACADEMICO) && !mapaConceitos.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL))
					lista.addErro("Para criar um Projeto do tipo Minter, o Programa Promotor precisa ter curso de Mestrado Acadêmico ou Profissional");
				
			} else if (tipoProjeto.getId() == TipoMinterDinter.PCI_DINTER || tipoProjeto.getId() == TipoMinterDinter.PCI_DINTER_INTERNACIONAL) {
				
//				tipos.add(TipoMinterDinter.DINTER);
//				tipos.add(TipoMinterDinter.MINTER_DINTER);
//				tipos.add(TipoMinterDinter.DINTER_INTERNACIONAL);
//				tipos.add(TipoMinterDinter.PCI_DINTER);
//				tipos.add(TipoMinterDinter.PCI_DINTER_INTERNACIONAL);
//				tipos.add(TipoMinterDinter.PCI_DOUTORADO);
//				tipos.add(TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL);
//				tipoSelecionado = getGenericDao().findByPrimaryKey(TipoMinterDinter.class, tipoProjeto.getId()).getDenominacao();
				
//				int qtdProgramasAtivos = getDao(PropostaMinterDinterDao.class).qtdProgramasMinterDinterAtivoByTiposPrograma(programaPromotor.getId(), tipos);
//
//				if(qtdProgramasAtivos > 0 && ((mapaConceitos.get(GrauAcademico.DOUTORADO) != null && mapaConceitos.get(GrauAcademico.DOUTORADO)  < 6)
//						|| (mapaConceitos.get(GrauAcademico.DOUTORADO_PROFISSIONAL) != null && mapaConceitos.get(GrauAcademico.DOUTORADO_PROFISSIONAL) < 6)))
//					lista.addErro("O programa promotor já possui projeto do tipo " + tipoSelecionado + " em andamento.");
				
//				if(qtdProgramasAtivos == MAXIMA_QUANTIDADE_PROJETOS)
//					lista.addErro("O programa promotor já atingiu a quantidade máxima de projetos por programa.");
				
				if (!mapaConceitos.containsKey(GrauAcademico.DOUTORADO) && !mapaConceitos.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL))
					lista.addErro("Para criar um Projeto do tipo Dinter, o Programa Promotor precisa ter curso de Doutorado");
				
//				int qtdPropostas = getDao(PropostaMinterDinterDao.class).qtdProjetoTipos(programaPromotor.getId(), tipos);
//
//				if (qtdPropostas == MAXIMA_QUANTIDADE_PROJETOS)
//					lista.addErro("O programa promotor já atingiu a quantidade máxima de propostas por programa.");
//
//				if(qtdPropostas > 0 && ((mapaConceitos.get(GrauAcademico.DOUTORADO) != null && mapaConceitos.get(GrauAcademico.DOUTORADO)  < 6)
//						|| (mapaConceitos.get(GrauAcademico.DOUTORADO_PROFISSIONAL) != null && mapaConceitos.get(GrauAcademico.DOUTORADO_PROFISSIONAL) < 6)))
//					lista.addErro("O programa promotor já atingiu a quantidade máxima de propostas por programa.");
			}
			
			if(!tipoProjeto.isTipoInternacional() && ValidatorUtil.isNotEmpty(coordenadorPromotora.getPessoa())) {
				Docente docente = getDao(DocenteDao.class)
						.findPermanenteByPessoaProgramaInstituicaoEnsino(coordenadorPromotora.getPessoa().getId(), programaPromotor.getId(), 0l);
				if(ValidatorUtil.isEmpty(docente))
					lista.addErro("O coordenador do programa promotor deve ser um docente permanente.");
			}
			
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public String selecionarProjeto(PropostaMinterDinter projeto) throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{

		if (projeto.getSituacao().getTipo().isEmDiligenciaTecnica() 
				&& !processador.isPermiteResponderDiligencia(projeto)){
			
			addMensagemErro("O prazo para resposta da diligência técnica solicitado a seu projeto foi expirado. " +
					"A plataforma automaticamente encaminhará seu caso para análise da CAPES.");
			return null;
		}
		
		iniciarOperacao();
		obj = getDao(PropostaMinterDinterDao.class).findProjetadaById(projeto.getId());
		obj.setSituacaoAnterior(getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAnteriorByProposta(obj.getId()));
		
		if (!validaCalendario(obj))
			return consultar();
		
		if (obj.getSituacao().getTipo().getId() == TipoSituacaoProjeto.PROJETO_CRIADO)
			processador.atualizarSituacao(projeto, TipoSituacaoProjeto.EM_PREENCHIMENTO, TipoSituacaoProjeto.EM_PREENCHIMENTO_DESC);
		
		projetoMBean.setUsuarioPublico(false);
		
		return projetoMBean.iniciar(obj);
	}
	
	/**
	 * Método que realiza validação relativa ao calendário na proposta
	 * 
	 * @param proposta
	 * @return
	 * @throws ParseException 
	 * @throws DAOException 
	 */
	private boolean validaCalendario(PropostaMinterDinter projeto) throws DAOException {
		String msg = "Não é possível acessar a solicitação, pois o prazo de envio para a projeto minter/dinter foi encerrado.";
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if(projeto.getSituacao().getTipo().isEmDiligenciaDocumental() || projeto.getSituacao().getTipo().isDiligenciaDocumentalRetornada()) {
			boolean existeClientelaProposta = getDao(PropostaMinterDinterDao.class).findPropostaClientela(projeto.getId());
			
			if(!existeClientelaProposta)
				erros.addErro("Não existe agenda ativa para avaliação do projeto.");
		} else {
			erros = calendarioHelper.validaPeriodoCalendarioSubmissaoProjeto(projeto, msg);
		}
		
		if(erros != null && !erros.isEmpty()){
			addMensagemErro(erros);
			return false;
		}
		
		return true;
	}
	
	public String remover(PropostaMinterDinter projeto) throws DAOException, NegocioException{
		
		processador.remover(projeto);
		addMensagemInformacao("O Projeto foi removido com sucesso!");
		
		reset();
		return consultar();
	}
	
	public boolean isPodeRemover(PropostaMinterDinter projeto){
		return (projeto.getSituacao() != null && projeto.getSituacao().getTipo() != null && (projeto.getSituacao().getTipo().getId() == TipoSituacaoProjeto.PROJETO_CRIADO || projeto.getSituacao().getTipo().getId() == TipoSituacaoProjeto.EM_PREENCHIMENTO));
	}
	
	public boolean isPodeAlterarCoordenador(){
		if (!(tipoProjeto.getId() == TipoMinterDinter.MINTER_INTERNACIONAL || tipoProjeto.getId() == TipoMinterDinter.DINTER_INTERNACIONAL))
			return true;
		else {
			mesmoCoordenador = true;
			coordenadorPromotora.setPessoa(getUsuarioLogado().getPessoaFisica());
			carregarDadosCoordenador();
		}
		
		return false;
	}
	
	public boolean isPodeEditar(PropostaMinterDinter projeto){
		
		return ((isModuloCoordenadorPrograma() 
					&& projeto.getPrograma().getId() == getUsuarioLogado().getCoordenador().getPrograma().getId())
						|| (isModuloProReitor()))
							&& (projeto.getSituacao().getTipo().isEmPreenchimento()
								|| projeto.getSituacao().getTipo().isRetornadaProReitoria()
								|| projeto.getSituacao().getTipo().isPendenteCoordenadorPrograma()
								|| projeto.getSituacao().getTipo().isProjetoCriado() 
								|| projeto.getSituacao().getTipo().isEmDiligenciaTecnica()
								|| projeto.getSituacao().getTipo().isEmDiligenciaDocumental()
								|| projeto.getSituacao().getTipo().isDiligenciaDocumentalRetornada());
	}
	
	/**
	 * Autocomplete com os docentes que podem ser coordenador do projeto Minter Dinter
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autoCompleteDocentes(String cpfNome) throws Exception{
		return toSelectItens(getDao(DocenteDao.class).findAutoCompleteDocentePermanentePrograma(cpfNome, programaPromotor.getId()), "relacionamentoPessoa.subPapel.pessoa.id", "relacionamentoPessoa.subPapel.pessoa.nomeCpf");
	}
	
	/**
	 * Retorna todos os programas do coordenador
	 * @return
	 */
	public List<SelectItem> getAllProgramasByCoordenador(){
		if(isModuloCoordenadorPrograma())
			return toSelectItens(getUsuarioLogado().getCoordenador().getProgramasIes(), "id", "descricao");
		else if(isModuloProReitor())
			return toSelectItens(getDao(ProgramaInstituicaoEnsinoDao.class).
					findProgramaIesGeralByIesPPG(
							Arrays.asList(getUsuarioLogado().getProReitor().getProgramaIes().getInstituicaoEnsino().getId()), 0l, true, true),
					"id", "descricao");
		
		return null;
	}
	
	public List<SelectItem> getAllTiposMinterDinter(){
		return toSelectItens(getGenericDao().findAll(TipoMinterDinter.class, "denominacao", "asc"), "id", "denominacao");
	}
	
	public List<SelectItem> getTiposMinterDinter(){
		
		boolean temMestrado = false;
		boolean temDoutorado = false;
		List<CursoConceito> conceitos = getDao(CursoConceitoDao.class).findByPrograma(programaPromotor.getId());
		for (CursoConceito cc : conceitos){
			if (cc.getCurso().getGrauAcademico().isMestradoAcademico() || cc.getCurso().getGrauAcademico().isMestradoProfissional())
				temMestrado = true;
			else if (cc.getCurso().getGrauAcademico().isDoutoradoAcademicoOrProfissional())
				temDoutorado = true;
		}
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(0,"-- SELECIONE --"));
		if (temMestrado){
			itens.add(new SelectItem(TipoMinterDinter.PCI_MINTER, "PCI - Minter"));
			itens.add(new SelectItem(TipoMinterDinter.PCI_MINTER_INTERNACIONAL, "PCI - Minter Internacional"));
		}
		if (temDoutorado){
			itens.add(new SelectItem(TipoMinterDinter.PCI_DINTER, "PCI - Dinter"));
			itens.add(new SelectItem(TipoMinterDinter.PCI_DINTER_INTERNACIONAL, "PCI - Dinter Internacional"));
		}

		return itens;
	}
	
	public List<SelectItem> getSituacoes() throws DAOException{
		return toSelectItens(getGenericDao().findAllNotSit(TipoSituacaoProjeto.class, "nome", "asc"), "id", "nome");
	}
	
	public boolean isProjetoEmDiligenciaTecnica(){
		if (obj.getSituacao() == null)
			return false;
		
		return obj.getSituacao().getTipo().isEmDiligenciaTecnica() 
				|| (ValidatorUtil.isNotEmpty(obj.getSituacaoAnterior()) && obj.getSituacaoAnterior().getTipo().isEmDiligenciaTecnica());
	}
	
	public String getTituloConceito(){
		for (Curso c : objView.getPrograma().getCursos()){
			if (objView.getTipo().isMestrado() && c.getGrauAcademico().isMestradoAcademico())
				return "Conceito do curso de Mestrado do programa:";
			else if (objView.getTipo().isDoutorado() && c.getGrauAcademico().isDoutorado()) 
				return "Conceito do curso de Doutorado do programa:";
			
		}
		return "Conceito do Curso:";
	}
	
	public String getConceitoCurso(){
		for (Curso c : objView.getPrograma().getCursos()){
			if (objView.getTipo().isMestrado() && c.getGrauAcademico().isMestradoAcademico()){
				return c.getCsConceito();
			}else if (objView.getTipo().isDoutorado() && c.getGrauAcademico().isDoutorado()){ 
				return c.getCsConceito();
			}
		}
		return null;
	}
	
	public String getDataRecomendacao(){
		Date dataRecomendacao = null;
		for (Curso c : objView.getPrograma().getCursos()){
			if (objView.getTipo().isMestrado() && c.getGrauAcademico().isMestradoAcademico()){
				dataRecomendacao = c.getDataRecomendacao();
				break;
			} else if (objView.getTipo().isDoutorado() && c.getGrauAcademico().isDoutorado()) {
				dataRecomendacao = c.getDataRecomendacao();
				break;
			}
		}
		return StringUtil.formataData(dataRecomendacao);
	}
	
	public void atualizarDadosCoordenador() {
		if(tipoProjeto.getId() != 0 && tipoProjeto.isTipoInternacional()) {
			mesmoCoordenador = true;
			CoordenadorPrograma coord = getDao(CoordenadorProgramaDao.class).findCoordenadorProgramaVigenteByProgramaIes(programaPromotor.getId(), 0l, 0l);
			
			if(ValidatorUtil.isNotEmpty(coord))
				coordenadorPromotora.setPessoa(coord.getPessoa());
			else
				coordenadorPromotora.setPessoa(new PessoaFisica());
		}
	}
	
	public String gerarReciboComprobatorio(PropostaMinterDinter projeto) throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{

		iniciarOperacao();
		obj = getDao(PropostaMinterDinterDao.class).findProjetadaById(projeto.getId());
		
		return redirect(RECIBO);
	}
	
	public boolean isPermiteGerarRecibo(PropostaMinterDinter projeto){
		return projeto.getSituacao().getTipo().getId() != TipoSituacaoProjeto.EM_PREENCHIMENTO 
					&& projeto.getSituacao().getTipo().getId() != TipoSituacaoProjeto.PROJETO_CRIADO;
	}
	
	public String getTextoSituacaoRecibo(){
		if(getModuloAtual() == Modulo.PORTAL_COORDENADOR_PPG)
			return "foi enviado para homologação da pró-retoria com sucesso.";
		else
			return "foi encaminhado para avaliação com sucesso.";
	}
	
	public String getAnoInicioPrograma(){
		return StringUtil.formataData(getDao(ProgramaDao.class).findDataRecomendacao(objView.getPrograma().getId()));
	}
	
	public TipoMinterDinter getTipoProjeto() {
		return tipoProjeto;
	}

	public void setTipoProjeto(TipoMinterDinter tipoProjeto) {
		this.tipoProjeto = tipoProjeto;
	}

	public Programa getProgramaPromotor() {
		return programaPromotor;
	}

	public void setProgramaPromotor(Programa programaPromotor) {
		this.programaPromotor = programaPromotor;
	}

	public boolean isMesmoCoordenador() {
		return mesmoCoordenador;
	}

	public void setMesmoCoordenador(boolean mesmoCoordenador) {
		this.mesmoCoordenador = mesmoCoordenador;
	}

	public long getNumConsulta() {
		return numConsulta;
	}

	public void setNumConsulta(long numConsulta) {
		this.numConsulta = numConsulta;
	}

	public long getAnoConsulta() {
		return anoConsulta;
	}

	public void setAnoConsulta(long anoConsulta) {
		this.anoConsulta = anoConsulta;
	}

	public InstituicaoEnsino getIesReceptoraConsulta() {
		return iesReceptoraConsulta;
	}

	public void setIesReceptoraConsulta(InstituicaoEnsino iesReceptoraConsulta) {
		this.iesReceptoraConsulta = iesReceptoraConsulta;
	}

	public TipoMinterDinter getTipoConsulta() {
		return tipoConsulta;
	}

	public void setTipoConsulta(TipoMinterDinter tipoConsulta) {
		this.tipoConsulta = tipoConsulta;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckIesReceptora() {
		return checkIesReceptora;
	}

	public void setCheckIesReceptora(boolean checkIesReceptora) {
		this.checkIesReceptora = checkIesReceptora;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public List<PropostaMinterDinter> getProjetos() {
		return projetos;
	}

	public void setProjetos(List<PropostaMinterDinter> projetos) {
		this.projetos = projetos;
	}

	public TipoSituacaoProjeto getSituacao() {
		return situacao;
	}

	public void setSituacao(TipoSituacaoProjeto situacao) {
		this.situacao = situacao;
	}

	public ProgramaInstituicaoEnsino getProgramaConsulta() {
		return programaConsulta;
	}

	public void setProgramaConsulta(ProgramaInstituicaoEnsino programaConsulta) {
		this.programaConsulta = programaConsulta;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public CalendarioMinterDinter getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioMinterDinter calendario) {
		this.calendario = calendario;
	}
	
	public boolean isModuloCoordenador(){
		return (getModuloAtual() == Modulo.PORTAL_COORDENADOR_PPG);
	}
	
	public boolean isModuloProReitor(){
		return (getModuloAtual() == Modulo.PORTAL_PRO_REITOR);
	}
	
	public boolean isModuloGestaoMinterDinter(){
		return (getModuloAtual() == Modulo.GESTAO_MINTER_DINTER);
	}

	public List<ProgramaMinterDinter> getProgramasPromotor() {
		return programasPromotor;
	}

	public void setProgramasPromotor(List<ProgramaMinterDinter> programasPromotor) {
		this.programasPromotor = programasPromotor;
	}

	public CoordenadorMinterDinter getCoordenadorPromotora() {
		return coordenadorPromotora;
	}

	public void setCoordenadorPromotora(CoordenadorMinterDinter coordenadorPromotora) {
		this.coordenadorPromotora = coordenadorPromotora;
	}
	
	public boolean isProjetoInternacional() {
		return ValidatorUtil.isNotEmpty(tipoProjeto) && (tipoProjeto.getId() == TipoMinterDinter.PCI_DINTER_INTERNACIONAL 
				|| tipoProjeto.getId() == TipoMinterDinter.PCI_MINTER_INTERNACIONAL);
	}
	
}
