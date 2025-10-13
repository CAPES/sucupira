package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dao.PessoaJuridicaDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.sucupira.coletaonline.dao.ProgramaFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência dos Financiadores
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioFinanciadorConferenciaMBean")
@RequestScoped
public class RelatorioFinanciadorConferenciaMBean extends TemplateRelatorioProgramaMBean<Financiador>{
	
	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioFinanciador";
	
	/** Representa uma lista de programa financiador */
	private List<ProgramaFinanciador> programaFinanciadores;
	
	/** Representa uma lista de programa financiador jurídico */
	private List<ProgramaFinanciador> programaFinanciadoresJuridico;
	
	/** Representa uma lista de programa financiador físico */
	private List<ProgramaFinanciador> programaFinanciadoresFisico;
	
	/** Representa uma lista de programas fomentos */
	private List<String> programasFomentos; 
	
	/** Representa um mapa de pessoas jurídicas */
	private Map<Long, PessoaJuridica> mapPessoaJuridica;
	
	/** Representa um mapa de pessias físicas */
	private Map<Long, PessoaFisica> mapPessoaFisica;
	
	/** Representa um mapa de emails associado ao financiador */
	private Map<Long, String> mapEmail;
	
	/** Representa um mapa de endereços eletrônicos associado ao financiador */
	private Map<Long, String> mapUrl;
	
	/**
	 * Método responsável pela realização da consulta
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws DAOException, ConfiguracaoAmbienteException {
		this.programaIes = programaIes;
		
		programaFinanciadoresJuridico = new ArrayList<ProgramaFinanciador>();
		programaFinanciadoresFisico = new ArrayList<ProgramaFinanciador>();
		
		programaFinanciadores = getDao(ProgramaFinanciadorDao.class).findByPrograma(programaIes.getPrograma().getId());
		
		if(ValidatorUtil.isEmpty(programaFinanciadores)) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		mapPessoaJuridica = getDao(PessoaJuridicaDao.class).findPessoaJuridicabyIds(getIdsPessoa());
		mapPessoaFisica = getDao(PessoaFisicaDao.class).findPessoaFisicabyIds(getIdsPessoa());
		mapEmail = getDao(CorreioEletronicoDao.class).findByPessoa(getIdsPessoa());
				
		mapUrl = getDao(EnderecoURLDao.class).findAllPrincipalByPessoa(getIdsPessoa(), null, null);		
		
		Map<Long, List<IdentificadorRegistrado>> mapIdentificadores = getDao(IdentificadorRegistradoDao.class).findIdentRegisByPessoa(getPessoas());
		Map<Long, List<ProgramaFinanciador>> mapProgramasFomento = getDao(ProgramaFinanciadorDao.class).findProgramasFomento(programaFinanciadores, programaIes.getPrograma());
		
		int last = 0;
		for(ProgramaFinanciador pf : programaFinanciadores) {
			last = mapIdentificadores.get(pf.getFinanciador().getPessoa().getId()).size() - 1;
			pf.getFinanciador().getPessoa().setIdentificadorRegistrado(mapIdentificadores.get(pf.getFinanciador().getPessoa().getId()).get(last));
			
			if (pf.getProgramaExterno() != null){
				List<ProgramaFinanciador> lista = mapProgramasFomento.get(pf.getFinanciador().getId());
				List<String> nomesPf = new ArrayList<String>();
				if (lista != null){
					for (ProgramaFinanciador progF : lista){
						if (progF.getProgramaExterno() != null)
							nomesPf.add(progF.getProgramaExterno().getNmProgramaExterno());
					}
					pf.setProgramasFomento(nomesPf);
				}
			} else if (pf.getProgramaCapes() != null){
				List<ProgramaFinanciador> lista = mapProgramasFomento.get(pf.getFinanciador().getId());
				List<String> nomesPf = new ArrayList<String>();
				if (lista != null){
					for (ProgramaFinanciador progF : lista){
						if (progF.getProgramaCapes() != null)
							nomesPf.add(progF.getProgramaCapes().getNmProgramaCapes());
					}
					pf.setProgramasFomento(nomesPf);
				}
			}
			
			if (mapPessoaJuridica.containsKey(pf.getFinanciador().getPessoa().getId())){
				if (!verificarTemFinanciador(pf.getFinanciador().getId(), programaFinanciadoresJuridico))
					programaFinanciadoresJuridico.add(pf);
			}
			
			if (mapPessoaFisica.containsKey(pf.getFinanciador().getPessoa().getId())){
				if (!verificarTemFinanciador(pf.getFinanciador().getId(), programaFinanciadoresFisico)){
					pf.getFinanciador().getPessoa().setEmail(mapEmail.get(pf.getFinanciador().getPessoa().getId()));
					programaFinanciadoresFisico.add(pf);
				}
			}
		}
		
		return RELATORIO;
	}
	
	/**
	 * Verifica a existência de financiador no programa financiador
	 * 
	 * @param idFinanciador
	 * @param programaFinanciadores
	 * @return
	 */
	private boolean verificarTemFinanciador(Long idFinanciador, List<ProgramaFinanciador> programaFinanciadores){
		for (ProgramaFinanciador pf : programaFinanciadores){
			if (pf.getFinanciador().getId() == idFinanciador)
				return true;
		}
		return false;
	}

	/**
	 * Retorna os financiadores selecionados
	 * 
	 * @return
	 */
	private Collection<Long> getIdsPessoa() {
		Collection<Long> retorno = new ArrayList<Long>();
		for(ProgramaFinanciador pf : programaFinanciadores){
			retorno.add(pf.getFinanciador().getPessoa().getId());
		}
		return retorno;
	}
	
	private Collection<Pessoa> getPessoas() {
		List<Pessoa> pessoas = new ArrayList<Pessoa>();
		for(ProgramaFinanciador pf : programaFinanciadores){
			pessoas.add(pf.getFinanciador().getPessoa());
		}
		return pessoas;
	}
	
	public List<ProgramaFinanciador> getProgramaFinanciadores() {
		return programaFinanciadores;
	}

	public void setProgramaFinanciadores(
			List<ProgramaFinanciador> programaFinanciadores) {
		this.programaFinanciadores = programaFinanciadores;
	}

	public Map<Long, PessoaJuridica> getMapPessoaJuridica() {
		return mapPessoaJuridica;
	}

	public void setMapPessoaJuridica(Map<Long, PessoaJuridica> mapPessoaJuridica) {
		this.mapPessoaJuridica = mapPessoaJuridica;
	}

	public Map<Long, String> getMapUrl() {
		return mapUrl;
	}

	public void setMapUrl(Map<Long, String> mapUrl) {
		this.mapUrl = mapUrl;
	}

	public Map<Long, PessoaFisica> getMapPessoaFisica() {
		return mapPessoaFisica;
	}

	public void setMapPessoaFisica(Map<Long, PessoaFisica> mapPessoaFisica) {
		this.mapPessoaFisica = mapPessoaFisica;
	}

	public List<ProgramaFinanciador> getProgramaFinanciadoresJuridico() {
		return programaFinanciadoresJuridico;
	}

	public void setProgramaFinanciadoresJuridico(
			List<ProgramaFinanciador> programaFinanciadoresJuridico) {
		this.programaFinanciadoresJuridico = programaFinanciadoresJuridico;
	}

	public List<ProgramaFinanciador> getProgramaFinanciadoresFisico() {
		return programaFinanciadoresFisico;
	}

	public void setProgramaFinanciadoresFisico(
			List<ProgramaFinanciador> programaFinanciadoresFisico) {
		this.programaFinanciadoresFisico = programaFinanciadoresFisico;
	}

	public List<String> getProgramasFomentos() {
		return programasFomentos;
	}

	public void setProgramasFomentos(List<String> programasFomentos) {
		this.programasFomentos = programasFomentos;
	}

	public Map<Long, String> getMapEmail() {
		return mapEmail;
	}

	public void setMapEmail(Map<Long, String> mapEmail) {
		this.mapEmail = mapEmail;
	}

	

	
	

}
