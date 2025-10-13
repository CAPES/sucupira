package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProgramaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Executor das verificações de pendências da categoria Instituição de Ensino
 * 
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaInstituicaoEnsino extends AbstractExecutorVerificacaoPendencia{

	@Inject
	private ProgramaColetaDao programaColetaDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.INSTITUICAOENSINO;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() {
		
		List<ProgramaInstituicaoEnsino> listaProgramaIes = programaColetaDao.findProgramaIesByPrograma(getAnoBaseCalendario(), getIdPrograma(), getIdInstituicaoEnsinoRede());
		
		if(isEmpty(listaProgramaIes)){

			addPendenciaErro("É necessário que haja pelo menos uma instituição de ensino associada ao programa no ano base coletado.");
		
		}else{
			
			List<Long> idsProgramaIes = SucupiraUtil.getIdsObjetos(listaProgramaIes);
			
			Map<Long, Telefone> mapTelefone = programaColetaDao.findTelefonesPrincipaisByProgramaIes(idsProgramaIes);
			
			for(ProgramaInstituicaoEnsino pies : listaProgramaIes){
				
				Pendencia pendencia = criarPendencia(pies.getInstituicaoEnsino().getNomeSigla().toUpperCase());
				
				validateDadosObrigatorioInstituicaoEnsino(pies, pendencia);
				
				if(!mapTelefone.containsKey(pies.getId()))
					pendencia.addMensagemErro("É necessário informar ao menos um telefone associado ao programa.");
				
				addPendencia(pendencia);
			}
			
		}
		
	}

	/**
	 * Valida os dados obrigatórios das instituições de ensino
	 * @param pies
	 * @param pendencia
	 */
	private void validateDadosObrigatorioInstituicaoEnsino(ProgramaInstituicaoEnsino pies, Pendencia pendencia) {
		ListaMensagens lista = new ListaMensagens();
		
		if(ValidatorUtil.validateRequired(pies.getEnderecoFisico(), "Endereço", lista)){
			ValidatorUtil.validateRequired(pies.getEnderecoFisico().getNrCep(), "Cep", lista);
			ValidatorUtil.validateRequired(pies.getEnderecoFisico().getDsLogradouro(), "Logradouro", lista);
			ValidatorUtil.validateRequired(pies.getEnderecoFisico().getDsNumeroEndereco(), "Número", lista);
			ValidatorUtil.validateRequired(pies.getEnderecoFisico().getNmBairro(), "Bairro", lista);
			ValidatorUtil.validateRequired(pies.getEnderecoFisico().getMunicipio(), "Municipio", lista);
			ValidatorUtil.validateRequired(pies.getUrl(), "URL", lista);
			ValidatorUtil.validateRequired(pies.getCorreioEletronico(), "E-mail", lista);
		}
		
		if(!lista.isEmpty()){
			pendencia.addMensagemErro("Há campos obrigatórios que não foram informados.");
		}
	}

}
