package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.ConversationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoCodigoDiscenteSituacao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;

/**
 * MBean que monta o relatório de fluxo de discente 
 * @author Jusabe Samuel
 */
@Named
@ConversationScoped
public class FluxoDiscenteMBean extends ProgramaIesMBean<Programa>{

	public final static String TRANSACAO_FLUXO_DISCENTE = "coletaOnline.fluxoDiscente.visualizar";
	
	public final static String VIEW_FLUXO_DISCENTE = "/coleta_online/fluxoDiscente/fluxoDiscente";
	
	public final static String VIEW_RELATORIO_FLUXO_DISCENTE = "/coleta_online/fluxoDiscente/relatorioFluxoDiscente";
	
	/** Usado para o combo de calendarios coleta, pelo ano base. */
	private int anoBaseConsulta;
	
	/** Tipo de Regime Letivo do programa */
	private ProgramaTipoRegimeLetivo programaTipoRegimeLetivo;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	/**
	 * Método responsável por entrar na tela de gerar o fluxo Discente
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String preGerarFluxoDiscente() {
		checkTransacao(TRANSACAO_FLUXO_DISCENTE);

		iniciarOperacao();
		
		anoBaseConsulta = CalendarUtil.getAnoAtual();
		tipoExibicaoRelatorio = "html";
		
		gerarRelatorio();

		return redirect(VIEW_FLUXO_DISCENTE);
	}
	
	/**
	 * Responsável por gerar o relatorio de fluxo discente
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String gerarRelatorio() {
		if (anoBaseConsulta == 0) {
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Ano");
			return "";
		}

		if (anoBaseConsulta < MENOR_ANO_BASE_COLETA) {
			addMensagemErro("Ano: informe um valor maior ou igual a " + MENOR_ANO_BASE_COLETA + ".");
			obj = null;
			return null;
		}

		if (anoBaseConsulta > CalendarUtil.getAnoAtual()) {
			addMensagemErro("Ano: informe um valor menor ou igual ao ano atual");
			obj = null;
			return null;
		}

		obj = getGenericDao().findByPrimaryKey(getProgramaAtual());

		programaTipoRegimeLetivo = getDao(ProgramaTipoRegimeLetivoDao.class).findByProgramaAno(obj.getId(), anoBaseConsulta);
		
		DiscenteHelper.gerarFluxoDiscente(obj, anoBaseConsulta);

		return null;
	}
	
	/**
	 * Método responsável pela exportação de relatório
	 * 
	 * @return
	 * @throws IOException
	 */
	public String exportarRelatorio() throws IOException {

		if (tipoExibicaoRelatorio.equals("xls"))
			return gerarFluxoDiscenteXls();

		return redirect(VIEW_RELATORIO_FLUXO_DISCENTE);
	}
	
	/**
	 * Método resposável pela geração do documento XLs de Fluxo Discente
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarFluxoDiscenteXls() throws IOException {

		List<String[]> linhas = new ArrayList<String[]>();

		linhas.add(new String[] { "Código", "Programa", "Código Área Básica", "Área Básica", "Área de Avaliação",
				"Regime Letivo", "Situação Programa", "Código Curso", "Curso", "Nível", "Situação Curso",
				"Alunos ao final do ano base anterior", "Alunos novos matriculados", "TITULADO", "DESLIGADO",
				"ABANDONOU", "MUDANCA DE NÍVEL SEM DEFESA", "MUDANCA DE NÍVEL COM DEFESA", "Total de Entradas",
				"Total de Saidas", "Alunos ao final do ano base corrente" });

		for (Curso c : obj.getCursos()) {
			linhas.add(
					new String[] { obj.getCodigo(), obj.getNome(), obj.getAreaConhecimento().getCodigo(),
							obj.getAreaConhecimento().getNome(), obj.getAreaConhecimento().getAreaAvaliacao().getNome(),
							(ValidatorUtil.isNotEmpty(programaTipoRegimeLetivo) ? programaTipoRegimeLetivo.getTipoRegimeLetivo().getDenominacao() : "REGIME NÃO DEFINIDO NO PERÍODO"),
							obj.getSituacaoPrograma().getTipoSituacao().getDenominacao(), c.getCodigo(), c.getNome(),
							c.getGrauAcademico().getDenominacao(), c.getSituacaoCurso().getTipoSituacao().getDenominacao(),
							getQtValue(c.getAlunosAnoAnterior()), getQtValue(c.getQtMatriculas()),
							getQtValue(c.getHashQuantSituacoes().get(DiscenteSituacao.COD_SAIDA).get(DiscenteSituacao.TITULADO)),
							getQtValue(c.getHashQuantSituacoes().get(DiscenteSituacao.COD_SAIDA).get(DiscenteSituacao.DESLIGADO)),
							getQtValue(c.getHashQuantSituacoes().get(DiscenteSituacao.COD_SAIDA).get(DiscenteSituacao.ABANDONADO)),
							getQtValue(c.getHashQuantSituacoes().get(DiscenteSituacao.COD_SAIDA).get(DiscenteSituacao.MUDANCA_SEM_DEFESA)),
							getQtValue(c.getHashQuantSituacoes().get(DiscenteSituacao.COD_SAIDA).get(DiscenteSituacao.MUDANCA_COM_DEFESA)),
							getQtValue(c.getQtMatriculas() + c.getAlunosAnoAnterior()), getQtValue(c.getTotalSaidas()),
							getQtValue(c.getTotalBalancoAlunos()) 
					});
		}

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	private String getQtValue(Object value) {
		if (value != null){
			return value.toString();
		}
		return "0";
	}
	
	public Character getCodigoSaida() {
		return TipoCodigoDiscenteSituacao.SAIDA.getId();
	}

	public Character getCodigoEntrada() {
		return TipoCodigoDiscenteSituacao.ENTRADA.getId();
	}

	public Character getCodigoInvariacao() {
		return TipoCodigoDiscenteSituacao.INVARIACAO.getId();
	}

	public int getAnoBaseConsulta() {
		return anoBaseConsulta;
	}

	public void setAnoBaseConsulta(int anoBaseConsulta) {
		this.anoBaseConsulta = anoBaseConsulta;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public ProgramaTipoRegimeLetivo getProgramaTipoRegimeLetivo() {
		return programaTipoRegimeLetivo;
	}

	public void setProgramaTipoRegimeLetivo(ProgramaTipoRegimeLetivo programaTipoRegimeLetivo) {
		this.programaTipoRegimeLetivo = programaTipoRegimeLetivo;
	}
	
}
