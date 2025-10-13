package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_mbean.facade.FacadeFabricaMBean;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioSolicitacaoAlteracaoNomeProgramaCursoDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.RelatorioSolicitacaoAlteracaoNomeDTO;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável pela geração do relatório de Pendências de Solicitações
 * 
 * @author Cristiano Gomes
 *
 */
@Named
@SessionScoped
public class RelatorioPendenciasSolicitacoesMBean extends SucupiraMBean<SolicitacaoCoordenador> {

	private static final long serialVersionUID = 7880529013686778469L;

	public final static String TRANSACAO = "gestaoppg.consultas.RelatorioPendenciasSolicitacoes";

	public final static String FORM = "/coleta_online/relatorios/relatorioPendenciaSolicitacoes/formRelatorioSolicitacoes";
	public final static String RELATORIO = "/coleta_online/relatorios/relatorioPendenciaSolicitacoes/relatorio";
	public final static String RELATORIO_XLS = "xls";

	/** Responsável pela consulta de solicitação de coordenador */
	@Inject
	private SolicitacaoCoordenadorDao coordenadorDao;

	/**
	 * Mapa contendo as Solicitações Pendentes organizado por Tipo de
	 * Solicitação e IES
	 */
	private Map<String, Map<String, List<SolicitacaoCoordenador>>> mapaSolicitacoes;
	private Map<Programa, List<Curso>> mapaCursos;
	private Map<Long, HistoricoSolicitacao> mapaParecerOrigem;
	private Map<Long, HistoricoSolicitacao> mapaParecerDestino;
	private Map<Long, HistoricoSolicitacao> mapaParecerCapes;

	private  List<StatusSolicitacao> listaStatus;

	/** Utilizado nos checkbos do form de busca */
	private boolean checkTipo;
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkArea;
	private boolean checkSituacao;
	private boolean checkPeriodo;

	/** Parametros para a consulta */
	private TipoSolicitacao tipoSolicitacao;
	private InstituicaoEnsino ies;
	private Programa programa;
	private List<SelectItem> programas;
	private AreaAvaliacao areaAvaliacao;
	private Integer statusSituacao;
	private Date dataInicio;
	private Date dataFim;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;

	/**
	 * Inicializa os objetos
	 */
	public void reset() {
		checkTipo = false;
		checkIes = false;
		checkPrograma = false;
		checkArea = false;
		checkSituacao = false;
		checkPeriodo = false;

		tipoSolicitacao = new TipoSolicitacao();
		ies = new InstituicaoEnsino();
		programa = new Programa();
		programas = new ArrayList<SelectItem>();
		areaAvaliacao = new AreaAvaliacao();
		statusSituacao = null;
		dataInicio = null;
		dataFim = null;

		tipoExibicaoRelatorio = "html";
	}

	public String iniciar() {
		checkTransacao(TRANSACAO);

		reset();

		return redirect(FORM);
	}

	/**
	 * Método responsável pela geração de relatórios referentes as pendências em
	 * solicitações
	 * 
	 * @return
	 * @throws Exception
	 */
	public String gerarRelatorio() throws Exception {
		checkTransacao(TRANSACAO);

		if (!validate())
			return null;

		Long idTipoSolicitacao = null;
		Long IdIes = null;
		Long idPrograma = null;
		Long IdAreaAvaliacao = null;
		Integer IdStatusSituacao = null;
		Date dataInicio = null;
		Date dataFim = null;
		List<Long> idProgramas = new ArrayList<Long>();
		List<Long> idSolicitacoes = new ArrayList<Long>();


		idTipoSolicitacao = tipoSolicitacao.getId();

		if (checkIes)
			IdIes = ies.getId();

		if (checkPrograma)
			idPrograma = programa.getId();

		if (checkArea)
			IdAreaAvaliacao = areaAvaliacao.getId();

		if (checkSituacao)
			IdStatusSituacao = statusSituacao;

		if (checkPeriodo) {

			if (!ValidatorUtil.isEmpty(this.dataInicio))
				dataInicio = this.dataInicio;

			if (!ValidatorUtil.isEmpty(this.dataFim))
				dataFim = this.dataFim;
		}


		boolean isXLSMinterDinter = (getTipoExibicaoRelatorio().equals(RELATORIO_XLS) && new Long(TipoSolicitacao.MINTER_DINTER_TURMA_FORA_SEDE).equals(idTipoSolicitacao));
		
		if (!isXLSMinterDinter) {
			mapaSolicitacoes = coordenadorDao.findGeralRelatorioPendencias(idTipoSolicitacao, IdIes, idPrograma, IdAreaAvaliacao, IdStatusSituacao, dataInicio, dataFim);
			
			if (mapaSolicitacoes.isEmpty()) {
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
			
			if (ValidatorUtil.isNotEmpty(idTipoSolicitacao)) {
				if (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE)
						|| idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA)) {
					for (Entry<String, Map<String, List<SolicitacaoCoordenador>>> etapaMapa : mapaSolicitacoes.entrySet()) {
						for (Entry<String, List<SolicitacaoCoordenador>> solicitacoes : etapaMapa.getValue().entrySet()) {
							for (SolicitacaoCoordenador sol : solicitacoes.getValue()) {
								Long idProg = sol.getPrograma().getId();
								Long idSol = sol.getId();
								idProgramas.add(idProg);
								idSolicitacoes.add(idSol);
							}
						}
					}
					
					mapaCursos = getDao(CursoDao.class).findAtivosByProgramas(idProgramas, false);
					mapaParecerDestino = getDao(HistoricoSolicitacaoDao.class).findDetalhamentoHistorico(idSolicitacoes,
							StatusSolicitacao.A_PUBLICAR);
					
					if (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA)) {
						mapaParecerCapes = getDao(HistoricoSolicitacaoDao.class).findDetalhamentoHistorico(idSolicitacoes,
								StatusSolicitacao.PUBLICADA);
						mapaParecerOrigem = getDao(HistoricoSolicitacaoDao.class).findDetalhamentoHistorico(idSolicitacoes,
								StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO);
						
					}
				}
			}
		}

		if (getTipoExibicaoRelatorio().equals(RELATORIO_XLS)) {
			if (new Long(TipoSolicitacao.MINTER_DINTER_TURMA_FORA_SEDE).equals(idTipoSolicitacao)) {
				return FacadeFabricaMBean.getFabricaMinterDinter().getRelatorioSolicitacaoProgramaMinterDinterMBean().
						gerarRelatorioDeSolicitacoesMinterDinter(IdIes, idPrograma, IdAreaAvaliacao, IdStatusSituacao, dataInicio, dataFim);
			} else {
				return gerarXLS();
			}
		}

		return RELATORIO;
	}

	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {

		List<String[]> linhas = new ArrayList<String[]>();

		Long idTipoSolicitacao = tipoSolicitacao.getId();

		if (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE)
				&& ValidatorUtil.isNotEmpty(idTipoSolicitacao)) {
			linhas.add(new String[] { "Tipo de Solicitação", "Número da Solicitação", "Ano da solicitação",
					"Código do Programa", "Nome do Programa", "Sigla da IES", "Nome da IES", "Área de Avaliação",
					"Modalidade antes da solicitação", "Modalidade após homologação da CAPES",
					"Nível após homologação da CAPES",
					"Nota Programa",
					"Situação do Programa",
					"Origem da Solicitação", "Situação",
					"Parecer da Área",
					"Parecer da CAPES",
					"Data da Solicitação",
					"Data da Homologação do Pró-Reitor", "Data da Homologação da CAPES" }); //"Código Curso Origem","Código Curso Destino"

			for (Entry<String, Map<String, List<SolicitacaoCoordenador>>> etapaMapa : mapaSolicitacoes.entrySet()) {
				for (Entry<String, List<SolicitacaoCoordenador>> solicitacoes : etapaMapa.getValue().entrySet()) {
					for (SolicitacaoCoordenador sol : solicitacoes.getValue()) {
						String grau = "";
						String temp = "";
						Programa prog = sol.getPrograma();
						for (Curso curso : mapaCursos.get(prog)) {
							if (ValidatorUtil.isNotEmpty(curso.getSituacaoCurso().getCurso().getSituacaoCurso())) {
								temp = GrauAcademico.getSigla(curso.getSituacaoCurso().getCurso().getGrauAcademico().getId());
								if (!grau.equals(""))
									grau = grau + "/" + temp;
								else
									grau = temp;
							}
						}
						linhas.add(new String[] { sol.getTipo().getDescricao(), String.valueOf(sol.getNumero()),
								String.valueOf(sol.getAno()), sol.getPrograma().getCodigo(),
								sol.getPrograma().getNome(), sol.getIes().getSgInstituicaoEnsino(),
								sol.getIes().getNmPessoa(), sol.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome(),
								sol.getSolicitacaoAlteracaoPrograma().getModalidadeOrigem().getNome(),
								sol.getStatus().getDescricao().equals("HOMOLOGADA") ? sol.getSolicitacaoAlteracaoPrograma().getModalidadeDestino().getNome() : sol.getSolicitacaoAlteracaoPrograma().getModalidadeOrigem().getNome(),
								grau,

								sol.getPrograma().getNotaPrograma(),
								sol.getPrograma().getSituacaoPrograma().getTipoSituacao().getDenominacao(),

								sol.getTipoOrigemSolicitacao().getNome() != null ? sol.getTipoOrigemSolicitacao().getNome() : "-",
								sol.getStatus().getDescricao(),
								sol.getPrograma().getParecerDaArea(),
								sol.getPrograma().getParecerDaCapes(),
								sol.getDataSolicitacao() != null ? StringUtil.formataData(sol.getDataSolicitacao()) : "-",
								sol.getDataHomologacaoProReitor() != null ? StringUtil.formataData(sol.getDataHomologacaoProReitor()) : "",
								sol.getDataHomologacaoDAV() != null ? StringUtil.formataData(sol.getDataHomologacaoDAV()) : "",

								//sol.getRelatorioExcelsolicitacaoAlteracaoCurso() != null ? sol.getRelatorioExcelsolicitacaoAlteracaoCurso().getCodigoAntigoCurso() : "-",
								//sol.getRelatorioExcelsolicitacaoAlteracaoCurso() != null ? sol.getRelatorioExcelsolicitacaoAlteracaoCurso().getCodigoNovoCurso() : "-",
								});
					}
				}
			}
		} else if (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA)) {
			linhas.add(new String[] { "Tipo de Solicitação", "Número da Solicitação", "Ano da Solicitação",
					"Código do Programa", "Nome do Programa", "Sigla da IES", "Nome da IES", "Modalidade", "Nível",
					"Nota do Programa", "Situação do Programa", "Área de Avaliação de Origem", "Área de Avaliação de Destino",
					"Área Básica de Origem", "Área Básica de Destino", "Origem da Solicitação", "Parecer da Área de Origem",
					"Parecer da Área de Destino", "Parecer da CAPES", "Situação", "Data da Solicitação",
					"Data da Homologação do Pró-Reitor", "Data da Homologação da CAPES" });

			for (Entry<String, Map<String, List<SolicitacaoCoordenador>>> etapaMapa : mapaSolicitacoes.entrySet()) {
				for (Entry<String, List<SolicitacaoCoordenador>> solicitacoes : etapaMapa.getValue().entrySet()) {
					for (SolicitacaoCoordenador sol : solicitacoes.getValue()) {
						String grau = "";
						String temp = "";
						Programa prog = sol.getPrograma();
						for (Curso curso : mapaCursos.get(prog)) {
							if (ValidatorUtil.isNotEmpty(curso.getGrauAcademico())) {
								temp = GrauAcademico.getSigla(curso.getGrauAcademico().getId());
								if (!grau.equals(""))
									grau = grau + "/" + temp;
								else
									grau = temp;
							}
						}
						Long idSol = sol.getId();
						HistoricoSolicitacao historicoDestino = mapaParecerDestino.get(idSol);
						HistoricoSolicitacao historicoCapes = mapaParecerCapes.get(idSol);
						HistoricoSolicitacao historicoOrigem = mapaParecerOrigem.get(idSol);

						linhas.add(new String[] { sol.getTipo().getDescricao(), String.valueOf(sol.getNumero()),
								String.valueOf(sol.getAno()), sol.getPrograma().getCodigo(),
								sol.getPrograma().getNome(), sol.getIes().getSgInstituicaoEnsino(),
								sol.getIes().getNmPessoa(), sol.getPrograma().getModalidade().getNome(), 
								grau, // Nível
								sol.getPrograma().getNotaPrograma(),
								sol.getPrograma().getSituacaoPrograma().getTipoSituacao().getDenominacao(),
								sol.getSolicitacaoAlteracaoPrograma().getAreaAvaliacaoOrigem().getNome(),
								sol.getSolicitacaoAlteracaoPrograma().getAreaAvaliacaoDestino().getNome(),
								sol.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getAreaAvaliacao().getNome(), // Área de Origem
								sol.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().getAreaAvaliacao().getNome(), // Área de Destino
								sol.getTipoOrigemSolicitacao().getNome() != null ? sol.getTipoOrigemSolicitacao().getNome() : "-", // Origem da Solicitação
								historicoOrigem != null ? historicoOrigem.getObservacao() : "-", // Parecer da Área	Origem
								historicoDestino != null ? historicoDestino.getObservacao() : "-", // Parecer da Área de Destino
								historicoCapes != null ? historicoCapes.getObservacao() : "-", // Parecer da CAPES
								sol.getStatus().getDescricao(),
								sol.getDataSolicitacao() != null ? StringUtil.formataData(sol.getDataSolicitacao()) : "-", // Data da Solicitação
								sol.getDataHomologacaoProReitor() != null ? StringUtil.formataData(sol.getDataHomologacaoProReitor()) : "-",
								historicoCapes != null ? StringUtil.formataData(historicoCapes.getDataCadastro()) : "-" // Data da Homologação da CAPES
						});
					}
				}
			}
		} else if (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_NOME)) {
			linhas.add(new String[] {"Número/Ano","Número","Ano","Tipo de Solicitação","Sigla da IES","Nome da IES","Nome do Programa", "Código do Programa","Nível do Programa","Nota do Programa","Situação do Programa" ,"Modalidade","Área de Avaliação","Origem da Solicitação","Data da Solicitação",
					 	"Nome Anterior do Programa", "Novo Nome do Programa", "Nome Anterior do Mestrado", "Novo Nome do Mestrado",
					 	"Nome Anterior do Doutorado","Novo Nome do Doutorado","Situação","Parecer da Área","Parecer da CAPES", "Data da Homologação do Pro-reitor","Data da Homologação da CAPES"});
			
			List<Long> idSolicitacoes = new ArrayList<Long>();
			
			for (Entry<String, Map<String, List<SolicitacaoCoordenador>>> etapaMapa : mapaSolicitacoes.entrySet()) {
				for (Entry<String, List<SolicitacaoCoordenador>> solicitacoes : etapaMapa.getValue().entrySet()) {
					for (SolicitacaoCoordenador sol : solicitacoes.getValue()) {

						idSolicitacoes.add(sol.getId());
					}
				}
			}
			
			Map<SolicitacaoCoordenador, RelatorioSolicitacaoAlteracaoNomeDTO> detalhamento = getDao(RelatorioSolicitacaoAlteracaoNomeProgramaCursoDao.class).findDetalhamentoBySolicitacao(idSolicitacoes);

			for (Entry<String, Map<String, List<SolicitacaoCoordenador>>> etapaMapa : mapaSolicitacoes.entrySet()) {
				for (Entry<String, List<SolicitacaoCoordenador>> solicitacoes : etapaMapa.getValue().entrySet()) {
					for (SolicitacaoCoordenador sol : solicitacoes.getValue()) {
						
						RelatorioSolicitacaoAlteracaoNomeDTO  dto = detalhamento.get(sol);
						
						linhas.add(new String[] {String.valueOf(sol.getNumero())+"\\"+String.valueOf(sol.getAno()), String.valueOf(sol.getNumero()),  String.valueOf(sol.getAno()),sol.getTipo().getDescricao(),  
								sol.getIes().getSgInstituicaoEnsino(), sol.getIes().getNmPessoa(),sol.getPrograma().getNome(), 
								sol.getPrograma().getCodigo(),sol.getPrograma().getNivelPrograma() ,sol.getPrograma().getNotaPrograma(),
								sol.getPrograma().getSituacaoPrograma().getTipoSituacao().getDenominacao(),
								dto.getNmModalidadePrograma(),
								(String) sol.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome(),
								sol.getTipoOrigemSolicitacao() != null && sol.getTipoOrigemSolicitacao().getNome()!= null ? sol.getTipoOrigemSolicitacao().getNome() : "-",
								sol.getDataSolicitacao() != null ? StringUtil.formataData(sol.getDataSolicitacao()) : "-",
								dto.getNmProgramaAnterior(), dto.getNmProgramaNovo(),
								dto.getNmCursoMestradoAnterior(), dto.getNmCursoMestradoNovo(),
								dto.getNmCursoDoutoradoAnterior(), dto.getNmCursoDoutoradoNovo(),
								
								sol.getStatus().getDescricao(),
								sol.getPrograma().getParecerDaArea(),
								sol.getPrograma().getParecerDaCapes(),
								sol.getDataHomologacaoProReitor() != null ? StringUtil.formataData(sol.getDataHomologacaoProReitor()) : "",
								sol.getDataHomologacaoDAV() != null ? StringUtil.formataData(sol.getDataHomologacaoDAV()) : "",

								
						});
					}
				}
			}
		} else if (idTipoSolicitacao.equals(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA)) {
			
			List<SolicitacaoCoordenador> solicitacoes = coordenadorDao.findRelatorioPendenciasDesativacaoPedido(idTipoSolicitacao, checkIes ? ies.getId() : 0, checkPrograma ? programa.getId() : 0,
					checkArea ? areaAvaliacao.getId() : 0, checkSituacao ? statusSituacao : 0, checkPeriodo ? dataInicio : null, checkPeriodo ? dataFim : null);
			
			linhas.add(new String[] { "Código do Programa", "Nome do Programa", "Área de Avaliação", "Tipo de Solicitação", 
									"Nível do Programa", "Sigla da IES", "Nome da IES", "Número Ano", "Número", "Ano",
									"Situação", "Data da Solicitação", "Data da Homologação do Pró-Reitor", "Data da Homologação pela CAPES" });

			for (SolicitacaoCoordenador sol : solicitacoes) {
				linhas.add(new String[] { sol.getPrograma().getCodigo(), sol.getPrograma().getNome(),
										  sol.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome(),
										  sol.getTipo().getDescricao(),
										  sol.getPrograma().getNivelPrograma(),
										  sol.getIes().getSgInstituicaoEnsino(),
										  sol.getIes().getNmPessoa(),
										  sol.getNumero() + " \\ " + sol.getAno(),
										  sol.getNumero() +"",
										  sol.getAno() +"",											  
						                  sol.getStatus().getDescricao(),
						                  StringUtil.formataData(sol.getDataSolicitacao()),
						                  StringUtil.formataData(sol.getDataHomologacaoProReitor()),
				                		  StringUtil.formataData(sol.getDataHomologacaoDAV())
				});
			}
		} else {
			linhas.add(new String[] { "Tipo de Solicitação", "Nome da IES", "Nome do Programa", "Código do Programa",
					"Número Ano", "Área de Avaliação", "Situação", "Data da Solicitação" });

			for (Entry<String, Map<String, List<SolicitacaoCoordenador>>> etapaMapa : mapaSolicitacoes.entrySet()) {

				for (Entry<String, List<SolicitacaoCoordenador>> solicitacoes : etapaMapa.getValue().entrySet()) {
					for (SolicitacaoCoordenador sol : solicitacoes.getValue()) {
						linhas.add(new String[] { (String) sol.getTipo().getDescricao(),
								(String) sol.getIes().getNmPessoa(), (String) sol.getPrograma().getNome(),
								(String) sol.getPrograma().getCodigo(), (String) sol.getNumeroAno(),
								(String) sol.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome(),
								(String) sol.getStatus().getDescricao(),
								StringUtil.formataData(sol.getDataSolicitacao())

						});

					}

				}

			}

		}
		
		if (getTipoExibicaoRelatorio().equals(RELATORIO_XLS) && !mapaSolicitacoes.isEmpty())
			return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());

		if (mapaSolicitacoes.isEmpty())
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");

		return null;

	}

	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequiredFiltroBusca(tipoSolicitacao, "Tipo da Solicitação", lista);

		if (checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(ies, " Instituição de Ensino", lista);

		if (checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);

		if (checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);

		if (checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(statusSituacao, "Situação", lista);

		if (checkPeriodo) {
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicio, dataFim, "Período", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, true, "Período", lista);
		}

		addMensagens(lista);

		return lista.isEmpty();
	}

	/**
	 * Retorna todos os tipos de solicitaÃ§Ãµes
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllTipoSolicitacoes() throws Exception {
		List<SelectItem> itens = new ArrayList<SelectItem>();

		itens.add(new SelectItem(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, "Desativação a Pedido"));
		itens.add(new SelectItem(TipoSolicitacao.MUDANCA_AREA_BASICA, "Mudança de Área Básica"));
		//itens.add(new SelectItem(TipoSolicitacao.MUDANCA_NOME_PROGRAMA, "Mudança de Nome do Programa"));
		//itens.add(new SelectItem(TipoSolicitacao.MUDANCA_NOME_CURSO, "Mudança de Nome de Curso do Programa"));
        itens.add(new SelectItem(TipoSolicitacao.MUDANCA_NOME, "Mudança de Nome de Programa/Curso"));
		itens.add(new SelectItem(TipoSolicitacao.MUDANCA_MODALIDADE, "Mudança de Modalidade de Programa"));
		itens.add(new SelectItem(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, "Mudança de Data de Funcionamento de Curso do Programa"));
		itens.add(new SelectItem(TipoSolicitacao.CADASTRO_FINANCIADOR, "Cadastro de Financiador"));
		itens.add(new SelectItem(TipoSolicitacao.CADASTRO_VEICULO, "Cadastro de Veículo"));
		itens.add(new SelectItem(TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO, "Cadastro de Programa Fomento Externo"));
		itens.add(new SelectItem(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, "Início de Funcionamento de Curso"));
		itens.add(new SelectItem(TipoSolicitacao.MINTER_DINTER_TURMA_FORA_SEDE, "Minter/Dinter/Turma Fora de Sede"));
		itens.add(new SelectItem(TipoSolicitacao.INICIO_MINTER_DINTER, "Início de Funcionamento de Minter/Dinter/Turma Fora de Sede"));
		itens.add(new SelectItem(TipoSolicitacao.FIM_MINTER_DINTER, "Fim de Funcionamento de Minter/Dinter/Turma Fora de Sede"));
		itens.add(new SelectItem(TipoSolicitacao.PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES, "Projeto de Cooperação entre Instituições"));
		itens.add(new SelectItem(TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES, "Fim de funcionamento de Projeto de Cooperação entre Instituições"));

		return itens;
	}

	/**
	 * Retorna os programas de pós graduação para serem usados no combo
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getComboProgramas() throws Exception {
		return programas;
	}

	/**
	 * Retorna todas as áreas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllAreaAvaliacao() throws Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao(), "id", "nome");
	}

	/**
	 * Método reponsável por recuperar todos os tipos situação da solicitação
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllTipoSituacao() throws Exception {
        if (ValidatorUtil.isEmpty(listaStatus))
            return toSelectItens(StatusSolicitacao.getSituacoes(), "status", "descricao");

        return toSelectItens(listaStatus, "status", "descricao");
	}

	/**
	 * Método responsável por atualizar os programas de pós-graduação
	 * 
	 * @param a
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception {
		checkIes = true;

		if (ies != null && ies.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId()), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public TipoSolicitacao getTipoSolicitacao() {
		return tipoSolicitacao;
	}

	public void setTipoSolicitacao(TipoSolicitacao tipoSolicitacao) {
		this.tipoSolicitacao = tipoSolicitacao;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public Integer getStatusSituacao() {
		return statusSituacao;
	}

	public void setStatusSituacao(Integer statusSituacao) {
		this.statusSituacao = statusSituacao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public Map<String, Map<String, List<SolicitacaoCoordenador>>> getMapaSolicitacoes() {
		return mapaSolicitacoes;
	}

	public void setMapaSolicitacoes(Map<String, Map<String, List<SolicitacaoCoordenador>>> mapaSolicitacoes) {
		this.mapaSolicitacoes = mapaSolicitacoes;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

}