package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ProgramaFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.validador.FinanciadorProgramaValidador;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as operações referentes a Programa Financiador
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorProgramaFinanciador extends ProcessadorSucupira{

	@Inject
	private FinanciadorProgramaValidador validador;
	
	/**
	 * Responsável por cadastrar ou alterar um {@link ProgramaFinanciador}
	 * 
	 * @param financiador
	 * @param programaAtual
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void cadastrar(Financiador financiador, Programa programa, List<ProgramaFinanciador> fomentosRemovidos) throws NegocioException, DAOException {
		
		validador.validaCadastro(financiador, programa);
		
		/* Deleta os programas de fomentos removidos*/
		if(fomentosRemovidos != null){
			for(ProgramaFinanciador pfRemovido : fomentosRemovidos){
				if(pfRemovido.getId() > 0){
					pfRemovido.setDtFim(new Date());
					update(pfRemovido);
				}
			}
		}

		/* Salva ou atualiza um programa de fomento */
		for(ProgramaFinanciador pf : financiador.getProgramasFinanciador()){

			pf.setPrograma(programa);
			pf.setFinanciador(financiador);
			
			if(financiador.isFinanciadorCapes())
				pf.setProgramaExterno(null);
			else
				pf.setProgramaCapes(null);
			
			pf.setDtFim(null);
			if(pf.getDtInicio() == null)
				pf.setDtInicio(new Date());
			
			save(pf);
		}
	}
	
	/**
	 * Método que realiza a desvinculação do {@link ProgramaFinanciador}
	 * 
	 * @param programaFinanciador
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void desvincularProgramaFinanciador(Financiador financiador, Programa programa) throws DAOException, NegocioException{
		
		validador.validateRemocaoFinanciador(financiador, programa.getId());
		
		List<ProgramaFinanciador> fomentos = getDao(ProgramaFinanciadorDao.class).findByFinanciadorPrograma(financiador.getId(), programa.getId());
		for(ProgramaFinanciador pf : fomentos){
			pf.setDtFim(new Date());
			update(pf);
		}
	}
	
	/**
	 * Método que altera um {@link ProgramaFinanciador}
	 * 
	 * @param programaFinanciador
	 * @throws Exception
	 * @throws NegocioException
	 */
	public void alterarProgramaFinanciador(ProgramaFinanciador programaFinanciador) throws Exception, NegocioException{
		if(programaFinanciador.getFinanciador().getPapelPessoa().getPessoa().getId() == ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_PESSOA_CAPES))
			programaFinanciador.setProgramaExterno(null);		
		else
			programaFinanciador.setProgramaCapes(null);
		
		update(programaFinanciador);
	}
	
	public Map<ProgramaFinanciador,ProgramaFinanciador> migraProgramaFinanciador(List<ProgramaFinanciador> financiadores, 
			Programa programaOrigem, Programa programaDestino, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(financiadores))
			throw new NegocioException("Não foram informados financiadores para migração.");
		
		List<ProgramaFinanciador> financiadoresBD = getGenericDao().findByField(ProgramaFinanciador.class, "programa.id", programaOrigem.getId());
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (ProgramaFinanciador financiador : financiadores){
			if (!financiadoresBD.contains(financiador))
				erros.addErro("O financiador "+financiador.getDescricaoFinanciadorProgramaFomento().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<ProgramaFinanciador,ProgramaFinanciador> financiadorDePara = new HashMap<>();
		for (ProgramaFinanciador financiador : financiadoresBD){
			
			try {
				if (financiadores.contains(financiador)){
					ProgramaFinanciador novoFinanciador = CloneUtil.clone(financiador);
					novoFinanciador.setId(0);
					novoFinanciador.setPrograma(null);
					
					Financiador f = financiador.getFinanciador();
					f.setProgramasFinanciador(new ArrayList<ProgramaFinanciador>());
					f.getProgramasFinanciador().add(novoFinanciador);
					
					cadastrar(f, programaDestino, null);
					financiadorDePara.put(financiador, novoFinanciador);
					
					if (status != null)
						status.notificaValorStatusMigracao(ProgramaFinanciador.class, financiador.getId(), novoFinanciador.getId());
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao tentar salvar o financiador "+financiador.getDescricaoFinanciadorProgramaFomento()+" migradas.",e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		
		return financiadorDePara;
	}
	
	public Map<ProgramaFinanciador,ProgramaFinanciador> fundiProgramaFinanciador(List<ProgramaFinanciador> financiadores, 
			Programa programaOrigem, Programa programaDestino, Date dataReferencia, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(financiadores))
			throw new NegocioException("Não foram informados financiadores para migração.");
		
		List<ProgramaFinanciador> financiadoresBD = getGenericDao().findByField(ProgramaFinanciador.class, "programa.id", programaOrigem.getId());
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (ProgramaFinanciador financiador : financiadores){
			if (!financiadoresBD.contains(financiador))
				erros.addErro("O financiador "+financiador.getDescricaoFinanciadorProgramaFomento().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			
			if (!MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, financiador.getDtInicio(), financiador.getDtFim()))
				erros.addErro("O período do financiador "+financiador.getDescricaoFinanciadorProgramaFomento().toUpperCase()+" no programa está fora da data de referência da fusão ("
						+CalendarUtil.formatDate(dataReferencia)+").");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		List<ProgramaFinanciador> financiadoresDestino = getDao(ProgramaFinanciadorDao.class).findByPrograma(programaDestino.getId());
		
		Map<ProgramaFinanciador,ProgramaFinanciador> financiadorDePara = new HashMap<>();
		for (ProgramaFinanciador financiador : financiadoresBD){
			
			try {
				if (financiadores.contains(financiador)){
					
					for (ProgramaFinanciador financiadorDestino : financiadoresDestino){
						
						if (financiador.getFinanciador().equals(financiadorDestino.getFinanciador()) 
								&& ((financiador.getProgramaCapes() == null && financiadorDestino.getProgramaCapes() == null) 
										|| (financiador.getProgramaCapes().equals(financiadorDestino.getProgramaCapes())))
								&& ((financiador.getProgramaExterno() == null && financiadorDestino.getProgramaExterno() == null) 
										|| (financiador.getProgramaExterno().equals(financiadorDestino.getProgramaExterno())))){
							financiadorDePara.put(financiador, financiadorDestino);
							
							if (status != null)
								status.notificaValorStatusMigracao(ProgramaFinanciador.class, financiador.getId(), financiadorDestino.getId());
							
							break;
						}
							
					}
					
					if (!financiadorDePara.containsKey(financiador)){
					
						ProgramaFinanciador novoFinanciador = CloneUtil.clone(financiador);
						novoFinanciador.setId(0);
						novoFinanciador.setPrograma(null);
						novoFinanciador.setDtInicio(dataReferencia);
						
						Financiador f = financiador.getFinanciador();
						f.setProgramasFinanciador(new ArrayList<ProgramaFinanciador>());
						f.getProgramasFinanciador().add(novoFinanciador);
						
						cadastrar(f, programaDestino, null);
						financiadorDePara.put(financiador, novoFinanciador);
						
						if (status != null)
							status.notificaValorStatusMigracao(ProgramaFinanciador.class, financiador.getId(), novoFinanciador.getId());
					}
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao tentar salvar a fusão do financiador "+financiador.getDescricaoFinanciadorProgramaFomento()+".",e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		
		return financiadorDePara;
	}
	
	public void validaDadosObrigatorios(Financiador obj) throws NegocioException {
		validador.validaDadosObrigatorios(obj);
	}
	
	public ListaMensagens validaProgramaFomento(ProgramaFinanciador programaFomento, Financiador financiador) throws DAOException {
		return validador.validaProgramaFomento(programaFomento, financiador);
	}
	
	public void validaRemocaoFomento(ProgramaFinanciador pf, long idPrograma) throws NegocioException{
		validador.validateRemocaoFomento(pf, idPrograma);
	}
}
