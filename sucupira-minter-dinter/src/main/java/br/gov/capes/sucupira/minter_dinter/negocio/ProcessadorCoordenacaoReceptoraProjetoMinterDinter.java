package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dao.PessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações dos dados da coordenação na ies receptora no cadastro do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorCoordenacaoReceptoraProjetoMinterDinter extends ProcessadorSucupira {

	public void cadastrarCoordenadorReceptora(CoordenadorMinterDinter coordenador,PropostaMinterDinter projeto) throws DAOException{
		coordenador.setProjeto(projeto);
		coordenador.setCoordenadorPromotora(false);
		if (ValidatorUtil.isEmpty(coordenador.getTipoCargo()))
			coordenador.setTipoCargo(null);
		
		if (coordenador.getPessoaFisicaPre() != null){
			coordenador.setPessoa(null);
			Long idPessoaPre = getDao(PessoaFisicaPreDao.class).findIdPessoa(coordenador.getPessoaFisicaPre().getIdentificador().getTipo().getId(), 
					coordenador.getPessoaFisicaPre().getIdentificador().getNumero());
			if (ValidatorUtil.isEmpty(idPessoaPre))
				cadastraDadosPessoa(coordenador.getPessoaFisicaPre());
			else
				coordenador.getPessoaFisicaPre().setId(idPessoaPre);
		} else {
			coordenador.setPessoaFisicaPre(null);
		}
		
		saveOrUpdate(coordenador);
	}
	
	/**
	 * Responsável por atualizar o email, título e abreviaturas da pessoa
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraDadosPessoa(PessoaFisicaPre pessoa) throws DAOException{
		long idPessoa = getDao(PessoaFisicaPreDao.class).findIdPessoa(
				pessoa.getIdentificador().getTipo().getId(),pessoa.getIdentificador().getNumero());
		
		if(idPessoa > 0)
			pessoa.setId(idPessoa);

		pessoa.setTipo('F');
		
		if(pessoa.getIdentificador().getTipo().isCPF())
			pessoa.getIdentificador().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
		
		saveOrUpdate(pessoa);
		
		cadastraAtualizaIdentificador(pessoa);
		cadastraAtualizaCorreioEletronico(pessoa);
		cadastraAtualizaAbreviatura(pessoa);
	}
	
	/**
	 * Método responsável por atualizar os dados de documento do Docente no cadastro
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraAtualizaIdentificador(PessoaFisicaPre pessoa) throws DAOException{
		if(pessoa.getIdentificador() != null){
			long idIdentificador = getDao(IdentificadorRegistradoPreDao.class).findIdIdentificador(
					pessoa.getIdentificador().getTipo().getId(), pessoa.getIdentificador().getNumero());
			
			if(idIdentificador > 0)
				pessoa.getIdentificador().setId(idIdentificador);
			else{
				if(pessoa.getIdentificador().getTipo().isCPF())
					pessoa.getIdentificador().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
				else
					pessoa.getIdentificador().setPaisExpedidor(pessoa.getPais());
				pessoa.getIdentificador().setPessoa(pessoa);
				saveOrUpdate(pessoa.getIdentificador());
			}
		}
	}
	
	/**
	 * Método responsável em atualizar o email do Docente no cadastro
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraAtualizaCorreioEletronico(PessoaFisicaPre pessoa) throws DAOException{
		if(pessoa.getCorreioEletronico() != null){
			
			long idEmail = getDao(CorreioEletronicoPreDao.class).findIdCorreioEletronico(
					pessoa.getId(), pessoa.getCorreioEletronico().getDsCorreioEletronico());
			
			if(idEmail > 0)
				pessoa.getCorreioEletronico().setId(idEmail);
			
			List<Long> ids = getDao(CorreioEletronicoPreDao.class).findIdsOutrosEmailsPrincipaisByPessoa(pessoa.getId(), pessoa.getCorreioEletronico().getId());
			if (ids != null && !ids.isEmpty())
				getGenericDao().updateField(CorreioEletronicoPre.class, ids, "inPrincipalFinalidade", 'N');
			
			pessoa.getCorreioEletronico().setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
			pessoa.getCorreioEletronico().setEmailPrincipal(true);
			pessoa.getCorreioEletronico().setPessoa(pessoa);
			saveOrUpdate(pessoa.getCorreioEletronico());
		}
	}
	
	/**
	 * Método responsável em atualizar a abreviatura de nome do Docente no cadastro
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraAtualizaAbreviatura(PessoaFisicaPre pessoa) throws DAOException{
		Map<String, Long> abreviaturas = getDao(NomeAbntPreDao.class).findAbreviaturasByPessoa(pessoa.getId());
		
		if(!ValidatorUtil.isEmpty(pessoa.getNomesAbreviadosRemovidos())){
			for(NomeAbntPre a : pessoa.getNomesAbreviadosRemovidos()){
				if(abreviaturas.containsKey(a.getNmAbreviadoAbnt())){
					a.setId(abreviaturas.get(a.getNmAbreviadoAbnt()));
					remove(a);
				}
			}
		}
		
		if(!ValidatorUtil.isEmpty(pessoa.getNomesAbreviados())){
			for(NomeAbntPre a : pessoa.getNomesAbreviados()){
				if(abreviaturas.containsKey(a.getNmAbreviadoAbnt()))
					a.setId(abreviaturas.get(a.getNmAbreviadoAbnt()));
				
				if(a.isNomeAbntPrincipal())
					a.setInPrincipal('S');
				else
					a.setInPrincipal('N');
				
				a.setPessoaFisica(pessoa);
				saveOrUpdate(a);
			}
		}
	}
}
