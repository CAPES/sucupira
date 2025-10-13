package br.gov.capes.sucupira.coletaonline.dao;

import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.annotation.Resource;
import javax.inject.Inject;
import javax.transaction.UserTransaction;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Responsário por executar persistências em lote
 * 
 * @author Jusabe Samuel
 *
 */
public class FormularioMetadadoProgramaPersistDao extends GenericDao{
	
	@Inject
	private ConteudoMetadadoDao conteudoDao;
	
	/** Contador de registros para save */
	private long contadorRegistros;
	
	@Resource
	private UserTransaction tx;
	
	/**
	 * Responsável por copiar um formulário
	 * @param formularioOrigem
	 * @param anoDestino
	 * @param usuario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void copiarFormulario(FormularioMetadadoPrograma formularioOrigem, int anoDestino, UsuarioSucupira usuario) throws Exception {
		
		tx.setTransactionTimeout(60*60); //Timeout de 1 hora
		tx.begin();
		
		try{
			contadorRegistros = 0;
			Date dataAtual = new Date();
			
			FormularioMetadadoPrograma formularioDestino = CloneUtil.clone(formularioOrigem);
			formularioDestino.setId(0);
			formularioDestino.setAnoBase(anoDestino);
			formularioDestino.setDhCadastro(dataAtual);
			formularioDestino.setDhExclusao(null);
			formularioDestino.setMetadados(null);
			formularioDestino.setIdPeriodoAvaliacao(null);
			save(formularioDestino);
			
			corpiarMetadados(formularioOrigem, dataAtual, formularioDestino);
			
			getSession().flush();
			getSession().clear();
			tx.commit();
		
		}catch(Exception e){
			tx.rollback();
			throw e;
		}
	}

	/**
	 * Responsável por copiar os Metadados do formulário
	 * @param formularioOrigem
	 * @param dataAtual
	 * @param formularioDestino
	 * @throws DAOException
	 */
	private void corpiarMetadados(FormularioMetadadoPrograma formularioOrigem, Date dataAtual, FormularioMetadadoPrograma formularioDestino) throws DAOException {
		for(MetadadosPrograma metadadoOrigem : formularioOrigem.getMetadados()){
			MetadadosPrograma metadadoDestino = CloneUtil.clone(metadadoOrigem);
			metadadoDestino.setId(0);
			metadadoDestino.setFormulario(formularioDestino);
			metadadoDestino.setDhInicio(dataAtual);
			metadadoDestino.setDhFim(null);
			metadadoDestino.setDetalhesMetadadoPrograma(null);
			
			save(metadadoDestino);
			
			copiarDetalhes(dataAtual, metadadoOrigem, metadadoDestino);
		}
	}

	/**
	 * Responsável por copiar os detalhes dos metadados
	 * @param dataAtual
	 * @param metadadoOrigem
	 * @param metadadoDestino
	 * @throws DAOException
	 */
	private void copiarDetalhes(Date dataAtual, MetadadosPrograma metadadoOrigem, MetadadosPrograma metadadoDestino) throws DAOException {
		HashMap<Long, List<ConteudoMetadado>> mapConteudoOrigem = conteudoDao.findByDetalhesProgramaMap(metadadoOrigem.getDetalhesMetadadoPrograma(), 0);
		
		for(DetalheMetadadoPrograma detalheOrigem : metadadoOrigem.getDetalhesMetadadoPrograma()){
			DetalheMetadadoPrograma detalheDestino = CloneUtil.clone(detalheOrigem);
			detalheDestino.setId(0);
			detalheDestino.setMetadadoPrograma(metadadoDestino);
			detalheDestino.setDhInicio(dataAtual);
			detalheDestino.setDhFim(null);
			
			save(detalheDestino);
			
			copiarConteudos(dataAtual, mapConteudoOrigem, detalheOrigem, detalheDestino);
		}
	}

	/**
	 * Responsável por copiar os conteudos dos novos detalhes
	 * @param dataAtual
	 * @param mapConteudoOrigem
	 * @param detalheOrigem
	 * @param detalheDestino
	 * @throws DAOException
	 */
	private void copiarConteudos(Date dataAtual, HashMap<Long, List<ConteudoMetadado>> mapConteudoOrigem, DetalheMetadadoPrograma detalheOrigem, DetalheMetadadoPrograma detalheDestino) throws DAOException {
		if(mapConteudoOrigem.containsKey(detalheOrigem.getId())){
			for(ConteudoMetadado conteudoOrigem : mapConteudoOrigem.get(detalheOrigem.getId())){
				ConteudoMetadado conteudoDestino = CloneUtil.clone(conteudoOrigem);
				conteudoDestino.setId(0);
				conteudoDestino.setDetalheMetadado(detalheDestino);
				conteudoDestino.setDhInicio(dataAtual);
				conteudoDestino.setDhFim(null);
				
				save(conteudoDestino);
			}
		}
	}
	
	@Override
	public void save(PersistDB obj) throws DAOException {
		setaInfoUsuario(obj);
		getSession().persist(obj);
		
		if(contadorRegistros > 0 && contadorRegistros % 500 == 0){
			getSession().flush();
			getSession().clear();
		}
		
		contadorRegistros++;
	}
	
}
