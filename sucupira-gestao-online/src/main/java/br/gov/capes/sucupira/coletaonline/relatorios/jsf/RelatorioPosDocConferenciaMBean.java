package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfPosDoc;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência dos Pós-Doc
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioPosDocConferenciaMBean")
@SessionScoped
public class RelatorioPosDocConferenciaMBean extends TemplateRelatorioProgramaMBean<ParticipanteProgramaIes> {

	private static final long serialVersionUID = 7668813784123198356L;

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioPosDoc";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelPosDoc";
	
	/** Representa uma lista de pos-doc associados ao programa vinculado a 
	 * Intituição de Ensino */
	private List<PosDoc> listaPosDoc;
	
	/** Representa um mapa de titulação de pessoas físicas */
	private Map<Long, TituloPessoaFisica> mapPessoaTitulo;
	
	/** Representa um mapa de Documentos associados ao pos-doc */
	private Map<Long, List<IdentificadorRegistrado>> mapIdentificadores;
	
	/** Representa um mapa de email */
	private Map<Long, String> mapPessoaEmail;
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfPosDoc geradorRelatorio;
	
	
	/**
	 * Método responsável pela realização de consultas de pos-doc associados ao programa
	 * de Instituição de Ensino
	 * @throws Exception 
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws Exception {
		this.programaIes = programaIes;
		
		if (tipoExibicaoRelatorio == TemplateRelatorioProgramaMBean.XLS)
			return gerarXLS(ano, todosProReitor);
		
		listaPosDoc = getDao(PosDocDao.class).findGeral(ano.intValue(), null, null, this.programaIes.getInstituicaoEnsino().getId(), this.programaIes.getPrograma().getId(), null, null, null);		
		
		if(ValidatorUtil.isEmpty(listaPosDoc)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		mapPessoaTitulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoasPrograma(getIdsPessoa(), null);
		mapPessoaEmail = getDao(CorreioEletronicoDao.class).findByPessoa(getIdsPessoa());		
		mapIdentificadores = getDao(IdentificadorRegistradoDao.class).findIdentRegisByPessoa(getPessoas());
		
		for(PosDoc pIes : listaPosDoc)
			pIes.getPessoa().setIdentificadoresRegistrados(mapIdentificadores.get(pIes.getPessoa().getId()));

		return RELATORIO;  
	}
	
	private String gerarXLS(Integer ano, boolean todosProReitor) throws IOException, NegocioException, InterruptedException {
		
		if(result != null){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}
				
		arquivo = null;
		erro = false;
		
		long idIes = programaIes.getInstituicaoEnsino().getId();
		long idPrograma = todosProReitor && isModuloProReitor() ? 0 : programaIes.getPrograma().getId();
		long quantidade = getDao(PosDocDao.class).findQtdByProgramaAnoIes(ano, idPrograma, idIes);
		
		if(quantidade == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		result = geradorRelatorio.gerarRelatorio(ano.intValue(), idPrograma, idIes);
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);
	}
	
	/**
	 * Método responsável por retornar os participantes externos selecionados
	 * 
	 * @return
	 */
	private List<Long> getIdsPessoa() {
		List<Long> retorno = new ArrayList<Long>();
		for(PosDoc pIes : listaPosDoc){
			retorno.add(pIes.getPessoa().getId());
		}
		return retorno;
	}
	
	private List<Pessoa> getPessoas(){
		List<Pessoa> retorno = new ArrayList<Pessoa>();
		for(PosDoc pIes : listaPosDoc){
			retorno.add(pIes.getPessoa());
		}
		return retorno;
	}
	
	public List<PosDoc> getlistaPosDoc() {
		return listaPosDoc;
	}

	public void setlistaPosDoc(List<PosDoc> listaPosDoc) {
		this.listaPosDoc = listaPosDoc;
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
