package br.gov.capes.sucupira.pcn.negocio.concluirProposta;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Stateless;

import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.ETipoFisicoTelefone;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.exception.concluirproposta.ConcluirPropostaInstituicaoEnsinoException;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado pela conclusão da proposta, salvando os dados da instituição de ensino 
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorConcluirPropostaProgramaInstituicaoEnsino extends ProcessadorSucupira{

	@EJB
	private ProcessadorProgramaInstituicaoEnsino processadorProgramaInstituicaoEnsino;
	
	/**
	 * Ponto de entrara para se cadastrar todas as IES da proposta de programa
	 * @param propostaPrograma
	 * @param programa
	 * @throws ConcluirPropostaInstituicaoEnsinoException
	 */
	public void cadastrarProgramaInstituicaoEnsino(PropostaPrograma propostaPrograma, Programa programa) throws ConcluirPropostaInstituicaoEnsinoException{
		PropostaInstituicaoEnsino propostaIesAtual = null;
		
		try {
			
			List<PropostaInstituicaoEnsino> listaPropostaIes = getDao(PropostaInstituicaoEnsinoDao.class).findByProposta(propostaPrograma.getId());
			
			for(PropostaInstituicaoEnsino propostaIes : listaPropostaIes){

				propostaIesAtual = propostaIes;

				//Se já existe uma, então não faz nada
				ProgramaInstituicaoEnsino piesFromDB = getDao(ProgramaInstituicaoEnsinoDao.class).findByProgramaIntituicaoEnsino(propostaIes.getInstituicao().getId(), programa.getId());
				if(piesFromDB != null){
					if(piesFromDB.getPeriodoAtual().getDataExclusao() != null){
						
						piesFromDB.setPeriodos(getGenericDao().findByField(ProgramaIesPeriodo.class, "programaInstituicaoEnsino.id", piesFromDB.getId()));
						
						ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
						periodo.setDataInclusao(new Date());
						
						piesFromDB.getPeriodos().add(periodo);
						processadorProgramaInstituicaoEnsino.cadastrar(piesFromDB);
					}
					continue;
				}
				
				ProgramaInstituicaoEnsino programaIes = buildProgramaInstituicaoEnsino(programa, propostaIes);

				processadorProgramaInstituicaoEnsino.cadastrar(programaIes);
				
			}
			
		} catch (Exception e) {
			
			if (propostaIesAtual != null){
				throw new ConcluirPropostaInstituicaoEnsinoException(propostaIesAtual,e);
			}else{
				throw new ConcluirPropostaInstituicaoEnsinoException(propostaPrograma, e);
			}

		}	
		
	}

	/**
	 * Monta um {@link ProgramaInstituicaoEnsino} com base no programa e na propostaIes
	 * @param programa
	 * @param propostaIes
	 * @return
	 */
	private ProgramaInstituicaoEnsino buildProgramaInstituicaoEnsino(Programa programa, PropostaInstituicaoEnsino propostaIes) {
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();

		programaIes.setInstituicaoEnsino(propostaIes.getInstituicao());
		programaIes.setPrograma(programa);
		programaIes.setPrincipal(propostaIes.isPrincipal());
		
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
		periodo.setDataInclusao(new Date());
		
		programaIes.setPeriodos(new ArrayList<ProgramaIesPeriodo>());
		programaIes.getPeriodos().add(periodo);
		
		programaIes.setCorreioEletronico(buildCorreioEletronico(propostaIes.getInstituicao()));
		programaIes.setEnderecoURL(buildEnderecoURL(propostaIes.getInstituicao()));
		programaIes.setEnderecoFisico(buildEnderecoFisico(propostaIes.getInstituicao()));
		
		Telefone telefoneFax = buildTelefone(propostaIes.getInstituicao(), ETipoFisicoTelefone.FAX);
		if(telefoneFax != null){
			programaIes.setFax(buildProgramaInstituicaoEnsinoTelefone(programaIes, telefoneFax));
		}
		
		Telefone telefoneFixo = buildTelefone(propostaIes.getInstituicao(), ETipoFisicoTelefone.FIXO);
		if(telefoneFixo != null){
			programaIes.setProgramaInstituicaoEnsinoTelefone(new ArrayList<ProgramaInstituicaoEnsinoTelefone>());
			programaIes.getProgramaInstituicaoEnsinoTelefone().add(buildProgramaInstituicaoEnsinoTelefone(programaIes, telefoneFixo));
		}
		
		return programaIes;
	}

	/**
	 * Monta um {@link ProgramaInstituicaoEnsinoTelefone} com base no ProgramaIEs e o telefone
	 * @param programaIes
	 * @param telefoneFixo
	 * @return
	 */
	private ProgramaInstituicaoEnsinoTelefone buildProgramaInstituicaoEnsinoTelefone(ProgramaInstituicaoEnsino programaIes, Telefone telefone) {
		ProgramaInstituicaoEnsinoTelefone ptel = new ProgramaInstituicaoEnsinoTelefone();
		ptel.setTelefone(telefone);
		ptel.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
		ptel.setProgramaInstituicaoEnsino(programaIes);
		ptel.setInstituicaoEnsino(programaIes.getInstituicaoEnsino());
		return ptel;
	}

	/**
	 * Monta um {@link Telefone} que tenha a IES e o tipo fisico informado
	 * @param instituicao
	 * @param tipoFisico
	 * @return
	 */
	private Telefone buildTelefone(InstituicaoEnsino instituicao, ETipoFisicoTelefone tipoFisico) {
		Telefone telefone = getDao(TelefoneDao.class).findUltimoTelefoneByPessoa(instituicao.getId(), TipoFinalidadeEndereco.CONTATO, tipoFisico.getCodigo());
		if(telefone != null){
			telefone = CloneUtil.clone(telefone);
			telefone.setId(0);
			telefone.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
		}
		return telefone;
	}
	
	/**
	 * Monta um novo {@link EnderecoFisico} para ser salvo no {@link ProgramaInstituicaoEnsino}
	 * @param instituicao
	 * @return
	 */
	private EnderecoFisico buildEnderecoFisico(InstituicaoEnsino instituicao) {
		EnderecoFisico enderecoFisico = getDao(EnderecoFisicoDao.class).findEnderecoFisicoPrincipalByPessoa(instituicao.getId(), TipoFinalidadeEndereco.CONTATO);

		if (isEmpty(enderecoFisico)){

			enderecoFisico = getDao(EnderecoFisicoDao.class).findEnderecoFisicoPrincipalByPessoa(instituicao.getId(), TipoFinalidadeEndereco.COMERCIAL);
			if (isEmpty(enderecoFisico)){
				enderecoFisico = getDao(EnderecoFisicoDao.class).findEnderecoFisicoPrincipalByPessoa(instituicao.getId(), null);
			}
			
		}
		
		if(enderecoFisico != null){
			enderecoFisico = CloneUtil.clone(enderecoFisico);
			enderecoFisico.setId(0);
			enderecoFisico.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
		}

		return enderecoFisico;
	}

	/**
	 * Monta um novo {@link EnderecoURL} para ser salvo no {@link ProgramaInstituicaoEnsino}
	 * @param instituicao
	 * @return
	 */
	private EnderecoURL buildEnderecoURL(InstituicaoEnsino instituicao) {
		EnderecoURL endUrl = getDao(EnderecoURLDao.class).findEnderecoByPessoa(instituicao.getId());
		if(endUrl != null){
			endUrl = CloneUtil.clone(endUrl);
			endUrl.setId(0);
			endUrl.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
		}
		return endUrl;
	}

	/**
	 * Monta um novo {@link CorreioEletronico} para ser salvo no {@link ProgramaInstituicaoEnsino}
	 * @param instituicao
	 * @return
	 */
	private CorreioEletronico buildCorreioEletronico(InstituicaoEnsino instituicao) {
		//Está retornando sempre null porque há uma chave de unicidade
		//que não permite o mesmo correio eletrônico para mais de um programa instituição de ensino.
		//dessa forma irá ficar a cargo do coordenador preencher essa informação.
		return null;
	}
	
}
