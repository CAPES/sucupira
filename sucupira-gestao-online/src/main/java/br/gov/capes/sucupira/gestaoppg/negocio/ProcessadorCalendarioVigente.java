package br.gov.capes.sucupira.gestaoppg.negocio;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CalendarioModalidadeProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.negocio.IProcessadorCalendarioVigente;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioModalidadeProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioModalidadePrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class ProcessadorCalendarioVigente extends ProcessadorSucupira implements IProcessadorCalendarioVigente{
	
	/**
	 * Responsável por recuperar o calendário de proposta acadêmica vigente.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public CalendarioModalidadeProgramaAdapter getCalendarioAcademicoVigenteProposta() throws DAOException{
		CalendarioModalidadePrograma calendario = getDao(CalendarioModalidadeProgramaDao.class).getCalendarioVigentePropostaByModalidade(ProgramaModalidade.ACADEMICO);
		
		if(ValidatorUtil.isEmpty(calendario))
			calendario = new CalendarioModalidadePrograma();
		
		return calendario;
	}
	
	/**
	 * Responsável por recuperar o calendário de proposta profissional vigente.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public CalendarioModalidadeProgramaAdapter getCalendarioProfissionalVigenteProposta() throws DAOException{
		CalendarioModalidadePrograma calendario = getDao(CalendarioModalidadeProgramaDao.class).getCalendarioVigentePropostaByModalidade(ProgramaModalidade.PROFISSIONAL);
		
		if(ValidatorUtil.isEmpty(calendario))
			calendario = new CalendarioModalidadePrograma();
		
		return calendario;
	}
	
}