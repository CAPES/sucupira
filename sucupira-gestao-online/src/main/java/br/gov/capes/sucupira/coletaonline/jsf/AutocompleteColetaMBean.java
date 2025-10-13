package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.Date;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;

/**
 * Autocomplete com o escopo de sessão para que seja possível usar os métodos de sessão 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class AutocompleteColetaMBean extends AutocompleteMBean{

	/**
	 * Autocomplete dos participantes externos de acordo com o programa atual
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> participantesExternoByProgramaAno(String cpfNome, int ano, Date dataConsulta, long idIes) throws Exception{
		return toSelectItens(getDao(ParticipanteExternoDao.class).findByNomeCpfProgramaAno(cpfNome, getProgramaAtual().getId(), ano, dataConsulta, idIes, false), "id", "pessoa.nmPessoa");
	}
	
	/**
	 * Autocomplete dos docentes de acordo com o nome/cpf e programa atual
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> docentesByProgramaAno(String cpfNome, int ano, Date dataConsulta, long idIes) throws Exception{
		return toSelectItens(getDao(DocenteDao.class).findByPessoaProgramaAno(cpfNome, getProgramaAtual().getId(), ano, dataConsulta, 0, idIes, false), "id", "pessoa.nomeCpf");
	}
	
	/**
	 * Autocomplete dos discentes de acordo com o programa atual
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
//<TODO>	
	public List<SelectItem> discentesByProgramaAno(String cpfNome, boolean titulados5UltimosAnos, int ano, Date dataConsulta, long idIes) throws Exception{
		return toSelectItens(getDao(DiscenteDao.class).findByPessoaProgramaAnoIes(cpfNome, getProgramaAtual().getId(), titulados5UltimosAnos, ano, dataConsulta, idIes), "id", "nomeGrauAcademico");
	}
	
	public List<SelectItem> discentesByProgramaAnoSituacao(String cpfNome, boolean titulados5UltimosAnos, int ano, Date dataConsulta, long idIes) throws Exception{
		return toSelectItens(getDao(DiscenteDao.class).findByPessoaProgramaAnoIes(cpfNome, getProgramaAtual().getId(), titulados5UltimosAnos, ano, dataConsulta, idIes), "id", "situacaoNomeGrauAcademico");
	}

	public List<SelectItem> posDocsByProgramaAno(int ano, String nomePosDoc, long idIes) {
		return toSelectItens(getDao(PosDocDao.class).findGeral(ano, null, null, idIes, getProgramaAtual().getId(), nomePosDoc, null, null), "id", "pessoa.nmPessoa");
	}

    public List<SelectItem> egressosByProgramaAno(int ano, String nome, boolean periodo, long idIes) {
        return toSelectItens(getDao(EgressoDao.class).findGeral(ano, nome, null, null, getProgramaAtual().getId(),idIes,periodo,null, false, false), "id", "descricaoEgressoNivel");
    }


}
