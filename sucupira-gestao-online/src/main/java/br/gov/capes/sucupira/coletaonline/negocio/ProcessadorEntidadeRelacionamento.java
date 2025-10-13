package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Collection;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que concentra os metódos que verificação de integridade entre as estutruras que possuem membros do tipo docente, discente, participante externo e pós-docs associados.
 * 
 *  Essa verificação é feita para garantir que o membro pertence ao programa.
 *  
 * @author Mário Melo
 *
 */
public class ProcessadorEntidadeRelacionamento extends ProcessadorSucupira{

	@Inject
	private DocenteDao docenteDao;
	
	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private ParticipanteExternoDao participanteDao;

	@Inject
	private PosDocDao posDocDao;
	
	@Inject
	private EgressoDao egressoDao;
	
	protected void validarRelacionamentosPrograma(long idPrograma, Collection<Long> idsRelacionamentoDocente, Collection<Long> idsRelacionamentoDiscentes,
												  Collection<Long> idsRelacionamentoParticipantes, Collection<Long> idsRelacionamentoPosDocs, Collection<Long> idsRelacionamentoEgressos, Integer ano) throws NegocioException{
		
		if(ValidatorUtil.isNotEmpty(idsRelacionamentoDocente)){
			Map<Long, Docente> docentes = docenteDao.findDocentesByRelacionamentoPrograma(idsRelacionamentoDocente, idPrograma, ano);
			if(docentes.size() != idsRelacionamentoDocente.size())
				throw new NegocioException("Foi encontrada uma inconsistência na lista de participantes docentes. Por favor, entre em contato com a CAPES para reportar este problema.");
		}
		
		if(ValidatorUtil.isNotEmpty(idsRelacionamentoDiscentes)){
			Map<Long, Discente> discentes = discenteDao.findByRelacionamentoPrograma(idsRelacionamentoDiscentes, idPrograma, ano);
			if(discentes.size() < idsRelacionamentoDiscentes.size())
				throw new NegocioException("Foi encontrada uma inconsistência na lista de participantes discentes. Por favor, entre em contato com a CAPES para reportar este problema.");
		}
		
		if(ValidatorUtil.isNotEmpty(idsRelacionamentoParticipantes)){
			Map<Long, ParticipanteProgramaIes> participantes = participanteDao.findByRelacionamentoPrograma(idsRelacionamentoParticipantes, idPrograma, ano);
			
			if(participantes.size() != idsRelacionamentoParticipantes.size())
				throw new NegocioException("Foi encontrada uma inconsistência na lista de participantes externos. Por favor, entre em contato com a CAPES para reportar este problema.");
		}
		if (ValidatorUtil.isNotEmpty(idsRelacionamentoPosDocs)) {
			Map<Long, PosDoc> posDocs = posDocDao.findByRelacionamentoPrograma(idsRelacionamentoPosDocs, idPrograma, ano);

			if(posDocs.size() != idsRelacionamentoPosDocs.size())
				throw new NegocioException("Foi encontrada uma inconsistência na lista de participantes Pós-Doc. Por favor, entre em contato com a CAPES para reportar este problema.");
		}
		if (ValidatorUtil.isNotEmpty(idsRelacionamentoEgressos)) {
			Map<Long, Egresso> egressos = egressoDao.findByRelacionamentoPrograma(idsRelacionamentoEgressos, idPrograma, ano);

			if(egressos.size() != idsRelacionamentoEgressos.size())
				throw new NegocioException("Foi encontrada uma inconsistência na lista de participantes egressos. Por favor, entre em contato com a CAPES para reportar este problema.");
		}
		
	}
}
