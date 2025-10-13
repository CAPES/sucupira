package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.GrauAcademicoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.pcn.dao.AssociacaoCursoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDisciplinaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoHistoricoCurso;
import br.gov.capes.sucupira.pcn.helper.PropostaProgramaHelper;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaCurso;

/**
 * MBean responsável pelas consultas gerais referentes a proposta de programa e cursos
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaProgramaCursosMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_PROGRAMA_CURSOS = "/public/proposta/propostaProgramaCursos";
	
	/** Responsável pelas validações de regra de negócio referentes a proposta de cursos
	 * novos */
	@EJB
	private ProcessadorPropostaCurso processador;
	
	/** Representa a árvore de área de conhecimento */
	@Inject
	private ArvoreAreaConhecimento arvore;
	
	/** Indica se possui graduação na área ou na área afim */
	private boolean possuiGraduacao;
	
	/** Indica uma proposta de curso */
	private PropostaCurso propostaCurso;
	
	/** Indica a associação do curso com o programa */
	private AssociacaoCurso associacaoCurso;
	
	/** Indica se é uma operação de alteração de uma proposta de curso */
	private boolean alterarCurso;
	
	/** Indica a desabilitação de funcionamento */
	private boolean desabilitaInicioFuncionamento;
	
	/** Representa o programa de pós-graduação */
	private Programa programa;
	
	/** Representa a modalidade de ensino da proposta (distância ou presencial) */
	private ModalidadeEnsino modalidadeEnsino;
	
	@Override
	public String iniciar() throws DAOException{
		setAtivo(true);
		
		arvore.reset();
		
		PropostaPrograma prop = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(proposta.getId());
		
		if(ValidatorUtil.isEmpty(prop)) {
			addMensagemAviso("Proposta não definida. Por favor, reinicie os procedimentos e utilize os botões disponibilizados pelo sistema.");
			return null;		
		}
		
		proposta.setModalidadeEnsino(prop.getModalidadeEnsino());
		
		proposta.setAreaConhecimentoSubmissao(prop.getAreaConhecimentoSubmissao());
		proposta.setAreaAvaliacaoSubmissao(prop.getAreaAvaliacaoSubmissao());
		
		if(!isNovoCurso()){
			if(!ValidatorUtil.isEmpty(proposta.getAreaConhecimentoSubmissao())){
				arvore.setAreaSelecionada(getGenericDao().findByPrimaryKey(proposta.getAreaConhecimentoSubmissao()));
			}else{
				proposta.setAreaConhecimentoSubmissao(new AreaConhecimento());
				proposta.setAreaAvaliacaoSubmissao(new AreaAvaliacao());
			}
		}else{
			proposta.setPrograma(getGenericDao().findByPrimaryKey(Programa.class, proposta.getPrograma().getId()));
			proposta.setAreaConhecimentoSubmissao(proposta.getPrograma().getAreaConhecimento());
			proposta.setAreaAvaliacaoSubmissao(proposta.getPrograma().getAreaConhecimento().getAreaAvaliacao());
		}
		
		possuiGraduacao = !ValidatorUtil.isEmpty(proposta.getAnoInicioGraduacao());
		
		propostaCurso = new PropostaCurso();
		propostaCurso.inicializaDados();
		
		associacaoCurso = new AssociacaoCurso();
		associacaoCurso.inicializaDados();
		
		programa = new Programa();
		
		carregarProgramaCursos();
		
		proposta.setPropostasCursoRemovidos(new ArrayList<PropostaCurso>());
		
		alterarCurso = false;
		return redirect(PROPOSTA_PROGRAMA_CURSOS);
	}
	
	/**
	 * Método que carrega as informações dos cursos
	 */
	private void carregarProgramaCursos(){
		
		proposta.setNomePrograma(getDao(PropostaProgramaDao.class).getNomePropostaPrograma(proposta.getId()));
		
		/* Carrega os dados dos cursos. */
		proposta.setPropostasCurso(getDao(PropostaProgramaDao.class).findPropostasCurso(proposta.getId()));
		for(PropostaCurso curso : proposta.getPropostasCurso()){
			curso.setTipo(new TipoHistoricoCurso(curso.getTipoHistorico()));
			if(curso.getTipo().isDesmembramentoCurso() || curso.getTipo().isFusaoCurso()){
				curso.setAssociacoesCurso(getGenericDao().findByField(AssociacaoCurso.class, "propostaCurso.id", curso.getId()));
			}
		}
		
	}
	
	/**
	 * Responsável por adicionar o curso a proposta
	 * 
	 * @throws ArqException 
	 */
	public String adicionarCurso() throws ArqException{
		
		if(!validaCurso())
			return null;
		
		propostaCurso.setGrauAcademico(getGenericDao().findByPrimaryKey(propostaCurso.getGrauAcademico()));
		
		if(!alterarCurso)
			proposta.getPropostasCurso().add(propostaCurso);
		
		propostaCurso = new PropostaCurso();
		propostaCurso.inicializaDados();
		
		associacaoCurso = new AssociacaoCurso();
		associacaoCurso.inicializaDados();
		
		return cadastrar();
	}
	
	/**
	 * Valida os dados obrigatórios da proposta de curso
	 * 
	 * @return
	 */
	private boolean validaCurso(){
		erros = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(proposta.getPropostasCurso()))
			proposta.setPropostasCurso(new ArrayList<PropostaCurso>());
		if(!isNovoCurso()){
			if(alterarCurso)
				ValidatorUtil.validateRequired(proposta.getNomePrograma(), "Programa", erros);
		}
		
		if(!ValidatorUtil.isEmpty(proposta.getNomePrograma())){
			if(StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Mestrado")
				||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Doutorado")
				||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Programa")
				||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Pós-Graduação")
				||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Curso de")
				||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Programa de")
				||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Profissional")
				||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Acadêmico")
				||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Profissionalizante")
				||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Doutorado acadêmico em")
				||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Mestrado acadêmico em") ){
					erros.addErro("Não são permitidas propostas que contenham como parte do nome as seguintes palavras: "
						+ "'Mestrado', 'Doutorado', 'Programa', 'Pós-Graduação', 'Curso de', 'Programa de', 'Profissional', 'Acadêmico'" 
						+ "'Profissionalizante', 'Doutorado acadêmico em', 'Mestrado acadêmico em'.");
					
			}
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		ValidatorUtil.validateRequired(propostaCurso.getGrauAcademico(), "Nível do Curso Proposto", erros);
		
		if (proposta.isEnsinoDistancia() && !propostaCurso.getGrauAcademico().isMestradoAcademicoOrProfissional())
			erros.addErro("Para a modalidade de educação a distância só é possível adicionar curso de mestrado.");
		
		if(propostaCurso.getTipoHistorico() <= 0)
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Histórico do Curso na CAPES");
		else if (propostaCurso.getTipo().isFusaoCurso() && propostaCurso.getAssociacoesCurso().size() < 2)
			erros.addErro("É necessário associar ao menos dois programas (da mesma Instituição) para criar uma proposta de 'Fusão de Curso existente'.");
		else if (propostaCurso.getTipo().isDesmembramentoCurso()) {
			if (propostaCurso.getAssociacoesCurso().size() > 1)
				erros.addErro("Para criar uma proposta de 'Desmembramento de Curso existente' indique apenas 1 programa.");
			else if (propostaCurso.getAssociacoesCurso().size() == 0)
				erros.addErro("Para criar uma proposta de 'Desmembramento de Curso existente' indique 1 programa.");
		}
		
		if(!ValidatorUtil.isEmpty(propostaCurso.getSituacao()) && propostaCurso.isEmFuncionamento())
			ValidatorUtil.validateRequired(propostaCurso.getInicioFuncionamento(), "Início do Funcionamento", erros);
		
		for(PropostaCurso pc : proposta.getPropostasCurso()){
			if(pc.getId()!=propostaCurso.getId() && pc.getGrauAcademico().equals(propostaCurso.getGrauAcademico())){
					erros.addErro("Não é possível inserir mais de um curso de mesmo grau acadêmico.");
				break;
			}
			
			if((pc.getGrauAcademico().isGrauModalidadeAcademica() && propostaCurso.getGrauAcademico().isGrauModalidadeProfissional()) 
				|| (pc.getGrauAcademico().isGrauModalidadeProfissional() && propostaCurso.getGrauAcademico().isGrauModalidadeAcademica())){
				erros.addErro("Não é possível inserir este curso de grau acadêmico " + propostaCurso.getGrauAcademico().getDenominacao() + 
					" pois já foi inserido um curso do grau " + pc.getGrauAcademico().getDenominacao() + ".");
				break;
			}
		}
		
		if(ValidatorUtil.isEmpty(proposta.getPrograma()) && proposta.getAreaConhecimentoSubmissao().isInterdisciplinar())
			erros.addErro("Não é possível selecionar a área INTERDISCIPLINAR para ser associada a proposta, por favor escolha uma câmara interna desta área.");
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por associar um programa a uma proposta de curso
	 * 
	 * @param e
	 * @throws DAOException 
	 */
	public void associarPrograma(AjaxBehaviorEvent e) throws DAOException{
		erros = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(programa.getCodigo())){
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Código do Programa Original");
			addMensagensAjax(erros, e.getComponent().getClientId());
			return;
		}
		
		boolean permiteInserirPrograma = false;
		long idIesPrincipal = 0;
		
		for (PropostaInstituicaoEnsino propIes : proposta.getInstituicoes()) {
			if (propIes.isPrincipal()) {
				idIesPrincipal = propIes.getInstituicao().getId();
				break;
			}
		}
		
		List<ProgramaInstituicaoEnsino> programasIes = getGenericDao().findByField(ProgramaInstituicaoEnsino.class, "programa.codigo", programa.getCodigo());
		for (ProgramaInstituicaoEnsino progIes : programasIes) {
			if (progIes.getInstituicaoEnsino().getId() == idIesPrincipal) {
				permiteInserirPrograma = true;
				break;
			}
		}
		
		if (!permiteInserirPrograma) {
			erros.addErro("Não é possível inserir um programa que não pertença à Instituição de ensino da proposta.");
			addMensagensAjax(erros, e.getComponent().getClientId());
			return;
		}
		
		Curso curso = getDao(CursoDao.class).findByCodigoProgramaGrauAcademico(programa.getCodigo(), propostaCurso.getGrauAcademico().getId());
		
		if(ValidatorUtil.isEmpty(curso)){
			if (propostaCurso.getTipo().isFusaoCurso())
				erros.addErro("Para criar uma proposta de curso novo a partir da 'Fusão de Curso existente', a proposta deverá ter o(s) mesmo(s) nível(is) e a(s) mesma(s) modalidade(s) dos programas selecionados.");
			else
				erros.addErro("Para criar uma proposta de curso novo a partir de ‘Desmembramento de Curso existente', a proposta deverá ter o(s) mesmo(s) nível(is) e a mesma modalidade do programa selecionado.");
			addMensagensAjax(erros, e.getComponent().getClientId());
			return;
		}
		
		if(ValidatorUtil.isNotEmpty(propostaCurso.getAssociacoesCurso())){
			for(AssociacaoCurso a : propostaCurso.getAssociacoesCurso()){
				if(a.getCurso().equals(curso)){
					erros.addErro("Programa Original já adicionado.");
					addMensagensAjax(erros, e.getComponent().getClientId());
					return;
				}
				
				if(!a.getCurso().getGrauAcademico().equals(curso.getGrauAcademico())){
					if (propostaCurso.getTipo().isFusaoCurso())
						erros.addErro("Para criar uma proposta de curso novo a partir da 'Fusão de Curso existente', a proposta deverá ter o(s) mesmo(s) nível(is) e a(s) mesma(s) modalidade(s) dos programas selecionados.");
					else
						erros.addErro("Para criar uma proposta de curso novo, é necessário clicar em 'Inserir Curso' antes de adicionar o 2º nível do programa selecionado.");
					addMensagensAjax(erros, e.getComponent().getClientId());
					return;
				}
			}
		}
		
		associacaoCurso.setCurso(curso);
		
		if(ValidatorUtil.isEmpty(propostaCurso.getAssociacoesCurso()))
			propostaCurso.setAssociacoesCurso(new ArrayList<AssociacaoCurso>());
		
		if(!propostaCurso.getAssociacoesCurso().contains(associacaoCurso))
			propostaCurso.getAssociacoesCurso().add(associacaoCurso);
		
		atualizarDataInicioFuncionamento();
		
		associacaoCurso = new AssociacaoCurso();
		associacaoCurso.inicializaDados();
		programa = new Programa();
	}
	
	/**
	 *  Método responsável por atualizar a data de inicio de funcionamento
	 */
	private void atualizarDataInicioFuncionamento(){
		if(!ValidatorUtil.isEmpty(propostaCurso.getAssociacoesCurso())){

			List<Long> idsPrograma = new ArrayList<Long>();
			
			for(AssociacaoCurso a: propostaCurso.getAssociacoesCurso()){
				idsPrograma.add(a.getCurso().getPrograma().getId());
			}
			
			if(!idsPrograma.isEmpty()){
				Date dataInicioFuncionamento = getDao(ProgramaDao.class).findDataInicioMaisAntigoByCodigoProgramas(idsPrograma, propostaCurso.getGrauAcademico().getId());
				
				if(dataInicioFuncionamento != null){
					propostaCurso.setInicioFuncionamento(dataInicioFuncionamento);
					desabilitaInicioFuncionamento = true;
				}else{
					desabilitaInicioFuncionamento = false;
				}
			}
			
		}else{
			propostaCurso.setInicioFuncionamento(null);
			desabilitaInicioFuncionamento = false;
		}
	}
	
	/**
	 * Responsável por desassociar um programa a uma proposta de curso
	 * 
	 * @param associacao
	 * @throws DAOException 
	 */
	public void desassociarPrograma(AssociacaoCurso associacao) throws DAOException{
		if(!ValidatorUtil.isEmpty(propostaCurso.getAssociacoesCurso()))
			propostaCurso.getAssociacoesCurso().remove(associacao);
		
		if(ValidatorUtil.isEmpty(propostaCurso.getAssociacoesCursoRemovidas()))
			propostaCurso.setAssociacoesCursoRemovidas(new ArrayList<AssociacaoCurso>());
		
		if(associacao.getId()>0)
			propostaCurso.getAssociacoesCursoRemovidas().add(associacao);
		
		atualizarDataInicioFuncionamento();
	}
	
	/**
	 * Responsável por atualizar uma proposta de curso já adicionada
	 * 
	 * @param p
	 * @throws ArqException 
	 */
	public void atualizarPropostaCurso(PropostaCurso p) throws ArqException{
		alterarCurso = true;
		propostaCurso = new PropostaCurso();
		propostaCurso.inicializaDados();
		p.setPropostaPrograma(getGenericDao().findByPrimaryKey(p.getPropostaPrograma()));
		propostaCurso = p;
		
		if(propostaCurso.getTipoHistorico() == TipoHistoricoCurso.DESMEMBRAMENTO_CURSO || propostaCurso.getTipoHistorico() == TipoHistoricoCurso.FUSAO_CURSO){
			desabilitaInicioFuncionamento = true;
		}
		
	}
	
	/**
	 * Responsável por cancelar a atualização de uma proposta de curso já adicionada
	 */
	public void cancelarAtualizarPropostaCurso(){
		alterarCurso = false;
		propostaCurso = new PropostaCurso();
		propostaCurso.inicializaDados();
		carregarProgramaCursos();
	}
	
	/**
	 * Responsável por remover uma proposta de curso já adicionada
	 * 
	 * @param p
	 * @throws ArqException 
	 */
	public String removerPropostaCurso(PropostaCurso p) throws ArqException{
		erros = new ListaMensagens();
		
		proposta.setDisciplinas(getDao(PropostaDisciplinaDao.class).findByProposta(proposta.getId(), getPaginacao()));
		
		if(!ValidatorUtil.isEmpty(proposta.getDisciplinas())){
			for(PropostaDisciplina disciplina : proposta.getDisciplinas()){
				getGenericDao().detach(disciplina.getPropostaCurso());
				getGenericDao().detach(p);
				if(!ValidatorUtil.isEmpty(disciplina.getPropostaCurso()) && p.equals(disciplina.getPropostaCurso())){
					erros.addErro("Este curso está associado a uma disciplina.");
					break;
				}
			}
		}
		
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		proposta.getPropostasCursoRemovidos().add(p);
		proposta.getPropostasCurso().remove(p);
		
		cancelarAtualizarPropostaCurso();
		
		return cadastrar();
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		erros = new ListaMensagens();
		
		if(getGenericDao().countByField(PropostaCurso.class, "propostaPrograma.id", proposta.getId()) == 0)
			erros.addErro("É necessário informar pelo menos um curso.");

		ValidatorUtil.validateRequired(proposta.getAreaConhecimentoSubmissao(), "Área de Conhecimento", erros);
		
		ValidatorUtil.validateRequired(proposta.getAreaAvaliacaoSubmissao(), "Área de Avaliação", erros);
		
		
		PropostaProgramaHelper.validaAreasBloqueadasSubmissaoAPCN(proposta.getAreaAvaliacaoSubmissao(), erros);

		ListaMensagemNegocio listaErros = new ListaMensagemNegocio();
		
		Map<PropostaCurso, List<AssociacaoCurso>> mapaCurso = getDao(AssociacaoCursoDao.class).findByPropostaPrograma(proposta.getId());
		List<AssociacaoCurso> allAssociacao = new ArrayList<>();
		
		if(ValidatorUtil.isNotEmpty(mapaCurso)) {
			for (List<AssociacaoCurso> l : mapaCurso.values())
				allAssociacao.addAll(l);
		}
		
		if (mapaCurso.keySet().size() == 2) {
			Iterator<PropostaCurso> i = mapaCurso.keySet().iterator();
			if (i.next().getTipoHistorico() == TipoHistoricoCurso.DESMEMBRAMENTO_CURSO && i.next().getTipoHistorico() == TipoHistoricoCurso.DESMEMBRAMENTO_CURSO) {
				if (allAssociacao.size() == 2) {
					Iterator<AssociacaoCurso> iA = allAssociacao.iterator();
					if (!iA.next().getCurso().getPrograma().equals(iA.next().getCurso().getPrograma()))
						erros.addErro("Para criar uma proposta de curso novo a partir de 'Desmembramento de Curso existente', os cursos associados devem pertencer ao mesmo programa.");
				} else {
					erros.addErro("A proposta apresenta 'Desmembramento de Curso existente' para dois cursos, porém, nem todas as associações necessárias foram realizadas.");
				}
			}
		} else if (mapaCurso.keySet().size() == 1) {
			Iterator<PropostaCurso> i = mapaCurso.keySet().iterator();
			if (i.next().getTipoHistorico() == TipoHistoricoCurso.DESMEMBRAMENTO_CURSO) {
				Iterator<AssociacaoCurso> iA = allAssociacao.iterator();
				List<Curso> cursos = getDao(CursoDao.class).findGeralProjetado(iA.next().getCurso().getPrograma().getId());
				if (cursos.size() > 1)
					erros.addErro("Para criar uma proposta de curso novo a partir de ‘Desmembramento de Curso existente', a proposta deverá ter o(s) mesmo(s) nível(is) e a mesma modalidade do programa selecionado.");
			}
				
		}
		
		if (proposta.isEnsinoDistancia()){
			
			if (!isPermiteEad())
				erros.addErro("A modalidade de educação a distância só é permitida para programas novos");
			
			for (PropostaInstituicaoEnsino propostaIes : proposta.getInstituicoes()) {
				if (propostaIes.isPrincipal()) {
					
					if (ValidatorUtil.isEmpty(proposta.getModalidadeEnsino()))
						erros.addErro("É necessário escolher uma modalidade de ensino.");
					else {
						if (proposta.isEnsinoDistancia() && ValidatorUtil.isNotEmpty(proposta.getAreaAvaliacaoSubmissao())){
							if ((ValidatorUtil.isEmpty(propostaIes.getInstituicao().getNrFaixaIgc()) || propostaIes.getInstituicao().getNrFaixaIgc() < 4))
								erros.addErro("Para um programa de educação a distância, é necessário que a instituição de ensino principal tenha IGC superior ou igual a 4.");
						}
					}
					
				}
			}
			for (PropostaCurso propCurso : proposta.getPropostasCurso()){
				if (!propCurso.getGrauAcademico().isMestradoAcademicoOrProfissional())
					erros.addErro("Para a modalidade de educação a distância só é possível adicionar curso de mestrado.");
			}
		}
		
		
//		if(ValidatorUtil.isNotEmpty(proposta.getPrograma()))
//			PropostaProgramaHelper.validaGrauAcademicoEConceitoPrograma(proposta.getPrograma().getId(), listaErros);
		
		if(!listaErros.isEmpty()){
			for(String msg: listaErros.getMensagens())
				erros.addErro(msg);
		}
		
		return erros;
	}
	
	
	/**
	 * Método responsável pela operação de cadastrar uma proposta
	 * 
	 * @throws DAOException
	 */
	private void operacoesCadastrar() throws DAOException{
		try {
			processador.cadastrar(proposta);
			alterarCurso = false;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			
		}
	}
	
	@Override
	public String cadastrar() throws ArqException{
		operacoesCadastrar();
		if(isExisteMensagensErro())
			return null;
		carregarProgramaCursos();
		return redirect(PROPOSTA_PROGRAMA_CURSOS);
	}
	
	public List<SelectItem> autocompleteProgramas(String codigoNome) throws Exception{
		if(ValidatorUtil.isEmpty(propostaCurso.getGrauAcademico()))
			return toSelectItens(new ArrayList<SelectItem>(), "id", "descricao");
		else
			return toSelectItens(getDao(ProgramaDao.class).
				findCodigoNomeGrauAcademico(codigoNome, propostaCurso.getGrauAcademico().getId()), "id", "descricao");
	}
	
	/**
	 * Responsável por selecionar o grau de um curso
	 * 
	 * @throws Exception
	 */
	public void selecionarGrau() throws Exception{
		programa = new Programa();
		
		if(ValidatorUtil.isEmpty(propostaCurso.getGrauAcademico())){
			propostaCurso.setTipoHistorico(0);
			propostaCurso.setSituacao(null);
			propostaCurso.setInicioFuncionamento(null);
		}
	}
	
	/**
	 * Responsável por selecionar uma área de conhecimento
	 * 
	 * @param e
	 * @throws Exception
	 */
	public void selecionarArea() throws Exception{
		proposta.setAreaConhecimentoSubmissao(getGenericDao().findByPrimaryKey(arvore.getAreaSelecionada()));
		proposta.setAreaAvaliacaoSubmissao(proposta.getAreaConhecimentoSubmissao().getAreaAvaliacao());
	}
	
	/**
	 * Indica se possui ou não graduação na área ou área afim
	 * 
	 * @param e
	 */
	public void selecionaGraduacao(){
		if(!possuiGraduacao)
			proposta.setAnoInicioGraduacao(0);
	}
	
	@Override
	public String proximo() throws ArqException{
		
		operacoesCadastrar();
		if(isExisteMensagensErro())
			return null;
		return super.proximo();
	}
	
	/**
	 * Responsável por selecionar um histório de curso da capes
	 * 
	 * @throws Exception
	 */
	public void selecionarHistorico() throws Exception{
		
		desabilitaInicioFuncionamento = false;
		
		if(propostaCurso.getTipoHistorico() == TipoHistoricoCurso.DESMEMBRAMENTO_CURSO || propostaCurso.getTipoHistorico() == TipoHistoricoCurso.FUSAO_CURSO){
			propostaCurso.setSituacao(PropostaCurso.SITUACAO_EM_FUNCIONAMENTO);
			desabilitaInicioFuncionamento = true;
		}else if(propostaCurso.getTipoHistorico() == TipoHistoricoCurso.NOVA_PROPOSTA || propostaCurso.getTipoHistorico() == TipoHistoricoCurso.REAPRESENTACAO_PROPOSTA){
			propostaCurso.setSituacao(PropostaCurso.SITUACAO_PROJETO);
			propostaCurso.setInicioFuncionamento(null);
		}else{
			propostaCurso.setSituacao(null);
			propostaCurso.setInicioFuncionamento(null);
		}
		
		if(!isPossuiAssociacao()){
			propostaCurso.setAssociacoesCurso(new ArrayList<AssociacaoCurso>());
			associacaoCurso = new AssociacaoCurso();
			associacaoCurso.inicializaDados();
		}
	}
	
	/**
	 * Recupera todos os níveis permitidos para um curso
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getGraus() throws Exception{
		if(!isNovoCurso())
			return toSelectItens(getDao(GrauAcademicoDao.class).findByModalidade(proposta.getModalidade().getId()), "id", "nome");

		return toSelectItens(getDao(GrauAcademicoDao.class).findPermitidosCursosNovosByPrograma(proposta.getPrograma().getId()), "id", "nome");

	}
	
	/**
	 * Recupera todos os tipos de históricos da capes
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getTiposHistorico() throws Exception{
		
		if (!propostaCurso.getGrauAcademico().isDoutoradoProfissional())
			if (ValidatorUtil.isNotEmpty(proposta.getPrograma())) {
				List<SelectItem> combo = new ArrayList<SelectItem>();
				combo.add(new SelectItem(TipoHistoricoCurso.NOVA_PROPOSTA, "Nova Proposta de Curso"));
				combo.add(new SelectItem(TipoHistoricoCurso.REAPRESENTACAO_PROPOSTA, "Reapresentação da Proposta de Curso"));
				return combo;
			} else
				return toSelectItens(TipoHistoricoCurso.getTipos(), "id", "descricao");
		else {
			List<SelectItem> combo = new ArrayList<SelectItem>();
			combo.add(new SelectItem(TipoHistoricoCurso.NOVA_PROPOSTA, "Nova Proposta de Curso"));
			return combo;
		}
	}
	
	public List<SelectItem> getModalidadesEnsino(){
		List<SelectItem> combo = new ArrayList<>();
		
		combo.add(new SelectItem(ModalidadeEnsino.MODALIDADE_PRESENCIAL, "Educação Presencial"));
		if (isPermiteEad())
			combo.add(new SelectItem(ModalidadeEnsino.MODALIDADE_EAD, "Educação a Distância"));
		
		return combo;
	}
	
	public boolean isPermiteEad(){
		return ValidatorUtil.isEmpty(proposta.getPrograma());
	}
	
	/**
	 * Indica se o curso está em funcionamento
	 * 
	 * @return
	 */
	public boolean isEmFuncionamento(){
		return propostaCurso != null && propostaCurso.isEmFuncionamento();
	}
	
	/**
	 * Indica se existe associação com o curso
	 * 
	 * @return
	 */
	public boolean isPossuiAssociacao(){
		return propostaCurso != null && (propostaCurso.getTipo().isDesmembramentoCurso() || propostaCurso.getTipo().isFusaoCurso());
	}
	
	/**
	 * Indica a seleção de nível de curso
	 * 
	 * @return
	 */
	public boolean isGrauSelecionado(){
		return !ValidatorUtil.isEmpty(propostaCurso.getGrauAcademico());
	}

	@Override
	public String getTitulo(){
		return "Proposta/Curso";
	}

	/**
	 * Verifica se existe graduação
	 * 
	 * @return
	 */
	public boolean isPossuiGraduacao() {
		return possuiGraduacao;
	}

	public void setPossuiGraduacao(boolean possuiGraduacao) {
		this.possuiGraduacao = possuiGraduacao;
	}

	public PropostaCurso getPropostaCurso() {
		return propostaCurso;
	}

	public void setPropostaCurso(PropostaCurso propostaCurso) {
		this.propostaCurso = propostaCurso;
	}

	public AssociacaoCurso getAssociacaoCurso() {
		return associacaoCurso;
	}

	public void setAssociacaoCurso(AssociacaoCurso associacaoCurso) {
		this.associacaoCurso = associacaoCurso;
	}

	public boolean isAlterarCurso() {
		return alterarCurso;
	}

	public void setAlterarCurso(boolean alterarCurso) {
		this.alterarCurso = alterarCurso;
	}

	public String getDescricaoBotaoCurso() {
		if(alterarCurso)
			return "Atualizar Curso";
		else
			return "Inserir Curso";
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public boolean isDesabilitaInicioFuncionamento() {
		return desabilitaInicioFuncionamento;
	}

	public void setDesabilitaInicioFuncionamento(
			boolean desabilitaInicioFuncionamento) {
		this.desabilitaInicioFuncionamento = desabilitaInicioFuncionamento;
	}

	public ModalidadeEnsino getModalidadeEnsino() {
		return modalidadeEnsino;
	}

	public void setModalidadeEnsino(ModalidadeEnsino modalidadeEnsino) {
		this.modalidadeEnsino = modalidadeEnsino;
	}
	
	

}
