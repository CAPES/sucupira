package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfParticipanteExterno;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência dos Participantes Externos
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioParticipanteExternoConferenciaMBean")
@SessionScoped
public class RelatorioParticipanteExternoConferenciaMBean extends TemplateRelatorioProgramaMBean<ParticipanteProgramaIes>{

	private static final long serialVersionUID = 5640842503214541444L;

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioParticipanteExterno";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelParticipanteExterno";
	
	/** Representa uma lista de participantes externos associados ao programa vinculado a 
	 * Intituição de Ensino */
	private List<ParticipanteProgramaIes> participantesProgIes;
	
	/** Representa um mapa de titulação de pessoas físicas */
	private Map<Long, TituloPessoaFisica> mapPessoaTitulo;
	
	/** Representa um mapa de Documentos associados ao participante externo */
	private Map<Long, List<IdentificadorRegistrado>> mapIdentificadores;
	
	/** Representa um mapa de email */
	private Map<Long, String> mapPessoaEmail;
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfParticipanteExterno geradorRelatorio;
	
	/**
	 * Método responsável pela realização de consultas de participantes externos associados ao programa
	 * de Instituição de Ensino
	 * @throws IOException 
	 * @throws InterruptedException 
	 * @throws NegocioException 
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws DAOException, ConfiguracaoAmbienteException, IOException, NegocioException, InterruptedException {
		this.programaIes = programaIes;
		
		if (TemplateRelatorioProgramaMBean.HTML == tipoExibicaoRelatorio) {
			return gerarRelatorioHTML(ano);
		} else if (TemplateRelatorioProgramaMBean.XLS == tipoExibicaoRelatorio) {
			return gerarXls(programaIes, ano, todosProReitor);
		}
		return null;
	}
	
	private String gerarXls(ProgramaInstituicaoEnsino programaIes, Integer ano, boolean todosProReitor) throws IOException, NegocioException, InterruptedException {

		if(result != null){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}
				
		arquivo = null;
		erro = false;
		
		long idIes = programaIes.getInstituicaoEnsino().getId();
		long idPrograma = todosProReitor && isModuloProReitor() ? 0 : programaIes.getPrograma().getId();
		long quantidade = getDao(ParticipanteExternoDao.class).findTotalParticipantes(idPrograma, idIes, ano);
		
		if(quantidade == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		result = geradorRelatorio.gerarRelatorio(ano, idPrograma, idIes);
	
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);		
		
	}
	
	private String gerarRelatorioHTML(Integer ano) {
		
		Long idIes = getDao(ProgramaDao.class).isCoordenadoraDeProgramaEmAssociacao(this.programaIes.getPrograma().getId(), this.programaIes.getInstituicaoEnsino().getId()) 
				? new Long(0) 
				: this.programaIes.getInstituicaoEnsino().getId();
		participantesProgIes = getDao(ParticipanteExternoDao.class).findGeral(	null, 
																				idIes, 
																				this.programaIes.getPrograma().getId(), 
																				null, 
																				ano.intValue(),
																				null,
																				null);
		
		if(ValidatorUtil.isEmpty(participantesProgIes)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		mapPessoaTitulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoasPrograma(getIdsPessoa(), null);
		mapPessoaEmail = getDao(CorreioEletronicoDao.class).findByPessoa(getIdsPessoa());
		
		mapIdentificadores = getDao(IdentificadorRegistradoDao.class).findIdentRegisByPessoa(getPessoas());
		
		for(ParticipanteProgramaIes pIes : participantesProgIes)
			pIes.getPessoa().setIdentificadoresRegistrados(mapIdentificadores.get(pIes.getPessoa().getId()));
		
		return RELATORIO;
	}
	
	/**
	 * Método responsável por retornar os participantes externos selecionados
	 * 
	 * @return
	 */
	private List<Long> getIdsPessoa() {
		List<Long> retorno = new ArrayList<Long>();
		for(ParticipanteProgramaIes pIes : participantesProgIes){
			retorno.add(pIes.getPessoa().getId());
		}
		return retorno;
	}
	
	private List<Pessoa> getPessoas(){
		List<Pessoa> retorno = new ArrayList<Pessoa>();
		for(ParticipanteProgramaIes pIes : participantesProgIes){
			retorno.add(pIes.getPessoa());
		}
		return retorno;
	}
	
	public List<ParticipanteProgramaIes> getParticipantesProgIes() {
		return participantesProgIes;
	}

	public void setParticipantesProgIes(
			List<ParticipanteProgramaIes> participantesProgIes) {
		this.participantesProgIes = participantesProgIes;
	}

	public Map<Long, TituloPessoaFisica> getMapPessoaTitulo() {
		return mapPessoaTitulo;
	}

	public void setMapPessoaTitulo(Map<Long, TituloPessoaFisica> mapPessoaTitulo) {
		this.mapPessoaTitulo = mapPessoaTitulo;
	}

	public Map<Long, String> getMapPessoaEmail() {
		return mapPessoaEmail;
	}

	public void setMapPessoaEmail(Map<Long, String> mapPessoaEmail) {
		this.mapPessoaEmail = mapPessoaEmail;
	}

	public Map<Long, List<IdentificadorRegistrado>> getMapIdentificadores() {
		return mapIdentificadores;
	}

	public void setMapIdentificadores(
			Map<Long, List<IdentificadorRegistrado>> mapIdentificadores) {
		this.mapIdentificadores = mapIdentificadores;
	}


}
