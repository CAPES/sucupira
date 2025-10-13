package br.gov.capes.sucupira.publico.jsf;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.TipoCodigoDiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.jsf.DiscenteHelper;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;

/**
 * MBean responsável pelas consultas públicas de Fluxo de Discentes
 * 
 * @author Cristiano Gomes
 *
 */
@Named
@ViewScoped
public class ConsultaFluxoDiscentePublicoMBean extends BaseConsultaPublicaMBean {

	private static final String LISTA = "/public/consultas/coleta/fluxoDiscente/listaFluxoDiscente";
	
	/** Responsável pelas consultas de progrma de pós-graduação*/
	@Inject
	private ProgramaDao programaDao;
	
	/** Responsável pelas consultas de {@link ProgramaTipoRegimeLetivo} */
	@Inject
	private ProgramaTipoRegimeLetivoDao programaTipoRegimeLetivoDao;
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Regime letivo do programa em um determinado ano */
	private ProgramaTipoRegimeLetivo programaTipoRegimeLetivo;
	
	/**
	 * Construtor padrão
	 */
	public ConsultaFluxoDiscentePublicoMBean() throws Exception{
		reset();
	}

	public void reset() throws Exception{
		resetCamposBase();
	}
	
	@PostConstruct
	public void recuperarFiltro() throws Exception {
		ano = filtroConsulta.recuperaAno();
		instituicaoEnsino = filtroConsulta.recuperaIes();
		if (instituicaoEnsino.getId() > 0)
			atualizarProgramas(null);
		programa = filtroConsulta.recuperaPrograma();
		
		if(ValidatorUtil.isNotEmpty(ano) && ValidatorUtil.isNotEmpty(instituicaoEnsino) && ValidatorUtil.isNotEmpty(programa))
			consultar();
	}

	public boolean validate() throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		
		validateCamposBase(lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public void consultar() throws Exception {
		if(!validate())
			return;
		
		visualizar();
	}

	public void visualizar() throws Exception {
		setPrograma(programaDao.findByPrimaryKey(programa));
		
		programaTipoRegimeLetivo = programaTipoRegimeLetivoDao.findByProgramaAno(programa.getId(), ano);
		
		DiscenteHelper.gerarFluxoDiscente(programa, ano);
	}
	
	public Character getCodigoSaida(){
		return TipoCodigoDiscenteSituacao.SAIDA.getId();
	}
	
	public Character getCodigoEntrada(){
		return TipoCodigoDiscenteSituacao.ENTRADA.getId();
	}
	
	public Character getCodigoInvariacao(){
		return TipoCodigoDiscenteSituacao.INVARIACAO.getId();
	}

	public ProgramaTipoRegimeLetivo getProgramaTipoRegimeLetivo() {
		return programaTipoRegimeLetivo;
	}

	public void setProgramaTipoRegimeLetivo(ProgramaTipoRegimeLetivo programaTipoRegimeLetivo) {
		this.programaTipoRegimeLetivo = programaTipoRegimeLetivo;
	}

}
