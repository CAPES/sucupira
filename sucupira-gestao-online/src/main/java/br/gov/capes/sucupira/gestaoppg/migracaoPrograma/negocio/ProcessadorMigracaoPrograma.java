package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.negocio;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;

import javax.annotation.Resource;
import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.EJB;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;
import javax.transaction.UserTransaction;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.UsuarioMBean;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.parametrizacao.ParametroDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCadastroDocente;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDiscente;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDisciplina;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorProducao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorTrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorTurma;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.curso.dominio.EOrigemConceito;
import br.gov.capes.sucupira.curso.negocio.ProcessadorAreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.curso.negocio.ProcessadorCurso;
import br.gov.capes.sucupira.curso.negocio.ProcessadorCursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosRemovidosDestino;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoDadosPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorAreaConcentracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorPrograma;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorProgramaInstituicaoEnsino;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorMigracaoPrograma extends ProcessadorSucupira {

	@Resource
	private UserTransaction userTransaction;
	
	@Resource
    private SessionContext sessionContext;
	
	@Inject
    private BoundSessionContext boundSessionContext;
	
	@Inject
	private ParametroDao parametroDao;
	
	@Inject
	private MigracaoProgramaValidador validador;
	
	@EJB
	private ProcessadorPrograma processadorPrograma;
	
	@EJB
	private ProcessadorProgramaInstituicaoEnsino processadorProgramaIes;
	
	@EJB
	private ProcessadorCurso processadorCurso; 
	
	@EJB
	private ProcessadorCursoConceito processadorCursoConceito;
	
	@EJB
	private ProcessadorAreaConcentracaoPrograma processadorAreaConcentracaoPrograma;
	
	@EJB
	private ProcessadorAreaConcentracaoProgramaCurso processadorAreaCurso;
	
	@EJB
	private ProcessadorLinhaPesquisa processadorLinha;
	
	@EJB
	private ProcessadorProgramaFinanciador processadorFinanciador;
	
	@EJB
	private ProcessadorConteudoMetadado processadorConteudoMetadado;
	
	@EJB
	private ProcessadorDisciplina processadorDisciplina;
	
	@EJB
	private ProcessadorTurma processadorTurma;
	
	@EJB
	private ProcessadorDiscente processadorDiscente;
	
	@EJB
	private ProcessadorCadastroDocente processadorDocente;
	
	@EJB
	private ProcessadorParticipanteExterno processadorParticipanteExterno;
	
	@EJB
	private ProcessadorProjetoPesquisa processadorProjetoPesquisa;
	
	@EJB
	private ProcessadorProducao processadorProducao;
	
	@EJB
	private ProcessadorProducaoRelevante processadorProducaoRelevante;
	
	@EJB
	private ProcessadorTrabalhoConclusao processadorTrabalhoConclusao;
	
	@Inject
	private DiscenteDao discenteDao;
	
	/**
	 * Ativa o contexto de sessão e seta o usuário logado na sessão
	 * @param usuario
	 */
	private void activateSessionContext(UsuarioSucupira usuario) {
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		if (usuario != null){
			UsuarioMBean usuarioMBean = new UsuarioMBean();
			usuarioMBean.setUsuario(usuario);
			getInfoUsuario().setUsuarioMBean(usuarioMBean);
		}
	}
	
	/**
	 * Desativa o contexto de sessão
	 */
	private void deactivateSessionContext() {
		boundSessionContext.deactivate();
	}
	
	@Asynchronous
	public void cadastra(MigracaoPrograma migracao, UsuarioSucupira usuario) throws Exception{
		
		cadastraVerificacao(migracao, usuario, null);
		
	}

	@Asynchronous
	public void cadastraVerificacao(MigracaoPrograma migracao, UsuarioSucupira usuario, StatusMigracaoDadosPrograma status) throws Exception{
		
		try {
			activateSessionContext(usuario);
			
			//Está sendo recuperado logo o email do usuário, pois quando ocorre alguma exceção
			//a transação é invalidada e não consegue mais realizar consultas
			String emailPrincipalUsuarioLogado = getDao(CorreioEletronicoDao.class).findEmailPrincipal(getUsuarioLogado().getId());
			
			StatusMigracaoNotificacaoImpl notificador = new StatusMigracaoNotificacaoImpl(status);
			try {
				
				validador.valida(migracao);
				
				/** Migração do Programa */
				userTransaction.begin();
					
					InstituicaoEnsino iesOrigem = null;
					Programa programaOrigem = null;
					InstituicaoEnsino iesDestino = null;
					Programa novoPrograma = null;
					migracao.setDadosMigradosRemovidosDestino(new DadosMigradosRemovidosDestino());
				
					Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> programaIesDePara = new HashMap<>();
					Map<Curso,Curso> cursoDePara = new HashMap<>();
					Map<AreaConcentracaoPrograma, AreaConcentracaoPrograma> areaDePara = new HashMap<>();
					Map<LinhaPesquisa, LinhaPesquisa> linhaDePara = new HashMap<>();
					Map<ProgramaFinanciador, ProgramaFinanciador> financiadorDePara = new HashMap<>();
					Map<FormularioMetadadoPrograma, FormularioMetadadoPrograma> formularioDePara = new HashMap<>();
					Map<Disciplina, Disciplina> disciplinaDePara = new HashMap<>();
					Map<RelacionamentoPessoa,RelacionamentoPessoa> relacionamentoDePara = new HashMap<>();
					Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara = new HashMap<>();
					Map<Docente, Docente> docenteDePara = new HashMap<>();
					Map<Orientacao,Orientacao> orientacaoDePara = new HashMap<>();
					Map<Discente, Discente> discenteDePara = new HashMap<>();
					Map<Turma, Turma> turmaDePara = new HashMap<>();
					Map<ProjetoPesquisa, ProjetoPesquisa> projetoPesquisaDePara = new HashMap<>();
					Map<Producao, Producao> producaoDePara = new HashMap<>();
					Map<ProducaoRelevante, ProducaoRelevante> relevantesDePara = new HashMap<>();
					Map<TrabalhoConclusao, TrabalhoConclusao> trabalhosDePara = new HashMap<>();
					
					if (migracao.getId() > 0) {
						
						MigracaoPrograma migracaoBD = getGenericDao().findByPrimaryKey(migracao);
						getGenericDao().detach(migracaoBD);
						iesOrigem = migracaoBD.getIesOrigem();
						programaOrigem = migracaoBD.getProgramaOrigem();
						iesDestino = migracaoBD.getIesDestino();
						novoPrograma = migracaoBD.getProgramaDestino();
						
						DadosMigradosDto dadosMigradosBD = MigracaoProgramaHelper.StringToDadosMigracaoDto(migracaoBD.getDetalheMigracao());
						
						if (ValidatorUtil.isNotEmpty(dadosMigradosBD.getProgramaIes())) {
							List<ProgramaInstituicaoEnsino> programaIesDestino = getGenericDao().findByField(ProgramaInstituicaoEnsino.class, "id", 
									new ArrayList<Long>(dadosMigradosBD.getProgramaIes().values()));
							for (Entry<Long,Long> par : dadosMigradosBD.getProgramaIes().entrySet()) {
								ProgramaInstituicaoEnsino key = new ProgramaInstituicaoEnsino();
								key.setId(par.getKey());
								
								ProgramaInstituicaoEnsino value = new ProgramaInstituicaoEnsino();
								value.setId(par.getValue());
								programaIesDePara.put(key, programaIesDestino.get(programaIesDestino.indexOf(value)));
							}
						}
						
						if (ValidatorUtil.isNotEmpty(dadosMigradosBD.getCursos())) {
							List<Curso> cursosDestino = getGenericDao().findByField(Curso.class, "id", 
									new ArrayList<Long>(dadosMigradosBD.getCursos().values()));
							
							for (Entry<Long,Long> par : dadosMigradosBD.getCursos().entrySet()) {
								Curso key = new Curso();
								key.setId(par.getKey());
								
								Curso value = new Curso();
								value.setId(par.getValue());
								cursoDePara.put(key, cursosDestino.get(cursosDestino.indexOf(value)));
							}
						}
						
						/** Carrega área de concentração migrada*/
						if (ValidatorUtil.isNotEmpty(dadosMigradosBD.getAreasConcentracao())) {
							List<AreaConcentracaoPrograma> areasDestino = getGenericDao().findByField(AreaConcentracaoPrograma.class, "id", 
									new ArrayList<Long>(dadosMigradosBD.getAreasConcentracao().values()));
							
							for (Entry<Long,Long> par : dadosMigradosBD.getAreasConcentracao().entrySet()) {
								AreaConcentracaoPrograma key = new AreaConcentracaoPrograma();
								key.setId(par.getKey());
								
								AreaConcentracaoPrograma value = new AreaConcentracaoPrograma();
								value.setId(par.getValue());
								areaDePara.put(key, areasDestino.get(areasDestino.indexOf(value)));
								if (migracao.getAreasConcentracao().contains(key))
									migracao.getAreasConcentracao().remove(key);
							}
						}
						
						/** Carrega linha de pesquisa migrada*/
						if (ValidatorUtil.isNotEmpty(dadosMigradosBD.getLinhasPesquisa())) {
							List<LinhaPesquisa> linhasDestino = getGenericDao().findByField(LinhaPesquisa.class, "id", 
									new ArrayList<Long>(dadosMigradosBD.getLinhasPesquisa().values()));
							
							for (Entry<Long,Long> par : dadosMigradosBD.getLinhasPesquisa().entrySet()) {
								LinhaPesquisa key = new LinhaPesquisa();
								key.setId(par.getKey());
								
								LinhaPesquisa value = new LinhaPesquisa();
								value.setId(par.getValue());
								
								linhaDePara.put(key, linhasDestino.get(linhasDestino.indexOf(value)));
								if (migracao.getLinhasPesquisa().contains(key))
									migracao.getLinhasPesquisa().remove(key);
							}
						}
						
						/** Carrega financiador migrado*/
						if (ValidatorUtil.isNotEmpty(dadosMigradosBD.getFinanciadores())) {
							List<ProgramaFinanciador> financiadorDestino = getGenericDao().findByField(ProgramaFinanciador.class, "id", 
									new ArrayList<Long>(dadosMigradosBD.getFinanciadores().values()));
							
							for (Entry<Long,Long> par : dadosMigradosBD.getFinanciadores().entrySet()) {
								ProgramaFinanciador key = new ProgramaFinanciador();
								key.setId(par.getKey());
								
								ProgramaFinanciador value = new ProgramaFinanciador();
								value.setId(par.getValue());
								
								financiadorDePara.put(key, financiadorDestino.get(financiadorDestino.indexOf(value)));
								if (migracao.getFinanciadores().contains(key))
									migracao.getFinanciadores().remove(key);
								
							}
						}
						
						/** Carrega conteudo metadados migrado*/
						for (Entry<Long,Long> par : dadosMigradosBD.getFormularios().entrySet()) {
							FormularioMetadadoPrograma key = new FormularioMetadadoPrograma();
							key.setId(par.getKey());
							
							FormularioMetadadoPrograma value = new FormularioMetadadoPrograma();
							value.setId(par.getValue());
							
							formularioDePara.put(key, value);
							if (migracao.getFormularios().contains(key))
								migracao.getFormularios().remove(key);
							
						}
						
						/** Carrega disciplina migrada*/
						if (ValidatorUtil.isNotEmpty(dadosMigradosBD.getDisciplinas())) {
							List<Disciplina> objDestino = getGenericDao().findByField(Disciplina.class, "id", 
									new ArrayList<Long>(dadosMigradosBD.getDisciplinas().values()));
							
							for (Entry<Long,Long> par : dadosMigradosBD.getDisciplinas().entrySet()) {
								Disciplina key = new Disciplina();
								key.setId(par.getKey());
								
								Disciplina value = new Disciplina();
								value.setId(par.getValue());
								
								disciplinaDePara.put(key, objDestino.get(objDestino.indexOf(value)));
								if (migracao.getDisciplinas().contains(key))
									migracao.getDisciplinas().remove(key);
								
							}
						}
						
						if (ValidatorUtil.isNotEmpty(dadosMigradosBD.getRelacionamentos())) {
							List<RelacionamentoPessoa> objDestino = getGenericDao().findByField(RelacionamentoPessoa.class, "id", 
									new ArrayList<Long>(dadosMigradosBD.getRelacionamentos().values()));
							
							for (Entry<Long,Long> par : dadosMigradosBD.getRelacionamentos().entrySet()) {
								RelacionamentoPessoa key = new RelacionamentoPessoa();
								key.setId(par.getKey());
								
								RelacionamentoPessoa value = new RelacionamentoPessoa();
								value.setId(par.getValue());
								
								relacionamentoDePara.put(key, objDestino.get(objDestino.indexOf(value)));
							}
						}
						
						/** Carrega Participante externo migrado*/
						if (ValidatorUtil.isNotEmpty(dadosMigradosBD.getParticipantes())) {
							List<ParticipanteProgramaIes> objDestino = getGenericDao().findByField(ParticipanteProgramaIes.class, "id", 
									new ArrayList<Long>(dadosMigradosBD.getParticipantes().values()));
						
							for (Entry<Long,Long> par : dadosMigradosBD.getParticipantes().entrySet()) {
								ParticipanteProgramaIes key = new ParticipanteProgramaIes();
								key.setId(par.getKey());
								
								ParticipanteProgramaIes value = new ParticipanteProgramaIes();
								value.setId(par.getValue());
								
								if (objDestino.contains(value))
									participanteDePara.put(key, objDestino.get(objDestino.indexOf(value)));
								else
									migracao.getDadosMigradosRemovidosDestino().getParticipantes().add(key.getId());
								
								if (migracao.getParticipantes().contains(key))
									migracao.getParticipantes().remove(key);
							}
						}
						
						/** Carrega Docente migrado*/
						if (ValidatorUtil.isNotEmpty(dadosMigradosBD.getDocentes())) {
							List<Docente> objDestino = getGenericDao().findByField(Docente.class, "id", 
									new ArrayList<Long>(dadosMigradosBD.getDocentes().values()));
						
							for (Entry<Long,Long> par : dadosMigradosBD.getDocentes().entrySet()) {
								Docente key = new Docente();
								key.setId(par.getKey());
								
								Docente value = new Docente();
								value.setId(par.getValue());
								
								docenteDePara.put(key, objDestino.get(objDestino.indexOf(value)));
								if (migracao.getDocentes().contains(key))
									migracao.getDocentes().remove(key);
								
							}
						}
						
						/** Carrega Discente migrado*/ 
						if (ValidatorUtil.isNotEmpty(dadosMigradosBD.getDiscentes())) {
							List<Discente> objDestino = getGenericDao().findByField(Discente.class, "id", 
									new ArrayList<Long>(dadosMigradosBD.getDiscentes().values()));
						
							for (Entry<Long,Long> par : dadosMigradosBD.getDiscentes().entrySet()) {
								Discente key = new Discente();
								key.setId(par.getKey());
								
								Discente value = new Discente();
								value.setId(par.getValue());
								if (objDestino.contains(value)) 
									discenteDePara.put(key, objDestino.get(objDestino.indexOf(value)));
								else
									migracao.getDadosMigradosRemovidosDestino().getDiscentes().add(key.getId());
								
								if (migracao.getDiscentes().contains(key))
									migracao.getDiscentes().remove(key);
							}
						}
						
						/** Carrega Turma migrada*/
						for (Entry<Long,Long> par : dadosMigradosBD.getTurmas().entrySet()) {
							Turma key = new Turma();
							key.setId(par.getKey());
							
							Turma value = new Turma();
							value.setId(par.getValue());
							
							turmaDePara.put(key, value);
							if (migracao.getTurmas().contains(key))
								migracao.getTurmas().remove(key);
							
						}
						
						/** Carrega Projeto de Pesquisa migrado*/
						for (Entry<Long,Long> par : dadosMigradosBD.getProjetosPesquisa().entrySet()) {
							ProjetoPesquisa key = new ProjetoPesquisa();
							key.setId(par.getKey());
							
							ProjetoPesquisa value = new ProjetoPesquisa();
							value.setId(par.getValue());
							
							projetoPesquisaDePara.put(key, value);
							if (migracao.getProjetosPesquisa().contains(key))
								migracao.getProjetosPesquisa().remove(key);
							
						}
						
						/** Carrega Produção migrada*/
						for (Entry<Long,Long> par : dadosMigradosBD.getProducoes().entrySet()) {
							Producao key = new Producao();
							key.setId(par.getKey());
							
							Producao value = new Producao();
							value.setId(par.getValue());
							
							producaoDePara.put(key, value);
							if (migracao.getProducoes().contains(key))
								migracao.getProducoes().remove(key);
							
						}
						
						/** Carrega Produção Relevante migrada*/
						for (Entry<Long,Long> par : dadosMigradosBD.getProducoesRelevantes().entrySet()) {
							ProducaoRelevante key = new ProducaoRelevante();
							key.setId(par.getKey());
							
							ProducaoRelevante value = new ProducaoRelevante();
							value.setId(par.getValue());
							
							relevantesDePara.put(key, value);
							if (migracao.getProducoesRelevantes().contains(key))
								migracao.getProducoesRelevantes().remove(key);
							
						}
						
						/** Carrega Trabalho de Conclusão migrada*/
						for (Entry<Long,Long> par : dadosMigradosBD.getTrabalhosConclusao().entrySet()) {
							TrabalhoConclusao key = new TrabalhoConclusao();
							key.setId(par.getKey());
							
							TrabalhoConclusao value = new TrabalhoConclusao();
							value.setId(par.getValue());
							
							trabalhosDePara.put(key, value);
							if (migracao.getTrabalhosConclusao().contains(key))
								migracao.getTrabalhosConclusao().remove(key);
							
						}
						
					} else {
						
						iesOrigem = getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(migracao.getIesOrigem().getId());
						programaOrigem = getDao(ProgramaDao.class).findById(migracao.getProgramaOrigem().getId());
						
						iesDestino = genericDao.findByPrimaryKey(migracao.getIesDestino());
						
						migracao.setDataMigracao(new Date());
						migracao.setIesOrigem(iesOrigem);
						migracao.setProgramaOrigem(programaOrigem);
						migracao.setIesDestino(iesDestino);
						
						novoPrograma = migraPrograma(migracao, programaOrigem, iesDestino, notificador);
						migracao.setProgramaDestino(novoPrograma);
						
						/** Migração da associação do programa com a nova instituição ensino */
						programaIesDePara = migraProgramaInstituicao(migracao,
								programaOrigem, iesDestino, novoPrograma, notificador);
						
						/** Migração de curso */
						cursoDePara = migraCurso(migracao,programaOrigem, novoPrograma, notificador);
						
					}
					
					/** Migração de área de concentração */
					areaDePara.putAll(migraAreaConcentracao(migracao, programaOrigem, novoPrograma, cursoDePara, notificador));
					
					/** Migração da linha de pesquisa */
					linhaDePara.putAll(migraLinhaPesquisa(migracao, programaOrigem,
							novoPrograma, areaDePara, notificador));
					
					/** Migração de financiador */
					financiadorDePara.putAll(migraProgramaFinanciador(migracao, programaOrigem, 
							novoPrograma, notificador));
					
					/** Migração de conteudo metadados */
					formularioDePara.putAll(migraFormulario(migracao, programaOrigem, novoPrograma, notificador));
					
					/** Migração de disciplina */
					disciplinaDePara.putAll(migraDisciplina(migracao, programaOrigem, novoPrograma,
							programaIesDePara, cursoDePara, areaDePara, notificador));
					
					/** Migração de Participante externo */
					participanteDePara.putAll(migraParticipanteExterno(migracao, programaOrigem, novoPrograma, 
							programaIesDePara, relacionamentoDePara, notificador));
					
					/** Migração de Docente */
					docenteDePara.putAll(migraDocente(migracao, programaOrigem, novoPrograma,
							programaIesDePara, relacionamentoDePara, notificador, cursoDePara));
					
					/** Migração de Discente */ 
					discenteDePara.putAll(migraDiscente(migracao, programaOrigem, novoPrograma,
							programaIesDePara, cursoDePara, relacionamentoDePara, orientacaoDePara, notificador));
					
					/** Migração de Turma */
					turmaDePara.putAll(migraTurma(migracao, programaOrigem, novoPrograma, programaIesDePara,
							cursoDePara, disciplinaDePara, relacionamentoDePara, participanteDePara, docenteDePara,
							discenteDePara, notificador));
					
					/** Migração de Projeto de Pesquisa */
					projetoPesquisaDePara.putAll(migraProjetoPesquisa(migracao,
							programaOrigem, novoPrograma, linhaDePara, financiadorDePara, relacionamentoDePara,
							participanteDePara, docenteDePara, discenteDePara, notificador));
					
					/** Migração de Produção */
					producaoDePara.putAll(migraProducaoIntelectual(migracao, iesOrigem, programaOrigem,
							iesDestino, novoPrograma, areaDePara, linhaDePara, relacionamentoDePara, participanteDePara,
							docenteDePara, discenteDePara, projetoPesquisaDePara, notificador));
					
					/** Migração de Produção Relevante */
					relevantesDePara.putAll(migraProducaoRelevante(migracao, iesOrigem,
							programaOrigem, iesDestino, novoPrograma, areaDePara, linhaDePara, relacionamentoDePara,
							participanteDePara, docenteDePara, discenteDePara, projetoPesquisaDePara, producaoDePara,
							notificador));
					
					/** Migracão de Trabalho de Conclusão */
					trabalhosDePara.putAll(migraTrabalhoConclusao(migracao, iesOrigem,
							programaOrigem, iesDestino, novoPrograma, areaDePara, linhaDePara, financiadorDePara,
							relacionamentoDePara, participanteDePara, docenteDePara, orientacaoDePara, discenteDePara,
							projetoPesquisaDePara, notificador));
					
					DadosMigradosDto dadosMigrados = new DadosMigradosDto();
					dadosMigrados.parseAll(programaIesDePara,cursoDePara,areaDePara,linhaDePara,financiadorDePara,formularioDePara,disciplinaDePara,
							relacionamentoDePara,docenteDePara,participanteDePara,discenteDePara,turmaDePara,projetoPesquisaDePara,producaoDePara,
							relevantesDePara,trabalhosDePara,migracao.getConceitos());
					
					migracao.setDetalheMigracao(MigracaoProgramaHelper.dadosMigracaoToString(dadosMigrados));
					
					if (ValidatorUtil.isEmpty(migracao.getCursoOrigem()))
						migracao.setCursoOrigem(null);
				
					save(migracao);
					
					notificador.status.setConcluido(true);
				userTransaction.commit();
				
				StringBuilder msg = new StringBuilder("Processo de migração realizado com sucesso.");
				msg.append("<br /><br />");
				msg.append("Instituição de Origem: "+migracao.getIesOrigem().getNomeSigla());
				msg.append("<br />");
				msg.append("Programa de Origem: "+migracao.getProgramaOrigem().getDescricao());
				msg.append("<br />");
				msg.append("Instituição de Destino: "+migracao.getIesDestino().getNomeSigla());
				msg.append("<br />");
				msg.append("Programa de Destino: "+migracao.getProgramaDestino().getDescricao());
				msg.append("<br /><br />");
				msg.append("[Detalhes da migração]");
				msg.append("<br /><br />");
				msg.append(migracao.getDetalheMigracao());
				
				enviarEmail(emailPrincipalUsuarioLogado, "Migração de Programa - SUCESSO", msg.toString());
				
				List<Long> idsRelacionamento = new ArrayList<>();
				for (Docente docente : docenteDePara.keySet())
					idsRelacionamento.add(docente.getRelacionamentoPessoa().getId());
				
				Map<Long,VinculoEmprego> vinculos = getDao(VinculoEmpregoDao.class).findByRelacionamentosPrograma(idsRelacionamento, programaOrigem.getId());
				
				userTransaction.begin();
				
					String pontoEntrada = parametroDao.getParametro(ParametrosGerais.ENDRECO_CADASTRO_PESSOAS);
				
					ServicoPessoa servicoPessoa = new ServicoPessoa(pontoEntrada);
					servicoPessoa.setInfo(getInfoUsuario().getUsuarioMBean());
				
					for (Entry<RelacionamentoPessoa,RelacionamentoPessoa> pares : relacionamentoDePara.entrySet()){
						
						if (vinculos.containsKey(pares.getKey().getId())){
							VinculoEmprego novoVinculo = CloneUtil.clone(vinculos.get(pares.getKey().getId()));
							novoVinculo.setId(0);
							novoVinculo.setRelacionamentoPessoa(pares.getValue());
							novoVinculo.setIdPrograma(novoPrograma.getId());
							
							servicoPessoa.cadastrarVinculo(novoVinculo);
						}
					}
					
				userTransaction.commit();
			} catch (Exception e){
				userTransaction.rollback();
				
				StringBuilder msg = new StringBuilder("Ocorreu um erro ao realizar a migração.");
				msg.append("<br /><br />");
				msg.append("Instituição de Origem: "+migracao.getIesOrigem().getNomeSigla());
				msg.append("<br />");
				msg.append("Programa de Origem: "+migracao.getProgramaOrigem().getDescricao());
				msg.append("<br />");
				msg.append("Instituição de Destino: "+migracao.getIesDestino().getNomeSigla());
				msg.append("<br />");
				msg.append("Programa de Destino: "+migracao.getProgramaDestino().getDescricao());
				msg.append("<br /><br />");
				if (e instanceof NegocioException){
					for (String msgErro : (((NegocioException) e).getListaMensagens()).getMensagens()){
						msg.append("<br />");
						msg.append(msgErro);
					}
				} else {
					msg.append(e.getMessage());
				}
				
				if (notificador.getStatus() != null && !notificador.getStatus().getErro().containsValue(true)){
					if (e instanceof NegocioException){
						notificador.verificaAtribuiErroStatus(MigracaoPrograma.class, ((NegocioException) e).getListaMensagens());
					}else{
						ListaMensagemNegocio erro = new ListaMensagemNegocio();
						erro.addErro(e.getMessage());
						notificador.verificaAtribuiErroStatus(MigracaoPrograma.class, new ListaMensagemNegocio());
					}
				}
				
				enviarEmail(emailPrincipalUsuarioLogado, "Migração de Programa - ERRO", msg.toString());
				
				e.printStackTrace();
				throw new NegocioException(msg.toString(),e.getCause());
			} 
		} finally {
			deactivateSessionContext();
		}
	}
	
	/**
	 * @param programaOrigem
	 * @param iesDestino
	 * @return
	 * @throws NegocioException
	 */
	private Programa migraPrograma(MigracaoPrograma migracao, Programa programaOrigem, InstituicaoEnsino iesDestino, 
			StatusMigracaoNotificacaoImpl status) throws NegocioException {
		
		Programa novoPrograma = null;
		try {
			status.verificaAtribuiValorStatus(Programa.class, programaOrigem.getId(), 0L);
			
			if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA)){
				novoPrograma = processadorPrograma.migraPrograma(programaOrigem, iesDestino);
			} else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO)){
				novoPrograma = getGenericDao().findByPrimaryKey(migracao.getProgramaDestino());
				novoPrograma.setCursos(getDao(CursoDao.class).findAtivosByPrograma(novoPrograma.getId(), true));
			}
			
			status.verificaAtribuiValorStatus(Programa.class, programaOrigem.getId(), novoPrograma.getId());
		} catch (NegocioException e){
			status.verificaAtribuiErroStatus(Programa.class, e.getListaMensagens());
			throw e;
		}
		return novoPrograma;
	}

	/**
	 * @param programaOrigem
	 * @param iesDestino
	 * @param novoPrograma
	 * @return
	 * @throws NegocioException
	 */
	private Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> migraProgramaInstituicao(MigracaoPrograma migracao, Programa programaOrigem,
			InstituicaoEnsino iesDestino, Programa novoPrograma, StatusMigracaoNotificacaoImpl status) throws NegocioException {
		Map<ProgramaInstituicaoEnsino,ProgramaInstituicaoEnsino> programaIesDePara = new HashMap<>();
		
		try {
			if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA)){
				programaIesDePara = processadorProgramaIes.migraProgramaInstituicaoEnsino(iesDestino, programaOrigem, novoPrograma);
				
				status.verificaAtribuiValorStatus(ProgramaInstituicaoEnsino.class, programaIesDePara);
			} else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO)){
				ProgramaInstituicaoEnsino programaIesOrigemPrincipal = getDao(ProgramaInstituicaoEnsinoDao.class).findPrincipalProjetadoByPrograma(programaOrigem.getId());
				ProgramaInstituicaoEnsino programaIesDestinoPrincipal = getDao(ProgramaInstituicaoEnsinoDao.class).findPrincipalProjetadoByPrograma(novoPrograma.getId());
				
				programaIesDePara.put(programaIesOrigemPrincipal, programaIesDestinoPrincipal);
				status.verificaAtribuiValorStatus(ProgramaInstituicaoEnsino.class, programaIesOrigemPrincipal.getId(), programaIesDestinoPrincipal.getId());
				
				List<ProgramaInstituicaoEnsino> programasIesOrigem = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(programaOrigem.getId());
				status.verificaAtribuiValorStatus(ProgramaInstituicaoEnsino.class, programasIesOrigem);
				
				List<ProgramaInstituicaoEnsino> programasIesDestino = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(novoPrograma.getId());
				for (ProgramaInstituicaoEnsino programaIesOrigem : programasIesOrigem){
					
					if (!programaIesDePara.containsKey(programaIesOrigem)){
						boolean existeEquivalente = false;
						
						for (ProgramaInstituicaoEnsino programaIesDestino : programasIesDestino){
							if (programaIesOrigem.getInstituicaoEnsino().equals(programaIesDestino.getInstituicaoEnsino())){
								programaIesDePara.put(programaIesOrigem, programaIesDestino);
								status.verificaAtribuiValorStatus(ProgramaInstituicaoEnsino.class, programaIesOrigem.getId(),programaIesDestino.getId());
								existeEquivalente = true;
								break;
							}
						}
						
						if (!existeEquivalente){
							programaIesDePara.put(programaIesOrigem, programaIesDestinoPrincipal);
							status.verificaAtribuiValorStatus(ProgramaInstituicaoEnsino.class, programaIesOrigem.getId(),programaIesDestinoPrincipal.getId());
						}
					}
					
				}
			}
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(ProgramaInstituicaoEnsino.class, e.getListaMensagens());
			throw e;
		}
		return programaIesDePara;
	}
	
	/**
	 * @param programaOrigem
	 * @param cursosOrigem
	 * @param novoPrograma
	 * @return
	 * @throws NegocioException
	 */
	private Map<Curso, Curso> migraCurso(MigracaoPrograma migracao, Programa programaOrigem, Programa novoPrograma, StatusMigracaoNotificacaoImpl status)
			throws NegocioException {
		
		try {
			
			List<Curso> cursosOrigem = getDao(CursoDao.class).findAtivosByPrograma(programaOrigem.getId(), true);
			status.verificaAtribuiValorStatus(Curso.class, cursosOrigem);
			
			Map<Curso,CursoConceito> conceitos = getDao(CursoConceitoDao.class).findByCurso(SucupiraUtil.getIdsObjetos(cursosOrigem));
			for (Curso c : cursosOrigem){
				if (conceitos.containsKey(c))
					c.setCursoConceito(conceitos.get(c));
			}
			
			Map<Curso,Curso> cursoDePara = new HashMap<>();
			if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA)){
				cursoDePara = processadorCurso.migraCurso(cursosOrigem, programaOrigem, novoPrograma,migracao.getTipo());
				status.verificaAtribuiValorStatus(Curso.class, cursoDePara);
			} else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO)){
				
				List<Curso> novosCursos = new ArrayList<>();
				List<Curso> cursosDevativacao = new ArrayList<>();
				if (programaOrigem.getModalidade().equals(novoPrograma.getModalidade())){
					
					Map<GrauAcademico,Curso> grauCurso = new HashMap<>();
					
					for (Curso c : novoPrograma.getCursos()){
						c.setPrograma(novoPrograma);
						grauCurso.put(c.getGrauAcademico(), c);
					}
					
					for (Curso c : cursosOrigem){
						if (grauCurso.containsKey(c.getGrauAcademico())){
							cursoDePara.put(c, grauCurso.get(c.getGrauAcademico()));
							status.verificaAtribuiValorStatus(Curso.class, c.getId(), grauCurso.get(c.getGrauAcademico()).getId());
						} else
							novosCursos.add(c);
					}
					
				} else {
					
					Map<GrauAcademico,Curso> grauCurso = new HashMap<>();
					
					for (Curso c : novoPrograma.getCursos()){
						c.setPrograma(novoPrograma);
						grauCurso.put(c.getGrauAcademico(), c);
					}
					
					for (Curso c : cursosOrigem){
						c.setPrograma(programaOrigem);
						boolean existeEquivalente = false;
						for (Entry<GrauAcademico, Curso> pares : grauCurso.entrySet()){
							
							if ((c.getGrauAcademico().isMestradoAcademicoOrProfissional() && pares.getKey().isMestradoAcademicoOrProfissional()) 
									|| (c.getGrauAcademico().isDoutoradoAcademicoOrProfissional() && pares.getKey().isDoutoradoAcademicoOrProfissional())){	
								Curso cursoEquivalente = getGenericDao().findByPrimaryKey(pares.getValue());
								
								cursoDePara.put(c, cursoEquivalente);
								cursosDevativacao.add(c);

								status.verificaAtribuiValorStatus(Curso.class, c.getId(),cursoEquivalente.getId());
								
								existeEquivalente = true;
								break;
							}
							
						}
						if (!existeEquivalente)
							novosCursos.add(c);
					}
					
				}
				
				if (ValidatorUtil.isNotEmpty(novosCursos)){
					cursoDePara.putAll(processadorCurso.fundiCurso(novosCursos, programaOrigem, novoPrograma));
					status.verificaAtribuiValorStatus(Curso.class, cursoDePara);
				}
				
				try {
					for (Entry<GrauAcademico, Curso> pares : migracao.getConceitos().entrySet()){
						if (cursoDePara.containsKey(pares.getValue())){
							CursoConceito novoConceito = CloneUtil.clone(conceitos.get(pares.getValue()));
							
							processadorCursoConceito.cadastrarConceito(cursoDePara.get(pares.getValue()), novoConceito.getCsConceito(), 
									EOrigemConceito.valueOf(migracao.getTipo().getTitulo().trim().replace(" ", "_").replace("ã", "a").toUpperCase()), 
									CalendarUtil.getAno(migracao.getDataReferencia()));
						}
					}
					
					for (Curso c : cursosDevativacao)
						processadorCurso.atualizarSituacaoCurso(c, new TipoSituacao(TipoSituacao.EM_DESATIVACAO));
					
				} catch (Exception e) {
					NegocioException ex = new NegocioException("Ocorreu um erro ao fundir os conceitos dos cursos.", e.getCause());
					if (e instanceof NegocioException)
						ex.getListaMensagens().addAll(((NegocioException) e).getListaMensagens());
					
					throw ex;
				}
			}
			return cursoDePara;
		} catch (NegocioException e){
			status.verificaAtribuiErroStatus(Curso.class, e.getListaMensagens());
			throw e;
		}
	}
	
	/**
	 * @param migracao
	 * @param programaOrigem
	 * @param novoPrograma
	 * @param cursoDePara
	 * @return
	 * @throws NegocioException
	 */
	private Map<AreaConcentracaoPrograma, AreaConcentracaoPrograma> migraAreaConcentracao(MigracaoPrograma migracao,
			Programa programaOrigem, Programa novoPrograma, Map<Curso, Curso> cursoDePara, StatusMigracaoNotificacaoImpl status) throws NegocioException {
		
		try {
			Map<AreaConcentracaoPrograma, AreaConcentracaoPrograma> areaDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getAreasConcentracao())){
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA)){
					areaDePara = processadorAreaConcentracaoPrograma.migraAreaConcentracaoPrograma(migracao.getAreasConcentracao(), programaOrigem, novoPrograma);
				
					/** Migração da associação de área de concentração com o curso */
					processadorAreaCurso.migraAreaConcentracaoProgramaCurso(cursoDePara, areaDePara);
				} else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO)) {
					areaDePara = processadorAreaConcentracaoPrograma.fundiAreaConcentracaoPrograma(migracao.getAreasConcentracao(), migracao.getDataReferencia(), 
							programaOrigem, novoPrograma);
					
					processadorAreaCurso.fundiAreaConcentracaoProgramaCurso(cursoDePara, areaDePara, migracao.getDataReferencia());
				}
				status.verificaAtribuiValorStatus(AreaConcentracaoPrograma.class, areaDePara);
			}
			return areaDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(AreaConcentracaoPrograma.class, e.getListaMensagens());
			
			throw e;
		}
	}
	
	/**
	 * @param migracao
	 * @param programaOrigem
	 * @param novoPrograma
	 * @param areaDePara
	 * @return
	 * @throws NegocioException
	 */
	private Map<LinhaPesquisa, LinhaPesquisa> migraLinhaPesquisa(MigracaoPrograma migracao, Programa programaOrigem,
			Programa novoPrograma, Map<AreaConcentracaoPrograma, AreaConcentracaoPrograma> areaDePara, StatusMigracaoNotificacaoImpl status)
			throws NegocioException {
		try {
			Map<LinhaPesquisa,LinhaPesquisa> linhaDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getLinhasPesquisa())){
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					linhaDePara = processadorLinha.migraLinhaPesquisa(migracao.getLinhasPesquisa(), programaOrigem, novoPrograma, areaDePara, status);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					linhaDePara = processadorLinha.fundiLinhaPesquisa(migracao.getLinhasPesquisa(), programaOrigem, novoPrograma, migracao.getDataReferencia(), 
							areaDePara, status);
			}
			return linhaDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(LinhaPesquisa.class, e.getListaMensagens());
			
			throw e;
		}
	}
	
	/**
	 * @param migracao
	 * @param programaOrigem
	 * @param novoPrograma
	 * @return
	 * @throws NegocioException
	 */
	private Map<ProgramaFinanciador, ProgramaFinanciador> migraProgramaFinanciador(MigracaoPrograma migracao,
			Programa programaOrigem, Programa novoPrograma, StatusMigracaoNotificacaoImpl status) throws NegocioException {
		try {
			Map<ProgramaFinanciador,ProgramaFinanciador> financiadorDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getFinanciadores())) {
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					financiadorDePara = processadorFinanciador.migraProgramaFinanciador(migracao.getFinanciadores(), programaOrigem, novoPrograma, status);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					financiadorDePara = processadorFinanciador.fundiProgramaFinanciador(migracao.getFinanciadores(), programaOrigem, novoPrograma, migracao.getDataReferencia(), status);
			}
			return financiadorDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(ProgramaFinanciador.class, e.getListaMensagens());
			
			throw e;
		}
	}
	
	/**
	 * @param migracao
	 * @param programaOrigem
	 * @param novoPrograma
	 * @return
	 * @throws NegocioException
	 */
	private Map<FormularioMetadadoPrograma, FormularioMetadadoPrograma> migraFormulario(MigracaoPrograma migracao,
			Programa programaOrigem, Programa novoPrograma, StatusMigracaoNotificacaoImpl status) throws NegocioException {
		
		try {
			Map<FormularioMetadadoPrograma,FormularioMetadadoPrograma> formularioDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getFormularios()) && migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA)){
				
				formularioDePara = processadorConteudoMetadado.migraConteudoMetadado(migracao.getFormularios(), programaOrigem, novoPrograma, status);
			}
			return formularioDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(FormularioMetadadoPrograma.class, e.getListaMensagens());
			
			throw e;
		}
	}
	
	/**
	 * @param migracao
	 * @param programaOrigem
	 * @param novoPrograma
	 * @param programaIesDePara
	 * @param cursoDePara
	 * @param areaDePara
	 * @return
	 * @throws NegocioException
	 */
	private Map<Disciplina, Disciplina> migraDisciplina(MigracaoPrograma migracao, Programa programaOrigem,
			Programa novoPrograma, Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> programaIesDePara,
			Map<Curso, Curso> cursoDePara, Map<AreaConcentracaoPrograma, AreaConcentracaoPrograma> areaDePara,
			StatusMigracaoNotificacaoImpl status)
			throws NegocioException {
		
		try {
			Map<Disciplina,Disciplina> disciplinaDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getDisciplinas())){
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					disciplinaDePara = processadorDisciplina.migraDisciplina(migracao.getDisciplinas(),programaIesDePara, cursoDePara, areaDePara, programaOrigem, novoPrograma,
							status);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					disciplinaDePara = processadorDisciplina.fundiDisciplina(migracao.getDisciplinas(),programaIesDePara, cursoDePara, areaDePara, programaOrigem, novoPrograma, 
							migracao.getDataReferencia(), status);
			}
			return disciplinaDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(Disciplina.class, e.getListaMensagens());
			
			throw e;
		}
	}
	
	/**
	 * @param migracao
	 * @param programaOrigem
	 * @param novoPrograma
	 * @param programaIesDePara
	 * @param relacionamentoDePara
	 * @return
	 * @throws NegocioException
	 */
	private Map<ParticipanteProgramaIes, ParticipanteProgramaIes> migraParticipanteExterno(MigracaoPrograma migracao,
			Programa programaOrigem, Programa novoPrograma, Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> programaIesDePara,
			Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, StatusMigracaoNotificacaoImpl status) throws NegocioException {
		
		try {
			Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getParticipantes())){
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					participanteDePara = processadorParticipanteExterno.migraParticipanteExterno(migracao.getParticipantes(),programaIesDePara, relacionamentoDePara, 
							programaOrigem, novoPrograma, migracao.getDataReferencia(), status);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					participanteDePara = processadorParticipanteExterno.fundiParticipanteExterno(migracao.getParticipantes(),programaIesDePara, relacionamentoDePara, 
							programaOrigem, novoPrograma, migracao.getDataReferencia(), status);
			}
			return participanteDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(ParticipanteProgramaIes.class, e.getListaMensagens());
			
			throw e;
		}
	}
	
	/**
	 * @param migracao
	 * @param programaOrigem
	 * @param novoPrograma
	 * @param programaIesDePara
	 * @param relacionamentoDePara
	 * @param cursoDePara 
	 * @return
	 * @throws NegocioException
	 */
	private Map<Docente, Docente> migraDocente(MigracaoPrograma migracao, Programa programaOrigem, Programa novoPrograma, 
			Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> programaIesDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, 
			StatusMigracaoNotificacaoImpl status, Map<Curso, Curso> cursoDePara) throws NegocioException {
		
		try {
			Map<Docente,Docente> docenteDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getDocentes())){
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					docenteDePara = processadorDocente.migraDocente(migracao.getDocentes(), programaIesDePara, relacionamentoDePara, programaOrigem, novoPrograma, 
							migracao.getDataReferencia(), status, cursoDePara);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					docenteDePara = processadorDocente.fundiDocente(migracao.getDocentes(), programaIesDePara, relacionamentoDePara, programaOrigem, novoPrograma, 
							migracao.getDataReferencia(), status, cursoDePara);
			}
			return docenteDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(Docente.class, e.getListaMensagens());
			
			throw e;
		}
	}
	
	/**
	 * @param migracao
	 * @param programaOrigem
	 * @param novoPrograma
	 * @param programaIesDePara
	 * @param cursoDePara
	 * @param relacionamentoDePara
	 * @param orientacaoDePara
	 * @return
	 * @throws NegocioException
	 */
	private Map<Discente, Discente> migraDiscente(MigracaoPrograma migracao, Programa programaOrigem,
			Programa novoPrograma, Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> programaIesDePara,
			Map<Curso, Curso> cursoDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara,
			Map<Orientacao, Orientacao> orientacaoDePara, StatusMigracaoNotificacaoImpl status) throws NegocioException {
		
		Map<Discente,Discente> discenteDePara = new HashMap<>();
		
		try {
			if (ValidatorUtil.isNotEmpty(migracao.getDiscentes())) {
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					discenteDePara = processadorDiscente.migraDiscente(migracao.getDiscentes(), cursoDePara, programaIesDePara, relacionamentoDePara, orientacaoDePara, 
							programaOrigem, novoPrograma, migracao.getDataReferencia(), status);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					discenteDePara = processadorDiscente.fundiDiscente(migracao.getDiscentes(), cursoDePara, programaIesDePara, relacionamentoDePara, orientacaoDePara, 
							programaOrigem, novoPrograma, migracao.getDataReferencia(), status);
			}
			return discenteDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(Discente.class, e.getListaMensagens());
			
			throw e;
		}
	}
	
	/**
	 * @param migracao
	 * @param programaOrigem
	 * @param novoPrograma
	 * @param programaIesDePara
	 * @param cursoDePara
	 * @param disciplinaDePara
	 * @param relacionamentoDePara
	 * @param participanteDePara
	 * @param docenteDePara
	 * @param discenteDePara
	 * @return
	 * @throws NegocioException
	 */
	private Map<Turma, Turma> migraTurma(MigracaoPrograma migracao, Programa programaOrigem, Programa novoPrograma,
			Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> programaIesDePara, Map<Curso, Curso> cursoDePara,
			Map<Disciplina, Disciplina> disciplinaDePara,Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara,
			Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara,Map<Docente, Docente> docenteDePara, 
			Map<Discente, Discente> discenteDePara, StatusMigracaoNotificacaoImpl status) throws NegocioException {
		
		try {
			Map<Turma,Turma> turmaDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getTurmas())) {
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					turmaDePara = processadorTurma.migraTurma(migracao.getTurmas(), programaIesDePara, disciplinaDePara, cursoDePara, 
						relacionamentoDePara, docenteDePara, discenteDePara, participanteDePara, programaOrigem, novoPrograma, status);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					turmaDePara = processadorTurma.fundiTurma(migracao.getTurmas(), programaIesDePara, disciplinaDePara, cursoDePara, 
							relacionamentoDePara, docenteDePara, discenteDePara, participanteDePara, programaOrigem, novoPrograma, 
							migracao.getDataReferencia(), status);
			}
			return turmaDePara;
		} catch (NegocioException e) {
				status.verificaAtribuiErroStatus(Turma.class, e.getListaMensagens());
				
				throw e;
			}
	}

	/**
	 * @param migracao
	 * @param programaOrigem
	 * @param novoPrograma
	 * @param linhaDePara
	 * @param financiadorDePara
	 * @param relacionamentoDePara
	 * @param participanteDePara
	 * @param docenteDePara
	 * @param discenteDePara
	 * @return
	 * @throws NegocioException
	 */
	private Map<ProjetoPesquisa, ProjetoPesquisa> migraProjetoPesquisa(MigracaoPrograma migracao,Programa programaOrigem, Programa novoPrograma, 
			Map<LinhaPesquisa, LinhaPesquisa> linhaDePara, Map<ProgramaFinanciador, ProgramaFinanciador> financiadorDePara, 
			Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara,
			Map<Docente, Docente> docenteDePara, Map<Discente, Discente> discenteDePara, StatusMigracaoNotificacaoImpl status) throws NegocioException {
		
		try {
			Map<ProjetoPesquisa, ProjetoPesquisa> projetoPesquisaDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getProjetosPesquisa())){
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					projetoPesquisaDePara = processadorProjetoPesquisa.migraProjetoPesquisa(migracao.getProjetosPesquisa(), financiadorDePara, linhaDePara, 
							relacionamentoDePara, docenteDePara, discenteDePara, participanteDePara, programaOrigem, novoPrograma, status);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					projetoPesquisaDePara = processadorProjetoPesquisa.fundiProjetoPesquisa(migracao.getProjetosPesquisa(), financiadorDePara, linhaDePara, 
							relacionamentoDePara, docenteDePara, discenteDePara, participanteDePara, programaOrigem, novoPrograma, migracao.getDataReferencia(),
							status);
			}
			return projetoPesquisaDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(ProjetoPesquisa.class, e.getListaMensagens());
			
			throw e;
		}
	}

	/**
	 * @param migracao
	 * @param iesOrigem
	 * @param programaOrigem
	 * @param iesDestino
	 * @param novoPrograma
	 * @param areaDePara
	 * @param linhaDePara
	 * @param relacionamentoDePara
	 * @param participanteDePara
	 * @param docenteDePara
	 * @param discenteDePara
	 * @param projetoPesquisaDePara
	 * @return
	 * @throws NegocioException
	 */
	private Map<Producao, Producao> migraProducaoIntelectual(MigracaoPrograma migracao, InstituicaoEnsino iesOrigem, Programa programaOrigem, 
			InstituicaoEnsino iesDestino, Programa novoPrograma, Map<AreaConcentracaoPrograma, AreaConcentracaoPrograma> areaDePara,
			Map<LinhaPesquisa, LinhaPesquisa> linhaDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara,
			Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara, Map<Docente, Docente> docenteDePara, 
			Map<Discente, Discente> discenteDePara, Map<ProjetoPesquisa, ProjetoPesquisa> projetoPesquisaDePara,
			StatusMigracaoNotificacaoImpl status) throws NegocioException {
		
		try {
			Map<Producao,Producao> producaoDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getProducoes())){
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					producaoDePara = processadorProducao.migraProducao(migracao.getProducoes(), relacionamentoDePara, docenteDePara, discenteDePara, 
						participanteDePara, iesOrigem, projetoPesquisaDePara, areaDePara, linhaDePara, iesDestino, programaOrigem, novoPrograma, status);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					producaoDePara = processadorProducao.fundiProducao(migracao, migracao.getProducoes(), relacionamentoDePara, docenteDePara, discenteDePara, 
							participanteDePara, iesOrigem, projetoPesquisaDePara, areaDePara, linhaDePara, iesDestino, programaOrigem, novoPrograma, 
							migracao.getDataReferencia(), status);
			}
			return producaoDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(Producao.class, e.getListaMensagens());
			
			throw e;
		}
	}

	/**
	 * @param migracao
	 * @param iesOrigem
	 * @param programaOrigem
	 * @param iesDestino
	 * @param novoPrograma
	 * @param areaDePara
	 * @param linhaDePara
	 * @param relacionamentoDePara
	 * @param participanteDePara
	 * @param docenteDePara
	 * @param discenteDePara
	 * @param projetoPesquisaDePara
	 * @param producaoDePara
	 * @return
	 * @throws NegocioException
	 */
	private Map<ProducaoRelevante, ProducaoRelevante> migraProducaoRelevante(MigracaoPrograma migracao, InstituicaoEnsino iesOrigem, 
			Programa programaOrigem, InstituicaoEnsino iesDestino, Programa novoPrograma, Map<AreaConcentracaoPrograma, AreaConcentracaoPrograma> areaDePara,
			Map<LinhaPesquisa, LinhaPesquisa> linhaDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara,
			Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara, Map<Docente, Docente> docenteDePara, Map<Discente, Discente> discenteDePara,
			Map<ProjetoPesquisa, ProjetoPesquisa> projetoPesquisaDePara, Map<Producao, Producao> producaoDePara, StatusMigracaoNotificacaoImpl status)
			throws NegocioException {
		
		try {
			Map<ProducaoRelevante,ProducaoRelevante> relevantesDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getProducoesRelevantes())){
				
				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					relevantesDePara = processadorProducaoRelevante.migraProducaoRelevante(migracao.getProducoesRelevantes(), producaoDePara, relacionamentoDePara, 
						docenteDePara, discenteDePara, participanteDePara, iesOrigem, projetoPesquisaDePara, areaDePara, linhaDePara, iesDestino, 
						programaOrigem, novoPrograma, status);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					relevantesDePara = processadorProducaoRelevante.fundiProducaoRelevante(migracao, migracao.getProducoesRelevantes(), producaoDePara, relacionamentoDePara, 
							docenteDePara, discenteDePara, participanteDePara, iesOrigem, projetoPesquisaDePara, areaDePara, linhaDePara, iesDestino, 
							programaOrigem, novoPrograma, migracao.getDataReferencia(), status);
			}
			return relevantesDePara;
		} catch (NegocioException e) {
			status.verificaAtribuiErroStatus(ProducaoRelevante.class, e.getListaMensagens());
			
			throw e;
		}
	}

	/**
	 * @param migracao
	 * @param iesOrigem
	 * @param programaOrigem
	 * @param iesDestino
	 * @param programaDestino
	 * @param areaDePara
	 * @param linhaDePara
	 * @param financiadorDePara
	 * @param relacionamentoDePara
	 * @param participanteDePara
	 * @param docenteDePara
	 * @param orientacaoDePara
	 * @param discenteDePara
	 * @param projetoPesquisaDePara
	 * @param producaoDePara
	 * @return
	 * @throws NegocioException
	 */
	private Map<TrabalhoConclusao, TrabalhoConclusao> migraTrabalhoConclusao(MigracaoPrograma migracao, InstituicaoEnsino iesOrigem, 
			Programa programaOrigem, InstituicaoEnsino iesDestino, Programa programaDestino, Map<AreaConcentracaoPrograma, AreaConcentracaoPrograma> areaDePara,
			Map<LinhaPesquisa, LinhaPesquisa> linhaDePara, Map<ProgramaFinanciador, ProgramaFinanciador> financiadorDePara,
			Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara,
			Map<Docente, Docente> docenteDePara, Map<Orientacao, Orientacao> orientacaoDePara, Map<Discente, Discente> discenteDePara, 
			Map<ProjetoPesquisa, ProjetoPesquisa> projetoPesquisaDePara, StatusMigracaoNotificacaoImpl status) 
					throws NegocioException {
		
		try {
			Map<TrabalhoConclusao,TrabalhoConclusao> trabalhosDePara = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracao.getTrabalhosConclusao())){

				if (migracao.getTipo().equals(TipoMigracaoPrograma.NOVO_PROGRAMA))
					trabalhosDePara = processadorTrabalhoConclusao.migraTrabalhoConclusao(migracao.getTrabalhosConclusao(), relacionamentoDePara, 
						docenteDePara, discenteDePara, participanteDePara, projetoPesquisaDePara, areaDePara, linhaDePara, financiadorDePara, 
						orientacaoDePara, iesOrigem, iesDestino, programaOrigem, programaDestino, status);
				else if (migracao.getTipo().equals(TipoMigracaoPrograma.FUSAO))
					trabalhosDePara = processadorTrabalhoConclusao.fundiTrabalhoConclusao(migracao.getTrabalhosConclusao(), relacionamentoDePara, 
							docenteDePara, discenteDePara, participanteDePara, projetoPesquisaDePara, areaDePara, linhaDePara, financiadorDePara, 
							orientacaoDePara, iesOrigem, iesDestino, programaOrigem, programaDestino,migracao.getDataReferencia(), status);
			}
			return trabalhosDePara;
		}  catch (NegocioException e) {
			status.verificaAtribuiErroStatus(TrabalhoConclusao.class, e.getListaMensagens());
			
			throw e;
		}
	}
	
	/**
	 * Classe auxiliar para gerência do status da migração de dados do programa
	 * @author taekob
	 *
	 */
	private class StatusMigracaoNotificacaoImpl implements StatusMigracaoNotificacao{

		private StatusMigracaoDadosPrograma status;
		
		public StatusMigracaoNotificacaoImpl(StatusMigracaoDadosPrograma status) {
			this.status = status;
		}
		
		@Override
		public void notificaValorStatusMigracao(Class<? extends PersistDB> clazz, long origem, long destino) {
			verificaAtribuiValorStatus(clazz, origem, destino);
		}
		
		private void verificaAtribuiValorStatus(Class<? extends PersistDB> clazz, Map<? extends PersistDB, ? extends PersistDB> mapa){
			if (status != null && mapa != null){
				for (Entry<? extends PersistDB, ? extends PersistDB> par : mapa.entrySet()){
					if (!status.getDados().get(clazz).containsKey(par.getKey().getId()))
						status.getDados().get(clazz).put(par.getKey().getId(), par.getValue().getId());
					else
						status.getDados().get(clazz).replace(par.getKey().getId(), par.getValue().getId());
				}
			}
		}
		
		private void verificaAtribuiValorStatus(Class<? extends PersistDB> clazz, List<? extends PersistDB> lista){
			if (status != null && lista != null){
				for (PersistDB item : lista){
					status.getDados().get(clazz).putIfAbsent(item.getId(), 0L);
				}
			}
		}
		
		private void verificaAtribuiValorStatus(Class<? extends PersistDB> clazz, long idOrigem, long idDestino){
			if (status != null){
				if (!status.getDados().get(clazz).containsKey(idOrigem))
					status.getDados().get(clazz).put(idOrigem, idDestino);
				else
					status.getDados().get(clazz).replace(idOrigem, idDestino);
			}
		}
		
		private void verificaAtribuiErroStatus(Class<? extends PersistDB> clazz, ListaMensagemNegocio lista){
			if (status != null){
				status.getErro().put(clazz, true);
				status.getMsgErro().put(clazz, lista);
			}
		}
		
		private StatusMigracaoDadosPrograma getStatus(){
			return status;
		}
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioDiscentes(List<MigracaoPrograma> migracoesXls) throws NegocioException, IOException {
		SucupiraTempFile xls = null;
		
		for(MigracaoPrograma mig : migracoesXls) {
			DadosMigradosDto dados = MigracaoProgramaHelper.StringToDadosMigracaoDto(mig.getDetalheMigracao());
			mig.setDiscentes(new ArrayList<Discente>());
			
			if (ValidatorUtil.isNotEmpty(dados.getDiscentes())){
				List<Discente> discentes = discenteDao.findByProgramaDataSituacao(mig.getProgramaOrigem().getId(), 
						mig.getDataReferencia(), null);
				
				for (Discente discente : discentes)
					if (dados.getDiscentes().containsKey(discente.getId()))
						mig.getDiscentes().add(discente);
			}
			
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[] {"Id Instituição de Origem", "Instituição de Origem", "Id do programa de Origem", "Programa de Origem",
								 "Id da Área de Avaliação de Origem", "Área de Avaliação de Origem", 
								 "Id Instituição de Destino", "Instituição de Destino", "Id do Programa de Destino", "Programa de Destino", 
								 "Id da Área de Avaliação de Destino", "Área de Avaliação de Destino",
								 "Tipo de Migração", "Data da Migração", "Id Discente", "Nome Discente", "Documento Discente",
								 "Nível Discente", "Situação Discente", "Data da Situação do Discente"});
		
		for(MigracaoPrograma mp : migracoesXls){
			for(Discente d : mp.getDiscentes()) {
				int i = 0;
				
				String[] linhaXLS = new String[20];
				
				linhaXLS[i++] = mp.getIesOrigem().getId()+"";
				linhaXLS[i++] = mp.getIesOrigem().getNmPessoa();
				linhaXLS[i++] = mp.getProgramaOrigem().getId()+"";
				linhaXLS[i++] = mp.getProgramaOrigem().getNome() + "(" + mp.getProgramaOrigem().getCodigo() + ")";
				linhaXLS[i++] = mp.getProgramaOrigem().getAreaConhecimento().getAreaAvaliacao().getId()+"";
				linhaXLS[i++] = mp.getProgramaOrigem().getAreaConhecimento().getAreaAvaliacao().getNome();
				linhaXLS[i++] = mp.getIesDestino().getId()+"";
				linhaXLS[i++] = mp.getIesDestino().getNmPessoa();
				linhaXLS[i++] = mp.getProgramaDestino().getId()+"";
				linhaXLS[i++] = mp.getProgramaDestino().getNome() + "(" + mp.getProgramaDestino().getCodigo() + ")";	
				linhaXLS[i++] = mp.getProgramaDestino().getAreaConhecimento().getAreaAvaliacao().getId()+"";
				linhaXLS[i++] = mp.getProgramaOrigem().getAreaConhecimento().getAreaAvaliacao().getNome();
				linhaXLS[i++] = mp.getTipo().getTitulo();
				linhaXLS[i++] = StringUtil.formataData(mp.getDataMigracao());
				linhaXLS[i++] = d.getId()+"";
				linhaXLS[i++] = d.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().getNmPessoa();
				linhaXLS[i++] = d.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().getDsIdentificadorRegistrado();
				linhaXLS[i++] = d.getGrauAcademico().getDenominacao();
				linhaXLS[i++] = d.getSituacaoAtual().getDiscenteSituacao().getDenominacao();
				linhaXLS[i++] = StringUtil.formataData(d.getSituacaoAtual().getData());
				
				linhas.add(linhaXLS);
			}
		}
		
		xls = XlsUtil.gerarXLSFile(linhas);
		
		return new AsyncResult<SucupiraTempFile>(xls); 
	}
}