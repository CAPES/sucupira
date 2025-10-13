package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.FinanciadorColetaDao;

/**
 * Executor responsável por extrair as informações dos Financiadores para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosFinanciador extends AbstractExecutorColetaDados {

	@Inject
	FinanciadorColetaDao financiadorDao;
	
	@Inject
	DadosColetaDao coletaDao;
	
	
	@Override
	public void executarColetaDados() {
		
		List<ProgramaFinanciador> financiadores = financiadorDao.findByPrograma(getIdPrograma());
		
		if(isNotEmpty(financiadores)){
			List<Long> idsPessoaFinanciador = SucupiraUtil.getIdsObjetos(financiadores, "financiador.pessoa.id");
			
			InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
			info.setIdentificadoresPessoa(coletaDao.findUltimoIdentificadorByPessoa(idsPessoaFinanciador));
			info.setEmailsPessoa(coletaDao.findEmailsByPessoa(idsPessoaFinanciador));
			Map<Long, String> urlsFinanciador = financiadorDao.findUrlsPrincipaisByPessoa(idsPessoaFinanciador);
			
			for(ProgramaFinanciador programaFinanciador : financiadores){
				
				Pessoa pessoa = programaFinanciador.getFinanciador().getPessoa();
				
				AddFinanciador addFinanciador = coletarFinanciador(programaFinanciador, info.getIdentificadoresPessoa().get(pessoa));
				
				coletarPessoaFinanciador(	info.getEmailsPessoa().get(pessoa), 
											urlsFinanciador.get(pessoa.getId()), 
											programaFinanciador.getFinanciador().getPessoaFisica(),
											programaFinanciador.getFinanciador().getPessoaJuridica(), 
											addFinanciador);
				
				coletarProgramaFomentoCapes(programaFinanciador.getProgramaCapes(), programaFinanciador.getProgramaExterno(), addFinanciador);

				getDadosEnvioColeta().getListaAddFinanciador().add(addFinanciador);
				
			}
			
		}
		
	}

	/**
	 * Coleta as informações do financiador
	 * @param programaFinanciador
	 * @param ident
	 * @return
	 */
	public AddFinanciador coletarFinanciador(ProgramaFinanciador programaFinanciador, IdentificadorRegistrado ident) {
		AddFinanciador addFinanciador = new AddFinanciador();
		
		addFinanciador.setIdProgramaFinanciador(programaFinanciador.getId());
		addFinanciador.setIdFinanciador(programaFinanciador.getFinanciador().getId());
		addFinanciador.setIdTipoAgencia(programaFinanciador.getFinanciador().getTipoAgenciaFomento().getId());
		addFinanciador.setTipoAgencia(programaFinanciador.getFinanciador().getTipoAgenciaFomento().getNomeTipoAgenciaFomento());
		addFinanciador.setSituacao(programaFinanciador.getFinanciador().getDescricaoSituacao());
		
		addFinanciador.setIdTipoDocumento(ident.getTipoIdentificadorRegistrado().getId());
		addFinanciador.setTipoDocumento(ident.getTipoIdentificadorRegistrado().getDsTipoIdentificador());
		addFinanciador.setNumeroDocumento(ident.getNumeroIdentificadorRegistrado());
		
		if(!ValidatorUtil.isEmpty(ident.getPaisExpedidor())){
			addFinanciador.setIdPaisDocumento(ident.getPaisExpedidor().getId());
			addFinanciador.setPaisDocumento(ident.getPaisExpedidor().getNmPais());
		}
		
		return addFinanciador;
	}

	/**
	 * Coleta as informações da pessoa do financiador
	 * @param email
	 * @param url
	 * @param pessoaFisica
	 * @param pessoaJuridica
	 * @param addFinanciador
	 */
	public void coletarPessoaFinanciador(String email, String url, PessoaFisica pessoaFisica, PessoaJuridica pessoaJuridica, AddFinanciador addFinanciador) {
		if(pessoaFisica != null){
			
			addFinanciador.setNome(pessoaFisica.getNmPessoa());
			addFinanciador.setSexo(pessoaFisica.getTpGenero());
			addFinanciador.setDataNascimento(pessoaFisica.getDtNascimento());
			addFinanciador.setEmail(email);
			addFinanciador.setIdPaisFinanciador(pessoaFisica.getPais().getId());
			addFinanciador.setPaisFinanciador(pessoaFisica.getPais().getNmPais());
			
		}else if(pessoaJuridica != null){
			
			addFinanciador.setNome(pessoaJuridica.getNmPessoa());
			addFinanciador.setIdPaisFinanciador(pessoaJuridica.getPais().getId());
			addFinanciador.setPaisFinanciador(pessoaJuridica.getPais().getNmPais());
			addFinanciador.setStatusJuridico(pessoaJuridica.getDenominacaoCsStatusJuridico());
			addFinanciador.setIdClasseCnae(pessoaJuridica.getCnaeClasse().getId());
			addFinanciador.setClasseCnae(pessoaJuridica.getCnaeClasse().getNmClasseCNAE());
			addFinanciador.setIdSubClasseCnae(pessoaJuridica.getCnaeSubClasse().getId());
			addFinanciador.setSubClasseCnae(pessoaJuridica.getCnaeSubClasse().getNmSubClasseCNAE());
			addFinanciador.setIdTipoNaturezaJuridica(pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica().getId());
			addFinanciador.setTipoNaturezaJuridica(pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica().getNmTipoNaturezaJuridica());
			addFinanciador.setIdNaturezaJuridica(pessoaJuridica.getNaturezaJuridica().getId());
			addFinanciador.setNaturezaJuridica(pessoaJuridica.getNaturezaJuridica().getNmNaturezaJuridica());
			addFinanciador.setSite(url);
			addFinanciador.setNomeFantasia(pessoaJuridica.getNmFantasiaPessoaJuridica());
			
		}
	}

	/**
	 * Coleta os dados do Programa de FomentoExterno ou Capes
	 * @param programaCapes
	 * @param programaExterno
	 * @param addFinanciador
	 */
	public void coletarProgramaFomentoCapes(ProgramaCapes programaCapes, ProgramaFomentoExterno programaExterno, AddFinanciador addFinanciador) {
		if(isNotEmpty(programaCapes)){
			addFinanciador.setIdProgramaFomento(programaCapes.getId());
			addFinanciador.setSiglaProgramaFomento(programaCapes.getSgProgramaCapes());
			addFinanciador.setNomeProgramaFomento(programaCapes.getNmProgramaCapes());
		}else if(isNotEmpty(programaExterno)){
			addFinanciador.setIdProgramaFomento(programaExterno.getId());
			addFinanciador.setSiglaProgramaFomento(programaExterno.getSgProgramaExterno());
			addFinanciador.setNomeProgramaFomento(programaExterno.getNmProgramaExterno());
		}
	}


}
