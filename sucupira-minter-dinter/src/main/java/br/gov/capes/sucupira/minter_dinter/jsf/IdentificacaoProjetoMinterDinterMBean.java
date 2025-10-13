package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dao.ProjetoMinterDinterAntigoDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.ProjetoMinterDinterAntigo;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorIdentificacaoProjetoMinterDinter;

/**
 * MBean responsável pelas informações de identificação dos projetos do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class IdentificacaoProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<PropostaMinterDinter> {
	
	private final static String FORM = "/gestao_minter_dinter/cadastro/formIdentificacaoProjetoMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formIdentificacaoProjetoMinterDinter";

	@EJB
	private ProcessadorIdentificacaoProjetoMinterDinter processador;
	
	/** Representa o conceito do programa promotor, ou seja, o maior conceito dos seus cursos */
	private long conceitoPrograma;
	
	/** Representa a data de recomendação do programa promotor */
	private Date dataRecomendacao;
	
	/** Indica o ano de início de funcionamento do programa promoto */
	private long anoInicio;
	
	/** Indica a quantidade de vagas previstas */
	private Long qtVagas;
	
	/** Indica a quantidade de vagas previstas para docentes da própria instituição receptora */
	private Long qtVagasDocentes;
	
	/** Indica se o programa promotor já submeteu projeto(s) minter/dinter */
	private boolean programaSubmeteuProjeto;
	
	/** Indica se a instituição receptora já foi atendida por projeto(s) minter/dinter */
	private boolean iesFoiAtendidaProjeto;

	/** Lista com os projetos Minter/Dinter que o programa promotor já submeteu */
	private List<PropostaMinterDinter> projetosPromotor;
	
	/** Lista com os programas Minter/Dinter que o programa promotor já submeteu */
	private List<ProgramaMinterDinter> programasPromotor;
	
	/** Lista com os projetos Minter/Dinter que a ies receptora já foi atendida */
	private List<PropostaMinterDinter> projetosReceptor;
	
	/** Lista com os programas Minter/Dinter que a ies receptora já foi atendida */
	private List<ProgramaMinterDinter> programasReceptor;
	
	/** Projeto antigo que esta sendo adicionado à lista de projetos em que o programa promotor já submeteu */
	private ProjetoMinterDinterAntigo projetoAntigoPromotor;
	
	/** Lista com os projetos antigos adicionados em que o programa promotor já submeteu */
	private List<ProjetoMinterDinterAntigo> projetosAntigosPromotor;
	
	/** Projeto antigo que esta sendo adicionado à lista de projetos em que a ies receptora já foi atendida */
	private ProjetoMinterDinterAntigo projetoAntigoReceptora;
	
	/** Lista com os projetos antigos adicionados em que a ies receptora já foi atendida */
	private List<ProjetoMinterDinterAntigo> projetosAntigosReceptora;
	
	/** Ies promotora do projeto antigo em que a ies receptora já foi atendida */
	private InstituicaoEnsino iesPromotoraProjetoAntigo;
	
	/** Indica os programas da instituição de ensino escolhida*/
	private List<SelectItem> programas;
	
	/** Label que diz se a nota é do programa todo, só mestrado ou só doutorado */
	private String labelConceito;
	
	private int indexAlteracaoPromotor;
	
	private boolean alteracaoProjetoAntigoPromotor;
	
	private int indexAlteracaoReceptora;
	
	private boolean alteracaoProjetoAntigoReceptora;
	
	private ProgramaMinterDinter programaMDView;
	
	private ProjetoMinterDinterAntigo projetoAntigoMDView;
	
	private PropostaMinterDinter projetoMDView;
	
	public void reset(){

		conceitoPrograma = 0;
		dataRecomendacao = null;
		anoInicio = 0;
		qtVagas = null;
		qtVagasDocentes = null;
		programaSubmeteuProjeto = false;
		iesFoiAtendidaProjeto = false;
		projetosPromotor = new ArrayList<PropostaMinterDinter>();
		projetosReceptor = new ArrayList<PropostaMinterDinter>();
		
		projetoAntigoPromotor = new ProjetoMinterDinterAntigo();
		projetoAntigoPromotor.setTipoSituacao(new TipoSituacaoProjeto());
		projetoAntigoPromotor.setTipo(new TipoMinterDinter());
		projetoAntigoPromotor.setIesReceptora(new InstituicaoEnsino());
		
		projetosAntigosPromotor = new ArrayList<ProjetoMinterDinterAntigo>();
		
		projetoAntigoReceptora = new ProjetoMinterDinterAntigo();
		projetoAntigoReceptora.setTipoSituacao(new TipoSituacaoProjeto());
		projetoAntigoReceptora.setTipo(new TipoMinterDinter());
		projetoAntigoReceptora.setPrograma(new Programa());
		
		projetosAntigosReceptora = new ArrayList<ProjetoMinterDinterAntigo>();
		iesPromotoraProjetoAntigo = new InstituicaoEnsino();
		programas = new ArrayList<SelectItem>();
		labelConceito = "Nota do Programa Promotor:";
		programasPromotor = new ArrayList<ProgramaMinterDinter>();
		programasReceptor = new ArrayList<ProgramaMinterDinter>();
		
		indexAlteracaoPromotor = -1;
		alteracaoProjetoAntigoPromotor = false;
		indexAlteracaoReceptora = -1;
		alteracaoProjetoAntigoReceptora = false;
		
		programaMDView = new ProgramaMinterDinter();
		projetoAntigoMDView = new ProjetoMinterDinterAntigo();
		projetoMDView = new PropostaMinterDinter();
	}
	
	@Override
	public String getTitulo() {
		return "Identificação do Projeto";
	}

	@Override
	public String iniciar() throws ArqException {

		reset();
		
		obj = getDao(PropostaMinterDinterDao.class).findProjetadaById(projeto.getId());
		obj.setProjetosAntigosPromotor(new ArrayList<ProjetoMinterDinterAntigo>());
		obj.setProjetosAntigosReceptora(new ArrayList<ProjetoMinterDinterAntigo>());
		
		qtVagas = obj.getQtVagasPrevistas();
		qtVagasDocentes = obj.getQtvagasDocentesPrevistas();
		
		List<CursoConceito> conceitos = getDao(CursoConceitoDao.class).findByPrograma(obj.getPrograma().getId());
		
		for (CursoConceito cc : conceitos)
			if (cc.getNrConceito() > conceitoPrograma)
				conceitoPrograma = cc.getNrConceito();
			
		if (obj.getTipo().getId() == TipoMinterDinter.MINTER || obj.getTipo().getId() == TipoMinterDinter.MINTER_INTERNACIONAL)
			labelConceito = "Nota de Mestrado do Programa Promotor:";
		else if (obj.getTipo().getId() == TipoMinterDinter.DINTER || obj.getTipo().getId() == TipoMinterDinter.DINTER_INTERNACIONAL)
			labelConceito = "Nota de Doutorado do Programa Promotor:";

		dataRecomendacao = getDao(ProgramaDao.class).findDataRecomendacao(obj.getPrograma().getId());
		Date inicioFuncionamento = getDao(ProgramaDao.class).findDataInicioFuncionamento(obj.getPrograma().getId());
		if (inicioFuncionamento != null)
			anoInicio = CalendarUtil.getAno(inicioFuncionamento);
		
		projetosPromotor = getDao(PropostaMinterDinterDao.class).findOutrasPropostasByPrograma(obj.getPrograma().getId(), obj.getId());
		if (ValidatorUtil.isNotEmpty(obj.getIesReceptora()))
			projetosReceptor = getDao(PropostaMinterDinterDao.class).findOutrasPropostasByIesReceptora(obj.getIesReceptora().getId(), obj.getId());
		
		projetosAntigosPromotor = getDao(ProjetoMinterDinterAntigoDao.class).findProjetosSubmetidosByProjetoMinterDinter(obj.getId());
		projetosAntigosReceptora = getDao(ProjetoMinterDinterAntigoDao.class).findProjetosImplantadosByProjetoMinterDinter(obj.getId());
		
		List<ProgramaMinterDinter> pp = getDao(ProgramaMinterDinterDao.class).findByPrograma(obj.getPrograma().getId(), null);
		List<ProgramaMinterDinter> pr = new ArrayList<ProgramaMinterDinter>();
		if (ValidatorUtil.isNotEmpty(obj.getIesReceptora()))
			pr = getDao(ProgramaMinterDinterDao.class).findGeral(false,null,0, null, 0, 0, 0, obj.getIesReceptora().getId(), null, null, 0, null);
		
		for (ProgramaMinterDinter p : pp){
			boolean jaAdd = false;
			for (PropostaMinterDinter pro : projetosPromotor){
				if (p.getCodigoProposta().trim().equals(pro.getNumeroAno().trim()))
					jaAdd = true;
			}
			if (!jaAdd)
				programasPromotor.add(p);
		}
		
		for (ProgramaMinterDinter p : pr){
			boolean jaAdd = false;
			for (PropostaMinterDinter pro : projetosReceptor){
				if (p.getCodigoProposta().trim().equals(pro.getNumeroAno().trim()))
					jaAdd = true;
			}
			if (!jaAdd)
				programasReceptor.add(p);
		}

		iesFoiAtendidaProjeto = !ValidatorUtil.isEmpty(projetosReceptor) || !ValidatorUtil.isEmpty(projetosAntigosReceptora) || !ValidatorUtil.isEmpty(programasReceptor);
		programaSubmeteuProjeto = !ValidatorUtil.isEmpty(projetosPromotor) || !ValidatorUtil.isEmpty(projetosAntigosPromotor) || !ValidatorUtil.isEmpty(programasPromotor);
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	public void visualizarProjeto(PropostaMinterDinter projeto){
		projetoMDView = projeto;
	}
	
	public void visualizarPrograma(ProgramaMinterDinter programa){
		programaMDView = programa;
	}
	
	public void visualizarAntigos(ProjetoMinterDinterAntigo projetoAntigo){
		projetoAntigoMDView = projetoAntigo;
	}
	
	public void visualizar(PropostaMinterDinter projeto, ProjetoMinterDinterAntigo projetoAntigo, ProgramaMinterDinter programa) throws DAOException{
		
	}
	
	public void iniciarProjetoSubmetido(AjaxBehaviorEvent e){
		projetoAntigoPromotor = new ProjetoMinterDinterAntigo();
		projetoAntigoPromotor.setTipoSituacao(new TipoSituacaoProjeto());
		projetoAntigoPromotor.setTipo(new TipoMinterDinter());
		projetoAntigoPromotor.setIesReceptora(new InstituicaoEnsino());
	}
	
	public void iniciarProjetoReceptora(AjaxBehaviorEvent e){
		projetoAntigoReceptora = new ProjetoMinterDinterAntigo();
		projetoAntigoReceptora.setTipoSituacao(new TipoSituacaoProjeto());
		projetoAntigoReceptora.setTipo(new TipoMinterDinter());
		projetoAntigoReceptora.setPrograma(new Programa());
		iesPromotoraProjetoAntigo = new InstituicaoEnsino();
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		erros = new ListaMensagens();
		
		PropostaMinterDinter proposta = getDao(PropostaMinterDinterDao.class).findDadosDescricaoOrientacaoCronogramaProjeto(projetoMBean.getObj().getId());
		
		ValidatorUtil.validateRequired(proposta.getQtVagasPrevistas(), erros, 
				String.format(MensagensArquitetura.CAMPO_MAIOR_ZERO, "Número Total de Vagas Previstas"));
		ValidatorUtil.validateRequired(proposta.getQtvagasDocentesPrevistas(), erros, 
				String.format(MensagensArquitetura.CAMPO_MAIOR_ZERO, "Número de Vagas Previstas para Docentes da Própria Instituição Receptora"));
		
		if(proposta.getQtvagasDocentesPrevistas() > proposta.getQtVagasPrevistas())
			erros.addErro("O número de vagas previstas para docentes da própria instituição receptora não pode ser maior que o número total de vagas previstas.");
		
		return erros;
	}

	@Override
	public String cadastrar() throws ArqException {
		
		obj.setQtVagasPrevistas(qtVagas);
		obj.setQtvagasDocentesPrevistas(qtVagasDocentes);
		
		if (programaSubmeteuProjeto)
			obj.setProjetosAntigosPromotor(projetosAntigosPromotor);
		
		if (iesFoiAtendidaProjeto)
			obj.setProjetosAntigosReceptora(projetosAntigosReceptora);
		
		processador.cadastrar(obj);
		
		return null;
	}
	
	public List<SelectItem> getSituacoes() throws DAOException{

		return toSelectItens(getGenericDao().findAll(TipoSituacaoProjeto.class, "nome", "asc"), "id", "nome");
	}

	public List<SelectItem> getAllTiposMinterDinter(){
		List<TipoMinterDinter> itens = new ArrayList<TipoMinterDinter>();
		itens.add(new TipoMinterDinter(TipoMinterDinter.MINTER, "Minter"));
		itens.add(new TipoMinterDinter(TipoMinterDinter.DINTER, "Dinter"));
		itens.add(new TipoMinterDinter(TipoMinterDinter.MINTER_INTERNACIONAL, "Minter Internacional"));
		itens.add(new TipoMinterDinter(TipoMinterDinter.DINTER_INTERNACIONAL, "Dinter Internacional"));
		
		return toSelectItens(itens, "id", "denominacao");
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramasPromotora(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception {
		
		if(iesPromotoraProjetoAntigo != null && iesPromotoraProjetoAntigo.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(iesPromotoraProjetoAntigo.getId(), true, true), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	public ListaMensagens validateInserirReceptora(){
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(projetoAntigoReceptora.getTipo(), "Nível", lista);
		ValidatorUtil.validateRequired(projetoAntigoReceptora.getDhInicioCurso(), "Data de Início do Curso Ofertado", lista);
		ValidatorUtil.validateRequired(projetoAntigoReceptora.getDhFimCurso(), "Data de Término do Curso Ofertado", lista);
		ValidatorUtil.validaOrdemTemporalDatas(projetoAntigoReceptora.getDhInicioCurso(), projetoAntigoReceptora.getDhFimCurso(), true, "Período do Curso Ofertado", lista);
		ValidatorUtil.validateRequired(iesPromotoraProjetoAntigo, "Instituição de Ensino Promotora", lista);
		ValidatorUtil.validateRequired(projetoAntigoReceptora.getPrograma(), "Programa Promotor", lista);
		
		addMensagens(lista);
		
		return lista;
	}
	
	public ListaMensagens validateInserirPromotor(){
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(projetoAntigoPromotor.getTipo(), "Nível", lista);
		ValidatorUtil.validateRequired(projetoAntigoPromotor.getIesReceptora(), "Instituição de Ensino Receptora", lista);		
		if (projetoAntigoPromotor.isProjetoAprovado()){
			ValidatorUtil.validateRequired(projetoAntigoPromotor.getQtVagasOfertadas(),lista,String.format(MensagensArquitetura.CAMPO_MAIOR_ZERO, "Número Total de Vagas Ofertadas"));
			ValidatorUtil.validateRequired(projetoAntigoPromotor.getDhSubmissao(), "Data de Submissão do Projeto", lista);
			ValidatorUtil.validateRequired(projetoAntigoPromotor.getDhInicioCurso(), "Data de Início do Curso Ofertado", lista);
			ValidatorUtil.validateRequired(projetoAntigoPromotor.getDhFimCurso(), "Data de Término do Curso Ofertado", lista);
			ValidatorUtil.validaOrdemTemporalDatas(projetoAntigoPromotor.getDhInicioCurso(), projetoAntigoPromotor.getDhFimCurso(), true, "Período do Curso Ofertado", lista);
			ValidatorUtil.validateRequired(projetoAntigoPromotor.getDescricaoExecucao(), "Descrição da execução do projeto", lista);		
		}
		
		if(programaSubmeteuProjeto && !projetoAntigoPromotor.getDhSubmissao().before(projetoAntigoPromotor.getDhInicioCurso()))
			lista.addErro("A data de início do curso ofertado deve ser posterior a data de submissão do projeto");
			
		return lista;
	}
	
	public void cancelarAlterarProjetoPromotor(AjaxBehaviorEvent e){
		
		projetoAntigoPromotor = new ProjetoMinterDinterAntigo();
		projetoAntigoPromotor.setTipoSituacao(new TipoSituacaoProjeto());
		projetoAntigoPromotor.setTipo(new TipoMinterDinter());
		projetoAntigoPromotor.setIesReceptora(new InstituicaoEnsino());
		alteracaoProjetoAntigoPromotor = false;
	}	
	
	public void inserirProjetoAntigoPromotor(AjaxBehaviorEvent e) throws DAOException{
		
		ListaMensagens lista = validateInserirPromotor();
		if (!lista.isEmpty()){
			for (String msg : lista.toListString())
				addMensagemErroAjax(msg, e.getComponent().getClientId());
			return;
		}
		
		projetoAntigoPromotor.setTipoSituacao(null);
		
		if (projetoAntigoPromotor.getId() != 0){
			int index = -1;
			for (int i = 0 ; i < projetosAntigosPromotor.size() ; i++){
				if (projetosAntigosPromotor.get(i).getId() == projetoAntigoPromotor.getId()){
					index = i;
					break;
				}
			}
			if (index < 0){
				addMensagemErroAjax("Não foi possível alterar o projeto selecionado. Por favor, tente novamente.", e.getComponent().getClientId());
				return;
			} else {
				projetosAntigosPromotor.set(index, projetoAntigoPromotor);
			}
			addMensagemInformacaoAjax("Projeto alterado com sucesso.", e.getComponent().getClientId());
		} else {
			if (indexAlteracaoPromotor > -1){
				int index = recuperarIndiceProjetoPromotora(projetoAntigoPromotor);
				if (indexAlteracaoPromotor == index || index == -1){
					projetosAntigosPromotor.set(indexAlteracaoPromotor, projetoAntigoPromotor);
					addMensagemInformacaoAjax("Projeto alterado com sucesso.", e.getComponent().getClientId());
				} else if (index > -1){
					addMensagemErroAjax("Já existe outro projeto adicionado com as mesmas informações.", e.getComponent().getClientId());
					return;
				}
			} else {
				if (recuperarIndiceProjetoPromotora(projetoAntigoPromotor) > -1){
					addMensagemErroAjax("Já existe outro projeto adicionado com as mesmas informações.", e.getComponent().getClientId());
					return;
				} else {
					projetosAntigosPromotor.add(projetoAntigoPromotor);
					addMensagemInformacaoAjax("Projeto adicionado com sucesso.", e.getComponent().getClientId());
				}
			}
			indexAlteracaoPromotor = -1;
			
		}
		
		projetoAntigoPromotor = new ProjetoMinterDinterAntigo();
		projetoAntigoPromotor.setTipoSituacao(new TipoSituacaoProjeto());
		projetoAntigoPromotor.setTipo(new TipoMinterDinter());
		projetoAntigoPromotor.setIesReceptora(new InstituicaoEnsino());
		alteracaoProjetoAntigoPromotor = false;

	}
	
	private int recuperarIndiceProjetoPromotora(ProjetoMinterDinterAntigo projetoAntigo){
		int index = -1;
		for (int i = 0 ; i < projetosAntigosPromotor.size() ; i++){
			if (projetoAntigo.getId() != 0){
				if(projetosAntigosPromotor.get(i).getId() == projetoAntigo.getId()){
					index = i;
					break;
				}
			} else {
				if(projetosAntigosPromotor.get(i).getIesReceptora().equals(projetoAntigo.getIesReceptora())
						&& projetosAntigosPromotor.get(i).isProjetoAprovado() == projetoAntigo.isProjetoAprovado()
						&& projetosAntigosPromotor.get(i).getTipo().equals(projetoAntigo.getTipo())){
					if (projetoAntigo.isProjetoAprovado()){
						if (projetosAntigosPromotor.get(i).getDhSubmissao().equals(projetoAntigo.getDhSubmissao())
								&& projetosAntigosPromotor.get(i).getDhInicioCurso().equals(projetoAntigo.getDhInicioCurso())
								&& projetosAntigosPromotor.get(i).getDhFimCurso().equals(projetoAntigo.getDhFimCurso())
								&& projetosAntigosPromotor.get(i).getQtVagasOfertadas() == projetoAntigo.getQtVagasOfertadas()){
								index = i;
								break;
						}
					} else {
						index = i;
						break;
					}
				}
			}
		}
		
		return index;
	}
	
	public void alterarPromotora(ProjetoMinterDinterAntigo projetoAntigo) throws DAOException{
		indexAlteracaoPromotor = recuperarIndiceProjetoPromotora(projetoAntigo);
		if (indexAlteracaoPromotor > -1){
			projetoAntigoPromotor = CloneUtil.cloneCloneable(projetoAntigo);
			alteracaoProjetoAntigoPromotor = true;
		}
		
	}
	
	public void removerPromotora(ProjetoMinterDinterAntigo projetoAntigo) throws DAOException{
		int index = recuperarIndiceProjetoPromotora(projetoAntigo);
		if (index > -1) {
			projetosAntigosPromotor.remove(index);
			if (indexAlteracaoPromotor == index)
				indexAlteracaoPromotor = -1;
		}

		
	}

	public void cancelarAlterarProjetoReceptor(AjaxBehaviorEvent e){

		projetoAntigoReceptora = new ProjetoMinterDinterAntigo();
		projetoAntigoReceptora.setTipoSituacao(new TipoSituacaoProjeto());
		projetoAntigoReceptora.setTipo(new TipoMinterDinter());
		projetoAntigoReceptora.setPrograma(new Programa());
		alteracaoProjetoAntigoReceptora = false;
		
		iesPromotoraProjetoAntigo = new InstituicaoEnsino();

	}
	
	public void inserirProjetoAntigoReceptora(AjaxBehaviorEvent e) throws DAOException{
		
		ListaMensagens lista = validateInserirReceptora();
		if (!lista.isEmpty()){
			for (String msg : lista.toListString())
				addMensagemErroAjax(msg, e.getComponent().getClientId());
			return;
		}
		
		projetoAntigoReceptora.setPrograma(getDao(ProgramaDao.class).findNomePrograma(projetoAntigoReceptora.getPrograma().getId()));
		projetoAntigoReceptora.getPrograma().setIesPrincipal(getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(iesPromotoraProjetoAntigo.getId()));
		projetoAntigoReceptora.setTipoSituacao(null);
		
		if (projetoAntigoReceptora.getId() != 0){
			int index = -1;
			for (int i = 0 ; i < projetosAntigosReceptora.size() ; i++){
				if (projetosAntigosReceptora.get(i).getId() == projetoAntigoReceptora.getId()){
					index = i;
					break;
				}
			}
			if (index < 0){
				addMensagemErroAjax("Não foi possível alterar o projeto selecionado. Por favor, tente novamente.", e.getComponent().getClientId());
				return;
			} else {
				projetosAntigosReceptora.set(index, projetoAntigoReceptora);
			}
			addMensagemInformacaoAjax("Projeto alterado com sucesso.", e.getComponent().getClientId());
		} else {
			if (indexAlteracaoReceptora > -1){
				int index = recuperarIndiceProjetoReceptora(projetoAntigoReceptora);
				if (indexAlteracaoReceptora == index || index == -1){
					projetosAntigosReceptora.set(indexAlteracaoReceptora, projetoAntigoReceptora);
					addMensagemInformacaoAjax("Projeto alterado com sucesso.", e.getComponent().getClientId());
				} else if (index > -1){
					addMensagemErroAjax("Já existe outro projeto adicionado com as mesmas informações.", e.getComponent().getClientId());
					return;
				}
			} else {
				if (recuperarIndiceProjetoReceptora(projetoAntigoReceptora) > -1){
					addMensagemErroAjax("Já existe outro projeto adicionado com as mesmas informações.", e.getComponent().getClientId());
					return;
				} else {
					projetosAntigosReceptora.add(projetoAntigoReceptora);
					addMensagemInformacaoAjax("Projeto adicionado com sucesso.", e.getComponent().getClientId());
				}
			}
			indexAlteracaoReceptora = -1;
			
		}
		
		projetoAntigoReceptora = new ProjetoMinterDinterAntigo();
		projetoAntigoReceptora.setTipoSituacao(new TipoSituacaoProjeto());
		projetoAntigoReceptora.setTipo(new TipoMinterDinter());
		projetoAntigoReceptora.setPrograma(new Programa());
		iesPromotoraProjetoAntigo = new InstituicaoEnsino();
	}
	
	private int recuperarIndiceProjetoReceptora(ProjetoMinterDinterAntigo projetoAntigo){
		int index = -1;
		for (int i = 0 ; i < projetosAntigosReceptora.size() ; i++){
			if (projetoAntigo.getId() != 0){
				if(projetosAntigosReceptora.get(i).getId() == projetoAntigo.getId()){
					index = i;
					break;
				}
			} else {
				if(projetosAntigosReceptora.get(i).getPrograma().equals(projetoAntigo.getPrograma())
						&& projetosAntigosReceptora.get(i).getTipo().equals(projetoAntigo.getTipo())){
					if (projetoAntigo.isProjetoAprovado()){
						if (projetosAntigosReceptora.get(i).getDhInicioCurso().equals(projetoAntigo.getDhInicioCurso())
								&& projetosAntigosReceptora.get(i).getDhFimCurso().equals(projetoAntigo.getDhFimCurso())
								&& projetosAntigosReceptora.get(i).getQtVagasOfertadas() == projetoAntigo.getQtVagasOfertadas()){
								index = i;
								break;
						}
					} else {
						index = i;
						break;
					}
				}
			}
		}
		
		return index;
	}
	
	public void alterarReceptora(ProjetoMinterDinterAntigo projetoAntigo) throws DAOException{
		indexAlteracaoReceptora = recuperarIndiceProjetoReceptora(projetoAntigo);
		if (indexAlteracaoReceptora > -1){
			projetoAntigoReceptora = CloneUtil.cloneCloneable(projetoAntigo);
			iesPromotoraProjetoAntigo = projetoAntigoReceptora.getPrograma().getIesPrincipal();
			alteracaoProjetoAntigoReceptora = true;
		}
		
	}
	
	public void removerReceptora(ProjetoMinterDinterAntigo projetoAntigo) throws DAOException{
		int index = recuperarIndiceProjetoReceptora(projetoAntigo);
		if (index > -1) {
			projetosAntigosReceptora.remove(index);
			if (indexAlteracaoReceptora == index)
				indexAlteracaoReceptora = -1;
		}
		
	}
	
	public long getConceitoPrograma() {
		return conceitoPrograma;
	}

	public void setConceitoPrograma(long conceitoPrograma) {
		this.conceitoPrograma = conceitoPrograma;
	}

	public Date getDataRecomendacao() {
		return dataRecomendacao;
	}

	public void setDataRecomendacao(Date dataRecomendacao) {
		this.dataRecomendacao = dataRecomendacao;
	}

	public long getAnoInicio() {
		return anoInicio;
	}

	public void setAnoInicio(long anoInicio) {
		this.anoInicio = anoInicio;
	}

	public Long getQtVagas() {
		return qtVagas;
	}

	public void setQtVagas(Long qtVagas) {
		this.qtVagas = qtVagas;
	}

	public Long getQtVagasDocentes() {
		return qtVagasDocentes;
	}

	public void setQtVagasDocentes(Long qtVagasDocentes) {
		this.qtVagasDocentes = qtVagasDocentes;
	}

	public boolean isProgramaSubmeteuProjeto() {
		return programaSubmeteuProjeto;
	}

	public void setProgramaSubmeteuProjeto(boolean programaSubmeteuProjeto) {
		this.programaSubmeteuProjeto = programaSubmeteuProjeto;
	}

	public boolean isIesFoiAtendidaProjeto() {
		return iesFoiAtendidaProjeto;
	}

	public void setIesFoiAtendidaProjeto(boolean iesFoiAtendidaProjeto) {
		this.iesFoiAtendidaProjeto = iesFoiAtendidaProjeto;
	}


	public List<PropostaMinterDinter> getProjetosPromotor() {
		return projetosPromotor;
	}

	public void setProjetosPromotor(List<PropostaMinterDinter> projetosPromotor) {
		this.projetosPromotor = projetosPromotor;
	}

	public List<PropostaMinterDinter> getProjetosReceptor() {
		return projetosReceptor;
	}

	public void setProjetosReceptor(List<PropostaMinterDinter> projetosReceptor) {
		this.projetosReceptor = projetosReceptor;
	}

	public ProjetoMinterDinterAntigo getProjetoAntigoPromotor() {
		return projetoAntigoPromotor;
	}

	public void setProjetoAntigoPromotor(
			ProjetoMinterDinterAntigo projetoAntigoPromotor) {
		this.projetoAntigoPromotor = projetoAntigoPromotor;
	}

	public List<ProjetoMinterDinterAntigo> getProjetosAntigosPromotor() {
		return projetosAntigosPromotor;
	}

	public void setProjetosAntigosPromotor(
			List<ProjetoMinterDinterAntigo> projetosAntigosPromotor) {
		this.projetosAntigosPromotor = projetosAntigosPromotor;
	}

	public ProjetoMinterDinterAntigo getProjetoAntigoReceptora() {
		return projetoAntigoReceptora;
	}

	public void setProjetoAntigoReceptora(
			ProjetoMinterDinterAntigo projetoAntigoReceptora) {
		this.projetoAntigoReceptora = projetoAntigoReceptora;
	}

	public List<ProjetoMinterDinterAntigo> getProjetosAntigosReceptora() {
		return projetosAntigosReceptora;
	}

	public void setProjetosAntigosReceptora(
			List<ProjetoMinterDinterAntigo> projetosAntigosReceptora) {
		this.projetosAntigosReceptora = projetosAntigosReceptora;
	}

	public InstituicaoEnsino getIesPromotoraProjetoAntigo() {
		return iesPromotoraProjetoAntigo;
	}

	public void setIesPromotoraProjetoAntigo(
			InstituicaoEnsino iesPromotoraProjetoAntigo) {
		this.iesPromotoraProjetoAntigo = iesPromotoraProjetoAntigo;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public String getLabelConceito() {
		return labelConceito;
	}
 
	public void setLabelConceito(String labelConceito) {
		this.labelConceito = labelConceito;
	}

	public List<ProgramaMinterDinter> getProgramasPromotor() {
		return programasPromotor;
	}

	public void setProgramasPromotor(List<ProgramaMinterDinter> programasPromotor) {
		this.programasPromotor = programasPromotor;
	}

	public List<ProgramaMinterDinter> getProgramasReceptor() {
		return programasReceptor;
	}

	public void setProgramasReceptor(List<ProgramaMinterDinter> programasReceptor) {
		this.programasReceptor = programasReceptor;
	}

	public boolean isAlteracaoProjetoAntigoPromotor() {
		return alteracaoProjetoAntigoPromotor;
	}

	public void setAlteracaoProjetoAntigoPromotor(
			boolean alteracaoProjetoAntigoPromotor) {
		this.alteracaoProjetoAntigoPromotor = alteracaoProjetoAntigoPromotor;
	}

	public boolean isAlteracaoProjetoAntigoReceptora() {
		return alteracaoProjetoAntigoReceptora;
	}

	public void setAlteracaoProjetoAntigoReceptora(
			boolean alteracaoProjetoAntigoReceptora) {
		this.alteracaoProjetoAntigoReceptora = alteracaoProjetoAntigoReceptora;
	}

	public ProgramaMinterDinter getProgramaMDView() {
		return programaMDView;
	}

	public void setProgramaMDView(ProgramaMinterDinter programaMDView) {
		this.programaMDView = programaMDView;
	}

	public ProjetoMinterDinterAntigo getProjetoAntigoMDView() {
		return projetoAntigoMDView;
	}

	public void setProjetoAntigoMDView(ProjetoMinterDinterAntigo projetoAntigoMDView) {
		this.projetoAntigoMDView = projetoAntigoMDView;
	}

	public PropostaMinterDinter getProjetoMDView() {
		return projetoMDView;
	}

	public void setProjetoMDView(PropostaMinterDinter projetoMDView) {
		this.projetoMDView = projetoMDView;
	}
	
}
