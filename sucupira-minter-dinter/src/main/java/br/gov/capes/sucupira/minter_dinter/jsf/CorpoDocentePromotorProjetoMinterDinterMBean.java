package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.CategoriaDocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.coletaonline.jsf.QuantitativoHelper;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteDisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.QuantitativoDocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.ComplementoDocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteDisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.QuantitativoDocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorCorpoDocentePromotorProjetoMinterDinter;

/**
 * MBean responsável pelas informações do corpo docente promotor do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class CorpoDocentePromotorProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<DocenteMinterDinter> {
	
	private final static String FORM = "/gestao_minter_dinter/cadastro/formCorpoDocentePromotorMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formCorpoDocentePromotorMinterDinter";

	private static final String FORM_ALTERAR_DOCENTE = "/gestao_minter_dinter/cadastro/docente/formAlterarDocentePromotora";
	
	private static final String FORM_PUBLICO_ALTERAR_DOCENTE = "/public/minter_dinter/docente/formAlterarDocentePromotora";
	
	/** Representa a titulação de Docente sendo pessoa física */
	private TituloPessoaFisica titulosPessoaFisica;
	
	@EJB
	private ProcessadorCorpoDocentePromotorProjetoMinterDinter processador;
	
	@Inject
	private ArvoreAreaConhecimento arvore;
	
	/** Lista com os docentes do programa promotor */
	private List<DocenteMinterDinter> docentesPromotor;
	
	/** Lista com os ids dos docentes que não podem ser removidos */
	private List<Long> idsDocentesNaoRemoviveis;
	
	public void reset() throws DAOException{
		docentesPromotor = new ArrayList<DocenteMinterDinter>();
		idsDocentesNaoRemoviveis = new ArrayList<Long>();
		arvore.reset();
	}

	@Override
	public String getTitulo() {
		return "Corpo Docente Promotor";
	}

	@SuppressWarnings({ "unchecked", "null" })
	@Override
	public String iniciar() throws ArqException {
		reset();
		
		docentesPromotor = getDao(DocenteMinterDinterDao.class).findDocentesPromotoraByProjeto(projeto.getId());
		
		if (ValidatorUtil.isNotEmpty(docentesPromotor)) {
			Map<Long, List<QuantitativoDocenteMinterDinter>> mapaQuantitativos = getDao(QuantitativoDocenteMinterDinterDao.class).findByDocentesMinterDinter(SucupiraUtil.getIdsObjetos(docentesPromotor));
			for (DocenteMinterDinter d : docentesPromotor) {
				
				Date dataFimTitulo = d.getComplemento().getDataTitulo();
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(dataFimTitulo);
				int ano = calendar.get(Calendar.YEAR);
				d.getComplemento().setAnoTitulo(ano);
				d.setCategoriaDocente(new CategoriaDocente());
				d.getCategoriaDocente().setDescricao(d.getComplemento().getCategoria().getDenominacao());
				
				TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(d.getPessoaFisica().getId());
				
				d.setTituloPessoaFisicaList(new ArrayList<TituloPessoaFisica>());
				d.getTituloPessoaFisicaList().add(titulo);
				
				if (mapaQuantitativos.containsKey(d.getId())) {
					d.setQuantitativos(mapaQuantitativos.get(d.getId()));
				}else {
					d.setQuantitativos(QuantitativoDocenteMinterDinter.construirQuantitativos());
				}
			}
		}
		
		List<Docente> docentesPrograma = baseOnlineDao.findDocentesByProgramaExcludeDocentes(projeto.getPrograma().getId(), SucupiraUtil.getIdsObjetos(docentesPromotor, "idDocente"));
		List<QuantitativoDocente> quantitativoDocentes  = new ArrayList<>();
		
		
		if (ValidatorUtil.isNotEmpty(docentesPrograma)){
		
			
			Map<Long, String> mapaIes = getDao(InstituicaoEnsinoDao.class).findNomeByIds(new HashSet<Long>(SucupiraUtil.getIdsObjetos(docentesPrograma, "idIES")));
			
			for (Docente docente : docentesPrograma){
				
				TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteSucupiraByPessoa(docente.getPessoa().getId());
				
				DocenteMinterDinter d = new DocenteMinterDinter(docente);
				
				d.setTituloPessoaFisicaList(new ArrayList<TituloPessoaFisica>());
				d.getTituloPessoaFisicaList().add(titulo);
				d.setComplemento(new ComplementoDocenteMinterDinter(d));
		
				d.setDocenteIesPromotora(true);
				d.setQuantitativos(new ArrayList<QuantitativoDocenteMinterDinter>());			
				quantitativoDocentes = QuantitativoHelper.getHistoricoQuantitativos(docente, docente.getPrograma(), null, 3);			
				if (ValidatorUtil.isEmpty(d.getIes()))
					d.setIes(projeto.getIesPromotora());
				else if (mapaIes.containsKey(d.getIes().getId()))
					d.getIes().setNmPessoa(mapaIes.get(d.getIes().getId()));
				
				for (QuantitativoDocente qnt : quantitativoDocentes){
					QuantitativoDocenteMinterDinter qdmd = new QuantitativoDocenteMinterDinter();
					qdmd.setDocente(d);
					qdmd.setAnoBase(qnt.getAno());
					qdmd.setQtDoutorado(qnt.getQtOrientandoDoutorado());
					qdmd.setQtMestradoAcademico(qnt.getQtOrientandoMestrado());
					qdmd.setQtMestradoProfissional(qnt.getQtOrientandoMestradoProf());
					qdmd.setQtTutoria(qnt.getQtOrientandoTutoria());
					qdmd.setQtMonografiaGraduacao(qnt.getQtOrientandoProjetoFinal());
					qdmd.setQtIniciacaoCientifica(qnt.getQtOrientandoIniciacaoCientifica());
					d.getQuantitativos().add(qdmd);
				}
				
				d.setSelecionado(false);
				docentesPromotor.add(d);
				
			}

			List<DocenteDisciplinaMinterDinter> docentesDisciplinas = getDao(DocenteDisciplinaMinterDinterDao.class).findByProjeto(projeto.getId());
			for (DocenteDisciplinaMinterDinter dd : docentesDisciplinas){
				idsDocentesNaoRemoviveis.add(dd.getDocente().getId());
			}
			
			if (!ValidatorUtil.isEmpty(idsDocentesNaoRemoviveis))
				addMensagemAviso("Algum(ns) Docente(s) selecionado(s) possui(em) vínculo(s) com disciplina(s), e não pode(m) ser alterado(s) até que esse(s) vínculo(s) seja(m) desfeito(s).");
		}
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		erros = new ListaMensagens();
		
		List<DocenteMinterDinter> docentes = getDao(DocenteMinterDinterDao.class).findDocentesPromotoraByProjeto(projetoMBean.getObj().getId());
		
		if (ValidatorUtil.isEmpty(docentes))
			erros.addErro("É necessário informar pelo menos um Docente");
		
		return erros;
	}

	private boolean validarCadastro(DocenteMinterDinter docente){
		
		
         ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(docente.getComplemento().getAreaTitulo(), "Área de Avaliação "+"("+docente.getPessoaFisica().getNmPessoa()+")", lista);
		ValidatorUtil.validateRequired(docente.getComplemento().getGrauTitulo(), "Nível "+"("+docente.getPessoaFisica().getNmPessoa()+")", lista);
		ValidatorUtil.validateRequired(docente.getComplemento().getInstituicaoTitulo(), "Instituição de Ensino "+"("+docente.getPessoaFisica().getNmPessoa()+")", lista);
		ValidatorUtil.validateRequired(docente.getComplemento().getPaisTitulo(), "País da Instituição "+"("+docente.getPessoaFisica().getNmPessoa()+")", lista);
		ValidatorUtil.validateRequired(docente.getComplemento().getDataTitulo(), "Ano de Titulação "+"("+docente.getPessoaFisica().getNmPessoa()+")", lista);
		ValidatorUtil.validateRequired(docente.getComplemento().getCategoria(), "Categoria do Docente "+"("+docente.getPessoaFisica().getNmPessoa()+")", lista);
		
		if (!lista.isEmpty()){
			addMensagemAviso("Algum(ns) docente(s) apresenta(m) incosistência(s). Clique no botão 'Alterar' para realizar a(s) correção(ões) necessária(s).");
			addMensagens(lista);
			return false;
		}
		
		return true;
	
	
	}
	
	@Override
	public String proximo() throws ArqException {
		
		boolean prosseguirCadastro = true;
		for (DocenteMinterDinter docenteMinterDinter : docentesPromotor) {
			if (docenteMinterDinter.isSelecionado()){
				if(!validarCadastro(docenteMinterDinter))
					prosseguirCadastro = false;
			}
		}
		
		if (!prosseguirCadastro)
			return null;
		
		return super.proximo();
	}
	
	@Override
	public String cadastrar() throws ArqException {
	
		processador.cadastrar(projeto, docentesPromotor);
	
		return null;
	}
	
	public void visualizar(DocenteMinterDinter docente) throws DAOException{
		
		objView = docente;
		objView.setPessoaFisica(getDao(PessoaDao.class).findPessoaFisicabyId(objView.getPessoaFisica().getId()));
		objView.getPessoaFisica().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(objView.getPessoaFisica().getId()));
		objView.getPessoaFisica().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(objView.getPessoaFisica().getId()));
	}
	
	/** 
	 * 
	 * Método chamado quando altera a opção do docente ter vindo do programa promotor ou da ies receptora 
	 * @throws ArqException 
	 * 
	 * */
	public String alterarDocenteLocal(ValueChangeEvent e) throws ArqException{
		
		cadastrar();		
		
		return null;
	}
	
	public String preAlterar(DocenteMinterDinter docente) throws DAOException{
		arvore.reset();
		obj = docente;
			
		for (TituloPessoaFisica docentes : obj.getTituloPessoaFisicaList()) {
			arvore.setAreaSelecionada(docentes.getAreaConhecimento());
		    obj.setPessoaFisica(docentes.getPessoaFisica());
		    obj.setTipoIdentificadorRegistrado(docentes.getPessoaFisica().getTipoIdentificador().getDsTipoIdentificador());
			obj.setDsIdentificadorRegistrado(docentes.getPessoaFisica().getDsIdentificadorRegistrado());
			
		}
		obj.getPessoaFisica().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoaFisica().getId()));
		
		if (getUsuarioLogado() != null)
			return redirect(FORM_ALTERAR_DOCENTE);
		else
			return redirect(FORM_PUBLICO_ALTERAR_DOCENTE);
	}
	
	private boolean validarAlteracao(){
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(arvore.getAreaSelecionada(), "Área de Avaliação", lista);
		for (TituloPessoaFisica docentes : obj.getTituloPessoaFisicaList()) {
			ValidatorUtil.validateRequired(docentes.getGrauAcademico(), "Nível", lista);
			ValidatorUtil.validateRequired(docentes.getInstituicaoEnsino(), "Instituição de Ensino", lista);
			ValidatorUtil.validateRequired(docentes.getInstituicaoEnsino().getPais().getNmPais(), "País da Instituição", lista);
			ValidatorUtil.validateRequired(docentes.getDataFimTitulo(), "Ano de Titulação", lista);
			
		
		}
		ValidatorUtil.validateRequired(obj.getComplemento().getCategoria(), "Categoria do Docente", lista);
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	public String alterar(){
		
		if (!validarAlteracao())
			return null;
		
		obj.getComplemento().setAreaTitulo(arvore.getAreaSelecionada());
		obj.getComplemento().setDataTitulo(CalendarUtil.criarData(1, 1, obj.getComplemento().getAnoTitulo()));
		obj.getComplemento().setCategoria(getGenericDao().findByPrimaryKey(obj.getComplemento().getCategoria()));
		
		int index = -1;
		for (int i = 0; i < docentesPromotor.size(); i++){
			if (docentesPromotor.get(i).getIdDocente() == obj.getIdDocente()){
				index = i;
				break;
			}
		}
		
		if (index < 0){
			addMensagemErro("Não foi possivel alterar o docente selecionado. Por favor, tente novamente.");
			return null;
		}
		
		docentesPromotor.set(index, obj);
		obj = new DocenteMinterDinter();
		
		addMensagemInformacao("Docente alterado com sucesso! A alteração só será salva após clicar no botão 'Salvar e Avançar'.");
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	public String cancelarAlteracao(){
		obj = new DocenteMinterDinter();
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	/**
	 * Método responsável por limpar os dados da Intituição de Ensino do cadastro
	 * 
	 * @param e
	 */
	public void limparIesTitulo(AjaxBehaviorEvent e){
		Pais paisIes = obj.getComplemento().getInstituicaoTitulo().getPais();
		
		obj.getComplemento().setInstituicaoTitulo(new InstituicaoEnsino());
		if(paisIes == null)
			obj.getComplemento().getInstituicaoTitulo().setPais(new Pais());
		else
			obj.getComplemento().getInstituicaoTitulo().setPais(paisIes);
	}
	
	public void atualizarIesTitulo(AjaxBehaviorEvent e) throws DAOException{
		obj.getComplemento().setInstituicaoTitulo(getGenericDao().findByPrimaryKey(InstituicaoEnsino.class, obj.getComplemento().getInstituicaoTitulo().getId()));
		
		if(ValidatorUtil.isEmpty(obj.getComplemento().getInstituicaoTitulo())) {
			obj.getComplemento().setInstituicaoTitulo(new InstituicaoEnsino());			
			Pais pais = new Pais();
			pais.setId(Pais.PAIS_BRASIL);
			obj.getComplemento().getInstituicaoTitulo().setPais(pais);
		} else {
			obj.getComplemento().setPaisTitulo(obj.getComplemento().getInstituicaoTitulo().getPais());
		}
	}
	
	public List<SelectItem> getComboCategoriaDocente() {
		if(obj.getPessoaFisica().getId() == projeto.getCoordenadorPromotora().getPessoa().getId())
			return toSelectItens(Arrays.asList(getDao(CategoriaDocenteDao.class).findByPrimaryKey(CategoriaDocente.class, CategoriaDocente.PERMANENTE)), "id", "denominacao");
			
		return toSelectItens(getDao(CategoriaDocenteDao.class).findAllAtivos(), "id", "denominacao");
	}

	public List<DocenteMinterDinter> getdocentesPromotor() {
		return docentesPromotor;
	}

	public void setdocentesPromotor(List<DocenteMinterDinter> docentesPromotor) {
		this.docentesPromotor = docentesPromotor;
	}

	public List<DocenteMinterDinter> getDocentesPromotor() {
		return docentesPromotor;
	}

	public void setDocentesPromotor(List<DocenteMinterDinter> docentesPromotor) {
		this.docentesPromotor = docentesPromotor;
	}

	public List<Long> getIdsDocentesNaoRemoviveis() {
		return idsDocentesNaoRemoviveis;
	}

	public void setIdsDocentesNaoRemoviveis(List<Long> idsDocentesNaoRemoviveis) {
		this.idsDocentesNaoRemoviveis = idsDocentesNaoRemoviveis;
	}

}
