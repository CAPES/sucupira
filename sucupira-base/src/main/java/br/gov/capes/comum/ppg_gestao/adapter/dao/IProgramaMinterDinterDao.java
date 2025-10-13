package br.gov.capes.comum.ppg_gestao.adapter.dao;

import java.util.Date;
import java.util.List;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaMinterDinterAdapter;

public interface IProgramaMinterDinterDao {

	public List<? extends ProgramaMinterDinterAdapter> findGeral(boolean somenteVigente,Integer ano, long idTipo, String nomePrograma, long idPrograma, long idAreaAvaliacao, long idIesMantenedora, long idIesReceptora,
			Date inicio, Date fim, long idProgramaIes, PaginacaoListagem paginacao);
	
	
	public boolean existeByProgramaIes(long idProgramaIes);
}
