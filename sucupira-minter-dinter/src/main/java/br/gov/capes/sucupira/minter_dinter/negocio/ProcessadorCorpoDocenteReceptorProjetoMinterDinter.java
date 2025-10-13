package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.QuantitativoDocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.QuantitativoDocenteMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações do corpo docente receptor do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorCorpoDocenteReceptorProjetoMinterDinter extends ProcessadorSucupira {

	@Inject
	private ServicoPessoa servico;
	
	public void cadastrar(PropostaMinterDinter projeto, List<DocenteMinterDinter> docentes) throws DAOException, NegocioException{
		
		List<DocenteMinterDinter> docentesBanco = getDao(DocenteMinterDinterDao.class).findDocentesReceptoraByProjeto(projeto.getId());
		
		for(DocenteMinterDinter docente : docentes ){
			docente.setProposta(projeto);
			boolean existeDocente = false;
			if (docente.getId() != 0){
				for (DocenteMinterDinter docenteBanco : docentesBanco){
					if (docente.getPessoaFisica().getId() == docenteBanco.getPessoaFisica().getId()){
						update(docente);
						for (QuantitativoDocenteMinterDinter qnt : docente.getQuantitativos()){
							qnt.setDocente(docente);
							update(qnt);
						}
						existeDocente = true;
						break;
					}
				}
			}
			if (!existeDocente){
				if (docente.getPessoaFisica().getId() == 0)
					cadastraDadosPessoa(docente.getPessoaFisica());
				
				docente.setProposta(projeto);
				save(docente);
				for (QuantitativoDocenteMinterDinter qnt : docente.getQuantitativos()){
					qnt.setDocente(docente);
					save(qnt);
				}
			}
		}
		
		removerDocentes(projeto,docentes);
		
	}
	
	private void removerDocentes(PropostaMinterDinter projeto, List<DocenteMinterDinter> docentes) throws DAOException{
		
		List<DocenteMinterDinter> docentesBanco = getDao(DocenteMinterDinterDao.class).findDocentesReceptoraByProjeto(projeto.getId());
		
		Map<Long,List<QuantitativoDocenteMinterDinter>> mapaQuantitativos = new HashMap<Long, List<QuantitativoDocenteMinterDinter>>();
		if (!docentesBanco.isEmpty())
			mapaQuantitativos = getDao(QuantitativoDocenteMinterDinterDao.class)
				.findByDocentesMinterDinter(SucupiraUtil.getIdsObjetos(docentesBanco));
		
		for(DocenteMinterDinter docenteBanco : docentesBanco ){
			boolean existeDocente = false;
			for (DocenteMinterDinter docente : docentes){
				if (docente.getPessoaFisica().getId() == docenteBanco.getPessoaFisica().getId()){
					existeDocente = true;
					break;
				}
			}
			if (!existeDocente){
				for (QuantitativoDocenteMinterDinter qnt : mapaQuantitativos.get(docenteBanco.getId())){
					remove(qnt);
				}
				remove(docenteBanco);
			}
		}
		
	}
	
	/**
	 * Responsável por atualizar o email, título e abreviaturas da pessoa
	 * 
	 * @param pessoa
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void cadastraDadosPessoa(PessoaFisica pessoa) throws DAOException, NegocioException{
		PessoaFisica pf = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
				pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId());
		
		if(ValidatorUtil.isEmpty(pf)){
			pessoa.setNmPessoa(pessoa.getNmPessoa().toUpperCase());

			if (pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF())
				pessoa.getIdentificadorRegistrado().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
			else
				pessoa.getIdentificadorRegistrado().setPaisExpedidor(pessoa.getPais());
			pessoa.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
			pessoa.getIdentificadoresRegistrados().add(pessoa.getIdentificadorRegistrado());
			
			pessoa.getCorreioEletronico().setInPrincipalFinalidade('S');
			pessoa.getCorreioEletronico().setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
			pessoa.getCorreioEletronico().setDhUltimaAlteracao(new Date());
			pessoa.getCorreioEletronico().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			pessoa.setEmails(new ArrayList<CorreioEletronico>());
			pessoa.getEmails().add(pessoa.getCorreioEletronico());
			try {
				servico.cadastrarPessoaFisica(pessoa, getUsuarioLogado().getLogin());
			} catch (Exception e) {
				throw new NegocioException("Ocorreu algum problema ao salvar a pessoa "+pessoa.getNmPessoa()+" como docente. Por favor, tente novamente.");
			}
			
		}
	}
	
}
