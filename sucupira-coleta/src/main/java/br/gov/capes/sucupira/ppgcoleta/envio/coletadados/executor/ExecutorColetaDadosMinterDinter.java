package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinterInstituicao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.MinterDinterColetaDao;

/**
 * Executor responsável por extrair as informações do minter dinter para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosMinterDinter extends AbstractExecutorColetaDados{

	@Inject
	private MinterDinterColetaDao minterDinterColetaDao;
	
	@Override
	public void executarColetaDados() {

		List<ProgramaMinterDinter> propostas = minterDinterColetaDao.findByAnoProgramaIes(getAnoBaseCalendario(), getIdPrograma(), 0);
				
		for(ProgramaMinterDinter programaMinterDinter : propostas){
			
			AddMinterDinter addMinterDinter = coletarMinterDinter(programaMinterDinter);
			getDadosEnvioColeta().getListaAddMinterDinter().add(addMinterDinter);
			
		}
		
	}
	
	/**
	 * Coleta os dados do minter/dinter para a entidade AddMinterDinter
	 * @param programaMinterDinter
	 * @return
	 */
	public AddMinterDinter coletarMinterDinter(ProgramaMinterDinter programaMinterDinter){
		AddMinterDinter addMinterDinter = new AddMinterDinter();
		addMinterDinter.setAddProgramaIes(new AddProgramaIes());
		
		addMinterDinter.getAddProgramaIes().setIdIes(programaMinterDinter.getProgramaIes().getInstituicaoEnsino().getId());
		addMinterDinter.setIdMinterDinter(programaMinterDinter.getId());
		addMinterDinter.setCodigoProposta(programaMinterDinter.getCodigoProposta());
		addMinterDinter.setTipoPrograma(programaMinterDinter.getTipoPrograma().getId());
		addMinterDinter.setInicio(programaMinterDinter.getInicio());
		addMinterDinter.setFim(programaMinterDinter.getFim());

        addMinterDinter.setInicioPrevisto(programaMinterDinter.getDetalhamento().getInicioPrevisto());
        addMinterDinter.setFimPrevisto(programaMinterDinter.getDetalhamento().getFimPrevisto());
        addMinterDinter.setNumeroVagasPrevisto(programaMinterDinter.getDetalhamento().getNumeroVagasPrevisto());
        addMinterDinter.setIdMunicipioExecucao(programaMinterDinter.getDetalhamento().getMunicipio().getId());
        addMinterDinter.setNomeMunicipioExecucao(programaMinterDinter.getDetalhamento().getMunicipio().getDescricao());
        addMinterDinter.setIdUfExecucao(programaMinterDinter.getDetalhamento().getMunicipio().getUf().getId());
        addMinterDinter.setNmUfExecucao(programaMinterDinter.getDetalhamento().getMunicipio().getUf().getNmUf());
        addMinterDinter.setSgUfExecucao(programaMinterDinter.getDetalhamento().getMunicipio().getUf().getSgUf());
        addMinterDinter.setPlanoAcademico(programaMinterDinter.getDetalhamento().getPlanoAcademico());
        addMinterDinter.setInfraestrutura(programaMinterDinter.getDetalhamento().getInfraestrutura());
        addMinterDinter.setCronograma(programaMinterDinter.getDetalhamento().getCronograma());
        addMinterDinter.setObservacoes(programaMinterDinter.getObservacao());
		addMinterDinter.setIdPessoaCoordPromo(programaMinterDinter.getCoordenadorAtual().getCoordenador().getId());
        addMinterDinter.setNmPessoaCoordPromo(programaMinterDinter.getCoordenadorAtual().getCoordenador().getNmPessoa());
        addMinterDinter.setIdTpIdentCoordPromo(programaMinterDinter.getCoordenadorAtual().getCoordenador().getTipoIdentificador().getId());
        addMinterDinter.setNmTpIdentCoordPromo(programaMinterDinter.getCoordenadorAtual().getCoordenador().getTipoIdentificador().getDsTipoIdentificador());
        addMinterDinter.setDsIdentCoordPromo(programaMinterDinter.getCoordenadorAtual().getCoordenador().getDsIdentificadorRegistrado());
		
		for (MinterDinterInstituicao mdInst : programaMinterDinter.getInstituicoes()) {
			
			AddMinterDinterInstituicao addMdInst = new AddMinterDinterInstituicao();
			addMdInst.setInstituicao(new PessoaJuridica());
			addMdInst.getInstituicao().setId(mdInst.getInstituicao().getId());
			addMdInst.setNmInstituicaoReceptora(mdInst.getInstituicao().getNmPessoa());
			addMdInst.setCdInstituicaoReceptora(mdInst.getCdInstituicao());
			addMdInst.setSgInstituicaoReceptora(mdInst.getSgInstituicao());

			addMdInst.setIdPessoaCoordRecep(mdInst.getCoordenadorAtual().getCoordenador().getId());
			addMdInst.setNmPessoaCoordRecep(mdInst.getCoordenadorAtual().getCoordenador().getNmPessoa());
            addMdInst.setIdTpIdentCoordRecep(mdInst.getCoordenadorAtual().getCoordenador().getTipoIdentificador().getId());
            addMdInst.setNmTpIdentCoordRecep(mdInst.getCoordenadorAtual().getCoordenador().getTipoIdentificador().getDsTipoIdentificador());
            addMdInst.setDsIdentCoordRecep(mdInst.getCoordenadorAtual().getCoordenador().getDsIdentificadorRegistrado());
			
			if (addMinterDinter.getInstituicoes() == null)
				addMinterDinter.setInstituicoes(new ArrayList<AddMinterDinterInstituicao>());
			addMinterDinter.getInstituicoes().add(addMdInst);
		}
		
		return addMinterDinter;
	}

}
