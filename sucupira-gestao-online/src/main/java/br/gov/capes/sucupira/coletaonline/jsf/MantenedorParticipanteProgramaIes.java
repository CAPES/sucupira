package br.gov.capes.sucupira.coletaonline.jsf;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;

public interface MantenedorParticipanteProgramaIes {

	public String finaliza(ParticipanteProgramaIes participante) throws NegocioException, DAOException;
	
	public String cancela() throws NegocioException;
}
