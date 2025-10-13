package br.gov.capes.sucupira.avaliacao.negocio;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.services.ServicoDocumento;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;

/**
 * Responsável por realizar as validações e executar os procedimentos sobre as diligências de visita
 * 
 * @author Taeko Elias
 *
 */
@Stateless
public class ProcessadorDiligenciaVisita extends ProcessadorSubDiligencia {
	
	@Inject
	private ServicoDocumento servicoDocumento;
	
	@EJB
	private ProcessadorClientelaVisita processadorClientelaVisita;
	
	/**
	 * Método responsável por atualizar a data de visita de sub Diligência
	 * 
	 * @param subDiligencia
	 * @param diligencia
	 * @param tipoSituacao
	 * @param moduloAtual
	 * @throws DAOException
	 * @throws NegocioException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public void atualizarDataVisita(SubDiligencia subDiligencia, AbstractDiligencia diligencia, long moduloAtual) throws DAOException, NegocioException, IOException, SQLException {
		validarDataVisitaDiligencia(subDiligencia);
		
		dao.updateField(SubDiligencia.class, subDiligencia.getId(), "dataVisita", subDiligencia.getDataVisita());
		
		atualizarSituacaoSubDiligencia(subDiligencia, diligencia, TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_PROREITOR, moduloAtual);
	}
	
	/**
	 * Método responsável pela a homologação da Sub Diligência
	 * 
	 * @param subDiligencia
	 * @param diligencia
	 * @param moduloAtual
	 * @throws DAOException
	 * @throws NegocioException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public void homologarSubDiligenciaVisita(SubDiligencia subDiligencia, AbstractDiligencia diligencia, long moduloAtual) throws DAOException, NegocioException, SQLException {
		
		atualizarSituacaoSubDiligencia(subDiligencia, diligencia, TipoSituacaoSubDiligencia.AGUARDANDO_RELATORIO_CONSULTOR, moduloAtual);
		processadorClientelaVisita.comunicarClientelaDataVisita(diligencia);
	}
	
	public void cadastrarRelatorioVisita(SubDiligencia subDiligencia, AbstractDiligencia diligencia, Arquivo relatorio, long moduloAtual) throws Exception{
		validar(subDiligencia, relatorio);
		
		if (relatorio.getId() == 0)
			processadorDiligenciaDocumento.cadastrar(subDiligencia, relatorio, TipoDocumento.OUTROS_DOCUMENTOS_PROPOSTA, true);
		
		if (ValidatorUtil.isNotEmpty(subDiligencia.getDocumentosAdicionados()))
			for (Arquivo arquivo : subDiligencia.getDocumentosAdicionados()){
				if (arquivo.getId() == 0)
					processadorDiligenciaDocumento.cadastrar(subDiligencia, arquivo, TipoDocumento.OUTROS_DOCUMENTOS_PROPOSTA, false);
			}
		
		atualizarSituacaoSubDiligencia(subDiligencia, diligencia, 
				TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES_RELATORIO, moduloAtual);
	}
	
	public void analisarRelatorioVisita(SubDiligencia subDiligencia, AbstractDiligencia diligencia, Arquivo relatorio, long moduloAtual) throws SQLException, ServicoDocumentosException, ArqException, IOException {
		
		if (relatorio != null){
			alterarRelatorioVisita(subDiligencia, relatorio);
		}
		
		atualizarSituacaoSubDiligencia(subDiligencia, diligencia, TipoSituacaoSubDiligencia.DILIGENCIA_RESPONDIDA, moduloAtual);
		dao.updateField(SubDiligencia.class, subDiligencia.getId(), "dataFim", new Date());
		
		List<SubDiligencia> subdiligencias = getDao(SubDiligenciaDao.class).findSubDiligenciaByDiligenciaTipoSubDiligencia(diligencia.getDiligencia().getId(), null, null);
		boolean finalizarDiligencia = true;
		for(SubDiligencia sub : subdiligencias){
			if (!sub.equals(subDiligencia) 
					&& !sub.getSituacaoSubDiligencia().getTipo().isDiligenciaRespondida()
					&& !sub.getSituacaoSubDiligencia().getTipo().isHomologadoCoordenadorArea()
					&& !sub.getSituacaoSubDiligencia().getTipo().isRecusada())
				finalizarDiligencia = false;
		}
		
		if (finalizarDiligencia){
			getGenericDao().updateField(Diligencia.class, diligencia.getDiligencia().getId(), "statusDiligencia", Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA);
			processadorDiligencia.alterarSituacaoProposta(diligencia);
		}
		
	}

	public void alterarRelatorioVisita(SubDiligencia subDiligencia,
			Arquivo relatorio) throws NegocioException,
			ServicoDocumentosException, DAOException, ArqException {
		
		DiligenciaDocumento dilDoc = dao.findRelatorioVisitaSubDiligencia(subDiligencia.getId());
		if (ValidatorUtil.isEmpty(dilDoc))
			throw new NegocioException("O relatório anterior não foi encontrado.");
		else {
			Arquivo relatorioAntigo = new Arquivo(dilDoc.getIdDocumento());
			relatorioAntigo.setNome((String) servicoDocumento.infoArquivo(relatorioAntigo.getId()).get("nome"));
			processadorDiligenciaDocumento.remover(subDiligencia, relatorioAntigo);
		}
		
		processadorDiligenciaDocumento.cadastrar(subDiligencia, relatorio, TipoDocumento.OUTROS_DOCUMENTOS_PROPOSTA, true);
	}
	
	/**
	 * Método responsável pela validação de uma data de vistia de Diligência
	 * 
	 * @param subDiligencia
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void validarDataVisitaDiligencia(SubDiligencia subDiligencia) throws NegocioException, DAOException{
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		int prazoMax = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_MIN_DIAS_CADASTRODATA_DILIGENCIA_VISITA);
		
		if (subDiligencia.getDataVisita() == null)
			lista.addErro("A data da visita não foi informada.");
		else {
			Date dataLimite = CalendarUtil.incrementarDias(prazoMax);
			if (subDiligencia.getDataVisita().before(dataLimite)){
				lista.addErro("A data da visita deve ser informada com no mínimo "+prazoMax+" dias de antecedência.");
			}
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	private void validar(SubDiligencia obj, Arquivo documento) throws FileNotFoundException, NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(obj.getDiligencia().getJustificativa()))
			lista.addErro("É necessário preencher o campo de observação para prosseguir o cadastro.");
		
		if (documento == null)
			lista.addErro("É necessário anexar o relatório de visita para prosseguir o cadastro.");
		else if (documento.getNome() == null || documento.getConteudo() == null)
			lista.addErro("Não foi possível encontrar as informações do arquivo anexado.");
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
}