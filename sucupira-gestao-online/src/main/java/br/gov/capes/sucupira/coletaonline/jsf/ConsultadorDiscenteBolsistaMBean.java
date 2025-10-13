package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.GrauAcademicoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.jsf.GrauAcademicoMBean;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaCnpqDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaDeclaratoriaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaExteriorLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSacDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSacLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaScbaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSgbCapesDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSgbFndeDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.helper.BolsaServiceHelper;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class ConsultadorDiscenteBolsistaMBean extends SucupiraMBean<Discente> implements Serializable {
	
	private static final String TRANSACAO = "coletaOnLine_relatorio_discentesBolsistas";
	
	private static final String RELATORIO_HTML = "/coleta_online/relDiscenteBolsista/relHtmlDiscenteBolsista";
	
	@Inject
	BolsaServiceHelper bolsaServiceHelper;
	
	@Inject
	ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;
	
	@Inject
	DiscenteDao discenteDao;
	
	@Inject
	ProgramaDao programaDao;
	
	@Inject
	GrauAcademicoDao grauAcademicoDao;
	
	private boolean checkDiscente;
	private boolean checkNivel;
	private boolean checkSituacao;
	
	private int ano;
	private InstituicaoEnsino ies;
	private Programa programa;
	private String nomeDiscente;
	private long idNivel;
	private long idSituacao;
	
	private String nomeDiscenteConsulta;
	private long idNivelConsulta;
	private long idSituacaoConsulta;
	
	private String tipoExibicaoRelatorio;
	
	private List<SelectItem> programas;
	private List<DadosBolsaDTO> listaBolsas;
	
	@PostConstruct
	public void inicia() {
		checkTransacao(TRANSACAO);
		
		checkDiscente = false;
		checkNivel = false;
		checkSituacao = false;
		
		ano = CalendarUtil.getAnoAtual();
		
		if(isModuloProReitor()) {
			ies =  getUsuarioLogado().getIes();
			programa = (Programa) getUsuarioLogado().getPrograma();
		
		}else if(isModuloCoordenadorPrograma()) {
			ies = getUsuarioLogado().getProgramaIes().getInstituicaoEnsino();
			programa = (Programa) getUsuarioLogado().getPrograma();
		
		}else {
			ies = new InstituicaoEnsino();
			programa = new Programa();
		}
		nomeDiscente = "";
		idNivel = 0;
		idSituacao = 0;
		
		resetDadosConsulta();
		
		tipoExibicaoRelatorio = "html";
	}
	
	public String verificaDiscentes() throws NegocioException, IOException, ParseException, DAOException {
		if (!validaConsulta())
			return null;
		
		List<DadosBolsaDTO> listaDadosBolsa = discenteDao.findDadosDiscente(programa.getId(), ano, nomeDiscenteConsulta, idSituacaoConsulta, idNivelConsulta, new Long(0));
		listaBolsas = bolsaServiceHelper.recuperaDadosBolsasEmLote(listaDadosBolsa, ano);
		
		if(listaBolsas.isEmpty()) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if (tipoExibicaoRelatorio.equals("html"))
			return redirect(RELATORIO_HTML) + "&idPrograma=" + programa.getId() + "&ano=" + ano + "&discente=" + nomeDiscenteConsulta + "&idNivel=" + idNivelConsulta + "&idSituacao=" + idSituacaoConsulta;
		else
			return gerarXls();
	}

	private String gerarXls() throws NegocioException, IOException, ParseException, DAOException {
	    programa = programaDao.findByPrimaryKey(Programa.class,programa.getId());

	    long idIes = 0;
	    
	    ProgramaInstituicaoEnsino progIes = getDao(ProgramaInstituicaoEnsinoDao.class).findPrincipalProjetadoByPrograma(programa.getId());
	    
	    if(isModuloCoordenadorProgramaOrProReitor())
			if(getUsuarioLogado().getIes().getId() != progIes.getInstituicaoEnsino().getId())
				idIes = getUsuarioLogado().getIes().getId();
	    List<DadosBolsaDTO> listaDadosBolsa = discenteDao.findDadosDiscente(programa.getId(), ano, nomeDiscenteConsulta, idSituacaoConsulta, idNivelConsulta, idIes);
		
		listaBolsas = bolsaServiceHelper.recuperaDadosBolsasEmLote(listaDadosBolsa, ano);
		
		SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
		
		List<String[]> linhas = new ArrayList<String[]>();


		linhas.add(new String[] {"Ano de Referência:", "Código do Programa", "Nome do Programa", "Sigla/Nome IES de Bolsa", "IES do Discente", "Discente", "Tipo de Documento", "Número do Documento", "Nível do Discente", "Situação do Discente",
			"Tipo da Bolsa", "Nome do Programa de Fomento", "Sigla do Programa de Fomento", "Nome do financiador", "Nível da Bolsa", "Situação da Bolsa", "Período da Bolsa"});
		
		for (DadosBolsaDTO bolsas : listaBolsas) {
			for (BolsaSacDTO b : bolsas.getBolsasSacDTO()) {
				String inicioPeriodo = ValidatorUtil.isNotEmpty(b.getInicioBolsa()) ? formatter.format(b.getInicioBolsa().toGregorianCalendar().getTime()) : "-";
				String fimPeriodo = ValidatorUtil.isNotEmpty(b.getFimBolsa()) ? formatter.format(b.getFimBolsa().toGregorianCalendar().getTime()) : "-";
				
				linhas.add(new String[] {
						String.valueOf(ano), programa.getCodigo(), programa.getNome(), b.getSiglaIes(), bolsas.getInstituicaoEnsino(), bolsas.getNomeDiscente(), bolsas.getTpIdentificadorRegistrado(), bolsas.getIdentificadorRegistrado(),
						bolsas.getGrauAcademicoDiscente().getDenominacao(), bolsas.getSituacaoDiscente(), "Bolsa CAPES", b.getNomeBolsa(), b.getSiglaBolsa(),
						b.getNomeAgenciaFomento(), b.getModalidadeBolsa(), b.getSituacaoBolsa(), inicioPeriodo + " a " + fimPeriodo
				});
			}
			
			for (BolsaSacLegadoDTO b : bolsas.getBolsasSacLegadoDTO()) {
				String inicioPeriodo = ValidatorUtil.isNotEmpty(b.getInicioBolsa()) ? formatter.format(b.getInicioBolsa().toGregorianCalendar().getTime()) : "-";
				String fimPeriodo = ValidatorUtil.isNotEmpty(b.getFimBolsa()) ? formatter.format(b.getFimBolsa().toGregorianCalendar().getTime()) : "-";
				
				linhas.add(new String[] {
						String.valueOf(ano), programa.getCodigo(), programa.getNome(), b.getSiglaIes(), bolsas.getInstituicaoEnsino(), bolsas.getNomeDiscente(), bolsas.getTpIdentificadorRegistrado(), bolsas.getIdentificadorRegistrado(),
						bolsas.getGrauAcademicoDiscente().getDenominacao(), bolsas.getSituacaoDiscente(), "Bolsa CAPES", b.getNomeBolsa(), b.getSiglaBolsa(),
						b.getNomeAgenciaFomento(), b.getModalidadeBolsa(), b.getSituacaoBolsa(), inicioPeriodo + " a " + fimPeriodo
				});
			}
			
			for (BolsaExteriorLegadoDTO b : bolsas.getBolsasExteriorLegadoDTO()) {
				String inicioPeriodo = ValidatorUtil.isNotEmpty(b.getInicioBolsa()) ? formatter.format(b.getInicioBolsa().toGregorianCalendar().getTime()) : "-";
				String fimPeriodo = ValidatorUtil.isNotEmpty(b.getFimBolsa()) ? formatter.format(b.getFimBolsa().toGregorianCalendar().getTime()) : "-";
				
				linhas.add(new String[] {
						String.valueOf(ano), programa.getCodigo(), programa.getNome(), ValidatorUtil.isNotEmpty(b.getSiglaIes()) ? b.getSiglaIes() : "-",  bolsas.getInstituicaoEnsino(), bolsas.getNomeDiscente(), bolsas.getTpIdentificadorRegistrado(), bolsas.getIdentificadorRegistrado(),
						bolsas.getGrauAcademicoDiscente().getDenominacao(), bolsas.getSituacaoDiscente(), "Bolsa CAPES", b.getNomeBolsa(), b.getSiglaBolsa(),
						"-", b.getModalidadeBolsa(), b.getSituacaoBolsa(), inicioPeriodo + " a " + fimPeriodo
				});
			}
			
			for (BolsaSgbCapesDTO b : bolsas.getBolsasSgbCapesDTO()) {
				String inicioPeriodo = ValidatorUtil.isNotEmpty(b.getInicioBolsa()) ? formatter.format(b.getInicioBolsa().toGregorianCalendar().getTime()) : "-";
				String fimPeriodo = ValidatorUtil.isNotEmpty(b.getFimBolsa()) ? formatter.format(b.getFimBolsa().toGregorianCalendar().getTime()) : "-";
				
				linhas.add(new String[] {
						String.valueOf(ano), programa.getCodigo(), programa.getNome(), b.getSiglaIes(), bolsas.getInstituicaoEnsino(), bolsas.getNomeDiscente(), bolsas.getTpIdentificadorRegistrado(), bolsas.getIdentificadorRegistrado(),
						bolsas.getGrauAcademicoDiscente().getDenominacao(), bolsas.getSituacaoDiscente(), "Bolsa CAPES", b.getNomeBolsa(), b.getSiglaBolsa(),
						b.getNomeAgenciaFomento(), b.getModalidadeBolsa(), "-", inicioPeriodo + " a " + fimPeriodo
				});
			}
			
			for (BolsaScbaDTO b : bolsas.getBolsasScbaDTO()) {
				String inicioPeriodo = ValidatorUtil.isNotEmpty(b.getInicioBolsa()) ? formatter.format(b.getInicioBolsa().toGregorianCalendar().getTime()) : "-";
				String fimPeriodo = ValidatorUtil.isNotEmpty(b.getFimBolsa()) ? formatter.format(b.getFimBolsa().toGregorianCalendar().getTime()) : "-";
				
				linhas.add(new String[] {
						String.valueOf(ano), programa.getCodigo(), programa.getNome(), b.getSiglaIes(), bolsas.getInstituicaoEnsino(), bolsas.getNomeDiscente(), bolsas.getTpIdentificadorRegistrado(), bolsas.getIdentificadorRegistrado(),
						bolsas.getGrauAcademicoDiscente().getDenominacao(), bolsas.getSituacaoDiscente(), "Bolsa CAPES", b.getNomeBolsa(), b.getSiglaBolsa(),
						b.getNomeAgenciaFomento(), b.getModalidadeBolsa(), b.getSituacaoBolsa(), inicioPeriodo + " a " + fimPeriodo
				});
			}
			
			for (BolsaSgbFndeDTO b : bolsas.getBolsasSgbFndeDTO()) {
				String inicioPeriodo = ValidatorUtil.isNotEmpty(b.getInicioBolsa()) ? formatter.format(b.getInicioBolsa().toGregorianCalendar().getTime()) : "-";
				String fimPeriodo = ValidatorUtil.isNotEmpty(b.getFimBolsa()) ? formatter.format(b.getFimBolsa().toGregorianCalendar().getTime()) : "-";
				
				linhas.add(new String[] {
						String.valueOf(ano), programa.getCodigo(), programa.getNome(), ValidatorUtil.isNotEmpty(b.getSiglaIes()) ? b.getSiglaIes() : "-", bolsas.getInstituicaoEnsino(), bolsas.getNomeDiscente(), bolsas.getTpIdentificadorRegistrado(), bolsas.getIdentificadorRegistrado(),
						bolsas.getGrauAcademicoDiscente().getDenominacao(), bolsas.getSituacaoDiscente(), "Bolsa de Outra Agência de Fomento", b.getNomeBolsa(), b.getSiglaBolsa(),
						b.getNomeAgenciaFomento(), b.getModalidadeBolsa(), b.getSituacaoBolsa(), inicioPeriodo + " a " + fimPeriodo
				});
			}
			
			for (BolsaCnpqDTO b : bolsas.getBolsasCnpqDTO()) {
				SimpleDateFormat origem = new SimpleDateFormat("yyyyMM");
				SimpleDateFormat destino = new SimpleDateFormat("MM/yyyy");
				
				String inicioPeriodo = ValidatorUtil.isNotEmpty(b.getInicioBolsa()) ? destino.format(origem.parse(b.getInicioBolsa())) : "-";
				String fimPeriodo = ValidatorUtil.isNotEmpty(b.getFimBolsa()) ? destino.format(origem.parse(b.getFimBolsa())) : "-";

				linhas.add(new String[] {
						String.valueOf(ano), programa.getCodigo(), programa.getNome(), "-", bolsas.getInstituicaoEnsino(), bolsas.getNomeDiscente(), bolsas.getTpIdentificadorRegistrado(), bolsas.getIdentificadorRegistrado(),
						bolsas.getGrauAcademicoDiscente().getDenominacao(), bolsas.getSituacaoDiscente(), "Bolsa de Outra Agência de Fomento", "-", "-", 
						"-", b.getModalidadeBolsa(), "-", inicioPeriodo + " a " + fimPeriodo
				});
			}
			
			for (BolsaDeclaratoriaDTO b : bolsas.getBolsasDeclaratoriaDTO()) {
				String inicioPeriodo = ValidatorUtil.isNotEmpty(b.getInicioBolsa()) ? formatter.format(b.getInicioBolsa().toGregorianCalendar().getTime()) : "-";
				String fimPeriodo = ValidatorUtil.isNotEmpty(b.getFimBolsa()) ? formatter.format(b.getFimBolsa().toGregorianCalendar().getTime()) : "-";
				
				linhas.add(new String[] {
						String.valueOf(ano), programa.getCodigo(), programa.getNome(), b.getSiglaIes(), bolsas.getInstituicaoEnsino(), bolsas.getNomeDiscente(), bolsas.getTpIdentificadorRegistrado(), bolsas.getIdentificadorRegistrado(),
						bolsas.getGrauAcademicoDiscente().getDenominacao(), bolsas.getSituacaoDiscente(), "Bolsa Declaratória", "-", "-",
						b.getNomeAgenciaFomento(), b.getModalidadeBolsa(), b.getSituacaoBolsa(), inicioPeriodo + " a " + fimPeriodo
				});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	private boolean validaConsulta() {
		erros = new ListaMensagens();
		
		resetDadosConsulta();
		
		ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", erros);
		ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", erros);
		
		if (checkDiscente && ValidatorUtil.validateRequiredFiltroBusca(nomeDiscente, "Discente", erros))
			nomeDiscenteConsulta = nomeDiscente;
		
		if (checkSituacao && ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação do Bolsista", erros))
			idSituacaoConsulta = idSituacao;
		
		if (checkNivel && ValidatorUtil.validateRequiredFiltroBusca(idNivel, "Nível", erros))
			idNivelConsulta = idNivel;
		
		if (!erros.isEmpty()) {
			addMensagens(erros);
			return false;
		}
		
		return true;
	}

	private void resetDadosConsulta() {
		nomeDiscenteConsulta = "";
		idNivelConsulta = 0;
		idSituacaoConsulta = 0;
	}
	
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		if(ValidatorUtil.isNotEmpty(ies))
			programas = toSelectItens(programaDao.findByIES(ies.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
		programa = new Programa();
	}

	public List<SelectItem> getComboNivel() throws Exception {
		return BeanUtil.getBean(GrauAcademicoMBean.class).getGrausPosGraduacao();
	}

	public boolean isCheckDiscente() {
		return checkDiscente;
	}

	public void setCheckDiscente(boolean checkDiscente) {
		this.checkDiscente = checkDiscente;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public String getNomeDiscente() {
		return nomeDiscente;
	}

	public void setNomeDiscente(String nomeDiscente) {
		this.nomeDiscente = nomeDiscente;
	}

	public long getIdNivel() {
		return idNivel;
	}

	public void setIdNivel(long idNivel) {
		this.idNivel = idNivel;
	}

	public long getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(long idSituacao) {
		this.idSituacao = idSituacao;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public String getNomeDiscenteConsulta() {
		return nomeDiscenteConsulta;
	}

	public void setNomeDiscenteConsulta(String nomeDiscenteConsulta) {
		this.nomeDiscenteConsulta = nomeDiscenteConsulta;
	}

	public long getIdNivelConsulta() {
		return idNivelConsulta;
	}

	public void setIdNivelConsulta(long idNivelConsulta) {
		this.idNivelConsulta = idNivelConsulta;
	}

	public long getIdSituacaoConsulta() {
		return idSituacaoConsulta;
	}

	public void setIdSituacaoConsulta(long idSituacaoConsulta) {
		this.idSituacaoConsulta = idSituacaoConsulta;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public List<DadosBolsaDTO> getListaBolsas() {
		return listaBolsas;
	}

	public void setListaBolsas(List<DadosBolsaDTO> listaBolsas) {
		this.listaBolsas = listaBolsas;
	}
}